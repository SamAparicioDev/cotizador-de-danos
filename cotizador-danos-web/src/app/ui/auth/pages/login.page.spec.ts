import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { LoginPage } from './login.page';
import { HttpErrorResponse } from '@angular/common/http';

/**
 * Tests de integracion para LoginPage.
 * CRITERIO-4.1 (frontend): login exitoso → llamada a auth.login con email y password
 * CRITERIO-1.2 (frontend): muestra mensaje de error con credenciales incorrectas
 */
describe('LoginPage', () => {
  let component: LoginPage;
  let fixture: ComponentFixture<LoginPage>;
  let authServiceMock: jest.Mocked<Pick<AuthService, 'login' | 'loading'>>;

  beforeEach(async () => {
    authServiceMock = {
      login: jest.fn(),
      loading: signal(false),
    } as unknown as jest.Mocked<Pick<AuthService, 'login' | 'loading'>>;

    await TestBed.configureTestingModule({
      imports: [LoginPage, ReactiveFormsModule],
      providers: [
        { provide: AuthService, useValue: authServiceMock },
        { provide: Router, useValue: { navigate: jest.fn() } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(LoginPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  // -------------------------------------------------------------------------
  // Renderizado inicial
  // -------------------------------------------------------------------------

  it('debe renderizar el formulario de login', () => {
    // THEN
    const emailInput = fixture.nativeElement.querySelector('[data-testid="input-email"]');
    const passwordInput = fixture.nativeElement.querySelector('[data-testid="input-password"]');
    const submitBtn = fixture.nativeElement.querySelector('[data-testid="btn-login"]');

    expect(emailInput).toBeTruthy();
    expect(passwordInput).toBeTruthy();
    expect(submitBtn).toBeTruthy();
  });

  // -------------------------------------------------------------------------
  // CRITERIO-4.1: onSubmit llama auth.login con las credenciales del formulario
  // -------------------------------------------------------------------------

  it('onSubmit: llama auth.login con email y password del formulario', () => {
    // GIVEN
    authServiceMock.login.mockReturnValue(of(void 0));

    component.form.setValue({ email: 'ejecutivo@ohs.com', password: 'Password123!' });

    // WHEN
    component.onSubmit();

    // THEN
    expect(authServiceMock.login).toHaveBeenCalledWith('ejecutivo@ohs.com', 'Password123!');
  });

  it('onSubmit: no llama auth.login si el formulario es invalido', () => {
    // GIVEN — formulario vacio (invalido)
    component.form.setValue({ email: '', password: '' });

    // WHEN
    component.onSubmit();

    // THEN
    expect(authServiceMock.login).not.toHaveBeenCalled();
  });

  // -------------------------------------------------------------------------
  // CRITERIO-1.2 (frontend): muestra error con credenciales incorrectas (401)
  // -------------------------------------------------------------------------

  it('muestra mensaje de error cuando el login retorna 401', () => {
    // GIVEN
    const error401 = new HttpErrorResponse({ status: 401, statusText: 'Unauthorized' });
    authServiceMock.login.mockReturnValue(throwError(() => error401));
    component.form.setValue({ email: 'ejecutivo@ohs.com', password: 'wrong' });

    // WHEN
    component.onSubmit();
    fixture.detectChanges();

    // THEN
    const errorEl = fixture.nativeElement.querySelector('[data-testid="login-error"]');
    expect(errorEl).toBeTruthy();
    expect(errorEl.textContent).toContain('Credenciales invalidas');
  });

  it('muestra mensaje de usuario inactivo cuando el login retorna 403', () => {
    // GIVEN
    const error403 = new HttpErrorResponse({ status: 403, statusText: 'Forbidden' });
    authServiceMock.login.mockReturnValue(throwError(() => error403));
    component.form.setValue({ email: 'inactivo@ohs.com', password: 'pass' });

    // WHEN
    component.onSubmit();
    fixture.detectChanges();

    // THEN
    const errorEl = fixture.nativeElement.querySelector('[data-testid="login-error"]');
    expect(errorEl?.textContent).toContain('inactivo');
  });
});
