package org.ayed.tft.combate;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.lista.Cola;
import org.ayed.tda.lista.Pila;
import org.ayed.tda.matriz.Matriz;
import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.rng.RNG;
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
	private static final int PESO_MOVIMIENTO = 1;
	private ColaPrioridad<Combatiente> colaCombate;
	private VectorDinamico<Combatiente> campeonesDisponibles;
	private VectorDinamico<EventoCombate> memoriaCiclos;
	private Grafo<Casilla> grafo;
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
    * Constructor de grafo del tablero.
    * @return el grafo construido.
    */
   private Grafo<Casilla> construirGrafo() {
	    Grafo<Casilla> nuevoGrafo = new Grafo<>();
	    int filasTablero = this.tablero.obtenerFilas();
	    int columnasTablero = this.tablero.obtenerColumnas();
	    Casilla actual = null;
	    
	    for (int fila = 0; fila < filasTablero; fila++)
	    {
	        for (int columna = 0; columna < columnasTablero; columna++)
	        {
	            actual = new Casilla(fila, columna);
	            nuevoGrafo.agregarVertice(actual);

	            if (fila > 0)
	                nuevoGrafo.agregarArista(actual, new Casilla(fila - 1, columna), PESO_MOVIMIENTO);

	            if (columna > 0)
	                nuevoGrafo.agregarArista(actual, new Casilla(fila, columna - 1), PESO_MOVIMIENTO);
	        }
	    }

	    return nuevoGrafo;
	}
   
   /**
    * indicador de ocupacion de una casilla del grafo.
    * <p>
    * Esta libre cuando está vacía o el campeon ocupante está muerto.
    * @param casilla casilla a evaluar
    * @return true si está libre, false si no.
    */
   private boolean estaLibre(Casilla casilla) {
       Campeon ocupante = this.tablero.obtener(casilla.obtenerFila(), casilla.obtenerColumna());

       return ocupante == null || !ocupante.estaVivo();
   }

   /**
    * Devuelve la casilla que corresponde al campeon dado por parametro.
    * @param campeon
    * @return
    */
   	private Casilla obtenerCasilla(Campeon campeon) {
   		for (int f = 0; f < this.tablero.obtenerFilas(); f++) {
   			for (int c = 0; c < this.tablero.obtenerColumnas(); c++) {
   				if (this.tablero.obtener(f, c) == campeon)
   					return new Casilla(f, c);
   			}
   		}
	
	       return null;
   	}

   /**
    * Saca del tablero al campeon que murio.
    * @param campeon
    */
   	private void liberarCelda(Campeon campeon) {
	   Casilla casilla = obtenerCasilla(campeon);
       
       if (casilla != null)
    	   this.tablero.quitar(casilla.obtenerFila(), casilla.obtenerColumna());
   	}
   
   	/**
   	 * Si la casilla está dentro del tablero, se agrega al vector vecinos.
   	 * 
   	 * @param vectorVecinos vector de Vecinos
   	 * @param vecino vecino a agregar
   	 * @param filasTablero cantidad total de filas del tablero
   	 * @param columnasTablero cantidad total de columnas del tablero
   	 */
   	private void agregarCasillaVecina(VectorDinamico<Casilla> vectorVecinos, Casilla vecino, int filasTablero, int columnasTablero) {
   		if (vecino.estaDentro(filasTablero, columnasTablero))
   			vectorVecinos.agregar(vecino);
   	}
   	
   	/**
   	 * Obtiene los vecinos de una casilla y los devuelve en un vector dinámico
   	 * @param casilla casilla a encontrarle vecinosa
   	 * @return vectorVecinos el vector de vecinos de la casilla.
   	 */
   	private VectorDinamico<Casilla> obtenerVecinos(Casilla casilla) {
   		VectorDinamico<Casilla> vectorVecinos = new VectorDinamico<>();
   		
   		int filasTablero = this.tablero.obtenerFilas();
   	    int columnasTablero = this.tablero.obtenerColumnas();
   	    int fila = casilla.obtenerFila();
   	    int columna = casilla.obtenerColumna();

   		
   		Casilla vecinoArriba = new Casilla(fila - 1, columna);
   		Casilla vecinoAbajo = new Casilla(fila + 1, columna);
   		Casilla vecinoIzquierda = new Casilla(fila, columna - 1);
   		Casilla vecinoDerecha = new Casilla(fila, columna + 1);
   		
   		// Orden: Arriba Abajo Izquierda Derecha (BFS)
   		agregarCasillaVecina(vectorVecinos, vecinoArriba, filasTablero, columnasTablero);
   		agregarCasillaVecina(vectorVecinos, vecinoAbajo, filasTablero, columnasTablero);
   		agregarCasillaVecina(vectorVecinos, vecinoIzquierda, filasTablero, columnasTablero);
   		agregarCasillaVecina(vectorVecinos, vecinoDerecha, filasTablero, columnasTablero);

   		return vectorVecinos;
   	}
   	
   	
   	/**
   	 * 
   	 * @param verticesVecinos
   	 * @param cola
   	 * @param visitados
   	 * @param anteriores
   	 * @param verticeActual
   	 * @param verticeDestino
   	 */
   	private void procesarVecinos(VectorDinamico<Casilla> verticesVecinos, Cola<Casilla> cola, Matriz<Boolean> visitados,
   			Matriz<Casilla> anteriores, Casilla verticeActual, Casilla verticeDestino) {
   		
   		Casilla vecino;
   		for (int i = 0; i < verticesVecinos.tamanio(); i++)
   		{
   			vecino = verticesVecinos.obtener(i);
   			// Si el vecino no fue visitado y (el vecino es el vertice destino O esta la casilla libre)
   			if (!visitados.elemento(vecino.obtenerFila(), vecino.obtenerColumna()) && (vecino.equals(verticeDestino)) || estaLibre(vecino)) 
   			{
   				visitados.asignar(vecino.obtenerFila(), vecino.obtenerColumna(), true);
   				anteriores.asignar(vecino.obtenerFila(), vecino.obtenerColumna(), verticeActual);
   				cola.agregar(vecino);
   			}
   		}
   		
   	}
   	
   	/**
   	 * PRE: cola viene con el origen agregado y visitado. (No tiene anterior pues es el origen).
   	 * POS: realiza un recorrido en ancho desde el vertice origen hasta encontrarse el destino, por todas sus aristas.
   	 * Condicion para que un vertice entre al recorrido: Si es el origen o estaLibre(casilla).
   	 * 
   	 * casilla = vertice
   	 * @param cola cola de procesamiento
   	 * @param visitados
   	 * @param anteriores
   	 * @param verticeDestino
   	 * @return true si encontro el destino, false de lo contrario
   	 */
   	private boolean procesarRecorridoBFS(Cola<Casilla> cola, Matriz<Boolean> visitados, Matriz<Casilla> anteriores, Casilla verticeDestino) {
   		boolean encontrado = false;
   		Casilla verticeActual;
   		VectorDinamico<Casilla> verticesVecinos;
   		while (!cola.vacio() && !encontrado)
   		{
   			verticeActual = cola.eliminar();
   			
   			if (verticeActual.equals(verticeDestino))
   				encontrado = true;
   			else
   			{
   				verticesVecinos = obtenerVecinos(verticeActual);
   				procesarVecinos(verticesVecinos, cola, visitados, anteriores, verticeActual, verticeDestino);
   			}
   		}
   		
   		return encontrado;
   	}
   	
   	/**
   	 * Desapilar el camino inverso para reconstruir el camino hasta el origen.
   	 * @param pilaCamino
   	 * @param verticeOrigen
   	 * @return
   	 */
   	private VectorDinamico<Casilla> desapilarCamino(Pila<Casilla> pilaCamino, Casilla verticeOrigen)
   	{
   		VectorDinamico<Casilla> camino = new VectorDinamico<>();
   		
   		camino.agregar(verticeOrigen);
   		while (!pilaCamino.vacio())
   			camino.agregar(pilaCamino.eliminar());
   		
   		return camino;
   	}
   	
   	private VectorDinamico<Casilla> rearmarCaminoMasCorto(Casilla verticeOrigen, Casilla verticeDestino, Matriz<Casilla> anteriores)
   	{
   		VectorDinamico<Casilla> caminoMasCorto = null;
   		Pila<Casilla> pilaCamino = new Pila<>();
	   	Casilla verticePaso = verticeDestino;
	   	boolean hayCamino = true;

	   	while (hayCamino && !verticePaso.equals(verticeOrigen))
	   	{
	   		pilaCamino.agregar(verticePaso);
	   		verticePaso = anteriores.elemento(verticePaso.obtenerFila(), verticePaso.obtenerColumna());

	   		if (verticePaso == null)
	   			hayCamino = false;
	   	}

	   	if (hayCamino)
	   		caminoMasCorto = desapilarCamino(pilaCamino, verticeOrigen);
	   	else
	   		caminoMasCorto = null;
	   	return caminoMasCorto;
   	}
   	
   	/**
   	 * Obtiene el recorrido más corto desde un verticeOrgien hasta el verticeDestino
   	 * 
   	 * @param verticeOrigen origen
   	 * @param verticeDestino destino
   	 * @return el camino mas corto o null si no existe tal camino
   	 */
   	private VectorDinamico<Casilla> obtenerCaminoMasCorto(Casilla verticeOrigen, Casilla verticeDestino) {
   	    int filas = this.tablero.obtenerFilas();
   	    int columnas = this.tablero.obtenerColumnas();

   	    Matriz<Boolean> visitados = new Matriz<>(filas, columnas, false);
   	    Matriz<Casilla> anteriores = new Matriz<>(filas, columnas);
   	    
   	    Cola<Casilla> cola = new Cola<>();
   	    
   	    VectorDinamico<Casilla> caminoMasCorto = null;

   	    boolean encontrado = false;

   	    cola.agregar(verticeOrigen);
   	    visitados.asignar(verticeOrigen.obtenerFila(), verticeOrigen.obtenerColumna(), true);

   	    encontrado = procesarRecorridoBFS(cola, visitados, anteriores, verticeDestino);

   	    // Si se encontró el destino, reconstruir el camino.
   	    if (encontrado)
   	    	caminoMasCorto = rearmarCaminoMasCorto(verticeOrigen, verticeDestino, anteriores);
   	    
   	    if (caminoMasCorto.vacio())
   	    	caminoMasCorto = null;

   	    return caminoMasCorto;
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
    	this.grafo = construirGrafo();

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
     * 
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
        				
        				if (objetivoMuerto)
        					liberarCelda(campeonEnemigo);
        				
        				// Registro del evento
        				eventoCombate = new EventoCombate(combatienteActual, primerEnemigo, danio, objetivoMuerto);
        				this.memoriaCiclos.agregar(eventoCombate);
        			}
        				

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
