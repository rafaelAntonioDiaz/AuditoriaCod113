# Project Guidelines

# Plan Técnico — Herramienta de Auditoría DNT Barrancabermeja
**Stack:** Java 21 · Spring Boot 3.3.x · Gradle (Kotlin DSL) · Vaadin 24 · H2 embebida · Apache PDFBox 3 · Apache POI XWPF

---

## 1. Estructura del Proyecto

```
auditoria-dnt/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/wrapper/
├── src/
│   ├── main/
│   │   ├── java/co/gov/barrancabermeja/auditoria/
│   │   │   ├── AuditoriaDntApplication.java          ← main class
│   │   │   │
│   │   │   ├── domain/                               ← entidades JPA
│   │   │   │   ├── SesionAuditoria.java
│   │   │   │   ├── IPS.java
│   │   │   │   ├── CasoSivigila.java
│   │   │   │   ├── RevisionHC.java
│   │   │   │   ├── ItemRevision.java
│   │   │   │   ├── ActaReunion.java
│   │   │   │   └── enums/
│   │   │   │       ├── TipoManejo.java               ← AMBULATORIO, HOSPITALARIO
│   │   │   │       ├── EstadoItem.java               ← SI, NO, NA, NO_REGISTRADO
│   │   │   │       ├── Semaforo.java                 ← BUENO, REGULAR, MALO
│   │   │   │       └── EstadoRevision.java           ← BORRADOR, APROBADO
│   │   │   │
│   │   │   ├── repository/                           ← Spring Data JPA
│   │   │   │   ├── SesionAuditoriaRepository.java
│   │   │   │   ├── IPSRepository.java
│   │   │   │   ├── CasoSivigilaRepository.java
│   │   │   │   ├── RevisionHCRepository.java
│   │   │   │   └── ActaReunionRepository.java
│   │   │   │
│   │   │   ├── service/
│   │   │   │   ├── SivigilaImportService.java        ← lee xlsx con Apache POI
│   │   │   │   ├── PDFExtractorService.java          ← extrae texto con PDFBox
│   │   │   │   ├── HCMapperFactory.java              ← selecciona mapper por NIT
│   │   │   │   ├── FRHCDNTCalculatorService.java     ← calcula totales y semáforo
│   │   │   │   ├── RevisionHCService.java            ← lógica de negocio revisión
│   │   │   │   ├── ActaReunionService.java           ← lógica acta
│   │   │   │   ├── DocxRevisionHCGenerator.java      ← genera DOCX del FRHCDNT
│   │   │   │   ├── DocxActaGenerator.java            ← genera DOCX del acta
│   │   │   │   └── ZipPackagerService.java           ← empaqueta resultado final
│   │   │   │
│   │   │   ├── mapper/                               ← un mapper por IPS
│   │   │   │   ├── IPSHCMapper.java                  ← interfaz Strategy
│   │   │   │   ├── ForpresaludMapper.java             ← NIT 804008792
│   │   │   │   ├── HospitalRegionalMapper.java        ← NIT 900365899
│   │   │   │   ├── IdimeSanitasMapper.java            ← NIT 800065396
│   │   │   │   ├── UnidadClinicaMagdalenaMapper.java  ← NIT 8000380243
│   │   │   │   ├── ClinicaPiedecuestaMapper.java      ← NIT 8000907494
│   │   │   │   ├── SinapsisMapper.java                ← NIT 900239673
│   │   │   │   ├── CentrosSaludMunicipalesMapper.java ← NIT 8290018466
│   │   │   │   ├── UnidadClinicaSanNicolasMapper.java ← NIT 900064250
│   │   │   │   └── GenericMapper.java                 ← fallback para IPS nuevas
│   │   │   │
│   │   │   └── ui/                                   ← vistas Vaadin
│   │   │       ├── MainLayout.java                   ← layout con menú lateral
│   │   │       ├── views/
│   │   │       │   ├── InicioView.java               ← dashboard de sesiones
│   │   │       │   ├── ImportarReporteView.java      ← paso 1: subir xlsx SIVIGILA
│   │   │       │   ├── SeleccionarPacientesView.java ← paso 2: grid por IPS
│   │   │       │   ├── AuditarHCView.java            ← paso 3: subir HC PDF
│   │   │       │   ├── RevisionHCEditorView.java     ← paso 4: revisar/editar FRHCDNT
│   │   │       │   ├── ActaEditorView.java           ← paso 5: revisar/editar acta
│   │   │       │   └── ExportarView.java             ← paso 6: generar ZIP
│   │   │       └── components/
│   │   │           ├── ItemRevisionField.java        ← campo editable SI/NO/NA
│   │   │           ├── SemaforoIndicator.java        ← badge de color
│   │   │           └── PacienteCard.java             ← tarjeta resumen de caso
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── templates/
│   │       │   └── logo_alcaldia.png                 ← logo oficial (developer debe conseguirlo)
│   │       └── META-INF/
│   │           └── VAADIN/                           ← recursos Vaadin
│   └── test/
│       └── java/co/gov/barrancabermeja/auditoria/
│           ├── mapper/                               ← tests por mapper
│           └── service/                             ← tests de servicios
└── data/
    └── auditoria_dnt.mv.db                          ← H2 file-based (se crea sola)
```

---

## 2. Modelo de Dominio (Entidades JPA)

### 2.1 `IPS`
```java
@Entity
public class IPS {
    @Id
    private Long nit;               // identificador único (del campo nit_upgd)
    private String nombre;          // del campo nom_upgd
    // No hay más campos: el NIT es la llave de todo el sistema
}
```

### 2.2 `SesionAuditoria`
```java
@Entity
public class SesionAuditoria {
    @Id @GeneratedValue
    private Long id;

    private String nombreAuditoria;         // ej: "Auditoría SINAPSIS IPS - Marzo 2026"
    private LocalDate fechaInicio;          // fecha de la reunión
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String nombreAuditor;           // "Rocío Del Carmen Diaz Sarmiento"
    private String archivoSivigilaOriginal; // nombre del xlsx importado

    @ManyToOne
    private IPS ipsAuditada;               // IPS seleccionada para auditar

    @Enumerated(EnumType.STRING)
    private EstadoRevision estado;          // EN_PROGRESO, COMPLETADA

    private String rutaFotoEvidencia;       // path temporal del archivo de foto
    private String rutaFotoAsistencia;      // path temporal del archivo asistencia

    @OneToMany(mappedBy = "sesion", cascade = CascadeType.ALL)
    private List<RevisionHC> revisiones;

    @OneToOne(mappedBy = "sesion", cascade = CascadeType.ALL)
    private ActaReunion acta;

    // LocalDateTime creacion, ultimaModificacion
}
```

### 2.3 `CasoSivigila`
```java
@Entity
public class CasoSivigila {
    @Id @GeneratedValue
    private Long id;

    // Identificación del paciente (desde SIVIGILA)
    private String tipoId;         // tip_ide_
    private String numeroId;       // num_ide_
    private String primerNombre;   // pri_nom_
    private String segundoNombre;  // seg_nom_
    private String primerApellido; // pri_ape_
    private String segundoApellido;// seg_ape_
    private LocalDate fechaNacimiento; // fecha_nto_
    private String sexo;           // sexo_: M o F
    private String eapb;           // cod_ase_ (EPS)
    private String tipoAfiliacion; // tip_ss_: C=contributivo, S=subsidiado, etc.

    // Datos clínicos del SIVIGILA
    private String diagnósticoMedico;     // diag_medic (código CIE-10)
    private LocalDate fechaNotificacion;  // fec_not
    private String zscorePT;             // zscore_pt (puede tener comas en lugar de puntos)
    private String zscoreTE;             // zscore_te
    private Integer clasificacionPeso;   // clas_peso: 1=severa, 2=moderada, 3=normal
    private Integer clasificacionTalla;  // clas_talla
    private String pesoActual;           // peso_act
    private String tallaActual;          // talla_act
    private String perimetroBraquial;    // per_braqui
    private Integer edema;               // edema: 1=sí, 2=no
    private boolean pacienteHospitalizado; // pac_hos_: 1=sí, 2=no
    
    @Enumerated(EnumType.STRING)
    private TipoManejo tipoManejo;       // tipo_manej: 1=HOSPITALARIO, 2=AMBULATORIO

    @ManyToOne
    private IPS ips;

    // Campos madre (del SIVIGILA)
    private String nombreMadre;
    private String idMadre;

    private boolean seleccionadoParaAuditoria; // el auditor lo selecciona
}
```

### 2.4 `RevisionHC`
```java
@Entity
public class RevisionHC {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne
    private SesionAuditoria sesion;

    @OneToOne
    private CasoSivigila caso;

    @Enumerated(EnumType.STRING)
    private TipoManejo tipoManejo;   // determina qué sección c aplica

    @Enumerated(EnumType.STRING)
    private EstadoRevision estado;   // BORRADOR, APROBADO

    // Todos los ítems del FRHCDNT almacenados como JSON o en tabla relacionada
    @OneToMany(mappedBy = "revision", cascade = CascadeType.ALL)
    @OrderBy("codigoItem ASC")
    private List<ItemRevision> items;

    // Sección de verificación del equipo (clasificación antropométrica manual)
    private String puntajeZPTVerificado;
    private String clasificacionAntropometricaVerificada;
    private Boolean coincideClasificacionHC;

    // Totales calculados (se recalculan con FRHCDNTCalculatorService)
    private Integer totalItemsSA;      // sección a: items evaluados SI
    private Integer totalItemsNA;
    private Double porcentajeA;
    private Integer totalItemsSB;
    private Double porcentajeB;
    private Integer totalItemsSC;
    private Double porcentajeC;
    private Integer totalItemsSD;
    private Double porcentajeD;
    private Double porcentajeGlobal;

    @Enumerated(EnumType.STRING)
    private Semaforo semaforo;         // calculado del porcentajeGlobal

    // Ruta del PDF original cargado
    private String rutaPdfOriginal;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaAprobacion;
}
```

### 2.5 `ItemRevision`
```java
@Entity
public class ItemRevision {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne
    private RevisionHC revision;

    private String codigoItem;    // "1", "2", ... "73", "a.a.", "b.b.", etc.
    private String descripcion;   // texto del ítem (cacheado del FRHCDNT)

    @Enumerated(EnumType.STRING)
    private EstadoItem estadoReportadoHC;  // SI, NO, NA, NO_REGISTRADO

    private String informacionAdicional;   // texto libre extraído de la HC
    private boolean noRegistrado;          // true = no encontrado en HC (se muestra en rojo)
    private boolean editadoManualmente;    // el auditor modificó el valor extraído
}
```

### 2.6 `ActaReunion`
```java
@Entity
public class ActaReunion {
    @Id @GeneratedValue
    private Long id;

    @OneToOne
    private SesionAuditoria sesion;

    private Integer numeroActa;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String lugar;              // nombre de la IPS auditada

    // Cuerpo del acta (texto editable por el auditor)
    // Se almacena como texto estructurado, el DOCX se genera a partir de esto
    @Lob
    private String textoConclusiones;
    @Lob
    private String textoPlanMejora;
    @Lob
    private String textoCompromisos;

    // Tabla de casos auditados (generada automáticamente)
    // Se obtiene de sesion.revisiones

    // Porcentajes de adherencia por caso (calculados)
    // Se obtienen de cada RevisionHC.porcentajeGlobal

    @Enumerated(EnumType.STRING)
    private EstadoRevision estado;     // BORRADOR, APROBADO

    private LocalDateTime fechaAprobacion;
}
```

---

## 3. Enumeraciones

```java
// TipoManejo.java
public enum TipoManejo {
    AMBULATORIO,    // tipo_manej=2 en SIVIGILA → activa ítems c.a (37-49)
    HOSPITALARIO    // tipo_manej=1 en SIVIGILA → activa ítems c.b (50-69)
}

// EstadoItem.java — valor de cada ítem en la lista de chequeo
public enum EstadoItem {
    SI,             // reportado y cumple
    NO,             // reportado pero no cumple
    NA,             // no aplica
    NO_REGISTRADO   // no encontrado en la HC → se muestra en rojo
}

// Semaforo.java
public enum Semaforo {
    BUENO,          // ≥ 80%     → verde
    REGULAR,        // 70–79.9%  → amarillo
    MALO            // ≤ 69.9%   → rojo
}

// EstadoRevision.java
public enum EstadoRevision {
    BORRADOR,       // extraído, pendiente de aprobación del auditor
    APROBADO        // el auditor revisó y aprobó
}
```

---

## 4. Servicios Clave

### 4.1 `SivigilaImportService`
**Propósito:** Leer el xlsx del SIVIGILA e importar los casos al H2.

```
Algoritmo:
1. Abrir xlsx con Apache POI (XSSF - para .xlsx)
2. Iterar desde fila 2 (fila 1 = encabezados)
3. Por cada fila:
   a. Leer cod_eve → verificar que sea "113"
   b. Leer nit_upgd → buscar o crear IPS en BD
   c. Construir CasoSivigila con todos los campos relevantes
   d. tipo_manej=1 → TipoManejo.HOSPITALARIO; tipo_manej=2 → TipoManejo.AMBULATORIO
   e. pac_hos_=1 → pacienteHospitalizado=true
   f. Guardar CasoSivigila en BD asociado a la SesionAuditoria activa
4. Retornar resumen: total importados, agrupados por IPS
```

**Campos SIVIGILA → Entidad CasoSivigila (mapeo directo):**
```
cod_eve         → verificar = "113"
tip_ide_        → tipoId
num_ide_        → numeroId
pri_nom_ ... seg_ape_  → nombre completo
fecha_nto_      → fechaNacimiento (parsear "dd/MM/yyyy")
sexo_           → sexo
cod_ase_        → eapb (código EPS)
tip_ss_         → tipoAfiliacion (C/S/N/E)
nit_upgd        → ips.nit
nom_upgd        → ips.nombre
pac_hos_        → pacienteHospitalizado (1→true, 2→false)
tipo_manej      → tipoManejo (1→HOSPITALARIO, 2→AMBULATORIO)
fec_not         → fechaNotificacion
diag_medic      → diagnosticoMedico
zscore_pt       → zscorePT (limpiar: reemplazar coma por punto)
zscore_te       → zscoreTE
clas_peso       → clasificacionPeso
clas_talla      → clasificacionTalla
peso_act        → pesoActual
talla_act       → tallaActual
per_braqui      → perimetroBraquial
edema           → edema (1→sí, 2→no)
pri_nom_ma ... seg_ape_ma  → nombreMadre
tip_ide_ma + num_ide_ma    → idMadre
```

### 4.2 `PDFExtractorService`
**Propósito:** Extraer texto de la HC en PDF con Apache PDFBox 3.

```java
// Dependencia en build.gradle.kts:
// implementation("org.apache.pdfbox:pdfbox:3.0.2")

public class PDFExtractorService {

    /**
     * Extrae el texto completo del PDF página por página.
     * Retorna un mapa: número de página → texto.
     * Esto permite a los mappers buscar en contexto de página
     * cuando el formato de la IPS distribuye info en secciones.
     */
    public Map<Integer, String> extraerTextoParPagina(byte[] pdfBytes) {
        Map<Integer, String> resultado = new LinkedHashMap<>();
        try (PDDocument doc = Loader.loadPDF(pdfBytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            for (int p = 1; p <= doc.getNumberOfPages(); p++) {
                stripper.setStartPage(p);
                stripper.setEndPage(p);
                resultado.put(p, stripper.getText(doc));
            }
        }
        return resultado;
    }

    /**
     * Texto completo del PDF como un solo String.
     * Útil para búsquedas de palabras clave globales.
     */
    public String extraerTextoCompleto(byte[] pdfBytes) {
        return extraerTextoParPagina(pdfBytes).values()
               .stream().collect(Collectors.joining("\n"));
    }
}
```

### 4.3 `IPSHCMapper` (interfaz Strategy)
```java
/**
 * Cada IPS tiene su propio formato de HC.
 * Cada implementación conoce los patrones de texto específicos
 * de esa IPS para localizar los campos del FRHCDNT.
 */
public interface IPSHCMapper {

    /** NIT de la IPS que este mapper atiende */
    Long getNitIPS();

    /**
     * Extrae los valores de los ítems del FRHCDNT del texto de la HC.
     *
     * @param textoPorPagina  Mapa página→texto extraído por PDFExtractorService
     * @param caso            Datos del caso (del SIVIGILA, ya disponibles)
     * @return Lista de ItemRevisionDTO con código, estado y texto adicional
     */
    List<ItemRevisionDTO> extraer(Map<Integer, String> textoPorPagina, CasoSivigila caso);
}

// DTO intermedio (no entidad JPA)
public record ItemRevisionDTO(
    String codigoItem,
    EstadoItem estado,
    String informacionAdicional   // texto encontrado en la HC, null si no se encontró
) {}
```

### 4.4 `HCMapperFactory`
```java
/**
 * Selecciona el mapper correcto según el NIT de la IPS.
 * Si no existe mapper específico, usa el GenericMapper como fallback.
 */
@Component
public class HCMapperFactory {

    private final Map<Long, IPSHCMapper> mappers;

    // Spring inyecta automáticamente todos los beans que implementen IPSHCMapper
    public HCMapperFactory(List<IPSHCMapper> allMappers) {
        this.mappers = allMappers.stream()
            .collect(Collectors.toMap(IPSHCMapper::getNitIPS, m -> m));
    }

    public IPSHCMapper obtener(Long nit) {
        return mappers.getOrDefault(nit, mappers.get(0L)); // 0L = GenericMapper
    }
}
```

### 4.5 Ejemplo de Mapper: `UnidadClinicaSanNicolasMapper`
**NIT: 900064250** — Este es el mapper más documentado porque tenemos su HC de ejemplo.

```java
@Component
public class UnidadClinicaSanNicolasMapper implements IPSHCMapper {

    @Override
    public Long getNitIPS() { return 900064250L; }

    @Override
    public List<ItemRevisionDTO> extraer(Map<Integer, String> textoPorPagina,
                                          CasoSivigila caso) {
        String textoCompleto = String.join("\n", textoPorPagina.values());
        List<ItemRevisionDTO> items = new ArrayList<>();

        // === SECCIÓN a: Criterios para la definición del caso ===

        // Ítem 1: Peso al nacer (g)
        // En el HC de Zeus: "PESO: 4.670 KG" en notas de enfermería o
        // "Peso al ancer: 2600GRAMOS" en antecedentes
        String pesoNacer = extraerConPatrones(textoCompleto,
            "(?i)peso al (na[cs]er|nacimiento)[:\\s]*([\\d\\.]+)\\s*(g|gr|gramos|kg)?",
            2);
        items.add(new ItemRevisionDTO("1",
            pesoNacer != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            pesoNacer));

        // Ítem 2: Talla al nacer (cm)
        String tallaNacer = extraerConPatrones(textoCompleto,
            "(?i)talla al (na[cs]er|nacimiento)[:\\s]*([\\d\\.]+)\\s*(cm)?",
            2);
        items.add(new ItemRevisionDTO("2",
            tallaNacer != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            tallaNacer));

        // Ítem 3: Semanas de gestación
        String semanasGest = extraerConPatrones(textoCompleto,
            "(?i)(\\d{2})\\s*semanas\\s*de\\s*gestac",
            1);
        items.add(new ItemRevisionDTO("3",
            semanasGest != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            semanasGest));

        // Ítem 4: Complicaciones durante el parto
        String complicaciones = extraerConPatrones(textoCompleto,
            "(?i)complicaciones\\s*durante\\s*el\\s*parto[:\\s]*([^\\n]{1,80})",
            1);
        EstadoItem estadoComp = complicaciones != null ?
            (complicaciones.toUpperCase().contains("NO") ? EstadoItem.NO : EstadoItem.SI)
            : EstadoItem.NO_REGISTRADO;
        items.add(new ItemRevisionDTO("4", estadoComp, complicaciones));

        // Ítem 5: Discapacidad (Zeus: "PATOLOGICOS" o "DISCAPACIDAD")
        String discapacidad = extraerConPatrones(textoCompleto,
            "(?i)discapacidad[:\\s]*([^\\n]{1,60})",
            1);
        items.add(new ItemRevisionDTO("5",
            discapacidad != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            discapacidad));

        // Ítem 6: Recibió leche materna
        boolean mencionaLM = textoCompleto.toUpperCase().contains("LACTANCIA MATERNA")
            || textoCompleto.toUpperCase().contains("LECHE MATERNA");
        String tiempoLM = extraerConPatrones(textoCompleto,
            "(?i)(\\d+)\\s*mes(es)?\\s*(de\\s*)?leche\\s*materna", 1);
        items.add(new ItemRevisionDTO("6",
            mencionaLM ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            mencionaLM ? "Sí" : null));

        // Ítem 7: Tiempo en meses que recibió LM
        items.add(new ItemRevisionDTO("7",
            tiempoLM != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            tiempoLM != null ? tiempoLM + " meses" : null));

        // Ítem 8: Servicio al que ingresa
        String servicio = null;
        String[] serviciosClave = {"URGENCIAS","PEDIATRIA","MEDICINA GENERAL",
            "ENFERMERIA","UCI","NUTRICION","CYD"};
        for (String s : serviciosClave) {
            if (textoCompleto.toUpperCase().contains(s)) {
                servicio = s; break;
            }
        }
        items.add(new ItemRevisionDTO("8",
            servicio != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            servicio));

        // Ítem 9: Motivo de consulta
        String motivo = extraerConPatrones(textoCompleto,
            "(?i)motivo\\s*(de\\s*)?consulta[:\\s]*([^\\n]{1,120})", 2);
        items.add(new ItemRevisionDTO("9",
            motivo != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            motivo));

        // Ítem 10: Fecha de ingreso
        String fechaIngreso = extraerConPatrones(textoCompleto,
            "(?i)fecha\\s*(de\\s*)?ingreso[:\\s]*(\\d{4}/\\d{2}/\\d{2}|\\d{2}/\\d{2}/\\d{4})",
            2);
        items.add(new ItemRevisionDTO("10",
            fechaIngreso != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            fechaIngreso));

        // Ítem 11: Fecha de egreso
        String fechaEgreso = extraerConPatrones(textoCompleto,
            "(?i)fecha\\s*(de\\s*)?egreso[:\\s]*(\\d{4}/\\d{2}/\\d{2}|\\d{2}/\\d{2}/\\d{4}|salida)",
            2);
        items.add(new ItemRevisionDTO("11",
            fechaEgreso != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            fechaEgreso));

        // Ítem 12: Se indaga sobre alimentación (tipo de alimentos)
        boolean alimentacion = textoCompleto.toUpperCase().contains("ALIMENTACI")
            && (textoCompleto.toUpperCase().contains("TIPO") ||
                textoCompleto.toUpperCase().contains("CEBADA") ||
                textoCompleto.toUpperCase().contains("COMPLEMENTARI"));
        items.add(new ItemRevisionDTO("12",
            alimentacion ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 13: Consistencia de alimentos
        boolean consistencia = textoCompleto.toUpperCase().contains("CONSISTENCIA")
            || textoCompleto.toUpperCase().contains("BLANDA")
            || textoCompleto.toUpperCase().contains("LIQUIDA");
        items.add(new ItemRevisionDTO("13",
            consistencia ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 14: Cantidad de alimentos por comida
        boolean cantidad = textoCompleto.toUpperCase().contains("CANTIDAD")
            && textoCompleto.toUpperCase().contains("COMIDA");
        items.add(new ItemRevisionDTO("14",
            cantidad ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 15: Recibe actualmente LM
        boolean recibeActual = textoCompleto.toUpperCase()
            .contains("LACTANCIA MATERNA A LIBRE DEMANDA")
            || textoCompleto.toUpperCase().contains("RECIBIENDO.*LACTANCIA");
        items.add(new ItemRevisionDTO("15",
            recibeActual ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            recibeActual ? "Sí" : null));

        // Ítem 16: Recibe fórmula comercial
        boolean formulaComercial = textoCompleto.toUpperCase().contains("F-75")
            || textoCompleto.toUpperCase().contains("FORMULA F75")
            || textoCompleto.toUpperCase().contains("FORMULA LACTEA")
            || textoCompleto.toUpperCase().contains("SIMILAC");
        items.add(new ItemRevisionDTO("16",
            formulaComercial ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            formulaComercial ? "Sí" : null));

        // Ítem 17: Elemento para ofrecer alimentación
        String elementoAlimentacion = null;
        if (textoCompleto.toUpperCase().contains("CUCHARA") ||
            textoCompleto.toUpperCase().contains("JERINGA") ||
            textoCompleto.toUpperCase().contains("TAZA") ||
            textoCompleto.toUpperCase().contains("VASO"))
            elementoAlimentacion = extraerConPatrones(textoCompleto,
                "(?i)(cuchara|jeringa|taza|vaso|bib[eé]r[oó]n)", 1);
        items.add(new ItemRevisionDTO("17",
            elementoAlimentacion != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            elementoAlimentacion));

        // Ítem 18: Descripción preparación fórmula
        String preparacion = extraerConPatrones(textoCompleto,
            "(?i)diluir[^\\n]{0,150}", 0);
        items.add(new ItemRevisionDTO("18",
            preparacion != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            preparacion));

        // Ítem 19: Peso al ingreso — buscar en Signos Vitales y notas
        String peso = extraerConPatrones(textoCompleto,
            "(?i)peso[:\\s]*([\\d][\\d,\\.]+)\\s*(?:kg|gr|g)?", 1);
        // También puede venir del SIVIGILA: caso.getPesoActual()
        String pesoFinal = peso != null ? peso : caso.getPesoActual();
        items.add(new ItemRevisionDTO("19",
            pesoFinal != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            pesoFinal));

        // Ítem 20: Talla al ingreso
        String talla = extraerConPatrones(textoCompleto,
            "(?i)talla[:\\s]*([\\d][\\d,\\.]+)\\s*(?:cm|cc|mt)?", 1);
        String tallaFinal = talla != null ? talla : caso.getTallaActual();
        items.add(new ItemRevisionDTO("20",
            tallaFinal != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            tallaFinal));

        // Ítem 21: Perímetro braquial
        String pb = extraerConPatrones(textoCompleto,
            "(?i)per[ií]metro\\s*braquial[:\\s]*([\\d][\\d,\\.]+)", 1);
        String pbFinal = pb != null ? pb : caso.getPerimetroBraquial();
        items.add(new ItemRevisionDTO("21",
            pbFinal != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            pbFinal));

        // Ítem 22: Clasificación antropométrica
        String clasificacion = extraerConPatrones(textoCompleto,
            "(?i)(desnutrici[oó]n\\s*(proteico.{0,20}(moderada|severa|leve)|aguda[\\s\\w]*(?:moderada|severa|leve)))",
            0);
        items.add(new ItemRevisionDTO("22",
            clasificacion != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            clasificacion));

        // Ítem 23: Coincide clasificación P/T T/E con Z-score
        // Se verifica con los datos del SIVIGILA
        boolean coincide = caso.getZscorePT() != null && !caso.getZscorePT().isBlank();
        items.add(new ItemRevisionDTO("23",
            coincide ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            caso.getZscorePT()));

        // Ítem 24: No se observan inconsistencias
        // Por defecto SI si se encontró clasificación y z-score
        items.add(new ItemRevisionDTO("24",
            (clasificacion != null && coincide) ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            null));

        // Ítem 25: Otros signos clínicos de desnutrición
        boolean signosClinicas = textoCompleto.toUpperCase().contains("DELGAD")
            || textoCompleto.toUpperCase().contains("PIEL")
            || textoCompleto.toUpperCase().contains("ALOPECIA")
            || textoCompleto.toUpperCase().contains("PALIDEZ");
        items.add(new ItemRevisionDTO("25",
            signosClinicas ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 26: Evaluación presencia de edema
        boolean edemaEvaluado = textoCompleto.toUpperCase().contains("EDEMA");
        String textoEdema = extraerConPatrones(textoCompleto,
            "(?i)edema[:\\s]*([^\\n]{1,80})", 1);
        items.add(new ItemRevisionDTO("26",
            edemaEvaluado ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            textoEdema));

        // Ítem 27: Clasificación del edema (+/++/+++)
        boolean clasificaEdema = textoCompleto.contains("(+)")
            || textoCompleto.contains("(++)")
            || textoCompleto.contains("(+++)")
            || (edemaEvaluado && textoCompleto.toUpperCase().contains("NO PRESENTA EDEMA"));
        items.add(new ItemRevisionDTO("27",
            clasificaEdema ? EstadoItem.SI : EstadoItem.NA,
            textoEdema));

        // Ítem 28: Prueba de apetito
        String pruebaApetito = extraerConPatrones(textoCompleto,
            "(?i)prueba\\s*de\\s*apetito[:\\s]*([^\\n]{1,100})", 1);
        items.add(new ItemRevisionDTO("28",
            pruebaApetito != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            pruebaApetito));

        // Ítem 29: Tiempo diagnóstico (< 2h, 2-6h, etc.)
        String tiempoDx = extraerConPatrones(textoCompleto,
            "(?i)(<\\s*2\\s*h|2\\s*a\\s*6\\s*h|7\\s*a\\s*12\\s*h|m[aá]s\\s*tiempo)", 0);
        items.add(new ItemRevisionDTO("29",
            tiempoDx != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            tiempoDx));

        // Ítem 30: Diagnóstico médico registrado
        boolean dxRegistrado = textoCompleto.toUpperCase().contains("DESNUTRICION")
            || textoCompleto.toUpperCase().contains("E44") || textoCompleto.toUpperCase().contains("E43");
        String dxTexto = extraerConPatrones(textoCompleto,
            "(?i)(E4[0-4][0-9X])[^\\n]{0,80}", 0);
        items.add(new ItemRevisionDTO("30",
            dxRegistrado ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            dxTexto != null ? dxTexto : caso.getDiagnosticoMedico()));

        // Ítem 31: Ficha de notificación SIVIGILA
        boolean fichaNotificacion = textoCompleto.toUpperCase().contains("SIVIGILA")
            || textoCompleto.toUpperCase().contains("NOTIFICACI");
        items.add(new ItemRevisionDTO("31",
            fichaNotificacion ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // === SECCIÓN b: Criterios para la definición de Escenario de Manejo ===

        // Ítem 32: Oportunidad diagnóstico → definición de escenario
        boolean oportunidad = tiempoDx != null;
        items.add(new ItemRevisionDTO("32",
            oportunidad ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, tiempoDx));

        // Ítem 33: Manejo ambulatorio (> 6 meses, activo, sin complicaciones)
        if (caso.getTipoManejo() == TipoManejo.AMBULATORIO) {
            boolean manejoAmb = textoCompleto.toUpperCase().contains("MANEJO AMBULATORIO")
                || textoCompleto.toUpperCase().contains("TRATAMIENTO AMBULATORIO");
            items.add(new ItemRevisionDTO("33",
                manejoAmb ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
        } else {
            items.add(new ItemRevisionDTO("33", EstadoItem.NA, null));
        }

        // Ítem 34: Prueba de apetito positiva
        boolean apetitoPositivo = textoCompleto.toUpperCase().contains("PRUEBA DE APETITO POSITIVA")
            || textoCompleto.toUpperCase().contains("APETITO POSITIV");
        items.add(new ItemRevisionDTO("34",
            apetitoPositivo ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 35: Manejo hospitalario < 6 meses
        if (caso.getTipoManejo() == TipoManejo.HOSPITALARIO) {
            boolean menorSeisMeses = textoCompleto.toUpperCase()
                .matches("(?s).*\\d\\s*MES[ES]{0,2}\\s*DE\\s*EDAD.*HOSPITALI.*")
                || textoCompleto.toUpperCase().contains("LACTANTE MENOR")
                || textoCompleto.toUpperCase().contains("MENOR DE 6");
            items.add(new ItemRevisionDTO("35",
                menorSeisMeses ? EstadoItem.SI : EstadoItem.NA, null));
        } else {
            items.add(new ItemRevisionDTO("35", EstadoItem.NA, null));
        }

        // Ítem 36: Manejo hospitalario > 6 meses con comorbilidad
        if (caso.getTipoManejo() == TipoManejo.HOSPITALARIO) {
            boolean comorbilidad = textoCompleto.toUpperCase().contains("COMORBILIDAD")
                || textoCompleto.toUpperCase().contains("AMIGDALITIS")
                || textoCompleto.toUpperCase().contains("RINOFARINGITIS")
                || textoCompleto.toUpperCase().contains("BRONCONEUMONIA");
            items.add(new ItemRevisionDTO("36",
                comorbilidad ? EstadoItem.SI : EstadoItem.NA, null));
        } else {
            items.add(new ItemRevisionDTO("36", EstadoItem.NA, null));
        }

        // === SECCIÓN c.a: Plan de manejo AMBULATORIO (ítems 37-49) ===
        // Solo se llenan si TipoManejo.AMBULATORIO; si es HOSPITALARIO → NA

        if (caso.getTipoManejo() == TipoManejo.AMBULATORIO) {
            agregarItemsAmbulatorio(items, textoCompleto);
        } else {
            for (int i = 37; i <= 49; i++) {
                items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NA, null));
            }
        }

        // === SECCIÓN c.b: Plan de manejo HOSPITALARIO (ítems 50-69) ===
        // Solo se llenan si TipoManejo.HOSPITALARIO; si es AMBULATORIO → NA

        if (caso.getTipoManejo() == TipoManejo.HOSPITALARIO) {
            agregarItemsHospitalario(items, textoCompleto);
        } else {
            for (int i = 50; i <= 69; i++) {
                items.add(new ItemRevisionDTO(String.valueOf(i), EstadoItem.NA, null));
            }
        }

        // === SECCIÓN d: Egreso (ítems 70-71) ===
        boolean criteriosEgreso = textoCompleto.toUpperCase()
            .contains("CRITERIOS DE EGRESO")
            || textoCompleto.toUpperCase().contains("PUNTAJE Z MAYOR DE")
            || textoCompleto.toUpperCase().contains("CLINICAMENTE BIEN");
        items.add(new ItemRevisionDTO("70",
            criteriosEgreso ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        boolean continuaManejo = textoCompleto.toUpperCase()
            .contains("CONTINUA EN MANEJO")
            || textoCompleto.toUpperCase().contains("SEGUIMIENTO")
            || textoCompleto.toUpperCase().contains("CONTROL AMBULATORIO");
        items.add(new ItemRevisionDTO("71",
            continuaManejo ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        return items;
    }

    // =========== MÉTODOS AUXILIARES ===========

    private void agregarItemsAmbulatorio(List<ItemRevisionDTO> items, String texto) {
        // Ítem 37: Antibiótico amplio espectro (solo DNT severa)
        items.add(new ItemRevisionDTO("37",
            (texto.toUpperCase().contains("ANTIBIOTICO") ||
             texto.toUpperCase().contains("AZITROMICINA") ||
             texto.toUpperCase().contains("AMOXICILINA"))
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 38: Ácido fólico
        items.add(new ItemRevisionDTO("38",
            texto.toUpperCase().contains("ACIDO FOLICO") ||
            texto.toUpperCase().contains("ÁCIDO FÓLICO")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 39: Paraclínicos básicos (Hb, glicemia, P de O)
        boolean paraclinicos = (texto.toUpperCase().contains("HEMOGLOBINA") ||
            texto.toUpperCase().contains("HB") ||
            texto.toUpperCase().contains("HEMOGRAMA")) &&
            texto.toUpperCase().contains("GLUCOSA") ||
            texto.toUpperCase().contains("GLICEMIA");
        items.add(new ItemRevisionDTO("39",
            paraclinicos ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 40: No se prescriben otros micronutrientes
        boolean micronutrientes = texto.toUpperCase().contains("VITAMINA A") ||
            texto.toUpperCase().contains("HIERRO") ||
            texto.toUpperCase().contains("ZINC");
        // Si los menciona como PRESCRITOS es NO cumplimiento
        items.add(new ItemRevisionDTO("40",
            !micronutrientes ? EstadoItem.SI : EstadoItem.NO, null));

        // Ítem 41: Vacunación + desparasitación
        items.add(new ItemRevisionDTO("41",
            texto.toUpperCase().contains("VACUN") ? EstadoItem.SI : EstadoItem.NO_REGISTRADO,
            null));

        // Ítem 42: FTLC prescrita correctamente
        items.add(new ItemRevisionDTO("42",
            texto.toUpperCase().contains("FTLC") ||
            texto.toUpperCase().contains("PLUMPY") ||
            texto.toUpperCase().contains("SOBRES")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 43: Información a madre sobre FTLC
        items.add(new ItemRevisionDTO("43",
            (texto.toUpperCase().contains("DOSIS DIARIA") &&
             texto.toUpperCase().contains("ALMACENA")) ||
            texto.toUpperCase().contains("ROEDORES")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 44: Recomienda LM si amamantado
        items.add(new ItemRevisionDTO("44",
            texto.toUpperCase().contains("LACTANCIA MATERNA") &&
            texto.toUpperCase().contains("FTLC")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 45: Orienta inicio gradual complementaria
        items.add(new ItemRevisionDTO("45",
            texto.toUpperCase().contains("COMPLEMENTARIA") ||
            texto.toUpperCase().contains("DIETA FAMILIAR")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 46: Aumento gradual dosis FTLC
        items.add(new ItemRevisionDTO("46",
            texto.toUpperCase().contains("AUMENTO GRADUAL") ||
            texto.toUpperCase().contains("PRIMERA SEMANA")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 47: Esquema seguimiento (7, 15, 30 días)
        items.add(new ItemRevisionDTO("47",
            texto.toUpperCase().contains("7") && texto.toUpperCase().contains("15") &&
            texto.toUpperCase().contains("30")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 48: Indaga consumo FTLC en seguimiento
        items.add(new ItemRevisionDTO("48",
            texto.toUpperCase().contains("SEGUIMIENTO") &&
            texto.toUpperCase().contains("FTLC")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 49: Madre recibe apoyo para LM (< 6 meses)
        items.add(new ItemRevisionDTO("49",
            texto.toUpperCase().contains("APOYO") &&
            texto.toUpperCase().contains("LACTANCIA")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
    }

    private void agregarItemsHospitalario(List<ItemRevisionDTO> items, String texto) {
        // Ítem 50: Secuencia lógica de acciones
        items.add(new ItemRevisionDTO("50",
            texto.toUpperCase().contains("ABCEDARIO") ||
            texto.toUpperCase().contains("FASE DE ESTABILIZACI")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 51: Tratamiento vía oral (alerta/consciente)
        items.add(new ItemRevisionDTO("51",
            texto.toUpperCase().contains("VIA ORAL") ||
            texto.toUpperCase().contains("VO ")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 52: Tratamiento parenteral (letárgico/inconsciente)
        // En este caso de ejemplo no hay parenteral → NA
        boolean parenteral = texto.toUpperCase().contains("VIA PARENTERAL") ||
            texto.toUpperCase().contains("ENDOVENOSO");
        items.add(new ItemRevisionDTO("52",
            parenteral ? EstadoItem.SI : EstadoItem.NA, null));

        // Ítem 53: Glicemia inicial
        boolean glicemia = texto.toUpperCase().contains("GLUCOMETRIA") ||
            texto.toUpperCase().contains("GLICEMIA") ||
            texto.toUpperCase().contains("GLUCOSA");
        items.add(new ItemRevisionDTO("53",
            glicemia ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 54: Tratamiento hipoglicemia vía oral
        items.add(new ItemRevisionDTO("54",
            texto.toUpperCase().contains("HIPOGLICEMIA")
            ? EstadoItem.SI : EstadoItem.NA, null));

        // Ítem 55: Oximetría y oxígeno
        boolean oximetria = texto.toUpperCase().contains("SAO2") ||
            texto.toUpperCase().contains("SPO2") ||
            texto.toUpperCase().contains("SATURACI");
        items.add(new ItemRevisionDTO("55",
            oximetria ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 56: Prevención/manejo hipotermia
        boolean hipotermia = texto.toUpperCase().contains("HIPOTERMIA") ||
            texto.toUpperCase().contains("TEMPERATURA CORPORAL") ||
            texto.toUpperCase().contains("CURVA TERMICA") ||
            texto.toUpperCase().contains("AMBIENTE TERMICO");
        items.add(new ItemRevisionDTO("56",
            hipotermia ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 57: Hidratación correcta (evitar parenteral)
        boolean hidratacion = texto.toUpperCase().contains("HIDRATACI") ||
            texto.toUpperCase().contains("SRO") ||
            texto.toUpperCase().contains("ORAL LENTA");
        items.add(new ItemRevisionDTO("57",
            hidratacion ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 58: Hb inicial (anemia)
        boolean hb = texto.toUpperCase().contains("HGB") ||
            texto.toUpperCase().contains("HEMOGLOBINA") ||
            texto.toUpperCase().contains("HEMOGRAMA");
        items.add(new ItemRevisionDTO("58",
            hb ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 59: Manejo nutricional con fórmulas
        boolean formulaTerapeutica = texto.toUpperCase().contains("F-75") ||
            texto.toUpperCase().contains("F75") ||
            texto.toUpperCase().contains("FORMULA F");
        items.add(new ItemRevisionDTO("59",
            formulaTerapeutica ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 60: Inicio F75 con TSS / vaso/cuchara
        boolean inicioF75 = texto.toUpperCase().contains("CUCHARA") ||
            texto.toUpperCase().contains("JERINGA") ||
            texto.toUpperCase().contains("TSS");
        items.add(new ItemRevisionDTO("60",
            inicioF75 ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 61: Oportunidad dx → inicio manejo (<2h)
        boolean menos2h = texto.toUpperCase().contains("<2H") ||
            texto.toUpperCase().contains("< 2 H") ||
            texto.toUpperCase().contains("MENOS DE 2");
        items.add(new ItemRevisionDTO("61",
            menos2h ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 62: No se administran líquidos parenterales
        boolean sinParenteral = !texto.toUpperCase().contains("LIQUIDOS ENDOVENOSOS") &&
            !texto.toUpperCase().contains("SOLUCIÓN SALINA ENDOVENOSA");
        // Si mencionan endovenoso como parte del aislamiento de IV cerrada → OK revisar
        items.add(new ItemRevisionDTO("62",
            sinParenteral ? EstadoItem.SI : EstadoItem.NO, null));

        // Ítem 63: Tiempo entre Dx y primera toma F-75
        String tiempoF75 = extraerConPatrones(texto,
            "(?i)tiempo entre (dx|diagn[oó]stico)[^\\n]{0,80}", 0);
        items.add(new ItemRevisionDTO("63",
            tiempoF75 != null ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, tiempoF75));

        // Ítem 64: Fórmula comercial transición (si no hay posibilidad LM)
        items.add(new ItemRevisionDTO("64",
            texto.toUpperCase().contains("TRANSICI") &&
            texto.toUpperCase().contains("FORMULA")
            ? EstadoItem.SI : EstadoItem.NA, null));

        // Ítem 65: LM continúa en 6-23 meses hospitalizados
        items.add(new ItemRevisionDTO("65",
            texto.toUpperCase().contains("LACTANCIA MATERNA") &&
            texto.toUpperCase().contains("HOSPITALI")
            ? EstadoItem.SI : EstadoItem.NA, null));

        // Ítem 66: F75 con técnica taza o vaso (estabilización → transición)
        items.add(new ItemRevisionDTO("66",
            (texto.toUpperCase().contains("TAZA") || texto.toUpperCase().contains("VASO"))
            && texto.toUpperCase().contains("F-75")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 67: FTLC en transición (reemplaza F75 gradualmente)
        boolean transicionFTLC = texto.toUpperCase().contains("TRANSICI") &&
            texto.toUpperCase().contains("FTLC");
        items.add(new ItemRevisionDTO("67",
            transicionFTLC ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 68: Orientación egreso (técnica vaso/cuchara)
        items.add(new ItemRevisionDTO("68",
            texto.toUpperCase().contains("EGRESO") &&
            (texto.toUpperCase().contains("VASO") || texto.toUpperCase().contains("CUCHARA"))
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));

        // Ítem 69: Seguimiento relactancia / extracción manual
        items.add(new ItemRevisionDTO("69",
            texto.toUpperCase().contains("RELACTANCIA") ||
            texto.toUpperCase().contains("EXTRACCION MANUAL") ||
            texto.toUpperCase().contains("EXTRACCIÓN MANUAL")
            ? EstadoItem.SI : EstadoItem.NO_REGISTRADO, null));
    }

    /**
     * Busca el primer grupo de captura del patrón regex.
     * @param texto   Texto donde buscar
     * @param patron  Expresión regular con grupos de captura
     * @param grupo   Número del grupo a retornar (0 = match completo)
     * @return Texto encontrado o null si no hay match
     */
    private String extraerConPatrones(String texto, String patron, int grupo) {
        Pattern p = Pattern.compile(patron, Pattern.MULTILINE);
        Matcher m = p.matcher(texto);
        if (m.find()) {
            return grupo == 0 ? m.group(0).trim() :
                   (m.groupCount() >= grupo ? m.group(grupo).trim() : null);
        }
        return null;
    }
}
```

**Nota para el desarrollador:** Los otros mappers siguen exactamente la misma estructura `IPSHCMapper`. La diferencia entre ellos radica en los patrones regex y las palabras clave, porque cada software de HC (Zeus Salud, Softmedical, Servinte, etc.) imprime el texto en formatos diferentes. El desarrollador deberá obtener una HC real de cada IPS y ajustar los patrones. El `GenericMapper` usa solo los patrones más universales y marca como `NO_REGISTRADO` lo que no puede extraer.

### 4.6 `FRHCDNTCalculatorService`
```
Algoritmo de cálculo (según el lineamiento de la Res. 2350/2020):

SECCIÓN a (ítems 1-31):
  - Total ítems evaluados = count(estado IN [SI, NO]) (excluye NA y NO_REGISTRADO)
  - Total ítems SI = count(estado == SI)
  - Porcentaje a = (totalSI / totalEvaluados) * 100
  - Si totalEvaluados == 0 → porcentaje = 0

SECCIÓN b (ítems 32-36):
  - Igual que sección a

SECCIÓN c:
  - Si TipoManejo.AMBULATORIO → evaluar ítems 37-49
  - Si TipoManejo.HOSPITALARIO → evaluar ítems 50-69
  - Igual cálculo

SECCIÓN d (ítems 70-71):
  - Igual cálculo

PORCENTAJE GLOBAL:
  - Promedio de los porcentajes de las secciones que tienen ítems evaluados > 0
  - GLOBAL = (a + b + c + d) / numSeccionesConDatos

SEMÁFORO:
  - GLOBAL >= 80 → BUENO (verde)
  - 70 <= GLOBAL < 80 → REGULAR (amarillo)
  - GLOBAL < 70 → MALO (rojo)

VERIFICACIÓN ANTROPOMÉTRICA (tabla al final del FRHCDNT):
  - Toma peso y talla del SIVIGILA (ya están en CasoSivigila)
  - Calcula Z-score P/T usando tablas OMS (WHO Anthro) → implementar con
    los coeficientes L, M, S de las tablas de la OMS en un CSV embebido
  - Compara con la clasificación registrada en la HC
  - Retorna: coincide (SI/NO), clasificación calculada
```

**Implementar cálculo Z-score local (sin API externa):**
```
Incluir como resource los archivos CSV de tablas OMS:
  - wfl_boys_0_2.csv, wfl_girls_0_2.csv  (peso/longitud 0-2 años)
  - wfl_boys_2_5.csv, wfl_girls_2_5.csv  (peso/talla 2-5 años)
  - wfh_boys.csv, wfh_girls.csv           (en pie > 2 años)
  Fuente: https://www.who.int/tools/child-growth-standards/standards

Fórmula Box-Cox:
  Z = ((y/M)^L - 1) / (L * S)
  donde y=valor medido, M=mediana, L=coef. Box-Cox, S=coef. variación
  Fuente: Res. 2465/2016 MINSALUD Colombia
```

---

## 5. Generación de Documentos DOCX

### 5.1 `DocxRevisionHCGenerator`
**Dependencia:** `org.apache.poi:poi-ooxml:5.3.0`

```
Estructura del DOCX generado (replica FRHCDNT_FINAL.xlsx como documento):

1. Encabezado con logo Alcaldía + título
2. Tabla identificación:
   - Fecha revisión, IPS, Responsable, Nivel
   - Datos del paciente: nombre, ID, HC, sexo, fecha nacimiento, edad
   - Afiliación SGSSS, EAPB
3. Tabla "Información de la atención" (ítems 1-31):
   - Col A: N°
   - Col B: Variable (descripción del ítem)
   - Col C: "Sí" → celda verde si SI
   - Col D: "No" → celda roja si NO
   - Col E: "N/a"
   - Col F: Información adicional (texto extraído)
   - Si NO_REGISTRADO: toda la fila en rojo claro, texto "NO REGISTRADO" en rojo
4. Subtotales sección a (a.a, a.b) con porcentaje
5. Tabla sección b (ítems 32-36) igual formato
6. Subtotales b
7. Tabla sección c.a AMBULATORIO o c.b HOSPITALARIO (según tipo)
   - Si no aplica la sección → fila con "NO APLICA - Manejo AMBULATORIO/HOSPITALARIO"
8. Subtotales c
9. Tabla sección d (70-71)
10. Subtotales d + PORCENTAJE GLOBAL con color según semáforo
11. Tabla verificación antropométrica del equipo
12. Tabla seguimiento (vacía si no hay datos)
13. Tabla egreso

Color coding en Apache POI XWPF:
  - SI        → background: #C6EFCE (verde claro)
  - NO        → background: #FFC7CE (rojo claro)
  - NA        → background: #FFEB9C (amarillo claro)
  - NO_REGISTRADO → background: #FF0000, texto: #FF0000 (rojo intenso)
  - SEMÁFORO BUENO → #00B050
  - SEMÁFORO REGULAR → #FFC000
  - SEMÁFORO MALO → #FF0000
```

### 5.2 `DocxActaGenerator`
```
Estructura del DOCX de Acta (replica ACTA_DNT_SINAPSIS_1303206.pdf):

Página 1: Encabezado oficial Alcaldía + tabla
  - Logo Alcaldía en celda superior izquierda
  - "ACTA DE REUNIÓN", Código DEP-FO-004, Fecha, Versión, Página
  - Tabla: ACTA No, Fecha, Lugar (IPS auditada)
  - Hora inicio, Hora final
  - Dependencia: "Secretaria de Salud – Dimensión Seguridad Alimentaria y Nutricional"
  - Tema/Asunto: texto estándar con nombre de la IPS
  - Objetivo: texto estándar con nombre de la IPS
  - N/A en revisión de compromisos anteriores
  - Orden del día: numerado 1-5 (igual al modelo)
  - Desarrollo reunión: texto con tabla de casos

Tabla de casos auditados (generada automáticamente):
  | FECHA NOTIFICACIÓN | NOMBRES Y APELLIDOS | NÚMERO IDENTIFICACIÓN |
  ← datos de cada CasoSivigila seleccionado

Párrafo por cada caso (con datos del SIVIGILA):
  RC/CC XXXXXXXXX [iniciales] menor notificado(a)...
  con datos de: edad, z-score, peso, talla, PB

Porcentajes de adherencia:
  | NOTIFICACIÓN SIVIGILA | % CUMPLIMIENTO |
  ← generado de RevisionHC.porcentajeGlobal de cada caso
  | TOTAL | N casos |
  | % ADHERENCIA | (promedio global) | ← color semáforo

Página 2: Conclusiones y Plan de Mejora (editable)
Página 3: Compromisos (tabla: actividad, responsable, fecha)
  ← responsable: nombre de la IPS auditada

Página 4: Evidencia fotográfica
  - Foto embebida en el documento (imagen cargada por auditor)
  - Foto de asistencia como Anexo separado

Logo: cargar desde resources/templates/logo_alcaldia.png
  y embeber con XWPFDocument.addPictureData()
```

---

## 6. Flujo de la UI con Vaadin 24

```
INICIO
  └─ InicioView (lista de sesiones previas + botón "Nueva Auditoría")
      │
      ▼ [Nueva Auditoría]
  PASO 1: ImportarReporteView
      - Upload de xlsx SIVIGILA
      - Campo: nombre de la auditoría, fecha, hora inicio/fin
      - Botón "Importar" → SivigilaImportService
      - Muestra resumen: N casos por IPS
      │
      ▼ [Continuar]
  PASO 2: SeleccionarPacientesView
      - Accordion agrupado por IPS (con nombre + NIT)
      - Dentro de cada IPS: Grid con columnas:
          RC/CC | Nombre completo | Fecha nacimiento | Edad | Dx | Tipo manejo
      - Checkbox de selección por fila (Vaadin Grid multiselect)
      - Botón "Auditar seleccionados" (mínimo 1 seleccionado)
      │
      ▼ [Iniciar auditoría]
  PASO 3: AuditarHCView (se repite por cada paciente seleccionado)
      - Barra de progreso: "Paciente 1 de N"
      - Tarjeta PacienteCard con datos del SIVIGILA (read-only)
      - Upload PDF de la historia clínica:
          - Drag & drop o botón
          - Validación: solo PDF, máximo 20MB
          - Al subir: PDFExtractorService → HCMapperFactory → mapper
          - Spinner mientras procesa
      - Vista previa del texto extraído (TextArea colapsable, read-only)
      - Botón "Revisar campos extraídos →"
      │
      ▼ [Revisar campos]
  PASO 4: RevisionHCEditorView
      - Panel izquierdo: PDF viewer embebido (iframe o pdf.js)
      - Panel derecho: formulario FRHCDNT
          - Por cada ítem: descripción + SelectField(SI/NO/NA/NO_REGISTRADO)
            + TextField para información adicional
          - Ítems NO_REGISTRADO: resaltados en rojo
          - Secciones colapsables (a, b, c, d)
          - Panel de totales en vivo (se recalculan con FRHCDNTCalculatorService)
          - Semáforo con badge de color
      - Botón "Aprobar esta revisión" → guarda RevisionHC con estado APROBADO
      - Botón "Guardar borrador" → guarda con estado BORRADOR
      - Navegación: "< Anterior" "Siguiente >"
      │
      ▼ [Todas aprobadas] → [Generar Acta]
  PASO 5: ActaEditorView
      - Datos del acta: nro acta, fecha, hora inicio/fin, lugar (IPS)
      - Vista previa del acta completa (RichTextEditor Vaadin o TextArea por sección)
      - Tabla de pacientes (auto-generada, editable)
      - Tabla de adherencia (auto-generada)
      - Upload foto evidencia reunión (JPG/PNG/PDF)
      - Upload foto registro asistencia (JPG/PNG/PDF)
      - Botón "Aprobar Acta"
      │
      ▼ [Acta aprobada]
  PASO 6: ExportarView
      - Resumen final: N pacientes auditados, % adherencia general
      - Botón "Generar y Descargar ZIP"
          → ZipPackagerService genera:
              /acta_reunion_IPS_fecha.docx
              /revisiones/FRHCDNT_RC123456_NombrePaciente.docx
              /revisiones/FRHCDNT_RC789012_NombrePaciente.docx
              ...
          → StreamResource → download automático
      - Botón "Nueva Auditoría"
```

---

## 7. Configuración (`application.properties`)

```properties
# ============================================================
# Spring Boot - Herramienta Auditoría DNT Barrancabermeja
# ============================================================

# Puerto de la aplicación (Vaadin corre en este puerto)
server.port=8080

# ---- H2 embebida (persistencia entre sesiones) ----
# FILE mode: los datos se guardan en disco entre reinicios
spring.datasource.url=jdbc:h2:file:./data/auditoria_dnt;AUTO_SERVER=TRUE
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# Hibernate: actualiza el esquema automáticamente
# Cambiar a 'validate' cuando el esquema sea estable
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# H2 Console (solo para desarrollo; deshabilitar en producción)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# ---- Vaadin 24 ----
vaadin.launch-browser=true
# En producción:
# vaadin.productionMode=true

# ---- Carga de archivos (PDFs de HC) ----
spring.servlet.multipart.max-file-size=30MB
spring.servlet.multipart.max-request-size=30MB

# ---- Directorio temporal para archivos subidos ----
app.upload.temp-dir=./temp-uploads

# ---- Nombre del auditor (pre-cargado) ----
app.auditor.nombre=Rocío Del Carmen Diaz Sarmiento

# ---- Logo institucional (ruta relativa desde resources) ----
app.logo.path=templates/logo_alcaldia.png
```

---

## 8. `build.gradle.kts`

```kotlin
plugins {
    java
    id("org.springframework.boot") version "3.3.5"
    id("io.spring.dependency-management") version "1.1.6"
    id("com.vaadin") version "24.5.4"
}

group = "co.gov.barrancabermeja"
version = "1.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

// Versión de Vaadin alineada con el plugin
vaadin {
    optimizeBundle = false // true solo para producción
}

dependencies {
    // Spring Boot
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-web")

    // Vaadin 24 con Spring Boot
    implementation(platform("com.vaadin:vaadin-bom:24.5.4"))
    implementation("com.vaadin:vaadin-spring-boot-starter")

    // H2 (base de datos embebida, persistencia entre sesiones)
    runtimeOnly("com.h2database:h2")

    // Apache PDFBox 3 — extracción de texto de PDFs
    implementation("org.apache.pdfbox:pdfbox:3.0.2")

    // Apache POI XWPF — generación de DOCX (Word) y lectura de XLSX
    implementation("org.apache.poi:poi-ooxml:5.3.0")

    // Para evitar conflicto de versiones de commons-compress con PDFBox y POI
    implementation("org.apache.commons:commons-compress:1.27.1")

    // Lombok (opcional pero recomendado para reducir boilerplate en entidades)
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    // Test
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
```

---

## 9. Empaquetado para Windows 11 Pro

```
Opción A (recomendada — más simple): Fat JAR + script BAT
─────────────────────────────────────────────────────────
1. ./gradlew bootJar → genera build/libs/auditoria-dnt-1.0.0.jar
2. Crear AuditoriaDNT.bat:
   @echo off
   title Auditoría DNT - Secretaría de Salud Barrancabermeja
   java -Xmx512m -jar auditoria-dnt-1.0.0.jar
   pause
3. El JAR + BAT + carpeta /data + /temp-uploads van en la misma carpeta
4. Primer arranque: Java 21 debe estar instalado en el PC de Rocío
   (descargar Eclipse Temurin 21 LTS de adoptium.net)
5. Al abrir el BAT, Spring Boot arranca y el browser abre en http://localhost:8080

Opción B: jpackage (instalador MSI nativo)
─────────────────────────────────────────────────────────
Requiere JDK 21 instalado durante el build:
  jpackage \
    --input build/libs \
    --name "Auditoria-DNT" \
    --main-jar auditoria-dnt-1.0.0.jar \
    --type msi \
    --win-shortcut \
    --win-menu \
    --icon src/main/resources/templates/icono.ico
Genera un instalador .msi que instala la app + JRE bundleado.
La ventaja: no requiere que el PC de Rocío tenga Java instalado.
```

---

## 10. Tests Sugeridos

```
mapper/
  UnidadClinicaSanNicolasMapperTest.java
    - testExtraerPesoNacer_encontrado()
    - testExtraerPesoNacer_noRegistrado()
    - testExtraerPruebadeApetito_positiva()
    - testItemsAmbulatorio_cuandoTipoManejoAmbulatorio()
    - testItemsHospitalario_cuandoTipoManejoHospitalario()
    - testTextoCompleto_HCRealSanNicolas()  ← usa el PDF adjunto como fixture

service/
  FRHCDNTCalculatorServiceTest.java
    - testCalculoPorcentajeSeccionA()
    - testSemaforoMalo_porcentajeMenor70()
    - testSemaforoRegular_70a80()
    - testSemaforoBueno_mayor80()
    - testCalculoGlobal_soloSeccionesConDatos()

  SivigilaImportServiceTest.java
    - testImportarXlsx_21registros()
    - testAgruparPorIPS_9IPS()
    - testTipoManejoAmbulatorio_cuandoCampo2()
    - testTipoManejoHospitalario_cuandoCampo1()
```

---

## 11. Resumen de IPS y Mappers

| NIT          | Nombre IPS                                  | Mapper                              |
|--------------|---------------------------------------------|-------------------------------------|
| 804008792    | FORPRESALUD IPS                             | ForpresaludMapper                   |
| 900365899    | HOSPITAL REGIONAL MAGDALENA MEDIO           | HospitalRegionalMapper              |
| 800065396    | IDIME BARRANCABERMEJA SANITAS               | IdimeSanitasMapper                  |
| 8000380243   | UNIDAD CLINICA LA MAGDALENA SAS             | UnidadClinicaMagdalenaMapper        |
| 8000907494   | CLINICA PIEDECUESTA SA BARRANCABERMEJA      | ClinicaPiedecuestaMapper            |
| 900239673    | CENTRO MEDICO SINAPSIS IPS SAS              | SinapsisMapper                      |
| 8290018466   | CENTROS DE SALUD MUNICIPALES (Cardales, Danubio, Campín) | CentrosSaludMunicipalesMapper |
| 900064250    | UNIDAD CLINICA SAN NICOLAS SAS              | UnidadClinicaSanNicolasMapper ✓     |
| 0 (fallback) | Cualquier IPS nueva                         | GenericMapper                       |

**El mapper de Unidad Clínica San Nicolás es el único completamente desarrollado aquí porque es la única HC de ejemplo disponible. Para los demás, el desarrollador debe obtener muestras de HC reales de cada IPS y ajustar los patrones regex.**

---

## 12. Decisiones de Diseño a Confirmar con Rocío

Antes de empezar a codificar, verificar con la usuaria:

1. **Número de acta:** Lo digita ella manualmente.
2. **Texto del acta:** Las secciones de conclusiones, plan de mejora y compromisos son siempre iguales y solo cambia la IPS. Se pueden pre-cargar como plantilla editable.
3. **Logo Alcaldía:** Se provee mas adelante.
4. **Resolución 0115 de 2026** aplica a todas las actas.
5. **Foto de evidencia:** Es una sola.