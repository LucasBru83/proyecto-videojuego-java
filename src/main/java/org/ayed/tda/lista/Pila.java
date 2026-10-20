package org.ayed.tda.lista;

public class Pila<T> {
    private Nodo<T> ultimo;
    private int cantidadDatos;

    /**
     * Constructor de Pila.
     */
    public Pila() {
        this.ultimo = null;
        this.cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Pila.
     *
     * @param pila Pila a copiar.
     *             No puede ser nula.
     * @throws ExcepcionLista si la pila es nula.
     */
    public Pila(Pila<T> pila) {
    	if (pila == null)
    		throw new ExcepcionLista("ERROR: Pila nula no puede copiarse");
        this.ultimo = pila.ultimo;
        this.cantidadDatos = pila.cantidadDatos;
    }

    /**
     * Agrega el dato al final de la pila.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
    	
    	Nodo<T> nuevo = new Nodo<>(dato);
    	nuevo.siguiente = this.ultimo;
    	this.ultimo = nuevo;
    	this.cantidadDatos++;
    }

    /**
     * Elimina el siguiente dato de la pila (LIFO).
     *
     * @return el siguiente dato de la pila.
     * @throws ExcepcionLista si la pila está vacía.
     */
    public T eliminar() {
    	if (this.vacio())
    		throw new ExcepcionLista("ERROR: La pila esta vacia");
    	T datoAux = this.ultimo.dato;
    	this.ultimo = this.ultimo.siguiente;
    	this.cantidadDatos--;
        return datoAux;
    }

    /**
     * Obtiene el siguiente dato de la pila (LIFO).
     *
     * @return el siguiente dato de la pila.
     * @throws ExcepcionLista si la pila está vacía.
     */
	public T siguiente() {
    	if (this.vacio())
    		throw new ExcepcionLista("ERROR: Pila vacia al consultar");
    	
        return this.ultimo.dato;
    }

    /**
     * Obtiene el tamaño de la pila.
     *
     * @return el tamaño de la pila.
     */
    public int tamanio() {
    	
        return this.cantidadDatos;
    }

    /**
     * Evalúa si la pila está vacía.
     *
     * @return true si la pila está vacía.
     */
    public boolean vacio() {

        return (this.cantidadDatos <= 0);
    }
}
