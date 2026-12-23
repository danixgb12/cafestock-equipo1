/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cafestock.servicio;

import cafestock.modelo.Producto;
import cafestock.modelo.Venta;
import java.time.LocalDate;
import java.util.List;

public class ReposicionServicio {

    public void validarDias(int dias) {
        if (dias < 1 || dias > 30) {
            throw new IllegalArgumentException(
                    "Los días deben estar entre 1 y 30.");
        }
    }

    public int calcularSugerencia(List<Venta> ventas,
            Producto producto, LocalDate fechaReferencia, int dias) {

        validarDias(dias);

        int unidadesVendidas = contarUnidadesVendidas(
                ventas, producto, fechaReferencia);

        // Cálculo entero sin errores de precisión decimal.
        int necesario = unidadesVendidas * dias
                - 7 * producto.getStock();

        return Math.max(0, Math.floorDiv(necesario + 6, 7));
    }

    public int contarUnidadesVendidas(List<Venta> ventas,
            Producto producto, LocalDate fechaReferencia) {

        LocalDate inicio = fechaReferencia.minusDays(6);
        int unidadesVendidas = 0;

        for (Venta venta : ventas) {
            if (venta.getProducto().getCodigo()
                    .equalsIgnoreCase(producto.getCodigo())
                    && !venta.getFecha().isBefore(inicio)
                    && !venta.getFecha().isAfter(fechaReferencia)) {

                unidadesVendidas += venta.getCantidad();
            }
        }

        return unidadesVendidas;
    }
}