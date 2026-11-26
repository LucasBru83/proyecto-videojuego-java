package org.ayed;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.Catalogo;
import org.ayed.tft.combate.Combate;

/**
 * Sesión de una partida en juego. (jugador vs enemigos determinados (hardcodeados)).
 * 
 * Casos de fin de combate:
 *  GANAN_ALIADOS: suma oro y sube nivel (hasta 10) tambien en el combate 10; luego decide terminar o avanzar, como pide la consigna.
 *  EMPATE: avanza sin oro ni nivel; en combate 10 termina como ganada.
 *  GANAN_ENEMIGOS: termina sin avanzar.
 *  EN_CURSO: se ignora.
 */
public class Partida {
	private static final int CICLOS_MAXIMOS_COMBATE = 1000;
	private static final int ORO_POR_VICTORIA = 3;
	private static final int ULTIMO_COMBATE = 10;
	private static final int NIVEL_MAXIMO = 10;
	
	
	private Ejercito ejercito;
	private Catalogo catalogo;
	private RNG rng;
	private FabricaEnemigos fabricaEnemigos;
	private int combateActual;
	private Resultado estadoAnterior;
	private boolean partidaTerminada;
	private boolean partidaGanada;
	
	/**
	 * Constructor de partida.
	 * @param catalogo catalogo de la partida.
	 * @param ejercito ejercito del jugador.
	 * @param rng aleatoriedad.
	 * @param fabricaEnemigos enemigos deterministas para cada combate.
	 * @throws IllegalArgumentException si algun parametro es nulo.
	 */
	public Partida(Catalogo catalogo, Ejercito ejercito, RNG rng, FabricaEnemigos fabricaEnemigos) {
		if (catalogo == null || ejercito == null || rng == null || fabricaEnemigos == null)
			throw new IllegalArgumentException("ERROR: Algun parametro es nulo al construir la partida");
		this.ejercito = ejercito;
		this.catalogo = catalogo;
		this.rng = rng;
		this.fabricaEnemigos = fabricaEnemigos;
		this.combateActual = ejercito.obtenerCombateActual();
		this.estadoAnterior = Resultado.EN_CURSO;
		this.partidaTerminada = false;
		this.partidaGanada = false;
	}
	
	/**
	 * Obtiene el combateActual.
	 * @return int
	 */
	public int obtenerCombateActual() {
		return this.combateActual;
	}
	
	/**
	 * obtiene el ejercito aliado.
	 * @return Ejercito
	 */
	public Ejercito obtenerEjercito() {
		return this.ejercito;
	}
	
	/**
	 * 
	 * @return
	 */
	public Resultado obtenerEstado() {
		return this.estadoAnterior;
	}
	
	/**
	 * Indica si la partida ya finalizó (por derrota o por completar el último combate).
	 * @return true si no se puede seguir combatiendo.
	 */

	public boolean estaTerminada() {
		return this.partidaTerminada;
	}
	
	/**
	 * Indica si la partida terminó con victoria.
	 * @return true si se completó el último combate como ganada.
	 */

	public boolean fueGanada() {
		return this.partidaGanada;
	}
	
	/**
	 * Prepara el tablero del combate actual con enemigos y aliados.
	 * <p>
	 * Los enemigos los aporta la fábrica para el combate actual; los aliados se
	 * copian desde las filas de la mitad del jugador del tablero del ejército.
	 *
	 * @return el tablero compartido listo para combatir.
	 */

	public Tablero prepararCombateActual() {
		Tablero tableroCompartido = this.fabricaEnemigos.crearTablero(this.combateActual, this.catalogo);
		int filas = this.ejercito.obtenerFilasDelTablero();
		int columnas = this.ejercito.obtenerColumnasDelTablero();
		Campeon campeonAliado = null;
		
		for (int i = filas / 2; i < filas; i++)
		{
			for (int j = 0; j < columnas; j++)
			{
				campeonAliado = this.ejercito.obtenerDelTablero(i, j);
				if (campeonAliado != null)
					tableroCompartido.colocar(i, j, campeonAliado);
			}
		}
		return tableroCompartido;
	}
	
	/**
	 * Ejecuta el combate correspondiente al numero actual y aplica sus consecuencias.
	 * <p>
	 * Al finalizar, reinicia los campeones aliados desplegados para limpiar vida,
	 * mana y bonificaciones de sinergia.
	 *
	 * @return el resultado del combate.
	 * @throws IllegalStateException si la partida ya termino.
	 */
	public Resultado ejecutarCombateActual() {
		if (estaTerminada())
			throw new IllegalStateException("ERROR: Se quiere ejecutar el comabte cuando la partida ya termino.");

		Tablero tablero = prepararCombateActual();
		Combate combate = new Combate(tablero, this.rng, CICLOS_MAXIMOS_COMBATE);
		Resultado resultado;

		try {
			resultado = new ConsolaCombate().ejecutar(combate);
		} finally {
			this.ejercito.reiniciarCampeonesDesplegados();
		}

		this.estadoAnterior = resultado;
		aplicarConsecuencias(resultado);
		return resultado;
	}
	
	/**
	 * Aplica las consecuencias del resultado del combate sobre el estado de la partida.
	 *
	 * @param resultado resultado devuelto por la consola de combate.
	 */
	private void aplicarConsecuencias(Resultado resultado) {
		switch (resultado)
		{
			case GANAN_ALIADOS:
				this.ejercito.agregarOro(ORO_POR_VICTORIA);
				if (this.ejercito.obtenerNivel() < NIVEL_MAXIMO)
					this.ejercito.subirNivel();

				if (this.combateActual == ULTIMO_COMBATE)
					terminarPartida(true);
				else
					avanzarCombate();
				break;

			case EMPATE:
				if (this.combateActual == ULTIMO_COMBATE)
					terminarPartida(true);
				else
					avanzarCombate();
				break;

			case GANAN_ENEMIGOS:
				terminarPartida(false);
				break;

			case EN_CURSO:
				break;
		}
	}
	
	/**
	 * Avanza al siguiente combate y sincroniza el número en el ejército.
	 */
	private void avanzarCombate() {
		this.combateActual++;
		this.ejercito.establecerCombateActual(this.combateActual);
	}
	
	/**
	 * Marca la partida como finalizada.
	 * @param ganada true si terminó como victoria.
	 */
	private void terminarPartida(boolean ganada) {
		this.partidaTerminada = true;
		this.partidaGanada = ganada;
		
		if (!ganada)
			this.ejercito.reiniciarEjercito();
	}


	
	
	
}
