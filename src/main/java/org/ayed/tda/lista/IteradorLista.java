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

    @Override
    public T dato() {
    	if (this.cursor == null)
            throw new ExcepcionNoHayDato("El iterador esta al final");
        return this.cursor.dato;
    }

    @Override
    public boolean haySiguiente() {
    	
        return this.indice < this.lista.tamanio();
    }

    @Override
    public void siguiente() {
        if (!this.haySiguiente())
            throw new ExcepcionNoHayDato("No hay dato siguiente");

        this.cursor = this.cursor.siguiente;
        this.indice++;
    }

    @Override
    public boolean hayAnterior() {
        return this.indice > 0;
    }

    @Override
    public void anterior() {
        if (!hayAnterior())
        	throw new ExcepcionNoHayDato("ERROR: No hay siguiente del cursor");
        if (this.cursor == null && this.indice > 0)
        	this.cursor = this.lista.obtenerNodo(this.indice - 1);
        else
            this.cursor = this.cursor.anterior;
        this.indice--;
    }

    @Override
    public void agregar(T dato) {
    	if (this.cursor == null)
            this.lista.agregar(dato);
        else
            this.lista.agregar(dato, this.indice);
        this.indice++;
    }

    @Override
    public void modificarDato(T dato) {
    	if (this.cursor == null)
            throw new ExcepcionNoHayDato("No hay dato a modificar");
        this.cursor.dato = dato;
    }

    @Override
    public T eliminar() {
        T datoEliminado = null;
        
        if (this.cursor != null)
        {
        	datoEliminado = this.cursor.dato;
        	if (this.haySiguiente())
        	{
        		lista.eliminar(this.indice);
        		this.cursor = this.cursor.siguiente;
        	}
        	else if (this.hayAnterior())
        	{
        		this.cursor = this.cursor.anterior;
        		this.indice--;
        	}
        	else
        		this.cursor = null;
        } else
        	throw new ExcepcionNoHayDato("No hay dato a eliminar");

        return datoEliminado;
    }
}
