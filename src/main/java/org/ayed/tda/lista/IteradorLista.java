package org.ayed.tda.lista;

import org.ayed.tda.iterador.ExcepcionNoHayDato;
import org.ayed.tda.iterador.Iterador;

class IteradorLista<T> implements Iterador<T> {
    private Lista<T> lista;
    private Nodo<T> cursor;
    private int indice;

    /**
     * Constructor de Iter.
     *
     * @param lista Lista a iterar.
     */
    IteradorLista(Lista<T> lista) {
    	this(lista, 0);
    }

    /**
     * Constructor de Iter.
     *
     * @param lista  Lista a iterar.
     * @param indice Índice inicial del iterador.
     */
    IteradorLista(Lista<T> lista, int indice) {
        this.lista = lista;
        this.indice = indice;
        this.cursor = lista.obtenerNodo(indice);
    }

    /**
     * Devuelve el dato al que apunta el iterador
     * @return dato del nodo al que apunta el cursor.
     */
    @Override
    public T dato() {
    	if (this.cursor == null)
            throw new ExcepcionNoHayDato("El iterador esta al final");
        return this.cursor.dato;
    }

    /**
     * Evalua si hay un siguiente nodo despues del cursor.
     * 
     * @return true si cursor.indice < lista.tamanio false de lo contrario
     */
    @Override
    public boolean haySiguiente() {
        return this.indice < this.lista.tamanio();
    }

    /**
     * Pasa al siguiente nodo.
     * PRE: haySiguiente()
     */
    @Override
    public void siguiente() {
        if (!this.haySiguiente())
            throw new ExcepcionNoHayDato("No hay dato siguiente");

        this.cursor = this.cursor.siguiente;
        this.indice++;
    }

    /**
     * Pregunta si el cursor apunta al primer nodo de la lista.
     * 
     * @return true si cursor.indice > 0
     */
    @Override
    public boolean hayAnterior() {
        return this.indice > 0;
    }

    /**
     * Mueve el cursor un nodo anterior a él en la lista si no está primero.
     * PRE: hayAnterior()
     */
    @Override
    public void anterior() {
        if (!hayAnterior())
        	throw new ExcepcionNoHayDato("ERROR: No hay anterior del cursor");
        if (this.cursor == null && this.indice > 0)
        	this.cursor = this.lista.obtenerNodo(this.indice - 1);
        else
            this.cursor = this.cursor.anterior;
        this.indice--;
    }

    /**
     * Agrega el dato a la lista en la posicion del cursor.
     * Si el cursor no está inicializado o el cursor apunta a null (en una lista vacia)...
     * agrega al final de la lista.
     */
    @Override
    public void agregar(T dato) {
    	if (this.cursor == null)
            this.lista.agregar(dato);
        else
            this.lista.agregar(dato, this.indice);
        this.indice++;
    }

    /**
     * Si el cursor no es nulo, modifica el dato del nodo al que apunta con dato.
     * 
     * @param dato dato a agregar.
     */
    @Override
    public void modificarDato(T dato) {
    	if (this.cursor == null)
            throw new ExcepcionNoHayDato("No hay dato a modificar");
        this.cursor.dato = dato;
    }

    /**
     * eliminar el nodo apuntado por el cursor de la lista.
     */
    @Override
    public T eliminar() {
        if (this.cursor == null)
            throw new ExcepcionNoHayDato("No hay dato a eliminar");

        Nodo<T> siguiente = this.cursor.siguiente; // capturar antes de borrar
        T datoEliminado = lista.eliminar(this.indice);
        this.cursor = siguiente;
        return datoEliminado;
    }
}
