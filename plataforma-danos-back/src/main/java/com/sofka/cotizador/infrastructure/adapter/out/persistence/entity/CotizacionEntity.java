package com.sofka.cotizador.infrastructure.adapter.out.persistence.entity;

import com.sofka.cotizador.domain.model.vo.FinanzasDoc;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entidad JPA que mapea la tabla cotizaciones (V011, creada por SPEC-002).
 * Incluye todos los campos definidos en el DDL de V011.
 * La gestion de version optimista se hace manualmente en el servicio de dominio
 * para mayor control sobre el mensaje de error (RFC 7807).
 */
@Entity
@Table(name = "cotizaciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CotizacionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "numero_folio", unique = true, nullable = false, length = 20)
    private String numeroFolio;

    @Column(name = "estado_cotizacion", nullable = false, length = 20)
    private String estadoCotizacion;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "usuario_modifico", nullable = false)
    private String usuarioModifico;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "datos_asegurado", columnDefinition = "jsonb")
    private DatosAseguradoDoc datosAsegurado;

    @Column(name = "agente_id")
    private UUID agenteId;

    @Column(name = "vigencia_inicio")
    private LocalDate vigenciaInicio;

    @Column(name = "vigencia_fin")
    private LocalDate vigenciaFin;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ubicaciones", columnDefinition = "jsonb")
    @lombok.Builder.Default
    private List<UbicacionDoc> ubicaciones = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "coberturas_por_ubicacion", columnDefinition = "jsonb")
    @lombok.Builder.Default
    private List<CoberturaPorUbicacionDoc> coberturasPorlubicacion = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "finanzas", columnDefinition = "jsonb")
    private FinanzasDoc finanzas;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
