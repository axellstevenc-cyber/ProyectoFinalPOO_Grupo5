# Eventos y Más - Sistema de Gestión de Eventos

Proyecto Final de Programación Orientada a Objetos (UNAH, III PAC 2026).
Aplicación de escritorio desarrollada con JavaFX. Equipo No. ___

Integrantes:

- ___
- ___
- ___

## Requisitos

- JDK 17 o superior (usar la misma versión que indica el `pom.xml`).
- Apache Maven 3.8 o superior (NetBeans ya lo incluye).
- No requiere base de datos: los datos se guardan en archivos.

Para verificar las versiones instaladas:

```
java -version
mvn -version
```

## Opción 1: ejecutar desde NetBeans

1. Abrir NetBeans y elegir **File → Open Project**.
2. Seleccionar la carpeta `ProyectoFinal` (la que contiene el `pom.xml`).
3. Clic derecho sobre el proyecto → **Clean and Build**.
4. Clic derecho sobre el proyecto → **Run**.

## Opción 2: ejecutar desde la terminal

Dentro de la carpeta del proyecto (donde está el `pom.xml`):

```
mvn clean javafx:run
```

Maven descarga JavaFX automáticamente la primera vez, por lo que se necesita
conexión a internet en esa primera ejecución.

## Datos de ejemplo

Al iniciar por primera vez, el sistema carga datos de ejemplo (proveedores con
sus servicios y eventos), así que se puede probar sin digitar nada.

Los datos se guardan automáticamente en archivos y siguen disponibles al cerrar
y volver a abrir la aplicación.

Si aparece un error al cargar datos (por ejemplo `InvalidClassException`), cerrar
la aplicación, borrar los archivos de datos generados (extensión `.dat`) y volver
a abrirla. Se regeneran los datos de ejemplo.

## Uso básico

1. **Pantalla principal:** muestra los eventos del mes. Se puede cambiar de mes,
   buscar por nombre, cliente o fecha, y abrir el detalle con doble clic.
2. **Nuevo evento:** registra los datos del evento y agrega servicios del
   catálogo. El subtotal, el ISV (15 %) y el total se actualizan al momento.
3. **Detalle del evento:** permite confirmar, cancelar, marcar como realizado,
   modificar (solo si está cotizado o confirmado), eliminar y generar la
   cotización.
4. **Generar cotización:** pide la carpeta y el nombre del archivo y guarda un
   `.txt` legible en el Bloc de notas.
5. **Proveedores:** alta, modificación y baja de proveedores y de sus servicios
   (cobro por invitado, por evento o por hora).
6. **Reportes:** por rango de fechas y por tipo de evento. Los eventos
   cancelados no se incluyen en los totales.

## Reglas principales

- Subtotal = suma de las líneas. ISV = 15 % del subtotal. Total = subtotal + ISV.
- Por invitado: costo × invitados. Por evento: costo fijo. Por hora: costo × duración.
- Invitados mayores a 0 y duración de al menos 1 hora.
- Un evento sin servicios no se puede cotizar.
- El mismo servicio no se agrega dos veces al mismo evento.
- Los eventos cancelados se muestran diferenciados y no suman en los reportes.
