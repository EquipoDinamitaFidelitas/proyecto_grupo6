package Formularios;

import Logica.ConsultasCategoria;
import Logica.ConsultasIngrediente;
import Logica.ConsultasMesa;
import Logica.ConsultasPlato;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public final class FormulariosRestaurante {

    private FormulariosRestaurante() {
    }

    public record Credenciales(String usuario, char[] contrasena) {
    }

    public record CambioPedido(Pedido pedido, EstadoPedido estado) {
    }

    // La logica de inicio de sesión se encarga de validar las credenciales y limpiar el arreglo.
    public static Credenciales inicioSesion() {
        JTextField usuario = new JTextField(20);
        JPasswordField clave = new JPasswordField(20);
        try {
            return formulario("Iniciar sesión", () -> {
                String nombreUsuario = texto(usuario, "Usuario", 50);
                return new Credenciales(nombreUsuario, contrasena(clave));
            }, "Usuario", usuario, "Contraseña", clave);
        } finally {
            clave.setText("");
        }
    }

    public static Mesa registroMesa() {
        JTextField numero = new JTextField(10);
        JTextField capacidad = new JTextField(10);
        return formulario("Registrar mesa", () -> new Mesa(
                enteroPositivo(numero, "Número de mesa"), enteroPositivo(capacidad, "Capacidad")),
                "Número de mesa", numero, "Capacidad", capacidad);
    }

    public static Categoria registroCategoria() {
        JTextField nombre = new JTextField(24);
        return formulario("Registrar categoría", () -> new Categoria(0, texto(nombre, "Nombre", 80)),
                "Nombre", nombre);
    }

    public static Ingrediente registroIngrediente() {
        JTextField nombre = new JTextField(24);
        JTextField unidad = new JTextField(12);
        JTextField stock = new JTextField("0", 12);
        return formulario("Registrar ingrediente", () -> new Ingrediente(0,
                texto(nombre, "Nombre", 100), texto(unidad, "Unidad de medida", 20),
                decimal(stock, "Existencias", 3)),
                "Nombre", nombre, "Unidad de medida (g, ml o unidades)", unidad,
                "Existencias iniciales", stock);
    }

    public static Plato registroPlato(List<Categoria> categorias) {
        if (categorias.isEmpty()) {
            aviso("Registra una categoría antes de agregar un plato.");
            return null;
        }
        JTextField nombre = new JTextField(24);
        JTextField precio = new JTextField(12);
        JComboBox<Categoria> categoria = combo(categorias);
        JCheckBox disponible = new JCheckBox("Disponible en el menu", true);
        return formulario("Registrar plato", () -> new Plato(0, texto(nombre, "Nombre", 100),
                decimal(precio, "Precio", 2), categorias.get(categoria.getSelectedIndex()),
                disponible.isSelected()),
                "Nombre", nombre, "Categoría", categoria, "Precio", precio, disponible);
    }

    public static Usuario registroPersonal() {
        JTextField nombre = new JTextField(24);
        JTextField usuario = new JTextField(20);
        JPasswordField clave = new JPasswordField(20);
        Rol[] roles = {Rol.MESERO, Rol.COCINERO, Rol.CAJERO};
        JComboBox<Rol> rol = new JComboBox<>(roles);
        try {
            return formulario("Registrar personal", () -> {
                String nombreCompleto = texto(nombre, "Nombre completo", 120);
                String nombreUsuario = texto(usuario, "Usuario", 50);
                char[] claveIngresada = contrasena(clave);
                try {
                    return new Usuario(0, nombreCompleto, nombreUsuario, new String(claveIngresada),
                            roles[rol.getSelectedIndex()], true);
                } finally {
                    Arrays.fill(claveIngresada, '\0');
                }
            }, "Nombre completo", nombre, "Usuario", usuario, "Contraseña", clave, "Rol", rol);
        } finally {
            clave.setText("");
        }
    }

    public static Receta agregarIngredienteAReceta(List<Plato> platos, List<Ingrediente> ingredientes) {
        if (platos.isEmpty() || ingredientes.isEmpty()) {
            aviso("Registra al menos un plato y un ingrediente para armar la receta.");
            return null;
        }
        JComboBox<Plato> plato = combo(platos);
        JComboBox<Ingrediente> ingrediente = combo(ingredientes);
        JTextField cantidad = new JTextField(12);
        return formulario("Agregar ingrediente a receta", () -> {
            double porcion = decimal(cantidad, "Cantidad por plato", 3);
            if (porcion == 0) {
                throw new IllegalArgumentException("La cantidad por plato debe ser mayor que cero.");
            }
            return new Receta(platos.get(plato.getSelectedIndex()),
                    ingredientes.get(ingrediente.getSelectedIndex()), porcion);
        }, "Plato", plato, "Ingrediente", ingrediente, "Cantidad por plato en la unidad del ingrediente", cantidad);
    }

    public static void inventario(List<Ingrediente> ingredientes) {
        StringBuilder filas = new StringBuilder();
        for (Ingrediente ingrediente : ingredientes) {
            filas.append(String.format("%s  ·  %.3f %s%n", ingrediente.getNombre(),
                    ingrediente.getCantidadStock(), ingrediente.getUnidadMedida()));
        }
        mostrar("Inventario de ingredientes", ingredientes.isEmpty()
                ? "No hay ingredientes registrados." : filas.toString());
    }

    // El menu puede abrirse con el usuario autenticado por la logica del proyecto.
    public static void catalogos(Usuario usuario) {
        if (usuario == null || !usuario.isActivo() || usuario.getRol() != Rol.ADMINISTRADOR) {
            aviso("El registro de catalogos requiere el rol Administrador.");
            return;
        }
        ConsultasMesa mesas = new ConsultasMesa();
        ConsultasCategoria categorias = new ConsultasCategoria();
        ConsultasIngrediente ingredientes = new ConsultasIngrediente();
        ConsultasPlato platos = new ConsultasPlato();
        while (true) {
            int opcion = menu("Catalogos", "¿Que quieres registrar o consultar?",
                    "Mesa", "Categoría", "Ingrediente", "Plato", "Receta", "Inventario", "Volver");
            switch (opcion) {
                case 0 -> guardar(registroMesa(), mesas::registrar);
                case 1 -> guardar(registroCategoria(), categorias::registrar);
                case 2 -> guardar(registroIngrediente(), ingredientes::registrar);
                case 3 -> guardar(registroPlato(categorias.listar()), platos::registrar);
                case 4 -> guardar(agregarIngredienteAReceta(platos.listar(), ingredientes.listar()),
                        receta -> platos.agregarIngrediente(receta.getPlato(), receta.getIngrediente(),
                                receta.getCantidadPorPlato()));
                case 5 -> inventario(ingredientes.listar());
                default -> {
                    return;
                }
            }
        }
    }

    public static Pedido registroPedido(Usuario mesero, List<Mesa> mesas, List<Plato> platos) {
        List<Plato> disponibles = platos.stream().filter(Plato::isDisponible).toList();
        if (disponibles.isEmpty()) {
            aviso("No hay platos disponibles para registrar un pedido.");
            return null;
        }
        Mesa mesa = elegirMesa("Registrar pedido", mesas);
        if (mesa == null) {
            return null;
        }
        Pedido pedido = new Pedido(0, mesa, mesero);
        JComboBox<Plato> plato = combo(disponibles);
        JTextField cantidad = new JTextField("1", 8);
        JTextArea resumen = area("");
        Object[] campos = {"Plato", plato, "Cantidad", cantidad, "Detalle del pedido", new JScrollPane(resumen)};
        while (true) {
            resumen.setText(detallePedido(pedido) + String.format("%nSubtotal: %,.2f", pedido.calcularSubtotal()));
            resumen.setCaretPosition(0);
            int opcion = menu("Pedido de la mesa " + mesa.getNumeroMesa(), campos,
                    "Agregar plato", "Quitar plato", "Enviar a cocina", "Cancelar");
            switch (opcion) {
                case 0 -> {
                    try {
                        agregarAlPedido(pedido, disponibles.get(plato.getSelectedIndex()),
                                enteroPositivo(cantidad, "Cantidad"));
                    } catch (IllegalArgumentException e) {
                        aviso(e.getMessage());
                    }
                }
                case 1 -> quitarDelPedido(pedido);
                case 2 -> {
                    if (!pedido.getDetalles().isEmpty()) {
                        return pedido;
                    }
                    aviso("Agrega al menos un plato antes de enviar el pedido.");
                }
                default -> {
                    return null;
                }
            }
        }
    }

    // La pantalla recibe los pedidos con sus detalles cargados por la logica.
    public static CambioPedido cocina(List<Pedido> pedidos) {
        List<Pedido> pendientes = pedidos.stream().filter(pedido -> pedido.getEstado().estaPendiente()).toList();
        Pedido pedido = elegir("Cocina", "Pedido", pendientes, FormulariosRestaurante::etiquetaPedido);
        if (pedido == null) {
            return null;
        }
        return switch (pedido.getEstado()) {
            case RECIBIDO -> confirmarCambio("Cocina", pedido, EstadoPedido.EN_PREPARACION, "Iniciar preparacion");
            case EN_PREPARACION -> confirmarCambio("Cocina", pedido, EstadoPedido.LISTO, "Marcar listo");
            default -> {
                mostrar("Pedido listo para entregar", detallePedido(pedido));
                yield null;
            }
        };
    }

    public static CambioPedido entrega(List<Pedido> pedidos) {
        List<Pedido> listos = pedidos.stream().filter(pedido -> pedido.getEstado() == EstadoPedido.LISTO).toList();
        Pedido pedido = elegir("Entregar pedido", "Pedido listo", listos, FormulariosRestaurante::etiquetaPedido);
        return pedido == null ? null
                : confirmarCambio("Entregar pedido", pedido, EstadoPedido.ENTREGADO, "Confirmar entrega");
    }

    public static List<Factura> cuentaMesa(List<Mesa> mesas, List<Pedido> pedidos, List<Promocion> promociones) {
        Mesa mesa = elegirMesa("Cuenta por mesa", mesas);
        if (mesa == null) {
            return List.of();
        }
        if (tienePedidosPendientes(mesa, pedidos)) {
            aviso("Entrega los pedidos pendientes antes de confirmar la cuenta.");
            return List.of();
        }
        List<Pedido> entregados = pedidosDeMesa(mesa, pedidos).stream()
                .filter(pedido -> pedido.getEstado() == EstadoPedido.ENTREGADO).toList();
        if (entregados.isEmpty()) {
            aviso("La mesa no tiene pedidos entregados pendientes de cobro.");
            return List.of();
        }
        List<Promocion> activas = promociones.stream().filter(promo -> promo.isActiva()
                && promo.getPorcentajeDescuento() > 0 && promo.getPorcentajeDescuento() <= 100).toList();
        JComboBox<String> promocion = new JComboBox<>();
        promocion.addItem("Sin promocion");
        for (Promocion promo : activas) {
            promocion.addItem(promo.toString());
        }
        Supplier<List<Factura>> prepararCuenta = () -> facturas(entregados, activas, promocion.getSelectedIndex());
        JTextArea totales = area(resumenCuenta(prepararCuenta.get()));
        promocion.addActionListener(evento -> {
            totales.setText(resumenCuenta(prepararCuenta.get()));
            totales.setCaretPosition(0);
        });
        int opcion = menu("Cuenta de la mesa " + mesa.getNumeroMesa(),
                new Object[]{"Promocion autorizada", promocion, new JScrollPane(totales)},
                "Confirmar cuenta", "Volver");
        return opcion == 0 ? prepararCuenta.get() : List.of();
    }

    // La logica de cierre debe comprobar nuevamente el estado antes de guardar.
    public static Mesa cierreMesa(List<Mesa> mesas, List<Pedido> pedidos) {
        List<Mesa> ocupadas = mesas.stream().filter(mesa -> mesa.getEstado() == EstadoMesa.OCUPADA).toList();
        Mesa mesa = elegirMesa("Cerrar mesa", ocupadas);
        if (mesa == null) {
            return null;
        }
        if (tienePedidosPendientes(mesa, pedidos)) {
            aviso("La mesa tiene pedidos pendientes. Entregalos antes de cerrarla.");
            return null;
        }
        if (pedidosDeMesa(mesa, pedidos).stream().anyMatch(pedido -> pedido.getEstado() == EstadoPedido.ENTREGADO)) {
            aviso("Cobra los pedidos entregados antes de cerrar la mesa.");
            return null;
        }
        return menu("Cerrar mesa", "¿Quieres cerrar la mesa " + mesa.getNumeroMesa() + "?",
                "Cerrar mesa", "Volver") == 0 ? mesa : null;
    }

    public static LocalDate fechaReporte(String titulo) {
        JTextField fecha = new JTextField(LocalDate.now().toString(), 12);
        return formulario(titulo, () -> {
            try {
                return LocalDate.parse(fecha.getText().strip());
            } catch (DateTimeParseException e) {
                    throw new IllegalArgumentException("Escribe una fecha valida con el formato YYYY-MM-DD.");
            }
        }, "Fecha (YYYY-MM-DD)", fecha);
    }

    public static void mostrarReporte(String titulo, LocalDate fecha, String resultado) {
        mostrar(titulo + " · " + fecha, resultado.isBlank() ? "No hay registros para esta fecha." : resultado);
    }

    static boolean tienePedidosPendientes(Mesa mesa, List<Pedido> pedidos) {
        return pedidosDeMesa(mesa, pedidos).stream().anyMatch(pedido -> pedido.getEstado().estaPendiente());
    }

    private static List<Pedido> pedidosDeMesa(Mesa mesa, List<Pedido> pedidos) {
        return pedidos.stream().filter(pedido -> pedido.getMesa().getNumeroMesa() == mesa.getNumeroMesa()).toList();
    }

    private static List<Factura> facturas(List<Pedido> pedidos, List<Promocion> promociones, int seleccion) {
        List<Factura> facturas = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            Factura factura = new Factura("", pedido);
            if (seleccion > 0) {
                factura.aplicarPromocion(promociones.get(seleccion - 1));
            }
            facturas.add(factura);
        }
        return facturas;
    }

    private static String resumenCuenta(List<Factura> facturas) {
        StringBuilder resumen = new StringBuilder();
        double total = 0;
        for (Factura factura : facturas) {
            resumen.append(String.format("Pedido #%d%n  Monto bruto: %,.2f%n  Descuento: %,.2f%n"
                    + "  Impuesto: %,.2f%n  Total: %,.2f%n%n", factura.getPedido().getIdVenta(),
                    factura.getMontoBruto(), factura.getDescuento(), factura.getImpuesto(), factura.getTotalNeto()));
            total += factura.getTotalNeto();
        }
        return resumen.append(String.format("Total de la mesa: %,.2f", total)).toString();
    }

    private static CambioPedido confirmarCambio(String titulo, Pedido pedido, EstadoPedido destino, String accion) {
        if (pedido.getDetalles().isEmpty() && destino == EstadoPedido.EN_PREPARACION) {
            aviso("El pedido debe tener al menos un plato para iniciar la preparacion.");
            return null;
        }
        return menu(titulo, new JScrollPane(area(detallePedido(pedido))), accion, "Volver") == 0
                ? new CambioPedido(pedido, destino) : null;
    }

    private static String etiquetaPedido(Pedido pedido) {
        String folio = pedido.getIdVenta() == 0 ? "Pedido nuevo" : "Pedido #" + pedido.getIdVenta();
        return folio + " · Mesa " + pedido.getMesa().getNumeroMesa()
                + " · " + pedido.getEstado().name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private static String detallePedido(Pedido pedido) {
        StringBuilder resumen = new StringBuilder(etiquetaPedido(pedido)).append("\n\n");
        for (DetallePedido detalle : pedido.getDetalles()) {
            resumen.append(detalle.getCantidad()).append(" × ").append(detalle.getPlato().getNombre()).append('\n');
        }
        return resumen.toString();
    }

    private static void agregarAlPedido(Pedido pedido, Plato plato, int cantidad) {
        for (DetallePedido detalle : pedido.getDetalles()) {
            if (detalle.getPlato().getIdPlato() == plato.getIdPlato()
                    && cantidad > Integer.MAX_VALUE - detalle.getCantidad()) {
                throw new IllegalArgumentException("La cantidad acumulada para este plato es demasiado grande.");
            }
        }
        pedido.agregarPlato(plato, cantidad);
    }

    private static void quitarDelPedido(Pedido pedido) {
        DetallePedido detalle = elegir("Quitar plato", "Plato", pedido.getDetalles(),
                fila -> fila.getCantidad() + " × " + fila.getPlato().getNombre());
        if (detalle != null) {
            pedido.quitarPlato(detalle.getNumeroLinea());
            for (int indice = 0; indice < pedido.getDetalles().size(); indice++) {
                pedido.getDetalles().get(indice).setNumeroLinea(indice + 1);
            }
        }
    }

    private static Mesa elegirMesa(String titulo, List<Mesa> mesas) {
        return elegir(titulo, "Mesa", mesas,
                mesa -> "Mesa " + mesa.getNumeroMesa() + " · " + mesa.getCapacidad() + " personas");
    }

    private static <T> T elegir(String titulo, String etiqueta, List<T> datos, Function<T, String> mostrarDato) {
        if (datos.isEmpty()) {
            aviso("No hay opciones disponibles para esta operacion.");
            return null;
        }
        JComboBox<String> opciones = new JComboBox<>();
        for (T dato : datos) {
            opciones.addItem(mostrarDato.apply(dato));
        }
        return formulario(titulo, () -> datos.get(opciones.getSelectedIndex()), etiqueta, opciones);
    }

    private static <T> JComboBox<T> combo(List<T> datos) {
        JComboBox<T> opciones = new JComboBox<>();
        for (T dato : datos) {
            opciones.addItem(dato);
        }
        return opciones;
    }

    private static <T> T formulario(String titulo, Supplier<T> leer, Object... campos) {
        while (JOptionPane.showConfirmDialog(null, campos, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                return leer.get();
            } catch (IllegalArgumentException e) {
                aviso(e.getMessage());
            }
        }
        return null;
    }

    private static String texto(JTextField campo, String etiqueta, int maximo) {
        String valor = campo.getText().strip();
        if (valor.isEmpty() || valor.codePointCount(0, valor.length()) > maximo) {
            throw new IllegalArgumentException(etiqueta + " debe tener entre 1 y " + maximo + " caracteres.");
        }
        return valor;
    }

    private static char[] contrasena(JPasswordField campo) {
        char[] valor = campo.getPassword();
        if (valor.length == 0 || Character.codePointCount(valor, 0, valor.length) > 50) {
            Arrays.fill(valor, '\0');
            throw new IllegalArgumentException("La contraseña debe tener entre 1 y 50 caracteres.");
        }
        return valor;
    }

    private static int enteroPositivo(JTextField campo, String etiqueta) {
        try {
            int numero = Integer.parseInt(campo.getText().strip());
            if (numero > 0) {
                return numero;
            }
        } catch (NumberFormatException e) {
            // El mismo mensaje sirve para un valor no numérico o fuera de rango.
        }
        throw new IllegalArgumentException(etiqueta + " debe ser un numero entero mayor que cero.");
    }

    private static double decimal(JTextField campo, String etiqueta, int decimales) {
        String mensaje = etiqueta + " debe ser un numero no negativo con hasta " + decimales + " decimales.";
        BigDecimal numero;
        try {
            numero = new BigDecimal(campo.getText().strip().replace(',', '.')).stripTrailingZeros();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensaje);
        }
        if (numero.signum() < 0 || numero.scale() > decimales
                || numero.compareTo(BigDecimal.TEN.pow(12 - decimales)) >= 0) {
            throw new IllegalArgumentException(mensaje);
        }
        return numero.doubleValue();
    }

    private static <T> void guardar(T dato, Predicate<T> registrar) {
        if (dato != null) {
            if (registrar.test(dato)) {
                mostrar("Registro", "Datos guardados.");
            } else {
                aviso("No se pudo guardar. Revisa los datos y la conexion a la base de datos.");
            }
        }
    }

    static int menu(String titulo, Object contenido, String... opciones) {
        return JOptionPane.showOptionDialog(null, contenido, titulo, JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, opciones, null);
    }

    static void mostrar(String titulo, String contenido) {
        JOptionPane.showMessageDialog(null, new JScrollPane(area(contenido)), titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    private static void aviso(String contenido) {
        JOptionPane.showMessageDialog(null, contenido, "Revisa los datos", JOptionPane.WARNING_MESSAGE);
    }

    private static JTextArea area(String contenido) {
        JTextArea texto = new JTextArea(contenido, 7, 37);
        texto.setEditable(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setCaretPosition(0);
        return texto;
    }
}
