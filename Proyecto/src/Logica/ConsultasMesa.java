package Logica;

import Datos.BaseDatos;
import Modelo.EstadoMesa;
import Modelo.Mesa;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConsultasMesa {

    // Registrar
    public boolean registrarMesa(Mesa m) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "INSERT INTO mesa (numero_mesa, capacidad, estado) VALUES (?, ?, ?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, m.getNumeroMesa());
            ps.setInt(2, m.getCapacidad());
            ps.setString(3, m.getEstado().name());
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
    public boolean liberarMesa(Mesa mesa) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "UPDATE mesa SET estado = 'DISPONIBLE' WHERE numero_mesa = ? "
                + "AND NOT EXISTS (SELECT 1 FROM venta WHERE numero_mesa = ? "
                + "AND estado IN ('RECIBIDO', 'EN_PREPARACION', 'LISTO', 'ENTREGADO'))";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, mesa.getNumeroMesa());
            ps.setInt(2, mesa.getNumeroMesa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    public boolean modificarMesa(Mesa m) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "UPDATE mesa SET capacidad = ?, estado = ? WHERE numero_mesa = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, m.getCapacidad());
            ps.setString(2, m.getEstado().name());
            ps.setInt(3, m.getNumeroMesa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Eliminar
    public boolean eliminarMesa(Mesa m) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "DELETE FROM mesa WHERE numero_mesa = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, m.getNumeroMesa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Buscar
    public boolean buscarMesa(Mesa m) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "SELECT * FROM mesa WHERE numero_mesa = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, m.getNumeroMesa());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                m.setCapacidad(rs.getInt("capacidad"));
                m.setEstado(EstadoMesa.valueOf(rs.getString("estado")));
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
    public List<Mesa> listarMesas() {
        List<Mesa> lista = new ArrayList<>();
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return lista;
        }
        String sql = "SELECT * FROM mesa ORDER BY numero_mesa";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Mesa(rs.getInt("numero_mesa"), rs.getInt("capacidad"),
                        EstadoMesa.valueOf(rs.getString("estado"))));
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
