
package Modelo;

/**
 *
 * @author Jorge Luis
 */
public class Ingrediente {
    private int idIngrediente;
    private String nombre;
    private String unidadMedida;
    private double cantidadStock;

    public Ingrediente(int idIngrediente, String nombre, String unidadMedida, double cantidadStock) {
        this.idIngrediente = idIngrediente;
        this.nombre = nombre;
        this.unidadMedida = unidadMedida;
        this.cantidadStock = cantidadStock;
    }

    public int getIdIngrediente() {
        return idIngrediente;
    }

    public void setIdIngrediente(int idIngrediente) {
        this.idIngrediente = idIngrediente;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public synchronized double getCantidadStock() {
        return cantidadStock;
    }

    public void setCantidadStock(double cantidadStock) {
        this.cantidadStock = cantidadStock;
    }

    public synchronized boolean descontarStock(double cantidad) {
        if (cantidad <= 0 || cantidad > cantidadStock) {
            return false;
        } else {
            setCantidadStock(cantidadStock - cantidad);
            return true;
        }
    }

    public synchronized void agregarStock(double cantidad) {
        if (cantidad > 0) {
            setCantidadStock(cantidadStock + cantidad);
        }
    }

    public synchronized boolean hayStock(double cantidad) {
        return cantidadStock >= cantidad;
    }

    @Override
    public synchronized String toString() {
        return nombre + " (" + cantidadStock + " " + unidadMedida + ")";
    }
}
