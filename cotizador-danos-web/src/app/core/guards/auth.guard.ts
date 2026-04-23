import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';

/**
 * Guard funcional que protege rutas que requieren autenticacion.
 * Si el usuario no tiene token, redirige a /login preservando la URL destino.
 *
 * CRITERIO-4.3: authGuard bloquea ruta sin token
 * CRITERIO-2.3: usuario sin autenticacion es redirigido a login
 */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  return auth.isAuthenticated
    ? true
    : router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
};
