# Tasks.md — Implementación del módulo de Mortalidad (Backend)

## Objetivo

Implementar completamente la funcionalidad de **Mortalidad** en el backend de PisciData, permitiendo consultar los ciclos productivos, obtener los registros de mortalidad asociados a un ciclo seleccionado, consultar resúmenes de pérdidas y registrar nuevos eventos de mortalidad.

Toda la información debe provenir de la base de datos real, respetando las relaciones, reglas de negocio, validaciones, autenticación y arquitectura actual del proyecto.

## Restricciones obligatorias

- Trabajar exclusivamente en el proyecto Backend.
- No modificar archivos del frontend.
- Revisar el código existente antes de implementar.
- Revisar la base de datos real, incluyendo tablas, columnas, relaciones, claves foráneas, restricciones y tipos de datos.
- No inventar campos, tablas, relaciones, endpoints ni reglas de negocio.
- No utilizar datos hardcodeados.
- Mantener la arquitectura, convenciones, tecnologías y estructura existentes.
- No romper ni modificar innecesariamente funcionalidades existentes.
- Implementar directamente la funcionalidad, no limitarse a proponer cambios.

---

## 1. Análisis previo

Antes de comenzar la implementación:

1. Revisar la estructura del backend.
2. Identificar la arquitectura y las capas existentes:
   - Controllers.
   - Services o casos de uso.
   - Repositories.
   - Entities y modelos.
   - DTOs.
   - Validaciones.
   - Autenticación y autorización.
3. Revisar los módulos existentes relacionados con:
   - Ciclos productivos.
   - Estanques.
   - Mortalidad.
   - Cosecha.
   - Biométricas.
   - Calidad del agua.
   - Inventario.
4. Revisar la base de datos y localizar la tabla correspondiente a mortalidad.
5. Identificar los campos reales de dicha tabla.
6. Revisar las relaciones entre mortalidad, ciclo productivo, estanque, granja y usuario.
7. Verificar cómo se calcula actualmente la cantidad de peces disponibles de un ciclo productivo.
8. Revisar si existe alguna lógica relacionada con porcentajes de mortalidad, acumulados, causas o alertas.

La implementación debe ajustarse al modelo real del sistema.

---

## 2. Consulta de ciclos productivos disponibles

Implementar o adaptar el endpoint necesario para obtener los ciclos productivos disponibles para consultar y registrar mortalidad.

La respuesta debe contener la información real necesaria para identificar cada ciclo, incluyendo, cuando esté disponible:

- Identificador del ciclo productivo.
- Nombre o código del estanque.
- Especie.
- Fecha de inicio.
- Estado del ciclo.
- Cantidad inicial de peces.
- Cantidad actual de peces disponibles.
- Peso promedio actual.
- Edad actual del ciclo.

Determinar, de acuerdo con las reglas del proyecto, qué ciclos permiten registrar mortalidad.

No asumir que los ciclos finalizados o inactivos deben permitir nuevos registros.

La consulta debe respetar la granja a la que pertenece el usuario autenticado.

---

## 3. Consulta de mortalidad por ciclo productivo

Implementar un endpoint que permita consultar todos los registros de mortalidad correspondientes al ciclo productivo seleccionado.

La información debe provenir de la base de datos y respetar las relaciones reales.

Cada registro debe incluir los campos existentes que sean necesarios para la visualización, por ejemplo, si están definidos:

- Identificador del registro.
- Identificador del ciclo productivo.
- Fecha del evento.
- Cantidad de peces muertos.
- Causa de mortalidad.
- Observaciones.
- Peso promedio, si corresponde.
- Otros campos existentes.

No crear campos adicionales si no están definidos en el modelo real.

La consulta debe devolver exclusivamente los registros relacionados con el ciclo solicitado.

---

## 4. Resumen de mortalidad

Implementar la lógica necesaria para obtener un resumen de mortalidad correspondiente al ciclo seleccionado.

Cuando los datos permitan calcularlos, incluir:

- Total acumulado de peces muertos.
- Cantidad de eventos de mortalidad registrados.
- Fecha del último registro.
- Cantidad de peces restantes.
- Porcentaje acumulado de mortalidad.
- Información del evento más reciente.
- Otros indicadores relevantes disponibles.

### Reglas de cálculo

Verificar las reglas de negocio actuales antes de realizar cálculos.

El porcentaje de mortalidad debe calcularse utilizando la cantidad inicial de peces y el total acumulado de peces muertos, si esa es la definición utilizada por el proyecto.

Evitar:

- Divisiones entre cero.
- Resultados negativos o inconsistentes.
- Duplicación de registros.
- Descuentos duplicados en la cantidad de peces.
- Cálculos que contradigan el módulo de ciclos productivos.

La cantidad actual de peces debe mantener consistencia con las cosechas y mortalidades registradas.

Si ya existe un servicio que calcula peces restantes, reutilizarlo.

---

## 5. Registro de nuevos eventos de mortalidad

Implementar el endpoint y la lógica de negocio necesarios para registrar nuevos eventos de mortalidad.

El backend debe recibir los datos enviados por el frontend, validarlos y persistirlos correctamente.

El formulario debe utilizar los campos reales de la base de datos.

### Validaciones

Validar según las reglas reales del sistema:

- Que el ciclo productivo exista.
- Que el ciclo pertenezca a una granja del usuario autenticado.
- Que el ciclo permita registrar mortalidad.
- Que la fecha del evento sea válida.
- Que los campos obligatorios estén presentes.
- Que la cantidad de peces muertos sea válida y mayor que cero, si así lo exige el modelo.
- Que la cantidad registrada no supere la cantidad de peces disponibles, cuando esta sea una regla de negocio aplicable.
- Que las observaciones y demás campos respeten las restricciones de longitud y formato.
- Que no se generen inconsistencias con las cosechas y registros de mortalidad existentes.

No aceptar registros de mortalidad en ciclos pertenecientes a otros usuarios.

---

## 6. Persistencia y consistencia de datos

Garantizar que los registros se guarden correctamente en la base de datos.

Después de registrar un evento:

- El registro debe persistirse.
- Debe estar asociado al ciclo productivo correcto.
- Debe poder recuperarse en las consultas del historial.
- Debe actualizarse el resumen de mortalidad.
- Debe actualizarse correctamente la cantidad de peces disponibles según las reglas actuales.
- No se deben duplicar registros.
- Utilizar transacciones cuando existan varias operaciones relacionadas que deban completarse de manera consistente.

No modificar directamente la cantidad inicial de peces del ciclo para registrar mortalidad, salvo que el modelo existente establezca expresamente esa lógica.

Preferir mantener la trazabilidad mediante registros históricos y utilizar los cálculos existentes.

---

## 7. Seguridad y autorización

Aplicar el sistema de autenticación y autorización existente.

- Obtener el usuario autenticado mediante los mecanismos actuales.
- Verificar que el ciclo pertenezca a una granja propiedad del usuario.
- Impedir la consulta de registros de otros usuarios.
- Impedir el registro de mortalidad en ciclos ajenos.
- Proteger todos los endpoints involucrados.
- Validar la autorización desde el backend, sin confiar en el frontend.

No confiar únicamente en el identificador del ciclo enviado en la solicitud.

---

## 8. Endpoints y DTOs

Crear o adaptar los endpoints necesarios siguiendo las convenciones existentes.

Implementar la funcionalidad para:

1. Consultar ciclos productivos disponibles para mortalidad.
2. Consultar el historial de mortalidad de un ciclo productivo.
3. Consultar el resumen de mortalidad del ciclo, si corresponde.
4. Registrar un nuevo evento de mortalidad.

Crear o modificar DTOs únicamente cuando sea necesario.

Los contratos deben coincidir con las entidades y campos reales de la base de datos.

Documentar:

- Método HTTP.
- Ruta.
- Parámetros.
- DTO de entrada.
- DTO de salida.
- Validaciones.
- Respuestas de éxito.
- Errores posibles.

---

## 9. Manejo de errores

Implementar respuestas claras y consistentes con el backend actual.

Considerar:

- Ciclo productivo inexistente.
- Ciclo no autorizado.
- Ciclo que no permite nuevos registros.
- Cantidad de peces muertos inválida.
- Cantidad superior a los peces disponibles.
- Datos incompletos.
- Errores de persistencia.
- Errores inesperados.

No exponer información sensible, SQL ni detalles internos de las excepciones.

---

## 10. Pruebas

Crear o actualizar pruebas siguiendo la estructura del proyecto.

Verificar al menos:

- Consulta de ciclos disponibles.
- Consulta de registros de mortalidad por ciclo.
- Consulta de un ciclo inexistente.
- Consulta de ciclos de otra granja.
- Registro exitoso de mortalidad.
- Registro con campos inválidos.
- Registro con cantidad superior a los peces disponibles, si aplica.
- Registro en ciclos que no permiten mortalidad.
- Persistencia correcta.
- Actualización de totales y peces restantes.
- Autenticación y autorización.

---

## 11. Criterios de finalización

La implementación estará terminada cuando:

- Se puedan consultar ciclos disponibles.
- Se pueda consultar el historial de mortalidad por ciclo.
- Se pueda consultar un resumen de mortalidad.
- Se puedan registrar eventos nuevos.
- Los datos se guarden correctamente.
- Las cantidades sean consistentes con el ciclo productivo.
- Los cálculos no dupliquen descuentos de cosecha o mortalidad.
- Se respeten las relaciones de la base de datos.
- Se respeten la autenticación y autorización.
- Los endpoints funcionen correctamente.
- No se modifique el frontend.
- No se rompan funcionalidades existentes.

## Entrega final

Al finalizar, proporcionar un resumen indicando:

- Archivos modificados y creados.
- Endpoints implementados.
- DTOs utilizados.
- Tablas y relaciones utilizadas.
- Validaciones implementadas.
- Reglas de negocio aplicadas.
- Pruebas realizadas y resultados.
- Limitaciones encontradas.

Implementar la funcionalidad directamente en el backend.