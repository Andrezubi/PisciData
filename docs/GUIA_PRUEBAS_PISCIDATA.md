# Guía de Pruebas Integrales — PisciData (100% HUs)

Esta guía permite verificar de punta a punta **todas las funcionalidades implementadas** en la app móvil (`androidApp-debug.apk`), el backend en Railway (`https://piscidatabackend-production.up.railway.app`) y el servidor MCP (51 herramientas IA).

---

## 1. Pruebas de Acceso, Recuperación y Seguridad (`HU-01` a `HU-05`)

| ID | Caso de Prueba | Pasos | Resultado Esperado |
|---|---|---|---|
| **T-01** | Registro de usuario + Piscigranja (`HU-01`, `HU-06`, `HU-08`) | 1. En Login, tocar **"¿No tienes cuenta? Regístrate"**. 2. Completar datos y crear cuenta. 3. En Paso 2, ingresar nombre de piscigranja, fijar GPS/mapa y finalizar. | Autentica JWT automáticamente antes de `POST /api/farms`, crea la granja y entra a la app sin error 401. |
| **T-02** | Recuperación de contraseña (`HU-04`) | 1. En Login, tocar **"¿Olvidaste tu contraseña?"**. 2. Ingresar teléfono, nombre registrado y nueva contraseña (mín. 6 caracteres). 3. Iniciar sesión con la nueva clave. | `POST /api/UserAccess/recover-password` actualiza el hash BCrypt y permite el ingreso inmediato. |
| **T-03** | Gestión de equipo, roles y estado (`HU-03`, `HU-05`) | 1. Ir a **Perfil → Equipo, roles y accesos**. 2. Tocar **"+ Miembro"** y crear un `Operador`. 3. Tocar el chip de rol para rotar (`Operador → Técnico → Administrador`). 4. Tocar **"Activo"** para pasarlo a **"Inactivo"**. 5. Intentar iniciar sesión con ese usuario inactivo. | El rol y estado se persisten en MySQL. Un usuario `Inactivo` recibe rechazo en `/api/users/login`. |

---

## 2. Pruebas de Piscigranjas, Estanques y Especies (`HU-07`, `HU-10`..`HU-18`)

| ID | Caso de Prueba | Pasos | Resultado Esperado |
|---|---|---|---|
| **T-04** | Editar piscigranja (`HU-07`) | En **Perfil → Piscigranja activa**, tocar el ícono de lápiz, cambiar nombre o dirección y guardar. | `PUT /api/farms/{id}` actualiza la granja y sincroniza el selector superior en toda la app. |
| **T-05** | Catálogo y registro de especies (`HU-16`..`HU-18`) | En **Perfil → Catálogo de especies**, tocar **"+ Especie"**, registrar ej. *Pacú* (*Piaractus mesopotamicus*). | Aparece en el catálogo y queda disponible al instante en el formulario de **Nuevo Ciclo**. |
| **T-06** | CRUD Estanques + Historial (`HU-10`..`HU-15`) | 1. En **Granja → Estanques**, crear un estanque. 2. Editar sus dimensiones. 3. Tocar **"Ver historial (N)"**. 4. Probar eliminar con confirmación. | Se muestran todos los ciclos activos y finalizados del estanque; edición y borrado reflejan en MySQL. |

---

## 3. Pruebas Operativas en Granja (`HU-19`..`HU-71`)

| ID | Módulo | Pasos de Prueba | Resultado Esperado |
|---|---|---|---|
| **T-07** | **Ciclos** (`HU-19`..`24`) | Crear ciclo con fecha real (UTC-4), editar observaciones/datos, y finalizar un ciclo. | Validaciones numéricas activas; estado cambia a `Finalizado`. |
| **T-08** | **Inventario** (`HU-60`..`64`) | Crear Alimento y Suministro; editar stock dejando valor `<= mínimo`; eliminar un ítem. | Dispara alerta de stock mínimo en **Reportes**. |
| **T-09** | **Alimentación** (`HU-29`..`35`) | Registrar ración en pestaña **Alimento** y consultar recomendación en Chat IA. | Descuenta/registra consumo y actualiza FCR en Reportes. |
| **T-10** | **Calidad de Agua** (`HU-36`..`43`) | Registrar lectura crítica: `O₂ = 3.2 mg/L`, `pH = 5.8`, `Temp = 19 °C`. | Aparecen **3 alertas inteligentes** y un nuevo punto en la gráfica de agua. |
| **T-11** | **Biometría** (`HU-44`..`49`) | Registrar muestreo con nuevo peso promedio mayor al anterior. | Actualiza biomasa estimada y dibuja nuevo punto en **Curva de crecimiento**. |
| **T-12** | **Mortalidad y Cosecha** (`HU-50`..`54`, `66`..`71`) | Registrar bajas y una cosecha parcial/total. | Recalcula población viva, % mortalidad, supervivencia y producción. |
| **T-13** | **Salud y Tratamientos** (`HU-55`..`59`) | En **Granja → Salud**, tocar **"+ Registrar"**, ingresar problema, síntomas, tratamiento, medicamento, dosis y severidad `Alta`. Luego editar a `Resuelto` y probar filtro. | Persiste en tabla `healthtreatments` con filtros (*Todos · Activos · Resueltos*) y borrado con confirmación. |

---

## 4. Pruebas de Reportes, Alertas y Gráficas (`HU-41`..`43`, `HU-49`, `HU-54`, `HU-64`)

1. Abrir pestaña **Reportes** y deslizar hacia abajo (*pull-to-refresh*).
2. Verificar tarjeta **Biomasa Estimada**, **Alertas Inteligentes** (colapsadas a 2 con botón *"Ver todas"* si hay más), cuadrícula KPI 2×2 y **Diagnóstico operativo**.
3. En **Calidad del agua**, alternar pestañas **O₂ · pH · Temp** y chips de filtro por estanque (**Todos · P-01 · P-02**).
4. En **Curva de crecimiento**, alternar **Peso prom. (g) · Biomasa (kg)** y filtro por estanque.

---

## 5. Pruebas del Asistente IA + MCP (51 Herramientas)

Probar en un **chat nuevo** con lenguaje natural de piscicultor:
1. **Resumen:** `"Dame un resumen ejecutivo y KPIs de mi piscigranja"`
2. **Agua (lenguaje natural):** `"Registra calidad de agua en el primer estanque: oxígeno 3.2 mg/L, pH 5.8 y temperatura 19 grados"`
3. **Salud:** `"Registra un problema sanitario en el primer estanque: hongos en branquias, síntomas manchas blancas, tratamiento baño de sal, medicamento sal marina, dosis 2 g/L por 3 días, severidad alta"`
4. **Biometría:** `"Registra una biometría en el primer estanque: 30 peces, peso promedio 1080 gramos y longitud 36 cm"`
5. **Stock:** `"Resta 15 kg al alimento Purina Engorde"`
6. **Tareas:** `"Crea una tarea de prioridad alta para el primer estanque: Revisar aireador"`
7. **Auto-refresco:** sin tocar nada más, cambiar a **Granja**, **Tareas** o **Reportes** y confirmar que los datos creados por la IA ya aparecen actualizados.

---

## 6. Smoke Test Rápido de Backend (Swagger / curl)

- Swagger en producción: `https://piscidatabackend-production.up.railway.app/swagger`
- Endpoints clave a verificar con JWT:
  - `GET /api/reports/farm/{farmId}` → devuelve `alerts`, `waterQualityHistory`, `growthHistory`.
  - `GET /api/HealthTreatments/farm/{farmId}` → devuelve historial sanitario.
  - `GET /api/Species` y `GET /api/UserAccess/team` → catálogos y equipo.
