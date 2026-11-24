
package Modelo;

/**
 *
 * @author Jorge Luis
 */
import java.time.LocalDateTime;

public class Factura {

    public static final double IVA = 0.013;

    private String idFactura;
    private Pedido pedido;
    private Promocion promocion;
    private LocalDateTime fechaEmision;
    private double montoBruto;
    private double descuento;
    private double subtotal;
    private double impuesto;
    private double totalNeto;
    private String estado;


    public Factura(String idFactura, Pedido pedido) {
        this.idFactura = idFactura;
        this.pedido = pedido;
        this.estado = "PENDIENTE";
        calcularTotales();
    }

    public String getIdFactura() {
        return idFactura;
    }

    public void setIdFactura(String idFactura) {
        this.idFactura = idFactura;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public Promocion getPromocion() {
        return promocion;
    }

    public void setPromocion(Promocion promocion) {
        this.promocion = promocion;
    }

    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDateTime fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public double getMontoBruto() {
        return montoBruto;
    }

    public void setMontoBruto(double montoBruto) {
        this.montoBruto = montoBruto;
    }

    public double getDescuento() {
        return descuento;
    }

    public void setDescuento(double descuento) {
        this.descuento = descuento;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getImpuesto() {
        return impuesto;
    }

    public void setImpuesto(double impuesto) {
        this.impuesto = impuesto;
    }

    public double getTotalNeto() {
        return totalNeto;
    }

    public void setTotalNeto(double totalNeto) {
        this.totalNeto = totalNeto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100) / 100.0;
    }

    public void calcularTotales() {
        montoBruto = redondear(pedido.calcularSubtotal());
        if (promocion != null) {
            descuento = redondear(montoBruto * promocion.getPorcentajeDescuento() / 100);
        } else {
            descuento = 0;
        }
        subtotal = redondear(montoBruto - descuento);
        impuesto = redondear(subtotal * IVA);
        totalNeto = redondear(subtotal + impuesto);
    }

    public boolean aplicarPromocion(Promocion promo) {
        if (promo == null || !promo.isActiva() || this.promocion != null) {
            return false;
        } else {
            this.promocion = promo;
            calcularTotales();
            return true;
        }
    }

    public boolean pagar() {
        if (!pedido.cambiarEstado(EstadoPedido.FACTURADO)) {
            return false;
        } else {
            fechaEmision = LocalDateTime.now();
            estado = "PAGADA";
            return true;
        }
    }


    @Override
    public String toString() {
        return "Modelo.Factura: " +
                "ID: " + idFactura +
                ", pedido: " + pedido +
                ", promocion :" + promocion +
                ", fecha de emisión: " + fechaEmision +
                ", monto bruto :" + montoBruto +
                ", descuento :" + descuento +
                ", subtotal: " + subtotal +
                ", impuesto: " + impuesto +
                ", total neto: " + totalNeto +
                ", estado: " + estado;
    }
}
