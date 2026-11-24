
package Modelo;

/**
 *
 * @author Jorge Luis
 */
public class Promocion {
    private int idPromocion;
    private String nombre;
    private double porcentajeDescuento;
    private boolean activa;

    public Promocion(int idPromocion, String nombre, double porcentajeDescuento, boolean activa) {
        this.idPromocion = idPromocion;
        this.nombre = nombre;
        this.porcentajeDescuento = porcentajeDescuento;
        this.activa = activa;
    }

    public int getIdPromocion() {
        return idPromocion;
    }

    public void setIdPromocion(int idPromocion) {
        this.idPromocion = idPromocion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    public void setPorcentajeDescuento(double porcentajeDescuento) {
        this.porcentajeDescuento = porcentajeDescuento;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    @Override
    public String toString() {
        return nombre + " (" + porcentajeDescuento + "%)";
    }

}
