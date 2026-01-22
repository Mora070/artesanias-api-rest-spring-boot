package com.jdc.artesanias.dto;

public class CategoriaDTO {

    private Integer idCategoria;
    private String nombre;
    private String descripcion;

    public CategoriaDTO() {
    }

    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
