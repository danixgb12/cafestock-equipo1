/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafestock.servicio;
import cafestock.modelo.Venta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
/**
 *
 * @author ajofl
 */
public class ReporteVentas {
    
    private final List<Venta> ventas;

    public ReporteVentas(List<Venta> ventas) {
        this.ventas = ventas;
    }

    public BigDecimal totalEntre(LocalDate fechaInicial, LocalDate fechaFinal){

        BigDecimal total = new BigDecimal("0.00");

        for (Venta venta : ventas) {

            LocalDate fechaVenta = venta.getFecha();

            if (!fechaVenta.isBefore(fechaInicial)
                    && !fechaVenta.isAfter(fechaFinal)) {

                total = total.add(venta.getTotal());
            }
        }

        return total;
    }
}
