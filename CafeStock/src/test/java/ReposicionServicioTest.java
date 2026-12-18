import cafestock.servicio.ReposicionServicio;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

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
}
