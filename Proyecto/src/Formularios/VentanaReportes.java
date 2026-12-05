package Formularios;

import Modelo.DetallePedido;
import Modelo.Factura;
import Modelo.Ingrediente;
import Modelo.Rol;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JOptionPane;

public class VentanaReportes extends javax.swing.JFrame {

    private FormulariosRestaurante datos;

    public VentanaReportes() {
        initComponents();
        txtFecha.setText(LocalDate.now().toString());
    }

    VentanaReportes(FormulariosRestaurante datos, Rol rol) {
        this();
        this.datos = datos;
        if (rol == Rol.COCINERO) {
            lblFecha.setVisible(false);
            txtFecha.setVisible(false);
            btnVentas.setVisible(false);
            btnPlatos.setVisible(false);
            setTitle("Inventario de ingredientes");
            FormulariosRestaurante.mostrarErrorEn(lblEstado, this::mostrarInventario);
            pack();
        }
    }

    private void mostrarInventario() {
        List<Ingrediente> ingredientes = datos.listarIngredientes();
        FormulariosRestaurante.llenarTabla(tblResultados, ingredientes,
                i -> new Object[]{i.getIdIngrediente(), i.getNombre(), i.getCantidadStock(), i.getUnidadMedida()},
                "ID", "Ingrediente", "Stock", "Unidad");
        mostrarTitulo("Inventario de ingredientes", ingredientes.isEmpty());
        lblTotal.setText(" ");
    }

    private void mostrarTitulo(String titulo, boolean vacio) {
        lblReporte.setText(titulo);
        lblEstado.setText(vacio ? "Sin registros." : " ");
    }

    private void btnVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVentasActionPerformed
        try {
            LocalDate fecha = LocalDate.parse(txtFecha.getText().strip());
            List<Factura> ventas = datos.ventasDelDia(fecha);
            FormulariosRestaurante.llenarTabla(tblResultados, ventas,
                    f -> new Object[]{f.getIdFactura(), f.getPedido().getIdVenta(), f.getFechaEmision(),
                        f.getMontoBruto(), f.getDescuento(), f.getImpuesto(), f.getTotalNeto()},
                    "Factura", "Pedido", "Fecha", "Monto bruto", "Descuento", "IVA", "Total");
            mostrarTitulo("Ventas diarias · " + fecha, ventas.isEmpty());
            double total = ventas.stream().mapToDouble(Factura::getTotalNeto).sum();
            lblTotal.setText(String.format("Facturas pagadas: %d   Total del día: %,.2f", ventas.size(), total));
        } catch (DateTimeParseException error) {
            lblEstado.setText("Escribe una fecha válida con el formato AAAA-MM-DD.");
            JOptionPane.showMessageDialog(this, lblEstado.getText(), "Fecha inválida", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalStateException error) {
            lblEstado.setText(error.getMessage());
        }
    }//GEN-LAST:event_btnVentasActionPerformed

    private void btnPlatosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPlatosActionPerformed
        FormulariosRestaurante.mostrarErrorEn(lblEstado, () -> {
            List<DetallePedido> platos = datos.platosVendidos();
            FormulariosRestaurante.llenarTabla(tblResultados, platos,
                    d -> new Object[]{d.getPlato().getNombre(), d.getCantidad()}, "Plato", "Unidades vendidas");
            mostrarTitulo("Platos vendidos", platos.isEmpty());
            lblTotal.setText(" ");
        });
    }//GEN-LAST:event_btnPlatosActionPerformed

    private void btnInventarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInventarioActionPerformed
        FormulariosRestaurante.mostrarErrorEn(lblEstado, this::mostrarInventario);
    }//GEN-LAST:event_btnInventarioActionPerformed

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblFecha = new javax.swing.JLabel();
        txtFecha = new javax.swing.JTextField();
        btnVentas = new javax.swing.JButton();
        btnPlatos = new javax.swing.JButton();
        btnInventario = new javax.swing.JButton();
        lblReporte = new javax.swing.JLabel();
        scrollResultados = new javax.swing.JScrollPane();
        tblResultados = new javax.swing.JTable();
        lblTotal = new javax.swing.JLabel();
        lblEstado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Inventario y reportes");

        lblFecha.setText("Fecha (AAAA-MM-DD)");
        lblFecha.setLabelFor(txtFecha);
        txtFecha.setColumns(12);
        btnVentas.setText("Ventas diarias");
        btnVentas.addActionListener(this::btnVentasActionPerformed);
        btnPlatos.setText("Platos vendidos");
        btnPlatos.addActionListener(this::btnPlatosActionPerformed);
        btnInventario.setText("Inventario de ingredientes");
        btnInventario.addActionListener(this::btnInventarioActionPerformed);
        lblReporte.setText("Resultados");
        tblResultados.setModel(new javax.swing.table.DefaultTableModel(new Object[0][0], new String[]{"ID", "Fecha", "Detalle", "Total"}) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        lblTotal.setText(" ");
        lblEstado.setText(" ");

        scrollResultados.setViewportView(tblResultados);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(18)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnVentas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnPlatos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnInventario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(lblReporte, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(scrollResultados, 0, 700, Short.MAX_VALUE)
                        .addComponent(lblTotal, 0, 700, Short.MAX_VALUE)
                        .addComponent(lblEstado, 0, 700, Short.MAX_VALUE))
                    .addGap(18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnVentas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnPlatos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnInventario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addComponent(lblReporte, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addComponent(scrollResultados, 0, 300, Short.MAX_VALUE)
                    .addGap(10)
                    .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
        );

        pack();
    }
    // </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblFecha;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JButton btnVentas;
    private javax.swing.JButton btnPlatos;
    private javax.swing.JButton btnInventario;
    private javax.swing.JLabel lblReporte;
    private javax.swing.JScrollPane scrollResultados;
    private javax.swing.JTable tblResultados;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblEstado;
    // End of variables declaration//GEN-END:variables
}
