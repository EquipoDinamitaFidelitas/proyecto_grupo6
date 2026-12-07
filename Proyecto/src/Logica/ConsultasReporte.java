package Logica;

import Datos.BaseDatos;
import Modelo.DetallePedido;
import Modelo.Factura;
import Modelo.Pedido;
import Modelo.Plato;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConsultasReporte {

    // Total del día
    public double totalDelDia(LocalDate fecha) {
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return 0;
        }
        String sql = "SELECT SUM(total_neto) AS total FROM factura WHERE estado = 'PAGADA' AND DATE(fecha_emision) = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDate(1, Date.valueOf(fecha));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
            return 0;
        } catch (SQLException e) {
            System.err.println(e);
            return 0;
        } finally {
            cerrar(con);
        }
    }

    // Ventas del día
    public List<Factura> ventasDelDia(LocalDate fecha) {
        List<Factura> lista = new ArrayList<>();
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return lista;
        }
        String sql = "SELECT * FROM factura WHERE estado = 'PAGADA' AND DATE(fecha_emision) = ? ORDER BY fecha_emision";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDate(1, Date.valueOf(fecha));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Factura f = new Factura(rs.getInt("id_factura"), new Pedido(rs.getInt("id_venta"), null, null));
                f.setFechaEmision(rs.getTimestamp("fecha_emision").toLocalDateTime());
                f.setMontoBruto(rs.getDouble("monto_bruto"));
                f.setDescuento(rs.getDouble("descuento"));
                f.setSubtotal(rs.getDouble("subtotal"));
                f.setImpuesto(rs.getDouble("impuesto"));
                f.setTotalNeto(rs.getDouble("total_neto"));
                f.setEstado(rs.getString("estado"));
                lista.add(f);
            }
        } catch (SQLException e) {
            System.err.println(e);
        } finally {
            cerrar(con);
        }
        return lista;
    }

    // Platos vendidos
    public List<DetallePedido> platosVendidos() {
        List<DetallePedido> lista = new ArrayList<>();
        Connection con = BaseDatos.conectar();
        if (con == null) {
            return lista;
        }
        String sql = "SELECT pl.id_plato, pl.nombre, pl.precio, SUM(d.cantidad) AS vendidos "
                + "FROM detalle_venta d "
                + "JOIN venta v ON d.id_venta = v.id_venta "
                + "JOIN plato pl ON d.id_plato = pl.id_plato "
                + "WHERE v.estado = 'FACTURADO' "
                + "GROUP BY pl.id_plato, pl.nombre, pl.precio ORDER BY vendidos DESC";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            int posicion = 1;
            while (rs.next()) {
                Plato plato = new Plato(rs.getInt("id_plato"), rs.getString("nombre"), rs.getDouble("precio"), null, true);
                lista.add(new DetallePedido(posicion, plato, rs.getInt("vendidos")));
                posicion++;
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
