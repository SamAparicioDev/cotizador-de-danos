import {
  CotizacionHttpRepository,
  ShellComponent
} from "./chunk-GIDHZQU7.js";
import {
  DefaultValueAccessor,
  FormBuilder,
  FormControlName,
  FormGroupDirective,
  FormsModule,
  NgControlStatus,
  NgControlStatusGroup,
  NgModel,
  NgSelectOption,
  ReactiveFormsModule,
  SelectControlValueAccessor,
  Validators,
  ɵNgNoValidate,
  ɵNgSelectMultipleOption
} from "./chunk-GOKBZ4IQ.js";
import {
  ActivatedRoute,
  CommonModule,
  Component,
  DestroyRef,
  EventEmitter,
  HttpClient,
  Injectable,
  Input,
  Observable,
  Output,
  Router,
  assertInInjectionContext,
  computed,
  inject,
  map,
  setClassMetadata,
  signal,
  takeUntil,
  ɵsetClassDebugInfo,
  ɵɵNgOnChangesFeature,
  ɵɵadvance,
  ɵɵclassMap,
  ɵɵclassProp,
  ɵɵconditional,
  ɵɵconditionalCreate,
  ɵɵdefineComponent,
  ɵɵdefineInjectable,
  ɵɵdirectiveInject,
  ɵɵdomElement,
  ɵɵdomElementEnd,
  ɵɵdomElementStart,
  ɵɵdomListener,
  ɵɵdomProperty,
  ɵɵelement,
  ɵɵelementEnd,
  ɵɵelementStart,
  ɵɵgetCurrentView,
  ɵɵinterpolate1,
  ɵɵlistener,
  ɵɵnamespaceHTML,
  ɵɵnamespaceSVG,
  ɵɵnextContext,
  ɵɵproperty,
  ɵɵrepeater,
  ɵɵrepeaterCreate,
  ɵɵresetView,
  ɵɵrestoreView,
  ɵɵtext,
  ɵɵtextInterpolate,
  ɵɵtextInterpolate2
} from "./chunk-YYAPBEUW.js";

// node_modules/@angular/core/fesm2022/rxjs-interop.mjs
/**
 * @license Angular v21.2.9
 * (c) 2010-2026 Google LLC. https://angular.dev/
 * License: MIT
 */
function takeUntilDestroyed(destroyRef) {
  if (!destroyRef) {
    ngDevMode && assertInInjectionContext(takeUntilDestroyed);
    destroyRef = inject(DestroyRef);
  }
  const destroyed$ = new Observable((subscriber) => {
    if (destroyRef.destroyed) {
      subscriber.next();
      return;
    }
    const unregisterFn = destroyRef.onDestroy(subscriber.next.bind(subscriber));
    return unregisterFn;
  });
  return (source) => {
    return source.pipe(takeUntil(destroyed$));
  };
}

// src/app/application/general-info/guardar-datos-generales.usecase.ts
var GuardarDatosGeneralesUseCase = class _GuardarDatosGeneralesUseCase {
  repo = inject(CotizacionHttpRepository);
  execute(folio, datos) {
    return this.repo.guardarDatosGenerales(folio, datos);
  }
  static \u0275fac = function GuardarDatosGeneralesUseCase_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _GuardarDatosGeneralesUseCase)();
  };
  static \u0275prov = /* @__PURE__ */ \u0275\u0275defineInjectable({ token: _GuardarDatosGeneralesUseCase, factory: _GuardarDatosGeneralesUseCase.\u0275fac, providedIn: "root" });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(GuardarDatosGeneralesUseCase, [{
    type: Injectable,
    args: [{ providedIn: "root" }]
  }], null, null);
})();

// src/app/application/cotizacion/obtener-cotizacion.usecase.ts
var ObtenerCotizacionUseCase = class _ObtenerCotizacionUseCase {
  repo = inject(CotizacionHttpRepository);
  execute(folio) {
    return this.repo.obtener(folio);
  }
  static \u0275fac = function ObtenerCotizacionUseCase_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _ObtenerCotizacionUseCase)();
  };
  static \u0275prov = /* @__PURE__ */ \u0275\u0275defineInjectable({ token: _ObtenerCotizacionUseCase, factory: _ObtenerCotizacionUseCase.\u0275fac, providedIn: "root" });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(ObtenerCotizacionUseCase, [{
    type: Injectable,
    args: [{ providedIn: "root" }]
  }], null, null);
})();

// src/app/infrastructure/agentes/http/agentes-http.repository.ts
var AgentesHttpRepository = class _AgentesHttpRepository {
  http = inject(HttpClient);
  listar() {
    return this.http.get("/v1/agents").pipe(map((r) => r.data));
  }
  static \u0275fac = function AgentesHttpRepository_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _AgentesHttpRepository)();
  };
  static \u0275prov = /* @__PURE__ */ \u0275\u0275defineInjectable({ token: _AgentesHttpRepository, factory: _AgentesHttpRepository.\u0275fac, providedIn: "root" });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(AgentesHttpRepository, [{
    type: Injectable,
    args: [{ providedIn: "root" }]
  }], null, null);
})();

// src/app/application/agentes/listar-agentes.usecase.ts
var ListarAgentesUseCase = class _ListarAgentesUseCase {
  repo = inject(AgentesHttpRepository);
  execute() {
    return this.repo.listar();
  }
  static \u0275fac = function ListarAgentesUseCase_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _ListarAgentesUseCase)();
  };
  static \u0275prov = /* @__PURE__ */ \u0275\u0275defineInjectable({ token: _ListarAgentesUseCase, factory: _ListarAgentesUseCase.\u0275fac, providedIn: "root" });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(ListarAgentesUseCase, [{
    type: Injectable,
    args: [{ providedIn: "root" }]
  }], null, null);
})();

// src/app/ui/general-info/components/agente-select.component.ts
var _forTrack0 = ($index, $item) => $item.id;
function AgenteSelectComponent_Conditional_3_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275domElementStart(0, "div", 2);
    \u0275\u0275text(1, "Cargando agentes...");
    \u0275\u0275domElementEnd();
  }
}
function AgenteSelectComponent_Conditional_4_Template(rf, ctx) {
  if (rf & 1) {
    const _r1 = \u0275\u0275getCurrentView();
    \u0275\u0275domElementStart(0, "div", 3)(1, "p", 5);
    \u0275\u0275text(2);
    \u0275\u0275domElementEnd();
    \u0275\u0275domElementStart(3, "button", 6);
    \u0275\u0275domListener("click", function AgenteSelectComponent_Conditional_4_Template_button_click_3_listener() {
      \u0275\u0275restoreView(_r1);
      const ctx_r1 = \u0275\u0275nextContext();
      return \u0275\u0275resetView(ctx_r1.onRetry());
    });
    \u0275\u0275text(4, "Reintentar");
    \u0275\u0275domElementEnd()();
  }
  if (rf & 2) {
    const ctx_r1 = \u0275\u0275nextContext();
    \u0275\u0275advance(2);
    \u0275\u0275textInterpolate(ctx_r1.errorMsg);
  }
}
function AgenteSelectComponent_Conditional_5_For_4_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275domElementStart(0, "option", 9);
    \u0275\u0275text(1);
    \u0275\u0275domElementEnd();
  }
  if (rf & 2) {
    const agente_r4 = ctx.$implicit;
    \u0275\u0275domProperty("value", agente_r4.id)("disabled", !agente_r4.activo);
    \u0275\u0275advance();
    \u0275\u0275textInterpolate2(" ", agente_r4.nombre, "", !agente_r4.activo ? " (inactivo)" : "", " ");
  }
}
function AgenteSelectComponent_Conditional_5_Template(rf, ctx) {
  if (rf & 1) {
    const _r3 = \u0275\u0275getCurrentView();
    \u0275\u0275domElementStart(0, "select", 7);
    \u0275\u0275domListener("change", function AgenteSelectComponent_Conditional_5_Template_select_change_0_listener($event) {
      \u0275\u0275restoreView(_r3);
      const ctx_r1 = \u0275\u0275nextContext();
      return \u0275\u0275resetView(ctx_r1.onChange($event));
    });
    \u0275\u0275domElementStart(1, "option", 8);
    \u0275\u0275text(2, "Seleccione un agente");
    \u0275\u0275domElementEnd();
    \u0275\u0275repeaterCreate(3, AgenteSelectComponent_Conditional_5_For_4_Template, 2, 4, "option", 9, _forTrack0);
    \u0275\u0275domElementEnd();
  }
  if (rf & 2) {
    const ctx_r1 = \u0275\u0275nextContext();
    \u0275\u0275domProperty("value", ctx_r1.value);
    \u0275\u0275advance(3);
    \u0275\u0275repeater(ctx_r1.agentes);
  }
}
var AgenteSelectComponent = class _AgenteSelectComponent {
  agentes = [];
  value = "";
  loading = false;
  errorMsg = "";
  valueChange = new EventEmitter();
  retryLoad = new EventEmitter();
  onChange(event) {
    const select = event.target;
    this.valueChange.emit(select.value);
  }
  onRetry() {
    this.retryLoad.emit();
  }
  static \u0275fac = function AgenteSelectComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _AgenteSelectComponent)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _AgenteSelectComponent, selectors: [["app-agente-select"]], inputs: { agentes: "agentes", value: "value", loading: "loading", errorMsg: "errorMsg" }, outputs: { valueChange: "valueChange", retryLoad: "retryLoad" }, decls: 6, vars: 1, consts: [[1, "field"], ["for", "agente-select", 1, "field-label"], [1, "field-input", "agente-loading"], [1, "agente-error"], ["id", "agente-select", 1, "field-input", 3, "value"], [1, "field-error"], ["type", "button", 1, "btn", "secondary", "sm", 3, "click"], ["id", "agente-select", 1, "field-input", 3, "change", "value"], ["value", ""], [3, "value", "disabled"]], template: function AgenteSelectComponent_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275domElementStart(0, "div", 0)(1, "label", 1);
      \u0275\u0275text(2, "Agente");
      \u0275\u0275domElementEnd();
      \u0275\u0275conditionalCreate(3, AgenteSelectComponent_Conditional_3_Template, 2, 0, "div", 2)(4, AgenteSelectComponent_Conditional_4_Template, 5, 1, "div", 3)(5, AgenteSelectComponent_Conditional_5_Template, 5, 1, "select", 4);
      \u0275\u0275domElementEnd();
    }
    if (rf & 2) {
      \u0275\u0275advance(3);
      \u0275\u0275conditional(ctx.loading ? 3 : ctx.errorMsg ? 4 : 5);
    }
  }, dependencies: [CommonModule], styles: ["\n.agente-loading[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  color: var(--ohs-fg-muted);\n  font-style: italic;\n}\n.agente-error[_ngcontent-%COMP%] {\n  display: flex;\n  flex-direction: column;\n  gap: 6px;\n}\n/*# sourceMappingURL=agente-select.component.css.map */"] });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(AgenteSelectComponent, [{
    type: Component,
    args: [{ selector: "app-agente-select", standalone: true, imports: [CommonModule], template: `<div class="field">
  <label class="field-label" for="agente-select">Agente</label>

  @if (loading) {
    <div class="field-input agente-loading">Cargando agentes...</div>
  } @else if (errorMsg) {
    <div class="agente-error">
      <p class="field-error">{{ errorMsg }}</p>
      <button class="btn secondary sm" type="button" (click)="onRetry()">Reintentar</button>
    </div>
  } @else {
    <select
      id="agente-select"
      class="field-input"
      [value]="value"
      (change)="onChange($event)"
    >
      <option value="">Seleccione un agente</option>
      @for (agente of agentes; track agente.id) {
        <option [value]="agente.id" [disabled]="!agente.activo">
          {{ agente.nombre }}{{ !agente.activo ? ' (inactivo)' : '' }}
        </option>
      }
    </select>
  }
</div>
`, styles: ["/* src/app/ui/general-info/components/agente-select.component.css */\n.agente-loading {\n  display: flex;\n  align-items: center;\n  color: var(--ohs-fg-muted);\n  font-style: italic;\n}\n.agente-error {\n  display: flex;\n  flex-direction: column;\n  gap: 6px;\n}\n/*# sourceMappingURL=agente-select.component.css.map */\n"] }]
  }], null, { agentes: [{
    type: Input
  }], value: [{
    type: Input
  }], loading: [{
    type: Input
  }], errorMsg: [{
    type: Input
  }], valueChange: [{
    type: Output
  }], retryLoad: [{
    type: Output
  }] });
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(AgenteSelectComponent, { className: "AgenteSelectComponent", filePath: "src/app/ui/general-info/components/agente-select.component.ts", lineNumber: 12 });
})();

// src/app/ui/general-info/components/vigencia-section.component.ts
function VigenciaSectionComponent_Conditional_12_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "p", 8);
    \u0275\u0275text(1, " Duracion: ");
    \u0275\u0275elementStart(2, "span", 10);
    \u0275\u0275text(3);
    \u0275\u0275elementEnd();
    \u0275\u0275text(4, " dias ");
    \u0275\u0275elementEnd();
  }
  if (rf & 2) {
    const ctx_r0 = \u0275\u0275nextContext();
    \u0275\u0275advance(3);
    \u0275\u0275textInterpolate(ctx_r0.diasCobertura());
  }
}
function VigenciaSectionComponent_Conditional_13_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "p", 9);
    \u0275\u0275text(1, " La vigencia minima es de 30 dias. ");
    \u0275\u0275elementEnd();
  }
}
var VigenciaSectionComponent = class _VigenciaSectionComponent {
  fechaInicio = "";
  fechaFin = "";
  fechasChange = new EventEmitter();
  inicioLocal = signal("", ...ngDevMode ? [{ debugName: "inicioLocal" }] : (
    /* istanbul ignore next */
    []
  ));
  finLocal = signal("", ...ngDevMode ? [{ debugName: "finLocal" }] : (
    /* istanbul ignore next */
    []
  ));
  diasCobertura = computed(() => {
    const inicio = this.inicioLocal();
    const fin = this.finLocal();
    if (!inicio || !fin)
      return 0;
    const msPerDay = 1e3 * 60 * 60 * 24;
    const diff = new Date(fin).getTime() - new Date(inicio).getTime();
    return Math.max(0, Math.round(diff / msPerDay));
  }, ...ngDevMode ? [{ debugName: "diasCobertura" }] : (
    /* istanbul ignore next */
    []
  ));
  vigenciaCorta = computed(() => {
    const dias = this.diasCobertura();
    return dias > 0 && dias < 30;
  }, ...ngDevMode ? [{ debugName: "vigenciaCorta" }] : (
    /* istanbul ignore next */
    []
  ));
  today = (/* @__PURE__ */ new Date()).toISOString().split("T")[0];
  minFechaFin = computed(() => {
    const inicio = this.inicioLocal();
    if (!inicio)
      return this.today;
    const d = new Date(inicio);
    d.setDate(d.getDate() + 30);
    return d.toISOString().split("T")[0];
  }, ...ngDevMode ? [{ debugName: "minFechaFin" }] : (
    /* istanbul ignore next */
    []
  ));
  ngOnChanges(changes) {
    if (changes["fechaInicio"] && changes["fechaInicio"].currentValue !== this.inicioLocal()) {
      this.inicioLocal.set(changes["fechaInicio"].currentValue ?? "");
    }
    if (changes["fechaFin"] && changes["fechaFin"].currentValue !== this.finLocal()) {
      this.finLocal.set(changes["fechaFin"].currentValue ?? "");
    }
  }
  onInicioChange(value) {
    this.inicioLocal.set(value);
    this.emitChange();
  }
  onFinChange(value) {
    this.finLocal.set(value);
    this.emitChange();
  }
  emitChange() {
    this.fechasChange.emit({
      inicio: this.inicioLocal(),
      fin: this.finLocal()
    });
  }
  static \u0275fac = function VigenciaSectionComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _VigenciaSectionComponent)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _VigenciaSectionComponent, selectors: [["app-vigencia-section"]], inputs: { fechaInicio: "fechaInicio", fechaFin: "fechaFin" }, outputs: { fechasChange: "fechasChange" }, features: [\u0275\u0275NgOnChangesFeature], decls: 14, vars: 6, consts: [[1, "vigencia-section"], [1, "section-title"], [1, "vigencia-fields"], [1, "field"], ["for", "fecha-inicio", 1, "field-label"], ["id", "fecha-inicio", "type", "date", "name", "fechaInicio", 1, "field-input", 3, "ngModelChange", "min", "ngModel"], ["for", "fecha-fin", 1, "field-label"], ["id", "fecha-fin", "type", "date", "name", "fechaFin", 1, "field-input", 3, "ngModelChange", "min", "ngModel"], [1, "duracion-info"], [1, "alert", "alert-warning", "vigencia-warning"], [1, "mono", "font-medium"]], template: function VigenciaSectionComponent_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275elementStart(0, "div", 0)(1, "h3", 1);
      \u0275\u0275text(2, "Vigencia");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(3, "div", 2)(4, "div", 3)(5, "label", 4);
      \u0275\u0275text(6, "Fecha de inicio");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(7, "input", 5);
      \u0275\u0275listener("ngModelChange", function VigenciaSectionComponent_Template_input_ngModelChange_7_listener($event) {
        return ctx.onInicioChange($event);
      });
      \u0275\u0275elementEnd()();
      \u0275\u0275elementStart(8, "div", 3)(9, "label", 6);
      \u0275\u0275text(10, "Fecha de fin");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(11, "input", 7);
      \u0275\u0275listener("ngModelChange", function VigenciaSectionComponent_Template_input_ngModelChange_11_listener($event) {
        return ctx.onFinChange($event);
      });
      \u0275\u0275elementEnd()()();
      \u0275\u0275conditionalCreate(12, VigenciaSectionComponent_Conditional_12_Template, 5, 1, "p", 8);
      \u0275\u0275conditionalCreate(13, VigenciaSectionComponent_Conditional_13_Template, 2, 0, "p", 9);
      \u0275\u0275elementEnd();
    }
    if (rf & 2) {
      \u0275\u0275advance(7);
      \u0275\u0275property("min", ctx.today)("ngModel", ctx.inicioLocal());
      \u0275\u0275advance(4);
      \u0275\u0275property("min", ctx.minFechaFin())("ngModel", ctx.finLocal());
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.diasCobertura() > 0 ? 12 : -1);
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.vigenciaCorta() ? 13 : -1);
    }
  }, dependencies: [FormsModule, DefaultValueAccessor, NgControlStatus, NgModel], styles: ["\n.vigencia-section[_ngcontent-%COMP%] {\n  display: flex;\n  flex-direction: column;\n  gap: 12px;\n}\n.section-title[_ngcontent-%COMP%] {\n  font-size: 13px;\n  font-weight: 600;\n  color: var(--ohs-neutral-700);\n  margin: 0;\n}\n.vigencia-fields[_ngcontent-%COMP%] {\n  display: grid;\n  grid-template-columns: 1fr 1fr;\n  gap: 16px;\n}\n.duracion-info[_ngcontent-%COMP%] {\n  font-size: 12px;\n  color: var(--ohs-fg-muted);\n}\n.vigencia-warning[_ngcontent-%COMP%] {\n  margin: 0;\n}\n/*# sourceMappingURL=vigencia-section.component.css.map */"] });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(VigenciaSectionComponent, [{
    type: Component,
    args: [{ selector: "app-vigencia-section", standalone: true, imports: [FormsModule], template: '<div class="vigencia-section">\n  <h3 class="section-title">Vigencia</h3>\n\n  <div class="vigencia-fields">\n    <div class="field">\n      <label class="field-label" for="fecha-inicio">Fecha de inicio</label>\n      <input\n        id="fecha-inicio"\n        class="field-input"\n        type="date"\n        [min]="today"\n        [ngModel]="inicioLocal()"\n        (ngModelChange)="onInicioChange($event)"\n        name="fechaInicio"\n      />\n    </div>\n\n    <div class="field">\n      <label class="field-label" for="fecha-fin">Fecha de fin</label>\n      <input\n        id="fecha-fin"\n        class="field-input"\n        type="date"\n        [min]="minFechaFin()"\n        [ngModel]="finLocal()"\n        (ngModelChange)="onFinChange($event)"\n        name="fechaFin"\n      />\n    </div>\n  </div>\n\n  @if (diasCobertura() > 0) {\n    <p class="duracion-info">\n      Duracion: <span class="mono font-medium">{{ diasCobertura() }}</span> dias\n    </p>\n  }\n\n  @if (vigenciaCorta()) {\n    <p class="alert alert-warning vigencia-warning">\n      La vigencia minima es de 30 dias.\n    </p>\n  }\n</div>\n', styles: ["/* src/app/ui/general-info/components/vigencia-section.component.css */\n.vigencia-section {\n  display: flex;\n  flex-direction: column;\n  gap: 12px;\n}\n.section-title {\n  font-size: 13px;\n  font-weight: 600;\n  color: var(--ohs-neutral-700);\n  margin: 0;\n}\n.vigencia-fields {\n  display: grid;\n  grid-template-columns: 1fr 1fr;\n  gap: 16px;\n}\n.duracion-info {\n  font-size: 12px;\n  color: var(--ohs-fg-muted);\n}\n.vigencia-warning {\n  margin: 0;\n}\n/*# sourceMappingURL=vigencia-section.component.css.map */\n"] }]
  }], null, { fechaInicio: [{
    type: Input
  }], fechaFin: [{
    type: Input
  }], fechasChange: [{
    type: Output
  }] });
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(VigenciaSectionComponent, { className: "VigenciaSectionComponent", filePath: "src/app/ui/general-info/components/vigencia-section.component.ts", lineNumber: 11 });
})();

// src/app/ui/general-info/components/datos-generales-form.component.ts
function DatosGeneralesFormComponent_Conditional_9_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "span", 7);
    \u0275\u0275text(1, "El nombre es obligatorio.");
    \u0275\u0275elementEnd();
  }
}
function DatosGeneralesFormComponent_Conditional_10_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "span", 7);
    \u0275\u0275text(1, "Minimo 2 caracteres.");
    \u0275\u0275elementEnd();
  }
}
function DatosGeneralesFormComponent_Conditional_23_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "span", 7);
    \u0275\u0275text(1, "El numero de identificacion es obligatorio.");
    \u0275\u0275elementEnd();
  }
}
function DatosGeneralesFormComponent_Conditional_24_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "span", 7);
    \u0275\u0275text(1, "La cedula debe tener entre 8 y 10 digitos.");
    \u0275\u0275elementEnd();
  }
}
function DatosGeneralesFormComponent_Conditional_25_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "span", 7);
    \u0275\u0275text(1, "El NIT debe tener exactamente 9 digitos.");
    \u0275\u0275elementEnd();
  }
}
function DatosGeneralesFormComponent_Conditional_30_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "span", 7);
    \u0275\u0275text(1, "El domicilio es obligatorio.");
    \u0275\u0275elementEnd();
  }
}
function DatosGeneralesFormComponent_Conditional_31_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "span", 7);
    \u0275\u0275text(1, "Minimo 5 caracteres.");
    \u0275\u0275elementEnd();
  }
}
function DatosGeneralesFormComponent_Conditional_42_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275text(0, " Guardando... ");
  }
}
function DatosGeneralesFormComponent_Conditional_43_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275text(0, " Guardar y continuar ");
  }
}
function cedulaValidator(control) {
  const value = (control.value ?? "").replace(/\D/g, "");
  if (!value)
    return null;
  return value.length >= 8 && value.length <= 10 ? null : { cedula: true };
}
function nitValidator(control) {
  const value = (control.value ?? "").replace(/\D/g, "");
  if (!value)
    return null;
  return value.length === 9 ? null : { nit: true };
}
var DatosGeneralesFormComponent = class _DatosGeneralesFormComponent {
  fb;
  cotizacion = null;
  agentes = [];
  agentesLoading = false;
  agentesError = "";
  saving = false;
  save = new EventEmitter();
  retryLoadAgentes = new EventEmitter();
  agenteId = signal("", ...ngDevMode ? [{ debugName: "agenteId" }] : (
    /* istanbul ignore next */
    []
  ));
  fechaInicio = signal("", ...ngDevMode ? [{ debugName: "fechaInicio" }] : (
    /* istanbul ignore next */
    []
  ));
  fechaFin = signal("", ...ngDevMode ? [{ debugName: "fechaFin" }] : (
    /* istanbul ignore next */
    []
  ));
  form;
  constructor(fb) {
    this.fb = fb;
    this.form = this.fb.group({
      nombreAsegurado: ["", [Validators.required, Validators.minLength(2)]],
      tipoIdentificacion: ["CEDULA", [Validators.required]],
      numeroIdentificacion: ["", [Validators.required, this.identificationValidator.bind(this)]],
      domicilio: ["", [Validators.required, Validators.minLength(5)]]
    });
    this.form.get("tipoIdentificacion")?.valueChanges.subscribe(() => {
      this.form.get("numeroIdentificacion")?.updateValueAndValidity();
    });
  }
  ngOnChanges(changes) {
    if (changes["cotizacion"] && this.cotizacion) {
      this.form.patchValue({ tipoIdentificacion: "CEDULA" });
    }
  }
  identificationValidator(control) {
    const tipo = this.form?.get("tipoIdentificacion")?.value;
    if (tipo === "NIT")
      return nitValidator(control);
    return cedulaValidator(control);
  }
  get tipoId() {
    return this.form.get("tipoIdentificacion")?.value ?? "CEDULA";
  }
  get formInvalid() {
    return this.form.invalid || !this.agenteId() || !this.fechaInicio() || !this.fechaFin();
  }
  onAgenteChange(id) {
    this.agenteId.set(id);
  }
  onFechasChange(fechas) {
    this.fechaInicio.set(fechas.inicio);
    this.fechaFin.set(fechas.fin);
  }
  onRetryAgentes() {
    this.retryLoadAgentes.emit();
  }
  onSubmit() {
    if (this.form.invalid || !this.agenteId() || !this.fechaInicio() || !this.fechaFin()) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.value;
    const request = {
      nombreAsegurado: raw.nombreAsegurado.trim(),
      tipoIdentificacion: raw.tipoIdentificacion,
      numeroIdentificacion: raw.numeroIdentificacion.replace(/\D/g, ""),
      domicilio: raw.domicilio.trim(),
      agenteId: this.agenteId(),
      fechaInicio: this.fechaInicio(),
      fechaFin: this.fechaFin(),
      version: this.cotizacion?.version ?? 0
    };
    this.save.emit(request);
  }
  fieldHasError(field, error) {
    const ctrl = this.form.get(field);
    if (!ctrl?.invalid || !ctrl.touched)
      return false;
    return error ? ctrl.hasError(error) : true;
  }
  static \u0275fac = function DatosGeneralesFormComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _DatosGeneralesFormComponent)(\u0275\u0275directiveInject(FormBuilder));
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _DatosGeneralesFormComponent, selectors: [["app-datos-generales-form"]], inputs: { cotizacion: "cotizacion", agentes: "agentes", agentesLoading: "agentesLoading", agentesError: "agentesError", saving: "saving" }, outputs: { save: "save", retryLoadAgentes: "retryLoadAgentes" }, features: [\u0275\u0275NgOnChangesFeature], decls: 44, vars: 23, consts: [["novalidate", "", 1, "datos-form", 3, "ngSubmit", "formGroup"], [1, "form-section"], [1, "section-title"], [1, "fields-grid"], [1, "field"], ["for", "nombre-asegurado", 1, "field-label"], ["id", "nombre-asegurado", "type", "text", "formControlName", "nombreAsegurado", "placeholder", "Nombre completo", "autocomplete", "off", 1, "field-input"], [1, "field-error"], ["for", "tipo-id", 1, "field-label"], ["id", "tipo-id", "formControlName", "tipoIdentificacion", 1, "field-input"], ["value", "CEDULA"], ["value", "NIT"], ["for", "numero-id", 1, "field-label"], ["id", "numero-id", "type", "text", "formControlName", "numeroIdentificacion", "autocomplete", "off", 1, "field-input", "mono", 3, "placeholder"], [1, "field", "field--full"], ["for", "domicilio", 1, "field-label"], ["id", "domicilio", "type", "text", "formControlName", "domicilio", "placeholder", "Direccion completa", "autocomplete", "off", 1, "field-input"], [3, "valueChange", "retryLoad", "agentes", "value", "loading", "errorMsg"], [3, "fechasChange", "fechaInicio", "fechaFin"], [1, "form-actions"], ["type", "submit", 1, "btn", "primary", 3, "disabled"]], template: function DatosGeneralesFormComponent_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275elementStart(0, "form", 0);
      \u0275\u0275listener("ngSubmit", function DatosGeneralesFormComponent_Template_form_ngSubmit_0_listener() {
        return ctx.onSubmit();
      });
      \u0275\u0275elementStart(1, "fieldset", 1)(2, "legend", 2);
      \u0275\u0275text(3, "Datos del asegurado");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(4, "div", 3)(5, "div", 4)(6, "label", 5);
      \u0275\u0275text(7, "Nombre del asegurado");
      \u0275\u0275elementEnd();
      \u0275\u0275element(8, "input", 6);
      \u0275\u0275conditionalCreate(9, DatosGeneralesFormComponent_Conditional_9_Template, 2, 0, "span", 7);
      \u0275\u0275conditionalCreate(10, DatosGeneralesFormComponent_Conditional_10_Template, 2, 0, "span", 7);
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(11, "div", 4)(12, "label", 8);
      \u0275\u0275text(13, "Tipo de identificacion");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(14, "select", 9)(15, "option", 10);
      \u0275\u0275text(16, "Cedula");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(17, "option", 11);
      \u0275\u0275text(18, "NIT");
      \u0275\u0275elementEnd()()();
      \u0275\u0275elementStart(19, "div", 4)(20, "label", 12);
      \u0275\u0275text(21, "Numero de identificacion");
      \u0275\u0275elementEnd();
      \u0275\u0275element(22, "input", 13);
      \u0275\u0275conditionalCreate(23, DatosGeneralesFormComponent_Conditional_23_Template, 2, 0, "span", 7);
      \u0275\u0275conditionalCreate(24, DatosGeneralesFormComponent_Conditional_24_Template, 2, 0, "span", 7);
      \u0275\u0275conditionalCreate(25, DatosGeneralesFormComponent_Conditional_25_Template, 2, 0, "span", 7);
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(26, "div", 14)(27, "label", 15);
      \u0275\u0275text(28, "Domicilio");
      \u0275\u0275elementEnd();
      \u0275\u0275element(29, "input", 16);
      \u0275\u0275conditionalCreate(30, DatosGeneralesFormComponent_Conditional_30_Template, 2, 0, "span", 7);
      \u0275\u0275conditionalCreate(31, DatosGeneralesFormComponent_Conditional_31_Template, 2, 0, "span", 7);
      \u0275\u0275elementEnd()()();
      \u0275\u0275elementStart(32, "fieldset", 1)(33, "legend", 2);
      \u0275\u0275text(34, "Agente responsable");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(35, "app-agente-select", 17);
      \u0275\u0275listener("valueChange", function DatosGeneralesFormComponent_Template_app_agente_select_valueChange_35_listener($event) {
        return ctx.onAgenteChange($event);
      })("retryLoad", function DatosGeneralesFormComponent_Template_app_agente_select_retryLoad_35_listener() {
        return ctx.onRetryAgentes();
      });
      \u0275\u0275elementEnd()();
      \u0275\u0275elementStart(36, "fieldset", 1)(37, "legend", 2);
      \u0275\u0275text(38, "Vigencia de la poliza");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(39, "app-vigencia-section", 18);
      \u0275\u0275listener("fechasChange", function DatosGeneralesFormComponent_Template_app_vigencia_section_fechasChange_39_listener($event) {
        return ctx.onFechasChange($event);
      });
      \u0275\u0275elementEnd()();
      \u0275\u0275elementStart(40, "div", 19)(41, "button", 20);
      \u0275\u0275conditionalCreate(42, DatosGeneralesFormComponent_Conditional_42_Template, 1, 0)(43, DatosGeneralesFormComponent_Conditional_43_Template, 1, 0);
      \u0275\u0275elementEnd()()();
    }
    if (rf & 2) {
      \u0275\u0275property("formGroup", ctx.form);
      \u0275\u0275advance(8);
      \u0275\u0275classProp("field-input--error", ctx.fieldHasError("nombreAsegurado"));
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.fieldHasError("nombreAsegurado", "required") ? 9 : -1);
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.fieldHasError("nombreAsegurado", "minlength") ? 10 : -1);
      \u0275\u0275advance(12);
      \u0275\u0275classProp("field-input--error", ctx.fieldHasError("numeroIdentificacion"));
      \u0275\u0275property("placeholder", ctx.tipoId === "NIT" ? "9 digitos" : "8-10 digitos");
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.fieldHasError("numeroIdentificacion", "required") ? 23 : -1);
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.fieldHasError("numeroIdentificacion", "cedula") ? 24 : -1);
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.fieldHasError("numeroIdentificacion", "nit") ? 25 : -1);
      \u0275\u0275advance(4);
      \u0275\u0275classProp("field-input--error", ctx.fieldHasError("domicilio"));
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.fieldHasError("domicilio", "required") ? 30 : -1);
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.fieldHasError("domicilio", "minlength") ? 31 : -1);
      \u0275\u0275advance(4);
      \u0275\u0275property("agentes", ctx.agentes)("value", ctx.agenteId())("loading", ctx.agentesLoading)("errorMsg", ctx.agentesError);
      \u0275\u0275advance(4);
      \u0275\u0275property("fechaInicio", ctx.fechaInicio())("fechaFin", ctx.fechaFin());
      \u0275\u0275advance(2);
      \u0275\u0275property("disabled", ctx.formInvalid || ctx.saving);
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.saving ? 42 : 43);
    }
  }, dependencies: [ReactiveFormsModule, \u0275NgNoValidate, NgSelectOption, \u0275NgSelectMultipleOption, DefaultValueAccessor, SelectControlValueAccessor, NgControlStatus, NgControlStatusGroup, FormGroupDirective, FormControlName, AgenteSelectComponent, VigenciaSectionComponent], styles: ["\n.datos-form[_ngcontent-%COMP%] {\n  display: flex;\n  flex-direction: column;\n  gap: 24px;\n}\n.form-section[_ngcontent-%COMP%] {\n  border: none;\n  padding: 0;\n  margin: 0;\n  display: flex;\n  flex-direction: column;\n  gap: 16px;\n}\n.section-title[_ngcontent-%COMP%] {\n  font-size: 13px;\n  font-weight: 600;\n  color: var(--ohs-neutral-700);\n  padding: 0 0 4px 0;\n  border-bottom: 1px solid var(--ohs-border);\n  margin-bottom: 4px;\n  width: 100%;\n}\n.fields-grid[_ngcontent-%COMP%] {\n  display: grid;\n  grid-template-columns: 1fr 1fr;\n  gap: 16px;\n}\n.field--full[_ngcontent-%COMP%] {\n  grid-column: 1 / -1;\n}\n.form-actions[_ngcontent-%COMP%] {\n  display: flex;\n  justify-content: flex-end;\n  padding-top: 8px;\n  border-top: 1px solid var(--ohs-border);\n}\n/*# sourceMappingURL=datos-generales-form.component.css.map */"] });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(DatosGeneralesFormComponent, [{
    type: Component,
    args: [{ selector: "app-datos-generales-form", standalone: true, imports: [ReactiveFormsModule, AgenteSelectComponent, VigenciaSectionComponent], template: `<form [formGroup]="form" (ngSubmit)="onSubmit()" class="datos-form" novalidate>

  <!-- Datos del asegurado -->
  <fieldset class="form-section">
    <legend class="section-title">Datos del asegurado</legend>

    <div class="fields-grid">
      <div class="field">
        <label class="field-label" for="nombre-asegurado">Nombre del asegurado</label>
        <input
          id="nombre-asegurado"
          class="field-input"
          [class.field-input--error]="fieldHasError('nombreAsegurado')"
          type="text"
          formControlName="nombreAsegurado"
          placeholder="Nombre completo"
          autocomplete="off"
        />
        @if (fieldHasError('nombreAsegurado', 'required')) {
          <span class="field-error">El nombre es obligatorio.</span>
        }
        @if (fieldHasError('nombreAsegurado', 'minlength')) {
          <span class="field-error">Minimo 2 caracteres.</span>
        }
      </div>

      <div class="field">
        <label class="field-label" for="tipo-id">Tipo de identificacion</label>
        <select
          id="tipo-id"
          class="field-input"
          formControlName="tipoIdentificacion"
        >
          <option value="CEDULA">Cedula</option>
          <option value="NIT">NIT</option>
        </select>
      </div>

      <div class="field">
        <label class="field-label" for="numero-id">Numero de identificacion</label>
        <input
          id="numero-id"
          class="field-input mono"
          [class.field-input--error]="fieldHasError('numeroIdentificacion')"
          type="text"
          formControlName="numeroIdentificacion"
          [placeholder]="tipoId === 'NIT' ? '9 digitos' : '8-10 digitos'"
          autocomplete="off"
        />
        @if (fieldHasError('numeroIdentificacion', 'required')) {
          <span class="field-error">El numero de identificacion es obligatorio.</span>
        }
        @if (fieldHasError('numeroIdentificacion', 'cedula')) {
          <span class="field-error">La cedula debe tener entre 8 y 10 digitos.</span>
        }
        @if (fieldHasError('numeroIdentificacion', 'nit')) {
          <span class="field-error">El NIT debe tener exactamente 9 digitos.</span>
        }
      </div>

      <div class="field field--full">
        <label class="field-label" for="domicilio">Domicilio</label>
        <input
          id="domicilio"
          class="field-input"
          [class.field-input--error]="fieldHasError('domicilio')"
          type="text"
          formControlName="domicilio"
          placeholder="Direccion completa"
          autocomplete="off"
        />
        @if (fieldHasError('domicilio', 'required')) {
          <span class="field-error">El domicilio es obligatorio.</span>
        }
        @if (fieldHasError('domicilio', 'minlength')) {
          <span class="field-error">Minimo 5 caracteres.</span>
        }
      </div>
    </div>
  </fieldset>

  <!-- Agente -->
  <fieldset class="form-section">
    <legend class="section-title">Agente responsable</legend>
    <app-agente-select
      [agentes]="agentes"
      [value]="agenteId()"
      [loading]="agentesLoading"
      [errorMsg]="agentesError"
      (valueChange)="onAgenteChange($event)"
      (retryLoad)="onRetryAgentes()"
    />
  </fieldset>

  <!-- Vigencia -->
  <fieldset class="form-section">
    <legend class="section-title">Vigencia de la poliza</legend>
    <app-vigencia-section
      [fechaInicio]="fechaInicio()"
      [fechaFin]="fechaFin()"
      (fechasChange)="onFechasChange($event)"
    />
  </fieldset>

  <!-- Actions -->
  <div class="form-actions">
    <button
      class="btn primary"
      type="submit"
      [disabled]="formInvalid || saving"
    >
      @if (saving) {
        Guardando...
      } @else {
        Guardar y continuar
      }
    </button>
  </div>

</form>
`, styles: ["/* src/app/ui/general-info/components/datos-generales-form.component.css */\n.datos-form {\n  display: flex;\n  flex-direction: column;\n  gap: 24px;\n}\n.form-section {\n  border: none;\n  padding: 0;\n  margin: 0;\n  display: flex;\n  flex-direction: column;\n  gap: 16px;\n}\n.section-title {\n  font-size: 13px;\n  font-weight: 600;\n  color: var(--ohs-neutral-700);\n  padding: 0 0 4px 0;\n  border-bottom: 1px solid var(--ohs-border);\n  margin-bottom: 4px;\n  width: 100%;\n}\n.fields-grid {\n  display: grid;\n  grid-template-columns: 1fr 1fr;\n  gap: 16px;\n}\n.field--full {\n  grid-column: 1 / -1;\n}\n.form-actions {\n  display: flex;\n  justify-content: flex-end;\n  padding-top: 8px;\n  border-top: 1px solid var(--ohs-border);\n}\n/*# sourceMappingURL=datos-generales-form.component.css.map */\n"] }]
  }], () => [{ type: FormBuilder }], { cotizacion: [{
    type: Input
  }], agentes: [{
    type: Input
  }], agentesLoading: [{
    type: Input
  }], agentesError: [{
    type: Input
  }], saving: [{
    type: Input
  }], save: [{
    type: Output
  }], retryLoadAgentes: [{
    type: Output
  }] });
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(DatosGeneralesFormComponent, { className: "DatosGeneralesFormComponent", filePath: "src/app/ui/general-info/components/datos-generales-form.component.ts", lineNumber: 27 });
})();

// src/app/ui/general-info/components/conflict-modal.component.ts
function ConflictModalComponent_Conditional_0_Template(rf, ctx) {
  if (rf & 1) {
    const _r1 = \u0275\u0275getCurrentView();
    \u0275\u0275domElementStart(0, "div", 0)(1, "div", 1)(2, "div", 2);
    \u0275\u0275namespaceSVG();
    \u0275\u0275domElementStart(3, "svg", 3);
    \u0275\u0275domElement(4, "path", 4);
    \u0275\u0275domElementEnd()();
    \u0275\u0275namespaceHTML();
    \u0275\u0275domElementStart(5, "h2", 5);
    \u0275\u0275text(6, "Conflicto de edicion");
    \u0275\u0275domElementEnd();
    \u0275\u0275domElementStart(7, "p", 6);
    \u0275\u0275text(8, " Otro usuario modifico este registro mientras lo editabas. Debes recargar la version mas reciente para continuar. ");
    \u0275\u0275domElementEnd();
    \u0275\u0275domElementStart(9, "div", 7)(10, "button", 8);
    \u0275\u0275domListener("click", function ConflictModalComponent_Conditional_0_Template_button_click_10_listener() {
      \u0275\u0275restoreView(_r1);
      const ctx_r1 = \u0275\u0275nextContext();
      return \u0275\u0275resetView(ctx_r1.onCancel());
    });
    \u0275\u0275text(11, "Cancelar");
    \u0275\u0275domElementEnd();
    \u0275\u0275domElementStart(12, "button", 9);
    \u0275\u0275domListener("click", function ConflictModalComponent_Conditional_0_Template_button_click_12_listener() {
      \u0275\u0275restoreView(_r1);
      const ctx_r1 = \u0275\u0275nextContext();
      return \u0275\u0275resetView(ctx_r1.onReload());
    });
    \u0275\u0275text(13, "Recargar");
    \u0275\u0275domElementEnd()()()();
  }
}
var ConflictModalComponent = class _ConflictModalComponent {
  isOpen = false;
  reload = new EventEmitter();
  cancel = new EventEmitter();
  onReload() {
    this.reload.emit();
  }
  onCancel() {
    this.cancel.emit();
  }
  static \u0275fac = function ConflictModalComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _ConflictModalComponent)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _ConflictModalComponent, selectors: [["app-conflict-modal"]], inputs: { isOpen: "isOpen" }, outputs: { reload: "reload", cancel: "cancel" }, decls: 1, vars: 1, consts: [[1, "modal-backdrop"], ["role", "dialog", "aria-modal", "true", "aria-labelledby", "conflict-title", 1, "modal-box"], [1, "modal-icon"], ["width", "24", "height", "24", "viewBox", "0 0 24 24", "fill", "none", "stroke", "currentColor", "stroke-width", "2"], ["d", "M12 9v4m0 4h.01M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"], ["id", "conflict-title", 1, "modal-title"], [1, "modal-message"], [1, "modal-actions"], ["type", "button", 1, "btn", "secondary", 3, "click"], ["type", "button", 1, "btn", "primary", 3, "click"]], template: function ConflictModalComponent_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275conditionalCreate(0, ConflictModalComponent_Conditional_0_Template, 14, 0, "div", 0);
    }
    if (rf & 2) {
      \u0275\u0275conditional(ctx.isOpen ? 0 : -1);
    }
  }, dependencies: [CommonModule], styles: ["\n.modal-backdrop[_ngcontent-%COMP%] {\n  position: fixed;\n  inset: 0;\n  background: rgba(15, 20, 34, 0.5);\n  display: flex;\n  align-items: center;\n  justify-content: center;\n  z-index: 1000;\n  padding: 24px;\n}\n.modal-box[_ngcontent-%COMP%] {\n  background: var(--ohs-surface);\n  border: 1px solid var(--ohs-border);\n  border-radius: var(--radius-lg);\n  box-shadow: var(--shadow-lg);\n  padding: 28px 32px;\n  max-width: 420px;\n  width: 100%;\n  display: flex;\n  flex-direction: column;\n  align-items: center;\n  gap: 12px;\n  text-align: center;\n}\n.modal-icon[_ngcontent-%COMP%] {\n  color: var(--ohs-warning);\n  display: flex;\n  align-items: center;\n  justify-content: center;\n  width: 48px;\n  height: 48px;\n  background: var(--ohs-warning-bg);\n  border-radius: 50%;\n}\n.modal-title[_ngcontent-%COMP%] {\n  font-size: 16px;\n  font-weight: 600;\n  color: var(--ohs-fg);\n  margin: 0;\n}\n.modal-message[_ngcontent-%COMP%] {\n  font-size: 13px;\n  color: var(--ohs-fg-muted);\n  line-height: 1.5;\n}\n.modal-actions[_ngcontent-%COMP%] {\n  display: flex;\n  gap: 8px;\n  margin-top: 8px;\n  width: 100%;\n  justify-content: flex-end;\n}\n/*# sourceMappingURL=conflict-modal.component.css.map */"] });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(ConflictModalComponent, [{
    type: Component,
    args: [{ selector: "app-conflict-modal", standalone: true, imports: [CommonModule], template: '@if (isOpen) {\n  <div class="modal-backdrop">\n    <div class="modal-box" role="dialog" aria-modal="true" aria-labelledby="conflict-title">\n      <div class="modal-icon">\n        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">\n          <path d="M12 9v4m0 4h.01M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/>\n        </svg>\n      </div>\n      <h2 id="conflict-title" class="modal-title">Conflicto de edicion</h2>\n      <p class="modal-message">\n        Otro usuario modifico este registro mientras lo editabas.\n        Debes recargar la version mas reciente para continuar.\n      </p>\n      <div class="modal-actions">\n        <button class="btn secondary" type="button" (click)="onCancel()">Cancelar</button>\n        <button class="btn primary" type="button" (click)="onReload()">Recargar</button>\n      </div>\n    </div>\n  </div>\n}\n', styles: ["/* src/app/ui/general-info/components/conflict-modal.component.css */\n.modal-backdrop {\n  position: fixed;\n  inset: 0;\n  background: rgba(15, 20, 34, 0.5);\n  display: flex;\n  align-items: center;\n  justify-content: center;\n  z-index: 1000;\n  padding: 24px;\n}\n.modal-box {\n  background: var(--ohs-surface);\n  border: 1px solid var(--ohs-border);\n  border-radius: var(--radius-lg);\n  box-shadow: var(--shadow-lg);\n  padding: 28px 32px;\n  max-width: 420px;\n  width: 100%;\n  display: flex;\n  flex-direction: column;\n  align-items: center;\n  gap: 12px;\n  text-align: center;\n}\n.modal-icon {\n  color: var(--ohs-warning);\n  display: flex;\n  align-items: center;\n  justify-content: center;\n  width: 48px;\n  height: 48px;\n  background: var(--ohs-warning-bg);\n  border-radius: 50%;\n}\n.modal-title {\n  font-size: 16px;\n  font-weight: 600;\n  color: var(--ohs-fg);\n  margin: 0;\n}\n.modal-message {\n  font-size: 13px;\n  color: var(--ohs-fg-muted);\n  line-height: 1.5;\n}\n.modal-actions {\n  display: flex;\n  gap: 8px;\n  margin-top: 8px;\n  width: 100%;\n  justify-content: flex-end;\n}\n/*# sourceMappingURL=conflict-modal.component.css.map */\n"] }]
  }], null, { isOpen: [{
    type: Input
  }], reload: [{
    type: Output
  }], cancel: [{
    type: Output
  }] });
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(ConflictModalComponent, { className: "ConflictModalComponent", filePath: "src/app/ui/general-info/components/conflict-modal.component.ts", lineNumber: 11 });
})();

// src/app/ui/general-info/pages/general-info.page.ts
function GeneralInfoPage_Conditional_9_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "span");
    \u0275\u0275text(1);
    \u0275\u0275elementEnd();
  }
  if (rf & 2) {
    const cot_r1 = ctx;
    const ctx_r1 = \u0275\u0275nextContext();
    \u0275\u0275classMap(\u0275\u0275interpolate1("badge ", ctx_r1.badgeClass(cot_r1.estadoCotizacion)));
    \u0275\u0275advance();
    \u0275\u0275textInterpolate(cot_r1.estadoCotizacion);
  }
}
function GeneralInfoPage_Conditional_10_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "div", 8);
    \u0275\u0275text(1);
    \u0275\u0275elementEnd();
  }
  if (rf & 2) {
    const ctx_r1 = \u0275\u0275nextContext();
    \u0275\u0275advance();
    \u0275\u0275textInterpolate(ctx_r1.error());
  }
}
var GeneralInfoPage = class _GeneralInfoPage {
  route = inject(ActivatedRoute);
  router = inject(Router);
  guardarUseCase = inject(GuardarDatosGeneralesUseCase);
  obtenerUseCase = inject(ObtenerCotizacionUseCase);
  listarAgentesUseCase = inject(ListarAgentesUseCase);
  destroyRef = inject(DestroyRef);
  folio = signal("", ...ngDevMode ? [{ debugName: "folio" }] : (
    /* istanbul ignore next */
    []
  ));
  cotizacion = signal(null, ...ngDevMode ? [{ debugName: "cotizacion" }] : (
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
  saving = signal(false, ...ngDevMode ? [{ debugName: "saving" }] : (
    /* istanbul ignore next */
    []
  ));
  showConflictModal = signal(false, ...ngDevMode ? [{ debugName: "showConflictModal" }] : (
    /* istanbul ignore next */
    []
  ));
  agentes = signal([], ...ngDevMode ? [{ debugName: "agentes" }] : (
    /* istanbul ignore next */
    []
  ));
  agentesLoading = signal(false, ...ngDevMode ? [{ debugName: "agentesLoading" }] : (
    /* istanbul ignore next */
    []
  ));
  agentesError = signal("", ...ngDevMode ? [{ debugName: "agentesError" }] : (
    /* istanbul ignore next */
    []
  ));
  ngOnInit() {
    const folioParam = this.route.snapshot.paramMap.get("folio") ?? "";
    this.folio.set(folioParam);
    this.loadAgentes();
  }
  loadAgentes() {
    this.agentesLoading.set(true);
    this.agentesError.set("");
    this.listarAgentesUseCase.execute().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (agents) => {
        this.agentes.set(agents);
        this.agentesLoading.set(false);
      },
      error: () => {
        this.agentesError.set("No se pudo cargar la lista de agentes.");
        this.agentesLoading.set(false);
      }
    });
  }
  onSave(datos) {
    this.saving.set(true);
    this.error.set(null);
    this.guardarUseCase.execute(this.folio(), datos).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.saving.set(false);
        this.router.navigate(["/quotes", this.folio(), "locations"]);
      },
      error: (err) => {
        this.saving.set(false);
        if (err.status === 409) {
          this.showConflictModal.set(true);
        } else {
          this.error.set("No se pudo guardar los datos generales. Intenta de nuevo.");
        }
      }
    });
  }
  onReloadConflict() {
    this.showConflictModal.set(false);
    this.loading.set(true);
    this.error.set(null);
    this.obtenerUseCase.execute(this.folio()).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (cot) => {
        this.cotizacion.set(cot);
        this.loading.set(false);
      },
      error: () => {
        this.error.set("No se pudo recargar la cotizacion. Intenta de nuevo.");
        this.loading.set(false);
      }
    });
  }
  onCancelConflict() {
    this.showConflictModal.set(false);
  }
  badgeClass(estado) {
    const map2 = {
      BORRADOR: "badge--neutral",
      EN_PROCESO: "badge--warning",
      CALCULADA: "badge--success"
    };
    return map2[estado] ?? "badge--neutral";
  }
  static \u0275fac = function GeneralInfoPage_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _GeneralInfoPage)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _GeneralInfoPage, selectors: [["app-general-info-page"]], decls: 14, vars: 10, consts: [[3, "crumb"], [1, "page-content"], [1, "page-header"], [1, "page-header-left"], [1, "page-title"], [1, "page-meta"], [1, "text-muted", "mono", "text-sm"], [3, "class"], [1, "alert", "alert-error", "page-alert"], [1, "card", "form-card"], [3, "save", "retryLoadAgentes", "cotizacion", "agentes", "agentesLoading", "agentesError", "saving"], [3, "reload", "cancel", "isOpen"]], template: function GeneralInfoPage_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275elementStart(0, "ohs-shell", 0)(1, "div", 1)(2, "div", 2)(3, "div", 3)(4, "h1", 4);
      \u0275\u0275text(5, "Datos Generales");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(6, "div", 5)(7, "span", 6);
      \u0275\u0275text(8);
      \u0275\u0275elementEnd();
      \u0275\u0275conditionalCreate(9, GeneralInfoPage_Conditional_9_Template, 2, 4, "span", 7);
      \u0275\u0275elementEnd()()();
      \u0275\u0275conditionalCreate(10, GeneralInfoPage_Conditional_10_Template, 2, 1, "div", 8);
      \u0275\u0275elementStart(11, "div", 9)(12, "app-datos-generales-form", 10);
      \u0275\u0275listener("save", function GeneralInfoPage_Template_app_datos_generales_form_save_12_listener($event) {
        return ctx.onSave($event);
      })("retryLoadAgentes", function GeneralInfoPage_Template_app_datos_generales_form_retryLoadAgentes_12_listener() {
        return ctx.loadAgentes();
      });
      \u0275\u0275elementEnd()()()();
      \u0275\u0275elementStart(13, "app-conflict-modal", 11);
      \u0275\u0275listener("reload", function GeneralInfoPage_Template_app_conflict_modal_reload_13_listener() {
        return ctx.onReloadConflict();
      })("cancel", function GeneralInfoPage_Template_app_conflict_modal_cancel_13_listener() {
        return ctx.onCancelConflict();
      });
      \u0275\u0275elementEnd();
    }
    if (rf & 2) {
      let tmp_2_0;
      \u0275\u0275property("crumb", "Cotizaciones / " + ctx.folio() + " / Datos Generales");
      \u0275\u0275advance(8);
      \u0275\u0275textInterpolate(ctx.folio());
      \u0275\u0275advance();
      \u0275\u0275conditional((tmp_2_0 = ctx.cotizacion()) ? 9 : -1, tmp_2_0);
      \u0275\u0275advance();
      \u0275\u0275conditional(ctx.error() ? 10 : -1);
      \u0275\u0275advance(2);
      \u0275\u0275property("cotizacion", ctx.cotizacion())("agentes", ctx.agentes())("agentesLoading", ctx.agentesLoading())("agentesError", ctx.agentesError())("saving", ctx.saving());
      \u0275\u0275advance();
      \u0275\u0275property("isOpen", ctx.showConflictModal());
    }
  }, dependencies: [
    ShellComponent,
    DatosGeneralesFormComponent,
    ConflictModalComponent
  ], styles: ["\n.page-content[_ngcontent-%COMP%] {\n  padding: 24px;\n  display: flex;\n  flex-direction: column;\n  gap: 20px;\n  max-width: 860px;\n}\n.page-header[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: flex-start;\n  justify-content: space-between;\n}\n.page-header-left[_ngcontent-%COMP%] {\n  display: flex;\n  flex-direction: column;\n  gap: 6px;\n}\n.page-title[_ngcontent-%COMP%] {\n  font-size: 18px;\n  font-weight: 600;\n  color: var(--ohs-fg);\n  margin: 0;\n}\n.page-meta[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  gap: 8px;\n}\n.page-alert[_ngcontent-%COMP%] {\n  margin: 0;\n}\n.form-card[_ngcontent-%COMP%] {\n  padding: 24px 28px;\n}\n/*# sourceMappingURL=general-info.page.css.map */"] });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(GeneralInfoPage, [{
    type: Component,
    args: [{ selector: "app-general-info-page", standalone: true, imports: [
      ShellComponent,
      DatosGeneralesFormComponent,
      ConflictModalComponent
    ], template: `<ohs-shell [crumb]="'Cotizaciones / ' + folio() + ' / Datos Generales'">
  <div class="page-content">

    <!-- Topbar breadcrumb + estado -->
    <div class="page-header">
      <div class="page-header-left">
        <h1 class="page-title">Datos Generales</h1>
        <div class="page-meta">
          <span class="text-muted mono text-sm">{{ folio() }}</span>
          @if (cotizacion(); as cot) {
            <span class="badge {{ badgeClass(cot.estadoCotizacion) }}">{{ cot.estadoCotizacion }}</span>
          }
        </div>
      </div>
    </div>

    <!-- Error banner -->
    @if (error()) {
      <div class="alert alert-error page-alert">{{ error() }}</div>
    }

    <!-- Form card -->
    <div class="card form-card">
      <app-datos-generales-form
        [cotizacion]="cotizacion()"
        [agentes]="agentes()"
        [agentesLoading]="agentesLoading()"
        [agentesError]="agentesError()"
        [saving]="saving()"
        (save)="onSave($event)"
        (retryLoadAgentes)="loadAgentes()"
      />
    </div>

  </div>
</ohs-shell>

<!-- Conflict modal -->
<app-conflict-modal
  [isOpen]="showConflictModal()"
  (reload)="onReloadConflict()"
  (cancel)="onCancelConflict()"
/>
`, styles: ["/* src/app/ui/general-info/pages/general-info.page.css */\n.page-content {\n  padding: 24px;\n  display: flex;\n  flex-direction: column;\n  gap: 20px;\n  max-width: 860px;\n}\n.page-header {\n  display: flex;\n  align-items: flex-start;\n  justify-content: space-between;\n}\n.page-header-left {\n  display: flex;\n  flex-direction: column;\n  gap: 6px;\n}\n.page-title {\n  font-size: 18px;\n  font-weight: 600;\n  color: var(--ohs-fg);\n  margin: 0;\n}\n.page-meta {\n  display: flex;\n  align-items: center;\n  gap: 8px;\n}\n.page-alert {\n  margin: 0;\n}\n.form-card {\n  padding: 24px 28px;\n}\n/*# sourceMappingURL=general-info.page.css.map */\n"] }]
  }], null, null);
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(GeneralInfoPage, { className: "GeneralInfoPage", filePath: "src/app/ui/general-info/pages/general-info.page.ts", lineNumber: 25 });
})();
export {
  GeneralInfoPage
};
//# sourceMappingURL=chunk-H7YKYK7L.js.map
