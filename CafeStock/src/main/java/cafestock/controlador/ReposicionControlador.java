/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cafestock.controlador;

import cafestock.modelo.Producto;
import cafestock.modelo.Venta;
import cafestock.modelo.SugerenciaReposicion;
import cafestock.servicio.ProductoServicio;
import cafestock.servicio.VentaServicio;
import cafestock.servicio.ReposicionServicio;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReposicionControlador {

    private final ProductoServicio productos;
    private final VentaServicio ventas;
    private final ReposicionServicio reposicion =
            new ReposicionServicio();

    public ReposicionControlador(ProductoServicio productos,
            VentaServicio ventas) {

        this.productos = productos;
        this.ventas = ventas;
    }

    public List<SugerenciaReposicion> calcular(int dias) {

        reposicion.validarDias(dias);

        LocalDate hoy = LocalDate.now();
        List<Venta> historial = ventas.listar();

        List<SugerenciaReposicion> resultados = new ArrayList<>();

        for (Producto producto : productos.listar()) {

            int vendidas = reposicion.contarUnidadesVendidas(
                    historial, producto, hoy);

            int sugeridas = reposicion.calcularSugerencia(
                    historial, producto, hoy, dias);

            resultados.add(new SugerenciaReposicion(
                    producto.getCodigo(),
                    producto.getNombre(),
                    producto.getStock(),
                    vendidas,
                    sugeridas));
        }

        return resultados;
    }
}
