---
description: Reglas de testing. Backend: JUnit 5 + Mockito + Spring Boot Test. Frontend: Jest + Angular Testing Utilities.
paths:
  - "**/*.test.*"
  - "**/*.spec.*"
  - "**/Test*.java"
  - "**/*Test.java"
  - "**/*Tests.java"
  - "**/test/**"
---

# Reglas de Testing

## Stack de Testing

### Backend (plataforma-danos-back / plataforma-core-ohs)
- **JUnit 5** (`@Test`, `@ExtendWith`, `@ParameterizedTest`)
- **Mockito** (`@Mock`, `@InjectMocks`, `@Captor`, `verify()`)
- **Spring Boot Test** (`@SpringBootTest`, `@WebMvcTest`, `@DataJpaTest`)
- **MockMvc** — tests de integración de controllers sin servidor real
- **AssertJ** — assertions fluidas (`assertThat(...).isEqualTo(...)`)

### Frontend (cotizador-danos-web)
- **Jest** — test runner (Angular 19 default)
- **Angular Testing Utilities** — `TestBed`, `ComponentFixture`
- **`@testing-library/angular`** — queries semánticas (`getByRole`, `getByText`)

## Estructura AAA (obligatoria en todos los tests)

```java
// GIVEN — preparar datos y contexto
// WHEN  — ejecutar la acción bajo prueba
// THEN  — verificar resultado esperado
```

## Pirámide de Testing

| Nivel | % recomendado | Herramienta principal |
|-------|--------------|----------------------|
| **Unitarios** | ~70% | JUnit 5 + Mockito / Jest |
| **Integración** | ~20% | @WebMvcTest + MockMvc / @DataJpaTest |
| **E2E** | ~10% | Spring Boot Test full context |

## Patrones por Capa (Hexagonal)

### Domain Service — test unitario puro (sin Spring)
```java
@ExtendWith(MockitoExtension.class)
class CalculoPrimaServiceTest {

    @Mock
    private CotizacionRepositoryPort cotizacionRepo;
    @Mock
    private CoreOhsPort coreOhsPort;

    @InjectMocks
    private CalculoPrimaService service;

    @Test
    void calcularPrima_conDatosValidos_retornaPrimaCorrecta() {
        // GIVEN
        var command = new CalcularPrimaCommand("COT-000123", 1);
        when(cotizacionRepo.findByFolio("COT-000123")).thenReturn(Optional.of(cotizacionConUbicaciones()));
        when(coreOhsPort.obtenerTasaBase("REST01")).thenReturn(new BigDecimal("0.025"));

        // WHEN
        var result = service.calcular(command);

        // THEN
        assertThat(result.primaNeta()).isGreaterThan(BigDecimal.ZERO);
        assertThat(result.primaComercial()).isEqualByComparingTo(
            result.primaNeta().multiply(new BigDecimal("1.25")));
    }
}
```

### Controller — test de integración con @WebMvcTest
```java
@WebMvcTest(CotizacionController.class)
class CotizacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CrearCotizacionUseCase crearCotizacionUseCase;

    @Test
    void crear_sinIdempotencyKey_retorna400() throws Exception {
        mockMvc.perform(post("/api/v1/cotizaciones")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").exists());
    }
}
```

### JPA Adapter — test con @DataJpaTest
```java
@DataJpaTest
class CotizacionJpaAdapterTest {

    @Autowired
    private CotizacionJpaRepository jpaRepository;

    @Test
    void findByNumeroFolio_existente_retornaCotizacion() {
        // GIVEN
        var entity = crearCotizacionEntity("COT-000123");
        jpaRepository.save(entity);

        // WHEN
        var result = jpaRepository.findByNumeroFolio("COT-000123");

        // THEN
        assertThat(result).isPresent();
        assertThat(result.get().getNumeroFolio()).isEqualTo("COT-000123");
    }
}
```

### Frontend — componente Angular con Jest
```typescript
describe('CotizadorPage', () => {
  let component: CotizadorPage;
  let fixture: ComponentFixture<CotizadorPage>;
  let crearUseCase: jest.Mocked<CrearCotizacionUseCase>;

  beforeEach(async () => {
    crearUseCase = { execute: jest.fn() } as any;

    await TestBed.configureTestingModule({
      imports: [CotizadorPage],
      providers: [{ provide: CrearCotizacionUseCase, useValue: crearUseCase }]
    }).compileComponents();

    fixture = TestBed.createComponent(CotizadorPage);
    component = fixture.componentInstance;
  });

  it('should disable Calcular button when no valid locations exist', () => {
    // GIVEN
    component.ubicaciones.set([]);

    // WHEN
    fixture.detectChanges();

    // THEN
    const button = fixture.nativeElement.querySelector('[data-testid="btn-calcular"]');
    expect(button.disabled).toBe(true);
  });
});
```

## Reglas de Oro

- **Independencia** — cada test se ejecuta solo, en cualquier orden
- **Aislamiento** — mockear SIEMPRE dependencias externas (DB, Firebase, HTTP)
- **Determinismo** — sin `Thread.sleep()`, sin fechas reales, sin datos de producción
- **Cobertura mínima ≥ 80%** en lógica de dominio (quality gate bloqueante en CI)
- **Nombres descriptivos** — `<método>_<escenario>_<resultadoEsperado>`
- **Un assert lógico por test** — si necesitas varios, separar en tests distintos

### Por cada unidad cubrir
- ✅ Happy path — datos válidos, flujo exitoso
- ❌ Error path — excepción esperada, respuesta de error
- 🔲 Edge case — nulo, vacío, duplicado, límites, permisos

## Comandos

```bash
# Backend — ejecutar todos los tests
./gradlew test

# Backend — reporte de cobertura (JaCoCo)
./gradlew test jacocoTestReport

# Frontend — ejecutar tests
ng test --watch=false

# Frontend — cobertura
ng test --coverage --watch=false
```

## Anti-patrones Prohibidos

- Tests que dependen del orden de ejecución
- Llamadas reales a Firebase, PostgreSQL o core-ohs en tests unitarios
- `System.out.println` / `console.log` permanentes en tests
- Lógica condicional dentro de un test (`if/else`)
- Datos de producción real en fixtures
- `@SpringBootTest` para testear un solo domain service (usar `@ExtendWith(MockitoExtension.class)`)

## Estrategia de Regresión

- **Smoke suite** (`@Tag("smoke")`): happy paths críticos → corre en cada PR
- **Regresión completa** (`@Tag("regression")`): todo → corre nightly / pre-release
- Un test `@Tag("critico")` entra automáticamente al smoke suite
