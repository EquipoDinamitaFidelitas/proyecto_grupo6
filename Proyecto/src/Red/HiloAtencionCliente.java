package Red;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public final class HiloAtencionCliente extends Thread {

    private final Socket socket;
    private final DataInputStream entrada;
    private final DataOutputStream salida;

    public HiloAtencionCliente(Socket socket) throws IOException {
        this.socket = socket;
        entrada = new DataInputStream(socket.getInputStream());
        salida = new DataOutputStream(socket.getOutputStream());
    }

    private synchronized void enviar(AvisoPedido aviso) {
        try {
            salida.writeUTF(aviso.name());
        } catch (IOException error) {
            cerrar();
        }
    }

    @Override
    public void run() {
        ServidorRestaurante.clientes.add(this);
        try {
            while (!socket.isClosed()) {
                AvisoPedido aviso = AvisoPedido.valueOf(entrada.readUTF());
                for (HiloAtencionCliente cliente : ServidorRestaurante.clientes) {
                    if (cliente != this) {
                        cliente.enviar(aviso);
                    }
                }
            }
        } catch (IOException | IllegalArgumentException error) {
            // Una desconexión o un aviso desconocido terminan solamente esta conexión.
        } finally {
            ServidorRestaurante.clientes.remove(this);
            cerrar();
        }
    }

    private void cerrar() {
        try {
            socket.close();
        } catch (IOException error) {
            System.err.println("No se pudo cerrar la conexión de avisos.");
        }
    }
}
