# Documento Maestro de Arquitectura, Código y Decisiones — PisciData

Documento técnico de referencia para entender, mantener y defender cada capa, archivo, patrón de diseño y decisión arquitectónica de **PisciData** (Backend .NET 10, Servidor MCP, App Móvil Kotlin Multiplatform y Despliegue en Railway).

---

## 1. Visión General de la Arquitectura

PisciData está estructurado como un sistema distribuido de **3 componentes desacoplados**:

1. **App Móvil (`PisciDataFrontend`, Kotlin Multiplatform + Compose Multiplatform):**
   - Arquitectura **Clean Architecture + MVI (Model-View-Intent)** con inyección de dependencias **Koin**.
   - **Modo Híbrido (`RemoteBackendConfig`):** detecta automáticamente si hay un servidor local conectado por USB (`adb reverse tcp:5007 tcp:5007`) y, si no está disponible, enruta transparente y automáticamente hacia **Railway 24/7** (`https://piscidatabackend-production.up.railway.app`).
2. **Backend API (`PisciDataBackend`, .NET 10 + EF Core 9 + MySQL 8):**
   - Arquitectura en capas: **Controllers → Application Services → Repositories → Domain Models / MySQL**.
   - Autenticación stateless mediante **JWT Bearer** y contraseñas con **BCrypt**.
   - Inicialización idempotente de esquema y datos en `DatabaseInitializer.cs`.
3. **Servidor MCP (`PisciDataMCP`, Model Context Protocol sobre `stdio`):**
   - Expone **51 herramientas tipadas** en 13 módulos hacia el Backend API propagando el JWT del usuario autenticado (principio de mínimo privilegio: la IA solo ve y modifica datos del usuario dueño, y no tiene herramientas `DELETE`).

---

## 2. Backend (.NET 10) — Capas, Archivos y Patrones

### 2.1 Capa de Clientes IA y Optimización de Tokens
- **`OllamaApiClient.cs` (Patrón Fachada):** punto único de entrada para `AiChatService`. Si existe `ApiKey` configurada, delega a `OpenAiCloudChatClient` (Groq Cloud); si no, delega a `LocalOllamaChatClient` (Ollama local).
- **`OpenAiCloudChatClient.cs` (Orquestador Cloud):** arma la ventana de historial (últimos 8 mensajes), invoca a `McpToolRouter` con los últimos 4 mensajes (usuario + asistente) para no perder contexto en respuestas cortas, y ejecuta el bucle de `tool_calls`.
- **`OpenAiCloudTransport.cs` (Transporte + Resiliencia):** encapsula las peticiones HTTP a `/chat/completions`, implementa **rotación automática de modelos** ante `413/429/404` (`meta-llama/llama-4-scout-17b-16e-instruct` de 30,000 TPM → `llama-3.3-70b-versatile` → `llama-3.1-8b-instant` → `openai/gpt-oss-20b`) y **reintento silencioso** con espera automática ante `HTTP 429` cortos (`<= 8s`).
- **`McpToolRouter.cs` (Tool Routing por Intención):** normaliza nombres `snake_case` exportados por el SDK de MCP (ej. `create_water_quality`) y filtra las 51 herramientas enviando solo las del dominio detectado + herramientas base (`GetFarms`, `GetPonds`, `GetProductionCycles`, `GetFarmReport`), reduciendo el consumo de tokens por turno en **~70%**.
- **`AiPayloadFormatter.cs`:** compacta descripciones de esquemas MCP y recorta salidas largas de herramientas para respetar el presupuesto de TPM.
- **`AiSystemPromptBuilder.cs`:** centraliza el prompt con hora de Bolivia (`UTC-4`), lenguaje natural de piscicultor, resolución interna de IDs sin interrogar al usuario, aislamiento entre cambios de tema y formato móvil plano (sin `#` ni listas anidadas).

### 2.2 Analítica, Reportes y Alertas Inteligentes
- **`ReportService.cs`:** responsable únicamente de consultar EF Core (`AsNoTracking`) para la granja del usuario.
- **`FarmReportCalculator.cs` (Cálculo Puro):** calcula biomasa estimada, FCR, tasa de mortalidad, rendimiento por ciclo e historiales cronológicos (`WaterQualityHistory`, `GrowthHistory`, últimos 12 puntos).
- **`FarmAlertEvaluator.cs` + `AquacultureThresholds.cs`:** evalúan umbrales acuícolas centralizados (Oxígeno `< 4.5` / `< 3.5 mg/L`, pH fuera de `6.5–8.5`, Temperatura fuera de `22–32 °C`, Mortalidad `> 5%` / `> 10%`, Stock `<= mínimo`) generando alertas con severidad (`CRITICAL`/`WARNING`) y recomendación accionable.
- **`FarmInsightBuilder.cs`:** genera el diagnóstico operativo en lenguaje natural.

### 2.3 Módulos de Negocio Agregados (100% HUs)
- **Salud y Tratamientos (`HU-55`..`59`):** `Healthtreatment.cs`, `PiscidatadbContext.Health.cs` (partial para no contaminar el DbContext generado), `HealthTreatmentRepository.cs`, `HealthTreatmentService.cs`, `HealthTreatmentsController.cs` + creación automática `CREATE TABLE IF NOT EXISTS healthtreatments` en `DatabaseInitializer.cs`.
- **Especies (`HU-16`..`18`):** `SpeciesService.cs` + `SpeciesController.cs` (`GET`/`POST /api/Species`).
- **Acceso, Roles y Recuperación (`HU-03`..`05`):** `UserAccessService.cs` + `UserAccessController.cs` (`recover-password`, `team`, `role`, `status`) + bloqueo de login a cuentas inactivas en `UsersController.cs`.

---

## 3. Frontend Móvil (KMP + Compose) — Clean Architecture + MVI

### 3.1 Infraestructura Compartida
- **`RemoteHttpExecutor.kt` (Patrón DRY + Template Method):** centraliza todas las llamadas HTTP (`get`, `postUnit`, `putUnit`, `patchUnit`, `deleteUnit`), inyección de token `Bearer`, fallback híbrido (`RemoteBackendConfig.urlsFor`) y propagación real de errores HTTP `4xx/5xx`.
- **`SessionManager.kt` (Estado Reactivo Global):** expone `StateFlow` para `token`, `farms`, `selectedFarmId`, `aiMutationVersion` y `farmDataVersion`. Cuando el Chat IA o cualquier formulario muta datos, incrementa la versión y los ViewModels (`DatabaseViewModel`, `TaskViewModel`, `ReportsViewModel`, `HealthTreatmentViewModel`) se refrescan automáticamente mediante `combine(...)`.
- **`PisciColors.kt`:** paleta semántica centralizada (cero colores hex literales en pantallas).
- **`DateTimeUtil.kt`:** utilidad multiplataforma `expect/actual` para fecha/hora real de Bolivia (`UTC-4`).

### 3.2 Inyección de Dependencias (Koin)
- **`DataModule.kt`:** registra `SessionManager`, `RemoteHttpExecutor`, servicios y repositorios mediante **Constructor Injection** (sin Service Locator `KoinPlatform.getKoin()`).
- **`DomainModule.kt`:** registra todos los casos de uso (`Get*`, `Create*`, `Update*`, `Delete*`).
- **`PresentationModule.kt`:** registra los ViewModels con `viewModelOf(::...)`.

### 3.3 Módulos de Presentación (SRP, archivos ≤ 160 líneas)
- **Reportes:** `ReportsScreen.kt` (135 L) + `BiomassHeroCard.kt`, `SmartAlertsCard.kt`, `AlertItemRow.kt`, `ReportKpiGrid.kt`, `WaterQualityChartCard.kt`, `GrowthChartCard.kt`, `MobileLineChart.kt` (gráficas nativas en Compose `Canvas` con franja de rango óptimo), `PondFilterRow.kt`, `ActiveCyclesSection.kt`.
- **Base de Datos (`DatabaseScreen.kt`):** 9 pestañas operativas (`Ciclos`, `Estanques` + `PondHistoryDialog`, `Inventario`, `Alimento`, `Biometría`, `Agua`, `Cosecha`, `Mortalidad`, `Salud` con `SaludTab` + `HealthTreatmentCard` + `HealthTreatmentFormDialog`).
- **Perfil y Acceso:** `ProfileScreen.kt` con `FarmManagementCard` + `EditFarmDialog` (`HU-07`), `SpeciesCatalogCard` (`HU-16..18`), `TeamManagementCard` (`HU-03`, `HU-05`), y `RecoverPasswordDialog` en `LoginScreen.kt` (`HU-04`).

---

## 4. Decisiones Clave para Defender ante el Docente

1. **¿Por qué MCP sobre SQL y no Vectorización (RAG) de la BD?**
   - Los datos acuícolas (biomasa, stock, oxígeno, mortalidad) son **transaccionales y numéricos en tiempo real**. Una base vectorial busca por similitud aproximada y no garantiza exactitud ni permisos por usuario. MCP consulta MySQL en tiempo real con JWT. La vectorización solo aplicaría como mejora futura para manuales técnicos en PDF.
2. **¿Por qué la IA no tiene herramientas `DELETE`?**
   - Por **principio de mínimo privilegio**: la IA puede consultar y registrar operaciones, pero las eliminaciones destructivas requieren confirmación explícita del usuario (`ConfirmDeleteDialog`) en la app móvil.
3. **¿Por qué ramas independientes (`feat/*`)?**
   - Permite mantener dos entornos paralelos (Nube Railway + Groq en `feature/ux-ui-redesign` y entorno local/`ngrok` en `main`) e integrar o revertir cada mejora de forma aislada sin romper el sistema.
4. **¿Cómo se garantiza mantenibilidad?**
   - Refactorización estricta bajo **SRP (Single Responsibility Principle)**, **DRY (`RemoteHttpExecutor`)**, **Constructor Injection** y separación en capas **Data / Domain / Presentation**.
