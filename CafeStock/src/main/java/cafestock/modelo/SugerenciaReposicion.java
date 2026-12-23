/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafestock.modelo;

public record SugerenciaReposicion(
        String codigo,
        String nombre,
        int stockActual,
        int unidadesVendidas,
        int unidadesSugeridas) {
}
