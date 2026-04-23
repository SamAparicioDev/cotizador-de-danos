# OHS Seguros — Design System Integration Guide

Source: Claude Design handoff bundle (2026-04-20)

## Setup after `ng new`

1. In `angular.json`, set the styles array:
```json
"styles": ["src/styles/styles.css"]
```

2. Install Lucide Angular:
```bash
npm install lucide-angular
```

3. Import `LucideAngularModule` in `app.config.ts` (provideAll or individual icons).

4. Import Google Fonts in `index.html` (already in `tokens.css` via @import — works for dev; for prod use a local font loader).

## Design tokens

All tokens in `src/styles/tokens.css` as CSS custom properties on `:root`.

| Category | Prefix | Key values |
|---|---|---|
| Primary (Petrol) | `--ohs-primary-*` | Brand: `#0F6E6B` (600) |
| Neutrals | `--ohs-neutral-*` | Canvas: `#F6F7F9`, Surface: `#fff` |
| Semantic | `--ohs-success/warning/danger/info-*` | |
| Typography | `--font-sans/mono/serif` | IBM Plex Sans / Mono |
| Spacing | `--space-1..12` | 4px base scale |
| Radii | `--radius-xs..lg` | 2–8px (enterprise, not consumer) |
| Shadows | `--shadow-xs..lg` | Subtle, low-contrast |
| Motion | `--dur-quick/base/slow` | 120/180/260ms |
| Dimensions | `--h-input`, `--h-topbar`, `--w-sidebar` | |

## Components

All in `src/app/shared/ui/`:

| Component | Selector | Key inputs |
|---|---|---|
| `ShellComponent` | `ohs-shell` | `crumb`, `userName`, `userRole`, `userInitials` |
| `BadgeComponent` | `ohs-badge` | `kind: 'draft'\|'quoted'\|'issued'\|'expired'\|'rejected'` |
| `StepperComponent` | `ohs-stepper` | `currentStep: number` (0-based) |
| `ButtonComponent` | `button[ohs-btn]` | `variant`, `size`, `disabled` |

## Pipes

In `src/app/shared/pipes/`:
- `ohsCurrency` — formats `number` as `$ 1.250.000` (COP, es-CO locale)
- `ohsPct` — formats rate as `3,500 %` (with non-breaking space)

## Usage examples

```html
<!-- Shell wraps the whole page -->
<ohs-shell crumb="Cotizaciones">
  <!-- page content here -->
</ohs-shell>

<!-- Badge -->
<ohs-badge kind="issued">Emitida</ohs-badge>
<ohs-badge kind="draft">Borrador</ohs-badge>

<!-- Stepper — pass 0-based index of current step -->
<ohs-stepper [currentStep]="2" />

<!-- Button -->
<button ohs-btn variant="primary">
  Nueva cotización
</button>

<!-- Currency pipe -->
<span class="num">{{ cotizacion.primaComercial | ohsCurrency }}</span>
```

## Visual principles (summary)

- Base font: **13px IBM Plex Sans**. All numbers/NITs/folios: **IBM Plex Mono** with class `.num` or `.mono`
- Primary: petrol `#0F6E6B` — buttons, links, active nav, focus rings, stepper active
- Canvas: `#F6F7F9` (neutral-50). Cards: white. Zebra: `#EDEFF3` (neutral-100)
- Radii: 4px inputs/buttons, 6px cards/modals — never larger
- Sentence case everywhere. ALL CAPS only for badge labels (11px, letter-spacing 0.06em)
- Currency format: `$ 1.250.000` — thousands `.`, decimal `,`, space after `$`
- Dates in lists: `DD MMM YYYY` (14 abr 2026). In inputs: `DD/MM/YYYY`
- No gradients, no illustrations, no emoji, no exclamation marks in copy
- Focus: 2px petrol ring, 2px offset — always visible (keyboard-driven expert tool)
- "OHS stripe": 3px petrol bar on active wizard step, active sidebar item, summary panels

## Assets

- `src/assets/logo.svg` — full horizontal lockup (dark bg)
- `src/assets/logo-mark.svg` — shield mark only
- `src/assets/logo-inverse.svg` — light bg variant
- `src/assets/favicon.svg` — browser favicon
