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
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConsultasPedido {

    // Consulta base de pedidos
    private static final String SELECT_PEDIDO =
            "SELECT v.*, m.capacidad, m.estado AS estado_mesa, pe.nombre_completo, pe.usuario "
            + "FROM venta v JOIN mesa m ON v.numero_mesa = m.numero_mesa "
            + "JOIN personal pe ON v.id_personal = pe.id_personal";

    // Registrar
    public boolean registrarPedido(Pedido p) {
        try {
            int id = OperacionesRestaurante.transaccion(con -> registrarPedido(con, p));
            p.setIdVenta(id);
            return true;
        } catch (IllegalStateException e) {
            System.err.println(e);
            return false;
        }
    }

    int registrarPedido(Connection con, Pedido p) throws SQLException {
        String sql = "INSERT INTO venta (numero_mesa, id_personal, fecha_hora, estado) VALUES (?, ?, ?, ?)";
        int id;
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getMesa().getNumeroMesa());
            ps.setInt(2, p.getMesero().getIdPersonal());
            ps.setTimestamp(3, Timestamp.valueOf(p.getFechaHora()));
            ps.setString(4, p.getEstado().name());
            ps.executeUpdate();
            try (ResultSet ids = ps.getGeneratedKeys()) {
                if (!ids.next()) {
                    throw new SQLException("No se obtuvo el identificador del pedido.");
                }
                id = ids.getInt(1);
            }
        }
        guardarDetalles(con, p, id);
        return id;
    }

    // Modificar
    public boolean modificarPedido(Pedido p) {
        Connection con = BaseDatos.conectar();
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
            guardarDetalles(con, p, p.getIdVenta());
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
        try (Connection con = BaseDatos.conectar()) {
            return buscarPedido(con, p);
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo consultar el detalle del pedido.", error);
        }
    }

    boolean buscarPedido(Connection con, Pedido p) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_PEDIDO + " WHERE v.id_venta = ?")) {
            ps.setInt(1, p.getIdVenta());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                Pedido encontrado = armarPedido(rs);
                p.setMesa(encontrado.getMesa());
                p.setMesero(encontrado.getMesero());
                p.setFechaHora(encontrado.getFechaHora());
                p.setEstado(encontrado.getEstado());
            }
        }
        String sql = "SELECT d.*, pl.nombre FROM detalle_venta d JOIN plato pl ON d.id_plato = pl.id_plato "
                + "WHERE d.id_venta = ? ORDER BY d.numero_linea";
        try (PreparedStatement psDet = con.prepareStatement(sql)) {
            psDet.setInt(1, p.getIdVenta());
            try (ResultSet rsDet = psDet.executeQuery()) {
                p.getDetalles().clear();
                while (rsDet.next()) {
                    Plato plato = new Plato(rsDet.getInt("id_plato"), rsDet.getString("nombre"),
                            rsDet.getDouble("precio_unitario"), null, true);
                    DetallePedido d = new DetallePedido(rsDet.getInt("numero_linea"), plato, rsDet.getInt("cantidad"));
                    d.setPrecioUnitario(rsDet.getDouble("precio_unitario"));
                    p.getDetalles().add(d);
                }
            }
        }
        return true;
    }

    // Listar por estado
    public List<Pedido> listarPedidosPorEstado(EstadoPedido... estados) {
        if (estados.length == 0) {
            return List.of();
        }
        String parametros = String.join(", ", Collections.nCopies(estados.length, "?"));
        String sql = SELECT_PEDIDO + " WHERE v.estado IN (" + parametros + ") ORDER BY v.fecha_hora, v.id_venta";
        List<Pedido> lista = new ArrayList<>();
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < estados.length; i++) {
                ps.setString(i + 1, estados[i].name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(armarPedido(rs));
                }
            }
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo cargar la lista de pedidos.", error);
        }
        return lista;
    }

    //STOCK-----------------------------------------------------------------------

    // Hay stock
    public boolean hayStock(Pedido p) {
        Connection con = BaseDatos.conectar();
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
        Usuario mesero = new Usuario(rs.getInt("id_personal"), Seguridad.leerNombre(rs.getString("nombre_completo")),
                rs.getString("usuario"), "", null, true);
        Pedido p = new Pedido(rs.getInt("id_venta"), mesa, mesero);
        p.setFechaHora(rs.getTimestamp("fecha_hora").toLocalDateTime());
        p.setEstado(EstadoPedido.valueOf(rs.getString("estado")));
        return p;
    }

    void modificarEstado(Connection con, Pedido pedido) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE venta SET estado = ? WHERE id_venta = ?")) {
            ps.setString(1, pedido.getEstado().name());
            ps.setInt(2, pedido.getIdVenta());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se actualizó el pedido.");
            }
        }
    }

    // Guardar detalles
    private void guardarDetalles(Connection con, Pedido p, int idVenta) throws SQLException {
        String sql = "INSERT INTO detalle_venta (id_venta, numero_linea, id_plato, cantidad, precio_unitario) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (DetallePedido d : p.getDetalles()) {
                ps.setInt(1, idVenta);
                ps.setInt(2, d.getNumeroLinea());
                ps.setInt(3, d.getPlato().getIdPlato());
                ps.setInt(4, d.getCantidad());
                ps.setDouble(5, d.getPrecioUnitario());
                ps.executeUpdate();
            }
        }
    }

    // Mover stock
    private boolean ajustarStock(Pedido p, String signo) {
        Connection con = BaseDatos.conectar();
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
