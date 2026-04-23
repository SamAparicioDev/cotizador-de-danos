import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';

/**
 * Tests unitarios para AuthService.
 * HU-01 (frontend): CRITERIO-4.1 — signals actualizados tras login exitoso
 * HU-05: CRITERIO-5.1 — logout limpia signals y redirige a /login
 */
describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;
  let routerSpy: jest.Mocked<Router>;

  beforeEach(() => {
    routerSpy = { navigate: jest.fn() } as unknown as jest.Mocked<Router>;

    TestBed.configureTestingModule({
      providers: [
        AuthService,
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: Router, useValue: routerSpy },
      ],
    });

    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  // -------------------------------------------------------------------------
  // CRITERIO-4.1: login exitoso → signals token y role actualizados
  // -------------------------------------------------------------------------

  it('login exitoso: actualiza signals token y role, redirige a /cotizador para EJECUTIVO_CUENTA', (done) => {
    // GIVEN
    const loginResponse = {
      token: 'jwt-token-ejecutivo',
      role: 'EJECUTIVO_CUENTA',
      expiresAt: new Date(Date.now() + 8 * 3600 * 1000).toISOString(),
    };

    // WHEN
    service.login('ejecutivo@ohs.com', 'password123').subscribe({
      complete: () => {
        // THEN
        expect(service.token()).toBe('jwt-token-ejecutivo');
        expect(service.role()).toBe('EJECUTIVO_CUENTA');
        expect(service.email()).toBe('ejecutivo@ohs.com');
        expect(service.isAuthenticated).toBe(true);
        expect(routerSpy.navigate).toHaveBeenCalledWith(['/cotizador']);
        done();
      },
    });

    const req = httpMock.expectOne('/api/v1/auth/login');
    expect(req.request.method).toBe('POST');
    req.flush(loginResponse);
  });

  it('login exitoso: ADMINISTRADOR también es redirigido a /cotizador (dashboard único)', (done) => {
    // GIVEN
    const loginResponse = {
      token: 'jwt-token-admin',
      role: 'ADMINISTRADOR',
      expiresAt: new Date(Date.now() + 8 * 3600 * 1000).toISOString(),
    };

    // WHEN
    service.login('admin@ohs.com', 'adminpass').subscribe({
      complete: () => {
        // THEN
        expect(service.role()).toBe('ADMINISTRADOR');
        expect(service.email()).toBe('admin@ohs.com');
        expect(routerSpy.navigate).toHaveBeenCalledWith(['/cotizador']);
        done();
      },
    });

    const req = httpMock.expectOne('/api/v1/auth/login');
    req.flush(loginResponse);
  });

  it('login fallido: signal loading vuelve a false aunque haya error HTTP', (done) => {
    // GIVEN
    expect(service.loading()).toBe(false);

    // WHEN
    service.login('mal@ohs.com', 'wrongpass').subscribe({
      error: () => {
        // THEN
        expect(service.loading()).toBe(false);
        done();
      },
    });

    const req = httpMock.expectOne('/api/v1/auth/login');
    req.flush({ detail: 'Credenciales invalidas' }, { status: 401, statusText: 'Unauthorized' });
  });

  // -------------------------------------------------------------------------
  // CRITERIO-5.1: logout limpia signals y redirige a /login
  // -------------------------------------------------------------------------

  it('logout: limpia token y role, redirige a /login', () => {
    // GIVEN — simular sesion activa
    service.login('ejecutivo@ohs.com', 'password').subscribe();
    const req = httpMock.expectOne('/api/v1/auth/login');
    req.flush({ token: 'jwt', role: 'EJECUTIVO_CUENTA', expiresAt: '' });

    // WHEN
    service.logout();

    // THEN
    expect(service.token()).toBeNull();
    expect(service.role()).toBeNull();
    expect(service.email()).toBeNull();
    expect(service.isAuthenticated).toBe(false);
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/login']);
  });
});
