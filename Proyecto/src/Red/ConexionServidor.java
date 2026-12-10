package Red;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ConexionServidor {

    static Socket socket;
    static DataInputStream entrada;
    static DataOutputStream salida;

    public static boolean conectar() {
        try {
            socket = new Socket("127.0.0.1", 5000);
            entrada = new DataInputStream(socket.getInputStream());
            salida = new DataOutputStream(socket.getOutputStream());
            return true;
        } catch (IOException e) {
            System.out.println("No se pudo conectar con el servidor");
            return false;
        }
    }

    public static void enviar(String mensaje) {
        try {
            if (salida != null) {
                salida.writeUTF(mensaje);
            }
        } catch (IOException e) {
            System.out.println("No se pudo enviar el mensaje");
        }
    }

    public static String recibir() {
        if (entrada == null) {
            return null;
        } else {
            try {
                return entrada.readUTF();
            } catch (IOException e) {
                System.out.println("Se perdió la conexión con el servidor");
                return null;
            }
        }
    }

    public static void desconectar() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            System.out.println("Error al desconectar");
        }
    }
}
