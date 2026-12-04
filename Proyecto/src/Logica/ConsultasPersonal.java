package Logica;

import Datos.BaseDatos;
import Modelo.Rol;
import Modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConsultasPersonal {

    // Registrar
    public boolean registrarUsuario(Usuario u) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "INSERT INTO personal (id_rol, nombre_completo, usuario, contrasena, activo) "
                + "VALUES ((SELECT id_rol FROM rol WHERE nombre = ?), ?, ?, ?, ?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, u.getRol().name());
            ps.setString(2, u.getNombreCompleto());
            ps.setString(3, u.getUsuario());
            ps.setString(4, Seguridad.cifrar(u.getContrasena()));
            ps.setBoolean(5, u.isActivo());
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
    public boolean modificarUsuario(Usuario u) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "UPDATE personal SET id_rol = (SELECT id_rol FROM rol WHERE nombre = ?), "
                + "nombre_completo = ?, usuario = ?, activo = ? WHERE id_personal = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, u.getRol().name());
            ps.setString(2, u.getNombreCompleto());
            ps.setString(3, u.getUsuario());
            ps.setBoolean(4, u.isActivo());
            ps.setInt(5, u.getIdPersonal());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Cambiar contraseña
    public boolean cambiarContrasena(Usuario u, String nueva) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "UPDATE personal SET contrasena = ? WHERE id_personal = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, Seguridad.cifrar(nueva));
            ps.setInt(2, u.getIdPersonal());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Eliminar
    public boolean eliminarUsuario(Usuario u) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "DELETE FROM personal WHERE id_personal = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, u.getIdPersonal());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Buscar
    public boolean buscarUsuario(Usuario u) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "SELECT p.*, r.nombre AS rol FROM personal p JOIN rol r ON p.id_rol = r.id_rol "
                + "WHERE p.id_personal = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, u.getIdPersonal());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                u.setNombreCompleto(rs.getString("nombre_completo"));
                u.setUsuario(rs.getString("usuario"));
                u.setRol(Rol.valueOf(rs.getString("rol")));
                u.setActivo(rs.getBoolean("activo"));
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
    public List<Usuario> listarUsuarios() {
        List<Usuario> lista = new ArrayList<>();
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return lista;
        }
        String sql = "SELECT p.*, r.nombre AS rol FROM personal p JOIN rol r ON p.id_rol = r.id_rol "
                + "ORDER BY p.nombre_completo";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Usuario(rs.getInt("id_personal"), rs.getString("nombre_completo"),
                        rs.getString("usuario"), "", Rol.valueOf(rs.getString("rol")), rs.getBoolean("activo")));
            }
        } catch (SQLException e) {
            System.err.println(e);
        } finally {
            cerrar(con);
        }
        return lista;
    }

    //LOGIN-------------------------------------------------------------------------

    // Login
    public boolean login(Usuario u) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "SELECT p.*, r.nombre AS rol FROM personal p JOIN rol r ON p.id_rol = r.id_rol "
                + "WHERE p.usuario = ? AND p.contrasena = ? AND p.activo = 1";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, u.getUsuario());
            ps.setString(2, Seguridad.cifrar(u.getContrasena()));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                u.setIdPersonal(rs.getInt("id_personal"));
                u.setNombreCompleto(rs.getString("nombre_completo"));
                u.setRol(Rol.valueOf(rs.getString("rol")));
                u.setActivo(true);
                u.setContrasena("");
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
