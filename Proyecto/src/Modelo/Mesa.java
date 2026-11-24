
package Modelo;

/**
 *
 * @author Jorge Luis
 */
public class Mesa {
    private int numeroMesa;
    private int capacidad;
    private EstadoMesa estado;

    //Constructor para la creacion.
    public Mesa(int numeroMesa, int capacidad) {
        this.numeroMesa = numeroMesa;
        this.capacidad = capacidad;
        this.estado = EstadoMesa.DISPONIBLE;
    }

    //Constructor para la carga del estado desde la DB
    public Mesa(int numeroMesa, int capacidad, EstadoMesa estado) {
        this.numeroMesa = numeroMesa;
        this.capacidad = capacidad;
        this.estado = estado;
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(int numeroMesa) {
        this.numeroMesa = numeroMesa;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public EstadoMesa getEstado() {
        return estado;
    }

    public void setEstado(EstadoMesa estado) {
        this.estado = estado;
    }

    public synchronized void cambiarEstado(EstadoMesa nuevoEstado) {
        setEstado(nuevoEstado);
    }

    public synchronized boolean estaDisponible() {
        return estado == EstadoMesa.DISPONIBLE;
    }

    @Override
    public synchronized String toString() {
        return "Modelo.Mesa " + numeroMesa + " (" + estado + ")";
    }

}
