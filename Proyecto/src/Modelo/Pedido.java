package Modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Jorge Luis
 */
public class Pedido {

    private int idVenta;
    private Mesa mesa;
    private Usuario mesero;
    private LocalDateTime fechaHora;
    private EstadoPedido estado;
    private List<DetallePedido> detalles = new ArrayList<>();

    public Pedido(int idVenta, Mesa mesa, Usuario mesero) {
        this.idVenta = idVenta;
        this.mesa = mesa;
        this.mesero = mesero;
        this.fechaHora = LocalDateTime.now();
        this.estado = EstadoPedido.RECIBIDO;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public Mesa getMesa() {
        return mesa;
    }

    public void setMesa(Mesa mesa) {
        this.mesa = mesa;
    }

    public Usuario getMesero() {
        return mesero;
    }

    public void setMesero(Usuario mesero) {
        this.mesero = mesero;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public List<DetallePedido> getDetalles() {
        return detalles;
    }

    public synchronized boolean agregarPlato(Plato plato, int cantidad) {
        if (estado != EstadoPedido.RECIBIDO || plato == null || cantidad < 1) {
            return false;
        } else {
            DetallePedido existente = buscarDetalle(plato);
            if (existente != null) {
                existente.sumarCantidad(cantidad);
            } else {
                detalles.add(new DetallePedido(detalles.size() + 1, plato, cantidad));
            }
            return true;
        }
    }

    public synchronized boolean quitarPlato(int numeroLinea) {
        if (estado != EstadoPedido.RECIBIDO) {
            return false;
        } else {
            boolean quitado = false;
            int i = 0;
            while (i < detalles.size() && !quitado) {
                if (detalles.get(i).getNumeroLinea() == numeroLinea) {
                    detalles.remove(i);
                    quitado = true;
                }
                i++;
            }
            return quitado;
        }
    }

    private DetallePedido buscarDetalle(Plato plato) {
        for (DetallePedido d : detalles) {
            if (d.getPlato().getIdPlato() == plato.getIdPlato()) {
                return d;
            }
        }
        return null;
    }

    public synchronized boolean cambiarEstado(EstadoPedido nuevoEstado) {
        if (!estado.puedeCambiarA(nuevoEstado)) {
            return false;
        } else if (nuevoEstado == EstadoPedido.EN_PREPARACION && detalles.isEmpty()) {
            return false;
        } else {
            estado = nuevoEstado;
            return true;
        }
    }

    public synchronized double calcularSubtotal() {
        double suma = 0;
        for (DetallePedido d : detalles) {
            suma += d.calcularSubtotalLinea();
        }
        return suma;
    }

    @Override
    public synchronized String toString() {
        return "Modelo.Pedido: " + idVenta + "  Modelo.Mesa: " + mesa.getNumeroMesa() + " (" + estado + ")";
    }

}
