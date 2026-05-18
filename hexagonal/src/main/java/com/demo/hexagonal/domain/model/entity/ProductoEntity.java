package com.demo.hexagonal.domain.model.entity;

import com.demo.hexagonal.domain.exception.StockInsuficienteException;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Table(name = "producto", schema = "inventario")
public class ProductoEntity {

    @Id
    @Column("id_producto")
    private Integer id;

    @Column("codigo")
    private String codigo;

    @Column("nombre")
    private String nombre;

    @Column("descripcion")
    private String descripcion;

    @Column("precio")
    private BigDecimal precio;

    @Column("stock")
    private Integer stock;

    @Column("categoria")
    private String categoria;

    @Column("activo")
    private Boolean activo;

    @Column("fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column("fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // ── Reglas de negocio ──────────────────────────────────────────────────

    public void reducirStock(int cantidad) {
        if (this.stock < cantidad) {
            throw new StockInsuficienteException(this.nombre, this.stock, cantidad);
        }
        this.stock -= cantidad;
    }

    public boolean puedeVenderse() {
        return Boolean.TRUE.equals(this.activo) && this.stock > 0;
    }

    public void actualizarPrecio(BigDecimal nuevoPrecio) {
        if (nuevoPrecio == null || nuevoPrecio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a cero");
        }
        this.precio = nuevoPrecio;
    }
}
