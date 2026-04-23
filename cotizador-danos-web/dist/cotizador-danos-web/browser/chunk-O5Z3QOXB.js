import {
  HttpClient,
  Injectable,
  Router,
  finalize,
  inject,
  map,
  setClassMetadata,
  signal,
  tap,
  ɵɵdefineInjectable
} from "./chunk-YYAPBEUW.js";

// src/app/core/auth/auth.service.ts
var AuthService = class _AuthService {
  http = inject(HttpClient);
  router = inject(Router);
  /** JWT en memoria. null = no autenticado. */
  token = signal(null, ...ngDevMode ? [{ debugName: "token" }] : (
    /* istanbul ignore next */
    []
  ));
  /** Rol del usuario autenticado. null = no autenticado. */
  role = signal(null, ...ngDevMode ? [{ debugName: "role" }] : (
    /* istanbul ignore next */
    []
  ));
  /** Indicador de carga durante el proceso de login. */
  loading = signal(false, ...ngDevMode ? [{ debugName: "loading" }] : (
    /* istanbul ignore next */
    []
  ));
  /** Computed: true si el usuario tiene token activo en memoria. */
  get isAuthenticated() {
    return this.token() !== null;
  }
  /**
   * Autentica al usuario contra el backend.
   * En exito: actualiza signals token y role, redirige segun rol.
   * En error: el observable lanza el error para que el componente lo maneje.
   */
  login(email, password) {
    this.loading.set(true);
    return this.http.post("/api/v1/auth/login", { email, password }).pipe(tap((res) => {
      this.token.set(res.token);
      this.role.set(res.role);
      const destination = res.role === "ADMINISTRADOR" ? "/admin" : "/cotizador";
      this.router.navigate([destination]);
    }), map(() => void 0), finalize(() => this.loading.set(false)));
  }
  /**
   * Cierra la sesion del usuario.
   * Limpia signals de memoria y redirige a /login.
   * Nota: el JWT sigue siendo valido hasta expirar (sistema stateless).
   */
  logout() {
    this.token.set(null);
    this.role.set(null);
    this.router.navigate(["/login"]);
  }
  static \u0275fac = function AuthService_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _AuthService)();
  };
  static \u0275prov = /* @__PURE__ */ \u0275\u0275defineInjectable({ token: _AuthService, factory: _AuthService.\u0275fac, providedIn: "root" });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(AuthService, [{
    type: Injectable,
    args: [{ providedIn: "root" }]
  }], null, null);
})();

export {
  AuthService
};
//# sourceMappingURL=chunk-O5Z3QOXB.js.map
