/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author eduar
 */

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class SistemaJugadores implements Almacenamiento {

    private final int CAP;
    private final Jugador[] jugadores;
    private final String[] passwords; // Contraseñas en arreglo 1D

    private int count = 0;

    // Logs simples
    private final LogPartida[] logs;
    private int countLogs = 0;

    public SistemaJugadores(int capacidad) {
        this.CAP = capacidad;
        this.jugadores = new Jugador[CAP];
        this.passwords = new String[CAP];
        this.logs = new LogPartida[CAP * 5];
    }

    // Validación: password EXACTA de 5 caracteres, con al menos 1 carácter especial
    private boolean passwordValida(String p) {
        if (p == null || p.length() != 5) return false;
        boolean tieneEspecial = false;
        for (char c : p.toCharArray()) {
            if (!Character.isLetterOrDigit(c)) {
                tieneEspecial = true;
                break;
            }
        }
        return tieneEspecial;
    }

    private int indexOf(String username) {
        return indexOfRec(username, 0);
    }

    private int indexOfRec(String username, int idx) {
        if (idx >= count) {
            return -1;
        }
        if (jugadores[idx] != null && jugadores[idx].usuario.equalsIgnoreCase(username)) {
            return idx;
        }
        return indexOfRec(username, idx + 1);
    }

    @Override
    public boolean existeUsuario(String username) {
        return indexOf(username) != -1;
    }

    @Override
    public boolean validarLogin(String username, String password) {
        int idx = indexOf(username);
        if (idx == -1) return false;
        if (jugadores[idx] == null || !jugadores[idx].activo) return false;
        return passwords[idx].equals(password);
    }

    @Override
    public boolean agregarJugador(String username, String password, int puntosIniciales, boolean activo) {
        if (username == null || username.isBlank()) return false;
        if (existeUsuario(username)) return false;
        if (!passwordValida(password)) return false;
        if (count >= CAP) return false;

        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        jugadores[count] = new Jugador(username, puntosIniciales, fecha, activo);
        passwords[count] = password;
        count++;
        return true;
    }

    @Override
    public boolean cambiarPassword(String username, String actual, String nueva) {
        int idx = indexOf(username);
        if (idx == -1) return false;
        if (!passwords[idx].equals(actual)) return false;
        if (!passwordValida(nueva)) return false;
        passwords[idx] = nueva;
        return true;
    }

    @Override
    public boolean eliminarJugador(String username, String passwordConfirmacion) {
        int idx = indexOf(username);
        if (idx == -1) return false;
        if (!passwords[idx].equals(passwordConfirmacion)) return false;

        // Inactivar jugador (no borrar para mantener historial)
        jugadores[idx].activo = false;
        return true;
    }

    @Override
    public String obtenerFechaIngreso(String username) {
        int idx = indexOf(username);
        return (idx == -1) ? null : jugadores[idx].fechaIngreso;
    }

    @Override
    public Integer obtenerPuntos(String username) {
        int idx = indexOf(username);
        return (idx == -1) ? null : jugadores[idx].puntos;
    }

    @Override
    public Boolean estaActivo(String username) {
        int idx = indexOf(username);
        return (idx == -1) ? null : jugadores[idx].activo;
    }

    @Override
    public String[] rankingJugadores() {
        // Tomar jugadores activos y ordenar por puntos desc
        Jugador[] copia = Arrays.stream(jugadores, 0, count)
                .filter(j -> j != null && j.activo)
                .toArray(Jugador[]::new);

        Arrays.sort(copia, (a, b) -> Integer.compare(b.puntos, a.puntos));

        String[] salida = new String[copia.length];
        for (int i = 0; i < copia.length; i++) {
            salida[i] = (i + 1) + " - " + copia[i].usuario + " - " + copia[i].puntos;
        }
        return salida;
    }

    @Override
    public String[] logsDe(String username) {
        int total = contarLogsRec(username, countLogs - 1);
        String[] tmp = new String[total];
        llenarLogsRec(username, countLogs - 1, tmp, 0);
        return tmp;
    }

    @Override
    public void agregarLog(String username, String mensaje) {
        if (countLogs < logs.length) {
            logs[countLogs++] = new LogPartida(username, mensaje);
        }
    }

    private int contarLogsRec(String username, int idx) {
        if (idx < 0) {
            return 0;
        }
        int cuenta = contarLogsRec(username, idx - 1);
        if (logs[idx] != null && logs[idx].username.equalsIgnoreCase(username)) {
            cuenta++;
        }
        return cuenta;
    }

    private void llenarLogsRec(String username, int idx, String[] destino, int pos) {
        if (idx < 0 || pos >= destino.length) {
            return;
        }
        if (logs[idx] != null && logs[idx].username.equalsIgnoreCase(username)) {
            destino[pos] = logs[idx].mensaje;
            llenarLogsRec(username, idx - 1, destino, pos + 1);
        } else {
            llenarLogsRec(username, idx - 1, destino, pos);
        }
    }

    @Override
    public void sumarPuntos(String username, int puntos) {
        int idx = indexOf(username);
        if (idx == -1) {
            return;
        }
        jugadores[idx].puntos += puntos;
        if (jugadores[idx].puntos < 0) {
            jugadores[idx].puntos = 0;
        }
    }

    // Clase interna simple para jugadores
    private static class Jugador {
        String usuario;
        int puntos;
        String fechaIngreso;
        boolean activo;

        Jugador(String usuario, int puntos, String fechaIngreso, boolean activo) {
            this.usuario = usuario;
            this.puntos = puntos;
            this.fechaIngreso = fechaIngreso;
            this.activo = activo;
        }
    }

    // Clase interna simple para logs de partidas
    private static class LogPartida {
        String username;
        String mensaje;

        LogPartida(String username, String mensaje) {
            this.username = username;
            this.mensaje = mensaje;
        }
    }
}