package org.ayed.tft.combate;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.rng.RNG;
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
	private boolean terminado = false;
	private int cicloActual;
	private Resultado resultado;
	private Tablero tablero;
	private RNG rng;
	private int ciclosMaximos;
	
    /**
     * Agregar todos los campeones disponibles a la cola de combate
     */
    private void iniciarColaCombate()
    {
    	int cantidadCampeones = this.tablero.obtenerCantidad();
    	for (int i = 0; i < cantidadCampeones; i++)
    		this.colaCombate.agregar(this.campeonesDisponibles.obtener(i));
    	
    }
    
    /**
     * reiniciar cada campeon que haya en el tablero y lo agrega a campeones disponibles.
     * @return devuelve true si se puede habilitar el combate, false de lo contrario.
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
    	
    	while (i < filas && campeonesReiniciados < cantidadCampeones)
    	{
    		j = 0;
    		while (j < columnas && campeonesReiniciados < cantidadCampeones)
    		{
    			campeonIterando = this.tablero.obtener(i, j);
    			if (campeonIterando != null)
    			{
    				campeonIterando.reiniciar();
    				
    				if (i < (filas / 2))
    					combatiente = new Combatiente(campeonIterando, false);
    				else
    					combatiente = new Combatiente(campeonIterando, true);
    				
    				this.campeonesDisponibles.agregar(combatiente);
    				campeonesReiniciados++;
    			}
    			j++;
    		}
    		i++;
    	}
    }
    
    /**
     * Limpia el vector de eventos (registro de cada ciclo) para prepararlo a un nuevo ciclo.
     */
    private void limpiarCiclos() {
    	while (!memoriaCiclos.vacio())
    		memoriaCiclos.eliminar();
    }
    
    /**
     * Obtiene el primer enemigo que esta vivo del vector de combatientes disponibles en el tablero.
     * Si no hay, devuelve null.
     * @param combatiente combatiente a enfrentar
     * @return enemigo (Combatiente) o null si no hay.
     */
    private Combatiente obtenerEnemigo(Combatiente combatiente) {
    	Combatiente enemigo = null;
    	boolean encontrado = false;
    	int i = 0;
    	
    	while (i < this.campeonesDisponibles.tamanio() && !encontrado)
    	{
    		enemigo = this.campeonesDisponibles.obtener(i);
    		
    		if ((enemigo.esAliado() != combatiente.esAliado()) && enemigo.obtenerCampeon().estaVivo())
    			encontrado = true;
    		i++;
    	}
    	
    	if (!encontrado)
    		enemigo = null;
    	return enemigo;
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

    	reiniciarTablero();
    	iniciarColaCombate();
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
     */
    public void avanzar() {
        if (!terminado)
        {
        	limpiarCiclos();
        	this.cicloActual++;
        	
        	EventoCombate eventoCombate = null;
        	Combatiente primerEnemigo = null;
        	Combatiente combatienteActual = null;
        	Campeon campeonActual = null;
        	Campeon campeonEnemigo = null;
        	Combatiente colaSiguiente = this.colaCombate.siguiente();
        	
        	boolean objetivoMuerto = false;
        	int vidaAntes = 0, vidaDespues = 0, danio = 0;
        	
        	while (!this.colaCombate.vacio() && colaSiguiente.obtenerProximoCiclo() <= this.cicloActual )
        	{
        		combatienteActual = this.colaCombate.eliminar();
        		campeonActual = combatienteActual.obtenerCampeon();
        		
        		if (campeonActual.estaVivo())
        		{
        			// Ya valida que este vivo en obtenerEnemigo()
        			primerEnemigo = obtenerEnemigo(combatienteActual);
        			if (primerEnemigo != null)
        			{
        				campeonEnemigo = primerEnemigo.obtenerCampeon();
        				vidaAntes = campeonEnemigo.obtenerVidaActual();
        				
        				campeonActual.atacar(primerEnemigo.obtenerCampeon(), rng);
        				
        				vidaDespues = campeonEnemigo.obtenerVidaActual();
        				danio = vidaAntes - vidaDespues; // danio real
        				objetivoMuerto = vidaAntes > 0 && !campeonEnemigo.estaVivo(); // derrota en el ciclo
        				
        				// Registro del evento
        				eventoCombate = new EventoCombate(combatienteActual, primerEnemigo, danio, objetivoMuerto);
        				this.memoriaCiclos.agregar(eventoCombate);
        			}
        				

        			combatienteActual.insertarProximoCiclo(this.cicloActual +
							campeonActual.obtenerEstadistica(Estadistica.CADENCIA));
        			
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
