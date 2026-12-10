/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Vista;

import Logica.ConsultasCategoria;
import Logica.ConsultasIngrediente;
import Logica.ConsultasPlato;
import Modelo.Categoria;
import Modelo.Ingrediente;
import Modelo.Plato;
import Modelo.Receta;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author clari
 */
public class FrmPlatos extends javax.swing.JFrame {

    private final ConsultasPlato consultasPlato = new ConsultasPlato();
    private final ConsultasCategoria consultasCategoria = new ConsultasCategoria();
    private final ConsultasIngrediente consultasIngrediente = new ConsultasIngrediente();
    private List<Plato> platos;
    private List<Categoria> categorias;
    private List<Ingrediente> ingredientes;
    private Plato seleccionado;
    private Plato borrador = new Plato(0, "", 0, null, true);

    public FrmPlatos() {
        initComponents();
        cargarCombos();
        cargarTabla();
        limpiarCampos();
    }

    private void cargarCombos() {
        categorias = consultasCategoria.listarCategorias();
        for (Categoria categoria : categorias) {
            cmbCategoria.addItem(categoria.getNombre());
        }
        ingredientes = consultasIngrediente.listarIngredientes();
        for (Ingrediente ingrediente : ingredientes) {
            cmbIngrediente.addItem(ingrediente.getNombre());
        }
        btnAgregarIngrediente.setEnabled(!ingredientes.isEmpty());
    }

    private void cargarTabla() {
        DefaultTableModel modelo = (DefaultTableModel) tblPlatos.getModel();
        modelo.setRowCount(0);
        platos = consultasPlato.listarPlatos();
        for (Plato plato : platos) {
            modelo.addRow(new Object[]{plato.getIdPlato(), plato.getNombre(),
                plato.getCategoria().getNombre(), plato.getPrecio(), plato.isDisponible()});
        }
    }

    private void cargarReceta(Plato plato) {
        DefaultTableModel modelo = (DefaultTableModel) tblReceta.getModel();
        modelo.setRowCount(0);
        for (Receta receta : plato.getRecetas()) {
            Ingrediente ingrediente = receta.getIngrediente();
            modelo.addRow(new Object[]{ingrediente.getNombre(), receta.getCantidadPorPlato(),
                ingrediente.getUnidadMedida()});
        }
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtPrecio.setText("");
        txtCantidadReceta.setText("");
        cmbCategoria.setSelectedIndex(-1);
        cmbIngrediente.setSelectedIndex(-1);
        chkDisponible.setSelected(true);
        tblPlatos.clearSelection();
        seleccionado = null;
        borrador = new Plato(0, "", 0, null, true);
        cargarReceta(borrador);
        actualizarBotones();
    }

    private void actualizarBotones() {
        btnGuardar.setEnabled(seleccionado == null);
        btnModificar.setEnabled(seleccionado != null);
        btnEliminar.setEnabled(seleccionado != null);
    }

    private double leerNumeroPositivo(String texto) {
        try {
            double numero = Double.parseDouble(texto.trim());
            if (numero > 0 && numero < Double.POSITIVE_INFINITY) {
                return numero;
            }
        } catch (NumberFormatException e) {
            return 0;
        }
        return 0;
    }

    private Plato leerPlato(int id) {
        String nombre = txtNombre.getText().trim();
        double precio = leerNumeroPositivo(txtPrecio.getText());
        int indice = cmbCategoria.getSelectedIndex();
        if (nombre.isEmpty() || precio <= 0 || indice < 0) {
            JOptionPane.showMessageDialog(this, "Indique un nombre, un precio mayor a cero y una categoría.");
            return null;
        }
        return new Plato(id, nombre, precio, categorias.get(indice), chkDisponible.isSelected());
    }

    private void guardarPlato() {
        Plato plato = leerPlato(0);
        if (plato == null) {
            return;
        }
        if (borrador.getRecetas().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregue al menos un ingrediente a la receta.");
            return;
        }
        for (Receta receta : borrador.getRecetas()) {
            plato.agregarIngrediente(receta.getIngrediente(), receta.getCantidadPorPlato());
        }
        if (!consultasPlato.registrarPlato(plato)) {
            JOptionPane.showMessageDialog(this, "No se pudo registrar el plato con su receta.");
            return;
        }
        JOptionPane.showMessageDialog(this, "Plato registrado.");
        cargarTabla();
        limpiarCampos();
    }

    private void modificarPlato() {
        if (seleccionado == null) {
            return;
        }
        Plato plato = leerPlato(seleccionado.getIdPlato());
        if (plato == null) {
            return;
        }
        if (consultasPlato.modificarPlato(plato)) {
            JOptionPane.showMessageDialog(this, "Plato modificado.");
            cargarTabla();
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo modificar el plato.");
        }
    }

    private void eliminarPlato() {
        if (seleccionado == null) {
            return;
        }
        if (consultasPlato.eliminarPlato(seleccionado)) {
            JOptionPane.showMessageDialog(this, "Plato eliminado.");
            cargarTabla();
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo eliminar el plato. Si está en pedidos, desmárquelo como disponible.");
        }
    }

    private void seleccionarPlato() {
        int fila = tblPlatos.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Plato plato = platos.get(fila);
        if (!consultasPlato.buscarReceta(plato)) {
            limpiarCampos();
            JOptionPane.showMessageDialog(this, "No se pudo cargar la receta del plato.");
            return;
        }
        seleccionado = plato;
        txtNombre.setText(plato.getNombre());
        txtPrecio.setText("" + plato.getPrecio());
        txtCantidadReceta.setText("");
        for (int i = 0; i < categorias.size(); i++) {
            if (categorias.get(i).getId() == plato.getCategoria().getId()) {
                cmbCategoria.setSelectedIndex(i);
                break;
            }
        }
        chkDisponible.setSelected(plato.isDisponible());
        cargarReceta(plato);
        actualizarBotones();
    }

    private void agregarIngrediente() {
        int indice = cmbIngrediente.getSelectedIndex();
        double cantidad = leerNumeroPositivo(txtCantidadReceta.getText());
        if (indice < 0 || cantidad <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un ingrediente e indique una cantidad mayor a cero.");
            return;
        }
        Ingrediente ingrediente = ingredientes.get(indice);
        Plato plato = borrador;
        if (seleccionado != null) {
            plato = seleccionado;
        }
        for (Receta receta : plato.getRecetas()) {
            if (receta.getIngrediente().getIdIngrediente() == ingrediente.getIdIngrediente()) {
                JOptionPane.showMessageDialog(this, "Ese ingrediente ya está en la receta.");
                return;
            }
        }
        if (seleccionado != null && !consultasPlato.agregarIngrediente(plato, ingrediente, cantidad)) {
            JOptionPane.showMessageDialog(this, "No se pudo agregar el ingrediente.");
            return;
        }
        plato.agregarIngrediente(ingrediente, cantidad);
        txtCantidadReceta.setText("");
        cargarReceta(plato);
    }

    private void quitarIngrediente() {
        int fila = tblReceta.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un ingrediente de la receta.");
            return;
        }
        Plato plato = borrador;
        if (seleccionado != null) {
            plato = seleccionado;
            if (plato.getRecetas().size() == 1) {
                JOptionPane.showMessageDialog(this, "El plato debe tener al menos un ingrediente.");
                return;
            }
            Ingrediente ingrediente = plato.getRecetas().get(fila).getIngrediente();
            if (!consultasPlato.quitarIngrediente(plato, ingrediente)) {
                JOptionPane.showMessageDialog(this, "No se pudo quitar el ingrediente.");
                return;
            }
        }
        plato.getRecetas().remove(fila);
        cargarReceta(plato);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblNombre = new javax.swing.JLabel();
        lblPrecio = new javax.swing.JLabel();
        lblCategoria = new javax.swing.JLabel();
        lblIngrediente = new javax.swing.JLabel();
        lblCantidadReceta = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        txtPrecio = new javax.swing.JTextField();
        txtCantidadReceta = new javax.swing.JTextField();
        cmbCategoria = new javax.swing.JComboBox<>();
        cmbIngrediente = new javax.swing.JComboBox<>();
        chkDisponible = new javax.swing.JCheckBox();
        jSeparator1 = new javax.swing.JSeparator();
        btnAgregarIngrediente = new javax.swing.JButton();
        btnQuitarIngrediente = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        tblRecetaScroll = new javax.swing.JScrollPane();
        tblReceta = new javax.swing.JTable();
        tblPlatosScroll = new javax.swing.JScrollPane();
        tblPlatos = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Platos");

        lblNombre.setText("Nombre");

        lblPrecio.setText("Precio");

        lblCategoria.setText("Categoría");

        lblIngrediente.setText("Ingrediente");

        lblCantidadReceta.setText("Cantidad por plato");

        chkDisponible.setText("Disponible");
        chkDisponible.setSelected(true);

        btnAgregarIngrediente.setText("Agregar ingrediente");
        btnAgregarIngrediente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarIngredienteActionPerformed(evt);
            }
        });

        btnQuitarIngrediente.setText("Quitar ingrediente");
        btnQuitarIngrediente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuitarIngredienteActionPerformed(evt);
            }
        });

        btnGuardar.setText("Guardar");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnModificar.setText("Modificar");
        btnModificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModificarActionPerformed(evt);
            }
        });

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        tblReceta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Ingrediente", "Cantidad", "Unidad"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblRecetaScroll.setViewportView(tblReceta);

        tblPlatos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Id", "Nombre", "Categoría", "Precio", "Disponible"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPlatos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPlatosMouseClicked(evt);
            }
        });
        tblPlatosScroll.setViewportView(tblPlatos);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(lblPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(cmbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(chkDisponible, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jSeparator1, 0, 684, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblIngrediente, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(cmbIngrediente, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(lblCantidadReceta, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(txtCantidadReceta, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAgregarIngrediente)
                        .addGap(10, 10, 10)
                        .addComponent(btnQuitarIngrediente))
                    .addComponent(tblRecetaScroll, 0, 684, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnGuardar)
                        .addGap(10, 10, 10)
                        .addComponent(btnModificar)
                        .addGap(10, 10, 10)
                        .addComponent(btnEliminar)
                        .addGap(10, 10, 10)
                        .addComponent(btnLimpiar))
                    .addComponent(tblPlatosScroll, 0, 684, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNombre)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPrecio)
                    .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCategoria)
                    .addComponent(cmbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkDisponible))
                .addGap(14, 14, 14)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 3, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblIngrediente)
                    .addComponent(cmbIngrediente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCantidadReceta)
                    .addComponent(txtCantidadReceta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAgregarIngrediente)
                    .addComponent(btnQuitarIngrediente))
                .addGap(8, 8, 8)
                .addComponent(tblRecetaScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar)
                    .addComponent(btnModificar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar))
                .addGap(8, 8, 8)
                .addComponent(tblPlatosScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 193, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnAgregarIngredienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarIngredienteActionPerformed
        agregarIngrediente();
    }//GEN-LAST:event_btnAgregarIngredienteActionPerformed

    private void btnQuitarIngredienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarIngredienteActionPerformed
        quitarIngrediente();
    }//GEN-LAST:event_btnQuitarIngredienteActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardarPlato();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarActionPerformed
        modificarPlato();
    }//GEN-LAST:event_btnModificarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminarPlato();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarCampos();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void tblPlatosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPlatosMouseClicked
        seleccionarPlato();
    }//GEN-LAST:event_tblPlatosMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregarIngrediente;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnQuitarIngrediente;
    private javax.swing.JCheckBox chkDisponible;
    private javax.swing.JComboBox<String> cmbCategoria;
    private javax.swing.JComboBox<String> cmbIngrediente;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblCantidadReceta;
    private javax.swing.JLabel lblCategoria;
    private javax.swing.JLabel lblIngrediente;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblPrecio;
    private javax.swing.JTable tblPlatos;
    private javax.swing.JScrollPane tblPlatosScroll;
    private javax.swing.JTable tblReceta;
    private javax.swing.JScrollPane tblRecetaScroll;
    private javax.swing.JTextField txtCantidadReceta;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtPrecio;
    // End of variables declaration//GEN-END:variables
}
