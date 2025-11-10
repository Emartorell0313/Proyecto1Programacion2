/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author eduar
 */
public class Jugador {
    
    public String usuario;
    int puntos;
    String fechaIngreso;
    boolean activo;
    
    public Jugador(String user, int puntos, String fecha, boolean activo){
        this.usuario = user;
        this.puntos = puntos;
        this.fechaIngreso = fecha;
        this.activo = activo;
    }
    
}
