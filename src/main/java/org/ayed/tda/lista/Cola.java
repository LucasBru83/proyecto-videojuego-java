package org.ayed.tda.lista;

public class Cola<T> {
	private final int CANTIDAD_INICIAL = 0;
    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int cantidadDatos;

    /**
     * Constructor de Cola.
     */
    public Cola() {
    	this.primero = null;
    	this.ultimo = null;
    	this.cantidadDatos = CANTIDAD_INICIAL;
    }

    /**
     * Constructor de copia de Cola.
     *
     * @param cola Cola a copiar.
     *             No puede ser nula.
     * @throws ExcepcionLista si la cola es nula.
     */
    public Cola(Cola<T> cola) {
        // TODO: Completar.
    	if (cola == null)
    		throw new ExcepcionLista("ERROR: la lista 'cola' a copiar es nula");
    	
    	if (cola.vacio())
    	{
    		this.primero = null;
    		this.ultimo = null;
    		this.cantidadDatos = CANTIDAD_INICIAL;
    	} else if (cola.tamanio() == 1) {
    		this.primero = cola.primero;
    		this.ultimo = cola.ultimo;
    		this.cantidadDatos = cola.tamanio();
    	} else {
    		// la cola tiene elementos: 
    		this.cantidadDatos = cola.tamanio();
    		for (int i = 0; i < this.cantidadDatos; i++)
    		{
    			// Preguntar al chat, pero creo que no deberia hacer un for porque ya primero referencia
    			// a siguiente y asi hasta el final de la cola donde van ingresando
    		}
    	}
    }

    /**
     * Agrega el dato al final de la cola.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
    	Nodo<T> nuevoNodo = new Nodo<>(dato);
    	
    	nuevoNodo.siguiente = this.ultimo; // Conecto el nuevo nodo con el "ultimo" que pasa a ser anteultimo.
    	this.ultimo = nuevoNodo;
    }

    /**
     * Elimina el siguiente dato de la cola (LIFO).
     *
     * @return el siguiente dato de la cola.
     * @throws ExcepcionLista si la cola está vacía.
     */
    public T eliminar() {
    	if (this.vacio())
    		throw new ExcepcionLista("ERROR: Cola vacia al querer eliminar elemento");
    	
        return (T) new Object();
    }

    /**
     * Obtiene el siguiente dato de la cola (FIFO).
     *
     * @return el siguiente dato de la cola.
     * @throws ExcepcionLista si la cola está vacía.
     */
    public T siguiente() {
        // TODO: Completar.
        return (T) new Object();
    }

    /**
     * Obtiene el tamaño de la cola.
     *
     * @return el tamaño de la cola.
     */
    public int tamanio() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Evalúa si la cola está vacía.
     *
     * @return true si la cola está vacía.
     */
    public boolean vacio() {
        // TODO: Completar.
        return true;
    }
}
