package Formularios;

import Red.ConexionServidor;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

final class AvisosRestaurante {

    static final String NUEVO_PEDIDO = "NUEVO_PEDIDO";
    static final String PEDIDO_CANCELADO = "PEDIDO_CANCELADO";
    static final String PEDIDO_LISTO = "PEDIDO_LISTO";
    static final String PEDIDO_ENTREGADO = "PEDIDO_ENTREGADO";
    static final String PEDIDO_PAGADO = "PEDIDO_PAGADO";
    static final AvisosRestaurante REAL = new AvisosRestaurante(false);

    private final boolean vistaPrevia;
    private Consumer<String> receptor;
    private volatile int sesion;
    private Thread escucha;
    private boolean conectado;

    AvisosRestaurante(boolean vistaPrevia) {
        this.vistaPrevia = vistaPrevia;
    }

    synchronized boolean conectar() {
        if (conectado && escucha != null && escucha.isAlive()) {
            return true;
        }
        if (escucha != null) {
            try {
                escucha.join(1500);
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                return false;
            }
            if (escucha.isAlive()) {
                return false;
            }
        }
        if (!ConexionServidor.conectar()) {
            return false;
        }
        conectado = true;
        int actual = ++sesion;
        escucha = new Thread(() -> escuchar(actual), "Avisos del restaurante");
        escucha.setDaemon(true);
        escucha.start();
        return true;
    }

    synchronized void desconectar() {
        receptor = null;
        sesion++;
        if (conectado) {
            conectado = false;
            ConexionServidor.desconectar();
        }
    }

    void recibirEn(Consumer<String> receptor) {
        this.receptor = receptor;
    }

    synchronized void enviar(String mensaje) {
        if (vistaPrevia) {
            entregar(mensaje);
        } else if (conectado && escucha.isAlive()) {
            ConexionServidor.enviar(mensaje);
        }
    }

    private void escuchar(int actual) {
        try {
            while (sesion == actual) {
                String mensaje = ConexionServidor.recibir();
                if (mensaje == null) {
                    break;
                }
                SwingUtilities.invokeLater(() -> {
                    if (sesion == actual) {
                        entregar(mensaje);
                    }
                });
            }
        } finally {
            // La siguiente conexión espera a que esta hebra termine antes de reemplazar los flujos.
            ConexionServidor.desconectar();
        }
    }

    private void entregar(String mensaje) {
        if (receptor != null) {
            receptor.accept(mensaje);
        }
    }
}
