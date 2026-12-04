package Formularios;

import Modelo.DetallePedido;
import Modelo.EstadoPedido;
import Modelo.Mesa;
import Modelo.Pedido;
import Modelo.Plato;
import Modelo.Usuario;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JOptionPane;

public class VentanaPedidos extends javax.swing.JFrame {

    private FormulariosRestaurante datos;
    private Usuario mesero;
    private Pedido borrador;
    private List<Plato> menu = List.of();
    private List<Pedido> seguimiento = List.of();

    public VentanaPedidos() {
        initComponents();
    }

    VentanaPedidos(FormulariosRestaurante datos, Usuario mesero) {
        this();
        this.datos = datos;
        this.mesero = mesero;
        recargarMesas();
        recargarMenu();
        cargarSeguimiento();
        mostrarBorrador();
    }

    private void recargarMesas() {
        Mesa anterior = (Mesa) cmbMesa.getSelectedItem();
        List<Mesa> mesas = datos.listarMesas();
        FormulariosRestaurante.llenar(cmbMesa, mesas);
        if (anterior != null) {
            mesas.stream().filter(mesa -> mesa.getNumeroMesa() == anterior.getNumeroMesa()).findFirst()
                    .ifPresent(cmbMesa::setSelectedItem);
        }
    }

    private void recargarMenu() {
        menu = datos.listarPlatos().stream().filter(Plato::isDisponible).toList();
        FormulariosRestaurante.llenarTabla(tblMenu, menu,
                plato -> new Object[]{plato.getNombre(), plato.getCategoria(), plato.getPrecio()},
                "Plato", "Categoría", "Precio");
    }

    private void cargarSeguimiento() {
        Pedido elegido = FormulariosRestaurante.seleccionado(tblSeguimiento, seguimiento);
        seguimiento = datos.listarPedidos(EstadoPedido.RECIBIDO, EstadoPedido.LISTO);
        FormulariosRestaurante.llenarTabla(tblSeguimiento, seguimiento,
                p -> new Object[]{p.getIdVenta(), p.getMesa().getNumeroMesa(), p.getEstado(), p.getFechaHora()},
                "Pedido", "Mesa", "Estado", "Hora");
        if (elegido != null) {
            for (int i = 0; i < seguimiento.size(); i++) {
                if (seguimiento.get(i).getIdVenta() == elegido.getIdVenta()) {
                    tblSeguimiento.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
    }

    void recibirAviso(String mensaje) {
        if (AvisosRestaurante.PEDIDO_LISTO.equals(mensaje)) {
            cargarSeguimiento();
        } else if (AvisosRestaurante.PEDIDO_PAGADO.equals(mensaje)) {
            recargarMesas();
        }
    }

    private void mostrarBorrador() {
        List<DetallePedido> detalles = borrador == null ? List.of() : borrador.getDetalles();
        FormulariosRestaurante.llenarTabla(tblDetalle, detalles,
                d -> new Object[]{d.getPlato().getNombre(), d.getCantidad(), d.getPrecioUnitario(), d.calcularSubtotalLinea()},
                "Plato", "Cantidad", "Precio unitario", "Importe");
        lblSubtotal.setText(String.format("Subtotal: %,.2f", borrador == null ? 0.0 : borrador.calcularSubtotal()));
        btnQuitar.setEnabled(!detalles.isEmpty());
        btnEnviar.setEnabled(!detalles.isEmpty());
    }

    private void error(RuntimeException error) {
        lblEstado.setText(error.getMessage());
        JOptionPane.showMessageDialog(this, error.getMessage(), "Pedidos", JOptionPane.ERROR_MESSAGE);
    }

    private void cambiarPedido(EstadoPedido destino) {
        Pedido pedido = FormulariosRestaurante.seleccionado(tblSeguimiento, seguimiento);
        if (pedido == null) {
            lblEstado.setText("Selecciona un pedido en la tabla.");
            return;
        }
        if (destino == EstadoPedido.CANCELADO && pedido.getEstado() != EstadoPedido.RECIBIDO) {
            error(new IllegalArgumentException("Solo se puede cancelar un pedido recibido."));
            return;
        }
        if (destino == EstadoPedido.CANCELADO && JOptionPane.showConfirmDialog(this,
                "¿Cancelar el pedido #" + pedido.getIdVenta() + " y devolver el stock?", "Cancelar pedido",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            datos.cambiarEstado(pedido, destino);
            cargarSeguimiento();
            lblEstado.setText(destino == EstadoPedido.CANCELADO ? "Pedido cancelado. Stock devuelto." : "Pedido entregado.");
        } catch (IllegalArgumentException | IllegalStateException fallo) {
            cargarSeguimiento();
            error(fallo);
        }
    }

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        Mesa mesa = (Mesa) cmbMesa.getSelectedItem();
        Plato plato = FormulariosRestaurante.seleccionado(tblMenu, menu);
        if (mesa == null || plato == null) {
            lblEstado.setText("Selecciona una mesa y un plato disponible.");
            return;
        }
        try {
            int cantidad = FormulariosRestaurante.enteroPositivo(txtCantidad.getText(), "Cantidad");
            if (borrador == null) {
                borrador = new Pedido(0, mesa, mesero);
            }
            for (DetallePedido anterior : borrador.getDetalles()) {
                if (anterior.getPlato().getIdPlato() == plato.getIdPlato()
                        && cantidad > Integer.MAX_VALUE - anterior.getCantidad()) {
                    throw new IllegalArgumentException("La cantidad acumulada es demasiado grande.");
                }
            }
            borrador.agregarPlato(plato, cantidad);
            mostrarBorrador();
            lblEstado.setText("Plato agregado al pedido.");
        } catch (IllegalArgumentException fallo) {
            error(fallo);
        }
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnQuitarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarActionPerformed
        if (borrador == null) {
            return;
        }
        DetallePedido detalle = FormulariosRestaurante.seleccionado(tblDetalle, borrador.getDetalles());
        if (detalle == null) {
            lblEstado.setText("Selecciona un plato del pedido.");
        } else if (borrador.quitarPlato(detalle.getNumeroLinea())) {
            for (int i = 0; i < borrador.getDetalles().size(); i++) {
                borrador.getDetalles().get(i).setNumeroLinea(i + 1);
            }
            mostrarBorrador();
            lblEstado.setText("Plato quitado.");
        }
    }//GEN-LAST:event_btnQuitarActionPerformed

    private void btnEnviarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEnviarActionPerformed
        Mesa mesa = (Mesa) cmbMesa.getSelectedItem();
        if (mesa == null || borrador == null || borrador.getDetalles().isEmpty()) {
            lblEstado.setText("Selecciona una mesa y agrega al menos un plato.");
            return;
        }
        borrador.setMesa(mesa);
        borrador.setFechaHora(LocalDateTime.now());
        try {
            datos.registrarPedido(borrador);
            lblEstado.setText("Pedido #" + borrador.getIdVenta() + " enviado a cocina.");
            borrador = null;
            txtCantidad.setText("1");
            mostrarBorrador();
            recargarMesas();
            cargarSeguimiento();
        } catch (IllegalArgumentException | IllegalStateException fallo) {
            error(fallo);
        }
    }//GEN-LAST:event_btnEnviarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        recargarMesas();
        recargarMenu();
        cargarSeguimiento();
        lblEstado.setText("Listas actualizadas.");
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        cambiarPedido(EstadoPedido.CANCELADO);
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnEntregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEntregarActionPerformed
        cambiarPedido(EstadoPedido.ENTREGADO);
    }//GEN-LAST:event_btnEntregarActionPerformed

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pestanas = new javax.swing.JTabbedPane();
        panelToma = new javax.swing.JPanel();
        lblMesa = new javax.swing.JLabel();
        cmbMesa = new javax.swing.JComboBox<>();
        lblCantidad = new javax.swing.JLabel();
        txtCantidad = new javax.swing.JTextField();
        btnAgregar = new javax.swing.JButton();
        btnQuitar = new javax.swing.JButton();
        scrollMenu = new javax.swing.JScrollPane();
        tblMenu = new javax.swing.JTable();
        scrollDetalle = new javax.swing.JScrollPane();
        tblDetalle = new javax.swing.JTable();
        lblSubtotal = new javax.swing.JLabel();
        btnEnviar = new javax.swing.JButton();
        panelSeguimiento = new javax.swing.JPanel();
        scrollSeguimiento = new javax.swing.JScrollPane();
        tblSeguimiento = new javax.swing.JTable();
        btnActualizar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        btnEntregar = new javax.swing.JButton();
        lblEstado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Mesero - Pedidos");

        lblMesa.setText("Mesa");
        lblMesa.setLabelFor(cmbMesa);
        lblCantidad.setText("Cantidad");
        lblCantidad.setLabelFor(txtCantidad);
        txtCantidad.setColumns(7);
        txtCantidad.setText("1");
        btnAgregar.setText("Agregar plato");
        btnAgregar.addActionListener(this::btnAgregarActionPerformed);
        btnQuitar.setText("Quitar del pedido");
        btnQuitar.addActionListener(this::btnQuitarActionPerformed);
        tblMenu.setModel(new javax.swing.table.DefaultTableModel(new Object[0][0], new String[]{"Plato", "Categoría", "Precio"}) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(new Object[0][0], new String[]{"Plato", "Cantidad", "Precio unitario", "Importe"}) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        lblSubtotal.setText("Subtotal: 0.00");
        btnEnviar.setText("Enviar a cocina");
        btnEnviar.addActionListener(this::btnEnviarActionPerformed);
        tblSeguimiento.setModel(new javax.swing.table.DefaultTableModel(new Object[0][0], new String[]{"Pedido", "Mesa", "Estado", "Hora"}) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);
        btnCancelar.setText("Cancelar pedido");
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);
        btnEntregar.setText("Marcar entregado");
        btnEntregar.addActionListener(this::btnEntregarActionPerformed);
        lblEstado.setText(" ");

        scrollMenu.setViewportView(tblMenu);

        scrollDetalle.setViewportView(tblDetalle);

        javax.swing.GroupLayout panelTomaLayout = new javax.swing.GroupLayout(panelToma);
        panelToma.setLayout(panelTomaLayout);
        panelTomaLayout.setHorizontalGroup(
            panelTomaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelTomaLayout.createSequentialGroup()
                    .addGap(18)
                    .addGroup(panelTomaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelTomaLayout.createSequentialGroup()
                            .addComponent(lblMesa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(cmbMesa, 0, 310, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(lblCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnAgregar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(scrollMenu, 0, 680, Short.MAX_VALUE)
                        .addComponent(btnQuitar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(scrollDetalle, 0, 680, Short.MAX_VALUE)
                        .addGroup(panelTomaLayout.createSequentialGroup()
                            .addComponent(lblSubtotal, 0, 210, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(btnEnviar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGap(18))
        );
        panelTomaLayout.setVerticalGroup(
            panelTomaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelTomaLayout.createSequentialGroup()
                    .addGap(16)
                    .addGroup(panelTomaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblMesa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cmbMesa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnAgregar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addComponent(scrollMenu, 0, 145, Short.MAX_VALUE)
                    .addGap(10)
                    .addComponent(btnQuitar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addComponent(scrollDetalle, 0, 127, Short.MAX_VALUE)
                    .addGap(10)
                    .addGroup(panelTomaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblSubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnEnviar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(16))
        );

        scrollSeguimiento.setViewportView(tblSeguimiento);

        javax.swing.GroupLayout panelSeguimientoLayout = new javax.swing.GroupLayout(panelSeguimiento);
        panelSeguimiento.setLayout(panelSeguimientoLayout);
        panelSeguimientoLayout.setHorizontalGroup(
            panelSeguimientoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelSeguimientoLayout.createSequentialGroup()
                    .addGap(18)
                    .addGroup(panelSeguimientoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(scrollSeguimiento, 0, 680, Short.MAX_VALUE)
                        .addGroup(panelSeguimientoLayout.createSequentialGroup()
                            .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnEntregar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGap(18))
        );
        panelSeguimientoLayout.setVerticalGroup(
            panelSeguimientoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelSeguimientoLayout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(scrollSeguimiento, 0, 320, Short.MAX_VALUE)
                    .addGap(10)
                    .addGroup(panelSeguimientoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnEntregar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(16))
        );

        pestanas.addTab("Nuevo pedido", panelToma);

        pestanas.addTab("Recibidos y listos", panelSeguimiento);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(18)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(pestanas, 0, 730, Short.MAX_VALUE)
                        .addComponent(lblEstado, 0, 730, Short.MAX_VALUE))
                    .addGap(18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(pestanas, 0, 400, Short.MAX_VALUE)
                    .addGap(10)
                    .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
        );

        pack();
    }
    // </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane pestanas;
    private javax.swing.JPanel panelToma;
    private javax.swing.JLabel lblMesa;
    private javax.swing.JComboBox<Modelo.Mesa> cmbMesa;
    private javax.swing.JLabel lblCantidad;
    private javax.swing.JTextField txtCantidad;
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnQuitar;
    private javax.swing.JScrollPane scrollMenu;
    private javax.swing.JTable tblMenu;
    private javax.swing.JScrollPane scrollDetalle;
    private javax.swing.JTable tblDetalle;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JButton btnEnviar;
    private javax.swing.JPanel panelSeguimiento;
    private javax.swing.JScrollPane scrollSeguimiento;
    private javax.swing.JTable tblSeguimiento;
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnEntregar;
    private javax.swing.JLabel lblEstado;
    // End of variables declaration//GEN-END:variables
}
