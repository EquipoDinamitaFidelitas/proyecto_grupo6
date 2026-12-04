package Formularios;

import Modelo.Categoria;
import Modelo.DetallePedido;
import Modelo.EstadoMesa;
import Modelo.EstadoPedido;
import Modelo.Factura;
import Modelo.Ingrediente;
import Modelo.Mesa;
import Modelo.Pedido;
import Modelo.Plato;
import Modelo.Promocion;
import Modelo.Receta;
import Modelo.Rol;
import Modelo.Usuario;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.swing.SwingUtilities;

public final class VistaPreviaFormularios {

    final List<Mesa> mesas = new ArrayList<>(List.of(
            new Mesa(1, 4, EstadoMesa.OCUPADA), new Mesa(2, 2, EstadoMesa.OCUPADA), new Mesa(3, 4)));
    final List<Categoria> categorias = new ArrayList<>(List.of(new Categoria(1, "Platos fuertes")));
    final List<Ingrediente> ingredientes = new ArrayList<>(List.of(
            new Ingrediente(1, "Arroz", "g", 5000), new Ingrediente(2, "Frijoles", "g", 2500)));
    final List<Plato> platos = new ArrayList<>(List.of(new Plato(1, "Casado", 3200, categorias.get(0), true),
            new Plato(2, "Arroz con pollo", 3500, categorias.get(0), true)));
    final List<Promocion> promociones = new ArrayList<>(List.of(new Promocion(1, "Promocion familiar", 10, true)));
    final Usuario mesero = new Usuario(1, "Mesero de ejemplo", "mesero", "", Rol.MESERO, true);
    final List<Usuario> usuarios = new ArrayList<>(List.of(mesero));
    final List<Pedido> pedidos = new ArrayList<>();
    private final List<Factura> facturas = new ArrayList<>();
    private final Map<Pedido, Map<Ingrediente, Double>> reservas = new HashMap<>();

    private VistaPreviaFormularios() {
        platos.get(0).agregarIngrediente(ingredientes.get(0), 150);
        platos.get(0).agregarIngrediente(ingredientes.get(1), 80);
        platos.get(1).agregarIngrediente(ingredientes.get(0), 200);
        pedidoEjemplo(mesas.get(0), platos.get(0), EstadoPedido.ENTREGADO);
        pedidoEjemplo(mesas.get(1), platos.get(1), EstadoPedido.RECIBIDO);
        Pedido pagado = pedidoEjemplo(mesas.get(2), platos.get(0), EstadoPedido.ENTREGADO);
        cobrar(List.of(new Factura(0, pagado)));
        mesas.get(2).cambiarEstado(EstadoMesa.DISPONIBLE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(VistaPreviaFormularios::abrir);
    }

    static void abrir() {
        new VentanaPrincipal(new FormulariosRestaurante(new VistaPreviaFormularios()), null).setVisible(true);
    }

    boolean registrarMesa(Mesa mesa) {
        if (mesas.stream().anyMatch(registrada -> registrada.getNumeroMesa() == mesa.getNumeroMesa())) {
            return false;
        }
        return mesas.add(mesa);
    }

    boolean registrarUsuario(Usuario usuario) {
        String nombre = usuario.getUsuario();
        if (usuarios.stream().anyMatch(persona -> nombre.equalsIgnoreCase(persona.getUsuario()))) {
            return false;
        }
        usuario.setIdPersonal(usuarios.stream().mapToInt(Usuario::getIdPersonal).max().orElse(0) + 1);
        usuario.setContrasena(Logica.Seguridad.cifrar(usuario.getContrasena()));
        return usuarios.add(usuario);
    }

    void registrarPedido(Pedido pedido) {
        if (pedido.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un plato.");
        }
        Map<Ingrediente, Double> consumo = consumo(pedido);
        for (Map.Entry<Ingrediente, Double> entrada : consumo.entrySet()) {
            if (!entrada.getKey().hayStock(entrada.getValue())) {
                throw new IllegalArgumentException("Stock insuficiente de " + entrada.getKey().getNombre() + ".");
            }
        }
        pedido.setIdVenta(pedidos.size() + 1);
        pedido.getMesa().cambiarEstado(EstadoMesa.OCUPADA);
        consumo.forEach(Ingrediente::descontarStock);
        reservas.put(pedido, consumo);
        pedidos.add(pedido);
    }

    void cambiarEstado(Pedido pedido, EstadoPedido destino) {
        if (!pedido.cambiarEstado(destino)) {
            throw new IllegalArgumentException(destino == EstadoPedido.CANCELADO
                    ? "Solo se puede cancelar un pedido recibido." : "El pedido cambió de estado. Actualiza la lista.");
        }
        if (destino == EstadoPedido.CANCELADO) {
            Map<Ingrediente, Double> cantidades = reservas.remove(pedido);
            if (cantidades != null) {
                cantidades.forEach(Ingrediente::agregarStock);
            }
        }
    }

    boolean puedeEliminarIngrediente(Ingrediente ingrediente) {
        return platos.stream().flatMap(plato -> plato.getRecetas().stream())
                .noneMatch(receta -> receta.getIngrediente() == ingrediente)
                && reservas.values().stream().noneMatch(reserva -> reserva.containsKey(ingrediente));
    }

    boolean puedeEliminarPlato(Plato plato) {
        return pedidos.stream().flatMap(pedido -> pedido.getDetalles().stream())
                .noneMatch(detalle -> detalle.getPlato() == plato);
    }

    boolean puedeEliminarPromocion(Promocion promocion) {
        return facturas.stream().noneMatch(factura -> factura.getPromocion() == promocion);
    }

    private Map<Ingrediente, Double> consumo(Pedido pedido) {
        Map<Ingrediente, Double> consumo = new HashMap<>();
        for (DetallePedido detalle : pedido.getDetalles()) {
            if (!detalle.getPlato().isDisponible() || detalle.getPlato().getRecetas().isEmpty()) {
                throw new IllegalArgumentException("El plato " + detalle.getPlato().getNombre()
                        + " debe estar disponible y tener una receta.");
            }
            for (Receta receta : detalle.getPlato().getRecetas()) {
                double cantidad = receta.getCantidadPorPlato() * detalle.getCantidad();
                consumo.merge(receta.getIngrediente(), cantidad, Double::sum);
            }
        }
        return consumo;
    }

    void cobrar(List<Factura> cuenta) {
        for (Factura factura : cuenta) {
            if (factura.getPedido().getEstado() != EstadoPedido.ENTREGADO) {
                throw new IllegalArgumentException("Actualiza la cuenta antes de cobrar.");
            }
            if (factura.getPromocion() != null && (!factura.getPromocion().isActiva()
                    || !promociones.contains(factura.getPromocion()))) {
                throw new IllegalArgumentException("La promoción cambió. Vuelve a calcular la cuenta.");
            }
        }
        for (Factura factura : cuenta) {
            factura.setIdFactura(facturas.size() + 1);
            factura.pagar();
            reservas.remove(factura.getPedido());
            facturas.add(factura);
        }
    }

    List<Factura> ventasDelDia(LocalDate fecha) {
        return facturas.stream().filter(factura -> factura.getFechaEmision().toLocalDate().equals(fecha)).toList();
    }

    List<DetallePedido> platosVendidos() {
        Map<Integer, DetallePedido> cantidades = new TreeMap<>();
        for (Factura factura : facturas) {
            for (DetallePedido detalle : factura.getPedido().getDetalles()) {
                int id = detalle.getPlato().getIdPlato();
                DetallePedido vendido = cantidades.get(id);
                if (vendido == null) {
                    cantidades.put(id, new DetallePedido(1, detalle.getPlato(), detalle.getCantidad()));
                } else {
                    vendido.sumarCantidad(detalle.getCantidad());
                }
            }
        }
        return new ArrayList<>(cantidades.values());
    }

    private Pedido pedidoEjemplo(Mesa mesa, Plato plato, EstadoPedido estado) {
        Pedido pedido = new Pedido(0, mesa, mesero);
        pedido.agregarPlato(plato, 1);
        registrarPedido(pedido);
        pedido.setEstado(estado);
        return pedido;
    }
}
