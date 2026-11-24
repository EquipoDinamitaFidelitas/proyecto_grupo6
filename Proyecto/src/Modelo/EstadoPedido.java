
package Modelo;

/**
 *
 * @author Jorge Luis
 */
public enum EstadoPedido {

    RECIBIDO, EN_PREPARACION, LISTO, ENTREGADO, CANCELADO, FACTURADO;

    public boolean puedeCambiarA(EstadoPedido nuevo) {
        return switch (this) {
            case RECIBIDO -> nuevo == EN_PREPARACION || nuevo == CANCELADO;
            case EN_PREPARACION -> nuevo == LISTO;
            case LISTO -> nuevo == ENTREGADO;
            case ENTREGADO -> nuevo == FACTURADO;
            default -> false;
        };
    }

    public boolean estaPendiente() {
        return this == RECIBIDO || this == EN_PREPARACION || this == LISTO;
    }

}
