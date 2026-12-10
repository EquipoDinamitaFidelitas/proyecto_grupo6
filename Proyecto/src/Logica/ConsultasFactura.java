package Logica;

import Datos.BaseDatos;
import Modelo.EstadoPedido;
import Modelo.Factura;
import Modelo.Pedido;
import Modelo.Promocion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ConsultasFactura {

    // Registrar
    public boolean registrarFactura(Factura f) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        try {
            return registrarFactura(f, con);
        } finally {
            cerrar(con);
        }
    }

    public boolean cobrarPedido(Factura factura) {
        Pedido pedido = factura.getPedido();
        if (pedido.getEstado() != EstadoPedido.ENTREGADO || pedido.getDetalles().isEmpty()) {
            return false;
        }
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        boolean cobrado = false;
        try {
            con.prepareStatement("START TRANSACTION").execute();
            String sql = "UPDATE venta SET estado = ? WHERE id_venta = ? AND estado = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, EstadoPedido.FACTURADO.name());
            ps.setInt(2, pedido.getIdVenta());
            ps.setString(3, EstadoPedido.ENTREGADO.name());
            if (ps.executeUpdate() != 1 || !factura.pagar() || !registrarFactura(factura, con)) {
                return false;
            }
            con.prepareStatement("COMMIT").execute();
            cobrado = true;
            return true;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            if (!cobrado) {
                deshacer(con);
                pedido.setEstado(EstadoPedido.ENTREGADO);
                factura.setEstado("PENDIENTE");
                factura.setFechaEmision(null);
                factura.setIdFactura(0);
            }
            cerrar(con);
        }
    }

    private boolean registrarFactura(Factura f, Connection con) {
        if (f.getFechaEmision() == null) {
            f.setFechaEmision(LocalDateTime.now());
        }
        String sql = "INSERT INTO factura (id_venta, id_promocion, fecha_emision, monto_bruto, descuento, "
                + "subtotal, impuesto, total_neto, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, f.getPedido().getIdVenta());
            if (f.getPromocion() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, f.getPromocion().getIdPromocion());
            }
            ps.setTimestamp(3, Timestamp.valueOf(f.getFechaEmision()));
            ps.setDouble(4, f.getMontoBruto());
            ps.setDouble(5, f.getDescuento());
            ps.setDouble(6, f.getSubtotal());
            ps.setDouble(7, f.getImpuesto());
            ps.setDouble(8, f.getTotalNeto());
            ps.setString(9, f.getEstado());
            ps.executeUpdate();
            f.setIdFactura(ultimoId(con));
            return f.getIdFactura() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        }
    }

    // Modificar
    public boolean modificarFactura(Factura f) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "UPDATE factura SET id_promocion = ?, monto_bruto = ?, descuento = ?, subtotal = ?, "
                + "impuesto = ?, total_neto = ?, estado = ? WHERE id_factura = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            if (f.getPromocion() == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, f.getPromocion().getIdPromocion());
            }
            ps.setDouble(2, f.getMontoBruto());
            ps.setDouble(3, f.getDescuento());
            ps.setDouble(4, f.getSubtotal());
            ps.setDouble(5, f.getImpuesto());
            ps.setDouble(6, f.getTotalNeto());
            ps.setString(7, f.getEstado());
            ps.setInt(8, f.getIdFactura());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Eliminar
    public boolean eliminarFactura(Factura f) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "DELETE FROM factura WHERE id_factura = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, f.getIdFactura());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // Buscar
    public boolean buscarFactura(Factura f) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return false;
        }
        String sql = "SELECT * FROM factura WHERE id_factura = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, f.getIdFactura());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                llenar(f, rs);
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
    public List<Factura> listarFacturas() {
        List<Factura> lista = new ArrayList<>();
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return lista;
        }
        String sql = "SELECT * FROM factura ORDER BY fecha_emision";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Factura f = new Factura(rs.getInt("id_factura"), new Pedido(0, null, null));
                llenar(f, rs);
                lista.add(f);
            }
        } catch (SQLException e) {
            System.err.println(e);
        } finally {
            cerrar(con);
        }
        return lista;
    }

    //AUXILIARES------------------------------------------------------------------

    // Llenar
    private void llenar(Factura f, ResultSet rs) throws SQLException {
        f.setPedido(new Pedido(rs.getInt("id_venta"), null, null));
        int idPromocion = rs.getInt("id_promocion");
        if (idPromocion != 0) {
            f.setPromocion(new Promocion(idPromocion, "", 0, true));
        }
        f.setFechaEmision(rs.getTimestamp("fecha_emision").toLocalDateTime());
        f.setMontoBruto(rs.getDouble("monto_bruto"));
        f.setDescuento(rs.getDouble("descuento"));
        f.setSubtotal(rs.getDouble("subtotal"));
        f.setImpuesto(rs.getDouble("impuesto"));
        f.setTotalNeto(rs.getDouble("total_neto"));
        f.setEstado(rs.getString("estado"));
    }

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
