import {
  CotizacionHttpRepository,
  ShellComponent
} from "./chunk-GIDHZQU7.js";
import {
  CommonModule,
  Component,
  DatePipe,
  Injectable,
  Input,
  Router,
  Subject,
  debounceTime,
  distinctUntilChanged,
  inject,
  setClassMetadata,
  signal,
  ɵsetClassDebugInfo,
  ɵɵadvance,
  ɵɵattribute,
  ɵɵclassMap,
  ɵɵconditional,
  ɵɵconditionalCreate,
  ɵɵdefineComponent,
  ɵɵdefineInjectable,
  ɵɵelement,
  ɵɵelementEnd,
  ɵɵelementStart,
  ɵɵgetCurrentView,
  ɵɵlistener,
  ɵɵnextContext,
  ɵɵpipe,
  ɵɵpipeBind4,
  ɵɵprojection,
  ɵɵprojectionDef,
  ɵɵproperty,
  ɵɵrepeater,
  ɵɵrepeaterCreate,
  ɵɵresetView,
  ɵɵrestoreView,
  ɵɵtext,
  ɵɵtextInterpolate,
  ɵɵtextInterpolate1,
  ɵɵtextInterpolate2
} from "./chunk-YYAPBEUW.js";

// src/app/shared/ui/button/button.component.ts
var _c0 = ["ohs-btn", ""];
var _c1 = ["*"];
var ButtonComponent = class _ButtonComponent {
  variant = "secondary";
  size = "default";
  disabled = false;
  get hostClass() {
    const classes = ["btn", this.variant];
    if (this.size === "sm")
      classes.push("sm");
    if (this.size === "lg")
      classes.push("lg");
    return classes.join(" ");
  }
  static \u0275fac = function ButtonComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _ButtonComponent)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _ButtonComponent, selectors: [["button", "ohs-btn", ""], ["a", "ohs-btn", ""]], hostVars: 3, hostBindings: function ButtonComponent_HostBindings(rf, ctx) {
    if (rf & 2) {
      \u0275\u0275attribute("disabled", ctx.disabled || null);
      \u0275\u0275classMap(ctx.hostClass);
    }
  }, inputs: { variant: "variant", size: "size", disabled: "disabled" }, attrs: _c0, ngContentSelectors: _c1, decls: 1, vars: 0, template: function ButtonComponent_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275projectionDef();
      \u0275\u0275projection(0);
    }
  }, dependencies: [CommonModule], encapsulation: 2 });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(ButtonComponent, [{
    type: Component,
    args: [{
      selector: "button[ohs-btn], a[ohs-btn]",
      standalone: true,
      imports: [CommonModule],
      template: "<ng-content />",
      host: {
        "[class]": "hostClass",
        "[attr.disabled]": "disabled || null"
      }
    }]
  }], null, { variant: [{
    type: Input
  }], size: [{
    type: Input
  }], disabled: [{
    type: Input
  }] });
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(ButtonComponent, { className: "ButtonComponent", filePath: "src/app/shared/ui/button/button.component.ts", lineNumber: 17 });
})();

// src/app/application/cotizacion/crear-cotizacion.usecase.ts
var CrearCotizacionUseCase = class _CrearCotizacionUseCase {
  repo = inject(CotizacionHttpRepository);
  execute() {
    return this.repo.crear();
  }
  static \u0275fac = function CrearCotizacionUseCase_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _CrearCotizacionUseCase)();
  };
  static \u0275prov = /* @__PURE__ */ \u0275\u0275defineInjectable({ token: _CrearCotizacionUseCase, factory: _CrearCotizacionUseCase.\u0275fac, providedIn: "root" });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(CrearCotizacionUseCase, [{
    type: Injectable,
    args: [{ providedIn: "root" }]
  }], null, null);
})();

// src/app/application/cotizacion/listar-cotizaciones.usecase.ts
var ListarCotizacionesUseCase = class _ListarCotizacionesUseCase {
  repo = inject(CotizacionHttpRepository);
  execute(q, page = 0, size = 20) {
    return this.repo.listar(q, page, size);
  }
  static \u0275fac = function ListarCotizacionesUseCase_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _ListarCotizacionesUseCase)();
  };
  static \u0275prov = /* @__PURE__ */ \u0275\u0275defineInjectable({ token: _ListarCotizacionesUseCase, factory: _ListarCotizacionesUseCase.\u0275fac, providedIn: "root" });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(ListarCotizacionesUseCase, [{
    type: Injectable,
    args: [{ providedIn: "root" }]
  }], null, null);
})();

// src/app/ui/cotizador/pages/cotizador.page.ts
var _forTrack0 = ($index, $item) => $item.numeroFolio;
function CotizadorPage_Conditional_9_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "div", 6);
    \u0275\u0275text(1);
    \u0275\u0275elementEnd();
  }
  if (rf & 2) {
    const ctx_r0 = \u0275\u0275nextContext();
    \u0275\u0275advance();
    \u0275\u0275textInterpolate(ctx_r0.error());
  }
}
function CotizadorPage_Conditional_22_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "tr")(1, "td", 9);
    \u0275\u0275text(2, " Cargando\u2026 ");
    \u0275\u0275elementEnd()();
  }
}
function CotizadorPage_Conditional_23_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "tr")(1, "td", 9);
    \u0275\u0275text(2, " A\xFAn no has creado cotizaciones. Crea la primera para comenzar. ");
    \u0275\u0275elementEnd()();
  }
}
function CotizadorPage_Conditional_24_For_1_Template(rf, ctx) {
  if (rf & 1) {
    const _r2 = \u0275\u0275getCurrentView();
    \u0275\u0275elementStart(0, "tr")(1, "td", 10);
    \u0275\u0275text(2);
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(3, "td")(4, "span", 11);
    \u0275\u0275text(5);
    \u0275\u0275elementEnd()();
    \u0275\u0275elementStart(6, "td");
    \u0275\u0275text(7);
    \u0275\u0275pipe(8, "date");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(9, "td")(10, "button", 12);
    \u0275\u0275listener("click", function CotizadorPage_Conditional_24_For_1_Template_button_click_10_listener() {
      const row_r3 = \u0275\u0275restoreView(_r2).$implicit;
      const ctx_r0 = \u0275\u0275nextContext(2);
      return \u0275\u0275resetView(ctx_r0.onVerCotizacion(row_r3.numeroFolio));
    });
    \u0275\u0275text(11, " Ver ");
    \u0275\u0275elementEnd()()();
  }
  if (rf & 2) {
    const row_r3 = ctx.$implicit;
    const ctx_r0 = \u0275\u0275nextContext(2);
    \u0275\u0275advance(2);
    \u0275\u0275textInterpolate(row_r3.numeroFolio);
    \u0275\u0275advance(2);
    \u0275\u0275classMap(ctx_r0.badgeClass(row_r3.estadoCotizacion));
    \u0275\u0275advance();
    \u0275\u0275textInterpolate1(" ", row_r3.estadoCotizacion, " ");
    \u0275\u0275advance(2);
    \u0275\u0275textInterpolate(\u0275\u0275pipeBind4(8, 5, row_r3.createdAt, "dd MMM yyyy", "", "es"));
  }
}
function CotizadorPage_Conditional_24_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275repeaterCreate(0, CotizadorPage_Conditional_24_For_1_Template, 12, 10, "tr", null, _forTrack0);
  }
  if (rf & 2) {
    const ctx_r0 = \u0275\u0275nextContext();
    \u0275\u0275repeater(ctx_r0.cotizaciones());
  }
}
function CotizadorPage_Conditional_25_Template(rf, ctx) {
  if (rf & 1) {
    const _r4 = \u0275\u0275getCurrentView();
    \u0275\u0275elementStart(0, "div", 8)(1, "button", 13);
    \u0275\u0275listener("click", function CotizadorPage_Conditional_25_Template_button_click_1_listener() {
      \u0275\u0275restoreView(_r4);
      const ctx_r0 = \u0275\u0275nextContext();
      return \u0275\u0275resetView(ctx_r0.onPageChange(ctx_r0.page() - 1));
    });
    \u0275\u0275text(2, " Anterior ");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(3, "span", 14);
    \u0275\u0275text(4);
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(5, "button", 13);
    \u0275\u0275listener("click", function CotizadorPage_Conditional_25_Template_button_click_5_listener() {
      \u0275\u0275restoreView(_r4);
      const ctx_r0 = \u0275\u0275nextContext();
      return \u0275\u0275resetView(ctx_r0.onPageChange(ctx_r0.page() + 1));
    });
    \u0275\u0275text(6, " Siguiente ");
    \u0275\u0275elementEnd()();
  }
  if (rf & 2) {
    const ctx_r0 = \u0275\u0275nextContext();
    \u0275\u0275advance();
    \u0275\u0275property("disabled", ctx_r0.page() === 0);
    \u0275\u0275advance(3);
    \u0275\u0275textInterpolate2(" P\xE1gina ", ctx_r0.page() + 1, " de ", ctx_r0.totalPages(), " ");
    \u0275\u0275advance();
    \u0275\u0275property("disabled", ctx_r0.page() >= ctx_r0.totalPages() - 1);
  }
}
var CotizadorPage = class _CotizadorPage {
  router = inject(Router);
  crearUseCase = inject(CrearCotizacionUseCase);
  listarUseCase = inject(ListarCotizacionesUseCase);
  cotizaciones = signal([], ...ngDevMode ? [{ debugName: "cotizaciones" }] : (
    /* istanbul ignore next */
    []
  ));
  loading = signal(false, ...ngDevMode ? [{ debugName: "loading" }] : (
    /* istanbul ignore next */
    []
  ));
  error = signal(null, ...ngDevMode ? [{ debugName: "error" }] : (
    /* istanbul ignore next */
    []
  ));
  query = signal("", ...ngDevMode ? [{ debugName: "query" }] : (
    /* istanbul ignore next */
    []
  ));
  page = signal(0, ...ngDevMode ? [{ debugName: "page" }] : (
    /* istanbul ignore next */
    []
  ));
  totalPages = signal(0, ...ngDevMode ? [{ debugName: "totalPages" }] : (
    /* istanbul ignore next */
    []
  ));
  totalElements = signal(0, ...ngDevMode ? [{ debugName: "totalElements" }] : (
    /* istanbul ignore next */
    []
  ));
  searchSubject = new Subject();
  ngOnInit() {
    this.searchSubject.pipe(debounceTime(300), distinctUntilChanged()).subscribe((q) => {
      this.query.set(q);
      this.page.set(0);
      this.cargarCotizaciones();
    });
    this.cargarCotizaciones();
  }
  cargarCotizaciones() {
    this.loading.set(true);
    this.error.set(null);
    this.listarUseCase.execute(this.query() || void 0, this.page()).subscribe({
      next: (result) => {
        this.cotizaciones.set(result.content);
        this.totalPages.set(result.totalPages);
        this.totalElements.set(result.totalElements);
        this.loading.set(false);
      },
      error: () => {
        this.error.set("No se pudo cargar la lista de cotizaciones. Intenta de nuevo.");
        this.loading.set(false);
      }
    });
  }
  onBuscar(q) {
    this.searchSubject.next(q);
  }
  onNuevaCotizacion() {
    this.loading.set(true);
    this.crearUseCase.execute().subscribe({
      next: (cotizacion) => {
        this.loading.set(false);
        this.router.navigate(["/quotes", cotizacion.numeroFolio, "general-info"]);
      },
      error: () => {
        this.error.set("No se pudo crear la cotizaci\xF3n. Intenta de nuevo.");
        this.loading.set(false);
      }
    });
  }
  onPageChange(p) {
    this.page.set(p);
    this.cargarCotizaciones();
  }
  onVerCotizacion(folio) {
    this.router.navigate(["/quotes", folio, "general-info"]);
  }
  badgeClass(estado) {
    const map = {
      BORRADOR: "badge--neutral",
      EN_PROCESO: "badge--warning",
      CALCULADA: "badge--success"
    };
    return map[estado];
  }
  static \u0275fac = function CotizadorPage_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _CotizadorPage)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _CotizadorPage, selectors: [["app-cotizador-page"]], decls: 26, vars: 4, consts: [["crumb", "Cotizaciones"], [1, "page-content"], [1, "flex", "items-center", "justify-between", "mb-4"], ["ohs-btn", "", "variant", "primary", 3, "click", "disabled"], [1, "field", "mb-4", 2, "max-width", "320px"], ["type", "text", "placeholder", "Buscar por folio\u2026", 1, "field-input", 3, "input"], [1, "alert", "alert-error"], [1, "table-wrapper"], [1, "flex", "gap-2", "mt-4"], ["colspan", "4", 2, "text-align", "center", "padding", "24px", "color", "var(--ohs-fg-muted)"], [1, "mono"], [1, "badge"], ["ohs-btn", "", "variant", "ghost", "size", "sm", 3, "click"], ["ohs-btn", "", "variant", "secondary", "size", "sm", 3, "click", "disabled"], [2, "align-self", "center", "font-size", "12px", "color", "var(--ohs-fg-muted)"]], template: function CotizadorPage_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275elementStart(0, "ohs-shell", 0)(1, "div", 1)(2, "div", 2)(3, "h1");
      \u0275\u0275text(4, "Cotizaciones");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(5, "button", 3);
      \u0275\u0275listener("click", function CotizadorPage_Template_button_click_5_listener() {
        return ctx.onNuevaCotizacion();
      });
      \u0275\u0275text(6, " Nueva cotizaci\xF3n ");
      \u0275\u0275elementEnd()();
      \u0275\u0275elementStart(7, "div", 4)(8, "input", 5);
      \u0275\u0275listener("input", function CotizadorPage_Template_input_input_8_listener($event) {
        return ctx.onBuscar($event.target.value);
      });
      \u0275\u0275elementEnd()();
      \u0275\u0275conditionalCreate(9, CotizadorPage_Conditional_9_Template, 2, 1, "div", 6);
      \u0275\u0275elementStart(10, "div", 7)(11, "table")(12, "thead")(13, "tr")(14, "th");
      \u0275\u0275text(15, "Folio");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(16, "th");
      \u0275\u0275text(17, "Estado");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(18, "th");
      \u0275\u0275text(19, "Fecha creaci\xF3n");
      \u0275\u0275elementEnd();
      \u0275\u0275element(20, "th");
      \u0275\u0275elementEnd()();
      \u0275\u0275elementStart(21, "tbody");
      \u0275\u0275conditionalCreate(22, CotizadorPage_Conditional_22_Template, 3, 0, "tr")(23, CotizadorPage_Conditional_23_Template, 3, 0, "tr")(24, CotizadorPage_Conditional_24_Template, 2, 0);
      \u0275\u0275elementEnd()()();
      \u0275\u0275conditionalCreate(25, CotizadorPage_Conditional_25_Template, 7, 4, "div", 8);
      \u0275\u0275elementEnd()();
    }
    if (rf & 2) {
      \u0275\u0275advance(5);
      \u0275\u0275property("disabled", ctx.loading());
      \u0275\u0275advance(4);
      \u0275\u0275conditional(ctx.error() ? 9 : -1);
      \u0275\u0275advance(13);
      \u0275\u0275conditional(ctx.loading() ? 22 : ctx.cotizaciones().length === 0 ? 23 : 24);
      \u0275\u0275advance(3);
      \u0275\u0275conditional(ctx.totalPages() > 1 ? 25 : -1);
    }
  }, dependencies: [ShellComponent, ButtonComponent, DatePipe], encapsulation: 2 });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(CotizadorPage, [{
    type: Component,
    args: [{ selector: "app-cotizador-page", standalone: true, imports: [ShellComponent, ButtonComponent, DatePipe], template: `<ohs-shell crumb="Cotizaciones">
  <div class="page-content">
    <div class="flex items-center justify-between mb-4">
      <h1>Cotizaciones</h1>
      <button ohs-btn variant="primary" (click)="onNuevaCotizacion()" [disabled]="loading()">
        Nueva cotizaci\xF3n
      </button>
    </div>

    <!-- B\xFAsqueda -->
    <div class="field mb-4" style="max-width:320px">
      <input
        class="field-input"
        type="text"
        placeholder="Buscar por folio\u2026"
        (input)="onBuscar($any($event.target).value)"
      />
    </div>

    @if (error()) {
      <div class="alert alert-error">{{ error() }}</div>
    }

    <!-- Tabla -->
    <div class="table-wrapper">
      <table>
        <thead>
          <tr>
            <th>Folio</th>
            <th>Estado</th>
            <th>Fecha creaci\xF3n</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          @if (loading()) {
            <tr>
              <td colspan="4" style="text-align:center;padding:24px;color:var(--ohs-fg-muted)">
                Cargando\u2026
              </td>
            </tr>
          } @else if (cotizaciones().length === 0) {
            <tr>
              <td colspan="4" style="text-align:center;padding:24px;color:var(--ohs-fg-muted)">
                A\xFAn no has creado cotizaciones. Crea la primera para comenzar.
              </td>
            </tr>
          } @else {
            @for (row of cotizaciones(); track row.numeroFolio) {
              <tr>
                <td class="mono">{{ row.numeroFolio }}</td>
                <td>
                  <span class="badge" [class]="badgeClass(row.estadoCotizacion)">
                    {{ row.estadoCotizacion }}
                  </span>
                </td>
                <td>{{ row.createdAt | date:'dd MMM yyyy':'':'es' }}</td>
                <td>
                  <button ohs-btn variant="ghost" size="sm" (click)="onVerCotizacion(row.numeroFolio)">
                    Ver
                  </button>
                </td>
              </tr>
            }
          }
        </tbody>
      </table>
    </div>

    <!-- Paginaci\xF3n simple -->
    @if (totalPages() > 1) {
      <div class="flex gap-2 mt-4">
        <button
          ohs-btn
          variant="secondary"
          size="sm"
          [disabled]="page() === 0"
          (click)="onPageChange(page() - 1)"
        >
          Anterior
        </button>
        <span style="align-self:center;font-size:12px;color:var(--ohs-fg-muted)">
          P\xE1gina {{ page() + 1 }} de {{ totalPages() }}
        </span>
        <button
          ohs-btn
          variant="secondary"
          size="sm"
          [disabled]="page() >= totalPages() - 1"
          (click)="onPageChange(page() + 1)"
        >
          Siguiente
        </button>
      </div>
    }
  </div>
</ohs-shell>
` }]
  }], null, null);
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(CotizadorPage, { className: "CotizadorPage", filePath: "src/app/ui/cotizador/pages/cotizador.page.ts", lineNumber: 18 });
})();
export {
  CotizadorPage
};
//# sourceMappingURL=chunk-5DNNB53C.js.map
