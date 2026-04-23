import {
  AuthService
} from "./chunk-O5Z3QOXB.js";
import {
  DefaultValueAccessor,
  FormBuilder,
  FormControlName,
  FormGroupDirective,
  NgControlStatus,
  NgControlStatusGroup,
  ReactiveFormsModule,
  Validators,
  ɵNgNoValidate
} from "./chunk-GOKBZ4IQ.js";
import {
  CommonModule,
  Component,
  inject,
  setClassMetadata,
  signal,
  ɵsetClassDebugInfo,
  ɵɵadvance,
  ɵɵclassProp,
  ɵɵconditional,
  ɵɵconditionalCreate,
  ɵɵdefineComponent,
  ɵɵelement,
  ɵɵelementEnd,
  ɵɵelementStart,
  ɵɵlistener,
  ɵɵnextContext,
  ɵɵproperty,
  ɵɵtext,
  ɵɵtextInterpolate1
} from "./chunk-YYAPBEUW.js";

// src/app/ui/auth/pages/login.page.ts
function LoginPage_Conditional_6_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "div", 5);
    \u0275\u0275text(1);
    \u0275\u0275elementEnd();
  }
  if (rf & 2) {
    const ctx_r0 = \u0275\u0275nextContext();
    \u0275\u0275advance();
    \u0275\u0275textInterpolate1(" ", ctx_r0.errorMessage(), " ");
  }
}
function LoginPage_Conditional_11_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "span", 9);
    \u0275\u0275text(1, "El email es obligatorio");
    \u0275\u0275elementEnd();
  }
}
function LoginPage_Conditional_12_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "span", 9);
    \u0275\u0275text(1, "Ingrese un email valido");
    \u0275\u0275elementEnd();
  }
}
function LoginPage_Conditional_17_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "span", 9);
    \u0275\u0275text(1, "La contrasena es obligatoria");
    \u0275\u0275elementEnd();
  }
}
function LoginPage_Conditional_19_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275text(0, " Verificando... ");
  }
}
function LoginPage_Conditional_20_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275text(0, " Ingresar ");
  }
}
var LoginPage = class _LoginPage {
  auth = inject(AuthService);
  fb = inject(FormBuilder);
  form = this.fb.nonNullable.group({
    email: ["", [Validators.required, Validators.email]],
    password: ["", Validators.required]
  });
  errorMessage = signal(null, ...ngDevMode ? [{ debugName: "errorMessage" }] : (
    /* istanbul ignore next */
    []
  ));
  loading = this.auth.loading;
  onSubmit() {
    if (this.form.invalid)
      return;
    this.errorMessage.set(null);
    const { email, password } = this.form.getRawValue();
    this.auth.login(email, password).subscribe({
      error: (err) => {
        if (err.status === 401) {
          this.errorMessage.set("Credenciales invalidas. Verifique su email y contrasena.");
        } else if (err.status === 403) {
          this.errorMessage.set("Usuario inactivo. Contacte al administrador.");
        } else {
          this.errorMessage.set("Error inesperado. Intente nuevamente.");
        }
      }
    });
  }
  static \u0275fac = function LoginPage_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _LoginPage)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _LoginPage, selectors: [["app-login-page"]], decls: 21, vars: 11, consts: [[1, "login-container"], [1, "login-card"], ["src", "/assets/logo.svg", "alt", "OHS Logo", 1, "login-logo"], [1, "login-title"], ["novalidate", "", 3, "ngSubmit", "formGroup"], ["role", "alert", "data-testid", "login-error", 1, "alert", "alert-error"], [1, "field"], ["for", "email", 1, "field-label"], ["id", "email", "type", "email", "formControlName", "email", "autocomplete", "email", "data-testid", "input-email", 1, "field-input"], [1, "field-error"], ["for", "password", 1, "field-label"], ["id", "password", "type", "password", "formControlName", "password", "autocomplete", "current-password", "data-testid", "input-password", 1, "field-input"], ["type", "submit", "ohs-btn", "", "variant", "primary", "data-testid", "btn-login", 3, "disabled"]], template: function LoginPage_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275elementStart(0, "main", 0)(1, "div", 1);
      \u0275\u0275element(2, "img", 2);
      \u0275\u0275elementStart(3, "h1", 3);
      \u0275\u0275text(4, "Iniciar sesion");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(5, "form", 4);
      \u0275\u0275listener("ngSubmit", function LoginPage_Template_form_ngSubmit_5_listener() {
        return ctx.onSubmit();
      });
      \u0275\u0275conditionalCreate(6, LoginPage_Conditional_6_Template, 2, 1, "div", 5);
      \u0275\u0275elementStart(7, "div", 6)(8, "label", 7);
      \u0275\u0275text(9, "Correo electronico");
      \u0275\u0275elementEnd();
      \u0275\u0275element(10, "input", 8);
      \u0275\u0275conditionalCreate(11, LoginPage_Conditional_11_Template, 2, 0, "span", 9);
      \u0275\u0275conditionalCreate(12, LoginPage_Conditional_12_Template, 2, 0, "span", 9);
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(13, "div", 6)(14, "label", 10);
      \u0275\u0275text(15, "Contrasena");
      \u0275\u0275elementEnd();
      \u0275\u0275element(16, "input", 11);
      \u0275\u0275conditionalCreate(17, LoginPage_Conditional_17_Template, 2, 0, "span", 9);
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(18, "button", 12);
      \u0275\u0275conditionalCreate(19, LoginPage_Conditional_19_Template, 1, 0)(20, LoginPage_Conditional_20_Template, 1, 0);
      \u0275\u0275elementEnd()()()();
    }
    if (rf & 2) {
      let tmp_2_0;
      let tmp_3_0;
      let tmp_4_0;
      let tmp_5_0;
      let tmp_6_0;
      \u0275\u0275advance(5);
      \u0275\u0275property("formGroup", ctx.form);
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.errorMessage() ? 6 : -1);
      \u0275\u0275advance(4);
      \u0275\u0275classProp("field-input--error", ((tmp_2_0 = ctx.form.get("email")) == null ? null : tmp_2_0.invalid) && ((tmp_2_0 = ctx.form.get("email")) == null ? null : tmp_2_0.touched));
      \u0275\u0275advance();
      \u0275\u0275conditional(((tmp_3_0 = ctx.form.get("email")) == null ? null : tmp_3_0.hasError("required")) && ((tmp_3_0 = ctx.form.get("email")) == null ? null : tmp_3_0.touched) ? 11 : -1);
      \u0275\u0275advance();
      \u0275\u0275conditional(((tmp_4_0 = ctx.form.get("email")) == null ? null : tmp_4_0.hasError("email")) && ((tmp_4_0 = ctx.form.get("email")) == null ? null : tmp_4_0.touched) ? 12 : -1);
      \u0275\u0275advance(4);
      \u0275\u0275classProp("field-input--error", ((tmp_5_0 = ctx.form.get("password")) == null ? null : tmp_5_0.invalid) && ((tmp_5_0 = ctx.form.get("password")) == null ? null : tmp_5_0.touched));
      \u0275\u0275advance();
      \u0275\u0275conditional(((tmp_6_0 = ctx.form.get("password")) == null ? null : tmp_6_0.hasError("required")) && ((tmp_6_0 = ctx.form.get("password")) == null ? null : tmp_6_0.touched) ? 17 : -1);
      \u0275\u0275advance();
      \u0275\u0275property("disabled", ctx.form.invalid || ctx.loading());
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.loading() ? 19 : 20);
    }
  }, dependencies: [CommonModule, ReactiveFormsModule, \u0275NgNoValidate, DefaultValueAccessor, NgControlStatus, NgControlStatusGroup, FormGroupDirective, FormControlName], encapsulation: 2 });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(LoginPage, [{
    type: Component,
    args: [{ selector: "app-login-page", standalone: true, imports: [CommonModule, ReactiveFormsModule], template: `<main class="login-container">
  <div class="login-card">
    <img src="/assets/logo.svg" alt="OHS Logo" class="login-logo" />
    <h1 class="login-title">Iniciar sesion</h1>

    <form [formGroup]="form" (ngSubmit)="onSubmit()" novalidate>

      @if (errorMessage()) {
        <div class="alert alert-error" role="alert" data-testid="login-error">
          {{ errorMessage() }}
        </div>
      }

      <div class="field">
        <label for="email" class="field-label">Correo electronico</label>
        <input
          id="email"
          type="email"
          formControlName="email"
          class="field-input"
          autocomplete="email"
          data-testid="input-email"
          [class.field-input--error]="form.get('email')?.invalid && form.get('email')?.touched"
        />
        @if (form.get('email')?.hasError('required') && form.get('email')?.touched) {
          <span class="field-error">El email es obligatorio</span>
        }
        @if (form.get('email')?.hasError('email') && form.get('email')?.touched) {
          <span class="field-error">Ingrese un email valido</span>
        }
      </div>

      <div class="field">
        <label for="password" class="field-label">Contrasena</label>
        <input
          id="password"
          type="password"
          formControlName="password"
          class="field-input"
          autocomplete="current-password"
          data-testid="input-password"
          [class.field-input--error]="form.get('password')?.invalid && form.get('password')?.touched"
        />
        @if (form.get('password')?.hasError('required') && form.get('password')?.touched) {
          <span class="field-error">La contrasena es obligatoria</span>
        }
      </div>

      <button
        type="submit"
        ohs-btn
        variant="primary"
        [disabled]="form.invalid || loading()"
        data-testid="btn-login"
      >
        @if (loading()) {
          Verificando...
        } @else {
          Ingresar
        }
      </button>

    </form>
  </div>
</main>
` }]
  }], null, null);
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(LoginPage, { className: "LoginPage", filePath: "src/app/ui/auth/pages/login.page.ts", lineNumber: 20 });
})();
export {
  LoginPage
};
//# sourceMappingURL=chunk-GAFAHQLI.js.map
