package Logica;

import Datos.BaseDatos;
import Modelo.DetallePedido;
import Modelo.EstadoMesa;
import Modelo.EstadoPedido;
import Modelo.Factura;
import Modelo.Pedido;
import Modelo.Plato;
import Modelo.Promocion;
import Modelo.Receta;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class OperacionesRestaurante {

    private final ConsultasPedido pedidos = new ConsultasPedido();
    private final ConsultasFactura facturas = new ConsultasFactura();
    private final ConsultasPlato platos = new ConsultasPlato();

    public void enviarPedido(Pedido pedido) {
        if (pedido.getIdVenta() != 0 || pedido.getEstado() != EstadoPedido.RECIBIDO
                || pedido.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe ser nuevo y tener al menos un plato.");
        }
        int numeroMesa = pedido.getMesa().getNumeroMesa();
        int id = transaccion(con -> {
            bloquearMesa(con, numeroMesa);
            Map<Integer, BigDecimal> consumo = consumoDelPedido(con, pedido, true);
            int nuevo = pedidos.registrarPedido(con, pedido);
            descontarStock(con, nuevo, consumo);
            guardarEstadoMesa(con, numeroMesa, EstadoMesa.OCUPADA);
            return nuevo;
        });
        pedido.setIdVenta(id);
        pedido.getMesa().cambiarEstado(EstadoMesa.OCUPADA);
    }

    public void cambiarEstado(int id, EstadoPedido destino) {
        if (destino == EstadoPedido.FACTURADO) {
            throw new IllegalArgumentException("El pedido debe cobrarse desde caja.");
        }
        transaccion(con -> {
            Pedido pedido = cargarPedidoBloqueado(con, id);
            if (!pedido.cambiarEstado(destino)) {
                throw new IllegalArgumentException(destino == EstadoPedido.CANCELADO
                        ? "Solo se puede cancelar un pedido recibido." : "El pedido cambió de estado. Actualiza la lista.");
            }
            if (destino == EstadoPedido.CANCELADO) {
                reintegrarStock(con, id);
            }
            pedidos.modificarEstado(con, pedido);
            return null;
        });
    }

    public List<Factura> cobrarMesa(int mesa, List<Factura> cuenta) {
        if (cuenta.isEmpty()) {
            throw new IllegalArgumentException("Calcula la cuenta antes de cobrar.");
        }
        Map<Integer, Factura> calculadas = new HashMap<>();
        for (Factura factura : cuenta) {
            if (calculadas.put(factura.getPedido().getIdVenta(), factura) != null) {
                throw new IllegalArgumentException("Vuelve a calcular la cuenta de la mesa.");
            }
        }
        return transaccion(con -> {
            bloquearMesa(con, mesa);
            List<Integer> abiertos = pedidosAbiertos(con, mesa, true);
            if (abiertos.isEmpty() || abiertos.size() != calculadas.size() || !calculadas.keySet().containsAll(abiertos)) {
                throw new IllegalArgumentException("Los pedidos de la mesa cambiaron. Vuelve a calcular la cuenta.");
            }
            List<Factura> pagadas = new ArrayList<>();
            for (int id : abiertos) {
                Pedido pedido = cargarPedido(con, id);
                if (pedido.getDetalles().isEmpty()) {
                    throw new IllegalArgumentException("El pedido " + id + " no tiene platos registrados.");
                }
                Factura factura = prepararFactura(con, pedido, calculadas.get(id));
                if (!factura.pagar()) {
                    throw new IllegalArgumentException("El pedido ya no está listo para cobrar.");
                }
                if (leerReserva(con, id).isEmpty()) {
                    // Los pedidos anteriores a las reservas se descuentan al facturarlos.
                    descontarStock(con, id, consumoDelPedido(con, pedido, false));
                }
                factura.setIdFactura(facturas.registrarFactura(con, factura));
                pedidos.modificarEstado(con, pedido);
                borrarReserva(con, id);
                pagadas.add(factura);
            }
            return pagadas;
        });
    }

    public void liberarMesa(int mesa) {
        transaccion(con -> {
            bloquearMesa(con, mesa);
            if (!pedidosAbiertos(con, mesa, false).isEmpty()) {
                throw new IllegalArgumentException("Entrega y cobra los pedidos pendientes antes de cerrar la mesa.");
            }
            guardarEstadoMesa(con, mesa, EstadoMesa.DISPONIBLE);
            return null;
        });
    }

    public boolean modificarCapacidad(int mesa, int capacidad) {
        return transaccion(con -> {
            bloquearMesa(con, mesa);
            try (PreparedStatement ps = con.prepareStatement("UPDATE mesa SET capacidad = ? WHERE numero_mesa = ?")) {
                ps.setInt(1, capacidad);
                ps.setInt(2, mesa);
                ps.executeUpdate();
                return true;
            }
        });
    }

    public boolean agregarStock(int ingrediente, double cantidad) {
        if (!Double.isFinite(cantidad) || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        return transaccion(con -> {
            String sql = "UPDATE ingrediente SET cantidad_stock = cantidad_stock + ? WHERE id_ingrediente = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setBigDecimal(1, BigDecimal.valueOf(cantidad));
                ps.setInt(2, ingrediente);
                return ps.executeUpdate() == 1;
            }
        });
    }

    public boolean registrarPlatoConReceta(Plato plato) {
        if (plato.getRecetas().isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un ingrediente a la receta.");
        }
        int id = transaccion(con -> {
            int nuevo = platos.registrarPlato(con, plato);
            agregarIngredientes(con, nuevo, plato.getRecetas());
            return nuevo;
        });
        plato.setIdPlato(id);
        return true;
    }

    public boolean agregarIngredientesAReceta(int idPlato, List<Receta> nuevos) {
        return transaccion(con -> {
            bloquearPlato(con, idPlato, false);
            agregarIngredientes(con, idPlato, nuevos);
            return true;
        });
    }

    private void agregarIngredientes(Connection con, int idPlato, List<Receta> receta) throws SQLException {
        for (Receta renglon : receta) {
            platos.agregarIngrediente(con, idPlato, renglon.getIngrediente().getIdIngrediente(),
                    renglon.getCantidadPorPlato());
        }
    }

    private static void bloquearMesa(Connection con, int numero) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT numero_mesa FROM mesa WHERE numero_mesa = ? FOR UPDATE")) {
            ps.setInt(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("La mesa ya no está registrada.");
                }
            }
        }
    }

    private static void guardarEstadoMesa(Connection con, int numero, EstadoMesa estado) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE mesa SET estado = ? WHERE numero_mesa = ?")) {
            ps.setString(1, estado.name());
            ps.setInt(2, numero);
            ps.executeUpdate();
        }
    }

    private static List<Integer> pedidosAbiertos(Connection con, int mesa, boolean paraCobrar) throws SQLException {
        String sql = "SELECT id_venta, estado FROM venta WHERE numero_mesa = ? "
                + "AND estado IN ('RECIBIDO', 'EN_PREPARACION', 'LISTO', 'ENTREGADO') ORDER BY id_venta FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, mesa);
            List<Integer> ids = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (paraCobrar && !EstadoPedido.ENTREGADO.name().equals(rs.getString("estado"))) {
                        throw new IllegalArgumentException("Entrega todos los pedidos antes de cobrar.");
                    }
                    ids.add(rs.getInt("id_venta"));
                }
            }
            return ids;
        }
    }

    private Pedido cargarPedidoBloqueado(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT id_venta FROM venta WHERE id_venta = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("No se encontró el pedido.");
                }
            }
        }
        return cargarPedido(con, id);
    }

    private Pedido cargarPedido(Connection con, int id) throws SQLException {
        Pedido pedido = new Pedido(id, null, null);
        if (!pedidos.buscarPedido(con, pedido)) {
            throw new IllegalArgumentException("No se encontró el pedido.");
        }
        return pedido;
    }

    private static Factura prepararFactura(Connection con, Pedido pedido, Factura propuesta) throws SQLException {
        Factura factura = new Factura(0, pedido);
        Promocion seleccionada = propuesta.getPromocion();
        if (seleccionada != null) {
            String sql = "SELECT nombre, porcentaje_descuento FROM promocion WHERE id_promocion = ? AND activa = 1 FOR UPDATE";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, seleccionada.getIdPromocion());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getDouble("porcentaje_descuento") != seleccionada.getPorcentajeDescuento()) {
                        throw new IllegalArgumentException("La promoción cambió. Vuelve a calcular la cuenta.");
                    }
                    factura.aplicarPromocion(new Promocion(seleccionada.getIdPromocion(), rs.getString("nombre"),
                            seleccionada.getPorcentajeDescuento(), true));
                }
            }
        }
        if (factura.getTotalNeto() != propuesta.getTotalNeto()) {
            throw new IllegalArgumentException("El total de un pedido cambió. Vuelve a calcular la cuenta.");
        }
        return factura;
    }

    private static Map<Integer, BigDecimal> consumoDelPedido(Connection con, Pedido pedido, boolean nuevo) throws SQLException {
        Map<Integer, Integer> cantidades = new TreeMap<>();
        for (DetallePedido detalle : pedido.getDetalles()) {
            cantidades.merge(detalle.getPlato().getIdPlato(), detalle.getCantidad(), Math::addExact);
        }
        Map<Integer, BigDecimal> consumo = new TreeMap<>();
        String sql = "SELECT id_ingrediente, cantidad_por_plato FROM plato_ingrediente WHERE id_plato = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Map.Entry<Integer, Integer> entrada : cantidades.entrySet()) {
                bloquearPlato(con, entrada.getKey(), nuevo);
                ps.setInt(1, entrada.getKey());
                try (ResultSet rs = ps.executeQuery()) {
                    boolean encontrado = false;
                    while (rs.next()) {
                        BigDecimal porcion = rs.getBigDecimal("cantidad_por_plato");
                        if (porcion.signum() <= 0) {
                            throw new IllegalArgumentException("La receta del plato #" + entrada.getKey() + " tiene una cantidad inválida.");
                        }
                        consumo.merge(rs.getInt("id_ingrediente"),
                                porcion.multiply(BigDecimal.valueOf(entrada.getValue())), BigDecimal::add);
                        encontrado = true;
                    }
                    if (nuevo && !encontrado) {
                        throw new IllegalArgumentException("Falta registrar la receta del plato #" + entrada.getKey() + ".");
                    }
                }
            }
        }
        return consumo;
    }

    private static void bloquearPlato(Connection con, int id, boolean requiereDisponible) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT nombre, disponible FROM plato WHERE id_plato = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("No se encontró el plato.");
                }
                if (requiereDisponible && !rs.getBoolean("disponible")) {
                    throw new IllegalArgumentException("El plato " + rs.getString("nombre") + " ya no está disponible.");
                }
            }
        }
    }

    private static void descontarStock(Connection con, int id, Map<Integer, BigDecimal> consumo) throws SQLException {
        String sqlStock = "UPDATE ingrediente SET cantidad_stock = cantidad_stock - ? "
                + "WHERE id_ingrediente = ? AND cantidad_stock >= ?";
        String sqlReserva = "INSERT INTO reserva_ingrediente (id_venta, id_ingrediente, cantidad) VALUES (?, ?, ?)";
        try (PreparedStatement stock = con.prepareStatement(sqlStock);
                PreparedStatement reserva = con.prepareStatement(sqlReserva)) {
            for (Map.Entry<Integer, BigDecimal> entrada : consumo.entrySet()) {
                stock.setBigDecimal(1, entrada.getValue());
                stock.setInt(2, entrada.getKey());
                stock.setBigDecimal(3, entrada.getValue());
                if (stock.executeUpdate() != 1) {
                    throw new IllegalArgumentException("Stock insuficiente para el ingrediente #" + entrada.getKey() + ".");
                }
                reserva.setInt(1, id);
                reserva.setInt(2, entrada.getKey());
                reserva.setBigDecimal(3, entrada.getValue());
                reserva.executeUpdate();
            }
        }
    }

    private static Map<Integer, BigDecimal> leerReserva(Connection con, int id) throws SQLException {
        String sql = "SELECT id_ingrediente, cantidad FROM reserva_ingrediente WHERE id_venta = ? ORDER BY id_ingrediente";
        Map<Integer, BigDecimal> cantidades = new TreeMap<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cantidades.put(rs.getInt(1), rs.getBigDecimal(2));
                }
            }
        }
        return cantidades;
    }

    private static void reintegrarStock(Connection con, int id) throws SQLException {
        String sql = "UPDATE ingrediente SET cantidad_stock = cantidad_stock + ? WHERE id_ingrediente = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Map.Entry<Integer, BigDecimal> entrada : leerReserva(con, id).entrySet()) {
                ps.setBigDecimal(1, entrada.getValue());
                ps.setInt(2, entrada.getKey());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No se pudo devolver un ingrediente al inventario.");
                }
            }
        }
        borrarReserva(con, id);
    }

    private static void borrarReserva(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM reserva_ingrediente WHERE id_venta = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @FunctionalInterface
    interface Trabajo<T> {
        T ejecutar(Connection con) throws SQLException;
    }

    static <T> T transaccion(Trabajo<T> trabajo) {
        try (Connection con = BaseDatos.conectar()) {
            if (con == null) {
                throw new IllegalStateException("No hay conexión con la base de datos.");
            }
            con.setAutoCommit(false);
            try {
                T resultado = trabajo.ejecutar(con);
                con.commit();
                return resultado;
            } catch (SQLException | RuntimeException error) {
                try {
                    con.rollback();
                } catch (SQLException rollback) {
                    error.addSuppressed(rollback);
                }
                throw error;
            }
        } catch (SQLException error) {
            System.err.println(error);
            if ("42S02".equals(error.getSQLState())) {
                throw new IllegalStateException("La base de datos requiere el script actualizar_reservas.sql.", error);
            }
            throw new IllegalStateException("No se pudo completar la operación en la base de datos.", error);
        }
    }
}
