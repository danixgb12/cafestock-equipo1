package cafestock.controlador;

import cafestock.modelo.ProductoMasVendido;
import cafestock.servicio.ReporteVentas;
import cafestock.servicio.VentaServicio;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ReporteControlador {

    private final VentaServicio ventas;

    public ReporteControlador(VentaServicio ventas) {
        this.ventas = ventas;
    }

    public BigDecimal obtenerTotal(
            LocalDate inicio, LocalDate fin) {

        ReporteVentas reporte = new ReporteVentas(ventas.listar());
        return reporte.totalEntre(inicio, fin);
    }

    public List<ProductoMasVendido> obtenerTop5(
            LocalDate inicio, LocalDate fin) {

        ReporteVentas reporte = new ReporteVentas(ventas.listar());
        return reporte.top5ProductosEntre(inicio, fin);
    }
}
