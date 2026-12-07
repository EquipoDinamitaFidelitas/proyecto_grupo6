
package Red;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.concurrent.Semaphore;

public class ServidorRestaurante {
    static ArrayList<HiloAtencionCliente> clientes = new ArrayList<>();
    static Semaphore semaforo = new Semaphore(1);
    
    public static void main(String[] args) {
        int puerto = 5000;
        try {
            ServerSocket serverSocket = new ServerSocket(puerto);
            System.out.println("Servidor iniciado en el puerto " + puerto);
            while (true) {
                Socket socketCliente = serverSocket.accept();
                System.out.println("Cliente conectado: " + socketCliente.getInetAddress());
                HiloAtencionCliente hilo = new HiloAtencionCliente(socketCliente);
                semaforo.acquire();
                clientes.add(hilo);
                semaforo.release();
                hilo.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.out.println("El servidor se ha interrumpido.");
        }
    }   
}
