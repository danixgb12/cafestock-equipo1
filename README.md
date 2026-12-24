# Desarrollo-de-Software---Proyecto-Bimestral-

## CaféStock — Equipo 1 (Escenario A)

Sistema de escritorio para la gestión del inventario, las ventas y la reposición de productos de una cafetería.

**Escuela Politécnica Nacional**

Asignatura: Desarrollo y Mantenimiento de Software

Escenario A – Proyecto IIB – Sprint 2

## Integrantes y roles del Sprint 2

- Aaron Minango – Scrum Master.
- Karen Sangacha – Product Owner.
- Daniel García – Desarrollador.

## Tecnologías utilizadas

- Java 17 o superior.
- Java Swing.
- Apache Maven.
- JUnit 5.
- Archivos CSV.
- Arquitectura MVC.
- Apache NetBeans.
- Git, GitHub y Trello.

## Funcionalidades implementadas

| Historia de usuario | Funcionalidad |
|---|---|
| HU-A1 | Registro de productos. |
| HU-A2 | Consulta y edición de productos. |
| HU-A3 | Registro de ventas y actualización del inventario. |
| HU-A4 | Reporte de ingresos y productos más vendidos por fechas. |
| HU-A5 | Sugerencia de reposición de stock según las ventas de los últimos siete días. |

## Mejoras del Sprint 2

- Generación automática de códigos únicos de productos.
- Conservación del código durante la edición.
- Validación de stock inicial mayor a 1.
- Validación estricta de fechas de ventas.
- Mensajes de éxito y error diferenciados.
- Historial de ventas con persistencia.
- Homogeneidad visual de las cuatro pestañas.
- Eliminación de rutas duplicadas del código fuente.

## Ejecución del programa

Se requiere Java 17 o superior.

1. Descargar o clonar el repositorio.
2. Ingresar a la carpeta `CafeStock/dist`.
3. Mantener la carpeta `datos` junto al archivo JAR.
4. Ejecutar desde una terminal:

```bash
java -jar cafestock-1.0-SNAPSHOT.jar
```

Los archivos `productos.csv` y `ventas.csv` contienen datos ficticios para demostrar el funcionamiento del sistema.

La sugerencia de reposición se calcula respecto a la fecha actual, por lo que las ventas de demostración deben encontrarse dentro de los últimos siete días para mostrar sugerencias positivas.

## Compilación desde el código fuente

Ingresar a la carpeta `CafeStock`, donde se encuentra `pom.xml`.

Ejecutar las pruebas:

```bash
mvn test
```

Compilar el proyecto:

```bash
mvn clean package
```

También es posible abrir el proyecto Maven desde Apache NetBeans y utilizar las opciones Test y Clean and Build.

## Pruebas y metodología de desarrollo

Las historias HU-A4 y HU-A5 fueron desarrolladas aplicando TDD, mediante ciclos Red-Green-Refactor y rotación de responsabilidades entre los integrantes.

El proyecto cuenta con 12 pruebas automatizadas JUnit correspondientes a criterios de aceptación y pruebas de regresión.

## Repositorio

https://github.com/danixgb12/cafestock-equipo1

##Link del tablero en Trello

https://trello.com/b/n8vy3RMX/sprint-2-cafestock-equipo-1

## Período del Sprint 2

Del 2 al 23 de diciembre de 2026.