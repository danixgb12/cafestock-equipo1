/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafestock.servicio;

/**
 *
 * @author ajofl
 */
public class ReposicionServicio {
    
    public void validarDias(int dias){
        // Validar que los días estén dentro del rango permitido.
        if (dias < 1 || dias > 30) {
            throw new IllegalArgumentException(
                    "Los días deben estar entre 1 y 30.");
        }
    }
}
