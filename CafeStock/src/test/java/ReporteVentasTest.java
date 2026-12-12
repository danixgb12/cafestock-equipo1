
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import cafestock.modelo.Venta;
import cafestock.modelo.ProductoMasVendido;
import cafestock.persistencia.VentaRepositorioCsv;
import cafestock.servicio.ReporteVentas;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de HU-A4: reporte de ventas por fechas.
 * Cada método corresponde a un caso de prueba de la planificación.
 */
class ReporteVentasTest {

    /**
     * HU-A4-CP1: suma las ventas entre fechas inclusivas.
     * La venta del 10/12 queda fuera del rango consultado.
     */
    @Test
    void sumaVentasEntreFechasInclusive() throws Exception {

        // Arrange: cargar las ventas desde el CSV.
        Path csv = Path.of(getClass()
                .getResource("/datos/ventas_hu_a4_cp1.csv").toURI());

        List<Venta> ventas = new VentaRepositorioCsv(csv).leerTodos();
        ReporteVentas reporte = new ReporteVentas(ventas);

        // Act: calcular el total del 1 al 3 de diciembre.
        BigDecimal total = reporte.totalEntre(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 3)
        );

        // Assert: el resultado esperado es $8.00.
        assertEquals(new BigDecimal("8.00"), total);
    }

    /**
     * HU-A4-CP2: obtener los cinco productos más vendidos.
     * Se ordenan por unidades de mayor a menor.
     * Si dos productos tienen las mismas unidades,
     * se ordenan alfabéticamente por nombre.
     */
    @Test
    void topCincoProductosConDesempateAlfabetico() throws Exception {

        // Arrange: cargar los datos de CP2 desde su CSV.
        Path csv = Path.of(getClass()
                .getResource("/datos/ventas_hu_a4_cp2.csv").toURI());

        List<Venta> ventas = new VentaRepositorioCsv(csv).leerTodos();
        ReporteVentas reporte = new ReporteVentas(ventas);

        // Act: consultar el top 5 del 1 al 10 de diciembre.
        List<ProductoMasVendido> top = reporte.top5ProductosEntre(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 10)
        );

        // Assert 1: mostrar exactamente cinco productos.
        assertEquals(5, top.size());

        // Assert 2: comprobar el orden de los nombres.
        assertEquals(
                List.of("Café", "Chocolate", "Té",
                        "Capuchino", "Croissant"),
                top.stream()
                        .map(ProductoMasVendido::nombre)
                        .toList()
        );

        // Assert 3: comprobar las unidades vendidas.
        assertEquals(
                List.of(12, 10, 10, 8, 5),
                top.stream()
                        .map(ProductoMasVendido::unidades)
                        .toList()
        );
    }
    
    
    @Test
    void muestraMenosDeCincoProductos() throws Exception {

        // Arrange: cargar las ventas del CSV de prueba.
        Path csv = Path.of(getClass()
                .getResource("/datos/ventas_hu_a4_cp3.csv")
                .toURI());

        List<Venta> ventas =
                new VentaRepositorioCsv(csv).leerTodos();

        ReporteVentas reporte = new ReporteVentas(ventas);

        // Act: obtener los productos más vendidos.
        List<ProductoMasVendido> resultado =
                reporte.top5ProductosEntre(
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 10));

        // Assert: comprobar la cantidad de productos.
        assertEquals(3, resultado.size());

        // Comprobar el primer producto.
        assertEquals("Café", resultado.get(0).nombre());
        assertEquals(8, resultado.get(0).unidades());

        // Comprobar el segundo producto.
        assertEquals("Té", resultado.get(1).nombre());
        assertEquals(5, resultado.get(1).unidades());

        // Comprobar el tercer producto.
        assertEquals("Chocolate", resultado.get(2).nombre());
        assertEquals(3, resultado.get(2).unidades());
    }
    /**
     * HU-A4-T2: productos distintos con el mismo nombre deben salir en filas separadas.
     */
    @Test
    void mismoNombreEnProductosDistintosSeSeparan() throws Exception {

        // Arrange
        Path csv = Path.of(getClass()
                .getResource("/datos/ventas_hu_a4_t2.csv").toURI());

        List<Venta> ventas = new VentaRepositorioCsv(csv).leerTodos();
        ReporteVentas reporte = new ReporteVentas(ventas);

        // Act
        List<ProductoMasVendido> top = reporte.top5ProductosEntre(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 10)
        );

        // Assert: dos filas, ambas "Café", con 5 y 3 unidades.
        assertEquals(2, top.size());
        assertEquals(
                List.of(5, 3),
                top.stream()
                        .map(ProductoMasVendido::unidades)
                        .toList()
        );
    }
        /**
     * HU-A4-CP4: si no hay ventas en el período, el total es cero y el ranking está vacío.
     */
    @Test
    void periodoSinVentasDevuelveCeroYRankingVacio() throws Exception {

        // Arrange
        Path csv = Path.of(getClass()
                .getResource("/datos/ventas_hu_a4_cp4.csv").toURI());

        List<Venta> ventas = new VentaRepositorioCsv(csv).leerTodos();
        ReporteVentas reporte = new ReporteVentas(ventas);

        // Act
        BigDecimal total = reporte.totalEntre(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5)
        );
        List<ProductoMasVendido> top = reporte.top5ProductosEntre(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5)
        );

        // Assert
        assertEquals(new BigDecimal("0.00"), total);
        assertEquals(0, top.size());
    }

    /**
     * HU-A4-CP5: rechazar un rango de fechas inválido.
     * La fecha inicial no puede ser posterior a la final.
     */
    @Test
    void rechazaRangoDeFechasInvalido() throws Exception {

        // Arrange: cargar la venta desde el CSV de CP5.
        Path csv = Path.of(getClass()
                .getResource("/datos/ventas_hu_a4_cp5.csv").toURI());

        List<Venta> ventas = new VentaRepositorioCsv(csv).leerTodos();
        ReporteVentas reporte = new ReporteVentas(ventas);

        // Fechas según la matriz de planificación.
        LocalDate fechaInicial = LocalDate.of(2026, 12, 10);
        LocalDate fechaFinal = LocalDate.of(2026, 12, 1);

        // Act y Assert: rechazar el rango inválido.
        IllegalArgumentException errorTotal = assertThrows(
                IllegalArgumentException.class,
                () -> reporte.totalEntre(fechaInicial, fechaFinal)
        );

        assertEquals(
                "La fecha inicial no puede ser posterior a la fecha final",
                errorTotal.getMessage()
        );

        // El ranking tampoco debe generarse con fechas inválidas.
        IllegalArgumentException errorRanking = assertThrows(
                IllegalArgumentException.class,
                () -> reporte.top5ProductosEntre(fechaInicial, fechaFinal)
        );

        assertEquals(
                "La fecha inicial no puede ser posterior a la fecha final",
                errorRanking.getMessage()
        );
    }
}
