import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';

/**
 * Factory de guard funcional para proteccion por rol.
 * Retorna un CanActivateFn que verifica si el rol del usuario coincide.
 * Si el rol no coincide, redirige a /forbidden.
 *
 * CRITERIO-4.4: roleGuard bloquea rol incorrecto
 * CRITERIO-2.4: EJECUTIVO_CUENTA no puede acceder a rutas de administracion
 * CRITERIO-2.5: ADMINISTRADOR no puede acceder a /cotizador
 */
export const roleGuard = (requiredRole: string): CanActivateFn => () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  return auth.role() === requiredRole
    ? true
    : router.createUrlTree(['/forbidden']);
};
