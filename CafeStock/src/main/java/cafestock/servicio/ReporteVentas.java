package cafestock.servicio;

import cafestock.modelo.ProductoMasVendido;
import cafestock.modelo.Venta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReporteVentas {

    private final List<Venta> ventas;

    public ReporteVentas(List<Venta> ventas) {
        this.ventas = ventas;
    }

    private boolean estaDentroDelRango(LocalDate fechaVenta,
                                  LocalDate fechaInicial,
                                  LocalDate fechaFinal) {

        return !fechaVenta.isBefore(fechaInicial)
                && !fechaVenta.isAfter(fechaFinal);
    }
    
    public BigDecimal totalEntre(LocalDate fechaInicial, LocalDate fechaFinal) {
        BigDecimal total = new BigDecimal("0.00");
        for (Venta venta : ventas) {
            LocalDate fechaVenta = venta.getFecha();
            if (estaDentroDelRango(fechaVenta, fechaInicial, fechaFinal)) {
                total = total.add(venta.getTotal());
            }
        }
        return total;
    }

    public List<ProductoMasVendido> top5ProductosEntre(LocalDate fechaInicial, LocalDate fechaFinal) {
        // Suma las unidades de cada producto dentro del rango.
        Map<String, Integer> unidadesPorProducto = new HashMap<>();
        for (Venta venta : ventas) {
            LocalDate fechaVenta = venta.getFecha();
            if (estaDentroDelRango(fechaVenta, fechaInicial, fechaFinal)) {
                unidadesPorProducto.merge(
                        venta.getProducto().getNombre(),
                        venta.getCantidad(),
                        Integer::sum);
            }
        }

        // Mayor a menor por unidades; en empate, por nombre. Máximo cinco.
        return unidadesPorProducto.entrySet().stream()
                .map(e -> new ProductoMasVendido(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingInt(ProductoMasVendido::unidades).reversed()
                        .thenComparing(ProductoMasVendido::nombre))
                .limit(5)
                .toList();
    }
}