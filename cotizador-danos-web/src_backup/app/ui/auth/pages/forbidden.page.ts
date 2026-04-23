import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/**
 * Pagina 403 — Acceso denegado.
 * Se muestra cuando el roleGuard bloquea el acceso por rol insuficiente.
 *
 * CRITERIO-2.4: EJECUTIVO_CUENTA no puede acceder a rutas de administracion
 * CRITERIO-2.5: ADMINISTRADOR no puede acceder a /cotizador
 */
@Component({
  selector: 'app-forbidden-page',
  standalone: true,
  imports: [RouterLink],
  template: `
    <main class="error-container">
      <div class="error-card">
        <span class="badge badge--warning">403</span>
        <h1 class="error-title">Acceso denegado</h1>
        <p class="error-message">
          No tiene permisos para acceder a esta seccion.
          Contacte al administrador si cree que esto es un error.
        </p>
        <a routerLink="/" ohs-btn variant="secondary">Volver al inicio</a>
      </div>
    </main>
  `,
})
export class ForbiddenPage {}
