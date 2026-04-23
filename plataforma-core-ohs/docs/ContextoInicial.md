# Contexto: plataforma-core-ohs (Core Reference)

## Descripción
Servicio de soporte que expone información maestra de la compañía (Single Source of Truth para catálogos y tarifas). Es un servicio predominantemente de lectura (Read-Only para el cotizador).

## Dominios de Referencia
1. **Identidad:** Agentes, Suscriptores, Perfiles de riesgo.
2. **Geografía:** Catálogo de Códigos Postales, Colonias, Municipios y Niveles de Zona (CAT/FHM).
3. **Técnico/Actuarial:** 
   - Tarifas base de Incendio por Giro (Clave Incendio).
   - Factores de Zona Catastrófica (TEV/FHM).
   - Factores de Equipo Electrónico por clase.
4. **Folios:** Generador secuencial de números de folio oficiales.

## Capacidades
- **Validación de CP:** Endpoint que devuelve la relación CP -> Zona Técnica.
- **Lookup de Tarifas:** Proveer las tasas necesarias para que el `back-danos` ejecute el cálculo.

## Contratos Clave
- `GET /v1/zip-codes/{zipCode}`: Retorna niveles de riesgo geográfico.
- `GET /v1/tariffs/fire`: Retorna tasa base por clave incendio.