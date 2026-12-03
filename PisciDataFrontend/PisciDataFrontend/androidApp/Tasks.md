# TASK: Revisión, corrección y mejora integral de los formularios de registro de PisciData

## Objetivo general

Realizar una auditoría completa de todos los formularios de registro de datos de PisciData, revisando tanto el frontend como el backend y su conexión con la base de datos.

Actualmente, algunos formularios presentan errores o no funcionan correctamente. El objetivo es identificar y corregir todos los problemas para garantizar que cada formulario funcione de manera completa, profesional y confiable, desde la carga de información hasta el almacenamiento y posterior consulta de los datos.

No se debe asumir que los formularios funcionan correctamente ni limitarse a revisar su apariencia. Se debe comprobar su funcionamiento real, la correspondencia entre los datos del frontend, los DTO del backend, las entidades y las columnas de la base de datos.

## 1. Auditoría de todos los formularios

Primero, realiza una revisión completa del proyecto para identificar todos los formularios de registro existentes.

Revisa especialmente los formularios relacionados con:

- Ciclos productivos.
- Estanques.
- Inventario.
- Calidad del agua.
- Cosecha.
- Mortalidad.
- Cualquier otro formulario de registro que exista actualmente en la aplicación.

No te limites a esta lista. Identifica todos los formularios disponibles en el código y asegúrate de incluirlos en la revisión.

Para cada formulario, verifica:

- Que se pueda abrir y utilizar correctamente.
- Que todos los campos funcionen.
- Que los campos obligatorios estén identificados.
- Que los valores ingresados se capturen correctamente.
- Que los selectores y listas desplegables carguen información real.
- Que las opciones disponibles sean correctas y correspondan a los registros de la base de datos.
- Que las validaciones funcionen.
- Que el botón de guardar ejecute correctamente la operación.
- Que los datos enviados al backend tengan el formato esperado.
- Que el backend procese y almacene correctamente la información.
- Que los registros guardados puedan recuperarse y mostrarse posteriormente.

Identifica errores, campos desconectados, datos incorrectos, validaciones incompletas, problemas de comunicación y cualquier otro comportamiento que impida utilizar correctamente los formularios.

## 2. Revisión de la base de datos

Realiza una revisión de la estructura real de la base de datos y de las tablas relacionadas con cada formulario.

Es fundamental que toda la información utilizada por los formularios provenga de la base de datos.

Verifica:

- Las tablas y sus columnas.
- Los tipos de datos.
- Las claves primarias y foráneas.
- Las relaciones entre entidades.
- Los campos obligatorios y opcionales.
- Las restricciones y valores permitidos.
- Los valores predeterminados.
- Las relaciones entre ciclos productivos, estanques, especies y demás registros.
- La consistencia de los datos almacenados.

Comprueba que las entidades, modelos, DTO y consultas del backend correspondan realmente con la estructura de la base de datos.

**Reglas importantes:**

- No inventar campos, columnas, relaciones ni registros.
- No utilizar datos simulados o listas escritas manualmente para completar formularios.
- No utilizar valores estáticos cuando la información deba obtenerse de la base de datos.
- No reemplazar información real por datos de ejemplo.
- No asumir que un campo existe sin comprobarlo en el esquema y el código.
- Si se detectan diferencias entre el modelo y la base de datos, determinar la corrección adecuada antes de modificar el código.
- No eliminar información ni modificar datos existentes sin que sea estrictamente necesario y sin comprobar el impacto.

Si se necesitan cambios en la estructura de la base de datos, utiliza el mecanismo de migraciones o actualización que ya maneje el proyecto. No realices modificaciones improvisadas directamente sobre la base de datos.

## 3. Revisión y corrección del backend

Revisa los controladores, servicios, repositorios, entidades, DTO y demás componentes involucrados en el registro de información.

Para cada formulario, verifica:

### Endpoints y operaciones

- Que existan los endpoints necesarios para registrar la información.
- Que las rutas y métodos HTTP sean correctos.
- Que los endpoints reciban los DTO esperados.
- Que las respuestas tengan una estructura consistente.
- Que los códigos HTTP representen correctamente el resultado de cada operación.
- Que los endpoints utilizados para cargar listas desplegables devuelvan información real de la base de datos.

### Lógica de registro

- Que los datos se guarden en la tabla correspondiente.
- Que las relaciones entre registros se establezcan correctamente.
- Que se respeten las claves foráneas.
- Que los campos obligatorios sean validados.
- Que los campos opcionales puedan enviarse sin provocar errores.
- Que los tipos y formatos de datos sean correctos.
- Que no se produzcan registros duplicados cuando existan restricciones para evitarlos.
- Que se manejen correctamente las transacciones cuando una operación involucre varias tablas.
- Que se devuelvan mensajes de error claros cuando el registro no pueda completarse.

### Seguridad y consistencia

- Mantener la autenticación y autorización existentes.
- Comprobar que el usuario solo pueda registrar información en las granjas a las que tiene acceso.
- Validar que los identificadores recibidos correspondan a registros existentes y relacionados correctamente.
- Evitar que se puedan asociar registros de otras granjas.
- No confiar únicamente en las validaciones del frontend.

Corrige todos los errores encontrados y conserva la arquitectura y convenciones actuales del backend.

## 4. Revisión y corrección del frontend

Revisa todos los formularios y su integración con los servicios del backend.

### Carga de información

Verifica que los formularios obtengan correctamente desde la API:

- Granjas disponibles para el usuario, cuando corresponda.
- Estanques existentes.
- Ciclos productivos disponibles.
- Especies registradas.
- Tipos, categorías o parámetros configurados en la base de datos.
- Cualquier otra información que necesite un formulario.

Los selectores deben mostrar únicamente opciones válidas y disponibles según las relaciones existentes.

Cuando un campo dependa de otro, implementa correctamente esa dependencia. Por ejemplo, al seleccionar una granja, los estanques deben corresponder a esa granja; al seleccionar un ciclo productivo, los datos asociados deben pertenecer a ese ciclo.

### Envío de información

Comprueba que:

- Cada campo esté correctamente vinculado a su variable o estado.
- Los datos ingresados se capturen sin perder información.
- Los nombres y tipos de las propiedades coincidan con los DTO del backend.
- Las fechas se envíen en el formato esperado.
- Los valores numéricos se conviertan correctamente.
- Los campos opcionales se manejen adecuadamente.
- Los identificadores enviados correspondan a los registros seleccionados.
- El botón de guardar ejecute la petición correcta.
- Se eviten envíos repetidos mientras una petición está en proceso.

Corrige los problemas de integración entre formularios, servicios HTTP y endpoints.

## 5. Validaciones y manejo de errores

Todos los formularios deben contar con validaciones coherentes tanto en frontend como en backend.

Comprueba, según corresponda a cada formulario:

- Campos obligatorios.
- Valores vacíos o nulos.
- Valores numéricos negativos o fuera de los límites permitidos.
- Cantidades y pesos.
- Fechas inválidas.
- Fechas fuera de los rangos permitidos.
- Selecciones de registros inexistentes.
- Relaciones incorrectas entre entidades.
- Formatos de entrada.
- Restricciones definidas en la base de datos.

Los mensajes deben ser comprensibles y señalar qué campo necesita corregirse.

Implementa estados adecuados para:

- Carga de información.
- Envío del formulario.
- Registro exitoso.
- Error de validación.
- Error de conexión con el backend.
- Error al guardar.
- Ausencia de opciones disponibles.

No muestres mensajes de éxito cuando el backend no haya confirmado que el registro se guardó correctamente.

## 6. Revisión del comportamiento después del registro

Después de guardar correctamente un registro:

- Cierra el formulario cuando corresponda.
- Actualiza la información de la pantalla.
- Recupera los datos actualizados desde el backend.
- Muestra el nuevo registro en la lista o sección correspondiente.
- Actualiza los indicadores y resúmenes que dependan de ese registro.
- Evita mostrar información desactualizada.
- Evita duplicar registros en pantalla.
- Limpia los campos únicamente después de confirmar el éxito.

Comprueba especialmente que los registros nuevos aparezcan al volver a consultar la información y que no dependan de datos temporales mantenidos únicamente en el frontend.

## 7. Revisión visual y experiencia de usuario

Además de corregir el funcionamiento, mejora los formularios para que tengan una presentación profesional y consistente con el diseño actual de PisciData.

Revisa:

- Distribución y alineación de los campos.
- Tamaños de los controles.
- Etiquetas y textos de ayuda.
- Espaciado entre elementos.
- Selectores y listas desplegables.
- Botones de guardar y cancelar.
- Indicadores de campos obligatorios.
- Mensajes de validación.
- Estados de carga.
- Ventanas modales y desplazamiento.
- Adaptación a dispositivos móviles y pantallas de diferentes tamaños.

Mantén la identidad visual de la aplicación. No realices un rediseño completo ni modifiques pantallas que no estén relacionadas con los formularios.

La prioridad es que los formularios sean claros, fáciles de utilizar, consistentes y que permitan registrar información sin confusiones.

## 8. Pruebas de funcionamiento

No consideres terminada una corrección únicamente porque el código compile o porque el formulario se vea correctamente.

Realiza pruebas completas de integración para cada formulario:

1. Abrir el formulario.
2. Comprobar que sus opciones se carguen desde la base de datos.
3. Verificar que los datos mostrados sean correctos.
4. Intentar guardar un formulario vacío y comprobar las validaciones.
5. Introducir valores inválidos y comprobar que sean rechazados.
6. Registrar información válida.
7. Comprobar que el backend procese correctamente la petición.
8. Verificar que el registro exista realmente en la base de datos.
9. Consultar nuevamente la información desde la API.
10. Comprobar que el nuevo registro aparezca correctamente en el frontend.
11. Probar errores de conexión y respuestas de error del servidor.
12. Comprobar que no se generen registros duplicados por envíos repetidos.

También verifica que las correcciones de un formulario no afecten el funcionamiento de los demás.

Ejecuta las pruebas automatizadas existentes y agrega o actualiza pruebas cuando sea necesario.

## 9. Restricciones importantes

- Revisar y corregir tanto frontend como backend.
- Mantener la arquitectura actual del proyecto.
- No eliminar funcionalidades existentes.
- No modificar módulos que no estén relacionados con esta tarea.
- No inventar endpoints, DTO, campos ni relaciones.
- No utilizar datos simulados, hardcodeados o listas estáticas como sustituto de información de la base de datos.
- No dejar formularios parcialmente conectados.
- No implementar soluciones temporales que oculten errores.
- No modificar reglas de negocio sin comprobar primero su comportamiento esperado.
- Mantener la autenticación y autorización.
- No alterar información existente innecesariamente.
- Evitar duplicar lógica y servicios.
- Reutilizar los componentes y mecanismos existentes cuando sea posible.

## 10. Resultado esperado

Al finalizar, todos los formularios de registro de PisciData deben funcionar correctamente de principio a fin.

Cada formulario debe:

- Obtener información real desde la base de datos mediante el backend.
- Mostrar opciones válidas y actualizadas.
- Permitir introducir información correctamente.
- Validar los datos antes de enviarlos.
- Enviar la información con la estructura esperada.
- Guardar correctamente los registros.
- Mantener las relaciones entre tablas.
- Mostrar errores comprensibles.
- Actualizar la información después de un registro exitoso.
- Tener una presentación profesional y consistente.

## 11. Informe final

Al terminar, presenta un informe que incluya:

1. Todos los formularios identificados y revisados.
2. Los problemas encontrados en cada formulario.
3. Las correcciones realizadas en el frontend.
4. Las correcciones realizadas en el backend.
5. Las tablas y relaciones de la baD                        WSD    C I9O'¿e de datos verificadas.
6. Los endpoints revisados o modificados.
7. Los cambios realizados en modelos, DTO, servicios y controladores.
8. Las migraciones realizadas, si fueron necesarias.
9. Las pruebas ejecutadas y sus resultados.
10. Los formularios que quedaron funcionando correctamente.
11. Cualquier problema pendiente que no haya podido resolverse, explicando su causa.

**Importante:** No marques un formulario como corregido si únicamente funciona visualmente. Debes comprobar que la información se obtiene de la base de datos, se envía correctamente, se almacena y puede recuperarse nuevamente.