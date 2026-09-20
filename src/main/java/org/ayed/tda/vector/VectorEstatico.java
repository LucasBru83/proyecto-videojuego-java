package org.ayed.tda.vector;

/**
 * Implementación de un Vector Estático.
 * <p>
 * Esta clase representa un arreglo de tamaño fijo. No permite agregar ni eliminar elementos
 * que modifiquen el tamaño del contenedor, aunque sí permite limpiar posiciones (asignar null).
 * Los elementos se acceden y modifican directamente por índice.
 *
 * @param <T> Tipo de dato a almacenar en el vector.
 */
public class VectorEstatico<T> {
    private T[] datos;
    private int CAPACIDAD_FIJA;
    

    /**
     * Constructor de Vector Estático.
     * <p>
     * Crea un vector con una capacidad fija.
     *
     * @param tamanio Tamaño fijo del vector.
     * @throws TamanioInvalidoException si el tamaño es negativo.
     */
    @SuppressWarnings("unchecked")
    public VectorEstatico(int tamanio) {
    	if (tamanio < 0)
    		throw new TamanioInvalidoException("ERROR: tamanio invalido. ");
    	
        this.datos = (T[]) new Object[tamanio];
        this.CAPACIDAD_FIJA = tamanio;
    }
    
    /**
     * Constructor de copia de Vector Estático.
     * <p>
     * Crea un nuevo vector con el mismo tamaño y contenido que el original.
     *
     * @param otro Vector a copiar.
     * @throws IllegalArgumentException si el vector a copiar es nulo.
     */
    @SuppressWarnings("unchecked")
    public VectorEstatico(VectorEstatico<T> otro) {
        if (otro == null)
        	throw new IllegalArgumentException("ERROR: Vector nulo");
        
        this.datos = (T[]) new Object[otro.CAPACIDAD_FIJA];
        System.arraycopy(otro.datos, 0 , this.datos, 0, otro.CAPACIDAD_FIJA);
        this.CAPACIDAD_FIJA = otro.CAPACIDAD_FIJA;
        
        
    }

    /**
     * Obtiene el dato en la posición indicada.
     *
     * @param indice Índice del dato a obtener.
     *               Debe estar entre 0 y tamanio() - 1.
     * @return El dato en la posición indicada (puede ser null).
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor o igual al tamaño.
     */
    public T obtener(int indice) {
        if (0 > indice || this.CAPACIDAD_FIJA <= indice)
        	throw new IndiceFueraDeRangoException("ERROR: Indice fuera de rango.");
        
        return this.datos[indice];
    }

    /**
     * Asigna un dato en la posición indicada, reemplazando el valor anterior.
     *
     * @param indice Índice donde asignar el dato.
     *               Debe estar entre 0 y tamanio() - 1.
     * @param dato   Dato a asignar (puede ser null).
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor o igual al tamaño.
     */
    public void asignar(int indice, T dato) {
    	if (0 > indice || this.CAPACIDAD_FIJA <= indice)
        	throw new IndiceFueraDeRangoException("ERROR: Indice fuera de rango.");
    	
    	this.datos[indice] = dato;
    }

    /**
     * Limpia la posición indicada (asigna null).
     * <p>
     * Esta operación no reduce el tamaño del vector, simplemente deja la posición vacía.
     *
     * @param indice Índice a limpiar.
     *               Debe estar entre 0 y tamanio() - 1.
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor o igual al tamaño.
     */
    public void limpiar(int indice) {
    	if (0 > indice || this.CAPACIDAD_FIJA <= indice)
        	throw new IndiceFueraDeRangoException("ERROR: Indice fuera de rango.");
    	
    	this.datos[indice] = null;
    }

    /**
     * Obtiene el tamaño fijo del vector.
     *
     * @return La capacidad total del vector.
     */
    public int tamanio() {
        return this.CAPACIDAD_FIJA;
    }
}
