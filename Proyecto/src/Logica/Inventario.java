package Logica;

import Datos.BaseDatos;
import Modelo.Ingrediente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class Inventario {

    // Códigos error de MySQL
    private static final int DUPLICADO = 1062;
    private static final int TIENE_DEPENDIENTES = 1451;

    private String ultimoError;

    public String getUltimoError() {
        return ultimoError;
    }

    //INGREDIENTES----------------------------------------------------------------------------
    
    //Registra un ingrediente
    public boolean registrarIngrediente(Ingrediente i) {
        if (estaVacio(i.getNombre()) || estaVacio(i.getUnidadMedida())) {
            ultimoError = "Nombre y unidad de medida son obligatorios";
            return false;
        } else if (i.getCantidadStock() < 0) {
            ultimoError = "El stock no puede ser negativo";
            return false;
        }
        String sql = "INSERT INTO ingrediente (nombre, unidad_medida, cantidad_stock) VALUES (?, ?, ?)";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setString(1, i.getNombre().trim());
            ps.setString(2, i.getUnidadMedida().trim());
            ps.setDouble(3, i.getCantidadStock());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICADO) {
                ultimoError = "Ya existe el ingrediente " + i.getNombre();
            } else {
                ultimoError = "Error al registrar el ingrediente: " + e.getMessage();
            }
            return false;
        }
    }

    //Modifica un ingrediente
    public boolean modificarIngrediente(Ingrediente i) {
        if (estaVacio(i.getNombre()) || estaVacio(i.getUnidadMedida())) {
            ultimoError = "Nombre y unidad de medida son obligatorios";
            return false;
        }
        String sql = "UPDATE ingrediente SET nombre = ?, unidad_medida = ? WHERE id_ingrediente = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setString(1, i.getNombre().trim());
            ps.setString(2, i.getUnidadMedida().trim());
            ps.setInt(3, i.getIdIngrediente());
            if (ps.executeUpdate() == 0) {
                ultimoError = "El ingrediente no existe";
                return false;
            }
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICADO) {
                ultimoError = "Ya existe otro ingrediente llamado " + i.getNombre();
            } else {
                ultimoError = "Error al modificar el ingrediente: " + e.getMessage();
            }
            return false;
        }
    }

    //Agrega stock de un ingrediente
    public boolean agregarStock(int idIngrediente, double cantidad) {
        if (cantidad <= 0) {
            ultimoError = "La cantidad debe ser mayor a 0";
            return false;
        }
        String sql = "UPDATE ingrediente SET cantidad_stock = cantidad_stock + ? WHERE id_ingrediente = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setDouble(1, cantidad);
            ps.setInt(2, idIngrediente);
            if (ps.executeUpdate() == 0) {
                ultimoError = "El ingrediente no existe";
                return false;
            }
            return true;
        } catch (SQLException e) {
            ultimoError = "Error al agregar stock: " + e.getMessage();
            return false;
        }
    }

    //Eliminar un ingrediente
    public boolean eliminarIngrediente(int idIngrediente) {
        String sql = "DELETE FROM ingrediente WHERE id_ingrediente = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setInt(1, idIngrediente);
            if (ps.executeUpdate() == 0) {
                ultimoError = "El ingrediente no existe";
                return false;
            }
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == TIENE_DEPENDIENTES) {
                ultimoError = "No se puede eliminar: el ingrediente está en la receta de algún plato";
            } else {
                ultimoError = "Error al eliminar el ingrediente: " + e.getMessage();
            }
            return false;
        }
    }

    //Buscar un ingrediente
    public Ingrediente buscarIngrediente(int idIngrediente) {
        String sql = "SELECT id_ingrediente, nombre, unidad_medida, cantidad_stock FROM ingrediente "
                + "WHERE id_ingrediente = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return null;
            }
            ps.setInt(1, idIngrediente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Ingrediente(rs.getInt("id_ingrediente"), rs.getString("nombre"),
                            rs.getString("unidad_medida"), rs.getDouble("cantidad_stock"));
                }
                ultimoError = "El ingrediente no existe";
                return null;
            }
        } catch (SQLException e) {
            ultimoError = "Error al buscar el ingrediente: " + e.getMessage();
            return null;
        }
    }

    //Enlistar los ingredientes
    public List<Ingrediente> listarIngredientes() {
        List<Ingrediente> lista = new ArrayList<>();
        String sql = "SELECT id_ingrediente, nombre, unidad_medida, cantidad_stock FROM ingrediente ORDER BY nombre";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return lista;
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Ingrediente(rs.getInt("id_ingrediente"), rs.getString("nombre"),
                            rs.getString("unidad_medida"), rs.getDouble("cantidad_stock")));
                }
            }
        } catch (SQLException e) {
            ultimoError = "Error al consultar los ingredientes: " + e.getMessage();
        }
        return lista;
    }

    // AUXILIARES ------------------------------------------------------------

    private PreparedStatement prepararSiHayConexion(Connection con, String sql) throws SQLException {
        if (con == null) {
            ultimoError = "No hay conexión con la base de datos";
            return null;
        }
        return con.prepareStatement(sql);
    }

    private static boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}