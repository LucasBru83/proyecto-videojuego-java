package org.ayed.tft.combate;

import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;

public class Combatiente {
	private Campeon campeon;
	private boolean esAliado;
	private int proximoCiclo;
	
	public Combatiente(Campeon campeon, boolean esAliado) {
		this.campeon = campeon;
		this.esAliado = esAliado;
		this.proximoCiclo = campeon.obtenerEstadistica(Estadistica.CADENCIA);
	}
	
	public Campeon obtenerCampeon() {
		return this.campeon;
	}
	public boolean esAliado() {
		return this.esAliado;
	}
	public int obtenerProximoCiclo() {
		return this.proximoCiclo;
	}
	
	@SuppressWarnings("unused")
	public void insertarCampeon(Campeon campeon) {
		if (campeon != null)
			this.campeon = campeon;
	}
	@SuppressWarnings("unused")
	public void insertarAliado(boolean esAliado) {

			this.esAliado = esAliado;
	}
	
	public void insertarProximoCiclo(int cantidadFinal) {
		if (cantidadFinal >= 0)
			this.proximoCiclo = cantidadFinal;
	}
}
