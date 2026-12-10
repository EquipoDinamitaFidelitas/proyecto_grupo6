
package Vista;

import Logica.ConsultasPersonal;
import Modelo.Rol;
import Modelo.Usuario;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class FrmPersonal extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmPersonal.class.getName());
    private ConsultasPersonal consultasPersonal = new ConsultasPersonal();
    private List<Usuario> usuarios;
    private Usuario seleccionado;
    

    /**
     * Creates new form FrmPersonal
     */
    public FrmPersonal() {
        initComponents();
        cargarTabla();
    }
    
    private void cargarTabla(){
        DefaultTableModel modelo = (DefaultTableModel) tblPersonal.getModel();
        modelo.setRowCount(0);
        usuarios = consultasPersonal.listarUsuarios();
        for (Usuario u : usuarios) {
            modelo.addRow(new Object[]{u.getIdPersonal(), u.getNombreCompleto(), u.getUsuario(), u.getRol(), u.isActivo()});
        }
    }
    
    private boolean contrasenasValidas() {
        String clave = txtContrasena.getText();
        String confirmar = txtConfirmar.getText();
        if (clave.isEmpty()) {
            JOptionPane.showMessageDialog(this, "La contraseña no puede estar en blanco", "Faltan Campos", JOptionPane.ERROR_MESSAGE);
            return false;
        } else if (!clave.equals(confirmar)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    private void limpiar(){
        txtNombre.setText("");
        txtUsuario.setText("");
        txtContrasena.setText("");
        txtConfirmar.setText("");
        cmbRol.setSelectedIndex(0);
        chkActivo.setSelected(true);
    }
    
    private void guardar() {
        if(txtNombre.getText().isEmpty() || txtUsuario.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre o Usuario en blanco.", "Faltan campos", JOptionPane.ERROR_MESSAGE);
        } else if (contrasenasValidas()) {
            if(cmbRol.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(this, "Seleccione un rol de la lista.", "Rol no seleccionado.", JOptionPane.ERROR_MESSAGE);
            } else {
                Rol rol = Rol.valueOf((String) cmbRol.getSelectedItem());
                Usuario u = new Usuario(0, txtNombre.getText(), txtUsuario.getText(), txtContrasena.getText(), rol, chkActivo.isSelected());
                if (consultasPersonal.registrarUsuario(u)) {
                    JOptionPane.showMessageDialog(this, "Usuario Registrado", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    cargarTabla();
                    limpiar();
                } else {
                    JOptionPane.showMessageDialog(this, "No se pudo registrar el usuario (¿Repetido?)", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    private void modificar() {
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla", "Selección", JOptionPane.WARNING_MESSAGE);
        }else if (cmbRol.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un Rol de la lista.", "Selección", JOptionPane.ERROR_MESSAGE);
        } else {
            seleccionado.setNombreCompleto(txtNombre.getText());
            seleccionado.setUsuario(txtUsuario.getText());
            seleccionado.setRol(Rol.valueOf((String) cmbRol.getSelectedItem()));
            seleccionado.setActivo(chkActivo.isSelected());
            if (consultasPersonal.modificarUsuario(seleccionado)) {
                JOptionPane.showMessageDialog(this, "Usuario Modificado", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTabla();
                limpiar();
            } else {
                JOptionPane.showMessageDialog(null, "Usuario no fue modificado. Ocurrió un error.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void cambiarContrasena() {
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla", "Selección", JOptionPane.WARNING_MESSAGE);
        } else if (contrasenasValidas()) {
            if (consultasPersonal.cambiarContrasena(seleccionado, txtContrasena.getText())) {
                JOptionPane.showMessageDialog(this, "Contraseña cambiada con éxito", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiar();
            } else {
                JOptionPane.showMessageDialog(this, "Ocurrió un error, no se pudo modficiar.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void eliminar(){
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla", "Selección", JOptionPane.WARNING_MESSAGE);
        } else if (consultasPersonal.eliminarUsuario(seleccionado)) {
            JOptionPane.showMessageDialog(this, "Usuario Eliminado", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTabla();
            limpiar();
        } else {
            JOptionPane.showMessageDialog(this, "Ha ocurrido un error al eliminar el Usuario\n"
                                              + "Es posible que:\n"
                                              + "1. Tiene pedidos asignados: desmarque activo y modifique.\n"
                                              + "2. No fue posible eliminar el usuario de la base de datos por otra razón.", "Error", JOptionPane.ERROR_MESSAGE);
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

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtContrasena = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        txtConfirmar = new javax.swing.JTextField();
        cmbRol = new javax.swing.JComboBox<>();
        chkActivo = new javax.swing.JCheckBox();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPersonal = new javax.swing.JTable();
        jToolBar1 = new javax.swing.JToolBar();
        filler1 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 0), new java.awt.Dimension(32767, 32767));
        btnGuardar = new javax.swing.JButton();
        filler3 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 0), new java.awt.Dimension(32767, 32767));
        btnModificar = new javax.swing.JButton();
        filler4 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 0), new java.awt.Dimension(32767, 32767));
        btnCambiarContrasena = new javax.swing.JButton();
        filler5 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 0), new java.awt.Dimension(32767, 32767));
        btnEliminar = new javax.swing.JButton();
        filler6 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 0), new java.awt.Dimension(32767, 32767));
        btnLimpiar = new javax.swing.JButton();
        filler2 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 0), new java.awt.Dimension(32767, 32767));
        jLabel7 = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Menu de Personal");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(250, 246, 240));
        jPanel1.setForeground(new java.awt.Color(217, 160, 102));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(91, 107, 58));
        jLabel1.setText("Administación de Personal");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(43, 37, 34));
        jLabel2.setText("Nombre completo:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(43, 37, 34));
        jLabel3.setText("Contraseña :");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(43, 37, 34));
        jLabel4.setText("Confirmar contraseña:");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(43, 37, 34));
        jLabel5.setText("Rol:");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(43, 37, 34));
        jLabel6.setText("¿Activo?");

        txtContrasena.setBackground(new java.awt.Color(255, 255, 255));
        txtContrasena.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtContrasena.setForeground(new java.awt.Color(42, 29, 23));
        txtContrasena.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 221, 211)));

        txtNombre.setBackground(new java.awt.Color(255, 255, 255));
        txtNombre.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtNombre.setForeground(new java.awt.Color(42, 29, 23));
        txtNombre.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 221, 211)));

        txtConfirmar.setBackground(new java.awt.Color(255, 255, 255));
        txtConfirmar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtConfirmar.setForeground(new java.awt.Color(42, 29, 23));
        txtConfirmar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 221, 211)));

        cmbRol.setBackground(new java.awt.Color(255, 255, 255));
        cmbRol.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cmbRol.setForeground(new java.awt.Color(43, 37, 34));
        cmbRol.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECCIÓNE UN ROL ▼", "ADMINISTRADOR", "MESERO", "COCINERO", "CAJERO" }));
        cmbRol.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 221, 211)));

        chkActivo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chkActivo.setForeground(new java.awt.Color(43, 37, 34));
        chkActivo.setSelected(true);
        chkActivo.setText("<- Activo o Inactivo");

        tblPersonal.setBackground(new java.awt.Color(255, 255, 255));
        tblPersonal.setForeground(new java.awt.Color(43, 37, 34));
        tblPersonal.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Nombre", "Usuario", "Rol", "¿Activo?"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPersonal.setGridColor(new java.awt.Color(61, 43, 34));
        tblPersonal.setSelectionBackground(new java.awt.Color(91, 107, 58));
        tblPersonal.setSelectionForeground(new java.awt.Color(43, 37, 34));
        tblPersonal.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPersonalMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblPersonal);

        jToolBar1.setBackground(new java.awt.Color(250, 246, 240));
        jToolBar1.setRollover(true);
        jToolBar1.add(filler1);

        btnGuardar.setBackground(new java.awt.Color(91, 107, 58));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar");
        btnGuardar.setFocusable(false);
        btnGuardar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnGuardar.setMinimumSize(new java.awt.Dimension(100, 50));
        btnGuardar.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);
        jToolBar1.add(btnGuardar);
        jToolBar1.add(filler3);

        btnModificar.setBackground(new java.awt.Color(192, 83, 47));
        btnModificar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnModificar.setForeground(new java.awt.Color(255, 255, 255));
        btnModificar.setText("Modificar");
        btnModificar.setFocusable(false);
        btnModificar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnModificar.setMinimumSize(new java.awt.Dimension(100, 50));
        btnModificar.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnModificar.addActionListener(this::btnModificarActionPerformed);
        jToolBar1.add(btnModificar);
        jToolBar1.add(filler4);

        btnCambiarContrasena.setBackground(new java.awt.Color(192, 83, 47));
        btnCambiarContrasena.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnCambiarContrasena.setForeground(new java.awt.Color(255, 255, 255));
        btnCambiarContrasena.setText("CambiarContraseña");
        btnCambiarContrasena.setFocusable(false);
        btnCambiarContrasena.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnCambiarContrasena.setMinimumSize(new java.awt.Dimension(100, 50));
        btnCambiarContrasena.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnCambiarContrasena.addActionListener(this::btnCambiarContrasenaActionPerformed);
        jToolBar1.add(btnCambiarContrasena);
        jToolBar1.add(filler5);

        btnEliminar.setBackground(new java.awt.Color(229, 56, 59));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminar.setText("Eliminar");
        btnEliminar.setFocusable(false);
        btnEliminar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnEliminar.setMinimumSize(new java.awt.Dimension(100, 50));
        btnEliminar.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);
        jToolBar1.add(btnEliminar);
        jToolBar1.add(filler6);

        btnLimpiar.setBackground(new java.awt.Color(192, 83, 47));
        btnLimpiar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnLimpiar.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setFocusable(false);
        btnLimpiar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnLimpiar.setMinimumSize(new java.awt.Dimension(100, 50));
        btnLimpiar.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        jToolBar1.add(btnLimpiar);
        jToolBar1.add(filler2);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(43, 37, 34));
        jLabel7.setText("Usuario:");

        txtUsuario.setBackground(new java.awt.Color(255, 255, 255));
        txtUsuario.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtUsuario.setForeground(new java.awt.Color(42, 29, 23));
        txtUsuario.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 221, 211)));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(68, 68, 68)
                        .addComponent(jLabel2)
                        .addGap(18, 18, 18)
                        .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 318, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jToolBar1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtContrasena)
                            .addComponent(txtConfirmar)
                            .addComponent(cmbRol, 0, 318, Short.MAX_VALUE)
                            .addComponent(chkActivo)
                            .addComponent(txtUsuario, javax.swing.GroupLayout.Alignment.TRAILING))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 787, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addContainerGap())
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(28, 28, 28)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(txtContrasena, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(txtConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(cmbRol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(16, 16, 16)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(chkActivo))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 114, Short.MAX_VALUE)
                        .addComponent(jToolBar1, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(70, 70, 70))))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardar();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void tblPersonalMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPersonalMouseClicked
        int fila = tblPersonal.getSelectedRow();
        if (fila >=0) {
            seleccionado = usuarios.get(fila);
            txtNombre.setText(seleccionado.getNombreCompleto());
            txtUsuario.setText(seleccionado.getUsuario());
            cmbRol.setSelectedItem(seleccionado.getRol());
            chkActivo.setSelected(seleccionado.isActivo());
            txtContrasena.setText("");
        }
    }//GEN-LAST:event_tblPersonalMouseClicked

    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarActionPerformed
        modificar(); 
    }//GEN-LAST:event_btnModificarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminar();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnCambiarContrasenaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCambiarContrasenaActionPerformed
        cambiarContrasena();
    }//GEN-LAST:event_btnCambiarContrasenaActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmPersonal().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCambiarContrasena;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JCheckBox chkActivo;
    private javax.swing.JComboBox<String> cmbRol;
    private javax.swing.Box.Filler filler1;
    private javax.swing.Box.Filler filler2;
    private javax.swing.Box.Filler filler3;
    private javax.swing.Box.Filler filler4;
    private javax.swing.Box.Filler filler5;
    private javax.swing.Box.Filler filler6;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JToolBar jToolBar1;
    private javax.swing.JTable tblPersonal;
    private javax.swing.JTextField txtConfirmar;
    private javax.swing.JTextField txtContrasena;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
