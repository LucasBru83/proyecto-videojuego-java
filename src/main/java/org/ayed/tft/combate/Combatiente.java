package org.ayed.tft.combate;

import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.tablero.Casilla;

/**
 * Clase utilizada para referenciar a los campeones del tablero para el combate.
 * Es decir:
 * cuando agrego un campeon al tablero se crea una nueva clase Combatiente para ese campeon.
 */
public class Combatiente {
	private Campeon campeon;
	private boolean esAliado;
	private int proximoCiclo;
	private Combatiente objetivo;
	private Casilla posicion;
	
	
	/**
	 * Constructor de combatiente
	 * @param campeon referencia a campeon en el tablero
	 * @param esAliado true si false no
	 */
	public Combatiente(Campeon campeon, boolean esAliado) {
		this.campeon = campeon;
		this.esAliado = esAliado;
		this.proximoCiclo = campeon.obtenerEstadistica(Estadistica.CADENCIA);
		this.objetivo = null;
		this.posicion = null;
	}
	
	/**
	 * Devuelve la casilla asignada al campeon.
	 * @return la casilla perteneciente al campeon.
	 */
	public Casilla obtenerPosicion() {
		return this.posicion;
	}
	
	/**
	 * Modifica el atributo posicion con el parametro.
	 * @param posicion posicion del combatiente en el tablero
	 */
	public void insertarPosicion(Casilla posicion) {
		this.posicion = posicion;
	}
	
	/**
	 * Obtiene el objetivo al que apunta ese campeón, si no tiene objetivo devuelve Null.
	 * @return Campeon objetivo o null
	 */
	public Combatiente obtenerObjetivo() {
		return this.objetivo;
	}
	
	/**
	 * Modifica el objetivo del campeón.
	 */
	public void insertarObjetivo(Combatiente campeon) {
		this.objetivo = campeon;
	}
	/**
	 * obtiene el campeon que hace referencia este combatiente.
	 * @return
	 */
	public Campeon obtenerCampeon() {
		return this.campeon;
	}
	
	/**
	 * obtiene si es aliado true false de lo contrario
	 * @return esAliado
	 */
	public boolean esAliado() {
		return this.esAliado;
	}
	
	/**
	 * obtiene el proximo ciclo a actuar (cola de combate)
	 * @return int
	 */
	public int obtenerProximoCiclo() {
		return this.proximoCiclo;
	}
	
	/**
	 * 
	 * @param campeon
	 */
	@SuppressWarnings("unused")
	public void insertarCampeon(Campeon campeon) {
		if (campeon != null)
			this.campeon = campeon;
	}
	
	/**
	 * modificar valor esAliado
	 * @param esAliado
	 */
	@SuppressWarnings("unused")
	public void insertarAliado(boolean esAliado) {

			this.esAliado = esAliado;
	}
	
	/**
	 * Modificar el valor de proximoCiclo
	 * @param cantidadFinal
	 */
	public void insertarProximoCiclo(int cantidadFinal) {
		if (cantidadFinal >= 0)
			this.proximoCiclo = cantidadFinal;
	}
}
