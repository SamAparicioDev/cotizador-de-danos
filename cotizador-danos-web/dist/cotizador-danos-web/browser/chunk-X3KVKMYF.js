import {
  Component,
  RouterLink,
  setClassMetadata,
  ɵsetClassDebugInfo,
  ɵɵdefineComponent,
  ɵɵelementEnd,
  ɵɵelementStart,
  ɵɵtext
} from "./chunk-YYAPBEUW.js";

// src/app/ui/auth/pages/forbidden.page.ts
var ForbiddenPage = class _ForbiddenPage {
  static \u0275fac = function ForbiddenPage_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _ForbiddenPage)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _ForbiddenPage, selectors: [["app-forbidden-page"]], decls: 10, vars: 0, consts: [[1, "error-container"], [1, "error-card"], [1, "badge", "badge--warning"], [1, "error-title"], [1, "error-message"], ["routerLink", "/", "ohs-btn", "", "variant", "secondary"]], template: function ForbiddenPage_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275elementStart(0, "main", 0)(1, "div", 1)(2, "span", 2);
      \u0275\u0275text(3, "403");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(4, "h1", 3);
      \u0275\u0275text(5, "Acceso denegado");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(6, "p", 4);
      \u0275\u0275text(7, " No tiene permisos para acceder a esta seccion. Contacte al administrador si cree que esto es un error. ");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(8, "a", 5);
      \u0275\u0275text(9, "Volver al inicio");
      \u0275\u0275elementEnd()()();
    }
  }, dependencies: [RouterLink], encapsulation: 2 });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(ForbiddenPage, [{
    type: Component,
    args: [{
      selector: "app-forbidden-page",
      standalone: true,
      imports: [RouterLink],
      template: `
    <main class="error-container">
      <div class="error-card">
        <span class="badge badge--warning">403</span>
        <h1 class="error-title">Acceso denegado</h1>
        <p class="error-message">
          No tiene permisos para acceder a esta seccion.
          Contacte al administrador si cree que esto es un error.
        </p>
        <a routerLink="/" ohs-btn variant="secondary">Volver al inicio</a>
      </div>
    </main>
  `
    }]
  }], null, null);
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(ForbiddenPage, { className: "ForbiddenPage", filePath: "src/app/ui/auth/pages/forbidden.page.ts", lineNumber: 29 });
})();
export {
  ForbiddenPage
};
//# sourceMappingURL=chunk-X3KVKMYF.js.map
