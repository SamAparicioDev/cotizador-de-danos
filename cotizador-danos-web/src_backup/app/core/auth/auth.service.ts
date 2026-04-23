import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, finalize, map, tap } from 'rxjs';

interface LoginResponse {
  token: string;
  role: string;
  expiresAt: string;
}

/**
 * Servicio de autenticacion. Gestiona el estado de sesion mediante Signals de Angular 19.
 * El token NUNCA se almacena en localStorage ni sessionStorage (RN-02).
 *
 * HU-01 (frontend): CRITERIO-1.1 — signals token/role actualizados tras login exitoso
 * HU-05: CRITERIO-5.1 — logout limpia signals y redirige a /login
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  /** JWT en memoria. null = no autenticado. */
  readonly token = signal<string | null>(null);

  /** Rol del usuario autenticado. null = no autenticado. */
  readonly role = signal<string | null>(null);

  /** Indicador de carga durante el proceso de login. */
  readonly loading = signal(false);

  /** Computed: true si el usuario tiene token activo en memoria. */
  get isAuthenticated(): boolean {
    return this.token() !== null;
  }

  /**
   * Autentica al usuario contra el backend.
   * En exito: actualiza signals token y role, redirige segun rol.
   * En error: el observable lanza el error para que el componente lo maneje.
   */
  login(email: string, password: string): Observable<void> {
    this.loading.set(true);

    return this.http
      .post<LoginResponse>('/api/v1/auth/login', { email, password })
      .pipe(
        tap((res) => {
          this.token.set(res.token);
          this.role.set(res.role);
          const destination = res.role === 'ADMINISTRADOR' ? '/admin' : '/cotizador';
          this.router.navigate([destination]);
        }),
        map(() => void 0),
        finalize(() => this.loading.set(false))
      );
  }

  /**
   * Cierra la sesion del usuario.
   * Limpia signals de memoria y redirige a /login.
   * Nota: el JWT sigue siendo valido hasta expirar (sistema stateless).
   */
  logout(): void {
    this.token.set(null);
    this.role.set(null);
    this.router.navigate(['/login']);
  }
}
