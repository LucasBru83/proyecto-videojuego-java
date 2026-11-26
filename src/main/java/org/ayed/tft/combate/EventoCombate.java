package org.ayed.tft.combate;

import org.ayed.tft.tablero.Casilla;


/**
 * Registro unico de cada combate.
 * Guarda el atacante, el objetivo, el danio real que le hizo, si el objetivo murio y
 * de que bando es cada uno. 
 */
public class EventoCombate {
	private Combatiente atacante;
	private Combatiente objetivo;
	private int danio;
	private boolean objetivoMurio;
	private boolean atacanteAliado;
	private boolean objetivoAliado;
	private Casilla casillaOrigen;
	private Casilla casillaDestino;
	private boolean esMovimiento;
	private boolean habilidad;


	/**
	 * Constructor de EventoCombate para evento de atacar.
	 *
	 * @param atacante      Combatiente que ataca. No puede ser nulo.
	 * @param objetivo      Combatiente atacado. No puede ser nulo.
	 * @param danio         Daño real aplicado. No puede ser negativo.
	 * @param objetivoMurio true si el objetivo quedó sin vida durante el cliclo registrado.
	 * @throws IllegalArgumentException si algún combatiente es nulo o el daño es negativo.
	 */
	public EventoCombate(Combatiente atacante, Combatiente objetivo, int danio, boolean objetivoMurio, boolean habilidad) {
		if (atacante == null || objetivo == null)
			throw new IllegalArgumentException("ERROR: Combatientes nulos pasados por parametro a EventoCombate");
		if (danio < 0)
			throw new IllegalArgumentException("ERROR: El danio no puede ser negativo");

		this.atacante = atacante;
		this.objetivo = objetivo;
		this.danio = danio;
		this.objetivoMurio = objetivoMurio;
		this.atacanteAliado = atacante.esAliado();
		this.objetivoAliado = objetivo.esAliado();
		this.casillaOrigen = null;
		this.casillaDestino = null;
		this.esMovimiento = false;
		this.habilidad = habilidad;
	}
	
	/**
	 * Constructor de EventoCombate para evento de movimiento.
	 *
	 * @param combatiente Combatiente que se mueve hacia el objetivo.
	 * @param anterior casilla anterior.
	 * @param siguiente casilla a la que se movió el combatiente.
	 * @throws IllegalArgumentException si algún combatiente es nulo o las casillas son nulas.
	 */
	public EventoCombate(Combatiente combatiente, Combatiente objetivo, Casilla anterior, Casilla siguiente) {
		if (combatiente == null || objetivo == null || anterior == null || siguiente == null)
			throw new IllegalArgumentException("ERROR: Combatientes nulos pasados por parametro a EventoCombate");

		this.atacante = combatiente;
		this.objetivo = objetivo;
		this.danio = 0;
		this.objetivoMurio = false;
		this.atacanteAliado = atacante.esAliado();
		this.casillaOrigen = anterior;
		this.casillaDestino = siguiente;
		this.esMovimiento = true;
	}

	
	// Getters de todos los atributos (Solo informacion, registro, no es necesario setters)
	public boolean esMovimiento() {
		return this.esMovimiento;
	}
	
	public Casilla obtenerPosicionOrigen() {
		return this.casillaOrigen;
	}
	
	public Casilla obtenerPosicionDestino() {
		return this.casillaDestino;
	}
	
	public Combatiente obtenerAtacante() {
		return this.atacante;
	}

	public Combatiente obtenerObjetivo() {
		return this.objetivo;
	}

	public int obtenerDanio() {
		return this.danio;
	}

	public boolean objetivoMurio() {
		return this.objetivoMurio;
	}

	public boolean atacanteEsAliado() {
		return this.atacanteAliado;
	}

	public boolean objetivoEsAliado() {
		return this.objetivoAliado;
	}
	
	public boolean lanzoHabilidad() {
		return this.habilidad;
	}
}
