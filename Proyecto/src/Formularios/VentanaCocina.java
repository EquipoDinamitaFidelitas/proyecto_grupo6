package Formularios;

import Modelo.DetallePedido;
import Modelo.EstadoPedido;
import Modelo.Pedido;
import Red.AvisoPedido;
import java.util.List;
import javax.swing.JOptionPane;

public class VentanaCocina extends javax.swing.JFrame {

    private FormulariosRestaurante datos;
    private List<Pedido> lista = List.of();

    public VentanaCocina() {
        initComponents();
    }

    VentanaCocina(FormulariosRestaurante datos) {
        this();
        this.datos = datos;
        btnPreparar.setEnabled(false);
        btnListo.setEnabled(false);
        tblPedidos.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                FormulariosRestaurante.mostrarErrorEn(lblEstado, this::cargarDetalle);
            }
        });
        FormulariosRestaurante.mostrarErrorEn(lblEstado, this::cargarPedidos);
    }

    private void cargarPedidos() {
        Pedido elegido = FormulariosRestaurante.seleccionado(tblPedidos, lista);
        lista = datos.listarPedidos(EstadoPedido.RECIBIDO, EstadoPedido.EN_PREPARACION);
        FormulariosRestaurante.llenarTabla(tblPedidos, lista,
                p -> new Object[]{p.getIdVenta(), p.getMesa().getNumeroMesa(), p.getEstado(), p.getFechaHora()},
                "Pedido", "Mesa", "Estado", "Hora");
        cargarDetalle();
        if (elegido != null) {
            for (int i = 0; i < lista.size(); i++) {
                if (lista.get(i).getIdVenta() == elegido.getIdVenta()) {
                    tblPedidos.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
    }

    private void cargarDetalle() {
        Pedido pedido = FormulariosRestaurante.seleccionado(tblPedidos, lista);
        btnPreparar.setEnabled(false);
        btnListo.setEnabled(false);
        List<DetallePedido> detalles = List.of();
        try {
            if (pedido != null && datos.cargarDetalle(pedido)) {
                detalles = pedido.getDetalles();
                btnPreparar.setEnabled(!detalles.isEmpty() && pedido.getEstado().puedeCambiarA(EstadoPedido.EN_PREPARACION));
                btnListo.setEnabled(!detalles.isEmpty() && pedido.getEstado().puedeCambiarA(EstadoPedido.LISTO));
            }
        } finally {
            FormulariosRestaurante.llenarTabla(tblDetalle, detalles,
                    d -> new Object[]{d.getPlato().getNombre(), d.getCantidad()}, "Plato", "Cantidad");
        }
    }

    void recibirAviso(AvisoPedido aviso) {
        switch (aviso) {
            case NUEVO_PEDIDO, PEDIDO_CANCELADO, PEDIDO_EN_PREPARACION, PEDIDO_LISTO ->
                FormulariosRestaurante.mostrarErrorEn(lblEstado, this::cargarPedidos);
            default -> { }
        }
    }

    private void cambiarEstado(EstadoPedido destino) {
        Pedido pedido = FormulariosRestaurante.seleccionado(tblPedidos, lista);
        if (pedido == null) {
            return;
        }
        try {
            datos.cambiarEstado(pedido, destino);
            cargarPedidos();
            lblEstado.setText(destino == EstadoPedido.LISTO ? "Pedido listo para entregar." : "Preparación iniciada.");
        } catch (IllegalArgumentException | IllegalStateException error) {
            lblEstado.setText(error.getMessage());
            JOptionPane.showMessageDialog(this, error.getMessage(), "Cocina", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        FormulariosRestaurante.mostrarErrorEn(lblEstado, () -> {
            cargarPedidos();
            lblEstado.setText("Lista actualizada.");
        });
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnPrepararActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrepararActionPerformed
        cambiarEstado(EstadoPedido.EN_PREPARACION);
    }//GEN-LAST:event_btnPrepararActionPerformed

    private void btnListoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnListoActionPerformed
        cambiarEstado(EstadoPedido.LISTO);
    }//GEN-LAST:event_btnListoActionPerformed

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblPedidos = new javax.swing.JLabel();
        scrollPedido = new javax.swing.JScrollPane();
        tblPedidos = new javax.swing.JTable();
        lblDetalle = new javax.swing.JLabel();
        scrollDetalle = new javax.swing.JScrollPane();
        tblDetalle = new javax.swing.JTable();
        btnActualizar = new javax.swing.JButton();
        btnPreparar = new javax.swing.JButton();
        btnListo = new javax.swing.JButton();
        lblEstado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Cocina - Pedidos");

        lblPedidos.setText("Pedidos por preparar");
        tblPedidos.setModel(new javax.swing.table.DefaultTableModel(new Object[0][0], new String[]{"Pedido", "Mesa", "Estado", "Hora"}) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        lblDetalle.setText("Platos del pedido");
        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(new Object[0][0], new String[]{"Plato", "Cantidad"}) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        btnActualizar.setText("Actualizar pedidos");
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);
        btnPreparar.setText("Iniciar preparación");
        btnPreparar.addActionListener(this::btnPrepararActionPerformed);
        btnListo.setText("Marcar listo");
        btnListo.addActionListener(this::btnListoActionPerformed);
        lblEstado.setText(" ");

        scrollPedido.setViewportView(tblPedidos);

        scrollDetalle.setViewportView(tblDetalle);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(18)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblPedidos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(scrollPedido, 0, 630, Short.MAX_VALUE)
                        .addComponent(lblDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(scrollDetalle, 0, 630, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnPreparar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnListo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(lblEstado, 0, 630, Short.MAX_VALUE))
                    .addGap(18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblPedidos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addComponent(scrollPedido, 0, 174, Short.MAX_VALUE)
                    .addGap(10)
                    .addComponent(lblDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addComponent(scrollDetalle, 0, 137, Short.MAX_VALUE)
                    .addGap(10)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnPreparar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnListo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
        );

        pack();
    }
    // </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblPedidos;
    private javax.swing.JScrollPane scrollPedido;
    private javax.swing.JTable tblPedidos;
    private javax.swing.JLabel lblDetalle;
    private javax.swing.JScrollPane scrollDetalle;
    private javax.swing.JTable tblDetalle;
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnPreparar;
    private javax.swing.JButton btnListo;
    private javax.swing.JLabel lblEstado;
    // End of variables declaration//GEN-END:variables
}
