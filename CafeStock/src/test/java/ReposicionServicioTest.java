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

}
