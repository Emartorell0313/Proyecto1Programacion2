/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author eduar
 */

public abstract class Piezas {
    
    protected String nombre;
    protected int posX;
    protected int posY;
    protected char color;
    protected int ataque;
    protected int vida;
    protected int escudo;
    protected boolean viva;

    public Piezas(String nombre, int posX, int posY, char color, int ataque, int vida, int escudo) {
        this.nombre = nombre;
        this.posX = posX;
        this.posY = posY;
        this.color = color;
        this.ataque = ataque;
        this.vida = vida;
        this.escudo = escudo;
        this.viva = true;
    }

    public int getPosX() {
        return posX;
    }

    public int getPosY() {
        return posY;
    }

    public int getAtaque() {
        return ataque;
    }

    public int getVida() {
        return vida;
    }

    public int getEscudo() {
        return escudo;
    }

    public void setVida(int vida) {
        this.vida = vida;
    }

    public String getNombre() {
        return nombre;
    }

    public void setEscudo(int escudo) {
        this.escudo = escudo;
    }

    public char getColor() {
        return color;
    }
    
    
    
    // Metodo para moverse 1 casilla
    public boolean movimientoBasico(int nuevaX, int nuevaY) {
        int dx = Math.abs(nuevaX - posX);
        int dy = Math.abs(nuevaY - posY);

        if ((dx <= 1 && dy <= 1) && !(dx == 0 && dy == 0)) {
            return true;
        } else {
            return false;
        }
    }

    // Metodo para atacar a otra pieza
    public void atacar(Piezas enemigo) {
        if (enemigo != null && enemigo.viva) {
            enemigo.recibirDanio(this.ataque);
        }
    }

    // Metodo para recibir daño
    public void recibirDanio(int danio) {
        if (escudo > 0) {
            escudo = escudo - danio;
            if (escudo < 0) {
                vida = vida + escudo; 
                escudo = 0;
            }
        } else {
            vida = vida - danio;
        }

        if (vida <= 0) {
            viva = false;
        }
    }

    // Verificar si la pieza sigue viva
    public boolean estaViva() {
        return viva;
    }

    // Saber si es aliada o enemiga
    public boolean esAliada(Piezas otra) {
        if (otra != null && this.color == otra.color) {
            return true;
        } else {
            return false;
        }
    }


    public abstract boolean puedeMover(int nuevaX, int nuevaY, Piezas[][] tablero);
    public abstract boolean ejecutarEspecial(Piezas[][] tablero);

    public final String etiquetaSimple() {
        return nombre + "(" + color + ")";
    }



}