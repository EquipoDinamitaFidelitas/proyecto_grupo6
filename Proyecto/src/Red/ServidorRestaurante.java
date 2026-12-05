package Red;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ServidorRestaurante {

    static final List<HiloAtencionCliente> clientes = new CopyOnWriteArrayList<>();

    private ServidorRestaurante() {
    }

    public static void main(String[] args) {
        try (ServerSocket servidor = new ServerSocket(ConexionServidor.puerto())) {
            System.out.println("Servidor de avisos en el puerto " + servidor.getLocalPort());
            while (true) {
                Socket cliente = servidor.accept();
                try {
                    new HiloAtencionCliente(cliente).start();
                } catch (IOException error) {
                    cliente.close();
                }
            }
        } catch (IOException | IllegalArgumentException error) {
            System.err.println("No se pudo mantener el servidor de avisos: " + error.getMessage());
        }
    }
}
