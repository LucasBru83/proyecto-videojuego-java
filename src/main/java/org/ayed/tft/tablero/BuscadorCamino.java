package org.ayed.tft.tablero;

import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.lista.Cola;
import org.ayed.tda.lista.Pila;
import org.ayed.tda.matriz.Matriz;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.campeon.Campeon;

public class BuscadorCamino {
	private final int PESO_MOVIMIENTO = 1;
	private Tablero tablero;
	private Grafo<Casilla> grafo;
	
	
	
	/**
	 * Conecta cada vértice con sus vecinos ortogonales que estén dentro del tablero.
	 *
	 * PRE: todos los vértices del tablero ya existen en el grafo.
	 * 
	 * <p>
	 * NO es necesario hacerlo para las 4 aristas ya que se iran completando automaticamente a medida
	 * que pasen por todos los vertices.
	 *
	 * @param grafo grafo con todos los vértices ya agregados.
	 */
	private void agregarAristas(Grafo<Casilla> grafo, int filasTablero, int columnasTablero) {
		Casilla actual = null;
		Casilla vecina = null;

		for (int fila = 0; fila < filasTablero; fila++)
		{
			for (int columna = 0; columna < columnasTablero; columna++)
			{
				actual = new Casilla(fila, columna);

				vecina = new Casilla(fila + 1, columna);
				if (vecina.estaDentro(filasTablero, columnasTablero))
					grafo.agregarArista(actual, vecina, PESO_MOVIMIENTO);

				vecina = new Casilla(fila, columna + 1);
				if (vecina.estaDentro(filasTablero, columnasTablero))
					grafo.agregarArista(actual, vecina, PESO_MOVIMIENTO);
			}
		}
	}
	
	/**
	 * Construye todos los vertices del grafo.
	 * @param grafo grafo a armar
	 */
	private void agregarVertices(Grafo<Casilla> grafo, int filasTablero, int columnasTablero) {
		Casilla actual = null;
		
		for (int fila = 0; fila < filasTablero; fila++)
		{
			for (int columna = 0; columna < columnasTablero; columna++)
			{
				actual = new Casilla(fila, columna);
				grafo.agregarVertice(actual);
			}
		}
	}
	/**
	* Constructor de grafo del tablero.
	* @return el grafo construido.
	*/
	private Grafo<Casilla> construirGrafo() {
		Grafo<Casilla> nuevoGrafo = new Grafo<>();
		int filasTablero = this.tablero.obtenerFilas();
   	    int columnasTablero = this.tablero.obtenerColumnas();
   	    
		agregarVertices(nuevoGrafo, filasTablero, columnasTablero);
		agregarAristas(nuevoGrafo, filasTablero, columnasTablero);    
		return nuevoGrafo;
	}
	   
	/**
	 * indicador de ocupacion de una casilla del grafo (en el tablero).
	 * <p>
	 * Esta libre cuando está vacía o el campeon ocupante está muerto.
	 * 	@param casilla casilla a evaluar
	 * @return true si está libre, false si no.
	 */	
	private boolean estaLibre(Casilla casilla) {
		Campeon ocupante = this.tablero.obtener(casilla.obtenerFila(), casilla.obtenerColumna());

		return ocupante == null || !ocupante.estaVivo();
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
	private void procesarVecinos(Casilla verticeActual, Cola<Casilla> cola, Matriz<Boolean> visitados,
			Matriz<Casilla> anteriores, Casilla verticeDestino) {

		for (Casilla vecino : this.grafo.obtenerAdyacentes(verticeActual).keySet())
		{
			if (!visitados.elemento(vecino.obtenerFila(), vecino.obtenerColumna())
					&& (vecino.equals(verticeDestino) || estaLibre(vecino)))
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
   	 * Condicion para que un vertice entre al recorrido: Si es el destino o estaLibre(casilla).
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

   		while (!cola.vacio() && !encontrado)
   		{
   			verticeActual = cola.eliminar();
   			
   			if (verticeActual.equals(verticeDestino))
   				encontrado = true;
   			else
   				procesarVecinos(verticeActual, cola, visitados, anteriores, verticeDestino);
   		}
   	   		return encontrado;
   	}
   	
   	/**
   	 * Desapilar el camino inverso para reconstruir el camino hasta el origen.
   	 * @param pilaCamino
   	 * @param verticeOrigen
   	 * @return
   	 */
   	private VectorDinamico<Casilla> desapilarCamino(Pila<Casilla> pilaCamino, Casilla verticeOrigen) {
   		VectorDinamico<Casilla> camino = new VectorDinamico<>();
   		
   		camino.agregar(verticeOrigen);
   		while (!pilaCamino.vacio())
   			camino.agregar(pilaCamino.eliminar());
   		
   		return camino;
   	}
   	
   
   /**
    * 	
    * @param verticeOrigen
    * @param verticeDestino
    * @param anteriores
    * @return
    */
   	private VectorDinamico<Casilla> rearmarCaminoMasCorto(Casilla verticeOrigen, Casilla verticeDestino, Matriz<Casilla> anteriores) {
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
	 * Constructor de BuscadorCamino
	 */
	public BuscadorCamino(Tablero tablero) {
		if (tablero == null)
			throw new IllegalArgumentException("ERROR: Tablero nulo al construir el bucadorCamino");
		
		this.tablero = tablero;
		this.grafo = construirGrafo();
	}
	
   	/**
   	 * Obtiene el recorrido más corto desde un verticeOrgien hasta el verticeDestino
   	 * 
   	 * @param verticeOrigen origen
   	 * @param verticeDestino destino
   	 * @return el camino mas corto o null si no existe tal camino
   	 */
   	public VectorDinamico<Casilla> obtenerCaminoMasCorto(Casilla verticeOrigen, Casilla verticeDestino) {
   	    int filas = this.tablero.obtenerFilas();
   	    int columnas = this.tablero.obtenerColumnas();
   	    
   	    VectorDinamico<Casilla> caminoMasCorto = null;
   	    if (verticeOrigen != null && verticeOrigen.estaDentro(filas, columnas)
   			&& verticeDestino != null && verticeDestino.estaDentro(filas, columnas))
   	    {
   	    	Matriz<Boolean> visitados = new Matriz<>(filas, columnas, false);
   	   	    Matriz<Casilla> anteriores = new Matriz<>(filas, columnas);
   	   	    Cola<Casilla> cola = new Cola<>();
   	   	    boolean encontrado = false;

   	   	    cola.agregar(verticeOrigen);
   	   	    visitados.asignar(verticeOrigen.obtenerFila(), verticeOrigen.obtenerColumna(), true);

   	   	    encontrado = procesarRecorridoBFS(cola, visitados, anteriores, verticeDestino);

   	   	    // Si se encontró el destino, reconstruir el camino.
   	   	    if (encontrado)
   	   	    	caminoMasCorto = rearmarCaminoMasCorto(verticeOrigen, verticeDestino, anteriores);
   	   	    
   	   	    if (caminoMasCorto != null && caminoMasCorto.vacio())
   	   	    	caminoMasCorto = null;

   	    }

   	 return caminoMasCorto;	    
   	}
	
}
