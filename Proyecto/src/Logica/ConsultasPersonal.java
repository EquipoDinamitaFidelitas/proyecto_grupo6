package Logica;

import Datos.BaseDatos;
import Modelo.Rol;
import Modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ConsultasPersonal {

    private static final String CAMPOS = "SELECT p.id_personal, p.nombre_completo, p.usuario, "
            + "p.activo, r.nombre AS rol";
    private static final String PERSONAL = " FROM personal p JOIN rol r ON p.id_rol = r.id_rol";

    public boolean registrarUsuario(Usuario usuario) {
        String sql = "INSERT INTO personal (id_rol, nombre_completo, usuario, contrasena, activo) "
                + "VALUES ((SELECT id_rol FROM rol WHERE nombre = ?), ?, ?, ?, ?)";
        String nombre = Seguridad.cifrarNombre(usuario.getNombreCompleto());
        String clave = Seguridad.cifrar(usuario.getContrasena());
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getRol().name());
            ps.setString(2, nombre);
            ps.setString(3, usuario.getUsuario());
            ps.setString(4, clave);
            ps.setBoolean(5, usuario.isActivo());
            return ps.executeUpdate() == 1;
        } catch (SQLException error) {
            return resultadoMantenimiento("No se pudo registrar el usuario.", error);
        }
    }

    public boolean modificarUsuario(Usuario usuario) {
        String sql = "UPDATE personal SET id_rol = (SELECT id_rol FROM rol WHERE nombre = ?), "
                + "nombre_completo = ?, usuario = ?, activo = ? WHERE id_personal = ?";
        String nombre = Seguridad.cifrarNombre(usuario.getNombreCompleto());
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getRol().name());
            ps.setString(2, nombre);
            ps.setString(3, usuario.getUsuario());
            ps.setBoolean(4, usuario.isActivo());
            ps.setInt(5, usuario.getIdPersonal());
            return ps.executeUpdate() == 1;
        } catch (SQLException error) {
            return resultadoMantenimiento("No se pudo modificar el usuario.", error);
        }
    }

    public boolean cambiarContrasena(Usuario usuario, String nueva) {
        String sql = "UPDATE personal SET contrasena = ? WHERE id_personal = ?";
        String clave = Seguridad.cifrar(nueva);
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, clave);
            ps.setInt(2, usuario.getIdPersonal());
            return ps.executeUpdate() == 1;
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo actualizar la contraseña.", error);
        }
    }

    public boolean eliminarUsuario(Usuario usuario) {
        String sql = "DELETE FROM personal WHERE id_personal = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuario.getIdPersonal());
            return ps.executeUpdate() == 1;
        } catch (SQLException error) {
            return resultadoMantenimiento("No se pudo eliminar el usuario.", error);
        }
    }

    public boolean buscarUsuario(Usuario usuario) {
        String sql = CAMPOS + PERSONAL + " WHERE p.id_personal = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuario.getIdPersonal());
            try (ResultSet fila = ps.executeQuery()) {
                if (!fila.next()) {
                    return false;
                }
                Usuario datos = leerUsuario(fila);
                usuario.setNombreCompleto(datos.getNombreCompleto());
                usuario.setUsuario(datos.getUsuario());
                usuario.setRol(datos.getRol());
                usuario.setActivo(datos.isActivo());
                return true;
            }
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo consultar el usuario.", error);
        }
    }

    public List<Usuario> listarUsuarios() {
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = BaseDatos.conectar();
                PreparedStatement ps = con.prepareStatement(CAMPOS + PERSONAL);
                ResultSet filas = ps.executeQuery()) {
            while (filas.next()) {
                lista.add(leerUsuario(filas));
            }
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo cargar la lista de personal.", error);
        }
        lista.sort(Comparator.comparing(Usuario::getNombreCompleto, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }

    public Usuario login(String nombre, char[] clave) {
        String sql = CAMPOS + ", p.contrasena" + PERSONAL + " WHERE p.usuario = ? AND p.activo = 1";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            Usuario usuario;
            String guardada;
            try (ResultSet fila = ps.executeQuery()) {
                if (!fila.next()) {
                    return null;
                }
                guardada = fila.getString("contrasena");
                if (!Seguridad.verificar(clave, guardada)) {
                    return null;
                }
                usuario = leerUsuario(fila);
            }
            if (Seguridad.esHashAnterior(guardada)) {
                actualizarHash(con, usuario.getIdPersonal(), guardada, clave);
            }
            return usuario;
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo consultar el inicio de sesión.", error);
        }
    }

    public int cifrarNombresGuardados() {
        return OperacionesRestaurante.transaccion(con -> {
            String consulta = "SELECT id_personal, nombre_completo FROM personal ORDER BY id_personal FOR UPDATE";
            String actualizar = "UPDATE personal SET nombre_completo = ? WHERE id_personal = ?";
            int cambios = 0;
            try (PreparedStatement lectura = con.prepareStatement(consulta);
                    ResultSet filas = lectura.executeQuery();
                    PreparedStatement escritura = con.prepareStatement(actualizar)) {
                while (filas.next()) {
                    String nombre = filas.getString("nombre_completo");
                    if (nombre.startsWith(Seguridad.PREFIJO_NOMBRE)) {
                        Seguridad.leerNombre(nombre);
                    } else {
                        escritura.setString(1, Seguridad.cifrarNombre(nombre));
                        escritura.setInt(2, filas.getInt("id_personal"));
                        cambios += escritura.executeUpdate();
                    }
                }
            }
            return cambios;
        });
    }

    private static void actualizarHash(Connection con, int id, String anterior, char[] clave) throws SQLException {
        String sql = "UPDATE personal SET contrasena = ? WHERE id_personal = ? AND BINARY contrasena = ? AND activo = 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, Seguridad.cifrar(clave));
            ps.setInt(2, id);
            ps.setString(3, anterior);
            ps.executeUpdate();
        }
    }

    private static Usuario leerUsuario(ResultSet fila) throws SQLException {
        return new Usuario(fila.getInt("id_personal"), Seguridad.leerNombre(fila.getString("nombre_completo")),
                fila.getString("usuario"), "", Rol.valueOf(fila.getString("rol")), fila.getBoolean("activo"));
    }

    private static boolean resultadoMantenimiento(String mensaje, SQLException error) {
        String estado = error.getSQLState();
        if (estado != null && estado.startsWith("23")) {
            return false;
        }
        throw new IllegalStateException(mensaje, error);
    }
}
