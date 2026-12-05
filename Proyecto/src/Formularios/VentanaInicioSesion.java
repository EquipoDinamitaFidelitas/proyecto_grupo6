package Formularios;

import Modelo.Usuario;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

public class VentanaInicioSesion extends javax.swing.JFrame {

    private final FormulariosRestaurante datos = new FormulariosRestaurante();

    private record Acceso(Usuario usuario, boolean avisosConectados) { }

    public VentanaInicioSesion() {
        initComponents();
        getRootPane().setDefaultButton(btnEntrar);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaInicioSesion().setVisible(true));
    }

    private void btnEntrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEntrarActionPerformed
        char[] clave = txtClave.getPassword();
        String nombre;
        try {
            nombre = FormulariosRestaurante.texto(txtUsuario.getText(), "Usuario", 50);
            FormulariosRestaurante.validarClave(clave);
        } catch (IllegalArgumentException error) {
            Arrays.fill(clave, '\0');
            lblEstado.setText(error.getMessage());
            return;
        }
        txtClave.setText("");
        btnEntrar.setEnabled(false);
        btnPrevia.setEnabled(false);
        lblEstado.setText("Validando usuario…");
        new SwingWorker<Acceso, Void>() {
            @Override
            protected Acceso doInBackground() {
                Usuario usuario;
                try {
                    usuario = datos.autenticar(nombre, clave);
                } finally {
                    Arrays.fill(clave, '\0');
                }
                return new Acceso(usuario, usuario != null && datos.conectarAvisos());
            }

            @Override
            protected void done() {
                btnEntrar.setEnabled(true);
                btnPrevia.setEnabled(true);
                if (!isDisplayable()) {
                    datos.desconectarAvisos();
                    return;
                }
                try {
                    Acceso acceso = get();
                    if (acceso.usuario() == null) {
                        lblEstado.setText("Usuario o contraseña incorrectos, o cuenta inactiva.");
                        return;
                    }
                    if (!acceso.avisosConectados()) {
                        JOptionPane.showMessageDialog(VentanaInicioSesion.this,
                                "El servidor de avisos no está disponible. Puedes actualizar las listas manualmente.",
                                "Avisos del restaurante", JOptionPane.WARNING_MESSAGE);
                    }
                    new VentanaPrincipal(datos, acceso.usuario()).setVisible(true);
                    dispose();
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                    lblEstado.setText("Se interrumpió el inicio de sesión.");
                } catch (ExecutionException error) {
                    datos.desconectarAvisos();
                    lblEstado.setText(error.getCause() instanceof IllegalStateException causa
                            ? causa.getMessage() : "No se pudo consultar el usuario.");
                }
            }
        }.execute();
    }//GEN-LAST:event_btnEntrarActionPerformed

    private void btnPreviaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPreviaActionPerformed
        VistaPreviaFormularios.abrir();
        dispose();
    }//GEN-LAST:event_btnPreviaActionPerformed

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btnSalirActionPerformed

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblUsuario = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        lblClave = new javax.swing.JLabel();
        txtClave = new javax.swing.JPasswordField();
        btnEntrar = new javax.swing.JButton();
        btnPrevia = new javax.swing.JButton();
        btnSalir = new javax.swing.JButton();
        lblEstado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Restaurante - Inicio de sesión");

        lblUsuario.setText("Usuario");
        lblUsuario.setLabelFor(txtUsuario);
        txtUsuario.setColumns(16);
        lblClave.setText("Contraseña");
        lblClave.setLabelFor(txtClave);
        txtClave.setColumns(16);
        btnEntrar.setText("Iniciar sesión");
        btnEntrar.addActionListener(this::btnEntrarActionPerformed);
        btnPrevia.setText("Vista previa");
        btnPrevia.addActionListener(this::btnPreviaActionPerformed);
        btnSalir.setText("Salir");
        btnSalir.addActionListener(this::btnSalirActionPerformed);
        lblEstado.setText(" ");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(18)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(txtUsuario, 0, 220, Short.MAX_VALUE))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblClave, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(txtClave, 0, 220, Short.MAX_VALUE))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnEntrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnPrevia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(lblEstado, 0, 390, Short.MAX_VALUE))
                    .addGap(18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblClave, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtClave, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnEntrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnPrevia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
        );

        pack();
    }
    // </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JTextField txtUsuario;
    private javax.swing.JLabel lblClave;
    private javax.swing.JPasswordField txtClave;
    private javax.swing.JButton btnEntrar;
    private javax.swing.JButton btnPrevia;
    private javax.swing.JButton btnSalir;
    private javax.swing.JLabel lblEstado;
    // End of variables declaration//GEN-END:variables
}
