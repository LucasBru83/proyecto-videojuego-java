package org.ayed.tft.tienda;


import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Rareza;

/**
 * Catálogo de campeones disponibles en la partida.
 * <p>
 * Guarda una única definición por campeón, identificada por su nombre.
 */
public class Catalogo {
	
	private VectorDinamico<Campeon> catalogo;
	private int cantidadCampeones;
	private final int CAPACIDAD_INICIAL = 0;
	
    /**
     * Constructor de Catalogo.
     * <p>
     * Crea un catálogo vacío.
     */
    public Catalogo() {
        this.catalogo = new VectorDinamico<>();
        this.cantidadCampeones = CAPACIDAD_INICIAL;
    }

    /**
     * Agrega un campeón al catálogo.
     * <p>
     * Si ya existe un campeón con ese nombre, se reemplaza su definición.
     *
     * @param campeon Campeón a agregar.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si el campeón es nulo.
     */
    public void agregar(Campeon campeon) {

    	if (campeon == null)
    		throw new IllegalArgumentException("ERROR: El campeon no puede ser nulo");
    	

    	int i = 0;
    		
    	// Mientras los nombres no coincidan y siga dentro del vectorDinamico catálogo
    	while (i < this.catalogo.tamanio() && campeon.obtenerNombre().compareTo(this.catalogo.obtener(i).obtenerNombre()) != 0)
    		i++;
    	
    	if (i >= this.catalogo.tamanio())
    	{
    		this.catalogo.agregar(campeon);
    		this.cantidadCampeones++;
    	}
    	else
    		this.catalogo.cambiar(i, campeon);

    	
    }

    /**
     * Obtiene la definición de un campeón por su nombre.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo.
     * @return el campeón con ese nombre.
     * @throws IllegalArgumentException      si el nombre es nulo.
     * @throws CampeonNoEncontradoException  si no hay un campeón con ese nombre.
     */
    public Campeon obtener(String nombre) {

    	
    	if (nombre == null || nombre.isBlank())
    		throw new IllegalArgumentException("ERROR: Nombre nulo");
    	
    	if (this.catalogo.vacio())
    		throw new CampeonNoEncontradoException("ERROR: Catalogo vacío");
    	
    	
    	int i = 0;
    	
    	while (i < this.catalogo.tamanio() && nombre.compareTo(this.catalogo.obtener(i).obtenerNombre()) != 0)
    			i++;
    	
    	
    	if (i >= this.catalogo.tamanio())
    		throw new CampeonNoEncontradoException("ERROR: El campeon no fue encontrado");
    
        return this.catalogo.obtener(i);
    }

    /**
     * Obtiene la cantidad de campeones del catálogo.
     *
     * @return la cantidad de campeones distintos.
     */
    public int obtenerCantidad() {

        return this.cantidadCampeones;
    }

    /**
     * Obtiene la cantidad de campeones del catálogo que tienen una rareza dada.
     *
     * @param rareza Rareza a consultar.
     *               No puede ser nula.
     * @return la cantidad de campeones de esa rareza.
     * @throws IllegalArgumentException si la rareza es nula.
     */
    public int obtenerCantidad(Rareza rareza) {
    	if (rareza == null)
    		throw new IllegalArgumentException("ERROR: La rareza es nula");
    	
    	int cantidadRareza = 0;
    	
    	for (int i = 0; i < this.catalogo.tamanio(); i++)
    	{
    		if (this.catalogo.obtener(i).obtenerRareza() == rareza)
    			cantidadRareza++;
    	}

        return cantidadRareza;
    }

    /**
     * Obtiene un campeón de una rareza dada por su posición dentro de esa rareza.
     *
     * @param rareza Rareza a consultar.
     *               No puede ser nula.
     * @param indice Posición dentro de esa rareza.
     *               Debe estar entre 0 y obtenerCantidad(rareza) - 1.
     * @return el campeón en esa posición.
     * @throws IllegalArgumentException  si la rareza es nula.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Campeon obtener(Rareza rareza, int indice) {
    	if (rareza == null)
    		throw new IllegalArgumentException("ERROR: La rareza es nula");
    	int cantidadRareza = obtenerCantidad(rareza);
    	
    	if (0 > indice || cantidadRareza <= indice)
    		throw new PosicionInvalidaException("ERROR: La posicion esta fuera de rango");
    	
    	Campeon auxCampeon;
    	int idxEnRareza = 0;
    	int i = 0; // Indice real
    	boolean encontrado = false;
    	

    	while (!encontrado && i < this.catalogo.tamanio())
        {
    		auxCampeon = this.catalogo.obtener(i);
        	if (auxCampeon.obtenerRareza().equals(rareza) && idxEnRareza < indice)
        	{ // Encontrado un campeon con esa rareza PERO no con el indice pedido
        		idxEnRareza++;
        		i++;
        	} // Caso encontrado con exito (misma rareza y mismo indiceEnRareza)
        	else if (auxCampeon.obtenerRareza().equals(rareza) && idxEnRareza == indice)
        		encontrado = true;
        	else // Caso generico sin rareza igual
        		i++;
        }
    	
    	
    	auxCampeon = this.catalogo.obtener(i);
    	
        return auxCampeon;
    }
    
    /**
     * Obtiene el campeon por indice de catalogo.
     * 
     * @param indice indice del campeon en el catalogo
     * @return campeon en ese indice
     * @throws IllegalArgumentException indice fuera de rango
     * @throws IllegalStateException catalogo vacio
     * 
     */
    public Campeon obtener(int indice) {
    	if (0 > indice || indice >= this.catalogo.tamanio())
    		throw new IllegalArgumentException("ERROR: Indice fuera de rango");
    	
    	if (this.catalogo.vacio())
    		throw new IllegalStateException("ERROR: El catalogo no fue inicializado en el constructor tienda");
    	
    	return this.catalogo.obtener(indice);
    };
}
