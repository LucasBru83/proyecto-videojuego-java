package org.ayed.tft.tablero;

import org.ayed.tda.matriz.Matriz;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;

/**
 * Tablero de combate.
 * <p>
 * Es una grilla rectangular en la que cada celda aloja a lo sumo un campeón.
 */
public class Tablero {
	private int cantidadCeldasOcupadas;
	private final int CANTIDAD_INICIAL = 0;
	private int cantidadFilas;
	private int cantidadColumnas;
	private Matriz<Campeon> tablero;
    /**
     * Constructor de Tablero.
     *
     * @param filas    Cantidad de filas.
     *                 Debe ser mayor a cero.
     * @param columnas Cantidad de columnas.
     *                 Debe ser mayor a cero.
     * @throws IllegalArgumentException si alguna dimensión no es mayor a cero.
     */
    public Tablero(int filas, int columnas) {
    	if (filas < 1 || columnas < 1)
    		throw new IllegalArgumentException("ERROR: Parametros inválidos en la creación del tablero");
    	this.cantidadCeldasOcupadas = this.CANTIDAD_INICIAL;
    	this.cantidadFilas = filas;
    	this.cantidadColumnas = columnas;
    	this.tablero = new Matriz<>(this.cantidadFilas, this.cantidadColumnas);
    }

    /**
     * Coloca un campeón en la celda indicada.
     *
     * @param fila    Fila de la celda. Debe estar entre 0 y obtenerFilas() - 1.
     * @param columna Columna de la celda. Debe estar entre 0 y obtenerColumnas() - 1.
     * @param campeon Campeón a colocar.
     *                No puede ser nulo.
     * @throws IllegalArgumentException  si el campeón es nulo.
     * @throws PosicionInvalidaException si la celda está fuera del tablero.
     * @throws EspacioOcupadoException   si la celda ya aloja un campeón.
     */
    public void colocar(int fila, int columna, Campeon campeon) {

    	if (campeon == null)
    		throw new IllegalArgumentException("ERROR: El campeon es nulo");
    	if (0 > fila ||
    		fila >= obtenerFilas() ||
    		0 > columna ||
    		columna >= obtenerColumnas()
    		)
    		throw new PosicionInvalidaException("ERROR: Posicion invalida");
    	if (this.tablero.elemento(fila, columna) != null)
    		throw new EspacioOcupadoException("ERROR: Espacio ocupado");
    	

    	this.tablero.asignar(fila, columna, campeon);
    	cantidadCeldasOcupadas++;

    }

    /**
     * Obtiene el campeón que ocupa la celda indicada, sin quitarlo.
     *
     * @param fila    Fila de la celda. Debe estar entre 0 y obtenerFilas() - 1.
     * @param columna Columna de la celda. Debe estar entre 0 y obtenerColumnas() - 1.
     * @return el campeón en esa celda, o null si está vacía.
     * @throws PosicionInvalidaException si la celda está fuera del tablero.
     */
    public Campeon obtener(int fila, int columna) {
    	
    	if (0 > fila ||
        	fila >= obtenerFilas() ||
        	0 > columna ||
        	columna >= obtenerColumnas()
        	)
        	throw new PosicionInvalidaException("ERROR: Posicion invalida");
    	
    	
        return this.tablero.elemento(fila, columna);
    }

    /**
     * Quita el campeón que ocupa la celda indicada, dejándola vacía.
     *
     * @param fila    Fila de la celda. Debe estar entre 0 y obtenerFilas() - 1.
     * @param columna Columna de la celda. Debe estar entre 0 y obtenerColumnas() - 1.
     * @return el campeón que ocupaba esa celda.
     * @throws PosicionInvalidaException si la celda está fuera del tablero o está vacía.
     */
    public Campeon quitar(int fila, int columna) {
    	
    	if (0 > fila ||
        	fila >= obtenerFilas() ||
        	0 > columna ||
        	columna >= obtenerColumnas() ||
        	cantidadCeldasOcupadas == 0
        	)
        	throw new PosicionInvalidaException("ERROR: Posicion invalida");
    	
    	Campeon aux = this.tablero.elemento(fila, columna);
    	if (aux == null)
    		throw new PosicionInvalidaException("ERROR: La posicion esta vacia");
    	
    	this.tablero.asignar(fila, columna, null);
    	cantidadCeldasOcupadas--;
    	
        return aux;
    }
    
    
    /**
     * Limpia las celdas del tablero para dejarlas todas en null
     */
    public void limpiar () {
    	for (int i = 0; i < this.cantidadFilas; i++)
    		for (int j = 0; j < this.cantidadColumnas; j++)
    			this.tablero.asignar(i, j, null);
    	this.cantidadCeldasOcupadas = 0;
    }

    /**
     * Mueve un campeón de una celda a otra.
     * <p>
     * La celda de origen queda vacía y la de destino pasa a alojar al campeón.
     *
     * @param filaOrigen     Fila de origen. Debe estar dentro del tablero y estar ocupada.
     * @param columnaOrigen  Columna de origen. Debe estar dentro del tablero.
     * @param filaDestino    Fila de destino. Debe estar dentro del tablero.
     * @param columnaDestino Columna de destino. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException si alguna celda está fuera del tablero o la de
     *                                   origen está vacía.
     * @throws EspacioOcupadoException   si la celda de destino ya aloja un campeón.
     */
    public void mover(int filaOrigen, int columnaOrigen, int filaDestino, int columnaDestino) {

    	
    	if (0 > filaOrigen ||
            filaOrigen >= obtenerFilas() ||
            0 > columnaOrigen ||
            columnaOrigen >= obtenerColumnas() ||
            cantidadCeldasOcupadas == 0
            )
            	throw new PosicionInvalidaException("ERROR: Posicion ORIGEN invalida");
    	if (0 > filaDestino ||
            	filaDestino >= obtenerFilas() ||
            	0 > columnaDestino ||
            	columnaDestino >= obtenerColumnas()
            	)
            	throw new PosicionInvalidaException("ERROR: Posicion invalida");
    	
    	Campeon espacioDestino = this.tablero.elemento(filaDestino, columnaDestino);
    	
    	if (espacioDestino != null)
    		throw new EspacioOcupadoException("ERROR: El espacio destino esta ocupado");
    	
    	Campeon espacioOrigen = this.tablero.elemento(filaOrigen, columnaOrigen);
    	if (espacioOrigen == null)
    		throw new PosicionInvalidaException("ERROR: Posicion origen esta vacia");
    	
    	this.tablero.asignar(filaDestino, columnaDestino, espacioOrigen);
    	this.tablero.asignar(filaOrigen, columnaOrigen, null);
    }

    /**
     * Obtiene la cantidad de filas del tablero.
     *
     * @return la cantidad de filas.
     */
    public int obtenerFilas() {
        return this.cantidadFilas;
    }

    /**
     * Obtiene la cantidad de columnas del tablero.
     *
     * @return la cantidad de columnas.
     */
    public int obtenerColumnas() {
        return this.cantidadColumnas;
    }

    /**
     * Obtiene la cantidad de campeones que hay sobre el tablero.
     *
     * @return la cantidad de celdas ocupadas.
     */
    public int obtenerCantidad() {

        return this.cantidadCeldasOcupadas;
    }
}
