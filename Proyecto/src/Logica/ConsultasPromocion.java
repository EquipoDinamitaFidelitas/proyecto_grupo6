package Logica;

import Datos.BaseDatos;
import Modelo.Promocion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConsultasPromocion {

    // Registrar
    public boolean registrarPromocion(Promocion p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "INSERT INTO promocion (nombre, porcentaje_descuento, activa) VALUES (?, ?, ?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPorcentajeDescuento());
            ps.setBoolean(3, p.isActiva());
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
    public boolean modificarPromocion(Promocion p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "UPDATE promocion SET nombre = ?, porcentaje_descuento = ?, activa = ? WHERE id_promocion = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPorcentajeDescuento());
            ps.setBoolean(3, p.isActiva());
            ps.setInt(4, p.getIdPromocion());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Eliminar
    public boolean eliminarPromocion(Promocion p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "DELETE FROM promocion WHERE id_promocion = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, p.getIdPromocion());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Buscar
    public boolean buscarPromocion(Promocion p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "SELECT * FROM promocion WHERE id_promocion = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, p.getIdPromocion());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                p.setNombre(rs.getString("nombre"));
                p.setPorcentajeDescuento(rs.getDouble("porcentaje_descuento"));
                p.setActiva(rs.getBoolean("activa"));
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
    public List<Promocion> listarPromociones() {
        List<Promocion> lista = new ArrayList<>();
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return lista;
        }
        String sql = "SELECT * FROM promocion ORDER BY nombre";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Promocion(rs.getInt("id_promocion"), rs.getString("nombre"),
                        rs.getDouble("porcentaje_descuento"), rs.getBoolean("activa")));
            }
        } catch (SQLException e) {
            System.err.println(e);
        } finally {
            cerrar(con);
        }
        return lista;
    }

    // Listar activas
    public List<Promocion> listarPromocionesActivas() {
        List<Promocion> lista = new ArrayList<>();
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return lista;
        }
        String sql = "SELECT * FROM promocion WHERE activa = 1 ORDER BY nombre";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Promocion(rs.getInt("id_promocion"), rs.getString("nombre"),
                        rs.getDouble("porcentaje_descuento"), rs.getBoolean("activa")));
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