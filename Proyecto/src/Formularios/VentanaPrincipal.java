package Formularios;

import Modelo.Rol;
import Modelo.Usuario;
import Red.AvisoPedido;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JFrame;

public class VentanaPrincipal extends javax.swing.JFrame {

    private FormulariosRestaurante datos;
    private Usuario usuario;

    public VentanaPrincipal() {
        initComponents();
    }

    VentanaPrincipal(FormulariosRestaurante datos, Usuario usuario) {
        this();
        this.datos = datos;
        this.usuario = usuario;
        if (datos.esVistaPrevia()) {
            setTitle("Restaurante - Vista previa");
            lblSesion.setText("Vista previa con datos de ejemplo");
            FormulariosRestaurante.llenar(cmbRol, List.of(Rol.values()));
            btnSalir.setText("Volver al inicio");
        } else {
            lblRol.setVisible(false);
            cmbRol.setVisible(false);
            lblSesion.setText(usuario.getNombreCompleto() + " · " + FormulariosRestaurante.rol(usuario.getRol()));
            btnSalir.setText("Cerrar sesión");
        }
        aplicarRol();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent evento) {
                datos.desconectarAvisos();
            }
        });
        pack();
        setLocationRelativeTo(null);
    }

    private Rol rolActual() {
        return datos.esVistaPrevia() ? (Rol) cmbRol.getSelectedItem() : usuario.getRol();
    }

    private void aplicarRol() {
        Rol rol = rolActual();
        boolean administrador = rol == Rol.ADMINISTRADOR;
        habilitarVista(btnRegistros, administrador);
        habilitarVista(btnPedido, administrador || rol == Rol.MESERO);
        habilitarVista(btnCocina, administrador || rol == Rol.COCINERO);
        habilitarVista(btnCaja, administrador || rol == Rol.CAJERO);
        habilitarVista(btnConsultas, administrador || rol == Rol.COCINERO || rol == Rol.CAJERO);
    }

    private void habilitarVista(JButton boton, boolean permitida) {
        boton.setEnabled(permitida);
        boton.setVisible(permitida);
    }

    private void abrir(JFrame ventana, Consumer<AvisoPedido> receptor) {
        datos.recibirEn(receptor);
        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent evento) {
                datos.recibirEn(null);
                setEnabled(true);
                toFront();
            }
        });
        ventana.setLocationRelativeTo(this);
        setEnabled(false);
        ventana.setVisible(true);
    }

    private void cmbRolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRolActionPerformed
        if (datos != null) {
            aplicarRol();
            pack();
        }
    }//GEN-LAST:event_cmbRolActionPerformed

    private void btnRegistrosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrosActionPerformed
        abrir(new VentanaRegistros(datos), null);
    }//GEN-LAST:event_btnRegistrosActionPerformed

    private void btnPedidoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPedidoActionPerformed
        VentanaPedidos ventana = new VentanaPedidos(datos, datos.mesero(usuario));
        abrir(ventana, ventana::recibirAviso);
    }//GEN-LAST:event_btnPedidoActionPerformed

    private void btnCocinaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCocinaActionPerformed
        VentanaCocina ventana = new VentanaCocina(datos);
        abrir(ventana, ventana::recibirAviso);
    }//GEN-LAST:event_btnCocinaActionPerformed

    private void btnCajaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCajaActionPerformed
        VentanaCaja ventana = new VentanaCaja(datos);
        abrir(ventana, ventana::recibirAviso);
    }//GEN-LAST:event_btnCajaActionPerformed

    private void btnConsultasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultasActionPerformed
        abrir(new VentanaReportes(datos, rolActual()), null);
    }//GEN-LAST:event_btnConsultasActionPerformed

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirActionPerformed
        datos.desconectarAvisos();
        new VentanaInicioSesion().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnSalirActionPerformed

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblSesion = new javax.swing.JLabel();
        lblRol = new javax.swing.JLabel();
        cmbRol = new javax.swing.JComboBox<>();
        btnRegistros = new javax.swing.JButton();
        btnPedido = new javax.swing.JButton();
        btnCocina = new javax.swing.JButton();
        btnCaja = new javax.swing.JButton();
        btnConsultas = new javax.swing.JButton();
        btnSalir = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Restaurante");

        lblSesion.setText("Elige una opción.");
        lblRol.setText("Rol de ejemplo");
        lblRol.setLabelFor(cmbRol);
        cmbRol.addActionListener(this::cmbRolActionPerformed);
        btnRegistros.setText("Registros");
        btnRegistros.addActionListener(this::btnRegistrosActionPerformed);
        btnPedido.setText("Nuevo pedido");
        btnPedido.addActionListener(this::btnPedidoActionPerformed);
        btnCocina.setText("Cocina y entrega");
        btnCocina.addActionListener(this::btnCocinaActionPerformed);
        btnCaja.setText("Caja");
        btnCaja.addActionListener(this::btnCajaActionPerformed);
        btnConsultas.setText("Inventario y reportes");
        btnConsultas.addActionListener(this::btnConsultasActionPerformed);
        btnSalir.setText("Salir");
        btnSalir.addActionListener(this::btnSalirActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(18)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(lblSesion, 0, 400, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblRol, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12)
                            .addComponent(cmbRol, 0, 165, Short.MAX_VALUE))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnRegistros, 0, 175, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(btnPedido, 0, 175, Short.MAX_VALUE))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnCocina, 0, 175, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(btnCaja, 0, 175, Short.MAX_VALUE))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnConsultas, 0, 175, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(btnSalir, 0, 175, Short.MAX_VALUE)))
                    .addGap(18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblSesion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblRol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cmbRol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnRegistros, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnPedido, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnCocina, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnCaja, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnConsultas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(16))
        );

        pack();
    }
    // </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblSesion;
    private javax.swing.JLabel lblRol;
    private javax.swing.JComboBox<Modelo.Rol> cmbRol;
    private javax.swing.JButton btnRegistros;
    private javax.swing.JButton btnPedido;
    private javax.swing.JButton btnCocina;
    private javax.swing.JButton btnCaja;
    private javax.swing.JButton btnConsultas;
    private javax.swing.JButton btnSalir;
    // End of variables declaration//GEN-END:variables
}
