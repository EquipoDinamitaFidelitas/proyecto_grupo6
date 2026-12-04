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
import Modelo.Rol;
import Modelo.Usuario;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class VistaPreviaFormularios {

    private static final String VISTA_PREVIA = "Vista previa del restaurante";

    private final List<Mesa> mesas = new ArrayList<>(List.of(
            new Mesa(1, 4, EstadoMesa.OCUPADA), new Mesa(2, 2, EstadoMesa.OCUPADA), new Mesa(3, 4)));
    private final List<Categoria> categorias = new ArrayList<>(List.of(new Categoria(1, "Platos fuertes")));
    private final List<Ingrediente> ingredientes = new ArrayList<>(List.of(
            new Ingrediente(1, "Arroz", "g", 5000), new Ingrediente(2, "Frijoles", "g", 2500)));
    private final List<Plato> platos = new ArrayList<>(List.of(
            new Plato(1, "Casado", 3200, categorias.get(0), true),
            new Plato(2, "Arroz con pollo", 3500, categorias.get(0), true)));
    private final List<Promocion> promociones = List.of(new Promocion(1, "Promocion familiar", 10, true));
    private final Usuario mesero = new Usuario(1, "Mesero de ejemplo", "mesero", "", Rol.MESERO, true);
    private final List<Pedido> pedidos = new ArrayList<>();
    private final List<Factura> facturas = new ArrayList<>();

    private VistaPreviaFormularios() {
        ejemplo(mesas.get(0), platos.get(0), EstadoPedido.ENTREGADO);
        ejemplo(mesas.get(1), platos.get(1), EstadoPedido.RECIBIDO);
        Pedido pagado = ejemplo(mesas.get(2), platos.get(0), EstadoPedido.ENTREGADO);
        Factura factura = new Factura("1", pagado);
        if (factura.pagar()) {
            facturas.add(factura);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UIManager.put("OptionPane.okButtonText", "Aceptar");
            UIManager.put("OptionPane.cancelButtonText", "Cancelar");
            new VistaPreviaFormularios().abrir();
        });
    }

    private void abrir() {
        while (true) {
            int opcion = FormulariosRestaurante.menu(VISTA_PREVIA, "Elige un formulario o un menu por rol.",
                    "Inicio de sesión", "Administrador", "Mesero", "Cocina", "Caja", "Salir");
            switch (opcion) {
                case 0 -> inicioSesion();
                case 1 -> administrador();
                case 2 -> mesero();
                case 3 -> cocina();
                case 4 -> caja();
                default -> {
                    return;
                }
            }
        }
    }

    private void inicioSesion() {
        FormulariosRestaurante.Credenciales datos = FormulariosRestaurante.inicioSesion();
        if (datos != null) {
            Arrays.fill(datos.contrasena(), '\0');
            FormulariosRestaurante.mostrar(VISTA_PREVIA,
                    "Formulario completado. En el menu inicial puedes abrir la vista de cada rol.");
        }
    }

    private void administrador() {
        while (true) {
            int opcion = FormulariosRestaurante.menu("Administrador", "Registros e inventario",
                    "Mesa", "Categoría", "Ingrediente", "Plato", "Personal", "Receta", "Inventario", "Volver");
            switch (opcion) {
                case 0 -> registrarMesa();
                case 1 -> {
                    Categoria categoria = FormulariosRestaurante.registroCategoria();
                    if (categoria != null) {
                        categoria.setId(categorias.size() + 1);
                        categorias.add(categoria);
                        registrado();
                    }
                }
                case 2 -> {
                    Ingrediente ingrediente = FormulariosRestaurante.registroIngrediente();
                    if (ingrediente != null) {
                        ingrediente.setIdIngrediente(ingredientes.size() + 1);
                        ingredientes.add(ingrediente);
                        registrado();
                    }
                }
                case 3 -> {
                    Plato plato = FormulariosRestaurante.registroPlato(categorias);
                    if (plato != null) {
                        plato.setIdPlato(platos.size() + 1);
                        platos.add(plato);
                        registrado();
                    }
                }
                case 4 -> {
                    Usuario personal = FormulariosRestaurante.registroPersonal();
                    if (personal != null) {
                        personal.setContrasena("");
                        FormulariosRestaurante.mostrar(VISTA_PREVIA, "Formulario de personal completado.");
                    }
                }
                case 5 -> {
                    if (FormulariosRestaurante.agregarIngredienteAReceta(platos, ingredientes) != null) {
                        FormulariosRestaurante.mostrar(VISTA_PREVIA, "Formulario de receta completado.");
                    }
                }
                case 6 -> FormulariosRestaurante.inventario(ingredientes);
                default -> {
                    return;
                }
            }
        }
    }

    private void registrarMesa() {
        Mesa mesa = FormulariosRestaurante.registroMesa();
        if (mesa == null) {
            return;
        }
        for (Mesa registrada : mesas) {
            if (registrada.getNumeroMesa() == mesa.getNumeroMesa()) {
                FormulariosRestaurante.mostrar(VISTA_PREVIA, "Ya existe una mesa con ese numero.");
                return;
            }
        }
        mesas.add(mesa);
        registrado();
    }

    private void mesero() {
        while (true) {
            int opcion = FormulariosRestaurante.menu("Mesero", "Pedidos de las mesas",
                    "Nuevo pedido", "Entregar pedido", "Volver");
            switch (opcion) {
                case 0 -> {
                    Pedido pedido = FormulariosRestaurante.registroPedido(mesero, mesas, platos);
                    if (pedido != null) {
                        pedido.setIdVenta(pedidos.size() + 1);
                        pedido.getMesa().cambiarEstado(EstadoMesa.OCUPADA);
                        pedidos.add(pedido);
                        FormulariosRestaurante.mostrar(VISTA_PREVIA,
                                "El pedido #" + pedido.getIdVenta() + " ya aparece en Cocina.");
                    }
                }
                case 1 -> cambiarEstado(FormulariosRestaurante.entrega(pedidos));
                default -> {
                    return;
                }
            }
        }
    }

    private void cocina() {
        while (true) {
            int opcion = FormulariosRestaurante.menu("Cocina", "Pedidos e ingredientes",
                    "Ver pedidos", "Ver inventario", "Volver");
            switch (opcion) {
                case 0 -> cambiarEstado(FormulariosRestaurante.cocina(pedidos));
                case 1 -> FormulariosRestaurante.inventario(ingredientes);
                default -> {
                    return;
                }
            }
        }
    }

    private void caja() {
        while (true) {
            int opcion = FormulariosRestaurante.menu("Caja", "Cuentas, cierre y reportes",
                    "Cuenta por mesa", "Cerrar mesa", "Platos vendidos", "Ventas diarias", "Volver");
            switch (opcion) {
                case 0 -> cobrar();
                case 1 -> {
                    Mesa mesa = FormulariosRestaurante.cierreMesa(mesas, pedidos);
                    if (mesa != null) {
                        mesa.cambiarEstado(EstadoMesa.DISPONIBLE);
                        FormulariosRestaurante.mostrar(VISTA_PREVIA, "La mesa esta disponible.");
                    }
                }
                case 2 -> reporte(true);
                case 3 -> reporte(false);
                default -> {
                    return;
                }
            }
        }
    }

    private void cobrar() {
        List<Factura> cuenta = FormulariosRestaurante.cuentaMesa(mesas, pedidos, promociones);
        if (cuenta.isEmpty()) {
            return;
        }
        for (Factura factura : cuenta) {
            factura.setIdFactura(String.valueOf(facturas.size() + 1));
            if (factura.pagar()) {
                facturas.add(factura);
            }
        }
        FormulariosRestaurante.mostrar(VISTA_PREVIA, "Cuenta pagada en la vista previa.");
    }

    private void reporte(boolean porPlato) {
        String titulo = porPlato ? "Platos vendidos" : "Ventas diarias";
        LocalDate fecha = FormulariosRestaurante.fechaReporte(titulo);
        if (fecha == null) {
            return;
        }
        List<Factura> delDia = facturas.stream()
                .filter(factura -> factura.getFechaEmision().toLocalDate().equals(fecha)).toList();
        StringBuilder resultado = new StringBuilder();
        if (porPlato) {
            Map<String, Long> cantidades = new TreeMap<>();
            for (Factura factura : delDia) {
                for (DetallePedido detalle : factura.getPedido().getDetalles()) {
                    cantidades.merge(detalle.getPlato().getNombre(), (long) detalle.getCantidad(), Long::sum);
                }
            }
            cantidades.forEach((plato, cantidad) -> resultado.append(plato).append("  ·  ")
                    .append(cantidad).append(" unidades\n"));
        } else if (!delDia.isEmpty()) {
            double total = delDia.stream().mapToDouble(Factura::getTotalNeto).sum();
            resultado.append(String.format("Facturas pagadas: %d%nTotal de ventas: %,.2f", delDia.size(), total));
        }
        FormulariosRestaurante.mostrarReporte(titulo, fecha, resultado.toString());
    }

    private Pedido ejemplo(Mesa mesa, Plato plato, EstadoPedido estado) {
        Pedido pedido = new Pedido(pedidos.size() + 1, mesa, mesero);
        pedido.agregarPlato(plato, 1);
        pedido.setEstado(estado);
        pedidos.add(pedido);
        return pedido;
    }

    private static void cambiarEstado(FormulariosRestaurante.CambioPedido cambio) {
        if (cambio != null && cambio.pedido().cambiarEstado(cambio.estado())) {
            FormulariosRestaurante.mostrar(VISTA_PREVIA, "Estado del pedido actualizado.");
        }
    }

    private static void registrado() {
        FormulariosRestaurante.mostrar(VISTA_PREVIA, "Registro agregado a los datos de ejemplo.");
    }
}
