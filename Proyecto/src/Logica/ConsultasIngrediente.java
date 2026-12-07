package Logica;

import Datos.BaseDatos;
import Modelo.Ingrediente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConsultasIngrediente {

    // Registrar
    public boolean registrarIngrediente(Ingrediente i) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "INSERT INTO ingrediente (nombre, unidad_medida, cantidad_stock) VALUES (?, ?, ?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, i.getNombre());
            ps.setString(2, i.getUnidadMedida());
            ps.setDouble(3, i.getCantidadStock());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Modificar
    public boolean modificarIngrediente(Ingrediente i) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "UPDATE ingrediente SET nombre = ?, unidad_medida = ?, cantidad_stock = ? WHERE id_ingrediente = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, i.getNombre());
            ps.setString(2, i.getUnidadMedida());
            ps.setDouble(3, i.getCantidadStock());
            ps.setInt(4, i.getIdIngrediente());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Eliminar
    public boolean eliminarIngrediente(Ingrediente i) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "DELETE FROM ingrediente WHERE id_ingrediente = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, i.getIdIngrediente());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Buscar
    public boolean buscarIngrediente(Ingrediente i) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "SELECT * FROM ingrediente WHERE id_ingrediente = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, i.getIdIngrediente());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                i.setNombre(rs.getString("nombre"));
                i.setUnidadMedida(rs.getString("unidad_medida"));
                i.setCantidadStock(rs.getDouble("cantidad_stock"));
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
    public List<Ingrediente> listarIngredientes() {
        List<Ingrediente> lista = new ArrayList<>();
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return lista;
        }
        String sql = "SELECT * FROM ingrediente ORDER BY nombre";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Ingrediente(rs.getInt("id_ingrediente"), rs.getString("nombre"),
                        rs.getString("unidad_medida"), rs.getDouble("cantidad_stock")));
            }
        } catch (SQLException e) {
            System.err.println(e);
        } finally {
            cerrar(con);
        }
        return lista;
    }

    //AUXILIARES------------------------------------------------------------------

    // Cerrar
    private void cerrar(Connection con) {
        try {
            con.close();
        } catch (SQLException e) {
            System.err.println(e);
        }
    }
}
