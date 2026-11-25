package org.ayed.tft.tablero;

/**
 * Clase Vértice de un grafo que representa una posicion en el tablero.
 * La clase reescribe hashCode y equals para que una casilla con la misma fila y misma columna
 * representen la misma instancia de objeto.
 */
public final class Casilla {
    private final int fila;
    private final int columna;

    /**
     * Constructor del vértice casilla.
     * @param fila fila del tablero
     * @param columna columna del tablero
     */
    public Casilla(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    /**
     * Obtener la posicion fila del objeto
     * @return fila
     */
    public int obtenerFila() {
        return this.fila;
    }

    /**
     * Obtener la posicicon columna del objeto
     * @return columna
     */
    public int obtenerColumna() {
        return this.columna;
    }

    /**
     * Calcula la distancia Manhattan d(a, b) =|a2 - a1| + |b2 - b1|, a = el vertice instanciado y b el parametro
     * @param otra otro vertice
     * @return la distancia
     */
    public int distanciaManhattan(Casilla otra) {
        return Math.abs(this.fila - otra.fila) + Math.abs(this.columna - otra.columna);
    }
    
    
    /**
     * Validacion de casillas segun su posicion.
     * @param filas las filas del tablero
     * @param columnas columnas del tablero
     * @return true si esta dentro del rango permitido, false de lo contrario.
     */
    public boolean estaDentro(int filas, int columnas)
    {
    	boolean estaDentro = true;
    	if (0 > this.fila || this.fila >= filas)
    		estaDentro = false;
    	else if (0 > this.columna || this.columna >= columnas)
    		estaDentro = false;
    	
    	return estaDentro;
    }

    /**
     * Compara los dos campos y devuelve true si son iguales (Estan parados en el mismo vertice)
     */
    @Override
    public boolean equals(Object otro) {
    	boolean equals = true;
    	Casilla casilla;
    	
        if (this != otro && !(otro instanceof Casilla))
        	equals = false;
        else
        {
        	casilla = (Casilla) otro;
        	equals = this.fila == casilla.fila && this.columna == casilla.columna;
        }

        return equals;
    }

    /**
     * Devuelve el hash de la instancia
     * 
     * 11 --> Primer primo elegido > 7
     */
    @Override
    public int hashCode() {
        int resultado = Integer.hashCode(this.fila);
        resultado = 11 * resultado + Integer.hashCode(this.columna);
        return resultado;
    }

    /**
     * searializacion de la posicion
     * 
     */
    @Override
    public String toString() {
        return "(" + this.fila + ", " + this.columna + ")";
    }
}
