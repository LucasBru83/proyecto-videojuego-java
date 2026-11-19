package org.ayed;

import org.ayed.tft.combate.Resultado;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.objeto.Combinador;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.tienda.Catalogo;

/**
 * Sesión de una partida en juego. (jugador vs enemigos determinados (hardcodeados)).
 * 
 */
public class Partida {
	private Ejercito ejercito;
	private Catalogo catalogo;
	private Combinador combinador;
	private RNG rng;
	private FabricaEnemigos fabricaEnemigos;
	private int combateActual;
	private Resultado estadoAnterior;
	
	
	
}
