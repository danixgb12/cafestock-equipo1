import static org.junit.jupiter.api.Assertions.assertEquals;

import cafestock.modelo.Venta;
import cafestock.persistencia.VentaRepositorioCsv;
import cafestock.servicio.ReporteVentas;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de HU-A4: reporte de ventas por fechas.
 * Cada método es un caso de prueba (CP) de la planificación.
 */
class ReporteVentasTest {

    /**
     * HU-A4-CP1: el total suma las ventas de las fechas inicial y final,
     * incluyendo ambas. Con ventas de $3,00 (1/12), $5,00 (3/12) y $2,00 (10/12),
     * el rango del 1/12 al 3/12 debe dar $8,00: la venta del 10/12 queda fuera.
     */
    @Test
    void sumaVentasEntreFechasInclusive() throws Exception {
        // Arrange: se cargan las ventas desde el CSV de prueba, no escritas a mano.
        // El archivo está en src/test/resources/datos/ventas_hu_a4_cp1.csv
        Path csv = Path.of(getClass().getResource("/datos/ventas_hu_a4_cp1.csv").toURI());
        List<Venta> ventas = new VentaRepositorioCsv(csv).leerTodos();
        ReporteVentas reporte = new ReporteVentas(ventas);

        // Act: se pide el total del rango 1/12/2026 al 3/12/2026.
        BigDecimal total = reporte.totalEntre(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3));

        // Assert: el total obtenido debe ser exactamente $8,00.
        assertEquals(new BigDecimal("8.00"), total);
    }
}