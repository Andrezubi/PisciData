# Tasks.md — Implementación del módulo de Mortalidad (Frontend)

## Objetivo

Implementar el sector de **Mortalidad** en el frontend de PisciData, permitiendo seleccionar un ciclo productivo, consultar su historial de mortalidad, visualizar estadísticas y registrar nuevos eventos mediante un formulario conectado correctamente al backend.

El módulo debe permitir llevar un control claro de los peces perdidos durante el ciclo productivo, visualizar la evolución de la mortalidad y registrar los datos de manera confiable.

## Restricciones obligatorias

- Trabajar exclusivamente en el proyecto Frontend.
- No modificar ningún archivo del backend.
- Revisar el backend para conocer los endpoints, DTOs, validaciones y reglas de negocio existentes.
- Revisar la base de datos para identificar las tablas, campos, relaciones y restricciones reales de mortalidad.
- No inventar endpoints, campos, datos ni reglas de negocio.
- No utilizar información hardcodeada.
- Toda la información debe obtenerse y guardarse a través del backend.
- Mantener la arquitectura, tecnologías, librerías y convenciones actuales.
- No romper funcionalidades existentes.
- Implementar directamente la funcionalidad.

---

## 1. Análisis previo

Antes de realizar modificaciones:

1. Revisar la estructura del frontend.
2. Identificar el módulo de base de datos y su navegación.
3. Revisar los módulos existentes de:
   - Ciclos productivos.
   - Cosecha.
   - Estanques.
   - Inventario.
   - Calidad del agua.
4. Revisar el backend para identificar los endpoints de mortalidad.
5. Analizar los DTOs de entrada y salida.
6. Revisar la base de datos y localizar la tabla de mortalidad.
7. Identificar los campos y relaciones reales.
8. Revisar cómo se manejan las solicitudes HTTP, autenticación, formularios, modales y estados de la interfaz.

Implementar la funcionalidad utilizando los mecanismos existentes del proyecto.

Si algún recurso necesario no existe en el backend, documentar la limitación sin modificar el backend ni inventar endpoints.

---

## 2. Crear el sector de Mortalidad

Agregar una nueva sección denominada **Mortalidad** dentro del módulo de base de datos de PisciData.

La pantalla debe integrarse visualmente con los sectores existentes.

Debe permitir:

1. Seleccionar el ciclo productivo.
2. Consultar los datos del ciclo seleccionado.
3. Visualizar el resumen de mortalidad.
4. Consultar el historial de registros.
5. Registrar nuevos eventos de mortalidad.

La interfaz debe ser clara, organizada y fácil de utilizar.

---

## 3. Selección del ciclo productivo

Al ingresar a Mortalidad, cargar los ciclos disponibles desde el backend.

Permitir que el usuario seleccione el ciclo sobre el que desea consultar o registrar mortalidad.

Mostrar información que permita identificarlo, como:

- Estanque.
- Especie.
- Fecha de inicio.
- Estado del ciclo.
- Cantidad de peces disponibles.
- Otros datos relevantes que proporcione el backend.

Implementar el selector utilizando componentes consistentes con el diseño actual de PisciData.

### Comportamiento

- Obtener ciclos reales desde el backend.
- Mostrar carga mientras se realiza la consulta.
- Mostrar un estado vacío cuando no existan ciclos disponibles.
- Mostrar errores de consulta.
- Permitir cambiar el ciclo seleccionado.
- Actualizar toda la pantalla al cambiar de ciclo.
- No mezclar registros de diferentes ciclos.
- No permitir registrar mortalidad sin seleccionar un ciclo.

---

## 4. Información del ciclo seleccionado

Una vez seleccionado el ciclo productivo, mostrar un resumen con sus datos.

Mostrar, si el backend los proporciona:

- Nombre o código del estanque.
- Especie.
- Fecha de inicio.
- Estado del ciclo.
- Cantidad inicial de peces.
- Cantidad actual de peces.
- Peso promedio.
- Edad del ciclo.
- Otros datos útiles para contextualizar los registros de mortalidad.

Mantener la información compacta, organizada y fácil de interpretar.

---

## 5. Indicadores y resumen de mortalidad

Mostrar tarjetas o indicadores resumen de la mortalidad del ciclo seleccionado.

Utilizar exclusivamente información proporcionada por el backend.

Cuando estén disponibles, mostrar:

- Total acumulado de peces muertos.
- Número de eventos de mortalidad.
- Porcentaje de mortalidad acumulada.
- Fecha del último evento.
- Cantidad actual de peces disponibles.
- Información del último registro.
- Otros indicadores existentes.

### Consideraciones

- Utilizar los cálculos del backend cuando estén disponibles.
- No realizar cálculos que contradigan las reglas del backend.
- No descontar mortalidad dos veces.
- No modificar cantidades del ciclo directamente desde el frontend.
- Mostrar los indicadores con etiquetas y unidades claras.

El porcentaje de mortalidad debe mostrarse de manera comprensible y no debe generar errores cuando no existan registros.

---

## 6. Historial de mortalidad

Implementar una sección que permita visualizar todos los registros de mortalidad del ciclo seleccionado.

Utilizar una lista, tarjetas o tabla según el diseño actual y las características del dispositivo.

Mostrar los campos reales disponibles, por ejemplo:

- Fecha del evento.
- Cantidad de peces muertos.
- Causa, si existe.
- Observaciones.
- Peso, si existe.
- Otros datos registrados.

### Comportamiento

- Consultar los registros reales del backend.
- Mostrar exclusivamente los registros del ciclo seleccionado.
- Actualizar la lista cuando se cambie de ciclo.
- Ordenar los registros según el criterio definido por el backend.
- Mostrar un estado vacío cuando no existan registros.
- Mostrar un indicador de carga.
- Manejar errores.
- Utilizar paginación si el backend la soporta y resulta necesaria.

La información debe ser fácil de consultar, especialmente en dispositivos móviles.

---

## 7. Formulario para registrar mortalidad

Implementar un formulario funcional para registrar un nuevo evento de mortalidad.

El formulario debe utilizar los campos reales de la tabla de mortalidad y el DTO que recibe el backend.

### Campos

Revisar la base de datos y determinar exactamente qué campos deben registrarse.

Incluir todos los campos obligatorios y los campos opcionales relevantes.

Dependiendo de la estructura real, podrían existir campos como:

- Fecha de mortalidad.
- Cantidad de peces muertos.
- Causa.
- Observaciones.
- Otros campos definidos en el modelo.

No asumir que todos estos campos existen.

### Reglas del formulario

- Asociar automáticamente el registro al ciclo productivo seleccionado.
- No pedir información que ya se conoce del ciclo y que el backend obtiene mediante su identificador.
- Respetar tipos de datos y restricciones.
- Validar los campos obligatorios.
- Validar las cantidades.
- Validar las fechas.
- Mostrar mensajes claros de validación.
- Permitir cancelar.
- Permitir guardar.
- Evitar múltiples envíos accidentales.

El formulario debe ser intuitivo, visualmente consistente y responsive.

---

## 8. Envío al backend y registro

Conectar el formulario con el endpoint real de registro de mortalidad.

Al guardar:

1. Validar los campos.
2. Preparar el DTO correcto.
3. Asociar el identificador del ciclo seleccionado.
4. Enviar los datos con los nombres y tipos esperados.
5. Utilizar la autenticación actual.
6. Mostrar un estado de envío.
7. Evitar envíos duplicados.
8. Procesar correctamente la respuesta del backend.
9. Confirmar el registro únicamente cuando la operación sea exitosa.
10. Mostrar errores de validación o persistencia de manera clara.

No simular registros exitosos.

---

## 9. Actualización después de registrar

Cuando el backend confirme el registro:

- Cerrar el formulario o modal.
- Actualizar el historial de mortalidad.
- Actualizar el total acumulado.
- Actualizar el número de eventos.
- Actualizar el porcentaje de mortalidad, si está disponible.
- Actualizar la cantidad de peces restantes, si el backend proporciona el dato.
- Mantener seleccionado el ciclo actual.
- Evitar que el registro aparezca duplicado.
- Refrescar la información sin tener que abandonar la pantalla.

Utilizar la estrategia de actualización de datos que ya esté implementada en el frontend.

---

## 10. Validaciones y manejo de errores

Implementar validaciones basadas en las reglas reales del backend.

Considerar:

- Ciclo productivo seleccionado.
- Campos obligatorios.
- Cantidad de peces muertos válida.
- Cantidad no superior a los peces disponibles, si corresponde.
- Fecha válida.
- Formatos permitidos.
- Restricciones de texto.
- Errores de autenticación.
- Errores de conexión.
- Errores de validación del backend.
- Errores inesperados.

Cuando el backend rechace un registro, mostrar el motivo y permitir corregirlo.

No ocultar los errores ni mostrar mensajes de éxito falsos.

---

## 11. Estados de interfaz

Implementar correctamente los estados de la pantalla.

### Carga

Mostrar indicadores mientras se cargan:

- Ciclos productivos.
- Información del ciclo.
- Historial de mortalidad.
- Resumen.
- Registro de un evento.

### Estado vacío

Mostrar mensajes claros cuando:

- No existan ciclos disponibles.
- El ciclo no tenga mortalidad registrada.
- No haya información disponible para determinados indicadores.

El usuario debe comprender qué significa el estado vacío.

### Error

Mostrar mensajes apropiados cuando:

- Falle la consulta de ciclos.
- Falle la consulta del historial.
- Falle el resumen.
- Falle el registro.
- Exista un error de conexión o validación.

### Éxito

Confirmar claramente cuando un registro se haya guardado correctamente.

---

## 12. Diseño visual y responsive

Mantener la identidad visual de PisciData.

La pantalla debe adaptarse correctamente a:

- Celulares pequeños.
- Celulares estándar.
- Celulares grandes.
- Tablets.
- Escritorio, si está soportado.

Evitar:

- Desbordamientos horizontales.
- Tablas ilegibles en móviles.
- Tarjetas excesivamente grandes.
- Formularios cortados.
- Botones difíciles de presionar.
- Modales que no puedan desplazarse.
- Campos tapados por el teclado.
- Espacios innecesarios.

Priorizar una organización visual clara mediante tarjetas resumen, historial ordenado y un formulario cómodo.

---

## 13. Integración con PisciData

- Integrar el sector con la navegación actual.
- Mantener consistencia con los demás módulos de base de datos.
- Reutilizar componentes existentes.
- Reutilizar el sistema de autenticación y conexión al backend.
- Mantener los estilos y la identidad visual.
- No modificar módulos que no sean necesarios para la integración.
- No duplicar código o componentes existentes.

---

## 14. Criterios de finalización

La implementación se considerará terminada cuando:

- El sector Mortalidad esté integrado en la aplicación.
- Se carguen ciclos productivos reales.
- Se pueda seleccionar un ciclo.
- Se muestre correctamente la información del ciclo.
- Se visualice el historial de mortalidad.
- Se muestren los indicadores correspondientes.
- Se pueda registrar un evento de mortalidad.
- El formulario utilice los campos reales de la base de datos.
- Los datos se envíen correctamente al backend.
- El registro se guarde realmente.
- La pantalla se actualice después del registro.
- Los errores y estados vacíos estén correctamente manejados.
- La interfaz sea responsive.
- No se haya modificado ningún archivo del backend.
- No se utilicen datos ficticios ni hardcodeados.

## Entrega final

Al finalizar, proporcionar un resumen indicando:

- Archivos modificados y creados.
- Componentes implementados.
- Endpoints utilizados.
- DTOs utilizados.
- Campos del formulario.
- Funcionalidades completadas.
- Pruebas realizadas.
- Problemas encontrados o recursos faltantes del backend.

Implementar directamente la funcionalidad en el frontend.