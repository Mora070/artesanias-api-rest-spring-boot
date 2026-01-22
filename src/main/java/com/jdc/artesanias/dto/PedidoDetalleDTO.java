package com.jdc.artesanias.dto;

public class PedidoDetalleDTO {

    private Integer idDetalle;
    private Integer idPedido;          // FK
    private Integer idProducto;        // FK
    private Integer cantidad;
    private Double precioUnitario;     // copia del momento del pedido
    private Double subtotalBruto;      // cantidad * precioUnitario
    private Double descuentoLinea;
    private Double subtotalNeto;       // subtotalBruto - descuentoLinea

    public PedidoDetalleDTO() {
    }

    public Integer getIdDetalle() { return idDetalle; }
    public void setIdDetalle(Integer idDetalle) { this.idDetalle = idDetalle; }

    public Integer getIdPedido() { return idPedido; }
    public void setIdPedido(Integer idPedido) { this.idPedido = idPedido; }

    public Integer getIdProducto() { return idProducto; }
    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public Double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(Double precioUnitario) { this.precioUnitario = precioUnitario; }

    public Double getSubtotalBruto() { return subtotalBruto; }
    public void setSubtotalBruto(Double subtotalBruto) { this.subtotalBruto = subtotalBruto; }

    public Double getDescuentoLinea() { return descuentoLinea; }
    public void setDescuentoLinea(Double descuentoLinea) { this.descuentoLinea = descuentoLinea; }

    public Double getSubtotalNeto() { return subtotalNeto; }
    public void setSubtotalNeto(Double subtotalNeto) { this.subtotalNeto = subtotalNeto; }
}
