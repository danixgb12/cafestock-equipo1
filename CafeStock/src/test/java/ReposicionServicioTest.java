import cafestock.servicio.ReposicionServicio;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cafestock.modelo.Producto;
import cafestock.modelo.Venta;
import cafestock.persistencia.VentaRepositorioCsv;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class ReposicionServicioTest {

    @Test
    void validaDiasEntreUnoYTreinta() {
        ReposicionServicio servicio = new ReposicionServicio();

        assertAll(
            () -> assertDoesNotThrow(
                    () -> servicio.validarDias(1)),
            () -> assertDoesNotThrow(
                    () -> servicio.validarDias(15)),
            () -> assertDoesNotThrow(
                    () -> servicio.validarDias(30)),
            () -> assertThrows(
                    IllegalArgumentException.class,
                    () -> servicio.validarDias(0)),
            () -> assertThrows(
                    IllegalArgumentException.class,
                    () -> servicio.validarDias(31))
        );
    }
    
    @Test
    void calculaSugerenciaConPromedioYStock() throws Exception {

        // Arrange
        Path csv = Path.of(getClass()
                .getResource("/datos/ventas_hu_a5_cp2.csv").toURI());

        List<Venta> ventas = new VentaRepositorioCsv(csv).leerTodos();
        Producto producto = new Producto("P001", "Café",
                new BigDecimal("2.00"), 4, 0);
        ReposicionServicio servicio = new ReposicionServicio();

        // Act
        int sugerencia = servicio.calcularSugerencia(
                ventas, producto, LocalDate.of(2026, 12, 10), 5);

        // Assert: 14 unidades en 7 días = 2 por día; 2 × 5 − 4 = 6.
        assertEquals(6, sugerencia);
    }

    @Test
    void consideraUltimosSieteDiasIncluyendoHoy() {

        // Arrange: preparar el producto y las ventas.
        Producto producto = new Producto("P001", "Café",
                new BigDecimal("2.00"), 4, 0);

        LocalDate hoy = LocalDate.of(2026, 12, 10);

        List<Venta> ventas = List.of(
            new Venta(1, hoy.minusDays(7), producto, 20),
            new Venta(2, hoy.minusDays(6), producto, 7),
            new Venta(3, hoy, producto, 7),
            new Venta(4, hoy.plusDays(1), producto, 20)
        );

        ReposicionServicio servicio = new ReposicionServicio();

        // Act: calcular la sugerencia de reposición.
        int sugerencia = servicio.calcularSugerencia(
                ventas, producto, hoy, 5);

        // Assert: solo cuentan las ventas del 4 al 10.
        assertEquals(6, sugerencia);
    }
    
    @Test
    void consideraDiasSinVentasYRedondeaHaciaArriba() throws Exception {

        // Arrange
        Path csv = Path.of(getClass()
                .getResource("/datos/ventas_hu_a5_cp4.csv").toURI());

        List<Venta> ventas = new VentaRepositorioCsv(csv).leerTodos();

        Producto producto = new Producto("P001", "Café",
                new BigDecimal("2.00"), 1, 0);

        ReposicionServicio servicio = new ReposicionServicio();

        // Act
        int sugerencia = servicio.calcularSugerencia(
                ventas, producto, LocalDate.of(2026, 12, 10), 3);

        // Assert: (8 / 7) * 3 - 1 = 2.428571.
       
        assertEquals(3, sugerencia);
    }
      /**
     * Fix(HU-A5-CP4): el redondeo hacia arriba no debe sumar una unidad cuando el resultado exacto es entero.
     */
        @Test
    void redondeoExactoNoSumaUnidadAdicional() {

        // Arrange: 9 unidades en 7 días y 21 días de pedido: 9 / 7 × 21 = 27 exacto.
        Producto producto = new Producto("P001", "Café",
                new BigDecimal("2.00"), 0, 0);
        LocalDate hoy = LocalDate.of(2026, 12, 10);
        List<Venta> ventas = List.of(new Venta(1, hoy, producto, 9));
        ReposicionServicio servicio = new ReposicionServicio();

        // Act
        int sugerencia = servicio.calcularSugerencia(ventas, producto, hoy, 21);

        // Assert
        assertEquals(27, sugerencia);
    }
        /**
      HU-A5-CP5: si el stock alcanza para el período, la sugerencia es 0 y nunca negativa.
     */
    @Test
    void sugerenciaNuncaEsNegativaCuandoElStockAlcanza() throws Exception {

        // Arrange: 14 unidades en 7 días (2 por día) y 20 en stock para 5 días.
        Path csv = Path.of(getClass()
                .getResource("/datos/ventas_hu_a5_cp2.csv").toURI());

        List<Venta> ventas = new VentaRepositorioCsv(csv).leerTodos();
        Producto producto = new Producto("P001", "Café",
                new BigDecimal("2.00"), 20, 0);
        ReposicionServicio servicio = new ReposicionServicio();

        // Act
        int sugerencia = servicio.calcularSugerencia(
                ventas, producto, LocalDate.of(2026, 12, 10), 5);

        // Assert: 2 × 5 − 20 = −10, pero la sugerencia no puede ser negativa.
        assertEquals(0, sugerencia);
    }
}
