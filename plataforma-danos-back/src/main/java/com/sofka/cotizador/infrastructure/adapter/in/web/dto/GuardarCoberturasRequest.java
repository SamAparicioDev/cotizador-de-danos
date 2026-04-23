package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record GuardarCoberturasRequest(
        @NotNull Integer version,
        @NotNull @Valid List<CoberturaRequest> coberturas
) {}
