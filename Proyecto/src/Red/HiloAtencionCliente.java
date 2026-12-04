
package Red;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class HiloAtencionCliente extends Thread {
    
    private Socket socketCliente;
    private DataOutputStream salida;
    
    public HiloAtencionCliente(Socket socketCliente) {
        this.socketCliente = socketCliente;
    }
    
    //Enviar a este cliente
    public void enviar(String mensaje) {
        try {
            if (salida != null) {
                salida.writeUTF(mensaje);
            }
        } catch (IOException e) {
            System.out.println("No se pudo enviar el mensaje a un cliente");
        }
    }
    
    @Override
    public void run() {
        try {
            DataInputStream entrada = new DataInputStream(socketCliente.getInputStream());
            salida = new DataOutputStream(socketCliente.getOutputStream());
            while (true) {
                String mensaje = entrada.readUTF();
                System.out.println("Mensaje recibido: " + mensaje);
                avisarATodos(mensaje);
            }
        } catch (IOException e) {
            System.out.println("Cliente desconactado.");
        } finally {
            quitarDeLaLista();
            try {
                socketCliente.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void avisarATodos(String mensaje) {
        try {
            ServidorRestaurante.semaforo.acquire();
            for (HiloAtencionCliente cliente: ServidorRestaurante.clientes) {
                cliente.enviar(mensaje);
            }
        } catch (InterruptedException e) {
            System.out.println("El hilo se ha interrumpido");
        }
        ServidorRestaurante.semaforo.release();
    }
    
    private void quitarDeLaLista() {
        try {
            ServidorRestaurante.semaforo.acquire();
            ServidorRestaurante.clientes.remove(this);
        } catch (InterruptedException e) {
            System.out.println("El hilo se ha interrumpido");
        }
        ServidorRestaurante.semaforo.release();
    }    
}
