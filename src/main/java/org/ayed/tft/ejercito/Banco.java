package org.ayed.tft.ejercito;

import org.ayed.tda.vector.VectorEstatico;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.tienda.Tienda;

import java.util.logging.*;
/**
 * Banco de campeones del jugador.
 * <p>
 * Guarda los campeones que el jugador compró pero no desplegó en el tablero.
 * Tiene una capacidad fija: las posiciones libres pueden estar intercaladas
 * entre posiciones ocupadas.
 */
public class Banco {
	private static final Logger logger = Logger.getLogger(Tienda.class.getName());

	private final int CAPACIDAD;
	private final int CANTIDAD_INICIAL = 0; // Todo banco inicia con 0 campeones
	private int cantidadCampeones;
	private VectorEstatico<Campeon> banco;
	
	
    /**
     * Constructor de Banco.
     *
     * @param capacidad Cantidad de posiciones del banco.
     *                  Debe ser mayor a cero.
     * @throws IllegalArgumentException si la capacidad no es mayor a cero.
     */
    public Banco(int capacidad) {
    	if (capacidad <= 0)
    		throw new IllegalArgumentException("ERROR: la capacidad debe ser mayor a cero.");
    	this.CAPACIDAD = capacidad;
    	this.cantidadCampeones = CANTIDAD_INICIAL;
    	this.banco = new VectorEstatico<>(capacidad);
    }

    /**
     * Coloca un campeón en la primera posición libre del banco.
     *
     * @param campeon Campeón a colocar.
     *                No puede ser nulo.
     * @return la posición en la que quedó colocado, -1 si no pudo colocarlo.
     * @throws IllegalArgumentException si el campeón es nulo.
     * @throws BancoLlenoException      si no hay ninguna posición libre.
     */
    public int colocar(Campeon campeon) {
    	if (campeon == null)
    		throw new IllegalArgumentException("ERROR: El campeon es nulo");
    	if (this.cantidadCampeones == this.CAPACIDAD)
    		throw new BancoLlenoException("ERROR: el banco tiene la maxima cantidad de campeones posible");
    	
    	int posicion = -1;
    	int i = 0;
    	
    	// Aumentar la pos hasta que encuentre lugar
    	while (i < this.CAPACIDAD && this.banco.obtener(i) != null)
    		i++;
    	
    	try {
    		this.banco.asignar(i, campeon);
    		posicion = i;
    		cantidadCampeones++;
    	} catch (Exception e)
    	{
    		System.out.println("El campeon no pudo ser colocado en el banco: Error: " + e);
    		
    	}
    	return posicion;
    }
    
    
    /**
     * insertar un campeon en el banco en la posicion indice indicada
     * @param indice posicion 0 - 9 del banco. No puede estar fuera del rango.
     * @param campeon campeon a insertar no puede ser nulo
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     * @throws IllegalArgumentException si el campeon es nulo.
     */
    public void insertar(int indice, Campeon campeon) {
    	if (0 > indice || this.CAPACIDAD <= indice)
    		throw new PosicionInvalidaException("ERROR: indice invalido al insertar en banco");
    	if (campeon == null)
    		throw new IllegalArgumentException("ERROR: campeon nulo");
    	
    	if (this.banco.obtener(indice) == null)
    	{
    		this.banco.asignar(indice, campeon);
        	this.cantidadCampeones++;
    	} else
    		this.banco.asignar(indice, campeon);
    	
    }

    /**
     * Obtiene el campeón que ocupa la posición indicada, sin quitarlo.
     *
     * @param indice Posición a consultar.
     *               Debe estar entre 0 y obtenerCapacidad() - 1.
     * @return el campeón en esa posición, o null si está libre.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Campeon obtener(int indice) {
    	
    	if (0 > indice || this.CAPACIDAD <= indice )
    		throw new PosicionInvalidaException("ERROR: Posicion invalida al obtener campeon del banco");
    	
    	// java inicializa en un vectorEstatico null en todas las posiciones sin asignar.
        return this.banco.obtener(indice);
    }

    /**
     * Quita del banco el campeón que ocupa la posición indicada, dejándola libre.
     *
     * @param indice Posición a liberar.
     *               Debe estar entre 0 y obtenerCapacidad() - 1 y estar ocupada.
     * @return el campeón que ocupaba esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango o la posición está libre.
     */
    public Campeon quitar(int indice) {

    	if (0 > indice || this.CAPACIDAD <= indice)
    		throw new PosicionInvalidaException("ERROR: Posicion fuera de rango.");
    	
    	Campeon auxiliar = this.banco.obtener(indice);
    	
    	if (auxiliar == null)
    		throw new PosicionInvalidaException("ERROR: Posicion libre.");
    	else
    	{
    		this.banco.limpiar(indice);
    		cantidadCampeones--;
    	}
    	
        return auxiliar;
    }

    /**
     * coloca la posicion indice en null
     * 
     * @param indice indice a limpiar. Banco.cantidadCampeones > 0
     */
    public void limpiar(int indice) {
    	
    	if ((0 <= indice && indice < this.banco.tamanio()) && this.cantidadCampeones > 0)
    	{
    		this.banco.limpiar(indice);
        	this.cantidadCampeones--;
    	} else
    	{
    		logger.warning("[ADVERTENCIA]: no se puede limpiar, rango equivocado o no hay campeones.");
    	}
    	
    }
    /**
     * Obtiene la cantidad de posiciones del banco.
     *
     * @return la capacidad del banco.
     */
    public int obtenerCapacidad() {

        return this.CAPACIDAD;
    }

    /**
     * Obtiene la cantidad de campeones que hay en el banco.
     *
     * @return la cantidad de posiciones ocupadas.
     */
    public int obtenerCantidad() {

        return this.cantidadCampeones;
    }
}
