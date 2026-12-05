package Formularios;

import Modelo.Categoria;
import Modelo.Ingrediente;
import Modelo.Mesa;
import Modelo.Plato;
import Modelo.Promocion;
import Modelo.Receta;
import Modelo.Rol;
import Modelo.Usuario;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;

public class VentanaRegistros extends javax.swing.JFrame {

    private FormulariosRestaurante datos;
    private List<Mesa> mesas = List.of();
    private List<Categoria> categorias = List.of();
    private List<Plato> platos = List.of();
    private List<Ingrediente> ingredientes = List.of();
    private List<Usuario> usuarios = List.of();
    private List<Promocion> promociones = List.of();
    private Plato recetaGuardada;
    private final List<Receta> ingredientesNuevos = new ArrayList<>();
    private List<Receta> filasReceta = List.of();

    public VentanaRegistros() {
        initComponents();
        FormulariosRestaurante.llenar(cmbRol, List.of(Rol.values()));
    }

    VentanaRegistros(FormulariosRestaurante datos) {
        this();
        this.datos = datos;
        seleccionar(tblMesas, () -> mesas, this::mostrarMesa);
        seleccionar(tblCategorias, () -> categorias, this::mostrarCategoria);
        seleccionar(tblIngredientes, () -> ingredientes, this::mostrarIngrediente);
        seleccionar(tblPlatos, () -> platos, p -> validar(() -> mostrarPlato(
                exigir(p.getIdPlato(), datos::buscarPlato, "plato"))));
        seleccionar(tblPersonal, () -> usuarios, this::mostrarUsuario);
        seleccionar(tblPromociones, () -> promociones, this::mostrarPromocion);
        FormulariosRestaurante.mostrarErrorEn(lblEstado, this::actualizarListas);
    }

    private <T> void seleccionar(JTable tabla, java.util.function.Supplier<List<T>> filas, Consumer<T> mostrar) {
        tabla.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                T seleccion = FormulariosRestaurante.seleccionado(tabla, filas.get());
                if (seleccion != null) {
                    mostrar.accept(seleccion);
                }
            }
        });
    }

    private void actualizarListas() {
        int idCategoria = cmbCategoria.getSelectedItem() instanceof Categoria c ? c.getId() : 0;
        mesas = List.copyOf(datos.listarMesas());
        FormulariosRestaurante.llenarTabla(tblMesas, mesas,
                m -> new Object[]{m.getNumeroMesa(), m.getCapacidad(), m.getEstado()}, "Mesa", "Capacidad", "Estado");
        categorias = List.copyOf(datos.listarCategorias());
        FormulariosRestaurante.llenar(cmbCategoria, categorias);
        elegirCategoria(idCategoria);
        FormulariosRestaurante.llenarTabla(tblCategorias, categorias,
                c -> new Object[]{c.getId(), c.getNombre()}, "ID", "Categoría");
        ingredientes = List.copyOf(datos.listarIngredientes());
        FormulariosRestaurante.llenar(cmbRecetaIngrediente, ingredientes);
        FormulariosRestaurante.llenarTabla(tblIngredientes, ingredientes,
                i -> new Object[]{i.getIdIngrediente(), i.getNombre(), i.getUnidadMedida(), i.getCantidadStock()},
                "ID", "Ingrediente", "Unidad", "Stock");
        platos = List.copyOf(datos.listarPlatos());
        FormulariosRestaurante.llenarTabla(tblPlatos, platos,
                p -> new Object[]{p.getIdPlato(), p.getNombre(), p.getCategoria(), p.getPrecio(), p.isDisponible() ? "Sí" : "No"},
                "ID", "Plato", "Categoría", "Precio", "Disponible");
        promociones = List.copyOf(datos.listarTodasPromociones());
        FormulariosRestaurante.llenarTabla(tblPromociones, promociones,
                p -> new Object[]{p.getIdPromocion(), p.getNombre(), p.getPorcentajeDescuento(), p.isActiva() ? "Sí" : "No"},
                "ID", "Promoción", "Descuento (%)", "Activa");
        usuarios = List.copyOf(datos.listarPersonal());
        FormulariosRestaurante.llenarTabla(tblPersonal, usuarios,
                u -> new Object[]{u.getIdPersonal(), u.getNombreCompleto(), u.getUsuario(), u.getRol(), u.isActivo() ? "Sí" : "No"},
                "ID", "Nombre", "Usuario", "Rol", "Activo");
    }

    private void elegirCategoria(int id) {
        for (Categoria categoria : categorias) {
            if (categoria.getId() == id) {
                cmbCategoria.setSelectedItem(categoria);
                return;
            }
        }
    }

    private void validar(Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException | IllegalStateException error) {
            lblEstado.setText(error.getMessage());
            JOptionPane.showMessageDialog(this, error.getMessage(), "Revisa los datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aplicar(BooleanSupplier accion, String exito) {
        if (!accion.getAsBoolean()) {
            throw new IllegalArgumentException("No se pudo guardar el cambio. Revisa el registro y sus referencias.");
        }
        actualizarListas();
        lblEstado.setText(exito);
    }

    private boolean confirmarEliminar(String entidad) {
        return JOptionPane.showConfirmDialog(this, "¿Eliminar " + entidad + "?", "Eliminar registro",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void modificarIngrediente() {
        validar(() -> {
            Ingrediente cambios = new Ingrediente(identificador(txtIdIngrediente, "ID de ingrediente"),
                    FormulariosRestaurante.texto(txtIngrediente.getText(), "Nombre", 100),
                    FormulariosRestaurante.texto(txtUnidad.getText(), "Unidad", 20), 0);
            aplicar(() -> datos.modificarIngrediente(cambios), "Ingrediente modificado.");
        });
    }

    private void cifrarNombres() {
        if (datos.esVistaPrevia()) {
            lblEstado.setText("El cifrado de nombres está disponible en una sesión conectada a MySQL.");
            return;
        }
        validar(() -> {
            int cifrados = datos.cifrarNombresGuardados();
            actualizarListas();
            lblEstado.setText(cifrados == 0 ? "Los nombres guardados ya están cifrados."
                    : "Nombres cifrados: " + cifrados);
        });
    }

    private int identificador(JTextField entrada, String campo) {
        return FormulariosRestaurante.enteroPositivo(entrada.getText(), campo);
    }

    private <T> T exigir(int id, IntFunction<T> buscar, String entidad) {
        T registro = buscar.apply(id);
        if (registro == null) {
            throw new IllegalArgumentException("No se encontró el registro de " + entidad + ".");
        }
        return registro;
    }

    private void mostrarMesa(Mesa mesa) {
        txtNumero.setText(String.valueOf(mesa.getNumeroMesa()));
        txtCapacidad.setText(String.valueOf(mesa.getCapacidad()));
    }

    private void mostrarCategoria(Categoria categoria) {
        txtIdCategoria.setText(String.valueOf(categoria.getId()));
        txtCategoria.setText(categoria.getNombre());
    }

    private void mostrarIngrediente(Ingrediente ingrediente) {
        txtIdIngrediente.setText(String.valueOf(ingrediente.getIdIngrediente()));
        txtIngrediente.setText(ingrediente.getNombre());
        txtUnidad.setText(ingrediente.getUnidadMedida());
        txtStock.setText(String.valueOf(ingrediente.getCantidadStock()));
    }

    private void mostrarUsuario(Usuario usuario) {
        txtIdUsuario.setText(String.valueOf(usuario.getIdPersonal()));
        txtPersona.setText(usuario.getNombreCompleto());
        txtUsuario.setText(usuario.getUsuario());
        cmbRol.setSelectedItem(usuario.getRol());
        chkActivo.setSelected(usuario.isActivo());
        limpiarClaves();
    }

    private void mostrarPromocion(Promocion promocion) {
        txtIdPromocion.setText(String.valueOf(promocion.getIdPromocion()));
        txtPromocion.setText(promocion.getNombre());
        txtPorcentaje.setText(String.valueOf(promocion.getPorcentajeDescuento()));
        chkActiva.setSelected(promocion.isActiva());
    }

    private void mostrarPlato(Plato plato) {
        recetaGuardada = plato;
        ingredientesNuevos.clear();
        txtIdPlato.setText(String.valueOf(plato.getIdPlato()));
        txtPlato.setText(plato.getNombre());
        txtPrecio.setText(String.valueOf(plato.getPrecio()));
        elegirCategoria(plato.getCategoria().getId());
        chkDisponible.setSelected(plato.isDisponible());
        mostrarReceta();
    }

    private void mostrarReceta() {
        List<Receta> filas = new ArrayList<>();
        if (recetaGuardada != null) {
            filas.addAll(recetaGuardada.getRecetas());
        }
        filas.addAll(ingredientesNuevos);
        filasReceta = filas;
        FormulariosRestaurante.llenarTabla(tblReceta, filasReceta,
                r -> new Object[]{r.getIngrediente().getNombre(), r.getCantidadPorPlato(),
                    ingredientesNuevos.contains(r) ? "Por guardar" : "Guardado"},
                "Ingrediente", "Cantidad por plato", "Estado");
    }

    private void verificarPlatoEnReceta() {
        if (recetaGuardada != null && !txtIdPlato.getText().strip().equals(String.valueOf(recetaGuardada.getIdPlato()))) {
            throw new IllegalArgumentException("Busca el plato antes de editar su receta.");
        }
    }

    private Plato datosPlato(int id) {
        Categoria categoria = (Categoria) cmbCategoria.getSelectedItem();
        if (categoria == null) {
            throw new IllegalArgumentException("Selecciona una categoría.");
        }
        return new Plato(id, FormulariosRestaurante.texto(txtPlato.getText(), "Nombre", 100),
                FormulariosRestaurante.decimal(txtPrecio.getText(), "Precio", 2), categoria, chkDisponible.isSelected());
    }

    private Usuario datosUsuario(int id, String clave) {
        return new Usuario(id, FormulariosRestaurante.texto(txtPersona.getText(), "Nombre completo", 120),
                FormulariosRestaurante.texto(txtUsuario.getText(), "Usuario", 50), clave,
                (Rol) cmbRol.getSelectedItem(), chkActivo.isSelected());
    }

    private Promocion datosPromocion(int id) {
        double porcentaje = FormulariosRestaurante.decimal(txtPorcentaje.getText(), "Descuento", 2);
        if (porcentaje <= 0 || porcentaje > 100) {
            throw new IllegalArgumentException("El descuento debe ser mayor que 0 y como máximo 100.");
        }
        return new Promocion(id, FormulariosRestaurante.texto(txtPromocion.getText(), "Nombre", 80),
                porcentaje, chkActiva.isSelected());
    }

    private String claveConfirmada() {
        char[] clave = txtClave.getPassword();
        char[] confirmar = txtConfirmar.getPassword();
        try {
            FormulariosRestaurante.validarClave(clave);
            if (!Arrays.equals(clave, confirmar)) {
                throw new IllegalArgumentException("Las contraseñas deben coincidir.");
            }
            return new String(clave);
        } finally {
            Arrays.fill(clave, '\0');
            Arrays.fill(confirmar, '\0');
        }
    }

    private void limpiarClaves() {
        txtClave.setText("");
        txtConfirmar.setText("");
    }

    private void btnGuardarMesaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarMesaActionPerformed
        validar(() -> aplicar(() -> datos.registrarMesa(new Mesa(identificador(txtNumero, "Número de mesa"),
                identificador(txtCapacidad, "Capacidad"))), "Mesa registrada."));
    }//GEN-LAST:event_btnGuardarMesaActionPerformed

    private void btnModificarMesaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarMesaActionPerformed
        validar(() -> aplicar(() -> datos.modificarMesa(identificador(txtNumero, "Número de mesa"),
                identificador(txtCapacidad, "Capacidad")), "Mesa modificada."));
    }//GEN-LAST:event_btnModificarMesaActionPerformed

    private void btnEliminarMesaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarMesaActionPerformed
        validar(() -> {
            Mesa mesa = exigir(identificador(txtNumero, "Número de mesa"), datos::buscarMesa, "mesa");
            if (confirmarEliminar("la mesa " + mesa.getNumeroMesa())) {
                aplicar(() -> datos.eliminarMesa(mesa), "Mesa eliminada.");
            }
        });
    }//GEN-LAST:event_btnEliminarMesaActionPerformed

    private void btnBuscarMesaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarMesaActionPerformed
        validar(() -> mostrarMesa(exigir(identificador(txtNumero, "Número de mesa"), datos::buscarMesa, "mesa")));
    }//GEN-LAST:event_btnBuscarMesaActionPerformed

    private void btnGuardarCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarCategoriaActionPerformed
        validar(() -> aplicar(() -> datos.registrarCategoria(new Categoria(0,
                FormulariosRestaurante.texto(txtCategoria.getText(), "Nombre", 80))), "Categoría registrada."));
    }//GEN-LAST:event_btnGuardarCategoriaActionPerformed

    private void btnModificarCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarCategoriaActionPerformed
        validar(() -> aplicar(() -> datos.modificarCategoria(new Categoria(identificador(txtIdCategoria, "ID de categoría"),
                FormulariosRestaurante.texto(txtCategoria.getText(), "Nombre", 80))), "Categoría modificada."));
    }//GEN-LAST:event_btnModificarCategoriaActionPerformed

    private void btnEliminarCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarCategoriaActionPerformed
        validar(() -> {
            Categoria categoria = exigir(identificador(txtIdCategoria, "ID de categoría"), datos::buscarCategoria, "categoría");
            if (confirmarEliminar("la categoría " + categoria.getNombre())) {
                aplicar(() -> datos.eliminarCategoria(categoria), "Categoría eliminada.");
            }
        });
    }//GEN-LAST:event_btnEliminarCategoriaActionPerformed

    private void btnBuscarCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarCategoriaActionPerformed
        validar(() -> mostrarCategoria(exigir(identificador(txtIdCategoria, "ID de categoría"), datos::buscarCategoria, "categoría")));
    }//GEN-LAST:event_btnBuscarCategoriaActionPerformed

    private void btnGuardarIngredienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarIngredienteActionPerformed
        validar(() -> aplicar(() -> datos.registrarIngrediente(new Ingrediente(0,
                FormulariosRestaurante.texto(txtIngrediente.getText(), "Nombre", 100),
                FormulariosRestaurante.texto(txtUnidad.getText(), "Unidad", 20),
                FormulariosRestaurante.decimal(txtStock.getText(), "Stock inicial", 3))), "Ingrediente registrado."));
    }//GEN-LAST:event_btnGuardarIngredienteActionPerformed

    private void btnStockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStockActionPerformed
        validar(() -> {
            Ingrediente ingrediente = exigir(identificador(txtIdIngrediente, "ID de ingrediente"),
                    datos::buscarIngrediente, "ingrediente");
            double cantidad = FormulariosRestaurante.decimal(txtAumento.getText(), "Cantidad a agregar", 3);
            if (cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
            }
            aplicar(() -> datos.agregarStock(ingrediente, cantidad), "Stock actualizado.");
            mostrarIngrediente(exigir(ingrediente.getIdIngrediente(), datos::buscarIngrediente, "ingrediente"));
            txtAumento.setText("");
        });
    }//GEN-LAST:event_btnStockActionPerformed

    private void btnEliminarIngredienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarIngredienteActionPerformed
        validar(() -> {
            Ingrediente ingrediente = exigir(identificador(txtIdIngrediente, "ID de ingrediente"),
                    datos::buscarIngrediente, "ingrediente");
            if (confirmarEliminar("el ingrediente " + ingrediente.getNombre())) {
                aplicar(() -> datos.eliminarIngrediente(ingrediente), "Ingrediente eliminado.");
            }
        });
    }//GEN-LAST:event_btnEliminarIngredienteActionPerformed

    private void btnBuscarIngredienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarIngredienteActionPerformed
        validar(() -> mostrarIngrediente(exigir(identificador(txtIdIngrediente, "ID de ingrediente"),
                datos::buscarIngrediente, "ingrediente")));
    }//GEN-LAST:event_btnBuscarIngredienteActionPerformed

    private void btnGuardarPlatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarPlatoActionPerformed
        validar(() -> {
            Plato plato = datosPlato(0);
            if (recetaGuardada != null && !txtIdPlato.getText().isBlank()) {
                throw new IllegalArgumentException("Deja vacío el ID para registrar un plato nuevo.");
            }
            for (Receta receta : ingredientesNuevos) {
                plato.agregarIngrediente(receta.getIngrediente(), receta.getCantidadPorPlato());
            }
            aplicar(() -> datos.registrarPlato(plato), "Plato y receta guardados.");
            mostrarPlato(exigir(plato.getIdPlato(), datos::buscarPlato, "plato"));
        });
    }//GEN-LAST:event_btnGuardarPlatoActionPerformed

    private void btnModificarPlatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarPlatoActionPerformed
        validar(() -> aplicar(() -> datos.modificarPlato(datosPlato(identificador(txtIdPlato, "ID de plato"))),
                "Datos del plato modificados."));
    }//GEN-LAST:event_btnModificarPlatoActionPerformed

    private void btnEliminarPlatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarPlatoActionPerformed
        validar(() -> {
            Plato plato = exigir(identificador(txtIdPlato, "ID de plato"), datos::buscarPlato, "plato");
            if (confirmarEliminar("el plato " + plato.getNombre())) {
                aplicar(() -> datos.eliminarPlato(plato), "Plato eliminado.");
                recetaGuardada = null;
                ingredientesNuevos.clear();
                mostrarReceta();
            }
        });
    }//GEN-LAST:event_btnEliminarPlatoActionPerformed

    private void btnBuscarPlatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarPlatoActionPerformed
        validar(() -> mostrarPlato(exigir(identificador(txtIdPlato, "ID de plato"), datos::buscarPlato, "plato")));
    }//GEN-LAST:event_btnBuscarPlatoActionPerformed

    private void btnAgregarRecetaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarRecetaActionPerformed
        validar(() -> {
            if (txtIdPlato.getText().isBlank() && recetaGuardada != null) {
                recetaGuardada = null;
                ingredientesNuevos.clear();
                mostrarReceta();
            }
            verificarPlatoEnReceta();
            Ingrediente ingrediente = (Ingrediente) cmbRecetaIngrediente.getSelectedItem();
            if (ingrediente == null) {
                throw new IllegalArgumentException("Selecciona un ingrediente.");
            }
            if (!txtIdPlato.getText().isBlank() && recetaGuardada == null) {
                throw new IllegalArgumentException("Busca el plato antes de editar su receta.");
            }
            if (filasReceta.stream().anyMatch(r -> r.getIngrediente().getIdIngrediente() == ingrediente.getIdIngrediente())) {
                throw new IllegalArgumentException("El ingrediente ya figura en la receta.");
            }
            double cantidad = FormulariosRestaurante.decimal(txtPorcion.getText(), "Cantidad por plato", 3);
            if (cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
            }
            ingredientesNuevos.add(new Receta(recetaGuardada, ingrediente, cantidad));
            mostrarReceta();
        });
    }//GEN-LAST:event_btnAgregarRecetaActionPerformed

    private void btnQuitarRecetaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarRecetaActionPerformed
        validar(() -> {
            verificarPlatoEnReceta();
            Receta receta = FormulariosRestaurante.seleccionado(tblReceta, filasReceta);
            if (receta == null) {
                throw new IllegalArgumentException("Selecciona un ingrediente de la receta.");
            }
            if (!ingredientesNuevos.remove(receta)) {
                if (!datos.quitarIngrediente(recetaGuardada, receta.getIngrediente())) {
                    throw new IllegalArgumentException("No se pudo quitar el ingrediente.");
                }
                recetaGuardada = exigir(recetaGuardada.getIdPlato(), datos::buscarPlato, "plato");
            }
            mostrarReceta();
        });
    }//GEN-LAST:event_btnQuitarRecetaActionPerformed

    private void btnGuardarRecetaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarRecetaActionPerformed
        validar(() -> {
            verificarPlatoEnReceta();
            if (recetaGuardada == null || ingredientesNuevos.isEmpty()) {
                throw new IllegalArgumentException("Carga un plato guardado y agrega ingredientes nuevos.");
            }
            aplicar(() -> datos.agregarIngredientes(recetaGuardada, ingredientesNuevos), "Ingredientes guardados.");
            mostrarPlato(exigir(recetaGuardada.getIdPlato(), datos::buscarPlato, "plato"));
        });
    }//GEN-LAST:event_btnGuardarRecetaActionPerformed

    private void btnGuardarPersonalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarPersonalActionPerformed
        validar(() -> {
            aplicar(() -> datos.registrarUsuario(datosUsuario(0, claveConfirmada())), "Personal registrado.");
            limpiarClaves();
        });
    }//GEN-LAST:event_btnGuardarPersonalActionPerformed

    private void btnModificarPersonalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarPersonalActionPerformed
        validar(() -> aplicar(() -> datos.modificarUsuario(datosUsuario(identificador(txtIdUsuario, "ID de usuario"), "")),
                "Usuario modificado."));
    }//GEN-LAST:event_btnModificarPersonalActionPerformed

    private void btnClaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClaveActionPerformed
        validar(() -> {
            Usuario usuario = exigir(identificador(txtIdUsuario, "ID de usuario"), datos::buscarUsuario, "usuario");
            aplicar(() -> datos.cambiarContrasena(usuario, claveConfirmada()), "Contraseña actualizada.");
            limpiarClaves();
        });
    }//GEN-LAST:event_btnClaveActionPerformed

    private void btnEliminarPersonalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarPersonalActionPerformed
        validar(() -> {
            Usuario usuario = exigir(identificador(txtIdUsuario, "ID de usuario"), datos::buscarUsuario, "usuario");
            if (!confirmarEliminar("el usuario " + usuario.getUsuario())) {
                return;
            }
            if (datos.eliminarUsuario(usuario)) {
                actualizarListas();
                lblEstado.setText("Usuario eliminado.");
            } else if (JOptionPane.showConfirmDialog(this,
                    "No se pudo eliminar el usuario. ¿Quieres desactivarlo?", "Desactivar usuario",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                usuario.setActivo(false);
                aplicar(() -> datos.modificarUsuario(usuario), "Usuario desactivado.");
            }
        });
    }//GEN-LAST:event_btnEliminarPersonalActionPerformed

    private void btnBuscarPersonalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarPersonalActionPerformed
        validar(() -> mostrarUsuario(exigir(identificador(txtIdUsuario, "ID de usuario"), datos::buscarUsuario, "usuario")));
    }//GEN-LAST:event_btnBuscarPersonalActionPerformed

    private void btnGuardarPromocionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarPromocionActionPerformed
        validar(() -> aplicar(() -> datos.registrarPromocion(datosPromocion(0)), "Promoción registrada."));
    }//GEN-LAST:event_btnGuardarPromocionActionPerformed

    private void btnModificarPromocionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarPromocionActionPerformed
        validar(() -> aplicar(() -> datos.modificarPromocion(datosPromocion(identificador(txtIdPromocion, "ID de promoción"))),
                "Promoción modificada."));
    }//GEN-LAST:event_btnModificarPromocionActionPerformed

    private void btnEliminarPromocionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarPromocionActionPerformed
        validar(() -> {
            Promocion promocion = exigir(identificador(txtIdPromocion, "ID de promoción"), datos::buscarPromocion, "promoción");
            if (confirmarEliminar("la promoción " + promocion.getNombre())) {
                if (!datos.eliminarPromocion(promocion)) {
                    throw new IllegalArgumentException("No se pudo eliminar. Puedes desactivarla con Modificar.");
                }
                actualizarListas();
                lblEstado.setText("Promoción eliminada.");
            }
        });
    }//GEN-LAST:event_btnEliminarPromocionActionPerformed

    private void btnBuscarPromocionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarPromocionActionPerformed
        validar(() -> mostrarPromocion(exigir(identificador(txtIdPromocion, "ID de promoción"),
                datos::buscarPromocion, "promoción")));
    }//GEN-LAST:event_btnBuscarPromocionActionPerformed

    private void btnListasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnListasActionPerformed
        validar(() -> {
            actualizarListas();
            lblEstado.setText("Listas actualizadas.");
        });
    }//GEN-LAST:event_btnListasActionPerformed

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pestanas = new javax.swing.JTabbedPane();
        panelMesas = new javax.swing.JPanel();
        lblNumero = new javax.swing.JLabel();
        txtNumero = new javax.swing.JTextField();
        lblCapacidad = new javax.swing.JLabel();
        txtCapacidad = new javax.swing.JTextField();
        btnGuardarMesa = new javax.swing.JButton();
        btnModificarMesa = new javax.swing.JButton();
        btnEliminarMesa = new javax.swing.JButton();
        btnBuscarMesa = new javax.swing.JButton();
        scrollMesas = new javax.swing.JScrollPane();
        tblMesas = new javax.swing.JTable();
        panelCategorias = new javax.swing.JPanel();
        lblIdCategoria = new javax.swing.JLabel();
        txtIdCategoria = new javax.swing.JTextField();
        lblCategoria = new javax.swing.JLabel();
        txtCategoria = new javax.swing.JTextField();
        btnGuardarCategoria = new javax.swing.JButton();
        btnModificarCategoria = new javax.swing.JButton();
        btnEliminarCategoria = new javax.swing.JButton();
        btnBuscarCategoria = new javax.swing.JButton();
        scrollCategorias = new javax.swing.JScrollPane();
        tblCategorias = new javax.swing.JTable();
        panelPlatos = new javax.swing.JPanel();
        lblIdPlato = new javax.swing.JLabel();
        txtIdPlato = new javax.swing.JTextField();
        lblPlato = new javax.swing.JLabel();
        txtPlato = new javax.swing.JTextField();
        lblPrecio = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        lblCategoriaPlato = new javax.swing.JLabel();
        cmbCategoria = new javax.swing.JComboBox<>();
        chkDisponible = new javax.swing.JCheckBox();
        btnGuardarPlato = new javax.swing.JButton();
        btnModificarPlato = new javax.swing.JButton();
        btnEliminarPlato = new javax.swing.JButton();
        btnBuscarPlato = new javax.swing.JButton();
        lblRecetaIngrediente = new javax.swing.JLabel();
        cmbRecetaIngrediente = new javax.swing.JComboBox<>();
        lblPorcion = new javax.swing.JLabel();
        txtPorcion = new javax.swing.JTextField();
        btnAgregarReceta = new javax.swing.JButton();
        btnQuitarReceta = new javax.swing.JButton();
        btnGuardarReceta = new javax.swing.JButton();
        scrollReceta = new javax.swing.JScrollPane();
        tblReceta = new javax.swing.JTable();
        scrollPlatos = new javax.swing.JScrollPane();
        tblPlatos = new javax.swing.JTable();
        panelIngredientes = new javax.swing.JPanel();
        lblIdIngrediente = new javax.swing.JLabel();
        txtIdIngrediente = new javax.swing.JTextField();
        lblIngrediente = new javax.swing.JLabel();
        txtIngrediente = new javax.swing.JTextField();
        lblUnidad = new javax.swing.JLabel();
        txtUnidad = new javax.swing.JTextField();
        lblStock = new javax.swing.JLabel();
        txtStock = new javax.swing.JTextField();
        lblAumento = new javax.swing.JLabel();
        txtAumento = new javax.swing.JTextField();
        btnGuardarIngrediente = new javax.swing.JButton();
        btnStock = new javax.swing.JButton();
        btnEliminarIngrediente = new javax.swing.JButton();
        btnBuscarIngrediente = new javax.swing.JButton();
        scrollIngredientes = new javax.swing.JScrollPane();
        tblIngredientes = new javax.swing.JTable();
        btnModificarIngrediente = new javax.swing.JButton();
        panelPersonal = new javax.swing.JPanel();
        lblIdUsuario = new javax.swing.JLabel();
        txtIdUsuario = new javax.swing.JTextField();
        lblPersona = new javax.swing.JLabel();
        txtPersona = new javax.swing.JTextField();
        lblUsuario = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        lblRol = new javax.swing.JLabel();
        cmbRol = new javax.swing.JComboBox<>();
        chkActivo = new javax.swing.JCheckBox();
        lblClave = new javax.swing.JLabel();
        txtClave = new javax.swing.JPasswordField();
        lblConfirmar = new javax.swing.JLabel();
        txtConfirmar = new javax.swing.JPasswordField();
        btnGuardarPersonal = new javax.swing.JButton();
        btnModificarPersonal = new javax.swing.JButton();
        btnEliminarPersonal = new javax.swing.JButton();
        btnBuscarPersonal = new javax.swing.JButton();
        btnClave = new javax.swing.JButton();
        scrollPersonal = new javax.swing.JScrollPane();
        tblPersonal = new javax.swing.JTable();
        btnCifrarNombres = new javax.swing.JButton();
        panelPromociones = new javax.swing.JPanel();
        lblIdPromocion = new javax.swing.JLabel();
        txtIdPromocion = new javax.swing.JTextField();
        lblPromocion = new javax.swing.JLabel();
        txtPromocion = new javax.swing.JTextField();
        lblPorcentaje = new javax.swing.JLabel();
        txtPorcentaje = new javax.swing.JTextField();
        chkActiva = new javax.swing.JCheckBox();
        btnGuardarPromocion = new javax.swing.JButton();
        btnModificarPromocion = new javax.swing.JButton();
        btnEliminarPromocion = new javax.swing.JButton();
        btnBuscarPromocion = new javax.swing.JButton();
        scrollPromociones = new javax.swing.JScrollPane();
        tblPromociones = new javax.swing.JTable();
        btnListas = new javax.swing.JButton();
        lblEstado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Registros del restaurante");

        lblNumero.setLabelFor(txtNumero);
        lblNumero.setText("Número de mesa");

        txtNumero.setColumns(7);

        lblCapacidad.setLabelFor(txtCapacidad);
        lblCapacidad.setText("Capacidad");

        txtCapacidad.setColumns(7);

        btnGuardarMesa.setText("Guardar");
        btnGuardarMesa.addActionListener(this::btnGuardarMesaActionPerformed);

        btnModificarMesa.setText("Modificar");
        btnModificarMesa.addActionListener(this::btnModificarMesaActionPerformed);

        btnEliminarMesa.setText("Eliminar");
        btnEliminarMesa.addActionListener(this::btnEliminarMesaActionPerformed);

        btnBuscarMesa.setText("Buscar");
        btnBuscarMesa.addActionListener(this::btnBuscarMesaActionPerformed);

        tblMesas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mesa", "Capacidad", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollMesas.setViewportView(tblMesas);

        javax.swing.GroupLayout panelMesasLayout = new javax.swing.GroupLayout(panelMesas);
        panelMesas.setLayout(panelMesasLayout);
        panelMesasLayout.setHorizontalGroup(
            panelMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMesasLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelMesasLayout.createSequentialGroup()
                        .addComponent(lblNumero)
                        .addGap(12, 12, 12)
                        .addComponent(txtNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblCapacidad)
                        .addGap(12, 12, 12)
                        .addComponent(txtCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelMesasLayout.createSequentialGroup()
                        .addComponent(btnGuardarMesa)
                        .addGap(12, 12, 12)
                        .addComponent(btnModificarMesa)
                        .addGap(12, 12, 12)
                        .addComponent(btnEliminarMesa)
                        .addGap(12, 12, 12)
                        .addComponent(btnBuscarMesa))
                    .addComponent(scrollMesas, 0, 660, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        panelMesasLayout.setVerticalGroup(
            panelMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMesasLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNumero)
                    .addComponent(txtNumero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCapacidad)
                    .addComponent(txtCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(panelMesasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarMesa)
                    .addComponent(btnModificarMesa)
                    .addComponent(btnEliminarMesa)
                    .addComponent(btnBuscarMesa))
                .addGap(10, 10, 10)
                .addComponent(scrollMesas, 0, 270, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pestanas.addTab("Mesas", panelMesas);

        lblIdCategoria.setLabelFor(txtIdCategoria);
        lblIdCategoria.setText("ID");

        txtIdCategoria.setColumns(5);

        lblCategoria.setLabelFor(txtCategoria);
        lblCategoria.setText("Nombre");

        txtCategoria.setColumns(24);

        btnGuardarCategoria.setText("Guardar");
        btnGuardarCategoria.addActionListener(this::btnGuardarCategoriaActionPerformed);

        btnModificarCategoria.setText("Modificar");
        btnModificarCategoria.addActionListener(this::btnModificarCategoriaActionPerformed);

        btnEliminarCategoria.setText("Eliminar");
        btnEliminarCategoria.addActionListener(this::btnEliminarCategoriaActionPerformed);

        btnBuscarCategoria.setText("Buscar");
        btnBuscarCategoria.addActionListener(this::btnBuscarCategoriaActionPerformed);

        tblCategorias.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Categoría"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollCategorias.setViewportView(tblCategorias);

        javax.swing.GroupLayout panelCategoriasLayout = new javax.swing.GroupLayout(panelCategorias);
        panelCategorias.setLayout(panelCategoriasLayout);
        panelCategoriasLayout.setHorizontalGroup(
            panelCategoriasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCategoriasLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelCategoriasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCategoriasLayout.createSequentialGroup()
                        .addComponent(lblIdCategoria)
                        .addGap(12, 12, 12)
                        .addComponent(txtIdCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblCategoria)
                        .addGap(12, 12, 12)
                        .addComponent(txtCategoria, 0, 262, Short.MAX_VALUE))
                    .addGroup(panelCategoriasLayout.createSequentialGroup()
                        .addComponent(btnGuardarCategoria)
                        .addGap(12, 12, 12)
                        .addComponent(btnModificarCategoria)
                        .addGap(12, 12, 12)
                        .addComponent(btnEliminarCategoria)
                        .addGap(12, 12, 12)
                        .addComponent(btnBuscarCategoria))
                    .addComponent(scrollCategorias, 0, 660, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        panelCategoriasLayout.setVerticalGroup(
            panelCategoriasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCategoriasLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelCategoriasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblIdCategoria)
                    .addComponent(txtIdCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCategoria)
                    .addComponent(txtCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(panelCategoriasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarCategoria)
                    .addComponent(btnModificarCategoria)
                    .addComponent(btnEliminarCategoria)
                    .addComponent(btnBuscarCategoria))
                .addGap(10, 10, 10)
                .addComponent(scrollCategorias, 0, 270, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pestanas.addTab("Categorías", panelCategorias);

        lblIdPlato.setLabelFor(txtIdPlato);
        lblIdPlato.setText("ID");

        txtIdPlato.setColumns(5);

        lblPlato.setLabelFor(txtPlato);
        lblPlato.setText("Nombre");

        txtPlato.setColumns(24);

        lblPrecio.setLabelFor(txtPrecio);
        lblPrecio.setText("Precio");

        txtPrecio.setColumns(9);

        lblCategoriaPlato.setLabelFor(cmbCategoria);
        lblCategoriaPlato.setText("Categoría");

        chkDisponible.setSelected(true);
        chkDisponible.setText("Disponible");

        btnGuardarPlato.setText("Guardar");
        btnGuardarPlato.addActionListener(this::btnGuardarPlatoActionPerformed);

        btnModificarPlato.setText("Modificar");
        btnModificarPlato.addActionListener(this::btnModificarPlatoActionPerformed);

        btnEliminarPlato.setText("Eliminar");
        btnEliminarPlato.addActionListener(this::btnEliminarPlatoActionPerformed);

        btnBuscarPlato.setText("Buscar");
        btnBuscarPlato.addActionListener(this::btnBuscarPlatoActionPerformed);

        lblRecetaIngrediente.setLabelFor(cmbRecetaIngrediente);
        lblRecetaIngrediente.setText("Ingrediente");

        lblPorcion.setLabelFor(txtPorcion);
        lblPorcion.setText("Cantidad");

        txtPorcion.setColumns(6);

        btnAgregarReceta.setText("Agregar");
        btnAgregarReceta.addActionListener(this::btnAgregarRecetaActionPerformed);

        btnQuitarReceta.setText("Quitar");
        btnQuitarReceta.addActionListener(this::btnQuitarRecetaActionPerformed);

        btnGuardarReceta.setText("Guardar ingredientes");
        btnGuardarReceta.addActionListener(this::btnGuardarRecetaActionPerformed);

        tblReceta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Ingrediente", "Cantidad por plato", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollReceta.setViewportView(tblReceta);

        tblPlatos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Plato", "Categoría", "Precio", "Disponible"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollPlatos.setViewportView(tblPlatos);

        javax.swing.GroupLayout panelPlatosLayout = new javax.swing.GroupLayout(panelPlatos);
        panelPlatos.setLayout(panelPlatosLayout);
        panelPlatosLayout.setHorizontalGroup(
            panelPlatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPlatosLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelPlatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelPlatosLayout.createSequentialGroup()
                        .addComponent(lblIdPlato)
                        .addGap(12, 12, 12)
                        .addComponent(txtIdPlato, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblPlato)
                        .addGap(12, 12, 12)
                        .addComponent(txtPlato, 0, 305, Short.MAX_VALUE))
                    .addGroup(panelPlatosLayout.createSequentialGroup()
                        .addComponent(lblPrecio)
                        .addGap(12, 12, 12)
                        .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblCategoriaPlato)
                        .addGap(12, 12, 12)
                        .addComponent(cmbCategoria, 0, 175, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(chkDisponible))
                    .addGroup(panelPlatosLayout.createSequentialGroup()
                        .addComponent(lblRecetaIngrediente)
                        .addGap(12, 12, 12)
                        .addComponent(cmbRecetaIngrediente, 0, 175, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(lblPorcion)
                        .addGap(12, 12, 12)
                        .addComponent(txtPorcion, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btnAgregarReceta)
                        .addGap(12, 12, 12)
                        .addComponent(btnQuitarReceta))
                    .addComponent(scrollReceta, 0, 660, Short.MAX_VALUE)
                    .addGroup(panelPlatosLayout.createSequentialGroup()
                        .addComponent(btnGuardarPlato)
                        .addGap(12, 12, 12)
                        .addComponent(btnModificarPlato)
                        .addGap(12, 12, 12)
                        .addComponent(btnEliminarPlato)
                        .addGap(12, 12, 12)
                        .addComponent(btnBuscarPlato)
                        .addGap(12, 12, 12)
                        .addComponent(btnGuardarReceta))
                    .addComponent(scrollPlatos, 0, 660, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        panelPlatosLayout.setVerticalGroup(
            panelPlatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPlatosLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelPlatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblIdPlato)
                    .addComponent(txtIdPlato, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPlato)
                    .addComponent(txtPlato, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(panelPlatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPrecio)
                    .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCategoriaPlato)
                    .addComponent(cmbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkDisponible))
                .addGap(10, 10, 10)
                .addGroup(panelPlatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRecetaIngrediente)
                    .addComponent(cmbRecetaIngrediente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPorcion)
                    .addComponent(txtPorcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAgregarReceta)
                    .addComponent(btnQuitarReceta))
                .addGap(10, 10, 10)
                .addComponent(scrollReceta, 0, 108, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addGroup(panelPlatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarPlato)
                    .addComponent(btnModificarPlato)
                    .addComponent(btnEliminarPlato)
                    .addComponent(btnBuscarPlato)
                    .addComponent(btnGuardarReceta))
                .addGap(10, 10, 10)
                .addComponent(scrollPlatos, 0, 155, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pestanas.addTab("Platos y recetas", panelPlatos);

        lblIdIngrediente.setLabelFor(txtIdIngrediente);
        lblIdIngrediente.setText("ID");

        txtIdIngrediente.setColumns(5);

        lblIngrediente.setLabelFor(txtIngrediente);
        lblIngrediente.setText("Nombre");

        txtIngrediente.setColumns(22);

        lblUnidad.setLabelFor(txtUnidad);
        lblUnidad.setText("Unidad");

        txtUnidad.setColumns(9);

        lblStock.setLabelFor(txtStock);
        lblStock.setText("Stock inicial");

        txtStock.setColumns(10);
        txtStock.setText("0");

        lblAumento.setLabelFor(txtAumento);
        lblAumento.setText("Cantidad a agregar");

        txtAumento.setColumns(9);

        btnGuardarIngrediente.setText("Registrar");
        btnGuardarIngrediente.addActionListener(this::btnGuardarIngredienteActionPerformed);

        btnStock.setText("Agregar stock");
        btnStock.addActionListener(this::btnStockActionPerformed);

        btnEliminarIngrediente.setText("Eliminar");
        btnEliminarIngrediente.addActionListener(this::btnEliminarIngredienteActionPerformed);

        btnBuscarIngrediente.setText("Buscar");
        btnBuscarIngrediente.addActionListener(this::btnBuscarIngredienteActionPerformed);

        tblIngredientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Ingrediente", "Unidad", "Stock"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollIngredientes.setViewportView(tblIngredientes);

        btnModificarIngrediente.setText("Modificar");
        btnModificarIngrediente.addActionListener(this::btnModificarIngredienteActionPerformed);

        javax.swing.GroupLayout panelIngredientesLayout = new javax.swing.GroupLayout(panelIngredientes);
        panelIngredientes.setLayout(panelIngredientesLayout);
        panelIngredientesLayout.setHorizontalGroup(
            panelIngredientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelIngredientesLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelIngredientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelIngredientesLayout.createSequentialGroup()
                        .addComponent(lblIdIngrediente)
                        .addGap(12, 12, 12)
                        .addComponent(txtIdIngrediente, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblIngrediente)
                        .addGap(12, 12, 12)
                        .addComponent(txtIngrediente, 0, 220, Short.MAX_VALUE))
                    .addComponent(scrollIngredientes, 0, 674, Short.MAX_VALUE)
                    .addGroup(panelIngredientesLayout.createSequentialGroup()
                        .addGroup(panelIngredientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelIngredientesLayout.createSequentialGroup()
                                .addComponent(lblUnidad)
                                .addGap(12, 12, 12)
                                .addComponent(txtUnidad, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(lblStock)
                                .addGap(12, 12, 12)
                                .addComponent(txtStock, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(panelIngredientesLayout.createSequentialGroup()
                                .addComponent(btnGuardarIngrediente)
                                .addGap(12, 12, 12)
                                .addComponent(btnEliminarIngrediente)
                                .addGap(12, 12, 12)
                                .addComponent(btnBuscarIngrediente)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnModificarIngrediente))
                            .addGroup(panelIngredientesLayout.createSequentialGroup()
                                .addComponent(lblAumento)
                                .addGap(12, 12, 12)
                                .addComponent(txtAumento, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(btnStock)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(18, 18, 18))
        );
        panelIngredientesLayout.setVerticalGroup(
            panelIngredientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelIngredientesLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelIngredientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblIdIngrediente)
                    .addComponent(txtIdIngrediente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblIngrediente)
                    .addComponent(txtIngrediente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(panelIngredientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUnidad)
                    .addComponent(txtUnidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStock)
                    .addComponent(txtStock, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(panelIngredientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarIngrediente)
                    .addComponent(btnEliminarIngrediente)
                    .addComponent(btnBuscarIngrediente)
                    .addComponent(btnModificarIngrediente))
                .addGap(10, 10, 10)
                .addGroup(panelIngredientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAumento)
                    .addComponent(txtAumento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnStock))
                .addGap(10, 10, 10)
                .addComponent(scrollIngredientes, 0, 210, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pestanas.addTab("Ingredientes", panelIngredientes);

        lblIdUsuario.setLabelFor(txtIdUsuario);
        lblIdUsuario.setText("ID");

        txtIdUsuario.setColumns(5);

        lblPersona.setLabelFor(txtPersona);
        lblPersona.setText("Nombre completo");

        txtPersona.setColumns(24);

        lblUsuario.setLabelFor(txtUsuario);
        lblUsuario.setText("Usuario");

        txtUsuario.setColumns(16);

        lblRol.setLabelFor(cmbRol);
        lblRol.setText("Rol");

        chkActivo.setSelected(true);
        chkActivo.setText("Activo");

        lblClave.setLabelFor(txtClave);
        lblClave.setText("Contraseña");

        txtClave.setColumns(16);

        lblConfirmar.setLabelFor(txtConfirmar);
        lblConfirmar.setText("Confirmar contraseña");

        txtConfirmar.setColumns(16);

        btnGuardarPersonal.setText("Guardar");
        btnGuardarPersonal.addActionListener(this::btnGuardarPersonalActionPerformed);

        btnModificarPersonal.setText("Modificar");
        btnModificarPersonal.addActionListener(this::btnModificarPersonalActionPerformed);

        btnEliminarPersonal.setText("Eliminar");
        btnEliminarPersonal.addActionListener(this::btnEliminarPersonalActionPerformed);

        btnBuscarPersonal.setText("Buscar");
        btnBuscarPersonal.addActionListener(this::btnBuscarPersonalActionPerformed);

        btnClave.setText("Cambiar contraseña");
        btnClave.addActionListener(this::btnClaveActionPerformed);

        tblPersonal.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nombre", "Usuario", "Rol", "Activo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollPersonal.setViewportView(tblPersonal);

        btnCifrarNombres.setText("Cifrar nombres");
        btnCifrarNombres.addActionListener(this::btnCifrarNombresActionPerformed);

        javax.swing.GroupLayout panelPersonalLayout = new javax.swing.GroupLayout(panelPersonal);
        panelPersonal.setLayout(panelPersonalLayout);
        panelPersonalLayout.setHorizontalGroup(
            panelPersonalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPersonalLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelPersonalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelPersonalLayout.createSequentialGroup()
                        .addComponent(lblIdUsuario)
                        .addGap(12, 12, 12)
                        .addComponent(txtIdUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblPersona)
                        .addGap(12, 12, 12)
                        .addComponent(txtPersona, 0, 245, Short.MAX_VALUE))
                    .addGroup(panelPersonalLayout.createSequentialGroup()
                        .addComponent(lblUsuario)
                        .addGap(12, 12, 12)
                        .addComponent(txtUsuario, 0, 155, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(lblRol)
                        .addGap(12, 12, 12)
                        .addComponent(cmbRol, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(chkActivo))
                    .addGroup(panelPersonalLayout.createSequentialGroup()
                        .addComponent(lblClave)
                        .addGap(12, 12, 12)
                        .addComponent(txtClave, 0, 231, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(lblConfirmar)
                        .addGap(12, 12, 12)
                        .addComponent(txtConfirmar, 0, 232, Short.MAX_VALUE))
                    .addGroup(panelPersonalLayout.createSequentialGroup()
                        .addComponent(btnGuardarPersonal)
                        .addGap(12, 12, 12)
                        .addComponent(btnModificarPersonal)
                        .addGap(12, 12, 12)
                        .addComponent(btnEliminarPersonal)
                        .addGap(12, 12, 12)
                        .addComponent(btnBuscarPersonal)
                        .addGap(12, 12, 12)
                        .addComponent(btnClave)
                        .addGap(18, 18, 18)
                        .addComponent(btnCifrarNombres)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(scrollPersonal, 0, 660, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        panelPersonalLayout.setVerticalGroup(
            panelPersonalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPersonalLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelPersonalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblIdUsuario)
                    .addComponent(txtIdUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPersona)
                    .addComponent(txtPersona, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(panelPersonalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUsuario)
                    .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRol)
                    .addComponent(cmbRol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkActivo))
                .addGap(10, 10, 10)
                .addGroup(panelPersonalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblClave)
                    .addComponent(txtClave, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblConfirmar)
                    .addComponent(txtConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(panelPersonalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarPersonal)
                    .addComponent(btnModificarPersonal)
                    .addComponent(btnEliminarPersonal)
                    .addComponent(btnBuscarPersonal)
                    .addComponent(btnClave)
                    .addComponent(btnCifrarNombres))
                .addGap(10, 10, 10)
                .addComponent(scrollPersonal, 0, 204, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pestanas.addTab("Personal", panelPersonal);

        lblIdPromocion.setLabelFor(txtIdPromocion);
        lblIdPromocion.setText("ID");

        txtIdPromocion.setColumns(5);

        lblPromocion.setLabelFor(txtPromocion);
        lblPromocion.setText("Nombre");

        txtPromocion.setColumns(23);

        lblPorcentaje.setLabelFor(txtPorcentaje);
        lblPorcentaje.setText("Descuento (%)");

        txtPorcentaje.setColumns(8);

        chkActiva.setSelected(true);
        chkActiva.setText("Activa");

        btnGuardarPromocion.setText("Guardar");
        btnGuardarPromocion.addActionListener(this::btnGuardarPromocionActionPerformed);

        btnModificarPromocion.setText("Modificar");
        btnModificarPromocion.addActionListener(this::btnModificarPromocionActionPerformed);

        btnEliminarPromocion.setText("Eliminar");
        btnEliminarPromocion.addActionListener(this::btnEliminarPromocionActionPerformed);

        btnBuscarPromocion.setText("Buscar");
        btnBuscarPromocion.addActionListener(this::btnBuscarPromocionActionPerformed);

        tblPromociones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Promoción", "Descuento (%)", "Activa"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollPromociones.setViewportView(tblPromociones);

        javax.swing.GroupLayout panelPromocionesLayout = new javax.swing.GroupLayout(panelPromociones);
        panelPromociones.setLayout(panelPromocionesLayout);
        panelPromocionesLayout.setHorizontalGroup(
            panelPromocionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPromocionesLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelPromocionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelPromocionesLayout.createSequentialGroup()
                        .addComponent(lblIdPromocion)
                        .addGap(12, 12, 12)
                        .addComponent(txtIdPromocion, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblPromocion)
                        .addGap(12, 12, 12)
                        .addComponent(txtPromocion, 0, 260, Short.MAX_VALUE))
                    .addGroup(panelPromocionesLayout.createSequentialGroup()
                        .addComponent(lblPorcentaje)
                        .addGap(12, 12, 12)
                        .addComponent(txtPorcentaje, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(chkActiva))
                    .addGroup(panelPromocionesLayout.createSequentialGroup()
                        .addComponent(btnGuardarPromocion)
                        .addGap(12, 12, 12)
                        .addComponent(btnModificarPromocion)
                        .addGap(12, 12, 12)
                        .addComponent(btnEliminarPromocion)
                        .addGap(12, 12, 12)
                        .addComponent(btnBuscarPromocion))
                    .addComponent(scrollPromociones, 0, 660, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        panelPromocionesLayout.setVerticalGroup(
            panelPromocionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPromocionesLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelPromocionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblIdPromocion)
                    .addComponent(txtIdPromocion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPromocion)
                    .addComponent(txtPromocion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(panelPromocionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPorcentaje)
                    .addComponent(txtPorcentaje, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkActiva))
                .addGap(10, 10, 10)
                .addGroup(panelPromocionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarPromocion)
                    .addComponent(btnModificarPromocion)
                    .addComponent(btnEliminarPromocion)
                    .addComponent(btnBuscarPromocion))
                .addGap(10, 10, 10)
                .addComponent(scrollPromociones, 0, 250, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pestanas.addTab("Promociones", panelPromociones);

        btnListas.setText("Actualizar listas");
        btnListas.addActionListener(this::btnListasActionPerformed);

        lblEstado.setText(" ");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pestanas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnListas)
                    .addComponent(lblEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(pestanas, 0, 418, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(btnListas)
                .addGap(10, 10, 10)
                .addComponent(lblEstado)
                .addGap(16, 16, 16))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnModificarIngredienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarIngredienteActionPerformed
        modificarIngrediente();
    }//GEN-LAST:event_btnModificarIngredienteActionPerformed

    private void btnCifrarNombresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCifrarNombresActionPerformed
        cifrarNombres();
    }//GEN-LAST:event_btnCifrarNombresActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregarReceta;
    private javax.swing.JButton btnBuscarCategoria;
    private javax.swing.JButton btnBuscarIngrediente;
    private javax.swing.JButton btnBuscarMesa;
    private javax.swing.JButton btnBuscarPersonal;
    private javax.swing.JButton btnBuscarPlato;
    private javax.swing.JButton btnBuscarPromocion;
    private javax.swing.JButton btnCifrarNombres;
    private javax.swing.JButton btnClave;
    private javax.swing.JButton btnEliminarCategoria;
    private javax.swing.JButton btnEliminarIngrediente;
    private javax.swing.JButton btnEliminarMesa;
    private javax.swing.JButton btnEliminarPersonal;
    private javax.swing.JButton btnEliminarPlato;
    private javax.swing.JButton btnEliminarPromocion;
    private javax.swing.JButton btnGuardarCategoria;
    private javax.swing.JButton btnGuardarIngrediente;
    private javax.swing.JButton btnGuardarMesa;
    private javax.swing.JButton btnGuardarPersonal;
    private javax.swing.JButton btnGuardarPlato;
    private javax.swing.JButton btnGuardarPromocion;
    private javax.swing.JButton btnGuardarReceta;
    private javax.swing.JButton btnListas;
    private javax.swing.JButton btnModificarCategoria;
    private javax.swing.JButton btnModificarIngrediente;
    private javax.swing.JButton btnModificarMesa;
    private javax.swing.JButton btnModificarPersonal;
    private javax.swing.JButton btnModificarPlato;
    private javax.swing.JButton btnModificarPromocion;
    private javax.swing.JButton btnQuitarReceta;
    private javax.swing.JButton btnStock;
    private javax.swing.JCheckBox chkActiva;
    private javax.swing.JCheckBox chkActivo;
    private javax.swing.JCheckBox chkDisponible;
    private javax.swing.JComboBox<Modelo.Categoria> cmbCategoria;
    private javax.swing.JComboBox<Modelo.Ingrediente> cmbRecetaIngrediente;
    private javax.swing.JComboBox<Modelo.Rol> cmbRol;
    private javax.swing.JLabel lblAumento;
    private javax.swing.JLabel lblCapacidad;
    private javax.swing.JLabel lblCategoria;
    private javax.swing.JLabel lblCategoriaPlato;
    private javax.swing.JLabel lblClave;
    private javax.swing.JLabel lblConfirmar;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblIdCategoria;
    private javax.swing.JLabel lblIdIngrediente;
    private javax.swing.JLabel lblIdPlato;
    private javax.swing.JLabel lblIdPromocion;
    private javax.swing.JLabel lblIdUsuario;
    private javax.swing.JLabel lblIngrediente;
    private javax.swing.JLabel lblNumero;
    private javax.swing.JLabel lblPersona;
    private javax.swing.JLabel lblPlato;
    private javax.swing.JLabel lblPorcentaje;
    private javax.swing.JLabel lblPorcion;
    private javax.swing.JLabel lblPrecio;
    private javax.swing.JLabel lblPromocion;
    private javax.swing.JLabel lblRecetaIngrediente;
    private javax.swing.JLabel lblRol;
    private javax.swing.JLabel lblStock;
    private javax.swing.JLabel lblUnidad;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel panelCategorias;
    private javax.swing.JPanel panelIngredientes;
    private javax.swing.JPanel panelMesas;
    private javax.swing.JPanel panelPersonal;
    private javax.swing.JPanel panelPlatos;
    private javax.swing.JPanel panelPromociones;
    private javax.swing.JTabbedPane pestanas;
    private javax.swing.JScrollPane scrollCategorias;
    private javax.swing.JScrollPane scrollIngredientes;
    private javax.swing.JScrollPane scrollMesas;
    private javax.swing.JScrollPane scrollPersonal;
    private javax.swing.JScrollPane scrollPlatos;
    private javax.swing.JScrollPane scrollPromociones;
    private javax.swing.JScrollPane scrollReceta;
    private javax.swing.JTable tblCategorias;
    private javax.swing.JTable tblIngredientes;
    private javax.swing.JTable tblMesas;
    private javax.swing.JTable tblPersonal;
    private javax.swing.JTable tblPlatos;
    private javax.swing.JTable tblPromociones;
    private javax.swing.JTable tblReceta;
    private javax.swing.JTextField txtAumento;
    private javax.swing.JTextField txtCapacidad;
    private javax.swing.JTextField txtCategoria;
    private javax.swing.JPasswordField txtClave;
    private javax.swing.JPasswordField txtConfirmar;
    private javax.swing.JTextField txtIdCategoria;
    private javax.swing.JTextField txtIdIngrediente;
    private javax.swing.JTextField txtIdPlato;
    private javax.swing.JTextField txtIdPromocion;
    private javax.swing.JTextField txtIdUsuario;
    private javax.swing.JTextField txtIngrediente;
    private javax.swing.JTextField txtNumero;
    private javax.swing.JTextField txtPersona;
    private javax.swing.JTextField txtPlato;
    private javax.swing.JTextField txtPorcentaje;
    private javax.swing.JTextField txtPorcion;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtPromocion;
    private javax.swing.JTextField txtStock;
    private javax.swing.JTextField txtUnidad;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
