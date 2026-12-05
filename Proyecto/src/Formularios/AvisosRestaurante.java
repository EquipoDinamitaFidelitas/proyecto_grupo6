package Formularios;

import Red.AvisoPedido;
import Red.ConexionServidor;
import java.io.IOException;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

final class AvisosRestaurante {

    private ConexionServidor conexion;
    private Consumer<AvisoPedido> receptor;

    synchronized boolean conectar() {
        if (conexion != null) {
            return true;
        }
        try {
            ConexionServidor abierta = ConexionServidor.conectar();
            conexion = abierta;
            Thread escucha = new Thread(() -> escuchar(abierta), "Avisos del restaurante");
            escucha.setDaemon(true);
            escucha.start();
            return true;
        } catch (IOException | IllegalArgumentException error) {
            return false;
        }
    }

    synchronized void desconectar() {
        receptor = null;
        if (conexion != null) {
            cerrar(conexion);
        }
    }

    synchronized void recibirEn(Consumer<AvisoPedido> receptor) {
        this.receptor = receptor;
    }

    synchronized void enviar(AvisoPedido aviso) {
        if (conexion != null) {
            try {
                conexion.enviar(aviso);
            } catch (IOException error) {
                cerrar(conexion);
            }
        }
    }

    private void escuchar(ConexionServidor abierta) {
        try {
            while (true) {
                AvisoPedido aviso = abierta.recibir();
                SwingUtilities.invokeLater(() -> entregar(abierta, aviso));
            }
        } catch (IOException | IllegalArgumentException error) {
            cerrar(abierta);
        }
    }

    private void entregar(ConexionServidor abierta, AvisoPedido aviso) {
        Consumer<AvisoPedido> destino;
        synchronized (this) {
            if (conexion != abierta) {
                return;
            }
            destino = receptor;
        }
        if (destino != null) {
            destino.accept(aviso);
        }
    }

    private synchronized void cerrar(ConexionServidor abierta) {
        if (conexion == abierta) {
            conexion = null;
        }
        try {
            abierta.close();
        } catch (IOException error) {
            System.err.println("No se pudo cerrar la conexión de avisos.");
        }
    }
}
