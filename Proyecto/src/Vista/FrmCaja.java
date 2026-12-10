/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Vista;

import Logica.ConsultasFactura;
import Logica.ConsultasMesa;
import Logica.ConsultasPedido;
import Logica.ConsultasPromocion;
import Modelo.DetallePedido;
import Modelo.EstadoPedido;
import Modelo.Factura;
import Modelo.Mesa;
import Modelo.Pedido;
import Modelo.Promocion;
import Red.ConexionServidor;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author clari
 */
public class FrmCaja extends javax.swing.JFrame {

    private final ConsultasPedido consultasPedido = new ConsultasPedido();
    private final ConsultasPromocion consultasPromocion = new ConsultasPromocion();
    private final ConsultasFactura consultasFactura = new ConsultasFactura();
    private final ConsultasMesa consultasMesa = new ConsultasMesa();
    private List<Pedido> entregados;
    private List<Promocion> promociones;
    private Pedido seleccionado;
    private Factura factura;
    private Mesa ultimaMesa;

    public FrmCaja() {
        initComponents();
        cargarPromociones();
        cargarEntregados();
        actualizarBotones();
        iniciarEscucha();
    }

    private void cargarPromociones() {
        cmbPromocion.addItem("Sin promoción");
        promociones = consultasPromocion.listarPromocionesActivas();
        for (Promocion promocion : promociones) {
            cmbPromocion.addItem(promocion.getNombre() + " (" + promocion.getPorcentajeDescuento() + " %)");
        }
    }

    private void cargarEntregados() {
        DefaultTableModel modelo = (DefaultTableModel) tblEntregados.getModel();
        entregados = consultasPedido.listarPedidosPorEstado(EstadoPedido.ENTREGADO);
        modelo.setRowCount(0);
        int filaSeleccionada = -1;
        for (Pedido pedido : entregados) {
            if (seleccionado != null && pedido.getIdVenta() == seleccionado.getIdVenta()) {
                filaSeleccionada = modelo.getRowCount();
            }
            modelo.addRow(new Object[]{pedido.getIdVenta(), pedido.getMesa().getNumeroMesa()});
        }
        if (filaSeleccionada >= 0) {
            tblEntregados.setRowSelectionInterval(filaSeleccionada, filaSeleccionada);
        } else if (seleccionado != null) {
            limpiarPedido();
        }
    }

    private void actualizarBotones() {
        btnPagar.setEnabled(factura != null);
        boolean puedeAplicar = factura != null && factura.getPromocion() == null && !promociones.isEmpty();
        cmbPromocion.setEnabled(puedeAplicar);
        btnAplicar.setEnabled(puedeAplicar);
        btnLiberarMesa.setEnabled(ultimaMesa != null);
    }

    private void mostrarTotales() {
        if (factura == null) {
            lblMontoBruto.setText("₡0");
            lblDescuento.setText("₡0");
            lblSubtotal.setText("₡0");
            lblIva.setText("₡0");
            lblTotal.setText("₡0");
            return;
        }
        lblMontoBruto.setText("₡" + factura.getMontoBruto());
        lblDescuento.setText("₡" + factura.getDescuento());
        lblSubtotal.setText("₡" + factura.getSubtotal());
        lblIva.setText("₡" + factura.getImpuesto());
        lblTotal.setText("₡" + factura.getTotalNeto());
    }

    private void limpiarPedido() {
        seleccionado = null;
        factura = null;
        DefaultTableModel modelo = (DefaultTableModel) tblDetalle.getModel();
        modelo.setRowCount(0);
        cmbPromocion.setSelectedIndex(0);
        tblEntregados.clearSelection();
        mostrarTotales();
        actualizarBotones();
    }

    private String textoFactura() {
        String texto = "FACTURA #" + factura.getIdFactura() + "\n"
                + "Pedido #" + seleccionado.getIdVenta() + " - Mesa " + seleccionado.getMesa().getNumeroMesa() + "\n"
                + "Fecha: " + factura.getFechaEmision() + "\n\n";
        for (DetallePedido detalle : seleccionado.getDetalles()) {
            texto += detalle.getCantidad() + " x " + detalle.getPlato().getNombre()
                    + "  ₡" + detalle.calcularSubtotalLinea() + "\n";
        }
        texto += "\nMonto bruto: ₡" + factura.getMontoBruto()
                + "\nDescuento: ₡" + factura.getDescuento()
                + "\nSubtotal: ₡" + factura.getSubtotal()
                + "\nIVA 13 %: ₡" + factura.getImpuesto()
                + "\nTOTAL: ₡" + factura.getTotalNeto();
        return texto;
    }

    private boolean mesaTienePendientes(int numeroMesa) {
        EstadoPedido[] estados = {EstadoPedido.RECIBIDO, EstadoPedido.EN_PREPARACION,
            EstadoPedido.LISTO, EstadoPedido.ENTREGADO};
        for (EstadoPedido estado : estados) {
            for (Pedido pedido : consultasPedido.listarPedidosPorEstado(estado)) {
                if (pedido.getMesa().getNumeroMesa() == numeroMesa) {
                    return true;
                }
            }
        }
        return false;
    }

    private void iniciarEscucha() {
        Thread hiloEscucha = new Thread(new Runnable() {
            @Override
            public void run() {
                String mensaje = ConexionServidor.recibir();
                while (mensaje != null) {
                    if (mensaje.equals("PEDIDO_ENTREGADO")) {
                        java.awt.EventQueue.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                cargarEntregados();
                            }
                        });
                    }
                    mensaje = ConexionServidor.recibir();
                }
            }
        });
        hiloEscucha.start();
    }

    private void seleccionarPedido() {
        int fila = tblEntregados.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Pedido pedido = entregados.get(fila);
        if (!consultasPedido.buscarPedido(pedido) || pedido.getEstado() != EstadoPedido.ENTREGADO
                || pedido.getDetalles().isEmpty()) {
            limpiarPedido();
            cargarEntregados();
            JOptionPane.showMessageDialog(this, "No se pudo cargar un pedido entregado con detalle.");
            return;
        }
        seleccionado = pedido;
        factura = new Factura(0, pedido);
        DefaultTableModel modelo = (DefaultTableModel) tblDetalle.getModel();
        modelo.setRowCount(0);
        for (DetallePedido detalle : pedido.getDetalles()) {
            modelo.addRow(new Object[]{detalle.getPlato().getNombre(), detalle.getCantidad(), detalle.calcularSubtotalLinea()});
        }
        cmbPromocion.setSelectedIndex(0);
        txaFactura.setText("");
        mostrarTotales();
        actualizarBotones();
    }

    private void aplicarPromocion() {
        int indice = cmbPromocion.getSelectedIndex();
        if (factura == null || indice <= 0) {
            return;
        }
        if (factura.aplicarPromocion(promociones.get(indice - 1))) {
            mostrarTotales();
            actualizarBotones();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo aplicar la promoción.");
        }
    }

    void abrir() {
        cargarEntregados();
        setVisible(true);
    }

    private void pagarPedido() {
        if (factura == null) {
            return;
        }
        if (!consultasFactura.cobrarPedido(factura)) {
            JOptionPane.showMessageDialog(this, "No se pudo cobrar el pedido. Revise que siga entregado y vuelva a intentar.");
            cargarEntregados();
            return;
        }
        txaFactura.setText(textoFactura());
        txaFactura.setCaretPosition(0);
        ultimaMesa = seleccionado.getMesa();
        limpiarPedido();
        cargarEntregados();
        ConexionServidor.enviar("PEDIDO_PAGADO");
    }

    private void liberarMesa() {
        if (ultimaMesa == null) {
            return;
        }
        int numeroMesa = ultimaMesa.getNumeroMesa();
        if (mesaTienePendientes(numeroMesa)) {
            JOptionPane.showMessageDialog(this, "La mesa todavía tiene pedidos sin cobrar.");
            return;
        }
        if (consultasMesa.liberarMesa(ultimaMesa)) {
            JOptionPane.showMessageDialog(this, "Mesa " + numeroMesa + " liberada.");
            ultimaMesa = null;
            actualizarBotones();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo liberar la mesa.");
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblEntregados = new javax.swing.JLabel();
        lblPromocion = new javax.swing.JLabel();
        lblTituloBruto = new javax.swing.JLabel();
        lblMontoBruto = new javax.swing.JLabel();
        lblTituloDescuento = new javax.swing.JLabel();
        lblDescuento = new javax.swing.JLabel();
        lblTituloSubtotal = new javax.swing.JLabel();
        lblSubtotal = new javax.swing.JLabel();
        lblTituloIva = new javax.swing.JLabel();
        lblIva = new javax.swing.JLabel();
        lblTituloTotal = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        btnAplicar = new javax.swing.JButton();
        btnPagar = new javax.swing.JButton();
        btnLiberarMesa = new javax.swing.JButton();
        tblEntregadosScroll = new javax.swing.JScrollPane();
        tblEntregados = new javax.swing.JTable();
        tblDetalleScroll = new javax.swing.JScrollPane();
        tblDetalle = new javax.swing.JTable();
        cmbPromocion = new javax.swing.JComboBox<>();
        txaFacturaScroll = new javax.swing.JScrollPane();
        txaFactura = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Caja");

        lblEntregados.setText("Pedidos entregados");

        lblPromocion.setText("Promoción");

        lblTituloBruto.setText("Monto bruto:");

        lblMontoBruto.setText("₡0");

        lblTituloDescuento.setText("Descuento:");

        lblDescuento.setText("₡0");

        lblTituloSubtotal.setText("Subtotal:");

        lblSubtotal.setText("₡0");

        lblTituloIva.setText("IVA (13 %):");

        lblIva.setText("₡0");

        lblTituloTotal.setText("Total:");

        lblTotal.setText("₡0");

        btnAplicar.setText("Aplicar promoción");
        btnAplicar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAplicarActionPerformed(evt);
            }
        });

        btnPagar.setText("Pagar");
        btnPagar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPagarActionPerformed(evt);
            }
        });

        btnLiberarMesa.setText("Liberar mesa");
        btnLiberarMesa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLiberarMesaActionPerformed(evt);
            }
        });

        tblEntregados.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Pedido", "Mesa"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblEntregados.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblEntregadosMouseClicked(evt);
            }
        });
        tblEntregadosScroll.setViewportView(tblEntregados);

        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Plato", "Cantidad", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDetalleScroll.setViewportView(tblDetalle);

        txaFactura.setEditable(false);
        txaFactura.setColumns(24);
        txaFactura.setRows(7);
        txaFacturaScroll.setViewportView(txaFactura);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblEntregados, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(tblEntregadosScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(tblDetalleScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 438, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblPromocion, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(cmbPromocion, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnAplicar))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTituloBruto, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(lblTituloDescuento, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(lblTituloSubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(lblTituloIva, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(lblTituloTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblMontoBruto, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(lblDescuento, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(lblSubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(lblIva, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnPagar)
                        .addGap(10, 10, 10)
                        .addComponent(btnLiberarMesa))
                    .addComponent(txaFacturaScroll, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblEntregados)
                .addGap(7, 7, 7)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tblEntregadosScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 166, Short.MAX_VALUE)
                    .addComponent(tblDetalleScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 166, Short.MAX_VALUE))
                .addGap(13, 13, 13)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPromocion)
                    .addComponent(cmbPromocion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAplicar))
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTituloBruto)
                    .addComponent(lblTituloDescuento)
                    .addComponent(lblTituloSubtotal)
                    .addComponent(lblTituloIva)
                    .addComponent(lblTituloTotal))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMontoBruto)
                    .addComponent(lblDescuento)
                    .addComponent(lblSubtotal)
                    .addComponent(lblIva)
                    .addComponent(lblTotal))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPagar)
                    .addComponent(btnLiberarMesa))
                .addGap(8, 8, 8)
                .addComponent(txaFacturaScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 198, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnAplicarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAplicarActionPerformed
        aplicarPromocion();
    }//GEN-LAST:event_btnAplicarActionPerformed

    private void btnPagarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPagarActionPerformed
        pagarPedido();
    }//GEN-LAST:event_btnPagarActionPerformed

    private void btnLiberarMesaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLiberarMesaActionPerformed
        liberarMesa();
    }//GEN-LAST:event_btnLiberarMesaActionPerformed

    private void tblEntregadosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblEntregadosMouseClicked
        seleccionarPedido();
    }//GEN-LAST:event_tblEntregadosMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAplicar;
    private javax.swing.JButton btnLiberarMesa;
    private javax.swing.JButton btnPagar;
    private javax.swing.JComboBox<String> cmbPromocion;
    private javax.swing.JLabel lblDescuento;
    private javax.swing.JLabel lblEntregados;
    private javax.swing.JLabel lblIva;
    private javax.swing.JLabel lblMontoBruto;
    private javax.swing.JLabel lblPromocion;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JLabel lblTituloBruto;
    private javax.swing.JLabel lblTituloDescuento;
    private javax.swing.JLabel lblTituloIva;
    private javax.swing.JLabel lblTituloSubtotal;
    private javax.swing.JLabel lblTituloTotal;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JTable tblDetalle;
    private javax.swing.JScrollPane tblDetalleScroll;
    private javax.swing.JTable tblEntregados;
    private javax.swing.JScrollPane tblEntregadosScroll;
    private javax.swing.JTextArea txaFactura;
    private javax.swing.JScrollPane txaFacturaScroll;
    // End of variables declaration//GEN-END:variables
}
