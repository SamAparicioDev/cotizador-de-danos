package com.sofka.cotizador.domain.port.in;

import com.sofka.cotizador.domain.model.Cotizacion;

public interface GestionUbicacionesUseCase {
    Cotizacion agregarUbicacion(AgregarUbicacionCommand command);
    Cotizacion actualizarUbicacion(ActualizarUbicacionCommand command);
    Cotizacion eliminarUbicacion(EliminarUbicacionCommand command);
    Cotizacion listarUbicaciones(String numeroFolio);

    record AgregarUbicacionCommand(String numeroFolio, String descripcionUbicacion, String codigoPostal, String giroClave, String giroNombre) {}
    record ActualizarUbicacionCommand(String numeroFolio, String ubicacionId, String descripcionUbicacion, String codigoPostal, String giroClave, String giroNombre, Integer version) {}
    record EliminarUbicacionCommand(String numeroFolio, String ubicacionId, Integer version) {}
}
