import { signal } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../auth/auth.service';
import { authInterceptor } from './auth.interceptor';

/**
 * Tests para authInterceptor.
 * CRITERIO-4.2: authInterceptor inyecta header Authorization: Bearer <token>
 * CRITERIO-1.4 (frontend): token expirado (401) → SPA llama logout y redirige a /login
 */
describe('authInterceptor', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;
  let tokenSignal: ReturnType<typeof signal<string | null>>;
  let authServiceMock: Partial<AuthService>;
  let routerMock: jest.Mocked<Pick<Router, 'navigate' | 'url'>>;

  beforeEach(() => {
    tokenSignal = signal<string | null>(null);
    routerMock = {
      navigate: jest.fn(),
      url: '/cotizador',
    } as unknown as jest.Mocked<Pick<Router, 'navigate' | 'url'>>;

    authServiceMock = {
      token: tokenSignal,
      logout: jest.fn(),
    };

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: authServiceMock },
        { provide: Router, useValue: routerMock },
      ],
    });

    httpClient = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  // -------------------------------------------------------------------------
  // CRITERIO-4.2: inyecta Bearer header cuando hay token
  // -------------------------------------------------------------------------

  it('anade header Authorization: Bearer cuando existe token en signal', () => {
    // GIVEN
    tokenSignal.set('mi-jwt-token');

    // WHEN
    httpClient.get('/api/v1/cotizaciones').subscribe();

    // THEN
    const req = httpMock.expectOne('/api/v1/cotizaciones');
    expect(req.request.headers.get('Authorization')).toBe('Bearer mi-jwt-token');
    req.flush([]);
  });

  it('NO anade header Authorization cuando el token es null', () => {
    // GIVEN
    tokenSignal.set(null);

    // WHEN
    httpClient.get('/api/v1/cotizaciones').subscribe({ error: () => {} });

    // THEN
    const req = httpMock.expectOne('/api/v1/cotizaciones');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush([]);
  });

  // -------------------------------------------------------------------------
  // CRITERIO-1.4 (frontend): respuesta 401 dispara logout y redirige a /login
  // -------------------------------------------------------------------------

  it('respuesta 401: llama logout y redirige a /login con returnUrl', () => {
    // GIVEN
    tokenSignal.set('token-expirado');

    // WHEN
    httpClient.get('/api/v1/cotizaciones').subscribe({ error: () => {} });

    const req = httpMock.expectOne('/api/v1/cotizaciones');
    req.flush(
      { detail: 'Token expirado' },
      { status: 401, statusText: 'Unauthorized' }
    );

    // THEN
    expect(authServiceMock.logout).toHaveBeenCalled();
    expect(routerMock.navigate).toHaveBeenCalledWith(
      ['/login'],
      { queryParams: { returnUrl: '/cotizador' } }
    );
  });
});
