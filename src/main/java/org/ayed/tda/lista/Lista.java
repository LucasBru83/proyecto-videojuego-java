package org.ayed.tda.lista;

import org.ayed.tda.iterador.Iterador;

public class Lista<T> {
    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int cantidadDatos;
    
    /**
     * Insertar Nodo en la lista.
     * @param nodoAuxiliar
     * @param nuevoNodo
     */
    private void insertarNodo(Nodo<T> nodoAuxiliar, Nodo<T> nuevoNodo)
    {
    	// PRIMERO enganchar el nodo anterior al nuevo para no perder la referencia
		nodoAuxiliar.anterior.siguiente = nuevoNodo;
		nuevoNodo.anterior = nodoAuxiliar.anterior;
		
		// Despues engancho el nuevo al auxiliar
		nodoAuxiliar.anterior = nuevoNodo;
		nuevoNodo.siguiente = nodoAuxiliar;
    }
    
    /**
     * Busca un dato en la lista empezando por la referencia al primero y subiendo sucesivamente con el cursor.
     * @param indice indice a buscar
     * @return el nodo buscado
     */
    private Nodo<T> buscarMitadInferior(int indice)
    {
        Nodo<T> nodoIteracion = this.primero;

        for (int i = 0; i < indice; i++)
        	nodoIteracion = nodoIteracion.siguiente;
        
        return nodoIteracion;
    }
    
    /**
     * Busca un dato en la lista empezando por la referencia al ultimo y bajando sucesivamente con el cursor.
     * @param indice indice a buscar
     * @return el nodo buscado
     */
    private Nodo<T> buscarMitadSuperior(int indice)
    {
        Nodo<T> nodoIteracion = this.ultimo;

        for (int i = this.cantidadDatos - 1; i > indice; i--)
        	nodoIteracion = nodoIteracion.anterior;
        
        return nodoIteracion;
    }
    
    /**
     * 	Obtener el nodo en el indice dado
     * <p>
     * Método válido solo para el paquete
     * 
     * @param indice indice del nodo
     * @return el nodo en ese indice
     */
    Nodo<T> obtenerNodo(int indice) {
        if (0 > indice || indice > this.cantidadDatos)
            throw new ExcepcionLista("ERROR: Indice fuera de rango al obtener nodo");

        Nodo<T> nodoResultado = null;

        if (indice < this.cantidadDatos)
        {
            if (indice <= this.cantidadDatos / 2)
                nodoResultado = buscarMitadInferior(indice);
            else
                nodoResultado = buscarMitadSuperior(indice);
        }

        return nodoResultado;
    }
    

    /**
     * Constructor de Lista.
     */
    public Lista() {
        this.primero = null;
        this.ultimo = null;
        this.cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Lista.
     *
     * @param lista Lista a copiar.
     *              No puede ser nula.
     * @throws ExcepcionLista si la lista es nula.
     */
    public Lista(Lista<T> lista) {
    	if (lista == null)
    		throw new ExcepcionLista("ERROR: Lista nula no puede copiarse");
        this.primero = lista.primero;
        this.ultimo = lista.ultimo;
        this.cantidadDatos = lista.cantidadDatos;
    }
    


    /**
     * Agrega un dato al final de la lista.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
    	Nodo<T> nuevoNodo = new Nodo<>(dato);

    	if (this.primero == null)
    	{
    		// Caso lista vacia
    		this.primero = nuevoNodo;
    		

    	} else
    	{
    		// Caso lista ya con tamanio > 0
        	nuevoNodo.anterior = this.ultimo;
        	this.ultimo.siguiente = nuevoNodo;
    	}
    	this.ultimo = nuevoNodo;	
    	this.cantidadDatos++;
    }
    

    /**
     * Agrega un dato a la lista en el índice indicado.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * >> 0 -> 1 -> 5 -> 3
     * agregar(4, 1);
     * >> 0 -> 4 -> 1 -> 5 -> 3
     * }
     * </pre>
     *
     * @param dato   Dato a agregar.
     * @param indice Índice en el que se inserta el dato.
     *               No puede ser negativo.
     *               No puede ser mayor que el tamaño de la lista.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public void agregar(T dato, int indice) {
    	if (0 > indice || indice > this.cantidadDatos)
    		throw new ExcepcionLista("ERROR: Indice fuera de rango al Lista.agregar(dato, indice)");
    	
    	int mitad = this.cantidadDatos / 2;
    	Nodo<T> nodoAuxiliar;
    	Nodo<T> nuevoNodo = new Nodo<>(dato);

    	if (this.cantidadDatos > 0)
    	{
	    	if (indice == this.cantidadDatos) // Caso ultimo
	    	{
	    		this.ultimo.siguiente = nuevoNodo;
	    		nuevoNodo.anterior = this.ultimo;
	        	this.ultimo = nuevoNodo;
	    	}
	    	else if (indice == 0) // Caso primero
	    	{
	    		this.primero.anterior = nuevoNodo;
	    		nuevoNodo.siguiente = this.primero;
	        	this.primero = nuevoNodo;
	    	}
	    	else // caso generico
	    	{
	    		if (mitad <= indice) // indice superior o justo en la mitad.
	    		{
	    			nodoAuxiliar = buscarMitadSuperior(indice);
	    			// Ahora nodoAuxiliar está parado en el nodo siguiente al espacio donde 
	    			// insertar el nuevo
	    			this.insertarNodo(nodoAuxiliar, nuevoNodo);
	    			
	    		} else
	    		{
	    			// Caso indice parte inferior
	    			// En este caso partimos desde this.primero
	    			nodoAuxiliar = buscarMitadInferior(indice);
	    			this.insertarNodo(nodoAuxiliar, nuevoNodo);
	    		}
	    	}
    	} else
    	{
    		// Caso lista vacia
    		this.primero = nuevoNodo;
    		this.ultimo = nuevoNodo;
    	}
    	
    	this.cantidadDatos++;
    	
    }

    /**
     * Elimina el último dato de la lista
     *
     * @return el dato eliminado.
     * @throws ExcepcionLista si la lista está vacía.
     */
    public T eliminar() {
    	if (this.vacio())
    		throw new ExcepcionLista("ERROR: lista vacia al eliminar");
    	
    	
    	T datoEliminado = this.ultimo.dato;
    	
    	if (this.cantidadDatos == 1)
    	{
    		this.primero = null;
    		this.ultimo = null;
    	}
    	else
    	{
        	this.ultimo.anterior.siguiente = null; // corto la referencia de nodo.siguiente
        	this.ultimo = this.ultimo.anterior; // corto la referencia de lista.ultimo

    	}
    	
    	this.cantidadDatos--;
        return datoEliminado;
    }

    /**
     * Elimina el dato de la lista en el índice indicado por parámetro.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * >> 0 -> 1 -> 5 -> 3
     * eliminar(1);
     * >> 0 -> 5 -> 3
     * }
     * </pre>
     *
     * @param indice Índice del dato a eliminar.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @return el dato eliminado.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public T eliminar(int indice) {
    	if (0 > indice || indice >= this.cantidadDatos)
        	throw new ExcepcionLista("ERROR: Indice incorrecto al obtener de la lista");
    	
    	Nodo<T> nodoEliminar = null;
    	
    	if (this.cantidadDatos == 1)
    	{
    		nodoEliminar = this.primero;
    		this.primero = null;
    		this.ultimo = null;
    	}
    	else if (0 == indice)
    	{
    		nodoEliminar = this.primero;
    		this.primero = this.primero.siguiente;
    		this.primero.anterior = null;
    		
    	} else if (indice == this.cantidadDatos - 1)
    	{
    		nodoEliminar = this.ultimo;
    		this.ultimo = this.ultimo.anterior;
    		this.ultimo.siguiente = null;
    		
    	} else
    	{
    		if (indice > this.cantidadDatos/2)
        		nodoEliminar = buscarMitadSuperior(indice);
        	else
        		nodoEliminar = buscarMitadInferior(indice);
        	
        	if (nodoEliminar != null)
        	{
        		nodoEliminar.anterior.siguiente = nodoEliminar.siguiente;
        		nodoEliminar.siguiente.anterior = nodoEliminar.anterior;
        	}
    	}
    	this.cantidadDatos--;
        return nodoEliminar.dato;
    }


    
    /**
     * Obtiene el dato de la lista en el índice indicado.
     *
     * @param indice Índice del dato a obtener.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @return el dato en el índice indicado.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public T dato(int indice) {
        if (0 > indice || indice >= this.cantidadDatos)
        	throw new ExcepcionLista("ERROR: Indice incorrecto al obtener de la lista");

        Nodo<T> nodo = null;
        
        if ((this.cantidadDatos / 2) >= indice)
        {
        	// El indice se encuentra en la mitad inferior (o justo en la mitad)
        	// Es decir, hago el bucle arrancando por this.primero
        	nodo = buscarMitadInferior(indice);
        } else
        {
        	// Arranco por la mitad superior
        	nodo = buscarMitadSuperior(indice);
        }
        
        return nodo.dato;
    }

    /**
     * Modifica el dato de la lista en el índice indicado
     * por el dato indicado por parámetro.
     *
     * @param indice Índice del dato a modificar.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public void modificarDato(T dato, int indice) {
    	if (0 > indice || indice >= this.cantidadDatos)
        	throw new ExcepcionLista("ERROR: Indice incorrecto al obtener de la lista");
    	Nodo<T> nodoModificar = null;
    	
    	if (indice > this.cantidadDatos/2)
    		nodoModificar = buscarMitadSuperior(indice);
    	else
    		nodoModificar = buscarMitadInferior(indice);
    	
    	if (nodoModificar != null)
    		nodoModificar.dato = dato;
    	
    }

    /**
     * Obtiene el tamaño de la lista.
     *
     * @return el tamaño de la lista.
     */
    public int tamanio() {
        return this.cantidadDatos;
    }

    /**
     * Evalúa si la lista está vacía.
     *
     * @return true si la lista está vacía.
     */
    public boolean vacio() {
        return (this.cantidadDatos == 0);
    }
    
    
    /**
     * Obtiene un iterador bidireccional posicionado
     * en el primer dato de la lista.
     *
     * @return el iterador.
     * @see Iterador
     */
    public Iterador<T> iterador() {
    	 return new IteradorLista<>(this);
    }

    /**
     * Obtiene un iterador bidireccional posicionado
     * en el índice indicado por parámetro.
     *
     * @param indice Índice del nodo inicial del iterador.
     *               No puede ser negativo.
     *               No puede ser mayor que el tamaño de la lista.
     * @return el iterador.
     * @throws ExcepcionLista si el índice no es válido.
     * @see Iterador
     */
    public Iterador<T> iterador(int indice) {
    	if (0 > indice || indice > this.cantidadDatos)
            throw new ExcepcionLista("ERROR: Indice fuera de rango al crear el iterador");

        return new IteradorLista<>(this, indice);
    }
}
