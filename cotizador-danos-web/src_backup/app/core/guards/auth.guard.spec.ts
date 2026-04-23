import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { authGuard } from './auth.guard';

/**
 * Tests para authGuard.
 * CRITERIO-4.3: authGuard bloquea ruta sin token
 * CRITERIO-2.3: redirige a /login preservando returnUrl
 */
describe('authGuard', () => {
  let authServiceMock: jest.Mocked<Pick<AuthService, 'isAuthenticated'>>;
  let routerMock: jest.Mocked<Pick<Router, 'createUrlTree'>>;

  const fakeRoute = {} as ActivatedRouteSnapshot;
  const fakeState = { url: '/cotizador/dashboard' } as RouterStateSnapshot;

  beforeEach(() => {
    authServiceMock = { isAuthenticated: false };
    routerMock = {
      createUrlTree: jest.fn().mockReturnValue('url-tree-login'),
    };

    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: authServiceMock },
        { provide: Router, useValue: routerMock },
      ],
    });
  });

  it('permite acceso cuando el usuario esta autenticado', () => {
    // GIVEN
    authServiceMock.isAuthenticated = true;

    // WHEN
    const result = TestBed.runInInjectionContext(() =>
      authGuard(fakeRoute, fakeState)
    );

    // THEN
    expect(result).toBe(true);
  });

  it('redirige a /login con returnUrl cuando el usuario NO esta autenticado', () => {
    // GIVEN
    authServiceMock.isAuthenticated = false;

    // WHEN
    TestBed.runInInjectionContext(() => authGuard(fakeRoute, fakeState));

    // THEN
    expect(routerMock.createUrlTree).toHaveBeenCalledWith(
      ['/login'],
      { queryParams: { returnUrl: '/cotizador/dashboard' } }
    );
  });
});
