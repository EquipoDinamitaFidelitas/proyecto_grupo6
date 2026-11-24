
package Modelo;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Jorge Luis
 */
public class Plato {
    private String idPlato;
    private String nombre;
    private double precio;
    private Categoria categoria;
    private boolean disponible;
    private List<Receta> recetas = new ArrayList<>();

    public Plato(String idPlato, String nombre, double precio,
                 Categoria categoria, boolean disponible) {
        this.idPlato = idPlato;
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
        this.disponible = disponible;
    }

    public String getIdPlato() {
        return idPlato;
    }

    public void setIdPlato(String idPlato) {
        this.idPlato = idPlato;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public List<Receta> getRecetas() {
        return recetas;
    }

    public void agregarIngrediente(Ingrediente ingrediente, double cantidadPorPlato) {
        recetas.add(new Receta (this, ingrediente, cantidadPorPlato));
    }

    public boolean hayIngredientesPara(int cantidad){
        for (Receta r : recetas) {
            if (!r.getIngrediente().hayStock(r.getCantidadPorPlato())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return nombre;
    }

}
