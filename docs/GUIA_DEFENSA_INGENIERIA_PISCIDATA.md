# Guía Completa de Defensa Técnica — PisciData
> **Enfoque:** Defensa frente a tribunal de ingenieros de software.
> **Cobertura:** 69/69 Historias de Usuario (100%) · 13 módulos · 51 herramientas MCP · 0 errores · 0 antipatrones en módulos nuevos/refactorizados.

---

## 1. Arquitectura Global del Sistema (Vista de Ingeniero)

PisciData es una plataforma acuícola distribuida compuesta por **4 piezas coordinadas**:

```text
[App Móvil KMP (Android/Compose)]
        │  HTTP/HTTPS + JWT Bearer (Modo Híbrido: 127.0.0.1:5007 → Railway HTTPS)
        ▼
[PisciDataBackend (.NET 10 Web API)] ──► [MySQL 8 (Railway / Local)]
        │  stdio (JSON-RPC 2.0) + propagación de JWT en _meta.authorization
        ▼
[PisciDataMCP (.NET 10 MCP Server · 51 herramientas)]
        │  HTTP interno (127.0.0.1:$PORT/api) con el JWT del usuario
        ▼
[Proveedor LLM: Groq Cloud (30k TPM) ó Ollama Local]
```

### ¿Cómo viaja un mensaje del Chat IA de principio a fin?
1. El piscicultor dicta o escribe en `ChatScreen.kt`: *"Registra calidad de agua en el primer estanque: oxígeno 3.2, pH 5.8 y temperatura 19"*.
2. `ChatViewModel` envía `POST /api/aiconversations/{id}/messages` con el **JWT** del usuario mediante `ChatService`.
3. `AiChatService.SendMessageAsync` lee el historial reciente (**últimos 8 mensajes**), inyecta el prompt del sistema (`AiSystemPromptBuilder`, con hora exacta de Bolivia `UTC-4`) y llama a `OllamaApiClient.ChatAsync`.
4. `OllamaApiClient` (Fachada) detecta si existe `AI:Ollama:ApiKey`:
   - Si existe → delega a `OpenAiCloudChatClient` (Groq Cloud).
   - Si está vacía → delega a `LocalOllamaChatClient` (Ollama local).
5. `OpenAiCloudChatClient` pide el catálogo de herramientas a `McpToolService`, lo pasa por `McpToolRouter.FilterToolsForContext` usando los **últimos 4 mensajes (usuario + asistente)** y reduce de 51 herramientas a ~8–12 (~70% menos tokens), luego compacta descripciones con `AiPayloadFormatter`.
6. `OpenAiCloudTransport` envía la petición a Groq (`meta-llama/llama-4-scout-17b-16e-instruct`, 30,000 TPM). Si recibe `413/429/404`, rota al siguiente modelo (`llama-3.3-70b-versatile` → `llama-3.1-8b-instant` → `openai/gpt-oss-20b`), y si persiste un `429` corto (`<= 8s`), espera automáticamente y reintenta sin mostrar error al usuario.
7. El LLM decide invocar `get_ponds` → `get_production_cycles_by_farm` → `create_water_quality` (en `snake_case`).
8. `McpToolService` reenvía cada llamada por `stdio` JSON-RPC a `PisciDataMCP`, adjuntando el JWT original del usuario en `_meta.authorization`.
9. `WaterQualityTools.CreateWaterQuality` llama al endpoint autenticado `POST /api/WaterQuality` en el propio backend, aplicando **exactamente las mismas validaciones de negocio, ownership y persistencia en MySQL** que la app móvil.
10. `AiChatService` persiste el mensaje del usuario y la respuesta del asistente en `aimessage` **solo si la IA respondió con éxito** (costo cero en BD ante fallos).
11. Al volver la respuesta al celular, `ChatViewModel` llama a `sessionManager.notifyAiDataChanged()`.
12. `DatabaseViewModel`, `ReportsViewModel`, `TaskViewModel` y `HealthTreatmentViewModel` (que observan `aiMutationVersion` vía `combine(...)`) se refrescan automáticamente: el punto nuevo aparece en la gráfica de agua y se disparan las **3 Alertas Inteligentes** sin que el usuario tenga que recargar nada.

---

## 2. Mapa Exacto de Archivos y Clases Importantes

### 2.1 Backend — IA, MCP y Optimización (`PisciDataBackend/Infraestructure/Clients/` y `Application/Services/`)
| Archivo | Líneas | Qué hace y por qué existe |
|---|---|---|
| `OllamaApiClient.cs` | 38 L | **Fachada pura.** Antes era una clase dios de 498 líneas. Ahora solo enruta entre nube (Groq) y local (Ollama) manteniendo intacta la firma de DI. |
| `OpenAiCloudChatClient.cs` | 159 L | **Orquestador Cloud.** Arma la ventana de 8 mensajes, enruta herramientas MCP con los últimos 4 mensajes y gestiona el loop de `tool_calls`. |
| `OpenAiCloudTransport.cs` | 119 L | **Transporte HTTP + Resiliencia.** Construye payloads, inyecta Bearer API Key, rota modelos ante 413/429/404 y ejecuta reintento silencioso ante `HTTP 429`. |
| `LocalOllamaChatClient.cs` | 129 L | **Cliente Local.** Ejecuta `/api/chat` contra Ollama local sin contaminar el flujo cloud. |
| `McpToolRouter.cs` | 94 L | **Enrutador por Intención.** Filtra herramientas MCP por dominio (agua, salud, stock, biometría, tareas, etc.) normalizando `snake_case` (`name.Replace("_", "")`) porque el SDK C# de MCP exporta `CreateWaterQuality` como `create_water_quality`. |
| `AiPayloadFormatter.cs` | 127 L | **Formateo y Compactación.** Recorta descripciones largas de JSON Schema, trunca respuestas MCP gigantes (>3500 chars), limpia etiquetas `<think>` y parsea `"try again in Xs"`. Cero números mágicos. |
| `AiSystemPromptBuilder.cs` | 22 L | **Prompt Desacoplado.** Inyecta hora Bolivia (`UTC-4`), lenguaje natural de piscicultor, ocultamiento de IDs/códigos internos, aislamiento entre cambios de tema y formato móvil plano. |
| `AiChatService.cs` | 173 L | **Caso de Uso de Chat.** Valida propiedad de la conversación, carga últimos 8 mensajes, invoca `OllamaApiClient` y persiste en MySQL solo tras éxito. |

### 2.2 Backend — Reportes, Alertas, Salud, Especies y Acceso (`PisciDataBackend/`)
| Archivo | Qué hace y por qué existe |
|---|---|
| `Application/Services/ReportService.cs` (90 L) | Solo consultas EF Core (`AsNoTracking`) para la granja del usuario. Delegó todos los cálculos a `FarmReportCalculator`. |
| `Application/Services/FarmReportCalculator.cs` (156 L) | **Cálculo puro.** Biomasa estimada, FCR, tasa de mortalidad, rendimiento por ciclo y las 2 series históricas cronológicas (`WaterQualityHistory` y `GrowthHistory`, últimos 12 puntos reales). |
| `Application/Services/AquacultureThresholds.cs` (24 L) | **Fuente única de verdad** de umbrales acuícolas (`O₂ < 4.5 / < 3.5`, `pH 6.5–8.5`, `Temp 22–32 °C`, `Mortalidad > 5% / > 10%`). |
| `Application/Services/FarmAlertEvaluator.cs` (122 L) | Evalúa agua, mortalidad e inventario (alimentos + suministros) y genera alertas ordenadas (`CRITICAL` primero, luego `WARNING`) con recomendación accionable. |
| `Application/Services/FarmInsightBuilder.cs` (29 L) | Genera el texto de diagnóstico ejecutivo según prioridad clínica/operativa. |
| `Domain/Models/Healthtreatment.cs` + `Infraestructure/Persistence/PiscidatadbContext.Health.cs` | Entidad del Módulo 11 (`HU-55`..`59`). Se usó **clase `partial`** (`OnModelCreatingPartial`) para no modificar ni ensuciar el archivo autogenerado `PiscidatadbContext.cs` (839 L). |
| `Infraestructure/Persistence/DatabaseInitializer.cs` | Ejecuta el seed inicial si la BD está vacía y luego garantiza `CREATE TABLE IF NOT EXISTS healthtreatments (...)` de forma **idempotente** tanto en Railway como en local. |
| `Controllers/HealthTreatmentsController.cs` + `HealthTreatmentService.cs` + `HealthTreatmentRepository.cs` | CRUD completo de eventos sanitarios, síntomas, tratamientos, medicamentos y dosis con validación de propiedad por usuario y soft-delete (`IsActive = false`). |
| `Controllers/SpeciesController.cs` + `SpeciesService.cs` | Catálogo completo de especies (`GET /api/Species`) y registro sin duplicados (`POST /api/Species`) (`HU-16`..`18`). |
| `Controllers/UserAccessController.cs` + `UserAccessService.cs` | Recuperación de contraseña con BCrypt (`HU-04`), gestión de equipo (`GET/POST /team`), cambio de roles (`HU-03`) y activar/desactivar usuarios (`HU-05`). |
| `Controllers/UsersController.cs` | Login con BCrypt + emisión de JWT (`NameIdentifier`, `Name`, `Role`) + **bloqueo real** si `user.IsActive == false`. |

### 2.3 Servidor MCP (`PisciDataMCP/`)
- `Program.cs`: configura `HttpClient` hacia `PisciDataApi:BaseUrl` y registra los **13 módulos de herramientas** (`FarmTools`, `PondTools`, `ProductionCycleTools`, `BiometricTools`, `FeedingTools`, `FeedTools`, `SupplyTools`, `WaterQualityTools`, `TaskTools`, `HarvestTools`, `MortalityTools`, `ReportTools`, `HealthTreatmentTools` → **51 herramientas**).
- Logs redirigidos estrictamente a `stderr` (`LogToStandardErrorThreshold = LogLevel.Trace`) porque `stdout` es el canal exclusivo de mensajes JSON-RPC 2.0 del protocolo MCP.

### 2.4 Frontend Móvil KMP (`PisciDataFrontend/.../shared/src/commonMain/kotlin/ucb/piscidata/`)
| Capa / Archivo | Qué hace y por qué existe |
|---|---|
| `data/remote/RemoteBackendConfig.kt` | Define la estrategia **Híbrida** (URLs locales `127.0.0.1:5007` + nube Railway) y el switch reactivo `useLocalOnly`. |
| `data/remote/RemoteHttpExecutor.kt` (83 L) | **Patrón DRY / Template Method.** Un solo punto para `get`, `postUnit`, `putUnit`, `patchUnit`, `deleteUnit`, Bearer token, fallback de URLs y propagación real de errores HTTP `4xx/5xx` (eliminó cientos de líneas duplicadas y falsos `Result.success(Unit)`). |
| `session/SessionManager.kt` (72 L) | Estado global reactivo (`StateFlow`): `token`, `farms`, `selectedFarmId`, `aiMutationVersion` y `farmDataVersion`. Desacopla la sincronización entre Chat, Granja, Tareas y Reportes sin referencias circulares. |
| `di/DataModule.kt`, `DomainModule.kt`, `PresentationModule.kt` | Inyección de dependencias **Koin** por constructor. Se eliminó el antipatrón *Service Locator* (`KoinPlatform.getKoin().get()`) en todos los servicios refactorizados y nuevos. |
| `ui/theme/PisciColors.kt` | Paleta semántica centralizada. Cero colores hex hardcodeados en componentes nuevos. |
| `util/DateTimeUtil.kt` | `expect/actual` multiplataforma para obtener fecha/hora real de Bolivia (`UTC-4`) en todos los formularios (reemplazó fechas fijas). |
| `database/data/service/InventoryIdCodec.kt` | Encapsula el offset de IDs entre Alimentos y Suministros (eliminó el número mágico `100000`). |
| `reports/presentation/components/MobileLineChart.kt` | Gráfica nativa en **Compose `Canvas`** (100% KMP, sin dependencias Android-only), con degradado, franja verde de rango óptimo y etiquetas sin solapamiento móvil. |
| `reports/presentation/components/WaterQualityChartCard.kt` & `GrowthChartCard.kt` & `PondFilterRow.kt` | Gráficas interactivas (`HU-43`, `HU-49`) con selector táctil (`O₂/pH/Temp` y `Peso/Biomasa`) y filtro por estanque. |
| `reports/presentation/components/SmartAlertsCard.kt` & `AlertItemRow.kt` | Panel de alertas priorizadas (`HU-41`, `42`, `54`, `64`) con respaldo local (`AquacultureThresholds.resolveAlerts`) si se conecta a un backend antiguo. |
| `database/presentation/screen/salud/*` + `HealthTreatmentViewModel.kt` | Módulo completo de Salud (`SaludTab`, `HealthTreatmentCard`, `HealthTreatmentFormDialog`) con ViewModel dedicado (SRP). |
| `database/presentation/screen/estanques/PondHistoryDialog.kt` | Historial de ciclos activos y finalizados por estanque (`HU-15`). |
| `profile/presentation/components/*` + `AdminCatalogViewModel.kt` | `FarmManagementCard` + `EditFarmDialog` (`HU-07`), `SpeciesCatalogCard` (`HU-16..18`), `TeamManagementCard` (`HU-03`, `HU-05`). |
| `auth/presentation/components/RecoverPasswordDialog.kt` | Recuperación de contraseña directo desde `LoginScreen` (`HU-04`). |

---

## 3. Patrones de Diseño y Principios de Ingeniería Aplicados

1. **Clean Architecture (Data / Domain / Presentation):** Los `ViewModel` no conocen Ktor ni DTOs de red crudos cuando hay capa de dominio; dependen de `UseCase` e interfaces `Repository` (Principio de Inversión de Dependencias — **DIP**).
2. **MVI (Model-View-Intent) unidireccional:** Pantallas envían `Event` (`DatabaseEvent`, `ProfileEvent`, `TaskEvent`), el `ViewModel` reduce a un `StateFlow` inmutable (`State`) y emite efectos efímeros (`SharedFlow` `Effect`) para toasts/navegación.
3. **SRP (Single Responsibility Principle):** Descompusimos archivos dios reales:
   - `OllamaApiClient.cs`: **498 L → 38 L** (+ 4 clases enfocadas).
   - `ReportsScreen.kt`: **411 L → 135 L** (+ 7 componentes).
   - `ReportService.cs`: **240 L → 90 L** (+ `FarmReportCalculator` + `FarmInsightBuilder` + `FarmAlertEvaluator`).
   - `TasksScreen.kt` y `CicloFormScreen.kt`: divididos en cards, barras de filtro y diálogos cohesivos.
4. **DRY + Template Method (`RemoteHttpExecutor`):** Un único flujo de ejecución HTTP con auth y manejo de errores, evitando que un fallo 400/401 se oculte o se reintente en URLs equivocadas.
5. **Facade (`OllamaApiClient`):** Oculta la complejidad de elegir entre proveedor cloud OpenAI-compatible y Ollama local.
6. **Reactive Event Bus ligero (`SessionManager` versions):** En vez de acoplar `ChatViewModel` con `ReportsViewModel`, se incrementan contadores monotónicos (`aiMutationVersion`, `farmDataVersion`) observados con `combine` + `collectLatest`.
7. **Soft Delete (`IsActive = false`):** Nunca se destruyen filas históricas en MySQL (`DELETE` hace baja lógica), preservando trazabilidad e integridad referencial.
8. **Backward Compatibility (Degradación Elegante):** Los nuevos campos de `FarmReportDto` (`alerts`, `waterQualityHistory`, `growthHistory`) tienen listas vacías por defecto y `AquacultureThresholds.resolveAlerts` calcula alertas locales si un backend viejo no las envía.

---

## 4. Decisiones de Arquitectura y Trade-offs (Lo que Preguntan los Ingenieros)

### Decisión 1: ¿Por qué MCP + SQL y NO Vectorización (RAG) de la Base de Datos?
- **Argumento:** Los datos de PisciData son **estructurados, numéricos y mutan en tiempo real** (cantidad de peces, kg de alimento, oxígeno, FCR). Las bases vectoriales buscan por *similitud semántica aproximada* (cosine similarity): no saben sumar, no garantizan consistencia transaccional y obligan a re-indexar en cada `INSERT/UPDATE`.
- **Dónde sí aplicaría RAG:** Como evolución futura para indexar **documentos no estructurados** (manuales FAO de piscicultura, guías veterinarias en PDF).

### Decisión 2: ¿Por qué implementar `McpToolRouter` + cambio a modelo 30,000 TPM?
- **Problema real medido en producción:** Enviar 48–51 esquemas de herramientas JSON en cada turno consumía ~3,500–4,500 tokens por petición. En `openai/gpt-oss-20b` (8,000 TPM gratis en Groq), 2 mensajes seguidos disparaban `HTTP 429`.
- **Solución ingenieril:**
  1. Filtrado por intención sobre los **últimos 4 mensajes (usuario + asistente)** para no perder herramientas en respuestas cortas (*"estanque 1"*).
  2. Normalización de `snake_case` (bug real del SDK C# MCP que convertía `CreateWaterQuality` → `create_water_quality`).
  3. Modelo primario `meta-llama/llama-4-scout-17b-16e-instruct` (**30,000 TPM**) + rotación de fallback + retry automático `<= 8s`.
- **Resultado:** ~70% menos tokens por turno y mayor precisión del LLM (menos herramientas irrelevantes compitiendo en atención).

### Decisión 3: ¿Por qué la IA NO tiene herramientas `DELETE`?
- **Principio de Mínimo Privilegio (Least Privilege):** Un error de interpretación en lenguaje natural o dictado por voz jamás debe poder borrar un estanque o ciclo productivo. La IA consulta y registra; todo borrado es explícito en UI con `ConfirmDeleteDialog`.

### Decisión 4: ¿Por qué eliminar `ngrok` y usar Modo Híbrido (`adb reverse` + Railway)?
- `ngrok` gratis generaba URLs efímeras que cambiaban en cada reinicio, páginas intersticiales de advertencia que rompían peticiones JSON y caídas de túnel.
- Con **Railway 24/7** el sistema funciona desde cualquier celular con datos móviles en campo, y en laboratorio/desarrollo `adb reverse tcp:5007 tcp:5007` conecta al backend local sin internet ni túneles externos.

### Decisión 5: ¿Por qué Compose `Canvas` nativo para gráficas en vez de librerías externas?
- Porque el proyecto es **Kotlin Multiplatform (KMP)** (`commonMain`). Librerías clásicas como `MPAndroidChart` son solo Android/View-based y romperían la portabilidad a iOS/Desktop. `MobileLineChart` en Compose `Canvas` pesa 0 KB de dependencias extra, compila en todas las plataformas y nos dio control exacto de la franja verde de rango óptimo.

### Decisión 6: ¿Por qué `CREATE TABLE IF NOT EXISTS` en `DatabaseInitializer` + `partial DbContext`?
- El proyecto base usa *Database-First* (scaffold de MySQL existente con `piscidatadb_seed.sql`), no EF Code-First Migrations. Ejecutar `CREATE TABLE IF NOT EXISTS healthtreatments` al arranque garantiza despliegue **zero-downtime e idempotente** en Railway y en las PCs de los compañeros sin tocar tablas existentes.

---

## 5. Banco de 15 Preguntas Difíciles del Tribunal (y cómo responderlas)

1. **¿Cómo garantizan que un usuario no vea ni modifique datos de otra piscigranja (multi-tenancy / IDOR)?**
   - *Respuesta:* Ningún endpoint confía en un `userId` enviado por el cliente. Todos los controladores extraen el `userId` del claim JWT firmado (`ClaimTypes.NameIdentifier`) y filtran por `OwnerUserId == userId` (o `Pond.Farm.OwnerUserId == userId`) en cada query y mutación. Incluso las herramientas MCP propagan ese mismo JWT.
2. **¿Qué pasa si la IA alucina una ración de alimento o inventa datos?**
   - *Respuesta:* Dos capas de defensa: (1) el prompt prohíbe calcular raciones y obliga a llamar `GetFeedingRecommendation(cycleId)` (que calcula el backend con tablas `feedingbyage`/`feedingbyweight` de MySQL), y (2) las validaciones de rango/integridad viven en los servicios .NET, no en el LLM.
3. **¿Por qué `PisciDataMCP` corre por `stdio` dentro del mismo contenedor que el Backend en Railway?**
   - *Respuesta:* Reduce latencia de red a microsegundos (IPC local `stdio` + loopback `127.0.0.1`), elimina la necesidad de exponer otro puerto público o gestionar autenticación servicio-a-servicio extra, y mantiene el servidor MCP 100% desacoplado del protocolo HTTP si mañana se quisiera conectar a Claude Desktop u otro cliente MCP.
4. **¿Qué ocurre si falla el proveedor de IA (Groq caído o sin cuota)? ¿Se cae la app?**
   - *Respuesta:* No. La app es 100% operativa sin IA (todos los 13 módulos tienen CRUD nativo en UI). En el chat, `OpenAiCloudTransport` rota automáticamente entre 4 modelos y hace retry corto; si todo falla, devuelve error limpio sin corromper ni guardar mensajes vacíos en MySQL.
5. **¿Cómo evitan fugas de memoria o recargas infinitas con el auto-refresco?**
   - *Respuesta:* Usamos dos señales separadas en `SessionManager`: `aiMutationVersion` (solo la emite `ChatViewModel`) y `farmDataVersion` (solo la emiten mutaciones CRUD). `DatabaseViewModel` observa `aiMutationVersion` pero NO su propia `farmDataVersion` en el `init`, evitando bucles circulares. Además `collectLatest` cancela recargas obsoletas si el usuario cambia rápido de granja.
6. **¿Qué pasa si el celular pierde conexión a mitad de un formulario?**
   - *Respuesta:* `RemoteHttpExecutor` captura excepciones de red, intenta las URLs configuradas (local → nube) y propaga `Result.failure` con mensaje claro; los ViewModels nunca simulan éxito falso (`Result.success(Unit)` fue eliminado) y preservan el estado del formulario para reintentar.
7. **¿Por qué guardaron contraseñas con BCrypt y no SHA-256?**
   - *Respuesta:* SHA-256 es rápido y vulnerable a fuerza bruta con GPU. BCrypt incluye *salt* automático por usuario y factor de costo adaptable (lento a propósito), protegiendo contra ataques de diccionario y tablas arcoíris.
8. **¿Cuál es la complejidad temporal de `GetFarmReportAsync` y cómo escalaría con 100,000 registros?**
   - *Respuesta:* Hoy ejecuta queries filtradas por `activeCycleIds` con `AsNoTracking()` (sin overhead de change tracker) y limita historiales con `.Take(12)` en SQL. Para escalar a cientos de miles de filas, el siguiente paso sería agregar índices compuestos `(ProductionCycleId, MeasurementDate DESC)` y proyectar agregados (`SUM/COUNT`) directamente en SQL en lugar de materializar colecciones completas en memoria.
9. **¿Cómo manejan zonas horarias si el servidor en Railway corre en UTC?**
   - *Respuesta:* Railway corre en UTC, mientras los piscicultores están en Bolivia (`UTC-4`). Tanto el backend (`AiSystemPromptBuilder`, `HealthTreatmentService`, `HealthTreatmentTools`) como el frontend (`DateTimeUtil` en KMP) normalizan explícitamente a `UTC-4` para evitar desfases de fecha después de las 20:00 hora local.
10. **¿Qué hace que su arquitectura móvil sea mantenible frente a cambios futuros?**
    - *Respuesta:* Separación estricta por feature (`auth`, `chat`, `database`, `farm`, `profile`, `reports`, `tasks`), archivos cortos SRP (~60–150 líneas), inyección por constructor con Koin, `PisciColors` centralizado y 0 force-unwraps (`!!`).
11. **¿Por qué `McpToolRouter` usa palabras clave en vez de otro LLM clasificador?**
    - *Respuesta:* Un LLM clasificador duplicaría la latencia y gastaría tokens extra antes de responder. El router determinístico por palabras clave ejecuta en **< 1 ms, cuesta 0 tokens**, analiza los últimos 4 mensajes para preservar contexto y tiene fallback seguro a todas las herramientas si nada coincide.
12. **¿Cómo protegieron las operaciones de usuarios/roles (`HU-03`, `HU-05`)?**
    - *Respuesta:* `UserAccessService` solo permite listar, cambiar rol o desactivar usuarios cuyo `UserId == ownerUserId` (pertenecientes al equipo del propietario autenticado). Además `UsersController.Login` valida `IsActive` antes de emitir cualquier JWT.
13. **¿Cuál es una limitación conocida de la recuperación de contraseña (`HU-04`) hoy?**
    - *Respuesta (honestidad técnica de ingeniero):* Hoy verifica teléfono + nombre registrado para no depender de un proveedor pago de SMS/SMTP en entorno universitario; en producción comercial se reemplazaría la verificación por un código OTP de 6 dígitos con expiración (TTL 5 min) vía Twilio/WhatsApp Business o correo SMTP.
14. **¿Cómo manejan el despliegue continuo sin subir archivos basura a Railway?**
    - *Respuesta:* Configuramos `.dockerignore` (build multi-stage .NET 10 SDK → ASP.NET runtime) y `.railwayignore` para excluir `PisciDataFrontend`, PDFs y dumps, logrando builds limpios con subida de ~200 KB en ~2 segundos.
15. **¿Qué deuda técnica real queda si esto pasara a producción comercial?**
    - *Respuesta:* (1) Pruebas unitarias/integración automatizadas con xUnit + Testcontainers para los cálculos de `FarmReportCalculator` y `FarmAlertEvaluator`, (2) Refresh tokens + revocación de JWT, (3) OTP real por SMS/email para `HU-04`, y (4) sincronización offline-first con SQLDelight/Room para zonas rurales sin cobertura celular.

---

## 6. Guion de Demo en Vivo (5 Minutos — Cero Improvisación)

1. **Login + Recuperación (`0:30`):** Mostrar Login, señalar *"¿Olvidaste tu contraseña?"* (`HU-04`), iniciar sesión y mostrar la velocidad directa contra Railway 24/7 sin `ngrok`.
2. **Perfil Administrativo (`0:45`):** Mostrar **Piscigranja activa** (botón editar `HU-07`), **Catálogo de especies** (`HU-16..18`), **Equipo, roles y accesos** (`HU-03`, `HU-05`) y el selector **Híbrido / Solo Local USB**.
3. **Magia IA + Auto-refresco (`1:30`):** Ir al **Chat IA** y dictar:
   - *"Registra calidad de agua en el primer estanque: oxígeno 3.2, pH 5.8 y temperatura 19"*
   - Luego: *"Registra un problema sanitario en el primer estanque: hongos en branquias, síntomas manchas blancas, tratamiento baño de sal, medicamento sal marina, dosis 2 g/L por 3 días, severidad alta"*
4. **Reportes + Alertas + Gráficas en vivo (`1:15`):** Cambiar a **Reportes** (se actualiza solo):
   - Mostrar las **Alertas Inteligentes** recién disparadas (Oxígeno crítico rojo, pH y Temp ámbar).
   - Alternar **O₂ · pH · Temp** y el **filtro por estanque** en la gráfica de agua y en la **Curva de crecimiento**.
5. **Granja: Estanques + Salud (`1:00`):** Ir a **Granja**:
   - En **Estanques**, abrir **"Ver historial"** (`HU-15`).
   - Deslizar a la pestaña **Salud** (`HU-55..59`), mostrar el evento recién creado por la IA, editar su estado a `Resuelto` y cerrar mostrando los filtros.
