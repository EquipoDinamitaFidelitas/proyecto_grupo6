
package Modelo;

/**
 *
 * @author Jorge Luis
 */
public class DetallePedido {

    private int numeroLinea;
    private Plato plato;
    private int cantidad;
    private double precioUnitario;

    public DetallePedido(int numeroLinea, Plato plato, int cantidad) {
        this.numeroLinea = numeroLinea;
        this.plato = plato;
        this.cantidad = cantidad;
        this.precioUnitario = plato.getPrecio();
    }

    public int getNumeroLinea() {
        return numeroLinea;
    }

    public void setNumeroLinea(int numeroLinea) {
        this.numeroLinea = numeroLinea;
    }

    public Plato getPlato() {
        return plato;
    }

    public void setPlato(Plato plato) {
        this.plato = plato;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public double calcularSubtotalLinea() {
        return precioUnitario * cantidad;
    }

    public void sumarCantidad(int extra) {
        cantidad += extra;
    }

    @Override
    public String toString() {
        return String.format("%d x %s = ₡%,.2f", cantidad, plato.getNombre(), calcularSubtotalLinea());
    }

}
