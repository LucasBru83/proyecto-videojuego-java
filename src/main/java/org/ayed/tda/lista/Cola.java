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
    	if (cola == null)
    		throw new ExcepcionLista("ERROR: la lista 'cola' a copiar es nula");

    	
    	if (cola.vacio())
    	{
    		this.primero = null;
    		this.ultimo = null;
    		this.cantidadDatos = CANTIDAD_INICIAL;
    	} else {
    		this.primero = new Nodo<>(cola.primero.dato, cola.primero.anterior, cola.primero.siguiente);
    		this.ultimo = new Nodo<>(cola.ultimo.dato, cola.ultimo.anterior, cola.ultimo.siguiente);
    		this.cantidadDatos = cola.tamanio();
    	}
    }

    /**
     * Agrega el dato al final de la cola.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
    	Nodo<T> nuevoNodo = new Nodo<>(dato);
    	if (this.vacio())
    	{
    		this.primero = nuevoNodo;
    		this.ultimo = this.primero;
    	}
    	else
    		this.ultimo.siguiente = nuevoNodo; // Conecto el nuevo nodo con el "ultimo" que pasa a ser anteultimo.
    	
    	this.ultimo = nuevoNodo;
    	this.cantidadDatos++;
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
    	T datoAux;
    	
    	datoAux = this.primero.dato;
    	primero = primero.siguiente; // Verificar si es anterior o siguiente
    	
    	if (this.primero == null)
    		this.ultimo = null;
    	this.cantidadDatos--;
    	
        return datoAux;
    }

    /**
     * Obtiene el siguiente dato de la cola (FIFO).
     *
     * @return el siguiente dato de la cola.
     * @throws ExcepcionLista si la cola está vacía.
     */
    public T siguiente() {
    	if (this.vacio())
    		throw new ExcepcionLista("ERROR: Cola vacia al querer consultar elemento");

        return this.primero.dato;
    }

    /**
     * Obtiene el tamaño de la cola.
     *
     * @return el tamaño de la cola.
     */
    public int tamanio() {
        return this.cantidadDatos;
    }

    /**
     * Evalúa si la cola está vacía.
     *
     * @return true si la cola está vacía.
     */
    public boolean vacio() {
        return (this.cantidadDatos == 0);
    }
}
