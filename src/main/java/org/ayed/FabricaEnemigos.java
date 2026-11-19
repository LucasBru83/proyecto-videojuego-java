package org.ayed;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.Catalogo;

/**
 * Fabrica un tablero enemigo acorde al nivel de combate en el que se encuentra la partida.
 * 
 * Posicion enemiga: Filas [0,3]
 * 
 * Con esta perspectiva solo necesitamos guardar el numeroCombate para rearmar deterministicamente
 * el enemigo de ese combate. (V.1)
 */
public class FabricaEnemigos {
	private final int COLUMNAS = 8;
	private final int FILAS = 8;
	
	
    public Tablero crearTablero(int numeroCombate, Catalogo catalogo) {
        Tablero tablero = new Tablero(COLUMNAS, FILAS);
        colocarEnemigos(tablero, numeroCombate, catalogo);
        return tablero;

    }
    
    public void colocarEnemigos(Tablero tablero, int numeroCombate, Catalogo catalogo) {
        if (tablero == null || catalogo == null)
            throw new IllegalArgumentException("ERROR: Tablero o catálogo nulos");

        switch (numeroCombate)
        {
            case 1:
                tablero.colocar(0, 0, new Campeon(catalogo.obtener("Garen")));
                break;
            default:
                throw new IllegalArgumentException("Combate inválido: " + numeroCombate);
        }
    }
}