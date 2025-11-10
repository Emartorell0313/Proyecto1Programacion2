/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author eduar
 */

public interface Almacenamiento {
    
    boolean existeUsuario(String usuario);
    boolean validarLogin(String usuario, String password);
    boolean agregarJugador(String usuario, String password, int puntosIniciales, boolean activo);
    boolean cambiarPassword(String usuario, String passActual, String passNueva);
    boolean eliminarJugador(String usuario, String passActual);
    String obtenerFechaIngreso(String usuario);
    Integer obtenerPuntos(String usuario);
    Boolean estaActivo(String usuario);
    String[] rankingJugadores(); // "pos - usuario - puntos"
    String[] logsDe(String usuario); // últimos logs del usuario
    void agregarLog(String usuario, String mensaje);
    void sumarPuntos(String usuario, int puntos);
   

}
