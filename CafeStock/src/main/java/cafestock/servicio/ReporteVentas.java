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
    private void validarRango(LocalDate fechaInicial, LocalDate fechaFinal) {
        if (fechaInicial.isAfter(fechaFinal)) {
            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser posterior a la fecha final");
        }
    }
    private boolean estaDentroDelRango(LocalDate fechaVenta,
                                  LocalDate fechaInicial,
                                  LocalDate fechaFinal) {

        return !fechaVenta.isBefore(fechaInicial)
                && !fechaVenta.isAfter(fechaFinal);
    }
    
    public BigDecimal totalEntre(LocalDate fechaInicial, LocalDate fechaFinal) {
        validarRango(fechaInicial, fechaFinal);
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
        validarRango(fechaInicial, fechaFinal);
        Map<String, Integer> unidadesPorCodigo = new HashMap<>();
        Map<String, String> nombrePorCodigo = new HashMap<>();

        for (Venta venta : ventas) {
            if (!estaDentroDelRango(venta.getFecha(), fechaInicial, fechaFinal)) {
                continue;
            }
            String codigo = venta.getProducto().getCodigo();
            nombrePorCodigo.putIfAbsent(codigo, venta.getProducto().getNombre());
            unidadesPorCodigo.merge(codigo, venta.getCantidad(), Integer::sum);
        }

        return unidadesPorCodigo.entrySet().stream()
                .map(e -> new ProductoMasVendido(nombrePorCodigo.get(e.getKey()), e.getValue()))
                .sorted(Comparator.comparingInt(ProductoMasVendido::unidades).reversed()
                        .thenComparing(ProductoMasVendido::nombre))
                .limit(5)
                .toList();
    }
}