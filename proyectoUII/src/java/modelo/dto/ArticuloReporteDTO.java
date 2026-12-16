package modelo.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import modelo.Articulo;

public class ArticuloReporteDTO {
    private final String clave;
    private final String nombre;
    private final String descripcion;
    private final int cantidad;
    private final BigDecimal precioUnitario;
    private final BigDecimal subtotal;

    public ArticuloReporteDTO(String clave, String nombre, String descripcion,
            int cantidad, BigDecimal precioUnitario) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        this.clave = clave;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario.setScale(2, RoundingMode.HALF_UP);
        this.subtotal = this.precioUnitario.multiply(BigDecimal.valueOf(cantidad))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public static ArticuloReporteDTO desde(Articulo articulo, int cantidad) {
        return new ArticuloReporteDTO(
                articulo.getClave(), articulo.getNombre(), articulo.getDescripcion(), cantidad,
                new BigDecimal(Float.toString(articulo.getPrecio())));
    }

    public String getClave() { return clave; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getSubtotal() { return subtotal; }
}
