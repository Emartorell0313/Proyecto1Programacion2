/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author eduar
 */
public class LogPartida {
    
    String username;
    String mensaje;
    long timestamp;

    public LogPartida(String username, String mensaje) {
        this.username = username;
        this.mensaje = mensaje;
        this.timestamp = System.currentTimeMillis();
    }
}
