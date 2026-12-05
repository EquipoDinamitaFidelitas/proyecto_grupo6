package Formularios;

import Logica.ConsultasCategoria;
import Logica.ConsultasIngrediente;
import Logica.ConsultasMesa;
import Logica.ConsultasPedido;
import Logica.ConsultasPersonal;
import Logica.ConsultasPlato;
import Logica.ConsultasPromocion;
import Logica.ConsultasReporte;
import Logica.OperacionesRestaurante;
import Modelo.Categoria;
import Modelo.DetallePedido;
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
import Red.AvisoPedido;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

final class FormulariosRestaurante {

    private final ConsultasMesa mesas = new ConsultasMesa();
    private final ConsultasCategoria categorias = new ConsultasCategoria();
    private final ConsultasIngrediente ingredientes = new ConsultasIngrediente();
    private final ConsultasPlato platos = new ConsultasPlato();
    private final ConsultasPersonal personal = new ConsultasPersonal();
    private final ConsultasPedido pedidos = new ConsultasPedido();
    private final ConsultasPromocion promociones = new ConsultasPromocion();
    private final ConsultasReporte reportes = new ConsultasReporte();
    private final OperacionesRestaurante operaciones = new OperacionesRestaurante();
    private final VistaPreviaFormularios ejemplo;
    private final AvisosRestaurante avisos = new AvisosRestaurante();

    FormulariosRestaurante() {
        this(null);
    }

    FormulariosRestaurante(VistaPreviaFormularios ejemplo) {
        this.ejemplo = ejemplo;
    }

    boolean esVistaPrevia() {
        return ejemplo != null;
    }

    Usuario autenticar(String nombre, char[] clave) {
        return personal.login(nombre, clave);
    }

    boolean conectarAvisos() {
        return !esVistaPrevia() && avisos.conectar();
    }

    void desconectarAvisos() {
        avisos.desconectar();
    }

    void recibirEn(Consumer<AvisoPedido> receptor) {
        avisos.recibirEn(receptor);
    }

    Usuario mesero(Usuario usuario) {
        return esVistaPrevia() ? ejemplo.mesero : usuario;
    }

    List<Mesa> listarMesas() {
        return esVistaPrevia() ? ejemplo.mesas : mesas.listarMesas();
    }

    List<Categoria> listarCategorias() {
        return esVistaPrevia() ? ejemplo.categorias : categorias.listarCategorias();
    }

    List<Ingrediente> listarIngredientes() {
        return esVistaPrevia() ? ejemplo.ingredientes : ingredientes.listarIngredientes();
    }

    List<Plato> listarPlatos() {
        return esVistaPrevia() ? ejemplo.platos : platos.listarPlatos();
    }

    List<Usuario> listarPersonal() {
        return esVistaPrevia() ? ejemplo.usuarios : personal.listarUsuarios();
    }

    List<Promocion> listarTodasPromociones() {
        return esVistaPrevia() ? ejemplo.promociones : promociones.listarPromociones();
    }

    List<Promocion> listarPromociones() {
        List<Promocion> activas = esVistaPrevia() ? ejemplo.promociones : promociones.listarPromocionesActivas();
        return activas.stream().filter(promo -> promo.isActiva() && promo.getPorcentajeDescuento() > 0
                && promo.getPorcentajeDescuento() <= 100).toList();
    }

    boolean registrarMesa(Mesa mesa) {
        return esVistaPrevia() ? ejemplo.registrarMesa(mesa) : mesas.registrarMesa(mesa);
    }

    Mesa buscarMesa(int id) {
        if (esVistaPrevia()) {
            return porId(ejemplo.mesas, Mesa::getNumeroMesa, id);
        }
        Mesa mesa = new Mesa(id, 0);
        return mesas.buscarMesa(mesa) ? mesa : null;
    }

    boolean modificarMesa(int id, int capacidad) {
        if (!esVistaPrevia()) {
            return operaciones.modificarCapacidad(id, capacidad);
        }
        Mesa mesa = buscarMesa(id);
        if (mesa == null) {
            return false;
        }
        mesa.setCapacidad(capacidad);
        return true;
    }

    boolean eliminarMesa(Mesa mesa) {
        if (!esVistaPrevia()) {
            return mesas.eliminarMesa(mesa);
        }
        return ejemplo.pedidos.stream().noneMatch(pedido -> pedido.getMesa().getNumeroMesa() == mesa.getNumeroMesa())
                && ejemplo.mesas.remove(mesa);
    }

    boolean registrarCategoria(Categoria categoria) {
        if (!esVistaPrevia()) {
            return categorias.registrarCategoria(categoria);
        }
        categoria.setId(siguienteId(ejemplo.categorias, Categoria::getId));
        return ejemplo.categorias.add(categoria);
    }

    Categoria buscarCategoria(int id) {
        if (esVistaPrevia()) {
            return porId(ejemplo.categorias, Categoria::getId, id);
        }
        Categoria categoria = new Categoria(id, "");
        return categorias.buscarCategoria(categoria) ? categoria : null;
    }

    boolean modificarCategoria(Categoria datos) {
        if (!esVistaPrevia()) {
            return categorias.modificarCategoria(datos);
        }
        Categoria categoria = buscarCategoria(datos.getId());
        if (categoria == null) {
            return false;
        }
        categoria.setNombre(datos.getNombre());
        return true;
    }

    boolean eliminarCategoria(Categoria categoria) {
        if (!esVistaPrevia()) {
            return categorias.eliminarCategoria(categoria);
        }
        return ejemplo.platos.stream().noneMatch(plato -> plato.getCategoria().getId() == categoria.getId())
                && ejemplo.categorias.remove(categoria);
    }

    boolean registrarIngrediente(Ingrediente ingrediente) {
        if (!esVistaPrevia()) {
            return ingredientes.registrarIngrediente(ingrediente);
        }
        ingrediente.setIdIngrediente(siguienteId(ejemplo.ingredientes, Ingrediente::getIdIngrediente));
        return ejemplo.ingredientes.add(ingrediente);
    }

    boolean modificarIngrediente(Ingrediente cambios) {
        if (!esVistaPrevia()) {
            return ingredientes.modificarIngrediente(cambios);
        }
        Ingrediente ingrediente = buscarIngrediente(cambios.getIdIngrediente());
        if (ingrediente == null) {
            return false;
        }
        ingrediente.setNombre(cambios.getNombre());
        ingrediente.setUnidadMedida(cambios.getUnidadMedida());
        return true;
    }

    Ingrediente buscarIngrediente(int id) {
        if (esVistaPrevia()) {
            return porId(ejemplo.ingredientes, Ingrediente::getIdIngrediente, id);
        }
        Ingrediente ingrediente = new Ingrediente(id, "", "", 0);
        return ingredientes.buscarIngrediente(ingrediente) ? ingrediente : null;
    }

    boolean agregarStock(Ingrediente ingrediente, double cantidad) {
        if (!esVistaPrevia()) {
            return operaciones.agregarStock(ingrediente.getIdIngrediente(), cantidad);
        }
        ingrediente.agregarStock(cantidad);
        return true;
    }

    boolean eliminarIngrediente(Ingrediente ingrediente) {
        if (!esVistaPrevia()) {
            return ingredientes.eliminarIngrediente(ingrediente);
        }
        return ejemplo.puedeEliminarIngrediente(ingrediente) && ejemplo.ingredientes.remove(ingrediente);
    }

    boolean registrarPlato(Plato plato) {
        if (plato.getRecetas().isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un ingrediente a la receta.");
        }
        if (!esVistaPrevia()) {
            return operaciones.registrarPlatoConReceta(plato);
        }
        plato.setIdPlato(siguienteId(ejemplo.platos, Plato::getIdPlato));
        return ejemplo.platos.add(plato);
    }

    Plato buscarPlato(int id) {
        if (esVistaPrevia()) {
            return porId(ejemplo.platos, Plato::getIdPlato, id);
        }
        Plato plato = new Plato(id, "", 0, null, false);
        return platos.buscarPlato(plato) && platos.buscarReceta(plato) ? plato : null;
    }

    boolean modificarPlato(Plato datos) {
        if (!esVistaPrevia()) {
            return platos.modificarPlato(datos);
        }
        Plato plato = buscarPlato(datos.getIdPlato());
        if (plato == null) {
            return false;
        }
        plato.setNombre(datos.getNombre());
        plato.setPrecio(datos.getPrecio());
        plato.setCategoria(datos.getCategoria());
        plato.setDisponible(datos.isDisponible());
        return true;
    }

    boolean eliminarPlato(Plato plato) {
        if (!esVistaPrevia()) {
            return platos.eliminarPlato(plato);
        }
        return ejemplo.puedeEliminarPlato(plato) && ejemplo.platos.remove(plato);
    }

    boolean agregarIngredientes(Plato plato, List<Receta> nuevos) {
        if (!esVistaPrevia()) {
            return operaciones.agregarIngredientesAReceta(plato.getIdPlato(), nuevos);
        }
        plato.getRecetas().addAll(nuevos);
        return true;
    }

    boolean quitarIngrediente(Plato plato, Ingrediente ingrediente) {
        return esVistaPrevia()
                ? plato.getRecetas().removeIf(receta -> receta.getIngrediente().getIdIngrediente() == ingrediente.getIdIngrediente())
                : platos.quitarIngrediente(plato, ingrediente);
    }

    boolean registrarUsuario(Usuario usuario) {
        return esVistaPrevia() ? ejemplo.registrarUsuario(usuario) : personal.registrarUsuario(usuario);
    }

    int cifrarNombresGuardados() {
        return personal.cifrarNombresGuardados();
    }

    Usuario buscarUsuario(int id) {
        if (esVistaPrevia()) {
            return porId(ejemplo.usuarios, Usuario::getIdPersonal, id);
        }
        Usuario usuario = new Usuario(id, "", "", "", null, false);
        return personal.buscarUsuario(usuario) ? usuario : null;
    }

    boolean modificarUsuario(Usuario datos) {
        if (!esVistaPrevia()) {
            return personal.modificarUsuario(datos);
        }
        Usuario usuario = buscarUsuario(datos.getIdPersonal());
        if (usuario == null || ejemplo.usuarios.stream().anyMatch(u -> u != usuario
                && u.getUsuario().equalsIgnoreCase(datos.getUsuario()))) {
            return false;
        }
        usuario.setNombreCompleto(datos.getNombreCompleto());
        usuario.setUsuario(datos.getUsuario());
        usuario.setRol(datos.getRol());
        usuario.setActivo(datos.isActivo());
        return true;
    }

    boolean cambiarContrasena(Usuario usuario, String nueva) {
        if (!esVistaPrevia()) {
            return personal.cambiarContrasena(usuario, nueva);
        }
        usuario.setContrasena(Logica.Seguridad.cifrar(nueva));
        return true;
    }

    boolean eliminarUsuario(Usuario usuario) {
        if (!esVistaPrevia()) {
            return personal.eliminarUsuario(usuario);
        }
        return ejemplo.pedidos.stream().noneMatch(pedido -> pedido.getMesero().getIdPersonal() == usuario.getIdPersonal())
                && ejemplo.usuarios.remove(usuario);
    }

    boolean registrarPromocion(Promocion promocion) {
        if (!esVistaPrevia()) {
            return promociones.registrarPromocion(promocion);
        }
        promocion.setIdPromocion(siguienteId(ejemplo.promociones, Promocion::getIdPromocion));
        return ejemplo.promociones.add(promocion);
    }

    Promocion buscarPromocion(int id) {
        if (esVistaPrevia()) {
            return porId(ejemplo.promociones, Promocion::getIdPromocion, id);
        }
        Promocion promocion = new Promocion(id, "", 0, false);
        return promociones.buscarPromocion(promocion) ? promocion : null;
    }

    boolean modificarPromocion(Promocion datos) {
        if (!esVistaPrevia()) {
            return promociones.modificarPromocion(datos);
        }
        Promocion promocion = buscarPromocion(datos.getIdPromocion());
        if (promocion == null) {
            return false;
        }
        promocion.setNombre(datos.getNombre());
        promocion.setPorcentajeDescuento(datos.getPorcentajeDescuento());
        promocion.setActiva(datos.isActiva());
        return true;
    }

    boolean eliminarPromocion(Promocion promocion) {
        return esVistaPrevia() ? ejemplo.puedeEliminarPromocion(promocion) && ejemplo.promociones.remove(promocion)
                : promociones.eliminarPromocion(promocion);
    }

    void registrarPedido(Pedido pedido) {
        if (esVistaPrevia()) {
            ejemplo.registrarPedido(pedido);
        } else {
            operaciones.enviarPedido(pedido);
        }
        avisos.enviar(AvisoPedido.NUEVO_PEDIDO);
    }

    List<Pedido> listarPedidos(EstadoPedido... estados) {
        if (!esVistaPrevia()) {
            return pedidos.listarPedidosPorEstado(estados);
        }
        List<EstadoPedido> filtro = List.of(estados);
        return ejemplo.pedidos.stream().filter(pedido -> filtro.contains(pedido.getEstado()))
                .sorted(Comparator.comparing(Pedido::getFechaHora).thenComparingInt(Pedido::getIdVenta)).toList();
    }

    boolean cargarDetalle(Pedido pedido) {
        return esVistaPrevia() || pedidos.buscarPedido(pedido);
    }

    void cambiarEstado(Pedido pedido, EstadoPedido destino) {
        if (esVistaPrevia()) {
            ejemplo.cambiarEstado(pedido, destino);
        } else {
            operaciones.cambiarEstado(pedido.getIdVenta(), destino);
        }
        switch (destino) {
            case EN_PREPARACION -> avisos.enviar(AvisoPedido.PEDIDO_EN_PREPARACION);
            case CANCELADO -> avisos.enviar(AvisoPedido.PEDIDO_CANCELADO);
            case LISTO -> avisos.enviar(AvisoPedido.PEDIDO_LISTO);
            case ENTREGADO -> avisos.enviar(AvisoPedido.PEDIDO_ENTREGADO);
            default -> { }
        }
    }

    List<Factura> ventasDelDia(LocalDate fecha) {
        return esVistaPrevia() ? ejemplo.ventasDelDia(fecha) : reportes.ventasDelDia(fecha);
    }

    List<DetallePedido> platosVendidos() {
        return esVistaPrevia() ? ejemplo.platosVendidos() : reportes.platosVendidos();
    }

    List<Factura> cobrar(Mesa mesa, List<Factura> cuenta) {
        List<Factura> pagadas;
        if (esVistaPrevia()) {
            ejemplo.cobrar(cuenta);
            pagadas = cuenta;
        } else {
            pagadas = operaciones.cobrarMesa(mesa.getNumeroMesa(), cuenta);
        }
        avisos.enviar(AvisoPedido.PEDIDO_PAGADO);
        return pagadas;
    }

    void liberarMesa(Mesa mesa) {
        if (esVistaPrevia()) {
            boolean abiertos = ejemplo.pedidos.stream().anyMatch(pedido -> pedido.getMesa() == mesa
                    && (pedido.getEstado().estaPendiente() || pedido.getEstado() == EstadoPedido.ENTREGADO));
            if (abiertos) {
                throw new IllegalArgumentException("Entrega y cobra los pedidos pendientes antes de cerrar la mesa.");
            }
            mesa.cambiarEstado(Modelo.EstadoMesa.DISPONIBLE);
        } else {
            operaciones.liberarMesa(mesa.getNumeroMesa());
        }
        avisos.enviar(AvisoPedido.MESA_LIBERADA);
    }

    private static <T> T porId(List<T> lista, ToIntFunction<T> clave, int id) {
        return lista.stream().filter(fila -> clave.applyAsInt(fila) == id).findFirst().orElse(null);
    }

    private static <T> int siguienteId(List<T> lista, ToIntFunction<T> clave) {
        return lista.stream().mapToInt(clave).max().orElse(0) + 1;
    }

    static <T> void llenarTabla(JTable tabla, List<T> filas, Function<T, Object[]> columnas, String... nombres) {
        DefaultTableModel modelo = new DefaultTableModel(nombres, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        for (T fila : filas) {
            modelo.addRow(columnas.apply(fila));
        }
        tabla.setModel(modelo);
    }

    static <T> T seleccionado(JTable tabla, List<T> filas) {
        int indice = tabla.getSelectedRow();
        if (indice < 0) {
            return null;
        }
        int modelo = tabla.convertRowIndexToModel(indice);
        return modelo < filas.size() ? filas.get(modelo) : null;
    }

    static void mostrarErrorEn(JLabel estado, Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException | IllegalStateException error) {
            estado.setText(error.getMessage());
        }
    }

    static String rol(Rol rol) {
        return switch (rol) {
            case ADMINISTRADOR -> "Administrador";
            case MESERO -> "Mesero";
            case COCINERO -> "Cocina";
            case CAJERO -> "Caja";
        };
    }

    static <T> void llenar(JComboBox<T> combo, List<T> elementos) {
        DefaultComboBoxModel<T> modelo = new DefaultComboBoxModel<>();
        for (T elemento : elementos) {
            modelo.addElement(elemento);
        }
        combo.setModel(modelo);
    }

    static String texto(String entrada, String campo, int maximo) {
        String valor = entrada.strip();
        if (valor.isEmpty() || valor.codePointCount(0, valor.length()) > maximo) {
            throw new IllegalArgumentException(campo + " debe tener entre 1 y " + maximo + " caracteres.");
        }
        return valor;
    }

    static void validarClave(char[] clave) {
        if (clave.length == 0 || Character.codePointCount(clave, 0, clave.length) > 50) {
            throw new IllegalArgumentException("La contraseña debe tener entre 1 y 50 caracteres.");
        }
    }

    static int enteroPositivo(String entrada, String campo) {
        int numero;
        try {
            numero = Integer.parseInt(entrada.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " debe ser un entero mayor que cero.");
        }
        if (numero <= 0) {
            throw new IllegalArgumentException(campo + " debe ser un entero mayor que cero.");
        }
        return numero;
    }

    static double decimal(String entrada, String campo, int decimales) {
        String mensaje = campo + " admite un numero no negativo con hasta " + decimales + " decimales.";
        BigDecimal numero;
        try {
            numero = new BigDecimal(entrada.strip().replace(',', '.')).stripTrailingZeros();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensaje);
        }
        if (numero.signum() < 0 || numero.scale() > decimales
                || numero.compareTo(BigDecimal.TEN.pow(12 - decimales)) >= 0) {
            throw new IllegalArgumentException(mensaje);
        }
        return numero.doubleValue();
    }
}
