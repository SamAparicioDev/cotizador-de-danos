---
name: Shared UI Components
description: Selectores, inputs y uso de ShellComponent, ButtonComponent y BadgeComponent
type: project
---

# Componentes Reutilizables en src/app/shared/ui/

## ShellComponent
- **Selector:** `ohs-shell`
- **Inputs:** `crumb` (string, texto del breadcrumb), `userName`, `userRole`, `userInitials`
- **Uso:** envuelve todo el contenido de una página autenticada con sidebar + topbar
- **Archivo:** `src/app/shared/ui/shell/shell.component.ts`

## ButtonComponent
- **Selector de atributo:** `button[ohs-btn]` y `a[ohs-btn]`
- **Inputs:** `variant` ('primary' | 'secondary' | 'ghost' | 'danger'), `size` ('default' | 'sm' | 'lg'), `disabled` (boolean)
- **Importante:** Se usa como atributo en `<button ohs-btn variant="primary">`, NO como `<ohs-btn>`
- **Archivo:** `src/app/shared/ui/button/button.component.ts`

## BadgeComponent
- **Archivo:** `src/app/shared/ui/badge/badge.component.ts`
- **Nota:** También existen clases CSS globales `.badge`, `.badge--success`, `.badge--warning`, `.badge--danger`, `.badge--neutral`, `.badge--info` — se pueden usar sin el componente

## Clases CSS de badge por estado (CotizacionModel)
- `BORRADOR` → `badge--neutral`
- `EN_PROCESO` → `badge--warning`
- `CALCULADA` → `badge--success`

## Barrel export
`src/app/shared/ui/index.ts` exporta: ShellComponent, BadgeComponent, StepperComponent, ButtonComponent
