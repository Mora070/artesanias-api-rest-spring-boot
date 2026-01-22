package com.jdc.artesanias.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.io.Serial;
import java.io.Serializable;

@Entity
@Table(name = "pedido_detalle")
public class PedidoDetalleEntity implements Serializable {

    @Serial private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Integer idDetalle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pedido", referencedColumnName = "id_pedido", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE) // en DB: ON DELETE CASCADE
    @JsonIgnore
    private PedidoEntity pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", referencedColumnName = "id_producto", nullable = false)
    @JsonIgnore
    private ProductoEntity producto;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "precio_unitario", nullable = false)
    private Double precioUnitario;

    @Column(name = "subtotal_bruto", nullable = false)
    private Double subtotalBruto = 0.0;

    @Column(name = "descuento_linea", nullable = false)
    private Double descuentoLinea = 0.0;

    @Column(name = "subtotal_neto", nullable = false)
    private Double subtotalNeto = 0.0;

    // Exponer FKs como ids
    @JsonProperty("id_pedido")
    public Integer getPedidoId() { return (pedido != null) ? pedido.getIdPedido() : null; }

    @JsonProperty("id_producto")
    public Integer getProductoId() { return (producto != null) ? producto.getIdProducto() : null; }

    // Getters/Setters
    public Integer getIdDetalle() { return idDetalle; }
    public void setIdDetalle(Integer idDetalle) { this.idDetalle = idDetalle; }

    public PedidoEntity getPedido() { return pedido; }
    public void setPedido(PedidoEntity pedido) { this.pedido = pedido; }

    public ProductoEntity getProducto() { return producto; }
    public void setProducto(ProductoEntity producto) { this.producto = producto; }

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
