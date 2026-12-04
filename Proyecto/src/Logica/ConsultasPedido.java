package Logica;

import Datos.BaseDatos;
import Modelo.DetallePedido;
import Modelo.EstadoMesa;
import Modelo.EstadoPedido;
import Modelo.Mesa;
import Modelo.Pedido;
import Modelo.Plato;
import Modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ConsultasPedido {

    // Consulta base de pedidos
    private static final String SELECT_PEDIDO =
            "SELECT v.*, m.capacidad, m.estado AS estado_mesa, pe.nombre_completo, pe.usuario "
            + "FROM venta v JOIN mesa m ON v.numero_mesa = m.numero_mesa "
            + "JOIN personal pe ON v.id_personal = pe.id_personal";

    // Registrar
    public boolean registrarPedido(Pedido p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sqlVenta = "INSERT INTO venta (numero_mesa, id_personal, fecha_hora, estado) VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement ps = con.prepareStatement(sqlVenta);
            ps.setInt(1, p.getMesa().getNumeroMesa());
            ps.setInt(2, p.getMesero().getIdPersonal());
            ps.setTimestamp(3, Timestamp.valueOf(p.getFechaHora()));
            ps.setString(4, p.getEstado().name());
            ps.execute();
            p.setIdVenta(ultimoId(con));
            guardarDetalles(con, p);
            return true;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Modificar
    public boolean modificarPedido(Pedido p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        try {
            PreparedStatement ps = con.prepareStatement("UPDATE venta SET estado = ? WHERE id_venta = ?");
            ps.setString(1, p.getEstado().name());
            ps.setInt(2, p.getIdVenta());
            if (ps.executeUpdate() == 0) {
                return false;
            }
            PreparedStatement borrar = con.prepareStatement("DELETE FROM detalle_venta WHERE id_venta = ?");
            borrar.setInt(1, p.getIdVenta());
            borrar.executeUpdate();
            guardarDetalles(con, p);
            return true;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Eliminar
    public boolean eliminarPedido(Pedido p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        try {
            PreparedStatement ps = con.prepareStatement("DELETE FROM venta WHERE id_venta = ?");
            ps.setInt(1, p.getIdVenta());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Buscar
    public boolean buscarPedido(Pedido p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        try {
            PreparedStatement ps = con.prepareStatement(SELECT_PEDIDO + " WHERE v.id_venta = ?");
            ps.setInt(1, p.getIdVenta());
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                return false;
            }
            Pedido encontrado = armarPedido(rs);
            p.setMesa(encontrado.getMesa());
            p.setMesero(encontrado.getMesero());
            p.setFechaHora(encontrado.getFechaHora());
            p.setEstado(encontrado.getEstado());

            PreparedStatement psDet = con.prepareStatement(
                    "SELECT d.*, pl.nombre FROM detalle_venta d JOIN plato pl ON d.id_plato = pl.id_plato "
                    + "WHERE d.id_venta = ? ORDER BY d.numero_linea");
            psDet.setInt(1, p.getIdVenta());
            ResultSet rsDet = psDet.executeQuery();
            p.getDetalles().clear();
            while (rsDet.next()) {
                Plato plato = new Plato(rsDet.getInt("id_plato"), rsDet.getString("nombre"),
                        rsDet.getDouble("precio_unitario"), null, true);
                DetallePedido d = new DetallePedido(rsDet.getInt("numero_linea"), plato, rsDet.getInt("cantidad"));
                d.setPrecioUnitario(rsDet.getDouble("precio_unitario"));
                p.getDetalles().add(d);
            }
            return true;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Listar por estado
    public List<Pedido> listarPedidosPorEstado(EstadoPedido estado) {
        List<Pedido> lista = new ArrayList<>();
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return lista;
        }
        try {
            PreparedStatement ps = con.prepareStatement(SELECT_PEDIDO + " WHERE v.estado = ? ORDER BY v.fecha_hora");
            ps.setString(1, estado.name());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(armarPedido(rs));
            }
        } catch (SQLException e) {
            System.err.println(e);
        } finally {
            cerrar(con);
        }
        return lista;
    }

    //STOCK-----------------------------------------------------------------------

    // Hay stock
    public boolean hayStock(Pedido p) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM plato_ingrediente pi JOIN ingrediente i ON pi.id_ingrediente = i.id_ingrediente "
                + "WHERE pi.id_plato = ? AND i.cantidad_stock < pi.cantidad_por_plato * ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            for (DetallePedido d : p.getDetalles()) {
                ps.setInt(1, d.getPlato().getIdPlato());
                ps.setInt(2, d.getCantidad());
                ResultSet rs = ps.executeQuery();
                rs.next();
                if (rs.getInt(1) > 0) {
                    return false;
                }
            }
            return true;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Descontar stock
    public boolean descontarStock(Pedido p) {
        return ajustarStock(p, "-");
    }

    // Reintegrar stock
    public boolean reintegrarStock(Pedido p) {
        return ajustarStock(p, "+");
    }

    //AUXILIARES------------------------------------------------------------------

    // Armar pedido
    private Pedido armarPedido(ResultSet rs) throws SQLException {
        Mesa mesa = new Mesa(rs.getInt("numero_mesa"), rs.getInt("capacidad"),
                EstadoMesa.valueOf(rs.getString("estado_mesa")));
        Usuario mesero = new Usuario(rs.getInt("id_personal"), rs.getString("nombre_completo"),
                rs.getString("usuario"), "", null, true);
        Pedido p = new Pedido(rs.getInt("id_venta"), mesa, mesero);
        p.setFechaHora(rs.getTimestamp("fecha_hora").toLocalDateTime());
        p.setEstado(EstadoPedido.valueOf(rs.getString("estado")));
        return p;
    }

    // Último id
    private int ultimoId(Connection con) throws SQLException {
        PreparedStatement ps = con.prepareStatement("SELECT id_venta FROM venta");
        ResultSet rs = ps.executeQuery();
        int mayor = 0;
        while (rs.next()) {
            if (rs.getInt("id_venta") > mayor) {
                mayor = rs.getInt("id_venta");
            }
        }
        return mayor;
    }

    // Guardar detalles
    private void guardarDetalles(Connection con, Pedido p) throws SQLException {
        String sql = "INSERT INTO detalle_venta (id_venta, numero_linea, id_plato, cantidad, precio_unitario) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(sql);
        for (DetallePedido d : p.getDetalles()) {
            ps.setInt(1, p.getIdVenta());
            ps.setInt(2, d.getNumeroLinea());
            ps.setInt(3, d.getPlato().getIdPlato());
            ps.setInt(4, d.getCantidad());
            ps.setDouble(5, d.getPrecioUnitario());
            ps.execute();
        }
    }

    // Mover stock
    private boolean ajustarStock(Pedido p, String signo) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "UPDATE ingrediente i JOIN plato_ingrediente pi ON i.id_ingrediente = pi.id_ingrediente "
                + "SET i.cantidad_stock = i.cantidad_stock " + signo + " pi.cantidad_por_plato * ? "
                + "WHERE pi.id_plato = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            for (DetallePedido d : p.getDetalles()) {
                ps.setInt(1, d.getCantidad());
                ps.setInt(2, d.getPlato().getIdPlato());
                ps.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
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
