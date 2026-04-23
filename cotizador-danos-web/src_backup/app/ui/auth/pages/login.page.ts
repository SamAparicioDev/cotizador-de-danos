import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';

/**
 * Pagina de login del sistema.
 * Muestra formulario de email y contrasena. En exito el AuthService redirige segun rol.
 *
 * CRITERIO-4.1: login exitoso → signals actualizados (via AuthService)
 * CRITERIO-1.2 (frontend): muestra mensaje de error con credenciales incorrectas
 */
@Component({
  selector: 'app-login-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './login.page.html',
})
export class LoginPage {
  private auth = inject(AuthService);
  private fb = inject(FormBuilder);

  form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  readonly errorMessage = signal<string | null>(null);
  readonly loading = this.auth.loading;

  onSubmit(): void {
    if (this.form.invalid) return;

    this.errorMessage.set(null);
    const { email, password } = this.form.getRawValue();

    this.auth.login(email, password).subscribe({
      error: (err: HttpErrorResponse) => {
        if (err.status === 401) {
          this.errorMessage.set('Credenciales invalidas. Verifique su email y contrasena.');
        } else if (err.status === 403) {
          this.errorMessage.set('Usuario inactivo. Contacte al administrador.');
        } else {
          this.errorMessage.set('Error inesperado. Intente nuevamente.');
        }
      },
    });
  }
}
