
package Modelo;

/**
 *
 * @author Jorge Luis
 */
public class Receta {

    private Plato plato;
    private Ingrediente ingrediente;
    private double cantidadPorPlato;

    public Receta(Plato plato, Ingrediente ingrediente, double cantidadPorPlato) {
        this.plato = plato;
        this.ingrediente = ingrediente;
        this.cantidadPorPlato = cantidadPorPlato;
    }

    public Plato getPlato() {
        return plato;
    }

    public Ingrediente getIngrediente() {
        return ingrediente;
    }

    public void setIngrediente(Ingrediente ingrediente) {
        this.ingrediente = ingrediente;
    }

    public double getCantidadPorPlato() {
        return cantidadPorPlato;
    }

    public void setCantidadPorPlato(double cantidadPorPlato) {
        this.cantidadPorPlato = cantidadPorPlato;
    }
}
