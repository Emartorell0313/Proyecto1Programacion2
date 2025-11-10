/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author eduar
 */

public class Vampiro extends Piezas {

    public Vampiro(int posX, int posY, char color){
        // nombre, x, y, color, ataque, vida, escudo (revisa que coincida con tu diseño)
        super("Vampiro", posX, posY, color, 3, 4, 5);
    }

    @Override
    public boolean puedeMover(int nuevaX, int nuevaY, Piezas[][] tablero) {
        // movimiento básico: una casilla a cualquier dirección
        if (!movimientoBasico(nuevaX, nuevaY)) {
            return false;
        }

        // límites del tablero
        if (nuevaX < 0 || nuevaX >= tablero[0].length || nuevaY < 0 || nuevaY >= tablero.length) {
            return false;
        }

        // solo a casilla vacía
        return tablero[nuevaY][nuevaX] == null;
    }

    /**
     * Ataque especial del vampiro:
     * - Solo a enemigo adyacente (8 direcciones).
     * - Quita 1 punto al objetivo.
     * - Vampiro recupera 1 punto de vida.
     */
    public boolean chuparSangre(Piezas objetivo) {
        if (objetivo == null || this.esAliada(objetivo) || !objetivo.estaViva()) {
            return false;
        }

        int dx = Math.abs(objetivo.posX - this.posX);
        int dy = Math.abs(objetivo.posY - this.posY);

        // debe estar en casilla adyacente
        if ((dx <= 1 && dy <= 1) && !(dx == 0 && dy == 0)) {
            objetivo.recibirDaño(1);  // le quita 1
            this.vida = this.vida + 1; // recupera 1
            return true;
        }

        return false;
    }

    // Implementación del especial para cuando se llame genéricamente ejecutarEspecial()
    @Override
    public boolean ejecutarEspecial(Piezas[][] tablero) {
        // busca algún enemigo adyacente y aplica chuparSangre al primero válido
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {

                if (dx == 0 && dy == 0) {
                    continue;
                }

                int x = posX + dx;
                int y = posY + dy;

                if (x >= 0 && x < tablero[0].length && y >= 0 && y < tablero.length) {
                    Piezas objetivo = tablero[y][x];

                    if (chuparSangre(objetivo)) {
                        System.out.println("Vampiro uso chupar sangre (+1 vida).");
                        return true;
                    }
                }
            }
        }

        System.out.println("No hay enemigos adyacentes para chupar sangre.");
        return false;
    }
}