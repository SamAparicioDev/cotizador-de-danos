package com.sofka.cotizador.domain.model;

import com.sofka.cotizador.domain.model.vo.FinanzasDoc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Aggregate root del dominio Cotizacion.
 * Encapsula el estado y las transiciones validas del ciclo de vida de una cotizacion.
 * POJO puro — sin anotaciones de Spring ni JPA.
 */
public class Cotizacion {

    private final UUID id;
    private final String numeroFolio;
    private String estadoCotizacion;
    private Integer version;
    private String usuarioModifico;
    private DatosAsegurado datosAsegurado;
    private UUID agenteId;
    private LocalDate vigenciaInicio;
    private LocalDate vigenciaFin;
    private List<Ubicacion> ubicaciones;
    private List<CoberturaPorUbicacion> coberturasPorlubicacion;
    private FinanzasDoc finanzas;
    private final Instant createdAt;
    private Instant updatedAt;

    public Cotizacion(UUID id, String numeroFolio, String estadoCotizacion, Integer version,
                      String usuarioModifico, DatosAsegurado datosAsegurado, UUID agenteId,
                      LocalDate vigenciaInicio, LocalDate vigenciaFin,
                  List<Ubicacion> ubicaciones, List<CoberturaPorUbicacion> coberturasPorlubicacion,
                  FinanzasDoc finanzas,
                      Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.numeroFolio = numeroFolio;
        this.estadoCotizacion = estadoCotizacion;
        this.version = version;
        this.usuarioModifico = usuarioModifico;
        this.datosAsegurado = datosAsegurado;
        this.agenteId = agenteId;
        this.vigenciaInicio = vigenciaInicio;
        this.vigenciaFin = vigenciaFin;
        this.ubicaciones = ubicaciones != null ? new ArrayList<>(ubicaciones) : new ArrayList<>();
        this.coberturasPorlubicacion = coberturasPorlubicacion != null
            ? new ArrayList<>(coberturasPorlubicacion)
            : new ArrayList<>();
        this.finanzas = finanzas;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

        public Cotizacion(UUID id, String numeroFolio, String estadoCotizacion, Integer version,
                  String usuarioModifico, DatosAsegurado datosAsegurado, UUID agenteId,
                  LocalDate vigenciaInicio, LocalDate vigenciaFin,
                  Instant createdAt, Instant updatedAt, List<Ubicacion> ubicaciones) {
        this(id, numeroFolio, estadoCotizacion, version, usuarioModifico, datosAsegurado,
            agenteId, vigenciaInicio, vigenciaFin, ubicaciones, null, null, createdAt, updatedAt);
        }

    /**
     * Transiciona el estado de BORRADOR a EN_PROCESO.
     * Solo aplica si la cotizacion esta en BORRADOR.
     */
    public void transicionarAEnProceso() {
        if ("BORRADOR".equals(this.estadoCotizacion)) {
            this.estadoCotizacion = "EN_PROCESO";
        }
    }

    /**
     * Actualiza los datos generales del asegurado e incrementa la version.
     */
    public void actualizarDatosGenerales(DatosAsegurado datos, UUID agenteId,
                                          Vigencia vigencia, String usuario) {
        this.datosAsegurado = datos;
        this.agenteId = agenteId;
        this.vigenciaInicio = vigencia.fechaInicio();
        this.vigenciaFin = vigencia.fechaFin();
        this.usuarioModifico = usuario;
        this.version = this.version + 1;
        this.updatedAt = Instant.now();
    }

    /**
     * Valida que la cotización esté lista para el cálculo de prima.
     * Lanza IllegalStateException si no cumple las precondiciones.
     */
    public void validarParaCalculo() {
        if (!"EN_PROCESO".equals(this.estadoCotizacion)) {
            throw new IllegalStateException("La cotización debe estar en estado EN_PROCESO para calcular prima");
        }
        if (this.ubicaciones == null || this.ubicaciones.isEmpty()) {
            throw new IllegalStateException("La cotización debe tener al menos una ubicación");
        }
        for (Ubicacion ub : this.ubicaciones) {
            boolean tieneCoberturas = this.coberturasPorlubicacion.stream()
                    .anyMatch(c -> c.getUbicacionId().equals(ub.getUbicacionId())
                            && c.getCoberturas() != null
                            && !c.getCoberturas().isEmpty());
            if (!tieneCoberturas) {
                throw new IllegalStateException(
                    "Todas las ubicaciones deben tener al menos una cobertura");
            }
        }
    }

    /**
     * Marca la cotización como CALCULADA y guarda el desglose financiero.
     * Transición atómica EN_PROCESO → CALCULADA.
     */
    public void marcarComoCalculada(FinanzasDoc finanzas) {
        this.estadoCotizacion = "CALCULADA";
        this.finanzas = finanzas;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getNumeroFolio() { return numeroFolio; }
    public String getEstadoCotizacion() { return estadoCotizacion; }
    public Integer getVersion() { return version; }
    public String getUsuarioModifico() { return usuarioModifico; }
    public DatosAsegurado getDatosAsegurado() { return datosAsegurado; }
    public UUID getAgenteId() { return agenteId; }
    public LocalDate getVigenciaInicio() { return vigenciaInicio; }
    public LocalDate getVigenciaFin() { return vigenciaFin; }
    public List<Ubicacion> getUbicaciones() { return ubicaciones; }
    public FinanzasDoc getFinanzas() { return finanzas; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<CoberturaPorUbicacion> getCoberturasPorlubicacion() { return coberturasPorlubicacion; }

    public void agregarUbicacion(Ubicacion ubicacion) {
        this.ubicaciones.add(ubicacion);
        this.version = this.version + 1;
        this.updatedAt = Instant.now();
    }

    public Optional<Ubicacion> buscarUbicacion(String ubicacionId) {
        return this.ubicaciones.stream()
                .filter(u -> u.getUbicacionId().equals(ubicacionId))
                .findFirst();
    }

    public void actualizarUbicacion(String ubicacionId, Ubicacion nuevaUbicacion) {
        for (int i = 0; i < this.ubicaciones.size(); i++) {
            if (this.ubicaciones.get(i).getUbicacionId().equals(ubicacionId)) {
                this.ubicaciones.set(i, nuevaUbicacion);
                this.version = this.version + 1;
                this.updatedAt = Instant.now();
                return;
            }
        }
        throw new IllegalArgumentException("Ubicacion no encontrada: " + ubicacionId);
    }

    public void eliminarUbicacion(String ubicacionId) {
        boolean removed = this.ubicaciones.removeIf(u -> u.getUbicacionId().equals(ubicacionId));
        if (!removed) {
            throw new IllegalArgumentException("Ubicacion no encontrada: " + ubicacionId);
        }
        this.coberturasPorlubicacion.removeIf(c -> c.getUbicacionId().equals(ubicacionId));
        this.version = this.version + 1;
        this.updatedAt = Instant.now();
    }

    public void guardarCoberturas(String ubicacionId, List<Cobertura> coberturas, String usuario) {
        this.coberturasPorlubicacion.removeIf(c -> c.getUbicacionId().equals(ubicacionId));
        this.coberturasPorlubicacion.add(new CoberturaPorUbicacion(ubicacionId, coberturas));
        this.usuarioModifico = usuario;
        this.version = this.version + 1;
        this.updatedAt = Instant.now();
    }
}
