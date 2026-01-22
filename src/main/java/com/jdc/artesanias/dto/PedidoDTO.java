package com.jdc.artesanias.dto;

public class PedidoDTO {

    private Integer idPedido;
    private Integer idCliente;       // FK
    private String fechaPedido;      // ISO-8601 (opcional en request; útil en respuesta)
    private String estado;           // "PENDIENTE", "PAGADO", "ANULADO", "ENTREGADO"
    private String observaciones;

    private Double totalBruto;
    private Double descuentoTotal;
    private Double totalNeto;

    public PedidoDTO() {
    }

    public Integer getIdPedido() { return idPedido; }
    public void setIdPedido(Integer idPedido) { this.idPedido = idPedido; }

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    public String getFechaPedido() { return fechaPedido; }
    public void setFechaPedido(String fechaPedido) { this.fechaPedido = fechaPedido; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public Double getTotalBruto() { return totalBruto; }
    public void setTotalBruto(Double totalBruto) { this.totalBruto = totalBruto; }

    public Double getDescuentoTotal() { return descuentoTotal; }
    public void setDescuentoTotal(Double descuentoTotal) { this.descuentoTotal = descuentoTotal; }

    public Double getTotalNeto() { return totalNeto; }
    public void setTotalNeto(Double totalNeto) { this.totalNeto = totalNeto; }
}
