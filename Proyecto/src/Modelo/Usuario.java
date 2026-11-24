
package Modelo;

/**
 *
 * @author Jorge Luis
 */
public class Usuario {

    private String idPersonal;
    private String nombreCompleto;
    private String usuario;
    private String contrasena;
    private Rol rol;
    private boolean activo;

    public Usuario(String idPersonal, String nombreCompleto,
                   String usuario, String contrasena,
                   Rol rol, boolean activo) {
        this.idPersonal = idPersonal;
        this.nombreCompleto = nombreCompleto;
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.rol = rol;
        this.activo = activo;
    }

    public String getIdPersonal() {
        return idPersonal;
    }

    public void setIdPersonal(String idPersonal) {
        this.idPersonal = idPersonal;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean validarCredenciales(String usuario, String contrasena) {
        return activo && usuario.equals(this.usuario) && contrasena.equals(this.contrasena);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rol + ")";
    }

}
