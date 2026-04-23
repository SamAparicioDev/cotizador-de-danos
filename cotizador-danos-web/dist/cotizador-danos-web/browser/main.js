import {
  AuthService
} from "./chunk-O5Z3QOXB.js";
import {
  Component,
  Router,
  RouterOutlet,
  bootstrapApplication,
  catchError,
  inject,
  provideBrowserGlobalErrorListeners,
  provideHttpClient,
  provideRouter,
  setClassMetadata,
  signal,
  throwError,
  withInterceptors,
  ɵsetClassDebugInfo,
  ɵɵdefineComponent,
  ɵɵelement
} from "./chunk-YYAPBEUW.js";

// src/app/core/guards/auth.guard.ts
var authGuard = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.isAuthenticated ? true : router.createUrlTree(["/login"], { queryParams: { returnUrl: state.url } });
};

// src/app/core/guards/role.guard.ts
var roleGuard = (requiredRole) => () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.role() === requiredRole ? true : router.createUrlTree(["/forbidden"]);
};

// src/app/app.routes.ts
var routes = [
  { path: "", redirectTo: "login", pathMatch: "full" },
  {
    path: "login",
    loadComponent: () => import("./chunk-GAFAHQLI.js").then((m) => m.LoginPage)
  },
  {
    path: "forbidden",
    loadComponent: () => import("./chunk-X3KVKMYF.js").then((m) => m.ForbiddenPage)
  },
  {
    path: "cotizador",
    canActivate: [authGuard],
    loadComponent: () => import("./chunk-5DNNB53C.js").then((m) => m.CotizadorPage)
  },
  {
    path: "quotes/:folio/general-info",
    canActivate: [authGuard],
    loadComponent: () => import("./chunk-H7YKYK7L.js").then((m) => m.GeneralInfoPage)
  },
  {
    path: "quotes/:folio/locations",
    canActivate: [authGuard, roleGuard("EJECUTIVO_CUENTA")],
    loadComponent: () => import("./chunk-2PQNW2KL.js").then((m) => m.UbicacionesPageComponent)
  },
  { path: "**", redirectTo: "login" }
];

// src/app/core/interceptors/auth.interceptor.ts
var authInterceptor = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const token = auth.token();
  const authReq = token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;
  return next(authReq).pipe(catchError((err) => {
    if (err.status === 401) {
      auth.logout();
      router.navigate(["/login"], { queryParams: { returnUrl: router.url } });
    }
    return throwError(() => err);
  }));
};

// src/app/app.config.ts
var appConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor]))
  ]
};

// src/app/app.ts
var App = class _App {
  title = signal("cotizador-danos-web", ...ngDevMode ? [{ debugName: "title" }] : (
    /* istanbul ignore next */
    []
  ));
  static \u0275fac = function App_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _App)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _App, selectors: [["app-root"]], decls: 1, vars: 0, template: function App_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275element(0, "router-outlet");
    }
  }, dependencies: [RouterOutlet], encapsulation: 2 });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(App, [{
    type: Component,
    args: [{ selector: "app-root", imports: [RouterOutlet], template: "<router-outlet />\n" }]
  }], null, null);
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(App, { className: "App", filePath: "src/app/app.ts", lineNumber: 10 });
})();

// src/main.ts
bootstrapApplication(App, appConfig).catch((err) => console.error(err));
//# sourceMappingURL=main.js.map
