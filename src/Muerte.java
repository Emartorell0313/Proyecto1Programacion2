/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author eduar
 */


public class Muerte extends Piezas {

    public Muerte(int posX, int posY, char color) {
        super("Muerte", posX, posY, color, 4, 5, 2);
    }

    @Override
    public boolean puedeMover(int nuevaX, int nuevaY, Piezas[][] tablero) {
        if (!movimientoBasico(nuevaX, nuevaY)) return false;
        if (nuevaX < 0 || nuevaX >= 6 || nuevaY < 0 || nuevaY >= 6) return false;
        return tablero[nuevaY][nuevaX] == null;
    }

    // Este no lo usamos directamente; las habilidades se manejan desde TableroPrueba
    @Override
    public boolean ejecutarEspecial(Piezas[][] tablero) {
        return false;
    }

    // ----- Lanza: ¿puede golpear (x,y)? -----
    public boolean puedeLanzarLanza(int x, int y, Piezas[][] tablero) {
        int dx = x - posX;
        int dy = y - posY;

        if (!((Math.abs(dx) == 2 && dy == 0) ||
              (dx == 0 && Math.abs(dy) == 2) ||
              (Math.abs(dx) == 2 && Math.abs(dy) == 2))) {
            return false;
        }

        int pasoX = Integer.signum(dx);
        int pasoY = Integer.signum(dy);

        int medioX = posX + pasoX;
        int medioY = posY + pasoY;

        if (x < 0 || x >= 6 || y < 0 || y >= 6) return false;
        if (tablero[medioY][medioX] != null) return false;

        Piezas objetivo = tablero[y][x];
        return objetivo != null && !this.esAliada(objetivo) && objetivo.estaViva();
    }

    public void aplicarLanza(int x, int y, Piezas[][] tablero) {
        Piezas objetivo = tablero[y][x];
        if (objetivo == null) return;
        objetivo.vida = objetivo.vida - 2; // ignora escudo
        if (objetivo.vida <= 0) {
            objetivo.viva = false;
            tablero[y][x] = null;
        }
    }

    // ----- Conjurar Zombie: ¿puede invocar en (x,y)? -----
    public boolean puedeInvocarZombieEn(int x, int y, Piezas[][] tablero) {
        if (x < 0 || x >= 6 || y < 0 || y >= 6) return false;
        if (tablero[y][x] != null) return false;

        // aquí lo dejamos adyacente a la Muerte
        int dx = Math.abs(x - posX);
        int dy = Math.abs(y - posY);
        return (dx <= 1 && dy <= 1) && !(dx == 0 && dy == 0);
    }

    public void invocarZombieEn(int x, int y, Piezas[][] tablero) {
        tablero[y][x] = new Zombie(x, y, this.color);
    }

    // ----- ZombieAttack: ¿puede hacer daño al enemigo en (x,y)? -----
    public boolean puedeZombieAttack(int ex, int ey, Piezas[][] tablero) {
        if (ex < 0 || ex >= 6 || ey < 0 || ey >= 6) return false;

        Piezas enemigo = tablero[ey][ex];
        if (enemigo == null || this.esAliada(enemigo) || !enemigo.estaViva()) return false;

        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;

                int zx = ex + dx;
                int zy = ey + dy;

                if (zx >= 0 && zx < 6 && zy >= 0 && zy < 6) {
                    Piezas z = tablero[zy][zx];
                    if (z instanceof Zombie && z.color == this.color && z.estaViva()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void aplicarZombieAttack(int ex, int ey, Piezas[][] tablero) {
        Piezas enemigo = tablero[ey][ex];
        if (enemigo == null) return;
        enemigo.recibirDanio(1);
        if (!enemigo.estaViva()) {
            tablero[ey][ex] = null;
        }
    }
}
