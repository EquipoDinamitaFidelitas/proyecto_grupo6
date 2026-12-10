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

        jPanel2 = new javax.swing.JPanel();
        lblTituloDescuento = new javax.swing.JLabel();
        btnPagar = new javax.swing.JButton();
        lblPromocion = new javax.swing.JLabel();
        cmbPromocion = new javax.swing.JComboBox<>();
        btnLiberarMesa = new javax.swing.JButton();
        txaFacturaScroll = new javax.swing.JScrollPane();
        txaFactura = new javax.swing.JTextArea();
        lblSubtotal = new javax.swing.JLabel();
        lblDescuento = new javax.swing.JLabel();
        tblEntregadosScroll = new javax.swing.JScrollPane();
        tblEntregados = new javax.swing.JTable();
        lblTituloSubtotal = new javax.swing.JLabel();
        lblTituloIva = new javax.swing.JLabel();
        btnAplicar = new javax.swing.JButton();
        lblTituloTotal = new javax.swing.JLabel();
        tblDetalleScroll = new javax.swing.JScrollPane();
        tblDetalle = new javax.swing.JTable();
        lblTotal = new javax.swing.JLabel();
        lblTituloBruto = new javax.swing.JLabel();
        lblMontoBruto = new javax.swing.JLabel();
        lblEntregados = new javax.swing.JLabel();
        lblIva = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Caja");
        setBackground(new java.awt.Color(250, 246, 240));
        setForeground(new java.awt.Color(250, 246, 240));
        setResizable(false);

        jPanel2.setBackground(new java.awt.Color(250, 246, 240));

        lblTituloDescuento.setForeground(new java.awt.Color(43, 37, 34));
        lblTituloDescuento.setText("Descuento:");

        btnPagar.setBackground(new java.awt.Color(91, 107, 58));
        btnPagar.setForeground(new java.awt.Color(255, 255, 255));
        btnPagar.setText("Pagar");
        btnPagar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPagarActionPerformed(evt);
            }
        });

        lblPromocion.setForeground(new java.awt.Color(43, 37, 34));
        lblPromocion.setText("Promoción");

        cmbPromocion.setBackground(new java.awt.Color(255, 255, 255));
        cmbPromocion.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 221, 211)));

        btnLiberarMesa.setBackground(new java.awt.Color(192, 83, 47));
        btnLiberarMesa.setForeground(new java.awt.Color(255, 255, 255));
        btnLiberarMesa.setText("Liberar mesa");
        btnLiberarMesa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLiberarMesaActionPerformed(evt);
            }
        });

        txaFacturaScroll.setBackground(new java.awt.Color(255, 255, 255));

        txaFactura.setEditable(false);
        txaFactura.setBackground(new java.awt.Color(255, 255, 255));
        txaFactura.setColumns(24);
        txaFactura.setRows(7);
        txaFacturaScroll.setViewportView(txaFactura);

        lblSubtotal.setForeground(new java.awt.Color(43, 37, 34));
        lblSubtotal.setText("₡0");

        lblDescuento.setForeground(new java.awt.Color(43, 37, 34));
        lblDescuento.setText("₡0");

        tblEntregadosScroll.setBackground(new java.awt.Color(255, 255, 255));

        tblEntregados.setBackground(new java.awt.Color(255, 255, 255));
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
        tblEntregados.setGridColor(new java.awt.Color(230, 221, 211));
        tblEntregados.setSelectionBackground(new java.awt.Color(91, 107, 58));
        tblEntregados.setSelectionForeground(new java.awt.Color(43, 37, 34));
        tblEntregados.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblEntregadosMouseClicked(evt);
            }
        });
        tblEntregadosScroll.setViewportView(tblEntregados);

        lblTituloSubtotal.setForeground(new java.awt.Color(43, 37, 34));
        lblTituloSubtotal.setText("Subtotal:");

        lblTituloIva.setForeground(new java.awt.Color(43, 37, 34));
        lblTituloIva.setText("IVA (13 %):");

        btnAplicar.setBackground(new java.awt.Color(192, 83, 47));
        btnAplicar.setForeground(new java.awt.Color(255, 255, 255));
        btnAplicar.setText("Aplicar promoción");
        btnAplicar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAplicarActionPerformed(evt);
            }
        });

        lblTituloTotal.setForeground(new java.awt.Color(91, 107, 58));
        lblTituloTotal.setText("Total:");

        tblDetalleScroll.setBackground(new java.awt.Color(255, 255, 255));

        tblDetalle.setBackground(new java.awt.Color(255, 255, 255));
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
        tblDetalle.setGridColor(new java.awt.Color(230, 221, 211));
        tblDetalle.setSelectionBackground(new java.awt.Color(91, 107, 58));
        tblDetalle.setSelectionForeground(new java.awt.Color(43, 37, 34));
        tblDetalleScroll.setViewportView(tblDetalle);

        lblTotal.setForeground(new java.awt.Color(91, 107, 58));
        lblTotal.setText("₡0");

        lblTituloBruto.setForeground(new java.awt.Color(43, 37, 34));
        lblTituloBruto.setText("Monto bruto:");

        lblMontoBruto.setForeground(new java.awt.Color(43, 37, 34));
        lblMontoBruto.setText("₡0");

        lblEntregados.setForeground(new java.awt.Color(43, 37, 34));
        lblEntregados.setText("Pedidos entregados");

        lblIva.setForeground(new java.awt.Color(43, 37, 34));
        lblIva.setText("₡0");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblEntregados, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txaFacturaScroll, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(tblEntregadosScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(tblDetalleScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 438, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(lblPromocion, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(cmbPromocion, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(btnAplicar)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(lblTituloBruto, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblTituloDescuento, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblTituloSubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblTituloIva, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblTituloTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(lblMontoBruto, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblDescuento, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblSubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblIva, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(btnPagar)
                                .addGap(10, 10, 10)
                                .addComponent(btnLiberarMesa)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblEntregados)
                .addGap(7, 7, 7)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tblEntregadosScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 182, Short.MAX_VALUE)
                    .addComponent(tblDetalleScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(13, 13, 13)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPromocion)
                    .addComponent(cmbPromocion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAplicar))
                .addGap(15, 15, 15)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTituloBruto)
                    .addComponent(lblTituloDescuento)
                    .addComponent(lblTituloSubtotal)
                    .addComponent(lblTituloIva)
                    .addComponent(lblTituloTotal))
                .addGap(4, 4, 4)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMontoBruto)
                    .addComponent(lblDescuento)
                    .addComponent(lblSubtotal)
                    .addComponent(lblIva)
                    .addComponent(lblTotal))
                .addGap(14, 14, 14)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPagar)
                    .addComponent(btnLiberarMesa))
                .addGap(8, 8, 8)
                .addComponent(txaFacturaScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 214, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
    private javax.swing.JPanel jPanel2;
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
