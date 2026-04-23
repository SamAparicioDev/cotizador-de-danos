import {
  DefaultValueAccessor,
  FormsModule,
  MaxLengthValidator,
  NgControlStatus,
  NgControlStatusGroup,
  NgForm,
  NgModel,
  RequiredValidator,
  ɵNgNoValidate
} from "./chunk-GOKBZ4IQ.js";
import {
  ActivatedRoute,
  Component,
  DestroyRef,
  Directive,
  EventEmitter,
  HostListener,
  HttpClient,
  HttpParams,
  Injectable,
  Input,
  NgClass,
  Output,
  Router,
  __spreadProps,
  __spreadValues,
  catchError,
  computed,
  inject,
  map,
  setClassMetadata,
  signal,
  throwError,
  ɵsetClassDebugInfo,
  ɵɵNgOnChangesFeature,
  ɵɵadvance,
  ɵɵconditional,
  ɵɵconditionalCreate,
  ɵɵdefineComponent,
  ɵɵdefineDirective,
  ɵɵdefineInjectable,
  ɵɵdomElementEnd,
  ɵɵdomElementStart,
  ɵɵelement,
  ɵɵelementEnd,
  ɵɵelementStart,
  ɵɵgetCurrentView,
  ɵɵlistener,
  ɵɵnextContext,
  ɵɵproperty,
  ɵɵpureFunction2,
  ɵɵrepeater,
  ɵɵrepeaterCreate,
  ɵɵresetView,
  ɵɵrestoreView,
  ɵɵtext,
  ɵɵtextInterpolate,
  ɵɵtextInterpolate1,
  ɵɵtextInterpolate2,
  ɵɵtwoWayBindingSet,
  ɵɵtwoWayListener,
  ɵɵtwoWayProperty
} from "./chunk-YYAPBEUW.js";

// src/app/infrastructure/quotes/http/ubicacion-http.repository.ts
var UbicacionHttpRepository = class _UbicacionHttpRepository {
  http = inject(HttpClient);
  baseUrl = `/api/v1/cotizaciones`;
  agregar(folio, command) {
    return this.http.post(`${this.baseUrl}/${folio}/ubicaciones`, command).pipe(map((res) => res.ubicaciones ?? []), catchError(this.handleError));
  }
  actualizar(folio, ubicacionId, command) {
    return this.http.patch(`${this.baseUrl}/${folio}/ubicaciones/${ubicacionId}`, command).pipe(map((res) => res.ubicaciones ?? []), catchError((err) => {
      if (err.status === 409) {
        return throwError(() => ({ type: "CONFLICT", message: err.error?.detail ?? "Conflicto de version" }));
      }
      return this.handleError(err);
    }));
  }
  eliminar(folio, ubicacionId, version) {
    let params = new HttpParams();
    if (version !== void 0) {
      params = params.set("version", version.toString());
    }
    return this.http.delete(`${this.baseUrl}/${folio}/ubicaciones/${ubicacionId}`, { params, responseType: "text" }).pipe(map(() => void 0), catchError(this.handleError));
  }
  listar(folio) {
    return this.http.get(`${this.baseUrl}/${folio}/ubicaciones`).pipe(map((res) => ({ ubicaciones: res.ubicaciones ?? [], version: res.version ?? 1 })), catchError(this.handleError));
  }
  handleError(err) {
    return throwError(() => err.error ?? err);
  }
  static \u0275fac = function UbicacionHttpRepository_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _UbicacionHttpRepository)();
  };
  static \u0275prov = /* @__PURE__ */ \u0275\u0275defineInjectable({ token: _UbicacionHttpRepository, factory: _UbicacionHttpRepository.\u0275fac, providedIn: "root" });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(UbicacionHttpRepository, [{
    type: Injectable,
    args: [{ providedIn: "root" }]
  }], null, null);
})();

// src/app/application/quotes/gestionar-ubicaciones.usecase.ts
var GestionarUbicacionesUseCase = class _GestionarUbicacionesUseCase {
  repo = inject(UbicacionHttpRepository);
  agregar(folio, command) {
    return this.repo.agregar(folio, command);
  }
  actualizar(folio, ubicacionId, command) {
    return this.repo.actualizar(folio, ubicacionId, command);
  }
  eliminar(folio, ubicacionId, version) {
    return this.repo.eliminar(folio, ubicacionId, version);
  }
  listar(folio) {
    return this.repo.listar(folio).pipe(map((res) => res.ubicaciones));
  }
  listarConVersion(folio) {
    return this.repo.listar(folio);
  }
  static \u0275fac = function GestionarUbicacionesUseCase_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _GestionarUbicacionesUseCase)();
  };
  static \u0275prov = /* @__PURE__ */ \u0275\u0275defineInjectable({ token: _GestionarUbicacionesUseCase, factory: _GestionarUbicacionesUseCase.\u0275fac, providedIn: "root" });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(GestionarUbicacionesUseCase, [{
    type: Injectable,
    args: [{ providedIn: "root" }]
  }], null, null);
})();

// src/app/ui/quotes/components/ubicacion-chip.component.ts
var _c0 = (a0, a1) => ({ "loc-chip--completa": a0, "loc-chip--incompleta": a1 });
var UbicacionChipComponent = class _UbicacionChipComponent {
  ubicacion;
  static \u0275fac = function UbicacionChipComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _UbicacionChipComponent)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _UbicacionChipComponent, selectors: [["app-ubicacion-chip"]], inputs: { ubicacion: "ubicacion" }, decls: 4, vars: 6, consts: [[1, "loc-chip", 3, "ngClass"], [1, "loc-chip__badge"]], template: function UbicacionChipComponent_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275elementStart(0, "span", 0);
      \u0275\u0275text(1);
      \u0275\u0275elementStart(2, "span", 1);
      \u0275\u0275text(3);
      \u0275\u0275elementEnd()();
    }
    if (rf & 2) {
      \u0275\u0275property("ngClass", \u0275\u0275pureFunction2(3, _c0, ctx.ubicacion.estadoUbicacion === "COMPLETA", ctx.ubicacion.estadoUbicacion === "INCOMPLETA"));
      \u0275\u0275advance();
      \u0275\u0275textInterpolate1(" ", ctx.ubicacion.descripcionUbicacion, " ");
      \u0275\u0275advance(2);
      \u0275\u0275textInterpolate(ctx.ubicacion.estadoUbicacion === "COMPLETA" ? "Completa" : "Incompleta");
    }
  }, dependencies: [NgClass], styles: ["\n.loc-chip[_ngcontent-%COMP%] {\n  display: inline-flex;\n  align-items: center;\n  gap: 6px;\n  padding: 4px 10px;\n  border-radius: 4px;\n  font-size: 13px;\n}\n.loc-chip--completa[_ngcontent-%COMP%] {\n  background: #e6f4ea;\n  color: #2e7d32;\n}\n.loc-chip--incompleta[_ngcontent-%COMP%] {\n  background: #fff3e0;\n  color: #e65100;\n}\n.loc-chip__badge[_ngcontent-%COMP%] {\n  font-size: 11px;\n  font-weight: 600;\n  text-transform: uppercase;\n}\n/*# sourceMappingURL=ubicacion-chip.component.css.map */"] });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(UbicacionChipComponent, [{
    type: Component,
    args: [{ selector: "app-ubicacion-chip", standalone: true, imports: [NgClass], template: `
    <span class="loc-chip" [ngClass]="{ 'loc-chip--completa': ubicacion.estadoUbicacion === 'COMPLETA', 'loc-chip--incompleta': ubicacion.estadoUbicacion === 'INCOMPLETA' }">
      {{ ubicacion.descripcionUbicacion }}
      <span class="loc-chip__badge">{{ ubicacion.estadoUbicacion === 'COMPLETA' ? 'Completa' : 'Incompleta' }}</span>
    </span>
  `, styles: ["/* angular:styles/component:css;e60c27dd6981555493b8d428677712399bca8a3eab38e61b9dc1e2fe586219c1;/home/jhonathan-aparicio/cotizador-de-danos/cotizador-danos-web/src/app/ui/quotes/components/ubicacion-chip.component.ts */\n.loc-chip {\n  display: inline-flex;\n  align-items: center;\n  gap: 6px;\n  padding: 4px 10px;\n  border-radius: 4px;\n  font-size: 13px;\n}\n.loc-chip--completa {\n  background: #e6f4ea;\n  color: #2e7d32;\n}\n.loc-chip--incompleta {\n  background: #fff3e0;\n  color: #e65100;\n}\n.loc-chip__badge {\n  font-size: 11px;\n  font-weight: 600;\n  text-transform: uppercase;\n}\n/*# sourceMappingURL=ubicacion-chip.component.css.map */\n"] }]
  }], null, { ubicacion: [{
    type: Input,
    args: [{ required: true }]
  }] });
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(UbicacionChipComponent, { className: "UbicacionChipComponent", filePath: "src/app/ui/quotes/components/ubicacion-chip.component.ts", lineNumber: 22 });
})();

// src/app/ui/quotes/components/ubicaciones-grid.component.ts
var _forTrack0 = ($index, $item) => $item.ubicacionId;
function UbicacionesGridComponent_Conditional_1_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "div", 1);
    \u0275\u0275text(1, "Cargando ubicaciones...");
    \u0275\u0275elementEnd();
  }
}
function UbicacionesGridComponent_Conditional_2_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "div", 2);
    \u0275\u0275text(1, "No hay ubicaciones agregadas a\xFAn.");
    \u0275\u0275elementEnd();
  }
}
function UbicacionesGridComponent_Conditional_3_For_17_Template(rf, ctx) {
  if (rf & 1) {
    const _r1 = \u0275\u0275getCurrentView();
    \u0275\u0275elementStart(0, "tr")(1, "td");
    \u0275\u0275text(2);
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(3, "td");
    \u0275\u0275text(4);
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(5, "td");
    \u0275\u0275text(6);
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(7, "td");
    \u0275\u0275text(8);
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(9, "td");
    \u0275\u0275element(10, "app-ubicacion-chip", 4);
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(11, "td", 5)(12, "button", 6);
    \u0275\u0275listener("click", function UbicacionesGridComponent_Conditional_3_For_17_Template_button_click_12_listener() {
      const u_r2 = \u0275\u0275restoreView(_r1).$implicit;
      const ctx_r2 = \u0275\u0275nextContext(2);
      return \u0275\u0275resetView(ctx_r2.edit.emit(u_r2));
    });
    \u0275\u0275text(13, "Editar");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(14, "button", 7);
    \u0275\u0275listener("click", function UbicacionesGridComponent_Conditional_3_For_17_Template_button_click_14_listener() {
      const u_r2 = \u0275\u0275restoreView(_r1).$implicit;
      const ctx_r2 = \u0275\u0275nextContext(2);
      return \u0275\u0275resetView(ctx_r2.delete.emit(u_r2));
    });
    \u0275\u0275text(15, "Eliminar");
    \u0275\u0275elementEnd()()();
  }
  if (rf & 2) {
    const u_r2 = ctx.$implicit;
    \u0275\u0275advance(2);
    \u0275\u0275textInterpolate(u_r2.descripcionUbicacion);
    \u0275\u0275advance(2);
    \u0275\u0275textInterpolate(u_r2.codigoPostal);
    \u0275\u0275advance(2);
    \u0275\u0275textInterpolate2("", (u_r2.zona == null ? null : u_r2.zona.tipo) ?? "-", " / ", (u_r2.zona == null ? null : u_r2.zona.nivel) ?? "-");
    \u0275\u0275advance(2);
    \u0275\u0275textInterpolate(u_r2.giro.nombre);
    \u0275\u0275advance(2);
    \u0275\u0275property("ubicacion", u_r2);
  }
}
function UbicacionesGridComponent_Conditional_3_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "table", 3)(1, "thead")(2, "tr")(3, "th");
    \u0275\u0275text(4, "Ubicaci\xF3n");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(5, "th");
    \u0275\u0275text(6, "C\xF3digo Postal");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(7, "th");
    \u0275\u0275text(8, "Zona");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(9, "th");
    \u0275\u0275text(10, "Giro");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(11, "th");
    \u0275\u0275text(12, "Estado");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(13, "th");
    \u0275\u0275text(14, "Acciones");
    \u0275\u0275elementEnd()()();
    \u0275\u0275elementStart(15, "tbody");
    \u0275\u0275repeaterCreate(16, UbicacionesGridComponent_Conditional_3_For_17_Template, 16, 6, "tr", null, _forTrack0);
    \u0275\u0275elementEnd()();
  }
  if (rf & 2) {
    const ctx_r2 = \u0275\u0275nextContext();
    \u0275\u0275advance(16);
    \u0275\u0275repeater(ctx_r2.ubicaciones);
  }
}
var UbicacionesGridComponent = class _UbicacionesGridComponent {
  ubicaciones = [];
  loading = false;
  edit = new EventEmitter();
  delete = new EventEmitter();
  static \u0275fac = function UbicacionesGridComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _UbicacionesGridComponent)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _UbicacionesGridComponent, selectors: [["app-ubicaciones-grid"]], inputs: { ubicaciones: "ubicaciones", loading: "loading" }, outputs: { edit: "edit", delete: "delete" }, decls: 4, vars: 1, consts: [[1, "grid-wrapper"], [1, "grid-loading"], [1, "grid-empty"], [1, "grid-table"], [3, "ubicacion"], [1, "actions-cell"], [1, "btn-action", "btn-edit", 3, "click"], [1, "btn-action", "btn-delete", 3, "click"]], template: function UbicacionesGridComponent_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275elementStart(0, "div", 0);
      \u0275\u0275conditionalCreate(1, UbicacionesGridComponent_Conditional_1_Template, 2, 0, "div", 1)(2, UbicacionesGridComponent_Conditional_2_Template, 2, 0, "div", 2)(3, UbicacionesGridComponent_Conditional_3_Template, 18, 0, "table", 3);
      \u0275\u0275elementEnd();
    }
    if (rf & 2) {
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.loading ? 1 : ctx.ubicaciones.length === 0 ? 2 : 3);
    }
  }, dependencies: [UbicacionChipComponent], styles: ["\n.grid-table[_ngcontent-%COMP%] {\n  width: 100%;\n  border-collapse: collapse;\n}\n.grid-table[_ngcontent-%COMP%]   th[_ngcontent-%COMP%], \n.grid-table[_ngcontent-%COMP%]   td[_ngcontent-%COMP%] {\n  padding: 10px 12px;\n  border-bottom: 1px solid #e0e0e0;\n  text-align: left;\n  font-size: 14px;\n}\n.grid-table[_ngcontent-%COMP%]   th[_ngcontent-%COMP%] {\n  background: #f5f5f5;\n  font-weight: 600;\n}\n.grid-loading[_ngcontent-%COMP%], \n.grid-empty[_ngcontent-%COMP%] {\n  padding: 20px;\n  text-align: center;\n  color: #888;\n}\n.actions-cell[_ngcontent-%COMP%] {\n  display: flex;\n  gap: 8px;\n}\n.btn-action[_ngcontent-%COMP%] {\n  padding: 4px 10px;\n  border: none;\n  border-radius: 4px;\n  cursor: pointer;\n  font-size: 13px;\n}\n.btn-edit[_ngcontent-%COMP%] {\n  background: #0071bc;\n  color: #fff;\n}\n.btn-delete[_ngcontent-%COMP%] {\n  background: #c62828;\n  color: #fff;\n}\n/*# sourceMappingURL=ubicaciones-grid.component.css.map */"] });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(UbicacionesGridComponent, [{
    type: Component,
    args: [{ selector: "app-ubicaciones-grid", standalone: true, imports: [UbicacionChipComponent], template: `
    <div class="grid-wrapper">
      @if (loading) {
        <div class="grid-loading">Cargando ubicaciones...</div>
      } @else if (ubicaciones.length === 0) {
        <div class="grid-empty">No hay ubicaciones agregadas a\xFAn.</div>
      } @else {
        <table class="grid-table">
          <thead>
            <tr>
              <th>Ubicaci\xF3n</th>
              <th>C\xF3digo Postal</th>
              <th>Zona</th>
              <th>Giro</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            @for (u of ubicaciones; track u.ubicacionId) {
              <tr>
                <td>{{ u.descripcionUbicacion }}</td>
                <td>{{ u.codigoPostal }}</td>
                <td>{{ u.zona?.tipo ?? '-' }} / {{ u.zona?.nivel ?? '-' }}</td>
                <td>{{ u.giro.nombre }}</td>
                <td><app-ubicacion-chip [ubicacion]="u" /></td>
                <td class="actions-cell">
                  <button class="btn-action btn-edit" (click)="edit.emit(u)">Editar</button>
                  <button class="btn-action btn-delete" (click)="delete.emit(u)">Eliminar</button>
                </td>
              </tr>
            }
          </tbody>
        </table>
      }
    </div>
  `, styles: ["/* angular:styles/component:css;438100c060a7e9fdc560aecf4d986d3768687feac9ee5f7cb328fdd36ce14a8d;/home/jhonathan-aparicio/cotizador-de-danos/cotizador-danos-web/src/app/ui/quotes/components/ubicaciones-grid.component.ts */\n.grid-table {\n  width: 100%;\n  border-collapse: collapse;\n}\n.grid-table th,\n.grid-table td {\n  padding: 10px 12px;\n  border-bottom: 1px solid #e0e0e0;\n  text-align: left;\n  font-size: 14px;\n}\n.grid-table th {\n  background: #f5f5f5;\n  font-weight: 600;\n}\n.grid-loading,\n.grid-empty {\n  padding: 20px;\n  text-align: center;\n  color: #888;\n}\n.actions-cell {\n  display: flex;\n  gap: 8px;\n}\n.btn-action {\n  padding: 4px 10px;\n  border: none;\n  border-radius: 4px;\n  cursor: pointer;\n  font-size: 13px;\n}\n.btn-edit {\n  background: #0071bc;\n  color: #fff;\n}\n.btn-delete {\n  background: #c62828;\n  color: #fff;\n}\n/*# sourceMappingURL=ubicaciones-grid.component.css.map */\n"] }]
  }], null, { ubicaciones: [{
    type: Input,
    args: [{ required: true }]
  }], loading: [{
    type: Input
  }], edit: [{
    type: Output
  }], delete: [{
    type: Output
  }] });
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(UbicacionesGridComponent, { className: "UbicacionesGridComponent", filePath: "src/app/ui/quotes/components/ubicaciones-grid.component.ts", lineNumber: 57 });
})();

// src/app/core/directives/codigo-postal.directive.ts
var CodigoPostalDirective = class _CodigoPostalDirective {
  onInput(event) {
    const input = event.target;
    input.value = input.value.replace(/\D/g, "").slice(0, 6);
  }
  static \u0275fac = function CodigoPostalDirective_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _CodigoPostalDirective)();
  };
  static \u0275dir = /* @__PURE__ */ \u0275\u0275defineDirective({ type: _CodigoPostalDirective, selectors: [["", "appCodigoPostal", ""]], hostBindings: function CodigoPostalDirective_HostBindings(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275listener("input", function CodigoPostalDirective_input_HostBindingHandler($event) {
        return ctx.onInput($event);
      });
    }
  } });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(CodigoPostalDirective, [{
    type: Directive,
    args: [{
      selector: "[appCodigoPostal]",
      standalone: true
    }]
  }], null, { onInput: [{
    type: HostListener,
    args: ["input", ["$event"]]
  }] });
})();

// src/app/ui/quotes/components/ubicacion-editor.component.ts
function UbicacionEditorComponent_Conditional_0_Conditional_4_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "div", 2);
    \u0275\u0275text(1);
    \u0275\u0275elementEnd();
  }
  if (rf & 2) {
    const ctx_r1 = \u0275\u0275nextContext(2);
    \u0275\u0275advance();
    \u0275\u0275textInterpolate(ctx_r1.errorMessage);
  }
}
function UbicacionEditorComponent_Conditional_0_Conditional_22_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "span", 9);
    \u0275\u0275text(1, "Clave de incendio es requerida");
    \u0275\u0275elementEnd();
  }
}
function UbicacionEditorComponent_Conditional_0_Template(rf, ctx) {
  if (rf & 1) {
    const _r1 = \u0275\u0275getCurrentView();
    \u0275\u0275elementStart(0, "div", 0)(1, "div", 1)(2, "h2");
    \u0275\u0275text(3);
    \u0275\u0275elementEnd();
    \u0275\u0275conditionalCreate(4, UbicacionEditorComponent_Conditional_0_Conditional_4_Template, 2, 1, "div", 2);
    \u0275\u0275elementStart(5, "form", 3);
    \u0275\u0275listener("ngSubmit", function UbicacionEditorComponent_Conditional_0_Template_form_ngSubmit_5_listener() {
      \u0275\u0275restoreView(_r1);
      const ctx_r1 = \u0275\u0275nextContext();
      return \u0275\u0275resetView(ctx_r1.onSubmit());
    });
    \u0275\u0275elementStart(6, "div", 4)(7, "label");
    \u0275\u0275text(8, "Descripci\xF3n *");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(9, "input", 5);
    \u0275\u0275twoWayListener("ngModelChange", function UbicacionEditorComponent_Conditional_0_Template_input_ngModelChange_9_listener($event) {
      \u0275\u0275restoreView(_r1);
      const ctx_r1 = \u0275\u0275nextContext();
      \u0275\u0275twoWayBindingSet(ctx_r1.form.descripcionUbicacion, $event) || (ctx_r1.form.descripcionUbicacion = $event);
      return \u0275\u0275resetView($event);
    });
    \u0275\u0275elementEnd()();
    \u0275\u0275elementStart(10, "div", 4)(11, "label");
    \u0275\u0275text(12, "C\xF3digo Postal * (6 d\xEDgitos)");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(13, "input", 6);
    \u0275\u0275twoWayListener("ngModelChange", function UbicacionEditorComponent_Conditional_0_Template_input_ngModelChange_13_listener($event) {
      \u0275\u0275restoreView(_r1);
      const ctx_r1 = \u0275\u0275nextContext();
      \u0275\u0275twoWayBindingSet(ctx_r1.form.codigoPostal, $event) || (ctx_r1.form.codigoPostal = $event);
      return \u0275\u0275resetView($event);
    });
    \u0275\u0275elementEnd()();
    \u0275\u0275elementStart(14, "div", 4)(15, "label");
    \u0275\u0275text(16, "Nombre del Giro *");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(17, "input", 7);
    \u0275\u0275twoWayListener("ngModelChange", function UbicacionEditorComponent_Conditional_0_Template_input_ngModelChange_17_listener($event) {
      \u0275\u0275restoreView(_r1);
      const ctx_r1 = \u0275\u0275nextContext();
      \u0275\u0275twoWayBindingSet(ctx_r1.form.giroNombre, $event) || (ctx_r1.form.giroNombre = $event);
      return \u0275\u0275resetView($event);
    });
    \u0275\u0275elementEnd()();
    \u0275\u0275elementStart(18, "div", 4)(19, "label");
    \u0275\u0275text(20, "Clave de Incendio *");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(21, "input", 8);
    \u0275\u0275twoWayListener("ngModelChange", function UbicacionEditorComponent_Conditional_0_Template_input_ngModelChange_21_listener($event) {
      \u0275\u0275restoreView(_r1);
      const ctx_r1 = \u0275\u0275nextContext();
      \u0275\u0275twoWayBindingSet(ctx_r1.form.giroClave, $event) || (ctx_r1.form.giroClave = $event);
      return \u0275\u0275resetView($event);
    });
    \u0275\u0275elementEnd();
    \u0275\u0275conditionalCreate(22, UbicacionEditorComponent_Conditional_0_Conditional_22_Template, 2, 0, "span", 9);
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(23, "div", 10)(24, "button", 11);
    \u0275\u0275listener("click", function UbicacionEditorComponent_Conditional_0_Template_button_click_24_listener() {
      \u0275\u0275restoreView(_r1);
      const ctx_r1 = \u0275\u0275nextContext();
      return \u0275\u0275resetView(ctx_r1.cancelled.emit());
    });
    \u0275\u0275text(25, "Cancelar");
    \u0275\u0275elementEnd();
    \u0275\u0275elementStart(26, "button", 12);
    \u0275\u0275text(27);
    \u0275\u0275elementEnd()()()()();
  }
  if (rf & 2) {
    const ctx_r1 = \u0275\u0275nextContext();
    \u0275\u0275advance(3);
    \u0275\u0275textInterpolate(ctx_r1.ubicacion ? "Editar Ubicaci\xF3n" : "Nueva Ubicaci\xF3n");
    \u0275\u0275advance();
    \u0275\u0275conditional(ctx_r1.errorMessage ? 4 : -1);
    \u0275\u0275advance(5);
    \u0275\u0275twoWayProperty("ngModel", ctx_r1.form.descripcionUbicacion);
    \u0275\u0275advance(4);
    \u0275\u0275twoWayProperty("ngModel", ctx_r1.form.codigoPostal);
    \u0275\u0275advance(4);
    \u0275\u0275twoWayProperty("ngModel", ctx_r1.form.giroNombre);
    \u0275\u0275advance(4);
    \u0275\u0275twoWayProperty("ngModel", ctx_r1.form.giroClave);
    \u0275\u0275advance();
    \u0275\u0275conditional(ctx_r1.claveIncendioVacia ? 22 : -1);
    \u0275\u0275advance(4);
    \u0275\u0275property("disabled", ctx_r1.loading);
    \u0275\u0275advance();
    \u0275\u0275textInterpolate1(" ", ctx_r1.loading ? "Guardando..." : "Guardar", " ");
  }
}
var UbicacionEditorComponent = class _UbicacionEditorComponent {
  isOpen = false;
  ubicacion = null;
  loading = false;
  errorMessage = null;
  saved = new EventEmitter();
  cancelled = new EventEmitter();
  form = { descripcionUbicacion: "", codigoPostal: "", giroNombre: "", giroClave: "" };
  claveIncendioVacia = false;
  ngOnChanges(changes) {
    if (changes["ubicacion"] || changes["isOpen"]) {
      if (this.ubicacion) {
        this.form = {
          descripcionUbicacion: this.ubicacion.descripcionUbicacion,
          codigoPostal: this.ubicacion.codigoPostal,
          giroNombre: this.ubicacion.giro?.nombre ?? "",
          giroClave: this.ubicacion.giro?.claveIncendio ?? ""
        };
      } else {
        this.form = { descripcionUbicacion: "", codigoPostal: "", giroNombre: "", giroClave: "" };
      }
      this.claveIncendioVacia = false;
    }
  }
  onSubmit() {
    if (!this.form.giroClave.trim()) {
      this.claveIncendioVacia = true;
      return;
    }
    this.claveIncendioVacia = false;
    this.saved.emit(__spreadValues({}, this.form));
  }
  static \u0275fac = function UbicacionEditorComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _UbicacionEditorComponent)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _UbicacionEditorComponent, selectors: [["app-ubicacion-editor"]], inputs: { isOpen: "isOpen", ubicacion: "ubicacion", loading: "loading", errorMessage: "errorMessage" }, outputs: { saved: "saved", cancelled: "cancelled" }, features: [\u0275\u0275NgOnChangesFeature], decls: 1, vars: 1, consts: [[1, "modal-overlay"], [1, "modal-box"], [1, "form-error-banner"], [3, "ngSubmit"], [1, "form-group"], ["name", "descripcion", "maxlength", "255", "required", "", "placeholder", "Ej. Local principal centro", 3, "ngModelChange", "ngModel"], ["name", "codigoPostal", "appCodigoPostal", "", "required", "", "placeholder", "110111", 3, "ngModelChange", "ngModel"], ["name", "giroNombre", "required", "", "placeholder", "Ej. Restaurante", 3, "ngModelChange", "ngModel"], ["name", "giroClave", "required", "", "placeholder", "Ej. REST01", 3, "ngModelChange", "ngModel"], [1, "field-error"], [1, "modal-actions"], ["type", "button", 1, "btn", "btn-secondary", 3, "click"], ["type", "submit", 1, "btn", "btn-primary", 3, "disabled"]], template: function UbicacionEditorComponent_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275conditionalCreate(0, UbicacionEditorComponent_Conditional_0_Template, 28, 9, "div", 0);
    }
    if (rf & 2) {
      \u0275\u0275conditional(ctx.isOpen ? 0 : -1);
    }
  }, dependencies: [FormsModule, \u0275NgNoValidate, DefaultValueAccessor, NgControlStatus, NgControlStatusGroup, RequiredValidator, MaxLengthValidator, NgModel, NgForm, CodigoPostalDirective], styles: ["\n.modal-overlay[_ngcontent-%COMP%] {\n  position: fixed;\n  inset: 0;\n  background: rgba(0, 0, 0, 0.4);\n  display: flex;\n  align-items: center;\n  justify-content: center;\n  z-index: 1000;\n}\n.modal-box[_ngcontent-%COMP%] {\n  background: #fff;\n  padding: 24px;\n  border-radius: 8px;\n  width: 480px;\n  max-width: 95vw;\n}\n.form-group[_ngcontent-%COMP%] {\n  margin-bottom: 16px;\n}\nlabel[_ngcontent-%COMP%] {\n  display: block;\n  font-weight: 600;\n  margin-bottom: 4px;\n  font-size: 14px;\n}\ninput[_ngcontent-%COMP%] {\n  width: 100%;\n  padding: 8px 10px;\n  border: 1px solid #ccc;\n  border-radius: 4px;\n  font-size: 14px;\n  box-sizing: border-box;\n}\n.modal-actions[_ngcontent-%COMP%] {\n  display: flex;\n  gap: 10px;\n  justify-content: flex-end;\n  margin-top: 20px;\n}\n.btn[_ngcontent-%COMP%] {\n  padding: 8px 18px;\n  border: none;\n  border-radius: 4px;\n  cursor: pointer;\n  font-size: 14px;\n}\n.btn-primary[_ngcontent-%COMP%] {\n  background: #0071bc;\n  color: #fff;\n}\n.btn-secondary[_ngcontent-%COMP%] {\n  background: #e0e0e0;\n  color: #333;\n}\n.btn[_ngcontent-%COMP%]:disabled {\n  opacity: 0.6;\n  cursor: not-allowed;\n}\n.form-error-banner[_ngcontent-%COMP%] {\n  background: #fdecea;\n  color: #c62828;\n  padding: 10px;\n  border-radius: 4px;\n  margin-bottom: 12px;\n  font-size: 14px;\n}\n.field-error[_ngcontent-%COMP%] {\n  color: #c62828;\n  font-size: 12px;\n  margin-top: 2px;\n  display: block;\n}\n/*# sourceMappingURL=ubicacion-editor.component.css.map */"] });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(UbicacionEditorComponent, [{
    type: Component,
    args: [{ selector: "app-ubicacion-editor", standalone: true, imports: [FormsModule, CodigoPostalDirective], template: `
    @if (isOpen) {
      <div class="modal-overlay">
        <div class="modal-box">
          <h2>{{ ubicacion ? 'Editar Ubicaci\xF3n' : 'Nueva Ubicaci\xF3n' }}</h2>

          @if (errorMessage) {
            <div class="form-error-banner">{{ errorMessage }}</div>
          }

          <form (ngSubmit)="onSubmit()">
            <div class="form-group">
              <label>Descripci\xF3n *</label>
              <input [(ngModel)]="form.descripcionUbicacion" name="descripcion"
                     maxlength="255" required placeholder="Ej. Local principal centro" />
            </div>
            <div class="form-group">
              <label>C\xF3digo Postal * (6 d\xEDgitos)</label>
              <input [(ngModel)]="form.codigoPostal" name="codigoPostal"
                     appCodigoPostal required placeholder="110111" />
            </div>
            <div class="form-group">
              <label>Nombre del Giro *</label>
              <input [(ngModel)]="form.giroNombre" name="giroNombre" required placeholder="Ej. Restaurante" />
            </div>
            <div class="form-group">
              <label>Clave de Incendio *</label>
              <input [(ngModel)]="form.giroClave" name="giroClave" required placeholder="Ej. REST01" />
              @if (claveIncendioVacia) {
                <span class="field-error">Clave de incendio es requerida</span>
              }
            </div>
            <div class="modal-actions">
              <button type="button" class="btn btn-secondary" (click)="cancelled.emit()">Cancelar</button>
              <button type="submit" class="btn btn-primary" [disabled]="loading">
                {{ loading ? 'Guardando...' : 'Guardar' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    }
  `, styles: ["/* angular:styles/component:css;4109219a1755dbb9f0a4792e10be4e640d1f7c0f40c25670829d3622205ce648;/home/jhonathan-aparicio/cotizador-de-danos/cotizador-danos-web/src/app/ui/quotes/components/ubicacion-editor.component.ts */\n.modal-overlay {\n  position: fixed;\n  inset: 0;\n  background: rgba(0, 0, 0, 0.4);\n  display: flex;\n  align-items: center;\n  justify-content: center;\n  z-index: 1000;\n}\n.modal-box {\n  background: #fff;\n  padding: 24px;\n  border-radius: 8px;\n  width: 480px;\n  max-width: 95vw;\n}\n.form-group {\n  margin-bottom: 16px;\n}\nlabel {\n  display: block;\n  font-weight: 600;\n  margin-bottom: 4px;\n  font-size: 14px;\n}\ninput {\n  width: 100%;\n  padding: 8px 10px;\n  border: 1px solid #ccc;\n  border-radius: 4px;\n  font-size: 14px;\n  box-sizing: border-box;\n}\n.modal-actions {\n  display: flex;\n  gap: 10px;\n  justify-content: flex-end;\n  margin-top: 20px;\n}\n.btn {\n  padding: 8px 18px;\n  border: none;\n  border-radius: 4px;\n  cursor: pointer;\n  font-size: 14px;\n}\n.btn-primary {\n  background: #0071bc;\n  color: #fff;\n}\n.btn-secondary {\n  background: #e0e0e0;\n  color: #333;\n}\n.btn:disabled {\n  opacity: 0.6;\n  cursor: not-allowed;\n}\n.form-error-banner {\n  background: #fdecea;\n  color: #c62828;\n  padding: 10px;\n  border-radius: 4px;\n  margin-bottom: 12px;\n  font-size: 14px;\n}\n.field-error {\n  color: #c62828;\n  font-size: 12px;\n  margin-top: 2px;\n  display: block;\n}\n/*# sourceMappingURL=ubicacion-editor.component.css.map */\n"] }]
  }], null, { isOpen: [{
    type: Input
  }], ubicacion: [{
    type: Input
  }], loading: [{
    type: Input
  }], errorMessage: [{
    type: Input
  }], saved: [{
    type: Output
  }], cancelled: [{
    type: Output
  }] });
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(UbicacionEditorComponent, { className: "UbicacionEditorComponent", filePath: "src/app/ui/quotes/components/ubicacion-editor.component.ts", lineNumber: 68 });
})();

// src/app/ui/quotes/components/ubicacion-alertas.component.ts
function UbicacionAlertasComponent_Conditional_0_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275domElementStart(0, "div", 0)(1, "span", 1);
    \u0275\u0275text(2, "\u26A0");
    \u0275\u0275domElementEnd();
    \u0275\u0275domElementStart(3, "span");
    \u0275\u0275text(4);
    \u0275\u0275domElementEnd()();
  }
  if (rf & 2) {
    const ctx_r0 = \u0275\u0275nextContext();
    \u0275\u0275advance(4);
    \u0275\u0275textInterpolate1("", ctx_r0.incompletas().length, " ubicaci\xF3n(es) incompleta(s). Completa los datos para habilitar el c\xE1lculo.");
  }
}
var UbicacionAlertasComponent = class _UbicacionAlertasComponent {
  _ubicaciones = signal([], ...ngDevMode ? [{ debugName: "_ubicaciones" }] : (
    /* istanbul ignore next */
    []
  ));
  set ubicaciones(value) {
    this._ubicaciones.set(value);
  }
  incompletas = computed(() => this._ubicaciones().filter((u) => u.estadoUbicacion === "INCOMPLETA"), ...ngDevMode ? [{ debugName: "incompletas" }] : (
    /* istanbul ignore next */
    []
  ));
  static \u0275fac = function UbicacionAlertasComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _UbicacionAlertasComponent)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _UbicacionAlertasComponent, selectors: [["app-ubicacion-alertas"]], inputs: { ubicaciones: "ubicaciones" }, decls: 1, vars: 1, consts: [[1, "ubicacion-alertas"], [1, "alertas-icon"]], template: function UbicacionAlertasComponent_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275conditionalCreate(0, UbicacionAlertasComponent_Conditional_0_Template, 5, 1, "div", 0);
    }
    if (rf & 2) {
      \u0275\u0275conditional(ctx.incompletas().length > 0 ? 0 : -1);
    }
  }, styles: ["\n.ubicacion-alertas[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  gap: 8px;\n  padding: 10px 14px;\n  background: #fff3e0;\n  border-left: 4px solid #ff9800;\n  border-radius: 4px;\n  margin-bottom: 12px;\n  color: #e65100;\n  font-size: 14px;\n}\n.alertas-icon[_ngcontent-%COMP%] {\n  font-size: 16px;\n}\n/*# sourceMappingURL=ubicacion-alertas.component.css.map */"] });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(UbicacionAlertasComponent, [{
    type: Component,
    args: [{ selector: "app-ubicacion-alertas", standalone: true, imports: [], template: `
    @if (incompletas().length > 0) {
      <div class="ubicacion-alertas">
        <span class="alertas-icon">&#9888;</span>
        <span>{{ incompletas().length }} ubicaci\xF3n(es) incompleta(s). Completa los datos para habilitar el c\xE1lculo.</span>
      </div>
    }
  `, styles: ["/* angular:styles/component:css;30d28e8014dc583b9c15bcd9c9a66dd1530112b2adb572644f3e3718f075e0ae;/home/jhonathan-aparicio/cotizador-de-danos/cotizador-danos-web/src/app/ui/quotes/components/ubicacion-alertas.component.ts */\n.ubicacion-alertas {\n  display: flex;\n  align-items: center;\n  gap: 8px;\n  padding: 10px 14px;\n  background: #fff3e0;\n  border-left: 4px solid #ff9800;\n  border-radius: 4px;\n  margin-bottom: 12px;\n  color: #e65100;\n  font-size: 14px;\n}\n.alertas-icon {\n  font-size: 16px;\n}\n/*# sourceMappingURL=ubicacion-alertas.component.css.map */\n"] }]
  }], null, { ubicaciones: [{
    type: Input
  }] });
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(UbicacionAlertasComponent, { className: "UbicacionAlertasComponent", filePath: "src/app/ui/quotes/components/ubicacion-alertas.component.ts", lineNumber: 21 });
})();

// src/app/ui/quotes/pages/ubicaciones.page.ts
var UbicacionesPageComponent = class _UbicacionesPageComponent {
  route = inject(ActivatedRoute);
  router = inject(Router);
  useCase = inject(GestionarUbicacionesUseCase);
  destroyRef = inject(DestroyRef);
  folio = signal("", ...ngDevMode ? [{ debugName: "folio" }] : (
    /* istanbul ignore next */
    []
  ));
  ubicaciones = signal([], ...ngDevMode ? [{ debugName: "ubicaciones" }] : (
    /* istanbul ignore next */
    []
  ));
  cotizacionVersion = signal(1, ...ngDevMode ? [{ debugName: "cotizacionVersion" }] : (
    /* istanbul ignore next */
    []
  ));
  loading = signal(false, ...ngDevMode ? [{ debugName: "loading" }] : (
    /* istanbul ignore next */
    []
  ));
  guardando = signal(false, ...ngDevMode ? [{ debugName: "guardando" }] : (
    /* istanbul ignore next */
    []
  ));
  isEditorOpen = signal(false, ...ngDevMode ? [{ debugName: "isEditorOpen" }] : (
    /* istanbul ignore next */
    []
  ));
  ubicacionEnEdicion = signal(null, ...ngDevMode ? [{ debugName: "ubicacionEnEdicion" }] : (
    /* istanbul ignore next */
    []
  ));
  editorError = signal(null, ...ngDevMode ? [{ debugName: "editorError" }] : (
    /* istanbul ignore next */
    []
  ));
  tieneUbicacionCompleta = computed(() => this.ubicaciones().some((u) => u.estadoUbicacion === "COMPLETA"), ...ngDevMode ? [{ debugName: "tieneUbicacionCompleta" }] : (
    /* istanbul ignore next */
    []
  ));
  ngOnInit() {
    this.folio.set(this.route.snapshot.paramMap.get("folio") ?? "");
    this.cargarUbicaciones();
  }
  cargarUbicaciones() {
    this.loading.set(true);
    this.useCase.listarConVersion(this.folio()).subscribe({
      next: (result) => {
        this.ubicaciones.set(result.ubicaciones);
        this.cotizacionVersion.set(result.version);
        this.loading.set(false);
      },
      error: (err) => {
        console.error(err);
        this.loading.set(false);
      }
    });
  }
  abrirEditor() {
    this.ubicacionEnEdicion.set(null);
    this.editorError.set(null);
    this.isEditorOpen.set(true);
  }
  editarUbicacion(u) {
    this.ubicacionEnEdicion.set(u);
    this.editorError.set(null);
    this.isEditorOpen.set(true);
  }
  cerrarEditor() {
    this.isEditorOpen.set(false);
    this.ubicacionEnEdicion.set(null);
    this.editorError.set(null);
  }
  onGuardado(cmd) {
    this.guardando.set(true);
    this.editorError.set(null);
    const enEdicion = this.ubicacionEnEdicion();
    if (enEdicion) {
      const updateCmd = __spreadProps(__spreadValues({}, cmd), {
        version: this.cotizacionVersion()
      });
      this.useCase.actualizar(this.folio(), enEdicion.ubicacionId, updateCmd).subscribe({
        next: (list) => {
          this.ubicaciones.set(list);
          this.guardando.set(false);
          this.cerrarEditor();
        },
        error: (err) => {
          this.editorError.set(err?.message ?? "Error al actualizar");
          this.guardando.set(false);
        }
      });
    } else {
      this.useCase.agregar(this.folio(), cmd).subscribe({
        next: (list) => {
          this.ubicaciones.set(list);
          this.guardando.set(false);
          this.cerrarEditor();
        },
        error: (err) => {
          this.editorError.set(err?.detail ?? err?.message ?? "Error al guardar");
          this.guardando.set(false);
        }
      });
    }
  }
  confirmarEliminar(u) {
    if (confirm(`\xBFEliminar la ubicaci\xF3n "${u.descripcionUbicacion}"?`)) {
      this.useCase.eliminar(this.folio(), u.ubicacionId).subscribe({
        next: () => this.cargarUbicaciones(),
        error: (err) => alert(err?.detail ?? "No se pudo eliminar la ubicaci\xF3n")
      });
    }
  }
  irCalcular() {
    this.router.navigate(["/quotes", this.folio(), "calculation"]);
  }
  static \u0275fac = function UbicacionesPageComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _UbicacionesPageComponent)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _UbicacionesPageComponent, selectors: [["app-ubicaciones-page"]], decls: 12, vars: 9, consts: [[1, "ubicaciones-page"], [1, "page-title"], [3, "ubicaciones"], [1, "page-actions"], [1, "btn", "btn-primary", 3, "click"], [3, "edit", "delete", "ubicaciones", "loading"], [3, "saved", "cancelled", "isOpen", "ubicacion", "loading", "errorMessage"], [1, "calcular-section"], ["data-testid", "btn-calcular", 1, "btn", "btn-calcular", 3, "click", "disabled", "title"]], template: function UbicacionesPageComponent_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275elementStart(0, "div", 0)(1, "h1", 1);
      \u0275\u0275text(2, "Ubicaciones Asegurables");
      \u0275\u0275elementEnd();
      \u0275\u0275element(3, "app-ubicacion-alertas", 2);
      \u0275\u0275elementStart(4, "div", 3)(5, "button", 4);
      \u0275\u0275listener("click", function UbicacionesPageComponent_Template_button_click_5_listener() {
        return ctx.abrirEditor();
      });
      \u0275\u0275text(6, "+ Agregar Ubicaci\xF3n");
      \u0275\u0275elementEnd()();
      \u0275\u0275elementStart(7, "app-ubicaciones-grid", 5);
      \u0275\u0275listener("edit", function UbicacionesPageComponent_Template_app_ubicaciones_grid_edit_7_listener($event) {
        return ctx.editarUbicacion($event);
      })("delete", function UbicacionesPageComponent_Template_app_ubicaciones_grid_delete_7_listener($event) {
        return ctx.confirmarEliminar($event);
      });
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(8, "app-ubicacion-editor", 6);
      \u0275\u0275listener("saved", function UbicacionesPageComponent_Template_app_ubicacion_editor_saved_8_listener($event) {
        return ctx.onGuardado($event);
      })("cancelled", function UbicacionesPageComponent_Template_app_ubicacion_editor_cancelled_8_listener() {
        return ctx.cerrarEditor();
      });
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(9, "div", 7)(10, "button", 8);
      \u0275\u0275listener("click", function UbicacionesPageComponent_Template_button_click_10_listener() {
        return ctx.irCalcular();
      });
      \u0275\u0275text(11, " Calcular Prima ");
      \u0275\u0275elementEnd()()();
    }
    if (rf & 2) {
      \u0275\u0275advance(3);
      \u0275\u0275property("ubicaciones", ctx.ubicaciones());
      \u0275\u0275advance(4);
      \u0275\u0275property("ubicaciones", ctx.ubicaciones())("loading", ctx.loading());
      \u0275\u0275advance();
      \u0275\u0275property("isOpen", ctx.isEditorOpen())("ubicacion", ctx.ubicacionEnEdicion())("loading", ctx.guardando())("errorMessage", ctx.editorError());
      \u0275\u0275advance(2);
      \u0275\u0275property("disabled", !ctx.tieneUbicacionCompleta())("title", !ctx.tieneUbicacionCompleta() ? "Completa al menos una ubicaci\xF3n para calcular" : "");
    }
  }, dependencies: [UbicacionesGridComponent, UbicacionEditorComponent, UbicacionAlertasComponent], styles: ["\n.ubicaciones-page[_ngcontent-%COMP%] {\n  padding: 24px;\n  max-width: 900px;\n  margin: 0 auto;\n}\n.page-title[_ngcontent-%COMP%] {\n  font-size: 22px;\n  font-weight: 700;\n  margin-bottom: 16px;\n}\n.page-actions[_ngcontent-%COMP%] {\n  margin-bottom: 16px;\n}\n.btn[_ngcontent-%COMP%] {\n  padding: 10px 20px;\n  border: none;\n  border-radius: 4px;\n  cursor: pointer;\n  font-size: 14px;\n}\n.btn-primary[_ngcontent-%COMP%] {\n  background: #0071bc;\n  color: #fff;\n}\n.btn-calcular[_ngcontent-%COMP%] {\n  background: #2e7d32;\n  color: #fff;\n  padding: 12px 28px;\n  font-size: 15px;\n  margin-top: 24px;\n}\n.btn[_ngcontent-%COMP%]:disabled {\n  opacity: 0.5;\n  cursor: not-allowed;\n}\n.calcular-section[_ngcontent-%COMP%] {\n  text-align: right;\n  margin-top: 16px;\n}\n/*# sourceMappingURL=ubicaciones.page.css.map */"] });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(UbicacionesPageComponent, [{
    type: Component,
    args: [{ selector: "app-ubicaciones-page", standalone: true, imports: [UbicacionesGridComponent, UbicacionEditorComponent, UbicacionAlertasComponent], template: `
    <div class="ubicaciones-page">
      <h1 class="page-title">Ubicaciones Asegurables</h1>

      <app-ubicacion-alertas [ubicaciones]="ubicaciones()" />

      <div class="page-actions">
        <button class="btn btn-primary" (click)="abrirEditor()">+ Agregar Ubicaci\xF3n</button>
      </div>

      <app-ubicaciones-grid
        [ubicaciones]="ubicaciones()"
        [loading]="loading()"
        (edit)="editarUbicacion($event)"
        (delete)="confirmarEliminar($event)" />

      <app-ubicacion-editor
        [isOpen]="isEditorOpen()"
        [ubicacion]="ubicacionEnEdicion()"
        [loading]="guardando()"
        [errorMessage]="editorError()"
        (saved)="onGuardado($event)"
        (cancelled)="cerrarEditor()" />

      <div class="calcular-section">
        <button
          class="btn btn-calcular"
          [disabled]="!tieneUbicacionCompleta()"
          [title]="!tieneUbicacionCompleta() ? 'Completa al menos una ubicaci\xF3n para calcular' : ''"
          (click)="irCalcular()"
          data-testid="btn-calcular">
          Calcular Prima
        </button>
      </div>
    </div>
  `, styles: ["/* angular:styles/component:css;72a5fb4734588b42bd63f1e44104c7cc6fafc5af3009bfe3f89147c4a30bb228;/home/jhonathan-aparicio/cotizador-de-danos/cotizador-danos-web/src/app/ui/quotes/pages/ubicaciones.page.ts */\n.ubicaciones-page {\n  padding: 24px;\n  max-width: 900px;\n  margin: 0 auto;\n}\n.page-title {\n  font-size: 22px;\n  font-weight: 700;\n  margin-bottom: 16px;\n}\n.page-actions {\n  margin-bottom: 16px;\n}\n.btn {\n  padding: 10px 20px;\n  border: none;\n  border-radius: 4px;\n  cursor: pointer;\n  font-size: 14px;\n}\n.btn-primary {\n  background: #0071bc;\n  color: #fff;\n}\n.btn-calcular {\n  background: #2e7d32;\n  color: #fff;\n  padding: 12px 28px;\n  font-size: 15px;\n  margin-top: 24px;\n}\n.btn:disabled {\n  opacity: 0.5;\n  cursor: not-allowed;\n}\n.calcular-section {\n  text-align: right;\n  margin-top: 16px;\n}\n/*# sourceMappingURL=ubicaciones.page.css.map */\n"] }]
  }], null, null);
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(UbicacionesPageComponent, { className: "UbicacionesPageComponent", filePath: "src/app/ui/quotes/pages/ubicaciones.page.ts", lineNumber: 60 });
})();
export {
  UbicacionesPageComponent
};
//# sourceMappingURL=chunk-2PQNW2KL.js.map
