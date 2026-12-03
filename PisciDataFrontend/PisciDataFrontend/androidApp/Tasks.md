# Tasks.md — Implementación de Pull to Refresh en PisciData

## Objetivo

Implementar la funcionalidad de **actualización manual mediante deslizamiento hacia abajo (Pull to Refresh)** en PisciData.

El objetivo es permitir que el usuario actualice los datos de las pantallas deslizando el contenido hacia abajo, provocando que la aplicación vuelva a consultar la información al backend y muestre los registros más recientes.

La prioridad principal es implementar esta funcionalidad en la pantalla **Database**, incluyendo sus diferentes sectores y registros.

Si la arquitectura actual lo permite, extender el comportamiento al resto de las pantallas de la aplicación sin modificar su diseño ni sus funcionalidades existentes.

## 1. Restricciones obligatorias

- Agregar exclusivamente la funcionalidad de actualización mediante Pull to Refresh.
- No rediseñar ninguna pantalla.
- No cambiar colores, tipografías, tamaños, márgenes, espaciados ni componentes visuales existentes.
- No modificar la navegación.
- No modificar la lógica de negocio.
- No modificar el backend.
- No cambiar endpoints ni contratos de API.
- No eliminar ni reemplazar funcionalidades existentes.
- No modificar formularios ni su funcionamiento.
- No cambiar la estructura de la pantalla Database.
- No utilizar datos hardcodeados.
- No realizar consultas innecesarias o duplicadas.
- Mantener la arquitectura y las tecnologías actuales del proyecto.

La implementación debe ser mínima, localizada y compatible con el funcionamiento actual de PisciData.

---

## 2. Análisis previo

Antes de implementar:

1. Revisar la tecnología utilizada por el proyecto.
2. Identificar cómo se realizan actualmente las consultas al backend.
3. Revisar cómo se administran los estados de las pantallas.
4. Identificar los mecanismos actuales de carga y actualización de datos.
5. Revisar la pantalla Database y todos sus sectores.
6. Identificar cómo se actualizan actualmente los datos después de crear, modificar o eliminar registros.
7. Revisar si existe alguna funcionalidad de actualización manual o Pull to Refresh que pueda reutilizarse.

Implementar la solución siguiendo los patrones existentes.

No crear un sistema de actualización paralelo si el proyecto ya dispone de mecanismos que puedan reutilizarse.

---

## 3. Implementación prioritaria: pantalla Database

Implementar Pull to Refresh en la pantalla Database.

El usuario debe poder deslizar hacia abajo desde el contenido de la pantalla para actualizar la información.

La funcionalidad debe aplicarse a todos los sectores de Database que consulten información del backend.

Revisar los sectores existentes, incluyendo:

- Ciclos productivos.
- Estanques.
- Inventario.
- Calidad del agua.
- Cosecha.
- Mortalidad.

Si existen otros sectores dentro de Database, incluirlos también.

### Comportamiento esperado

Cuando el usuario deslice hacia abajo:

1. Detectar el gesto de actualización.
2. Mostrar el indicador de carga correspondiente.
3. Ejecutar nuevamente las consultas necesarias al backend.
4. Obtener los datos más recientes.
5. Actualizar los estados de la interfaz.
6. Mostrar la información actualizada.
7. Finalizar el indicador de carga.

El usuario debe permanecer en la misma pantalla y en el mismo sector.

No debe ser necesario salir de Database y volver a ingresar para visualizar los registros nuevos.

---

## 4. Actualización de datos después de registrar información

La funcionalidad debe permitir que el usuario visualice nuevos registros después de guardarlos.

Ejemplos:

- Registrar un nuevo ciclo productivo y actualizar la pantalla para visualizarlo.
- Registrar un nuevo estanque y actualizar su listado.
- Registrar un nuevo elemento de inventario y visualizarlo.
- Registrar una nueva medición de calidad del agua y consultar el nuevo registro.
- Registrar una cosecha y actualizar su historial.
- Registrar un evento de mortalidad y actualizar sus datos.

Al realizar Pull to Refresh, el sistema debe volver a consultar la información real del backend.

No utilizar datos almacenados previamente como si fueran información actualizada.

### Importante

La actualización manual debe complementar el mecanismo de actualización que ya existe después de guardar un formulario.

No reemplazar ni eliminar las actualizaciones automáticas que actualmente funcionan.

---

## 5. Actualización de información según el sector seleccionado

La actualización debe respetar el contexto de la pantalla.

Por ejemplo:

- Si el usuario está consultando las cosechas de un ciclo, actualizar las cosechas de ese ciclo.
- Si está consultando la mortalidad de un ciclo, actualizar los registros correspondientes.
- Si está consultando un estanque, actualizar la información de ese estanque.
- Si está consultando los ciclos productivos, actualizar el listado de ciclos.

Si un sector depende de un ciclo productivo seleccionado, conservar la selección actual durante la actualización.

No reiniciar innecesariamente los filtros, formularios, pestañas o selecciones del usuario.

No cambiar automáticamente de sector después de actualizar.

---

## 6. Indicador visual de actualización

Agregar el indicador de Pull to Refresh utilizando el componente o mecanismo compatible con la tecnología actual.

El indicador debe:

- Aparecer cuando el usuario inicia una actualización.
- Mostrar que los datos están siendo consultados.
- Desaparecer cuando finaliza la operación.
- Mantenerse visualmente discreto.
- Respetar el estilo original de PisciData.
- No modificar permanentemente la distribución de la pantalla.

No agregar botones adicionales ni cambiar la interfaz para incorporar esta funcionalidad.

---

## 7. Manejo de errores

Si ocurre un error durante la actualización:

- Mantener los últimos datos válidos disponibles.
- No vaciar la pantalla innecesariamente.
- Finalizar correctamente el estado de carga.
- Mostrar un mensaje de error utilizando el sistema de notificaciones existente.
- Permitir que el usuario vuelva a intentar actualizar.

Si una consulta falla, no presentar datos incompletos como si toda la actualización hubiera sido exitosa.

Manejar correctamente los errores de conexión, autenticación y respuestas del backend.

---

## 8. Evitar problemas de actualización

Implementar la funcionalidad evitando:

- Consultas duplicadas.
- Múltiples actualizaciones simultáneas innecesarias.
- Actualizaciones que se ejecuten al entrar a la pantalla sin que corresponda.
- Reinicios innecesarios de la interfaz.
- Pérdida de filtros o selecciones.
- Pérdida de información escrita en formularios.
- Parpadeos de la pantalla.
- Bloqueos de la interacción.
- Indicadores de carga que permanezcan activos indefinidamente.

Si el usuario inicia varias actualizaciones rápidamente, controlar las solicitudes para evitar operaciones simultáneas innecesarias.

Respetar el ciclo de vida de los componentes y cancelar o ignorar resultados de consultas cuando corresponda.

---

## 9. Extensión al resto de las pantallas

Después de completar y probar Database, evaluar si es posible incorporar Pull to Refresh en las demás pantallas que muestran información dinámica.

Por ejemplo:

- Dashboard.
- Perfil, si presenta información consultada del backend.
- Pantallas de tareas.
- Otras pantallas que muestren listados o registros.

Esta extensión es secundaria.

Si requiere modificar demasiados componentes o alterar el comportamiento actual, priorizar únicamente Database.

No implementar Pull to Refresh en pantallas donde no tenga sentido, como formularios de registro o pantallas estáticas.

---

## 10. Pruebas obligatorias

Realizar las siguientes pruebas:

### Database

- Entrar a Database.
- Seleccionar cada sector.
- Deslizar hacia abajo.
- Verificar que aparezca el indicador de actualización.
- Comprobar que se realicen nuevamente las consultas necesarias.
- Verificar que se muestren los datos más recientes.
- Comprobar que se conserve el sector seleccionado.

### Registros nuevos

- Registrar un nuevo ciclo productivo.
- Volver al listado correspondiente.
- Ejecutar Pull to Refresh.
- Verificar que aparezca el nuevo registro.

Repetir el procedimiento para los demás sectores que permitan crear registros.

### Errores

- Probar una actualización sin conexión.
- Probar una respuesta de error del backend.
- Verificar que los datos anteriores no desaparezcan innecesariamente.
- Comprobar que el indicador de carga finalice.
- Intentar actualizar nuevamente.

### Integridad de la interfaz

- Verificar que los formularios sigan funcionando.
- Comprobar que los filtros y selecciones se conserven.
- Verificar que la navegación no cambie.
- Comprobar que no existan modificaciones visuales no solicitadas.

---

## 11. Criterios de finalización

La tarea estará terminada cuando:

- Pull to Refresh funcione en Database.
- Se pueda actualizar cada sector que consulta datos.
- Las consultas vuelvan a obtener información del backend.
- Los nuevos registros aparezcan después de actualizar.
- Se conserve el sector y contexto seleccionado.
- Se muestren indicadores de carga.
- Se manejen correctamente los errores.
- No se generen consultas duplicadas innecesarias.
- La funcionalidad existente después de guardar registros siga funcionando.
- La interfaz conserve exactamente su diseño original.
- No se hayan modificado otras funcionalidades de la aplicación.
- La extensión al resto de pantallas se haya realizado únicamente si es compatible y no introduce cambios adicionales.

## Entrega final

Al terminar, informar:

- Archivos modificados.
- Componentes donde se implementó Pull to Refresh.
- Sectores de Database cubiertos.
- Cómo se ejecuta la actualización de datos.
- Cómo se manejan los errores.
- Si se extendió a otras pantallas.
- Pruebas realizadas y resultados.
- Cualquier limitación encontrada.

**Implementar directamente la funcionalidad en el proyecto. No realizar cambios adicionales fuera del alcance solicitado.**

La prioridad es que el usuario pueda deslizar hacia abajo en Database y obtener los datos más recientes sin salir de la pantalla, manteniendo intacto el diseño y el funcionamiento actual de PisciData.