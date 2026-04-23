import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, ActivatedRoute } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { TechnicalInfoPageComponent } from './technical-info.page';
import { CoberturasUseCase } from '../../../application/quotes/coberturas.usecase';
import { GestionarUbicacionesUseCase } from '../../../application/quotes/gestionar-ubicaciones.usecase';
import { CoberturaDefinicion } from '../../../domain/quotes/model/cobertura.model';

describe('TechnicalInfoPageComponent', () => {
  let component: TechnicalInfoPageComponent;
  let fixture: ComponentFixture<TechnicalInfoPageComponent>;
  let coberturasUseCaseMock: { obtenerCatalogo: ReturnType<typeof vi.fn>; guardar: ReturnType<typeof vi.fn> };
  let ubicacionesUseCaseMock: {
    listarConVersion: ReturnType<typeof vi.fn>;
    listar: ReturnType<typeof vi.fn>;
    agregar: ReturnType<typeof vi.fn>;
    actualizar: ReturnType<typeof vi.fn>;
    eliminar: ReturnType<typeof vi.fn>;
  };
  let routerMock: { navigate: ReturnType<typeof vi.fn> };

  const catalogoMock: CoberturaDefinicion[] = [
    {
      coberturaId: 'cob-incendio',
      nombre: 'Incendio',
      obligatoria: true,
      garantias: [{ garantiaId: 'gar-principal', nombre: 'Principal' }]
    },
    {
      coberturaId: 'cob-equipo-electronico',
      nombre: 'Equipo Electrónico',
      obligatoria: false,
      garantias: []
    }
  ];

  const ubicacionesMock = [
    {
      ubicacionId: 'loc-001',
      descripcionUbicacion: 'Sede Principal',
      codigoPostal: '11001',
      zona: null,
      colonia: 'Centro',
      municipio: 'Bogotá',
      giro: { nombre: 'Restaurante', claveIncendio: 'REST01' },
      estadoUbicacion: 'COMPLETA',
      fechaCreacion: null,
      fechaActualizacion: null
    }
  ];

  beforeEach(async () => {
    coberturasUseCaseMock = {
      obtenerCatalogo: vi.fn(),
      guardar: vi.fn()
    };

    ubicacionesUseCaseMock = {
      listarConVersion: vi.fn(),
      listar: vi.fn(),
      agregar: vi.fn(),
      actualizar: vi.fn(),
      eliminar: vi.fn()
    };

    routerMock = {
      navigate: vi.fn()
    };

    ubicacionesUseCaseMock.listarConVersion.mockReturnValue(
      of({ ubicaciones: ubicacionesMock as any, version: 1 })
    );
    coberturasUseCaseMock.obtenerCatalogo.mockReturnValue(of(catalogoMock));

    await TestBed.configureTestingModule({
      imports: [TechnicalInfoPageComponent],
      providers: [
        { provide: CoberturasUseCase, useValue: coberturasUseCaseMock },
        { provide: GestionarUbicacionesUseCase, useValue: ubicacionesUseCaseMock },
        { provide: Router, useValue: routerMock },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: { get: () => 'COT-000001' } } }
        }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(TechnicalInfoPageComponent);
    component = fixture.componentInstance;
  });

  // CRITERIO-1.1: Carga catálogo en ngOnInit y lo muestra
  it('should load ubicaciones and catalogo on init', () => {
    fixture.detectChanges();

    expect(coberturasUseCaseMock.obtenerCatalogo).toHaveBeenCalledWith('COT-000001');
    expect(ubicacionesUseCaseMock.listarConVersion).toHaveBeenCalledWith('COT-000001');
    expect(component.catalogoCoberturas()).toHaveLength(2);
    expect(component.ubicaciones()).toHaveLength(1);
    expect(component.loadingCatalogo()).toBe(false);
    expect(component.errorCatalogo()).toBeNull();
  });

  // CRITERIO-5.3: Botón siguiente deshabilitado cuando no hay coberturas guardadas
  it('should disable siguiente button when no incendio saved in ubicacion', () => {
    fixture.detectChanges();

    const btn = fixture.nativeElement.querySelector('[data-testid="btn-siguiente"]');

    expect(component.puedeAvanzar()).toBe(false);
    expect(btn?.disabled).toBe(true);
  });

  // CRITERIO-1.2: Error al cargar catálogo → muestra error con opción reintentar
  it('should show error message when catalogo fails to load', () => {
    coberturasUseCaseMock.obtenerCatalogo.mockReturnValue(
      throwError(() => ({ status: 503, detail: 'Service unavailable' }))
    );

    fixture.detectChanges();

    expect(component.errorCatalogo()).not.toBeNull();
    expect(component.loadingCatalogo()).toBe(false);
    const errorBanner = fixture.nativeElement.querySelector('.error-banner');
    expect(errorBanner).toBeTruthy();
    const retryBtn = fixture.nativeElement.querySelector('[data-testid="btn-reintentar"]');
    expect(retryBtn).toBeTruthy();
  });

  // CRITERIO-5.2: Error 409 abre modal de conflicto
  it('should handle 409 error and show conflicto modal', () => {
    fixture.detectChanges();

    component['manejarErrorGuardar']({ type: 'CONFLICT', status: 409, serverVersion: 5 });

    expect(component.conflictoVersion()).toBe(true);
    expect(component.serverVersionConflicto()).toBe(5);
  });

  // Navega a /locations al click en Atras
  it('should navigate to locations on irAtras', () => {
    fixture.detectChanges();

    component.irAtras();

    expect(routerMock.navigate).toHaveBeenCalledWith(['/quotes', 'COT-000001', 'locations']);
  });

  // Navega a /calculation al click en Siguiente
  it('should navigate to calculation on irProximo', () => {
    fixture.detectChanges();

    component.irProximo();

    expect(routerMock.navigate).toHaveBeenCalledWith(['/quotes', 'COT-000001', 'calculation']);
  });
});
