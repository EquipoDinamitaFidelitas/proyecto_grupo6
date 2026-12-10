package Logica;

import Datos.BaseDatos;
import Modelo.Categoria;
import Modelo.Ingrediente;
import Modelo.Plato;
import Modelo.Receta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConsultasPlato {

    private static final String SQL_AGREGAR_INGREDIENTE =
            "INSERT INTO plato_ingrediente (id_plato, id_ingrediente, cantidad_por_plato) VALUES (?, ?, ?)";

    // Registrar
    public boolean registrarPlato(Plato p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "INSERT INTO plato (id_categoria, nombre, precio, disponible) VALUES (?, ?, ?, ?)";
        boolean guardado = false;
        try {
            con.prepareStatement("START TRANSACTION").execute();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, p.getCategoria().getId());
            ps.setString(2, p.getNombre());
            ps.setDouble(3, p.getPrecio());
            ps.setBoolean(4, p.isDisponible());
            ps.executeUpdate();
            int id = ultimoId(con);
            if (id <= 0) {
                return false;
            }
            if (!p.getRecetas().isEmpty()) {
                PreparedStatement receta = con.prepareStatement(SQL_AGREGAR_INGREDIENTE);
                for (Receta ingrediente : p.getRecetas()) {
                    receta.setInt(1, id);
                    receta.setInt(2, ingrediente.getIngrediente().getIdIngrediente());
                    receta.setDouble(3, ingrediente.getCantidadPorPlato());
                    receta.executeUpdate();
                }
            }
            con.prepareStatement("COMMIT").execute();
            guardado = true;
            p.setIdPlato(id);
            return true;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            if (!guardado) {
                deshacer(con);
            }
            cerrar(con);
        }
    }

    // Modificar
    public boolean modificarPlato(Plato p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "UPDATE plato SET id_categoria = ?, nombre = ?, precio = ?, disponible = ? WHERE id_plato = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, p.getCategoria().getId());
            ps.setString(2, p.getNombre());
            ps.setDouble(3, p.getPrecio());
            ps.setBoolean(4, p.isDisponible());
            ps.setInt(5, p.getIdPlato());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Eliminar
    public boolean eliminarPlato(Plato p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "DELETE FROM plato WHERE id_plato = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, p.getIdPlato());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Buscar
    public boolean buscarPlato(Plato p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "SELECT p.*, c.nombre AS categoria FROM plato p "
                + "JOIN categoria c ON p.id_categoria = c.id_categoria WHERE p.id_plato = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, p.getIdPlato());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                p.setNombre(rs.getString("nombre"));
                p.setPrecio(rs.getDouble("precio"));
                p.setDisponible(rs.getBoolean("disponible"));
                p.setCategoria(new Categoria(rs.getInt("id_categoria"), rs.getString("categoria")));
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Listar
    public List<Plato> listarPlatos() {
        List<Plato> lista = new ArrayList<>();
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return lista;
        }
        String sql = "SELECT p.*, c.nombre AS categoria FROM plato p "
                + "JOIN categoria c ON p.id_categoria = c.id_categoria ORDER BY p.nombre";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Categoria cat = new Categoria(rs.getInt("id_categoria"), rs.getString("categoria"));
                lista.add(new Plato(rs.getInt("id_plato"), rs.getString("nombre"),
                        rs.getDouble("precio"), cat, rs.getBoolean("disponible")));
            }
        } catch (SQLException e) {
            System.err.println(e);
        } finally {
            cerrar(con);
        }
        return lista;
    }

    //RECETA----------------------------------------------------------------------

    // Agregar ingrediente
    public boolean agregarIngrediente(Plato p, Ingrediente i, double cantidadPorPlato) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        try {
            PreparedStatement ps = con.prepareStatement(SQL_AGREGAR_INGREDIENTE);
            ps.setInt(1, p.getIdPlato());
            ps.setInt(2, i.getIdIngrediente());
            ps.setDouble(3, cantidadPorPlato);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Quitar ingrediente
    public boolean quitarIngrediente(Plato p, Ingrediente i) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "DELETE FROM plato_ingrediente WHERE id_plato = ? AND id_ingrediente = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, p.getIdPlato());
            ps.setInt(2, i.getIdIngrediente());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Buscar receta
    public boolean buscarReceta(Plato p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "SELECT i.*, pi.cantidad_por_plato FROM plato_ingrediente pi "
                + "JOIN ingrediente i ON pi.id_ingrediente = i.id_ingrediente WHERE pi.id_plato = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, p.getIdPlato());
            ResultSet rs = ps.executeQuery();
            p.getRecetas().clear();
            while (rs.next()) {
                Ingrediente i = new Ingrediente(rs.getInt("id_ingrediente"), rs.getString("nombre"),
                        rs.getString("unidad_medida"), rs.getDouble("cantidad_stock"));
                p.agregarIngrediente(i, rs.getDouble("cantidad_por_plato"));
            }
            return true;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    //AUXILIARES------------------------------------------------------------------

    // Último id
    private int ultimoId(Connection con) throws SQLException {
        PreparedStatement ps = con.prepareStatement("SELECT LAST_INSERT_ID()");
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getInt(1);
        }
        return 0;
    }

    private void deshacer(Connection con) {
        try {
            con.prepareStatement("ROLLBACK").execute();
        } catch (SQLException e) {
            System.err.println(e);
        }
    }

    // Cerrar
    private void cerrar(Connection con) {
        try {
            con.close();
        } catch (SQLException e) {
            System.err.println(e);
        }
    }
}
