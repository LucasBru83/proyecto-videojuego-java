package org.ayed.tft.combate;

import org.ayed.tft.campeon.Campeon;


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


	/**
	 * Constructor de EventoCombate.
	 *
	 * @param atacante      Combatiente que ataca. No puede ser nulo.
	 * @param objetivo      Combatiente atacado. No puede ser nulo.
	 * @param danio         Daño real aplicado. No puede ser negativo.
	 * @param objetivoMurio true si el objetivo quedó sin vida durante el cliclo registrado.
	 * @throws IllegalArgumentException si algún combatiente es nulo o el daño es negativo.
	 */
	public EventoCombate(Combatiente atacante, Combatiente objetivo, int danio, boolean objetivoMurio) {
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
	}

	public void informarCombate() {
		Campeon campeonAtacante = atacante.obtenerCampeon();
		String nombreAtacante = campeonAtacante.obtenerNombre();
		int estrellasAtacante = campeonAtacante.obtenerEstrellas();
		
		Campeon campeonObjetivo = objetivo.obtenerCampeon();
		String nombreObjetivo = objetivo.obtenerCampeon().obtenerNombre();
		int estrellasObjetivo = campeonObjetivo.obtenerEstrellas();
		
		System.out.println("[COMBATE]: " +
				nombreAtacante +
				" (" + estrellasAtacante + ")" + 
				" vs " + nombreObjetivo +
				" (" + estrellasObjetivo + ")" +
				"DANIO REAL:" + this.danio);
	}
	
	// Getters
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
}
