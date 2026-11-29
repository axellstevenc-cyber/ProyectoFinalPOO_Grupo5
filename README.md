Sistema de Gestión de Eventos
Aplicación de escritorio desarrollada con JavaFX.
Trabajo en equipo.
1. Contexto
Una empresa organizadora de eventos sociales y corporativos de la ciudad lleva el control de su operación en
cuadernos y hojas de cálculo sueltas. Cada vez que un cliente solicita una cotización, el personal tiene que buscar
los precios de los proveedores en papel, hacer las cuentas a mano y transcribir el resultado en un documento.
El proceso es lento, se cometen errores de cálculo y al final del mes nadie sabe con certeza cuánto se facturó ni
qué tipo de evento resultó más rentable.
La empresa ha contratado a su equipo para desarrollar una aplicación de escritorio que ordene esa operación.
El sistema debe permitir mantener un catálogo de proveedores con sus precios, armar eventos seleccionando
los servicios que cada uno requiere, emitir la cotización correspondiente y entregar reportes que permitan
tomar decisiones de negocio.
2. Alcance funcional
2.1 Pantalla principal
Al abrir la aplicación, el usuario debe ver de inmediato los eventos programados para el mes en curso,
presentados en una tabla con las siguientes columnas:
ColumnaContenido
Nombre del eventoIdentificación que le dio el cliente, por ejemplo "Boda Rodríguez-Milla"
FechaDía en que se realiza el evento
Tipo de eventoCategoría a la que pertenece (Boda, Cumpleaños, 15 años, Evento Cooporativo,
Graduación)
LugarSalón, local o dirección donde se realizará
Cantidad de invitadosNúmero de personas confirmadas
Costo totalMonto total del evento, en lempiras, con dos decimales
Esta pantalla debe permitir además:
• Cambiar el mes y el año que se están consultando, de modo que se puedan revisar meses anteriores o
posteriores.
• Mostrar, debajo de la tabla, la cantidad de eventos del mes y la suma de sus costos.• Seleccionar un evento de la tabla para ver su detalle completo, modificarlo o eliminarlo.
• Acceder, desde un menú o una barra de botones, a las demás pantallas del sistema.
2.2 Registro de proveedores y su catálogo
El sistema debe mantener un catálogo de proveedores. De cada proveedor se registra, como mínimo, su nombre
o razón social, un teléfono o correo de contacto y si se encuentra activo o inactivo.
Cada proveedor ofrece uno o varios productos o servicios. De cada producto o servicio se registra:
• Una descripción, por ejemplo "Menú de tres tiempos", "Alquiler de sillas Tiffany" o "Sonido e iluminación".
• La categoría a la que pertenece: alimentación, mobiliario, decoración, sonido y luces, fotografía,
transporte, seguridad u otra.
• Su costo unitario en lempiras.
• La unidad de cobro, que determina cómo se calcula el monto cuando el servicio se agrega a un evento.
Debe contemplar tres formas de cobro: por invitado, por evento (monto fijo) y por hora.
El sistema debe permitir agregar, consultar, modificar y dar de baja proveedores y sus productos o servicios. Un
proveedor inactivo no debe aparecer como opción al armar un evento nuevo, pero los eventos ya creados que
lo incluyen deben conservar su información intacta.
2.3 Creación y gestión de eventos
Debe existir una pantalla para registrar un evento nuevo, en la que se solicite:
• Nombre del evento, nombre del cliente y un teléfono o correo de contacto.
• Tipo de evento: boda, cumpleaños, graduación, corporativo, quinceaños u otro.
• Fecha y hora de inicio, y la duración estimada en horas.
• Lugar donde se realizará.
• Cantidad de invitados.
• Estado del evento: cotizado, confirmado, realizado o cancelado.
En esa misma pantalla, el usuario debe poder armar el evento seleccionando del catálogo todos los productos
y servicios que requiere. Por cada línea agregada debe poderse indicar una cantidad cuando corresponda, y el
sistema debe mostrar en el momento el monto de esa línea y el total acumulado del evento, actualizándose
conforme se agregan o se quitan servicios.
El sistema debe permitir también consultar, modificar y eliminar eventos ya registrados, y buscar un evento por
su nombre, por el nombre del cliente o por su fecha.2.4 Generación de la cotización
Desde el detalle de un evento, el usuario debe poder generar su cotización y guardarla en un archivo de texto
plano con extensión .txt. El sistema debe permitir elegir la carpeta y el nombre del archivo, y confirmar al
usuario que la cotización se generó correctamente.
La cotización debe contener, como mínimo:
• Los datos de la empresa organizadora y la fecha en que se emite la cotización.
• El número o código de la cotización.
• Los datos del cliente y del evento: nombre, tipo, fecha, lugar, duración y cantidad de invitados.
• El detalle, línea por línea, de cada producto o servicio contratado, indicando su descripción, el proveedor,
la unidad de cobro, el costo unitario, la cantidad y el subtotal de esa línea.
• El subtotal, el impuesto sobre ventas del 15 % y el total general, claramente separados.
• Una leyenda con la vigencia de la cotización y el porcentaje de anticipo requerido.
El archivo debe quedar legible al abrirse en el Bloc de notas, con las columnas alineadas. A continuación se
muestra la estructura esperada; el diseño exacto queda a criterio del equipo.
===========================================================================
EVENTOS Y MAS, S. DE R.L.
Cotizacion No. COT-2026-014
Fecha: 12/11/2026
===========================================================================
Cliente
: Maria Rodriguez
Telefono: 9988-7766
Evento
: Boda Rodriguez-Milla
Tipo
: Boda
Fecha
: 20/12/2026 18:00
Duracion: 6 horas
Lugar
: Salon Las Palmas
Invitados: 120
---------------------------------------------------------------------------
DESCRIPCION
PROVEEDOR
UNIDAD
C/U
CANT
SUBTOTAL
---------------------------------------------------------------------------
Menu de tres tiempos
Banquetes Lux
invitado
600.00
120
72000.00
Alquiler de sillas
Mobiliario HN
invitado
150.00
120
18000.00
Sonido e iluminacion
AudioPro
evento
8500.00
1
8500.00
Fotografia y video
Foto Estudio
hora
1200.00
6
7200.00
---------------------------------------------------------------------------
SUBTOTAL
L 105700.00
ISV 15%
L
15855.00
TOTAL
L 121555.00
===========================================================================
Cotizacion valida por 15 dias. Se requiere 50% de anticipo para confirmar.
2.5 Reportería
El sistema debe contar con una sección de reportes que presente, como mínimo, los dos siguientes:
• Reporte por rango de fechas: el usuario indica una fecha de inicio y una fecha de fin, y el sistema lista los
eventos comprendidos en ese período con su costo, mostrando al final la cantidad de eventos y el monto
total facturado.
• Reporte por tipo de evento: el sistema agrupa los eventos por su tipo y muestra, para cada uno, cuántos
eventos hubo, el monto total y el costo promedio por evento. El rango de fechas también debe poder
aplicarse a este reporte.
Ambos reportes deben poder consultarse en pantalla y deben indicar con claridad el período consultado. Si no
hay eventos en el rango seleccionado, el sistema debe informarlo con un mensaje y no mostrar una tabla vacía
sin explicación.3. Reglas del negocio
Las siguientes reglas se califican. Léanlas con cuidado antes de empezar a programar.
1. Cálculo de cada línea. El monto de un producto o servicio dentro de un evento depende de su unidad de
cobro: si se cobra por invitado, el costo unitario se multiplica por la cantidad de invitados del evento; si
se cobra por evento, se toma el costo unitario tal cual; si se cobra por hora, el costo unitario se multiplica
por la duración del evento.
2. Total del evento. El subtotal es la suma de todas las líneas. Al subtotal se le aplica un 15 % de impuesto
sobre ventas y el resultado es el total del evento. Ese total es el que se muestra en la pantalla principal,
en la cotización y en los reportes.
3. Un evento sin servicios no se puede cotizar. Si el usuario intenta generar la cotización de un evento al
que no se le ha agregado ningún producto o servicio, el sistema debe impedirlo con un mensaje claro.
4. La cantidad de invitados debe ser mayor que cero y la duración debe ser de al menos una hora. Un evento
no se registra si alguno de los dos valores es inválido.
5. No se agendan eventos en el pasado. La fecha de un evento nuevo no puede ser anterior al día en que
se registra.
6. Los eventos cancelados no suman. Un evento en estado cancelado debe seguir visible en la pantalla
principal, claramente diferenciado, pero no debe incluirse en los totales de la reportería.
7. No se repiten los códigos. Ni dos proveedores ni dos eventos pueden tener el mismo identificador dentro
del sistema.
8. El mismo servicio no se agrega dos veces al mismo evento. Si el usuario lo intenta, el sistema debe
avisarle y ofrecerle modificar la cantidad de la línea existente.
4. Requisitos técnicos obligatorios
1. La interfaz gráfica debe construirse con JavaFX. Se permite diseñarla con FXML y Scene Builder no se
permite otra herramienta.
2. La información debe persistir entre ejecuciones. Al cerrar y volver a abrir la aplicación, los proveedores,
el catálogo y los eventos registrados deben seguir ahí. La persistencia se resuelve con archivos; no se
requiere base de datos.
3. La aplicación no debe cerrarse por un error no controlado. Toda operación que pueda fallar —leer o
escribir un archivo, convertir un texto a número, consultar un dato que no existe— debe estar controlada
(excepciones) y comunicarle al usuario qué ocurrió en un lenguaje que entienda.
4. El diseño debe aplicar los conceptos de programación orientada a objetos trabajados durante el curso.
La forma de modelarlo es decisión del equipo y es parte de lo que se evalúa: no se entregará un diagrama
de clases de referencia.
5. Los montos se presentan en lempiras con dos decimales y las fechas en formato dd/MM/yyyy en toda la
aplicación.
6. El proyecto debe iniciar con datos de ejemplo ya cargados: al menos cuatro proveedores con sus servicios
y tres eventos, para que la aplicación pueda probarse sin digitar nada.SOBRE EL DISEÑO DE LAS CLASES
Este documento describe qué debe hacer el sistema, no cómo debe construirse. Decidir qué clases existen,
cómo se relacionan y qué responsabilidad tiene cada una es precisamente el trabajo que se está
evaluando.
En la defensa se les pedirá justificar ese diseño: por qué eligieron esa jerarquía, dónde ubicaron cada regla
del negocio y qué pasaría si mañana la empresa agregara una nueva forma de cobro o un tipo de reporte
distinto.
5. Entregables
1. Código fuente completo del proyecto, comprimido en un archivo .zip (clases .java, archivos.fxml y todo
recursos como imágenes, css entre otros si los utilizo) nombrado con el número de equipo, o el enlace al
repositorio si trabajan con control de versiones (github).
2. Archivo ejecutable o instrucciones de ejecución que permitan abrir la aplicación en otra computadora.
3. Una cotización de ejemplo generada por el sistema, en formato .txt.
4. Presentación y defensa de 15 minutos: demostración de la aplicación funcionando y preguntas sobre el
código. Todos los integrantes deben responder.
6. Criterios de evaluación
CriterioQué se evalúaPantalla principalTabla de eventos del mes con las seis columnas, cambio de mes,
totales y navegación10
Proveedores y catálogoRegistro completo, tres unidades de cobro, alta y baja, y su efecto al
armar eventos15
Gestión de eventosRegistro con todos los datos, selección de servicios, total en vivo,
consulta y modificación20
Cálculo de costosLas tres fórmulas de cobro, subtotal, ISV y total correctos en todo el
sistema10
Cotización en .txtArchivo generado, legible, completo y con los montos correctos15
ReporteríaLos dos reportes con filtro de fechas y los totales bien calculados15
PersistenciaLos datos sobreviven al cierre de la aplicación10
Diseño orientado a
objetosSeparación de responsabilidades, modelado coherente y
validaciones5
TOTAL
Pts
100
CONDICIONES
Se permite consultar documentación, IA y ejemplos, pero el código entregado debe ser del equipo y
debe poder explicarse por completo durante la defensa.
