package Logica;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public final class Seguridad {

    static final String PREFIJO_NOMBRE = "$gcm1$";
    private static final String VERSION_CLAVE = "pb1";
    private static final int ITERACIONES = 600_000;
    private static final int BITS_CLAVE = 192;
    private static final int LONGITUD_IV = 12;
    private static final int BITS_ETIQUETA = 128;
    private static final SecureRandom AZAR = new SecureRandom();
    private static final Base64.Encoder BASE64 = Base64.getEncoder().withoutPadding();
    private static final Base64.Decoder DECODIFICADOR = Base64.getDecoder();

    private Seguridad() {
    }

    public static String cifrar(String texto) {
        char[] clave = texto.toCharArray();
        try {
            return cifrar(clave);
        } finally {
            Arrays.fill(clave, '\0');
        }
    }

    // La versión, la sal y la clave derivada ocupan 59 caracteres.
    static String cifrar(char[] clave) {
        byte[] sal = new byte[16];
        AZAR.nextBytes(sal);
        return VERSION_CLAVE + "$" + BASE64.encodeToString(sal) + "$"
                + BASE64.encodeToString(derivar(clave, sal));
    }

    static boolean esHashAnterior(String guardado) {
        return guardado.matches("[0-9a-fA-F]{64}");
    }

    static boolean verificar(char[] clave, String guardado) {
        if (esHashAnterior(guardado)) {
            ByteBuffer bytes = StandardCharsets.UTF_8.encode(CharBuffer.wrap(clave));
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                digest.update(bytes);
                return MessageDigest.isEqual(HexFormat.of().parseHex(guardado), digest.digest());
            } catch (GeneralSecurityException error) {
                throw new IllegalStateException("No se pudo verificar la contraseña.", error);
            } finally {
                Arrays.fill(bytes.array(), (byte) 0);
            }
        }
        String[] partes = guardado.split("\\$", -1);
        if (partes.length != 3 || !VERSION_CLAVE.equals(partes[0])) {
            return false;
        }
        try {
            byte[] sal = DECODIFICADOR.decode(partes[1]);
            byte[] esperado = DECODIFICADOR.decode(partes[2]);
            return sal.length == 16 && esperado.length == BITS_CLAVE / 8
                    && MessageDigest.isEqual(esperado, derivar(clave, sal));
        } catch (IllegalArgumentException error) {
            return false;
        }
    }

    private static byte[] derivar(char[] clave, byte[] sal) {
        PBEKeySpec especificacion = new PBEKeySpec(clave, sal, ITERACIONES, BITS_CLAVE);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(especificacion).getEncoded();
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("No se pudo proteger la contraseña.", error);
        } finally {
            especificacion.clearPassword();
        }
    }

    static String cifrarNombre(String nombre) {
        byte[] iv = new byte[LONGITUD_IV];
        AZAR.nextBytes(iv);
        try {
            byte[] datos = cifrador(Cipher.ENCRYPT_MODE, iv).doFinal(nombre.getBytes(StandardCharsets.UTF_8));
            return PREFIJO_NOMBRE + BASE64.encodeToString(
                    ByteBuffer.allocate(iv.length + datos.length).put(iv).put(datos).array());
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("No se pudo cifrar el nombre del personal.", error);
        }
    }

    static String leerNombre(String nombre) {
        if (!nombre.startsWith(PREFIJO_NOMBRE)) {
            return nombre;
        }
        try {
            byte[] datos = DECODIFICADOR.decode(nombre.substring(PREFIJO_NOMBRE.length()));
            if (datos.length < LONGITUD_IV + BITS_ETIQUETA / 8) {
                throw new IllegalArgumentException("Datos de nombre incompletos.");
            }
            byte[] iv = Arrays.copyOf(datos, LONGITUD_IV);
            byte[] claro = cifrador(Cipher.DECRYPT_MODE, iv).doFinal(datos, iv.length, datos.length - iv.length);
            return new String(claro, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException error) {
            throw new IllegalStateException("No se pudo abrir el nombre cifrado. Revisa la clave de datos.", error);
        }
    }

    private static Cipher cifrador(int modo, byte[] iv) throws GeneralSecurityException {
        String configurada = System.getenv("RESTAURANTE_CLAVE_DATOS");
        if (configurada == null || configurada.isBlank()) {
            throw new IllegalStateException("Configura RESTAURANTE_CLAVE_DATOS para proteger los nombres del personal.");
        }
        byte[] clave;
        try {
            clave = DECODIFICADOR.decode(configurada.strip());
        } catch (IllegalArgumentException error) {
            throw new IllegalStateException("RESTAURANTE_CLAVE_DATOS debe contener 32 bytes en Base64.", error);
        }
        try {
            if (clave.length != 32) {
                throw new IllegalStateException("RESTAURANTE_CLAVE_DATOS debe contener 32 bytes en Base64.");
            }
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(modo, new SecretKeySpec(clave, "AES"), new GCMParameterSpec(BITS_ETIQUETA, iv));
            return cipher;
        } finally {
            Arrays.fill(clave, (byte) 0);
        }
    }
}
