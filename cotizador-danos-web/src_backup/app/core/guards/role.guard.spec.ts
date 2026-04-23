import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { roleGuard } from './role.guard';

/**
 * Tests para roleGuard.
 * CRITERIO-4.4: roleGuard bloquea rol incorrecto
 * CRITERIO-2.4: EJECUTIVO_CUENTA no puede acceder a rutas de administracion
 */
describe('roleGuard', () => {
  const fakeRoute = {} as ActivatedRouteSnapshot;
  const fakeState = {} as RouterStateSnapshot;

  let roleSignal: ReturnType<typeof signal<string | null>>;
  let routerMock: jest.Mocked<Pick<Router, 'createUrlTree'>>;

  beforeEach(() => {
    roleSignal = signal<string | null>(null);
    routerMock = {
      createUrlTree: jest.fn().mockReturnValue('url-tree-forbidden'),
    };

    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: { role: roleSignal } },
        { provide: Router, useValue: routerMock },
      ],
    });
  });

  it('permite acceso cuando el rol coincide con el requerido', () => {
    // GIVEN
    roleSignal.set('ADMINISTRADOR');

    // WHEN
    const result = TestBed.runInInjectionContext(() =>
      roleGuard('ADMINISTRADOR')(fakeRoute, fakeState)
    );

    // THEN
    expect(result).toBe(true);
  });

  it('redirige a /forbidden cuando el rol NO coincide', () => {
    // GIVEN
    roleSignal.set('EJECUTIVO_CUENTA');

    // WHEN
    TestBed.runInInjectionContext(() =>
      roleGuard('ADMINISTRADOR')(fakeRoute, fakeState)
    );

    // THEN
    expect(routerMock.createUrlTree).toHaveBeenCalledWith(['/forbidden']);
  });

  it('redirige a /forbidden cuando el usuario no tiene rol (null)', () => {
    // GIVEN
    roleSignal.set(null);

    // WHEN
    TestBed.runInInjectionContext(() =>
      roleGuard('EJECUTIVO_CUENTA')(fakeRoute, fakeState)
    );

    // THEN
    expect(routerMock.createUrlTree).toHaveBeenCalledWith(['/forbidden']);
  });
});
