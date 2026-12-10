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

        jPanel1 = new javax.swing.JPanel();
        cmbIngrediente = new javax.swing.JComboBox<>();
        lblIngrediente = new javax.swing.JLabel();
        btnAgregarIngrediente = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        lblCategoria = new javax.swing.JLabel();
        lblCantidadReceta = new javax.swing.JLabel();
        btnModificar = new javax.swing.JButton();
        txtPrecio = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        cmbCategoria = new javax.swing.JComboBox<>();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        lblNombre = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        chkDisponible = new javax.swing.JCheckBox();
        lblPrecio = new javax.swing.JLabel();
        tblRecetaScroll = new javax.swing.JScrollPane();
        tblReceta = new javax.swing.JTable();
        tblPlatosScroll = new javax.swing.JScrollPane();
        tblPlatos = new javax.swing.JTable();
        txtCantidadReceta = new javax.swing.JTextField();
        btnQuitarIngrediente = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Platos");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(250, 246, 240));

        cmbIngrediente.setBackground(new java.awt.Color(255, 255, 255));
        cmbIngrediente.setForeground(new java.awt.Color(43, 37, 34));
        cmbIngrediente.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 221, 211)));

        lblIngrediente.setForeground(new java.awt.Color(43, 37, 34));
        lblIngrediente.setText("Ingrediente");

        btnAgregarIngrediente.setBackground(new java.awt.Color(91, 107, 58));
        btnAgregarIngrediente.setForeground(new java.awt.Color(255, 255, 255));
        btnAgregarIngrediente.setText("Agregar ingrediente");
        btnAgregarIngrediente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarIngredienteActionPerformed(evt);
            }
        });

        btnLimpiar.setBackground(new java.awt.Color(192, 83, 47));
        btnLimpiar.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        lblCategoria.setForeground(new java.awt.Color(43, 37, 34));
        lblCategoria.setText("Categoría");

        lblCantidadReceta.setForeground(new java.awt.Color(43, 37, 34));
        lblCantidadReceta.setText("Cantidad por plato");

        btnModificar.setBackground(new java.awt.Color(192, 83, 47));
        btnModificar.setForeground(new java.awt.Color(255, 255, 255));
        btnModificar.setText("Modificar");
        btnModificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModificarActionPerformed(evt);
            }
        });

        txtPrecio.setBackground(new java.awt.Color(255, 255, 255));
        txtPrecio.setForeground(new java.awt.Color(43, 37, 34));
        txtPrecio.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 221, 211)));

        txtNombre.setBackground(new java.awt.Color(255, 255, 255));
        txtNombre.setForeground(new java.awt.Color(43, 37, 34));
        txtNombre.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 221, 211)));

        cmbCategoria.setBackground(new java.awt.Color(255, 255, 255));
        cmbCategoria.setForeground(new java.awt.Color(43, 37, 34));
        cmbCategoria.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 221, 211)));

        btnGuardar.setBackground(new java.awt.Color(91, 107, 58));
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnEliminar.setBackground(new java.awt.Color(164, 22, 26));
        btnEliminar.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        lblNombre.setForeground(new java.awt.Color(43, 37, 34));
        lblNombre.setText("Nombre");

        chkDisponible.setForeground(new java.awt.Color(43, 37, 34));
        chkDisponible.setSelected(true);
        chkDisponible.setText("Disponible");

        lblPrecio.setForeground(new java.awt.Color(43, 37, 34));
        lblPrecio.setText("Precio");

        tblReceta.setBackground(new java.awt.Color(255, 255, 255));
        tblReceta.setForeground(new java.awt.Color(43, 37, 34));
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
        tblReceta.setSelectionBackground(new java.awt.Color(91, 107, 58));
        tblReceta.setSelectionForeground(new java.awt.Color(43, 37, 34));
        tblRecetaScroll.setViewportView(tblReceta);

        tblPlatos.setBackground(new java.awt.Color(255, 255, 255));
        tblPlatos.setForeground(new java.awt.Color(43, 37, 34));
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
        tblPlatos.setSelectionBackground(new java.awt.Color(91, 107, 58));
        tblPlatos.setSelectionForeground(new java.awt.Color(43, 37, 34));
        tblPlatos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPlatosMouseClicked(evt);
            }
        });
        tblPlatosScroll.setViewportView(tblPlatos);

        txtCantidadReceta.setBackground(new java.awt.Color(255, 255, 255));
        txtCantidadReceta.setForeground(new java.awt.Color(43, 37, 34));
        txtCantidadReceta.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 221, 211)));

        btnQuitarIngrediente.setBackground(new java.awt.Color(164, 22, 26));
        btnQuitarIngrediente.setForeground(new java.awt.Color(255, 255, 255));
        btnQuitarIngrediente.setText("Quitar ingrediente");
        btnQuitarIngrediente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuitarIngredienteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tblRecetaScroll, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tblPlatosScroll, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lblCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(cmbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(chkDisponible, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lblIngrediente, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(cmbIngrediente, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblCantidadReceta, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(txtCantidadReceta, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btnAgregarIngrediente)
                                .addGap(10, 10, 10)
                                .addComponent(btnQuitarIngrediente))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btnGuardar)
                                .addGap(10, 10, 10)
                                .addComponent(btnModificar)
                                .addGap(10, 10, 10)
                                .addComponent(btnEliminar)
                                .addGap(10, 10, 10)
                                .addComponent(btnLimpiar)))
                        .addGap(0, 109, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblNombre)
                        .addComponent(lblPrecio))
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPrecio, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblCategoria)
                            .addComponent(chkDisponible))
                        .addGap(15, 15, 15))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(cmbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)))
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 3, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblIngrediente)
                    .addComponent(cmbIngrediente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCantidadReceta)
                    .addComponent(txtCantidadReceta, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAgregarIngrediente)
                    .addComponent(btnQuitarIngrediente))
                .addGap(8, 8, 8)
                .addComponent(tblRecetaScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar)
                    .addComponent(btnModificar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar))
                .addGap(8, 8, 8)
                .addComponent(tblPlatosScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 247, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
    private javax.swing.JPanel jPanel1;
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
