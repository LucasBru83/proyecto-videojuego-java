package org.ayed;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.Catalogo;

/**
 * Fabrica un tablero enemigo acorde al nivel de combate en el que se encuentra la partida.
 * Metodo: Determinista.
 * Posicion filas enemigas: Filas [0,3]
 * 
 * Con esta perspectiva solo necesitamos guardar el numeroCombate para rearmar deterministicamente
 * el enemigo de ese combate. (Decision de diseño).
 */
public class FabricaEnemigos {
	private static final int FILAS_TABLERO = 8;
	private static final int COLUMNAS_TABLERO = 8;
	private static final int COMBATE_INICIAL = 1;
	private static final int COMBATE_MAXIMO = 10;
	
	/**
	 * Agrega un enemigo al tablero a partir del catálogo.
	 *
	 * @param tablero   Tablero destino.
	 * @param catalogo  Catálogo con los campeones disponibles.
	 * @param nombre    Nombre del campeon enemigo.
	 * @param estrellas Estrellas deseadas, entre 1 y 3.
	 * @param fila      Fila de la celda (0..3).
	 * @param columna   Columna de la celda (0..7).
	 */
	private void agregarEnemigo(Tablero tablero, Catalogo catalogo, String nombre, int estrellas, int fila, int columna) {
		Campeon campeon = new Campeon(catalogo.obtener(nombre));
		for (int i = 1; i < estrellas; i++)
			campeon.subirEstrella();
		tablero.colocar(fila, columna, campeon);
	}
	
	/**
	 * Crea el tablero para que el "enemigo" de cada combate genere sus campeones.
	 * @param numeroCombate combate
	 * @param catalogo catalogo de campeones disponibles
	 * @return el tablero inicializado (vacio)
	 */
    public Tablero crearTablero(int numeroCombate, Catalogo catalogo) {
        Tablero tablero = new Tablero(FILAS_TABLERO, COLUMNAS_TABLERO);
        colocarEnemigos(tablero, numeroCombate, catalogo);
        return tablero;

    }
    
    /**
     * Segun el combateActual coloca enemigos acordes a ese nivel de combate.
     * 
     * [Combate] - [Campeones (fila, columna)]. - Sinergias Activas.
     * 	1	Garen★1 (0,0).	Sin Sinergias activas.
	 *	2	Garen★1 (0,0), Nidalee★1 (1,2).	Sin Sinergias activas.
	 *	3	Garen★1 (0,0), Blitzcrank★1 (0,7), Nidalee★1 (1,2). Sinergia activa:	GUARDIA (2)
	 *	4	Los anteriores + Ahri★1 (2,1). Sinergia activa:	GUARDIA (2)
	 *	5	Garen★1 (0,0), Blitzcrank★1 (0,7), Nidalee★1 (1,2), Draven★1 (1,4), Yasuo★1 (1,6). Sinergias activas:	GUARDIA (2), ASESINO (3)
	 *	6	Los 5 anteriores + Ahri★1 (2,1).	idem
	 *	7	Los 6 anteriores + Veigar★1 (2,3).	idem
	 *	8	Los 7 anteriores + Lux★1 (2,5).	idem
	 *	9	Mismos 8, con Nidalee, Draven y Yasuo en ★2. Sinergias activas:	GUARDIA (2), ASESINO (3)
	 *	10	Los 8 anteriores + Annie★2 (2,7), manteniendo Nidalee/Draven/Yasun en ★2. Sinergias activas:	GUARDIA (2), ASESINO (3), MAGO (4)
     * @param tablero
     * @param numeroCombate
     * @param catalogo
     */
    public void colocarEnemigos(Tablero tablero, int numeroCombate, Catalogo catalogo) {
        if (tablero == null || catalogo == null)
            throw new IllegalArgumentException("ERROR: Tablero o catálogo nulos");
        if (numeroCombate < COMBATE_INICIAL || numeroCombate > COMBATE_MAXIMO)
        	throw new IllegalArgumentException("ERROR: Combate inválido: " + numeroCombate);

        switch (numeroCombate)
        {
        	case 1:
        		agregarEnemigo(tablero, catalogo, "Garen", 1, 0, 0);
        		break;
        	case 2:
        		agregarEnemigo(tablero, catalogo, "Garen", 1, 0, 0);
        		agregarEnemigo(tablero, catalogo, "Nidalee", 1, 1, 2);
        		break;
        	case 3:
        		agregarEnemigo(tablero, catalogo, "Garen", 1, 0, 0);
        		agregarEnemigo(tablero, catalogo, "Blitzcrank", 1, 0, 7);
        		agregarEnemigo(tablero, catalogo, "Nidalee", 1, 1, 2);
        		break;
        	case 4:
        		agregarEnemigo(tablero, catalogo, "Garen", 1, 0, 0);
        		agregarEnemigo(tablero, catalogo, "Blitzcrank", 1, 0, 7);
        		agregarEnemigo(tablero, catalogo, "Nidalee", 1, 1, 2);
        		agregarEnemigo(tablero, catalogo, "Ahri", 1, 2, 1);
        		break;
        	case 5:
        		agregarEnemigo(tablero, catalogo, "Garen", 1, 0, 0);
        		agregarEnemigo(tablero, catalogo, "Blitzcrank", 1, 0, 7);
        		agregarEnemigo(tablero, catalogo, "Nidalee", 1, 1, 2);
        		agregarEnemigo(tablero, catalogo, "Draven", 1, 1, 4);
        		agregarEnemigo(tablero, catalogo, "Yasuo", 1, 1, 6);
        		break;
        	case 6:
        		agregarEnemigo(tablero, catalogo, "Garen", 1, 0, 0);
        		agregarEnemigo(tablero, catalogo, "Blitzcrank", 1, 0, 7);
        		agregarEnemigo(tablero, catalogo, "Nidalee", 1, 1, 2);
        		agregarEnemigo(tablero, catalogo, "Draven", 1, 1, 4);
        		agregarEnemigo(tablero, catalogo, "Yasuo", 1, 1, 6);
        		agregarEnemigo(tablero, catalogo, "Ahri", 1, 2, 1);
        		break;
        	case 7:
        		agregarEnemigo(tablero, catalogo, "Garen", 1, 0, 0);
        		agregarEnemigo(tablero, catalogo, "Blitzcrank", 1, 0, 7);
        		agregarEnemigo(tablero, catalogo, "Nidalee", 1, 1, 2);
        		agregarEnemigo(tablero, catalogo, "Draven", 1, 1, 4);
        		agregarEnemigo(tablero, catalogo, "Yasuo", 1, 1, 6);
        		agregarEnemigo(tablero, catalogo, "Ahri", 1, 2, 1);
        		agregarEnemigo(tablero, catalogo, "Veigar", 1, 2, 3);
        		break;
        	case 8:
        		agregarEnemigo(tablero, catalogo, "Garen", 1, 0, 0);
        		agregarEnemigo(tablero, catalogo, "Blitzcrank", 1, 0, 7);
        		agregarEnemigo(tablero, catalogo, "Nidalee", 1, 1, 2);
        		agregarEnemigo(tablero, catalogo, "Draven", 1, 1, 4);
        		agregarEnemigo(tablero, catalogo, "Yasuo", 1, 1, 6);
        		agregarEnemigo(tablero, catalogo, "Ahri", 1, 2, 1);
        		agregarEnemigo(tablero, catalogo, "Veigar", 1, 2, 3);
        		agregarEnemigo(tablero, catalogo, "Lux", 1, 2, 5);
        		break;
        	case 9:
        		agregarEnemigo(tablero, catalogo, "Garen", 1, 0, 0);
        		agregarEnemigo(tablero, catalogo, "Blitzcrank", 1, 0, 7);
        		agregarEnemigo(tablero, catalogo, "Nidalee", 2, 1, 2);
        		agregarEnemigo(tablero, catalogo, "Draven", 2, 1, 4);
        		agregarEnemigo(tablero, catalogo, "Yasuo", 2, 1, 6);
        		agregarEnemigo(tablero, catalogo, "Ahri", 1, 2, 1);
        		agregarEnemigo(tablero, catalogo, "Veigar", 1, 2, 3);
        		agregarEnemigo(tablero, catalogo, "Lux", 1, 2, 5);
        		break;
        	case 10:
        		agregarEnemigo(tablero, catalogo, "Garen", 1, 0, 0);
        		agregarEnemigo(tablero, catalogo, "Blitzcrank", 1, 0, 7);
        		agregarEnemigo(tablero, catalogo, "Nidalee", 2, 1, 2);
        		agregarEnemigo(tablero, catalogo, "Draven", 2, 1, 4);
        		agregarEnemigo(tablero, catalogo, "Yasuo", 2, 1, 6);
        		agregarEnemigo(tablero, catalogo, "Ahri", 1, 2, 1);
        		agregarEnemigo(tablero, catalogo, "Veigar", 1, 2, 3);
        		agregarEnemigo(tablero, catalogo, "Lux", 1, 2, 5);
        		agregarEnemigo(tablero, catalogo, "Annie", 2, 2, 7);
        		break;
        	default:
        		throw new IllegalArgumentException("ERROR: Combate inválido: " + numeroCombate);
        }
    }
}