package org.ayed.tft.combate;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.conjunto.ConjuntoOrdenado;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.sinergia.CalculadorSinergias;
import org.ayed.tft.sinergia.ComparadorSinergia;
import org.ayed.tft.sinergia.Rasgo;
import org.ayed.tft.sinergia.SinergiaActiva;
import org.ayed.tft.tablero.BuscadorCamino;
import org.ayed.tft.tablero.Casilla;
import org.ayed.tft.tablero.Tablero;

/**
 * Combate entre los campeones desplegados sobre un tablero.
 * <p>
 * Al comenzar, los campeones de la mitad superior del tablero forman el bando
 * enemigo y los de la mitad inferior el bando aliado. Cada campeón conserva su
 * bando durante todo el combate, aunque se desplace a la otra mitad.
 * <p>
 * El combate avanza en ciclos discretos. Un campeón vuelve a actuar recién
 * cuando pasaron tantos ciclos como indica su cadencia, de modo que ningún
 * campeón puede quedar postergado indefinidamente.
 */
public class Combate {
	private ColaPrioridad<Combatiente> colaCombate;
	private VectorDinamico<Combatiente> campeonesDisponibles;
	private VectorDinamico<EventoCombate> memoriaCiclos;
	private ConjuntoOrdenado<SinergiaActiva> sinergiasAliadas;
	private ConjuntoOrdenado<SinergiaActiva> sinergiasEnemigas;
	private ConjuntoOrdenado<SinergiaActiva> todasSinergiasAliadas;
	private ConjuntoOrdenado<SinergiaActiva> todasSinergiasEnemigas;
	private boolean terminado = false;
	private int cicloActual;
	private Resultado resultado;
	private Tablero tablero;
	private RNG rng;
	private int ciclosMaximos;
	private BuscadorCamino buscadorCamino;
	
	
	// INICIALIZACION DEL COMBATE
    /**
     * Inicializar combate
     * (Agrega los campeones disponibles)
     */
    private void iniciarColaCombate()
    {
    	int cantidadCampeones = this.tablero.obtenerCantidad();
    	for (int i = 0; i < cantidadCampeones; i++)
    		this.colaCombate.agregar(this.campeonesDisponibles.obtener(i));
    	
    }
    
    /**
     * Calcula las sinergias antes de empezar cada combate (si las hay)
     */
    private void aplicarSinergias() {
        VectorDinamico<Campeon> aliados = new VectorDinamico<>();
        VectorDinamico<Campeon> enemigos = new VectorDinamico<>();
        Combatiente combatiente;
        
        for (int i = 0; i < this.campeonesDisponibles.tamanio(); i++)
        {
            combatiente = this.campeonesDisponibles.obtener(i);
            if (combatiente.esAliado())
                aliados.agregar(combatiente.obtenerCampeon());
            else
                enemigos.agregar(combatiente.obtenerCampeon());
        }
        
        Diccionario<Rasgo, Conjunto<String>> aportantesAliados = CalculadorSinergias.cantidadAportantes(aliados);
        Diccionario<Rasgo, Conjunto<String>> aportantesEnemigos = CalculadorSinergias.cantidadAportantes(enemigos);

        this.sinergiasAliadas =
                CalculadorSinergias.aplicar(aportantesAliados, aliados);
        this.sinergiasEnemigas =
                CalculadorSinergias.aplicar(aportantesEnemigos, enemigos);

        this.todasSinergiasAliadas =
                CalculadorSinergias.obtenerTotalSinergias(aportantesAliados);
        this.todasSinergiasEnemigas =
                CalculadorSinergias.obtenerTotalSinergias(aportantesEnemigos);
    }
    
    /**
     * reiniciar cada campeon (Devuelve al campeon a su estado inicial)
     * que haya en el tablero y lo agrega a campeones disponibles.
     */
    private void reiniciarTablero()
    {
    	int cantidadCampeones = this.tablero.obtenerCantidad();
    	int campeonesReiniciados = 0;
    	int i = 0, j;
    	int filas = this.tablero.obtenerFilas();
    	int columnas = this.tablero.obtenerColumnas();
    	
    	Campeon campeonIterando = null;
    	Combatiente combatiente = null;
    	Casilla posicion = null;
    	
    	while (i < filas && campeonesReiniciados < cantidadCampeones)
    	{
    		j = 0;
    		while (j < columnas && campeonesReiniciados < cantidadCampeones)
    		{
    			campeonIterando = this.tablero.obtener(i, j);
    			if (campeonIterando != null)
    			{
    				campeonIterando.reiniciar();
    				posicion = new Casilla(i, j);
    				
    				if (i < (filas / 2))
    					combatiente = new Combatiente(campeonIterando, false);
    				else
    					combatiente = new Combatiente(campeonIterando, true);
    				
    				combatiente.insertarPosicion(posicion);
    				
    				this.campeonesDisponibles.agregar(combatiente);
    				campeonesReiniciados++;
    			}
    			j++;
    		}
    		i++;
    	}
    }
    
    // Metodos auxiliares para el combate
    
    /**
     * Limpia el vector de eventos (registro de cada ciclo) para prepararlo a un nuevo ciclo.
     */
    private void limpiarCiclos() {
    	while (!memoriaCiclos.vacio())
    		memoriaCiclos.eliminar();
    }
    
    /**
     * 
     * @param combatiente combatiente que espera objetivo.
     * @return enemigo (Combatiente) o null si no hay.
     */
    private Combatiente obtenerEnemigoMasCercano(Combatiente combatiente) {
    	Combatiente candidatoAuxiliar = null;
    	Combatiente candidato = null;
    	int menorDistancia = Integer.MAX_VALUE;
    	int distanciaManhattan = 0;
    	for (int i = 0; i < this.campeonesDisponibles.tamanio(); i++)
    	{
    		candidatoAuxiliar = this.campeonesDisponibles.obtener(i);
    		if (candidatoAuxiliar.obtenerCampeon().estaVivo() && combatiente.esAliado() != candidatoAuxiliar.esAliado())
    		{
    			distanciaManhattan = combatiente.obtenerPosicion().distanciaManhattan(candidatoAuxiliar.obtenerPosicion());
    			if (distanciaManhattan < menorDistancia)
    			{
    				candidato = candidatoAuxiliar;
    				menorDistancia = distanciaManhattan;
    			}
    		}
    	}
    	
    	return candidato;
    }
    
    private Combatiente obtenerObjetivo(Combatiente combatiente) {
    	Combatiente objetivo = combatiente.obtenerObjetivo();
    	if (objetivo == null || !objetivo.obtenerCampeon().estaVivo())
    	{
    		objetivo = this.obtenerEnemigoMasCercano(combatiente);
    		combatiente.insertarObjetivo(objetivo);
    	}
    		
    	return objetivo;
    }
    
    /**
     * obtiene la cantidad de combatientes enemigos vivos
     * @return cantidadVivos int cantidad enemigos vivos
     */
    private int obtenerEnemigosVivos() {
    	int cantidadVivos = 0;
    	Combatiente combatiente = null;
    	for (int i = 0; i < this.campeonesDisponibles.tamanio(); i++)
    	{
    		combatiente = this.campeonesDisponibles.obtener(i);
    		if (!combatiente.esAliado() && combatiente.obtenerCampeon().estaVivo())
    			cantidadVivos++;
    	}
    	return cantidadVivos;
    }
    
    /**
    * obtiene la cantidad de combatientes enemigos vivos
    * @return cantidadVivos int cantidad enemigos vivos
    */
   private int obtenerAliadosVivos() {
	   	int cantidadVivos = 0;
	   	Combatiente combatiente = null;
	   	for (int i = 0; i < this.campeonesDisponibles.tamanio(); i++)
	   	{
	   		combatiente = this.campeonesDisponibles.obtener(i);
	   		if (combatiente.esAliado() && combatiente.obtenerCampeon().estaVivo())
	   			cantidadVivos++;
	   	}
	   	return cantidadVivos;
   }
   

   /**
    * Saca del tablero al campeon que murio.
    * @param campeon
    */
   	private void liberarCelda(Combatiente combatiente) {
       
       if (combatiente != null && combatiente.obtenerPosicion() != null)
       {
    	   this.tablero.quitar(combatiente.obtenerPosicion().obtenerFila(), combatiente.obtenerPosicion().obtenerColumna());
    	   combatiente.insertarPosicion(null);
       }
   	}
   	

   	/**
   	 * Mueve el combatiente que ataca una celda hacia el objetivo por el caminoMasCorto encontrado.
   	 * Si no existe camino, se queda quieto y no se registra nada.
   	 * @param combatiente combatiente que ataca.
   	 * @param objetivo combatiente atacado.
   	 */
   	private void moverHaciaObjetivo(Combatiente combatiente, Combatiente objetivo) {
   		final int POSICION_SIGUIENTE = 1;
   		Casilla posicionActual = combatiente.obtenerPosicion();
   		Casilla posicionObjetivo = objetivo.obtenerPosicion();
   		Casilla posicionSiguiente;
   		VectorDinamico<Casilla> caminoMasCorto = this.buscadorCamino.obtenerCaminoMasCorto(posicionActual, posicionObjetivo);
   		EventoCombate eventoMovimiento;
   		
   		if (caminoMasCorto != null && caminoMasCorto.tamanio() > 1)
   		{
   			posicionSiguiente = caminoMasCorto.obtener(POSICION_SIGUIENTE);
   			this.tablero.mover(posicionActual.obtenerFila(), posicionActual.obtenerColumna(), posicionSiguiente.obtenerFila(), posicionSiguiente.obtenerColumna());
   			combatiente.insertarPosicion(posicionSiguiente);
   			
   			eventoMovimiento = new EventoCombate(combatiente, objetivo, posicionActual, posicionSiguiente);
   			this.memoriaCiclos.agregar(eventoMovimiento);
   		}

   	}
   
   	/**
   	 * El combatiente ataca a su objetivo una vez y registra el suceso en EventoCombate.
   	 * Lo almacena con el numero de ciclo (indice) en el vector memoriaCiclo.
   	 * @param combatiente combatiente que ejerce el ataque.
   	 * @param objetivo combatiente atacado.
   	 */
   	private void atacarObjetivo(Combatiente combatiente, Combatiente objetivo) {
   		Campeon campeonCombatiente = combatiente.obtenerCampeon();
		Campeon campeonObjetivo = objetivo.obtenerCampeon();
		EventoCombate eventoCombate;
		int vidaAntes, vidaDespues, danio;
		boolean objetivoMuerto;
		boolean lanzoHabilidad = false;
		
		if (campeonCombatiente.obtenerEstadistica(Estadistica.MANA_MAXIMO) == campeonCombatiente.obtenerMana())
			lanzoHabilidad = true;
		
		vidaAntes = campeonObjetivo.obtenerVidaActual();
		
		campeonCombatiente.atacar(campeonObjetivo, rng);
	
		vidaDespues = campeonObjetivo.obtenerVidaActual();
		danio = vidaAntes - vidaDespues; // danio real
		objetivoMuerto = vidaAntes > 0 && !campeonObjetivo.estaVivo(); // derrota en el ciclo
		
		if (objetivoMuerto)
			liberarCelda(objetivo);
		

		// Registro del evento
		eventoCombate = new EventoCombate(combatiente, objetivo, danio, objetivoMuerto, lanzoHabilidad);
		this.memoriaCiclos.agregar(eventoCombate);
   	}
   	
   	/**
   	 * Orquestador de la accion que debe tomar el combatiente elegido de la cola de Combate.
   	 * @param combatiente combatiente a actuar.
   	 */
   	private void ejecutarAccion(Combatiente combatiente) {
   		
   		Combatiente objetivo = obtenerObjetivo(combatiente);
   		int distancia, rango;

   		if (objetivo != null)
   		{
   			distancia = combatiente.obtenerPosicion().distanciaManhattan(objetivo.obtenerPosicion());
   			rango = combatiente.obtenerCampeon().obtenerEstadistica(Estadistica.RANGO);
   			
   			if (distancia <= rango) // Dentro del rango de ataque.
   			{
   				atacarObjetivo(combatiente, objetivo);
   			}
   			else // Fuera del rango de ataque pero objetivo elegido, movimiento.
   				moverHaciaObjetivo(combatiente, objetivo);
   		}
   		
   	}

    
    /**
     * Constructor de Combate.
     * <p>
     * Todos los campeones del tablero quedan con la vida completa y sin maná, de
     * modo que el desgaste de un combate anterior no se arrastra al siguiente.
     * 
     * <pre>
     * 	El combate termina cuando un bando se queda sin campeones vivos, o cuando se
     * 	agotan los ciclos, en cuyo caso ambos bandos empatan. 
     *  Ganar da oro, empatar avanza la ronda sin dar oro, y perder termina la partida.
     *
     * @param tablero       Tablero con los campeones ya desplegados.
     *                      No puede ser nulo.
     * @param rng           Fuente de aleatoriedad del combate.
     *                      No puede ser nula.
     * @param ciclosMaximos Cantidad de ciclos tras los cuales el combate empata.
     *                      Debe ser mayor a cero.
     * @throws IllegalArgumentException si el tablero o la fuente de aleatoriedad son
     *                                  nulos, o los ciclos no son mayores a cero.
     */
    public Combate(Tablero tablero, RNG rng, int ciclosMaximos) {
    	if (tablero == null)
    		throw new IllegalArgumentException("ERROR: El tablero es nulo");
    	if (rng == null)
    		throw new IllegalArgumentException("ERROR: El rng de aleatoriedad es nulo");
    	if (ciclosMaximos < 1)
    		throw new IllegalArgumentException("ERROR: la cantidad de ciclos maximos debe ser mayor a 0");

    	
    	this.colaCombate = new ColaPrioridad<>(new ComparadorCombate());
    	this.campeonesDisponibles = new VectorDinamico<>();
    	this.memoriaCiclos = new VectorDinamico<>();
    	this.terminado = false;
    	this.resultado = Resultado.EN_CURSO;
    	this.cicloActual = 0;

    	this.tablero = tablero;
    	this.rng = rng;
    	this.ciclosMaximos = ciclosMaximos;
    	this.buscadorCamino = new BuscadorCamino(tablero);
    	this.todasSinergiasAliadas = new ConjuntoOrdenado<>(new ComparadorSinergia());
    	this.todasSinergiasEnemigas = new ConjuntoOrdenado<>(new ComparadorSinergia());

    	reiniciarTablero();
    	aplicarSinergias();
    	iniciarColaCombate();
    }
    
    /**
     * Obtiene una lista ordenada por cantidad de combatientes aportantes a esa sinergia
     *  en una Lista<SinergiaActiva> de las sinergias activas aliadas.
     * @return Lista
     */
    public Lista<SinergiaActiva> obtenerSinergiasAliadas() {
        return this.sinergiasAliadas.elementos();
    }
    
    /**
     * Obtiene una lista ordenada por cantidad de combatientes aportantes a esa sinergia
     * en una Lista<SinergiaActva> de las sinergias enemigas activas.
     * @return Lista
     */
    public Lista<SinergiaActiva> obtenerSinergiasEnemigas() {
        return this.sinergiasEnemigas.elementos();
    }
    
    /*
     * Todas las sinergiasAliadas
     */
    public Lista<SinergiaActiva> obtenerTodasLasSinergiasAliadas() {
        return this.todasSinergiasAliadas.elementos();
    }

    /**
     * Todas las sinergiasEnemigas
     * @return
     */
    public Lista<SinergiaActiva> obtenerTodasLasSinergiasEnemigas() {
        return this.todasSinergiasEnemigas.elementos();
    }
    
    /**
     * Obtiene una copia de los eventos ocurridos en el ciclo actual.
     *
     * @return vector con los eventos del ciclo.
     */
    public VectorDinamico<EventoCombate> obtenerEventos() {
    	return new VectorDinamico<>(this.memoriaCiclos);
    }

    /**
     * Obtiene el número del ciclo actual.
     *
     * @return el ciclo actual.
     */
    public int obtenerCicloActual() {
    	return this.cicloActual;
    }

    /**
     * Obtiene el tablero sobre el que se desarrolla el combate.
     *
     * @return el tablero del combate.
     */
    public Tablero obtenerTablero() {
    	return this.tablero;
    }
    
    
    /**
     * Avanza el combate un ciclo.
     * <p>
     * Resuelve las acciones de todos los campeones que deban actuar en ese
     * instante. No tiene efecto si el combate ya terminó.
     * 
     */
    public void avanzar() {
        if (!terminado)
        {
        	limpiarCiclos();
        	this.cicloActual++;
        	
        	Combatiente combatienteActual = null;
        	Campeon campeonActual = null;
        	Combatiente colaSiguiente = null;
        	if (!this.colaCombate.vacio())
        		colaSiguiente = this.colaCombate.siguiente();
        	
        	
        	// MOTOR
        	while (!this.colaCombate.vacio() && colaSiguiente.obtenerProximoCiclo() <= this.cicloActual )
        	{
        		combatienteActual = this.colaCombate.eliminar();
        		campeonActual = combatienteActual.obtenerCampeon();
        		
        		if (campeonActual.estaVivo())
        		{
        			ejecutarAccion(combatienteActual);

        			combatienteActual.insertarProximoCiclo(this.cicloActual + campeonActual.obtenerEstadistica(Estadistica.CADENCIA));
        			
        			this.colaCombate.agregar(combatienteActual);
        		}
        		colaSiguiente = this.colaCombate.siguiente();
        	}
        	
        	this.resultado = this.obtenerResultado();
        	
        	if (resultado != Resultado.EN_CURSO)
        		this.terminado = true;
        }
    }

    /**
     * Obtiene el estado en el que se encuentra el combate.
     *
     * @return EN_CURSO mientras queden campeones vivos en ambos bandos y no se
     *         hayan agotado los ciclos; GANAN_ALIADOS o GANAN_ENEMIGOS cuando un
     *         bando se quedó sin campeones vivos; EMPATE si se agotaron los ciclos.
     */
    public Resultado obtenerResultado() {
        Resultado resultado = null;
        
        int cantidadEnemigos = obtenerEnemigosVivos();
        int cantidadAliados = obtenerAliadosVivos();
        
        if (this.cicloActual >= ciclosMaximos || (cantidadEnemigos == 0 && cantidadAliados == 0))
        	resultado = Resultado.EMPATE;
        else if (cantidadEnemigos == 0 && cantidadAliados > 0)
        	resultado = Resultado.GANAN_ALIADOS;
        else if (cantidadAliados == 0 && cantidadEnemigos > 0)
        	resultado = Resultado.GANAN_ENEMIGOS;
        else
        	resultado = Resultado.EN_CURSO;
        
        return resultado;
    }
    
    
    
    private class ComparadorCombate implements Comparador<Combatiente> {
        @Override
        public int comparar(Combatiente a, Combatiente b) {
            return Integer.compare(
                b.obtenerProximoCiclo(),
                a.obtenerProximoCiclo()
            );
        }
    }
}
