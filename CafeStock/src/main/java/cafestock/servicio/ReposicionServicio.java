/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cafestock.servicio;

import cafestock.modelo.Producto;
import cafestock.modelo.Venta;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author ajofl
 */
public class ReposicionServicio {

    public void validarDias(int dias) {
        // Validar que los días estén dentro del rango permitido.
        if (dias < 1 || dias > 30) {
            throw new IllegalArgumentException(
                    "Los días deben estar entre 1 y 30.");
        }
    }

    public int calcularSugerencia(List<Venta> ventas,
            Producto producto, LocalDate fechaReferencia, int dias) {

        validarDias(dias);

        // Determinar el inicio del período de siete días.
        LocalDate inicio = fechaReferencia.minusDays(6);

        int unidadesVendidas = 0;

        // Contabilizar las ventas del producto dentro del período.
        for (Venta venta : ventas) {
            if (venta.getProducto().getCodigo().equalsIgnoreCase(producto.getCodigo())
                    && !venta.getFecha().isBefore(inicio)
                    && !venta.getFecha().isAfter(fechaReferencia)) {

                unidadesVendidas += venta.getCantidad();
            }
        }
        // Redondear la sugerencia de reposición hacia arriba.
               // Cálculo entero: ceil(necesario / 7) sin errores de decimales.
        int necesario = unidadesVendidas * dias - 7 * producto.getStock();
        return Math.max(0, Math.floorDiv(necesario + 6, 7));
    }
}
