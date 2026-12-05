package Red;

import java.io.Closeable;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public final class ConexionServidor implements Closeable {

    private final Socket socket;
    private final DataInputStream entrada;
    private final DataOutputStream salida;

    private ConexionServidor(Socket socket) throws IOException {
        this.socket = socket;
        entrada = new DataInputStream(socket.getInputStream());
        salida = new DataOutputStream(socket.getOutputStream());
    }

    public static ConexionServidor conectar() throws IOException {
        String host = System.getenv().getOrDefault("RESTAURANTE_AVISOS_HOST", "127.0.0.1");
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(host, puerto()), 1500);
            return new ConexionServidor(socket);
        } catch (IOException | IllegalArgumentException error) {
            try {
                socket.close();
            } catch (IOException cierre) {
                error.addSuppressed(cierre);
            }
            throw error;
        }
    }

    static int puerto() {
        return Integer.parseInt(System.getenv().getOrDefault("RESTAURANTE_AVISOS_PUERTO", "5000"));
    }

    public void enviar(AvisoPedido aviso) throws IOException {
        salida.writeUTF(aviso.name());
    }

    public AvisoPedido recibir() throws IOException {
        return AvisoPedido.valueOf(entrada.readUTF());
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
