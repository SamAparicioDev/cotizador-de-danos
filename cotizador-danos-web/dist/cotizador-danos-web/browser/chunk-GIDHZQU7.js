import {
  ChangeDetectorRef,
  CommonModule,
  Component,
  ElementRef,
  HttpClient,
  HttpParams,
  Inject,
  Injectable,
  InjectionToken,
  Input,
  NgModule,
  Optional,
  Renderer2,
  RouterLink,
  RouterLinkActive,
  __spreadProps,
  __spreadValues,
  inject,
  setClassMetadata,
  ɵsetClassDebugInfo,
  ɵɵNgOnChangesFeature,
  ɵɵadvance,
  ɵɵdefineComponent,
  ɵɵdefineInjectable,
  ɵɵdefineInjector,
  ɵɵdefineNgModule,
  ɵɵdirectiveInject,
  ɵɵelement,
  ɵɵelementEnd,
  ɵɵelementStart,
  ɵɵprojection,
  ɵɵprojectionDef,
  ɵɵproperty,
  ɵɵpureFunction1,
  ɵɵrepeater,
  ɵɵrepeaterCreate,
  ɵɵtext,
  ɵɵtextInterpolate
} from "./chunk-YYAPBEUW.js";

// node_modules/lucide-angular/fesm2020/lucide-angular.mjs
var _c0 = ["*"];
var Bell = [["path", {
  d: "M10.268 21a2 2 0 0 0 3.464 0",
  key: "vwvbt9"
}], ["path", {
  d: "M3.262 15.326A1 1 0 0 0 4 17h16a1 1 0 0 0 .74-1.673C19.41 13.956 18 12.499 18 8A6 6 0 0 0 6 8c0 4.499-1.411 5.956-2.738 7.326",
  key: "11g9vi"
}]];
var Building2 = [["path", {
  d: "M10 12h4",
  key: "a56b0p"
}], ["path", {
  d: "M10 8h4",
  key: "1sr2af"
}], ["path", {
  d: "M14 21v-3a2 2 0 0 0-4 0v3",
  key: "1rgiei"
}], ["path", {
  d: "M6 10H4a2 2 0 0 0-2 2v7a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2h-2",
  key: "secmi2"
}], ["path", {
  d: "M6 21V5a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v16",
  key: "16ra0t"
}]];
var ChevronRight = [["path", {
  d: "m9 18 6-6-6-6",
  key: "mthhwq"
}]];
var FileCheck = [["path", {
  d: "M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 8v12a2 2 0 0 1-2 2z",
  key: "1oefj6"
}], ["path", {
  d: "M14 2v5a1 1 0 0 0 1 1h5",
  key: "wfsgrz"
}], ["path", {
  d: "m9 15 2 2 4-4",
  key: "1grp1n"
}]];
var FileText = [["path", {
  d: "M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 8v12a2 2 0 0 1-2 2z",
  key: "1oefj6"
}], ["path", {
  d: "M14 2v5a1 1 0 0 0 1 1h5",
  key: "wfsgrz"
}], ["path", {
  d: "M10 9H8",
  key: "b1mrlr"
}], ["path", {
  d: "M16 13H8",
  key: "t4e002"
}], ["path", {
  d: "M16 17H8",
  key: "z1uh3a"
}]];
var Percent = [["line", {
  x1: "19",
  x2: "5",
  y1: "5",
  y2: "19",
  key: "1x9vlm"
}], ["circle", {
  cx: "6.5",
  cy: "6.5",
  r: "2.5",
  key: "4mh3h7"
}], ["circle", {
  cx: "17.5",
  cy: "17.5",
  r: "2.5",
  key: "1mdrzq"
}]];
var Search = [["path", {
  d: "m21 21-4.34-4.34",
  key: "14j7rj"
}], ["circle", {
  cx: "11",
  cy: "11",
  r: "8",
  key: "4ej97u"
}]];
var Settings = [["path", {
  d: "M9.671 4.136a2.34 2.34 0 0 1 4.659 0 2.34 2.34 0 0 0 3.319 1.915 2.34 2.34 0 0 1 2.33 4.033 2.34 2.34 0 0 0 0 3.831 2.34 2.34 0 0 1-2.33 4.033 2.34 2.34 0 0 0-3.319 1.915 2.34 2.34 0 0 1-4.659 0 2.34 2.34 0 0 0-3.32-1.915 2.34 2.34 0 0 1-2.33-4.033 2.34 2.34 0 0 0 0-3.831A2.34 2.34 0 0 1 6.35 6.051a2.34 2.34 0 0 0 3.319-1.915",
  key: "1i5ecw"
}], ["circle", {
  cx: "12",
  cy: "12",
  r: "3",
  key: "1v7zrd"
}]];
var Shield = [["path", {
  d: "M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z",
  key: "oel41y"
}]];
var Users = [["path", {
  d: "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2",
  key: "1yyitq"
}], ["path", {
  d: "M16 3.128a4 4 0 0 1 0 7.744",
  key: "16gr8j"
}], ["path", {
  d: "M22 21v-2a4 4 0 0 0-3-3.87",
  key: "kshegd"
}], ["circle", {
  cx: "9",
  cy: "7",
  r: "4",
  key: "nufk8"
}]];
var defaultAttributes = {
  xmlns: "http://www.w3.org/2000/svg",
  width: 24,
  height: 24,
  viewBox: "0 0 24 24",
  fill: "none",
  stroke: "currentColor",
  "stroke-width": 2,
  "stroke-linecap": "round",
  "stroke-linejoin": "round"
};
var LUCIDE_ICONS = new InjectionToken("LucideIcons", {
  factory: () => new LucideIconProvider({})
});
var LucideIconProvider = class {
  constructor(icons) {
    this.icons = icons;
  }
  getIcon(name) {
    return this.hasIcon(name) ? this.icons[name] : null;
  }
  hasIcon(name) {
    return typeof this.icons === "object" && name in this.icons;
  }
};
var LucideIconConfig = class {
  constructor() {
    this.color = defaultAttributes.stroke;
    this.size = defaultAttributes.width;
    this.strokeWidth = defaultAttributes["stroke-width"];
    this.absoluteStrokeWidth = false;
  }
};
LucideIconConfig.\u0275fac = function LucideIconConfig_Factory(__ngFactoryType__) {
  return new (__ngFactoryType__ || LucideIconConfig)();
};
LucideIconConfig.\u0275prov = /* @__PURE__ */ \u0275\u0275defineInjectable({
  token: LucideIconConfig,
  factory: LucideIconConfig.\u0275fac,
  providedIn: "root"
});
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(LucideIconConfig, [{
    type: Injectable,
    args: [{
      providedIn: "root"
    }]
  }], null, null);
})();
var hasA11yProp = (props) => {
  for (const prop in props) {
    if (prop.startsWith("aria-") || prop === "role" || prop === "title") {
      return true;
    }
  }
  return false;
};
function formatFixed(number, decimals = 3) {
  return parseFloat(number.toFixed(decimals)).toString(10);
}
var LucideAngularComponent = class {
  constructor(elem, renderer, changeDetector, iconProviders, iconConfig) {
    this.elem = elem;
    this.renderer = renderer;
    this.changeDetector = changeDetector;
    this.iconProviders = iconProviders;
    this.iconConfig = iconConfig;
    this.absoluteStrokeWidth = false;
    this.defaultSize = defaultAttributes.height;
  }
  get size() {
    return this._size ?? this.iconConfig.size;
  }
  set size(value) {
    if (value) {
      this._size = this.parseNumber(value);
    } else {
      delete this._size;
    }
  }
  get strokeWidth() {
    return this._strokeWidth ?? this.iconConfig.strokeWidth;
  }
  set strokeWidth(value) {
    if (value) {
      this._strokeWidth = this.parseNumber(value);
    } else {
      delete this._strokeWidth;
    }
  }
  ngOnChanges(changes) {
    if (changes.name || changes.img || changes.color || changes.size || changes.absoluteStrokeWidth || changes.strokeWidth || changes.class) {
      this.color = this.color ?? this.iconConfig.color;
      this.size = this.parseNumber(this.size ?? this.iconConfig.size);
      this.strokeWidth = this.parseNumber(this.strokeWidth ?? this.iconConfig.strokeWidth);
      this.absoluteStrokeWidth = this.absoluteStrokeWidth ?? this.iconConfig.absoluteStrokeWidth;
      const nameOrIcon = this.img ?? this.name;
      const restAttributes = this.getRestAttributes();
      if (!hasA11yProp(restAttributes)) {
        this.renderer.setAttribute(this.elem.nativeElement, "aria-hidden", "true");
      }
      if (typeof nameOrIcon === "string") {
        const icoOfName = this.getIcon(this.toPascalCase(nameOrIcon));
        if (icoOfName) {
          this.replaceElement(icoOfName);
        } else {
          throw new Error(`The "${nameOrIcon}" icon has not been provided by any available icon providers.`);
        }
      } else if (Array.isArray(nameOrIcon)) {
        this.replaceElement(nameOrIcon);
      } else {
        throw new Error(`No icon name or image has been provided.`);
      }
    }
    this.changeDetector.markForCheck();
  }
  replaceElement(img) {
    const childElements = this.elem.nativeElement.childNodes;
    const attributes = __spreadProps(__spreadValues({}, defaultAttributes), {
      width: this.size,
      height: this.size,
      stroke: this.color ?? this.iconConfig.color,
      "stroke-width": this.absoluteStrokeWidth ? formatFixed(this.strokeWidth / (this.size / this.defaultSize)) : this.strokeWidth.toString(10)
    });
    const icoElement = this.createElement(["svg", attributes, img]);
    icoElement.classList.add("lucide");
    if (typeof this.name === "string") {
      icoElement.classList.add(`lucide-${this.name.replace("_", "-")}`);
    }
    if (this.class) {
      icoElement.classList.add(...this.class.split(/ /).map((a) => a.trim()).filter((a) => a.length > 0));
    }
    for (const child of childElements) {
      this.renderer.removeChild(this.elem.nativeElement, child);
    }
    this.renderer.appendChild(this.elem.nativeElement, icoElement);
  }
  getRestAttributes() {
    const restAttributeMap = this.elem.nativeElement.attributes;
    const restAttributes = Object.fromEntries(Array.from(restAttributeMap).map((item) => [item.name, item.value]));
    return restAttributes;
  }
  toPascalCase(str) {
    return str.replace(/(\w)([a-z0-9]*)(_|-|\s*)/g, (g0, g1, g2) => g1.toUpperCase() + g2.toLowerCase());
  }
  parseNumber(value) {
    if (typeof value === "string") {
      const parsedValue = parseInt(value, 10);
      if (isNaN(parsedValue)) {
        throw new Error(`${value} is not numeric.`);
      }
      return parsedValue;
    }
    return value;
  }
  getIcon(name) {
    for (const iconProvider of Array.isArray(this.iconProviders) ? this.iconProviders : [this.iconProviders]) {
      if (iconProvider.hasIcon(name)) {
        return iconProvider.getIcon(name);
      }
    }
    return null;
  }
  createElement([tag, attrs, children = []]) {
    const element = this.renderer.createElement(tag, "http://www.w3.org/2000/svg");
    Object.keys(attrs).forEach((name) => {
      const attrValue = typeof attrs[name] === "string" ? attrs[name] : attrs[name].toString(10);
      this.renderer.setAttribute(element, name, attrValue);
    });
    if (children.length) {
      children.forEach((child) => {
        const childElement = this.createElement(child);
        this.renderer.appendChild(element, childElement);
      });
    }
    return element;
  }
};
LucideAngularComponent.\u0275fac = function LucideAngularComponent_Factory(__ngFactoryType__) {
  return new (__ngFactoryType__ || LucideAngularComponent)(\u0275\u0275directiveInject(ElementRef), \u0275\u0275directiveInject(Renderer2), \u0275\u0275directiveInject(ChangeDetectorRef), \u0275\u0275directiveInject(LUCIDE_ICONS), \u0275\u0275directiveInject(LucideIconConfig));
};
LucideAngularComponent.\u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({
  type: LucideAngularComponent,
  selectors: [["lucide-angular"], ["lucide-icon"], ["i-lucide"], ["span-lucide"]],
  inputs: {
    class: "class",
    name: "name",
    img: "img",
    color: "color",
    absoluteStrokeWidth: "absoluteStrokeWidth",
    size: "size",
    strokeWidth: "strokeWidth"
  },
  standalone: false,
  features: [\u0275\u0275NgOnChangesFeature],
  ngContentSelectors: _c0,
  decls: 1,
  vars: 0,
  template: function LucideAngularComponent_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275projectionDef();
      \u0275\u0275projection(0);
    }
  },
  encapsulation: 2
});
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(LucideAngularComponent, [{
    type: Component,
    args: [{
      selector: "lucide-angular, lucide-icon, i-lucide, span-lucide",
      template: "<ng-content></ng-content>"
    }]
  }], function() {
    return [{
      type: ElementRef,
      decorators: [{
        type: Inject,
        args: [ElementRef]
      }]
    }, {
      type: Renderer2,
      decorators: [{
        type: Inject,
        args: [Renderer2]
      }]
    }, {
      type: ChangeDetectorRef,
      decorators: [{
        type: Inject,
        args: [ChangeDetectorRef]
      }]
    }, {
      type: void 0,
      decorators: [{
        type: Inject,
        args: [LUCIDE_ICONS]
      }]
    }, {
      type: LucideIconConfig,
      decorators: [{
        type: Inject,
        args: [LucideIconConfig]
      }]
    }];
  }, {
    class: [{
      type: Input
    }],
    name: [{
      type: Input
    }],
    img: [{
      type: Input
    }],
    color: [{
      type: Input
    }],
    absoluteStrokeWidth: [{
      type: Input
    }],
    size: [{
      type: Input
    }],
    strokeWidth: [{
      type: Input
    }]
  });
})();
var Icons = class {
  constructor(icons) {
    this.icons = icons;
  }
};
var legacyIconProviderFactory = (icons) => {
  return new LucideIconProvider(icons ?? {});
};
var LucideAngularModule = class _LucideAngularModule {
  static pick(icons) {
    return {
      ngModule: _LucideAngularModule,
      providers: [{
        provide: LUCIDE_ICONS,
        multi: true,
        useValue: new LucideIconProvider(icons)
      }, {
        provide: LUCIDE_ICONS,
        multi: true,
        useFactory: legacyIconProviderFactory,
        deps: [[new Optional(), Icons]]
      }]
    };
  }
};
LucideAngularModule.\u0275fac = function LucideAngularModule_Factory(__ngFactoryType__) {
  return new (__ngFactoryType__ || LucideAngularModule)();
};
LucideAngularModule.\u0275mod = /* @__PURE__ */ \u0275\u0275defineNgModule({
  type: LucideAngularModule,
  declarations: [LucideAngularComponent],
  exports: [LucideAngularComponent]
});
LucideAngularModule.\u0275inj = /* @__PURE__ */ \u0275\u0275defineInjector({
  imports: [[]]
});
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(LucideAngularModule, [{
    type: NgModule,
    args: [{
      declarations: [LucideAngularComponent],
      imports: [],
      exports: [LucideAngularComponent]
    }]
  }], null, null);
})();

// src/app/shared/ui/shell/shell.component.ts
var _c02 = ["*"];
var _c1 = (a0) => ({ exact: a0 });
var _forTrack0 = ($index, $item) => $item.label;
var _forTrack1 = ($index, $item) => $item.id;
function ShellComponent_For_10_For_3_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "a", 21);
    \u0275\u0275element(1, "lucide-icon", 22);
    \u0275\u0275elementStart(2, "span");
    \u0275\u0275text(3);
    \u0275\u0275elementEnd()();
  }
  if (rf & 2) {
    const item_r1 = ctx.$implicit;
    \u0275\u0275property("routerLink", item_r1.route)("routerLinkActiveOptions", \u0275\u0275pureFunction1(6, _c1, item_r1.route === "/cotizador"));
    \u0275\u0275advance();
    \u0275\u0275property("name", item_r1.icon)("size", 16)("strokeWidth", 1.5);
    \u0275\u0275advance(2);
    \u0275\u0275textInterpolate(item_r1.label);
  }
}
function ShellComponent_For_10_Template(rf, ctx) {
  if (rf & 1) {
    \u0275\u0275elementStart(0, "div", 20);
    \u0275\u0275text(1);
    \u0275\u0275elementEnd();
    \u0275\u0275repeaterCreate(2, ShellComponent_For_10_For_3_Template, 4, 8, "a", 21, _forTrack1);
  }
  if (rf & 2) {
    const group_r2 = ctx.$implicit;
    \u0275\u0275advance();
    \u0275\u0275textInterpolate(group_r2.label);
    \u0275\u0275advance();
    \u0275\u0275repeater(group_r2.items);
  }
}
var ShellComponent = class _ShellComponent {
  crumb = "";
  userName = "Mar\xEDa C.";
  userRole = "Ejecutiva \xB7 Da\xF1os";
  userInitials = "MC";
  icons = { FileText, FileCheck, Building2, Shield, Percent, Users, Settings, Bell, Search, ChevronRight };
  navGroups = [
    {
      label: "Operaci\xF3n",
      items: [
        { id: "cotizaciones", label: "Cotizaciones", icon: "file-text", route: "/cotizador" },
        { id: "polizas", label: "P\xF3lizas emitidas", icon: "file-check", route: "/polizas" },
        { id: "asegurados", label: "Asegurados", icon: "building-2", route: "/asegurados" }
      ]
    },
    {
      label: "Cat\xE1logos",
      items: [
        { id: "coberturas", label: "Coberturas", icon: "shield", route: "/admin/coberturas" },
        { id: "tarifas", label: "Tarifas", icon: "percent", route: "/admin/tarifas" }
      ]
    },
    {
      label: "Configuraci\xF3n",
      items: [
        { id: "usuarios", label: "Usuarios", icon: "users", route: "/admin/usuarios" },
        { id: "ajustes", label: "Ajustes", icon: "settings", route: "/admin/ajustes" }
      ]
    }
  ];
  ngOnInit() {
  }
  static \u0275fac = function ShellComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _ShellComponent)();
  };
  static \u0275cmp = /* @__PURE__ */ \u0275\u0275defineComponent({ type: _ShellComponent, selectors: [["ohs-shell"]], inputs: { crumb: "crumb", userName: "userName", userRole: "userRole", userInitials: "userInitials" }, ngContentSelectors: _c02, decls: 37, vars: 10, consts: [[1, "app"], [1, "sidebar"], [1, "brand"], ["src", "/assets/logo-mark.svg", "alt", "OHS", 1, "mark"], [1, "wm"], [1, "sub"], [1, "foot"], [1, "avatar"], [1, "uname"], [1, "urole"], [1, "topbar"], [1, "crumbs"], ["name", "chevron-right", 3, "size", "strokeWidth"], [1, "here"], [1, "spacer"], ["role", "button", "aria-label", "Buscar cotizaci\xF3n, NIT, folio", 1, "search"], ["name", "search", 3, "size", "strokeWidth"], [1, "kbd"], ["aria-label", "Notificaciones", 1, "btn", "secondary", "sm", "icon-only"], ["name", "bell", 3, "size", "strokeWidth"], [1, "group"], ["routerLinkActive", "active", 1, "item", 3, "routerLink", "routerLinkActiveOptions"], [3, "name", "size", "strokeWidth"]], template: function ShellComponent_Template(rf, ctx) {
    if (rf & 1) {
      \u0275\u0275projectionDef();
      \u0275\u0275elementStart(0, "div", 0)(1, "aside", 1)(2, "div", 2);
      \u0275\u0275element(3, "img", 3);
      \u0275\u0275elementStart(4, "div")(5, "div", 4);
      \u0275\u0275text(6, "OHS");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(7, "div", 5);
      \u0275\u0275text(8, "SEGUROS");
      \u0275\u0275elementEnd()()();
      \u0275\u0275repeaterCreate(9, ShellComponent_For_10_Template, 4, 1, null, null, _forTrack0);
      \u0275\u0275elementStart(11, "div", 6)(12, "div", 7);
      \u0275\u0275text(13);
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(14, "div")(15, "div", 8);
      \u0275\u0275text(16);
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(17, "div", 9);
      \u0275\u0275text(18);
      \u0275\u0275elementEnd()()()();
      \u0275\u0275elementStart(19, "main")(20, "header", 10)(21, "div", 11)(22, "span");
      \u0275\u0275text(23, "Cotizador");
      \u0275\u0275elementEnd();
      \u0275\u0275element(24, "lucide-icon", 12);
      \u0275\u0275elementStart(25, "span", 13);
      \u0275\u0275text(26);
      \u0275\u0275elementEnd()();
      \u0275\u0275element(27, "div", 14);
      \u0275\u0275elementStart(28, "div", 15);
      \u0275\u0275element(29, "lucide-icon", 16);
      \u0275\u0275elementStart(30, "span");
      \u0275\u0275text(31, "Buscar cotizaci\xF3n, NIT, folio\u2026");
      \u0275\u0275elementEnd();
      \u0275\u0275elementStart(32, "span", 17);
      \u0275\u0275text(33, "\u2318K");
      \u0275\u0275elementEnd()();
      \u0275\u0275elementStart(34, "button", 18);
      \u0275\u0275element(35, "lucide-icon", 19);
      \u0275\u0275elementEnd()();
      \u0275\u0275projection(36);
      \u0275\u0275elementEnd()();
    }
    if (rf & 2) {
      \u0275\u0275advance(9);
      \u0275\u0275repeater(ctx.navGroups);
      \u0275\u0275advance(4);
      \u0275\u0275textInterpolate(ctx.userInitials);
      \u0275\u0275advance(3);
      \u0275\u0275textInterpolate(ctx.userName);
      \u0275\u0275advance(2);
      \u0275\u0275textInterpolate(ctx.userRole);
      \u0275\u0275advance(6);
      \u0275\u0275property("size", 14)("strokeWidth", 1.5);
      \u0275\u0275advance(2);
      \u0275\u0275textInterpolate(ctx.crumb);
      \u0275\u0275advance(3);
      \u0275\u0275property("size", 14)("strokeWidth", 1.5);
      \u0275\u0275advance(6);
      \u0275\u0275property("size", 14)("strokeWidth", 1.5);
    }
  }, dependencies: [CommonModule, RouterLink, RouterLinkActive, LucideAngularModule, LucideAngularComponent], styles: ["\n[_nghost-%COMP%] {\n  display: contents;\n}\n.mark[_ngcontent-%COMP%] {\n  width: 28px;\n  height: 28px;\n}\n/*# sourceMappingURL=shell.component.css.map */"] });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(ShellComponent, [{
    type: Component,
    args: [{ selector: "ohs-shell", standalone: true, imports: [CommonModule, RouterLink, RouterLinkActive, LucideAngularModule], template: `<div class="app">
  <!-- Sidebar -->
  <aside class="sidebar">
    <div class="brand">
      <img src="/assets/logo-mark.svg" alt="OHS" class="mark" />
      <div>
        <div class="wm">OHS</div>
        <div class="sub">SEGUROS</div>
      </div>
    </div>

    @for (group of navGroups; track group.label) {
      <div class="group">{{ group.label }}</div>
      @for (item of group.items; track item.id) {
        <a
          class="item"
          [routerLink]="item.route"
          routerLinkActive="active"
          [routerLinkActiveOptions]="{ exact: item.route === '/cotizador' }"
        >
          <lucide-icon [name]="item.icon" [size]="16" [strokeWidth]="1.5" />
          <span>{{ item.label }}</span>
        </a>
      }
    }

    <div class="foot">
      <div class="avatar">{{ userInitials }}</div>
      <div>
        <div class="uname">{{ userName }}</div>
        <div class="urole">{{ userRole }}</div>
      </div>
    </div>
  </aside>

  <!-- Main content area -->
  <main>
    <header class="topbar">
      <div class="crumbs">
        <span>Cotizador</span>
        <lucide-icon name="chevron-right" [size]="14" [strokeWidth]="1.5" />
        <span class="here">{{ crumb }}</span>
      </div>
      <div class="spacer"></div>
      <div class="search" role="button" aria-label="Buscar cotizaci\xF3n, NIT, folio">
        <lucide-icon name="search" [size]="14" [strokeWidth]="1.5" />
        <span>Buscar cotizaci\xF3n, NIT, folio\u2026</span>
        <span class="kbd">\u2318K</span>
      </div>
      <button class="btn secondary sm icon-only" aria-label="Notificaciones">
        <lucide-icon name="bell" [size]="14" [strokeWidth]="1.5" />
      </button>
    </header>

    <ng-content />
  </main>
</div>
`, styles: ["/* src/app/shared/ui/shell/shell.component.css */\n:host {\n  display: contents;\n}\n.mark {\n  width: 28px;\n  height: 28px;\n}\n/*# sourceMappingURL=shell.component.css.map */\n"] }]
  }], null, { crumb: [{
    type: Input
  }], userName: [{
    type: Input
  }], userRole: [{
    type: Input
  }], userInitials: [{
    type: Input
  }] });
})();
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && \u0275setClassDebugInfo(ShellComponent, { className: "ShellComponent", filePath: "src/app/shared/ui/shell/shell.component.ts", lineNumber: 29 });
})();

// src/app/infrastructure/cotizacion/cotizacion-http.repository.ts
var CotizacionHttpRepository = class _CotizacionHttpRepository {
  http = inject(HttpClient);
  crear() {
    return this.http.post("/api/v1/cotizaciones", {}, {
      headers: { "Idempotency-Key": crypto.randomUUID() }
    });
  }
  listar(q, page = 0, size = 20) {
    let params = new HttpParams().set("page", page).set("size", size);
    if (q)
      params = params.set("q", q);
    return this.http.get("/api/v1/cotizaciones", { params });
  }
  guardarDatosGenerales(folio, datos) {
    return this.http.patch(`/api/v1/cotizaciones/${folio}/datos-generales`, datos);
  }
  obtener(folio) {
    return this.http.get(`/api/v1/cotizaciones/${folio}`);
  }
  static \u0275fac = function CotizacionHttpRepository_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || _CotizacionHttpRepository)();
  };
  static \u0275prov = /* @__PURE__ */ \u0275\u0275defineInjectable({ token: _CotizacionHttpRepository, factory: _CotizacionHttpRepository.\u0275fac, providedIn: "root" });
};
(() => {
  (typeof ngDevMode === "undefined" || ngDevMode) && setClassMetadata(CotizacionHttpRepository, [{
    type: Injectable,
    args: [{ providedIn: "root" }]
  }], null, null);
})();

export {
  ShellComponent,
  CotizacionHttpRepository
};
//# sourceMappingURL=chunk-GIDHZQU7.js.map
