
package Logica;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Seguridad {
    
    //Cifrar
    
    public static String cifrar(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(texto.getBytes());
            String resultado = "";
            for (byte b: bytes) {
                resultado += String.format("%02x", b);
            }
            return resultado;
        } catch (NoSuchAlgorithmException e) {
            System.err.println(e);
            return null;
        }
    }
}
