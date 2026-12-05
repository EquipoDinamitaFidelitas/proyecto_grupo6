package Formularios;

import Modelo.DetallePedido;
import Modelo.EstadoPedido;
import Modelo.Factura;
import Modelo.Mesa;
import Modelo.Pedido;
import Modelo.Promocion;
import Red.AvisoPedido;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class VentanaCaja extends javax.swing.JFrame {

    private record Linea(int pedido, DetallePedido detalle) { }

    private FormulariosRestaurante datos;
    private List<Promocion> promociones = List.of();
    private List<Pedido> entregados = List.of();
    private List<Factura> cuenta = List.of();
    private Mesa mesaDeLaCuenta;

    public VentanaCaja() {
        initComponents();
        btnCobrar.setEnabled(false);
    }

    VentanaCaja(FormulariosRestaurante datos) {
        this();
        this.datos = datos;
        tblEntregados.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                FormulariosRestaurante.mostrarErrorEn(lblEstado, this::mostrarPedidoSeleccionado);
            }
        });
        FormulariosRestaurante.mostrarErrorEn(lblEstado, this::actualizarListas);
    }

    private void actualizarListas() {
        promociones = datos.listarPromociones();
        cmbPromocion.removeAllItems();
        cmbPromocion.addItem("Sin promoción");
        for (Promocion promocion : promociones) {
            cmbPromocion.addItem(promocion.toString());
        }
        cargarMesas();
        cargarEntregados();
    }

    void recibirAviso(AvisoPedido aviso) {
        FormulariosRestaurante.mostrarErrorEn(lblEstado, () -> {
            switch (aviso) {
                case PEDIDO_ENTREGADO, PEDIDO_PAGADO -> cargarEntregados();
                case MESA_LIBERADA -> {
                    cargarMesas();
                    cargarEntregados();
                }
                default -> { }
            }
        });
    }

    private void cargarMesas() {
        Mesa anterior = (Mesa) cmbMesa.getSelectedItem();
        List<Mesa> mesas = datos.listarMesas();
        FormulariosRestaurante.llenar(cmbMesa, mesas);
        if (anterior != null) {
            mesas.stream().filter(mesa -> mesa.getNumeroMesa() == anterior.getNumeroMesa()).findFirst()
                    .ifPresent(cmbMesa::setSelectedItem);
        }
    }

    private void cargarEntregados() {
        Mesa mesa = (Mesa) cmbMesa.getSelectedItem();
        cuenta = List.of();
        mesaDeLaCuenta = null;
        btnCobrar.setEnabled(false);
        txtCuenta.setText("Selecciona una mesa y calcula la cuenta.");
        entregados = mesa == null ? List.of() : datos.listarPedidos(EstadoPedido.ENTREGADO).stream()
                .filter(pedido -> pedido.getMesa().getNumeroMesa() == mesa.getNumeroMesa()).toList();
        FormulariosRestaurante.llenarTabla(tblEntregados, entregados,
                p -> new Object[]{p.getIdVenta(), p.getMesa().getNumeroMesa(), p.getFechaHora()}, "Pedido", "Mesa", "Hora");
        mostrarDetalle(List.of());
    }

    private void mostrarPedidoSeleccionado() {
        mostrarDetalle(List.of());
        Pedido pedido = FormulariosRestaurante.seleccionado(tblEntregados, entregados);
        if (pedido != null && datos.cargarDetalle(pedido)) {
            mostrarDetalle(List.of(pedido));
        }
    }

    private void mostrarDetalle(List<Pedido> pedidos) {
        List<Linea> filas = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            for (DetallePedido detalle : pedido.getDetalles()) {
                filas.add(new Linea(pedido.getIdVenta(), detalle));
            }
        }
        FormulariosRestaurante.llenarTabla(tblDetalle, filas,
                l -> new Object[]{l.pedido(), l.detalle().getPlato().getNombre(), l.detalle().getCantidad(),
                    l.detalle().calcularSubtotalLinea()}, "Pedido", "Plato", "Cantidad", "Importe");
    }

    private Mesa mesaSeleccionada() {
        Mesa mesa = (Mesa) cmbMesa.getSelectedItem();
        if (mesa == null) {
            throw new IllegalArgumentException("Selecciona una mesa.");
        }
        return mesa;
    }

    private List<Pedido> pedidosAbiertos(Mesa mesa) {
        return datos.listarPedidos(EstadoPedido.RECIBIDO, EstadoPedido.EN_PREPARACION,
                EstadoPedido.LISTO, EstadoPedido.ENTREGADO).stream()
                .filter(pedido -> pedido.getMesa().getNumeroMesa() == mesa.getNumeroMesa()).toList();
    }

    private List<Factura> prepararCuenta(Mesa mesa) {
        List<Pedido> pedidos = pedidosAbiertos(mesa);
        if (pedidos.isEmpty()) {
            throw new IllegalArgumentException("La mesa no tiene pedidos por cobrar.");
        }
        if (pedidos.stream().anyMatch(pedido -> pedido.getEstado().estaPendiente())) {
            throw new IllegalArgumentException("Entrega los pedidos pendientes antes de calcular la cuenta.");
        }
        List<Factura> facturas = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            if (!datos.cargarDetalle(pedido) || pedido.getEstado() != EstadoPedido.ENTREGADO
                    || pedido.getDetalles().isEmpty()) {
                throw new IllegalArgumentException("Actualiza el estado y el detalle de los pedidos.");
            }
            facturas.add(new Factura(0, pedido));
        }
        mostrarDetalle(pedidos);
        return facturas;
    }

    private void mostrarCuenta(List<Factura> facturas) {
        StringBuilder resumen = new StringBuilder();
        double total = 0;
        for (Factura factura : facturas) {
            if (factura.getIdFactura() != 0) {
                resumen.append("Factura #").append(factura.getIdFactura()).append(" · ");
            }
            resumen.append(String.format("Pedido #%d%nMonto bruto: %,.2f   Descuento: %,.2f%n"
                    + "Subtotal: %,.2f   IVA: %,.2f   Total: %,.2f%n%n", factura.getPedido().getIdVenta(),
                    factura.getMontoBruto(), factura.getDescuento(), factura.getSubtotal(),
                    factura.getImpuesto(), factura.getTotalNeto()));
            total += factura.getTotalNeto();
        }
        resumen.append(String.format("Total de la mesa: %,.2f", total));
        txtCuenta.setText(resumen.toString());
        txtCuenta.setCaretPosition(0);
    }

    private void intentar(Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException | IllegalStateException error) {
            lblEstado.setText(error.getMessage());
            JOptionPane.showMessageDialog(this, error.getMessage(), "Caja", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cmbMesaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbMesaActionPerformed
        if (datos != null) {
            lblEstado.setText(" ");
            FormulariosRestaurante.mostrarErrorEn(lblEstado, this::cargarEntregados);
        }
    }//GEN-LAST:event_cmbMesaActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        FormulariosRestaurante.mostrarErrorEn(lblEstado, () -> {
            actualizarListas();
            lblEstado.setText("Listas actualizadas.");
        });
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnCalcularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalcularActionPerformed
        intentar(() -> {
            cargarEntregados();
            Mesa mesa = mesaSeleccionada();
            cuenta = prepararCuenta(mesa);
            mesaDeLaCuenta = mesa;
            mostrarCuenta(cuenta);
            btnCobrar.setEnabled(true);
            lblEstado.setText("Cuenta lista. Puedes aplicar una promoción antes de pagar.");
        });
    }//GEN-LAST:event_btnCalcularActionPerformed

    private void btnAplicarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAplicarActionPerformed
        intentar(() -> {
            int indice = cmbPromocion.getSelectedIndex() - 1;
            if (indice < 0) {
                throw new IllegalArgumentException("Selecciona una promoción activa.");
            }
            if (cuenta.isEmpty()) {
                throw new IllegalArgumentException("Calcula la cuenta antes de aplicar la promoción.");
            }
            if (cuenta.get(0).getPromocion() != null) {
                throw new IllegalArgumentException("La cuenta ya tiene una promoción. Calcula de nuevo para cambiarla.");
            }
            Promocion promocion = promociones.get(indice);
            for (Factura factura : cuenta) {
                if (!factura.aplicarPromocion(promocion)) {
                    throw new IllegalArgumentException("La promoción ya no está disponible.");
                }
            }
            mostrarCuenta(cuenta);
            lblEstado.setText("Promoción aplicada.");
        });
    }//GEN-LAST:event_btnAplicarActionPerformed

    private void btnCobrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCobrarActionPerformed
        intentar(() -> {
            if (cuenta.isEmpty()) {
                throw new IllegalArgumentException("Calcula la cuenta antes de pagar.");
            }
            List<Factura> pagadas = datos.cobrar(mesaDeLaCuenta, cuenta);
            cargarEntregados();
            mostrarDetalle(pagadas.stream().map(Factura::getPedido).toList());
            mostrarCuenta(pagadas);
            lblEstado.setText(datos.esVistaPrevia() ? "Cuenta pagada en la vista previa." : "Cuenta pagada y facturas guardadas.");
        });
    }//GEN-LAST:event_btnCobrarActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        intentar(() -> {
            Mesa mesa = mesaSeleccionada();
            datos.liberarMesa(mesa);
            cargarMesas();
            cargarEntregados();
            lblEstado.setText("Mesa cerrada y disponible.");
        });
    }//GEN-LAST:event_btnCerrarActionPerformed

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblMesa = new javax.swing.JLabel();
        cmbMesa = new javax.swing.JComboBox<>();
        lblPromocion = new javax.swing.JLabel();
        cmbPromocion = new javax.swing.JComboBox<>();
        btnAplicar = new javax.swing.JButton();
        lblEntregados = new javax.swing.JLabel();
        btnActualizar = new javax.swing.JButton();
        scrollEntregados = new javax.swing.JScrollPane();
        tblEntregados = new javax.swing.JTable();
        lblDetalle = new javax.swing.JLabel();
        scrollDetalle = new javax.swing.JScrollPane();
        tblDetalle = new javax.swing.JTable();
        btnCalcular = new javax.swing.JButton();
        btnCobrar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();
        scrollTotales = new javax.swing.JScrollPane();
        txtCuenta = new javax.swing.JTextArea();
        lblEstado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Caja - Facturación");

        lblMesa.setText("Mesa");
        lblMesa.setLabelFor(cmbMesa);
        cmbMesa.addActionListener(this::cmbMesaActionPerformed);
        lblPromocion.setText("Promoción");
        lblPromocion.setLabelFor(cmbPromocion);
        btnAplicar.setText("Aplicar promoción");
        btnAplicar.addActionListener(this::btnAplicarActionPerformed);
        lblEntregados.setText("Pedidos entregados");
        btnActualizar.setText("Actualizar pedidos");
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);
        tblEntregados.setModel(new javax.swing.table.DefaultTableModel(new Object[0][0], new String[]{"Pedido", "Mesa", "Hora"}) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        lblDetalle.setText("Detalle de la cuenta");
        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(new Object[0][0], new String[]{"Pedido", "Plato", "Cantidad", "Importe"}) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        btnCalcular.setText("Calcular cuenta");
        btnCalcular.addActionListener(this::btnCalcularActionPerformed);
        btnCobrar.setText("Pagar");
        btnCobrar.addActionListener(this::btnCobrarActionPerformed);
        btnCerrar.setText("Liberar mesa");
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);
        txtCuenta.setEditable(false);
        txtCuenta.setColumns(34);
        txtCuenta.setRows(5);
        txtCuenta.setLineWrap(true);
        txtCuenta.setWrapStyleWord(true);
        lblEstado.setText(" ");

        scrollEntregados.setViewportView(tblEntregados);

        scrollDetalle.setViewportView(tblDetalle);

        scrollTotales.setViewportView(txtCuenta);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(18)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblMesa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(cmbMesa, 0, 182, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(lblPromocion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(cmbPromocion, 0, 182, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(btnAplicar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblEntregados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(scrollEntregados, 0, 714, Short.MAX_VALUE)
                        .addComponent(lblDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(scrollDetalle, 0, 714, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnCalcular, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnCobrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(scrollTotales, 0, 714, Short.MAX_VALUE)
                        .addComponent(lblEstado, 0, 714, Short.MAX_VALUE))
                    .addGap(18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblMesa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cmbMesa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblPromocion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cmbPromocion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnAplicar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblEntregados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addComponent(scrollEntregados, 0, 112, Short.MAX_VALUE)
                    .addGap(10)
                    .addComponent(lblDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addComponent(scrollDetalle, 0, 112, Short.MAX_VALUE)
                    .addGap(10)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnCalcular, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnCobrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addComponent(scrollTotales, 0, 156, Short.MAX_VALUE)
                    .addGap(10)
                    .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
        );

        pack();
    }
    // </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblMesa;
    private javax.swing.JComboBox<Modelo.Mesa> cmbMesa;
    private javax.swing.JLabel lblPromocion;
    private javax.swing.JComboBox<String> cmbPromocion;
    private javax.swing.JButton btnAplicar;
    private javax.swing.JLabel lblEntregados;
    private javax.swing.JButton btnActualizar;
    private javax.swing.JScrollPane scrollEntregados;
    private javax.swing.JTable tblEntregados;
    private javax.swing.JLabel lblDetalle;
    private javax.swing.JScrollPane scrollDetalle;
    private javax.swing.JTable tblDetalle;
    private javax.swing.JButton btnCalcular;
    private javax.swing.JButton btnCobrar;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JScrollPane scrollTotales;
    private javax.swing.JTextArea txtCuenta;
    private javax.swing.JLabel lblEstado;
    // End of variables declaration//GEN-END:variables
}
