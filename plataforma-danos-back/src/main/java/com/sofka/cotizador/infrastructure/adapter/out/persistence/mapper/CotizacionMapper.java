package com.sofka.cotizador.infrastructure.adapter.out.persistence.mapper;

import com.sofka.cotizador.domain.model.Cobertura;
import com.sofka.cotizador.domain.model.CoberturaPorUbicacion;
import com.sofka.cotizador.domain.model.Cotizacion;
import com.sofka.cotizador.domain.model.DatosAsegurado;
import com.sofka.cotizador.domain.model.Ubicacion;
import com.sofka.cotizador.domain.model.vo.Deducible;
import com.sofka.cotizador.domain.model.vo.EstadoUbicacion;
import com.sofka.cotizador.domain.model.vo.Giro;
import com.sofka.cotizador.domain.model.vo.SumaAsegurada;
import com.sofka.cotizador.domain.model.vo.TasaBase;
import com.sofka.cotizador.domain.model.vo.TipoIdentificacion;
import com.sofka.cotizador.domain.model.vo.Zona;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.CoberturaDoc;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.CoberturaPorUbicacionDoc;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.CotizacionEntity;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.DatosAseguradoDoc;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.DeducibleDoc;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.UbicacionDoc;

import java.util.ArrayList;
import java.util.List;

public class CotizacionMapper {

    public Cotizacion toDomain(CotizacionEntity entity) {
        DatosAsegurado datosAsegurado = null;
        if (entity.getDatosAsegurado() != null) {
            DatosAseguradoDoc doc = entity.getDatosAsegurado();
            datosAsegurado = new DatosAsegurado(
                    doc.nombreAsegurado(),
                    TipoIdentificacion.valueOf(doc.tipoIdentificacion()),
                    doc.numeroIdentificacion(),
                    doc.domicilio()
            );
        }

        List<Ubicacion> ubicaciones = toUbicacionesDomain(entity.getUbicaciones());
        List<CoberturaPorUbicacion> coberturasPorlubicacion =
                toCoberturasPorlubicacionDomain(entity.getCoberturasPorlubicacion());

        return new Cotizacion(
                entity.getId(),
                entity.getNumeroFolio(),
                entity.getEstadoCotizacion(),
                entity.getVersion(),
                entity.getUsuarioModifico(),
                datosAsegurado,
                entity.getAgenteId(),
                entity.getVigenciaInicio(),
                entity.getVigenciaFin(),
                ubicaciones,
                coberturasPorlubicacion,
                entity.getFinanzas(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public CotizacionEntity toEntity(Cotizacion domain) {
        DatosAseguradoDoc doc = null;
        if (domain.getDatosAsegurado() != null) {
            DatosAsegurado d = domain.getDatosAsegurado();
            doc = new DatosAseguradoDoc(
                    d.nombreAsegurado(),
                    d.tipoIdentificacion().name(),
                    d.numeroIdentificacion(),
                    d.domicilio()
            );
        }

        List<UbicacionDoc> ubicacionDocs = toUbicacionesDocs(domain.getUbicaciones());
        List<CoberturaPorUbicacionDoc> coberturaDocs =
                toCoberturasPorlubicacionDocs(domain.getCoberturasPorlubicacion());

        return CotizacionEntity.builder()
                .id(domain.getId())
                .numeroFolio(domain.getNumeroFolio())
                .estadoCotizacion(domain.getEstadoCotizacion())
                .version(domain.getVersion())
                .usuarioModifico(domain.getUsuarioModifico())
                .datosAsegurado(doc)
                .agenteId(domain.getAgenteId())
                .vigenciaInicio(domain.getVigenciaInicio())
                .vigenciaFin(domain.getVigenciaFin())
                .ubicaciones(ubicacionDocs)
                .coberturasPorlubicacion(coberturaDocs)
                .finanzas(domain.getFinanzas())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    private List<Ubicacion> toUbicacionesDomain(List<UbicacionDoc> docs) {
        if (docs == null) return new ArrayList<>();
        List<Ubicacion> result = new ArrayList<>();
        for (UbicacionDoc doc : docs) {
            if (doc == null) continue;
            Zona zona = null;
            if (doc.zona != null) {
                zona = new Zona(doc.zona.tipo, doc.zona.nivel);
            }
            Giro giro = null;
            if (doc.giro != null) {
                giro = new Giro(doc.giro.nombre, doc.giro.claveIncendio);
            }
            EstadoUbicacion estado = doc.estadoUbicacion != null
                    ? EstadoUbicacion.valueOf(doc.estadoUbicacion)
                    : EstadoUbicacion.INCOMPLETA;
            result.add(new Ubicacion(
                    doc.ubicacionId,
                    doc.descripcionUbicacion,
                    doc.codigoPostal,
                    zona,
                    doc.colonia,
                    doc.municipio,
                    giro,
                    estado,
                    doc.fechaCreacion,
                    doc.fechaActualizacion
            ));
        }
        return result;
    }

    private List<CoberturaPorUbicacion> toCoberturasPorlubicacionDomain(List<CoberturaPorUbicacionDoc> docs) {
        if (docs == null) return new ArrayList<>();
        List<CoberturaPorUbicacion> result = new ArrayList<>();
        for (CoberturaPorUbicacionDoc doc : docs) {
            if (doc == null) continue;
            List<Cobertura> coberturas = new ArrayList<>();
            if (doc.coberturas != null) {
                for (CoberturaDoc cDoc : doc.coberturas) {
                    if (cDoc == null) continue;
                    Deducible deducible = null;
                    if (cDoc.deducible != null) {
                        deducible = new Deducible(cDoc.deducible.tipo, cDoc.deducible.valor);
                    }
                    TasaBase tasaBase = cDoc.tasaBase != null ? new TasaBase(cDoc.tasaBase) : null;
                    coberturas.add(new Cobertura(
                            cDoc.coberturaId,
                            cDoc.nombre,
                            new SumaAsegurada(cDoc.sumaAsegurada),
                            deducible,
                            tasaBase,
                            cDoc.garantias
                    ));
                }
            }
            result.add(new CoberturaPorUbicacion(doc.ubicacionId, coberturas));
        }
        return result;
    }

    private List<CoberturaPorUbicacionDoc> toCoberturasPorlubicacionDocs(
            List<CoberturaPorUbicacion> coberturasPorUbicacion) {
        if (coberturasPorUbicacion == null) return new ArrayList<>();
        List<CoberturaPorUbicacionDoc> result = new ArrayList<>();
        for (CoberturaPorUbicacion cpu : coberturasPorUbicacion) {
            if (cpu == null) continue;
            CoberturaPorUbicacionDoc doc = new CoberturaPorUbicacionDoc();
            doc.ubicacionId = cpu.getUbicacionId();
            doc.coberturas = new ArrayList<>();
            if (cpu.getCoberturas() != null) {
                for (Cobertura c : cpu.getCoberturas()) {
                    if (c == null) continue;
                    CoberturaDoc cDoc = new CoberturaDoc();
                    cDoc.coberturaId = c.getCoberturaId();
                    cDoc.nombre = c.getNombre();
                    cDoc.sumaAsegurada = c.getSumaAsegurada().valor();
                    if (c.getDeducible() != null) {
                        cDoc.deducible = new DeducibleDoc();
                        cDoc.deducible.tipo = c.getDeducible().tipo();
                        cDoc.deducible.valor = c.getDeducible().valor();
                    }
                    cDoc.tasaBase = c.getTasaBase() != null ? c.getTasaBase().valor() : null;
                    cDoc.garantias = c.getGarantias();
                    doc.coberturas.add(cDoc);
                }
            }
            result.add(doc);
        }
        return result;
    }

    private List<UbicacionDoc> toUbicacionesDocs(List<Ubicacion> ubicaciones) {
        if (ubicaciones == null) return new ArrayList<>();
        List<UbicacionDoc> result = new ArrayList<>();
        for (Ubicacion u : ubicaciones) {
            if (u == null) continue;
            UbicacionDoc doc = new UbicacionDoc();
            doc.ubicacionId = u.getUbicacionId();
            doc.descripcionUbicacion = u.getDescripcionUbicacion();
            doc.codigoPostal = u.getCodigoPostal();
            if (u.getZona() != null) {
                doc.zona = new UbicacionDoc.ZonaDoc();
                doc.zona.tipo = u.getZona().tipo();
                doc.zona.nivel = u.getZona().nivel();
            }
            doc.colonia = u.getColonia();
            doc.municipio = u.getMunicipio();
            if (u.getGiro() != null) {
                doc.giro = new UbicacionDoc.GiroDoc();
                doc.giro.nombre = u.getGiro().nombre();
                doc.giro.claveIncendio = u.getGiro().claveIncendio();
            }
            doc.estadoUbicacion = u.getEstadoUbicacion() != null ? u.getEstadoUbicacion().name() : null;
            doc.fechaCreacion = u.getFechaCreacion();
            doc.fechaActualizacion = u.getFechaActualizacion();
            result.add(doc);
        }
        return result;
    }
}
