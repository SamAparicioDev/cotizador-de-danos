# Contexto: cotizador-danos-web (SPA)

## Descripción
Aplicación de página única (SPA) encargada de la orquestación visual del proceso de cotización. Debe manejar estados complejos de formularios dinámicos y validaciones asíncronas.

## Flujo de Navegación
1. **/cotizador**: Dashboard de búsqueda/recuperación de folios.
2. **/quotes/{folio}/general-info**: Datos del asegurado, agente y vigencia.
3. **/quotes/{folio}/locations**: Gestión de grilla de ubicaciones y edición puntual (Layout).
4. **/quotes/{folio}/technical-info**: Selección de coberturas y garantías por ubicación.
5. **/quotes/{folio}/terms-and-conditions**: Resumen financiero y ejecución del cálculo.

## Capacidades Requeridas
- **Estado Global:** Manejo de la cotización como un agregado (Store).
- **Validación Parcial:** Renderizar alertas en ubicaciones incompletas sin bloquear el flujo de otras secciones.
- **Consumo API:** Integración con `plataforma-danos-back` mediante cliente REST/Reactivo.

## Reglas de Interfaz
- Debe mostrar el `estadoCotizacion` y el `numeroFolio` en el header.
- El botón "Calcular" solo se habilita si existe al menos una ubicación válida.