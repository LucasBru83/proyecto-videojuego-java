package org.ayed.tda.colaPrioridad;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.vector.VectorDinamico;

public class ColaPrioridad<T> {
    // NOTA: Implementar el vector con factor-of-two
    // para tener complejidades logarítmicas.
	// condición de prioridad dictada por el Comparador<T>
	
	private final int RAIZ = 0;
    private VectorDinamico<T> datos;
    private Comparador<T> comparador;
    
    /**
     * Intercambiar posicion de vectores O(1) para evitar reordenamiento del vector al remover.
     * @param indiceA indice del primer dato a intercambiar.
     * @param indiceB indice del segundo dato a intercambiar.
     */
    private void intercambiar(int indiceA, int indiceB) {
        T auxiliar = this.datos.obtener(indiceA);
        this.datos.cambiar(indiceA, this.datos.obtener(indiceB));
        this.datos.cambiar(indiceB, auxiliar);
    }
    
    /**
     * Reordena el Heap para mantener el invariante.
     * Desplaza datos hacia arriba, comparando el dato actual
     * con su padre, hasta cumplir con el invariante.
     * Inicia en el último dato del vector.
     * 
     * this.comparador.comparar(e1, e2) = -1 => e1 < e2
     * this.comparador.comparar(e1, e2) = 0 => e1 = e2
     * this.comparador.comparar(e1, e2) = 1 => e1 > e2
     * 
     *
    private void heapificarHaciaArriba() {
    	int tamanioHeap = this.tamanio();
    	int idxHijo = tamanioHeap - 1;
    	int idxPadre = (idxHijo - 1) / 2;
    	
    	T hijo = this.datos.obtener(idxHijo);
    	T padre = this.datos.obtener(idxPadre);
    	while (idxHijo > 0 && this.comparador.comparar(hijo, padre) == 1)
    	{
    		this.datos.eliminar(idxPadre); // Padre no se elimina del heap (memoria) porque esta siendo referenciado por T padre
    		this.datos.agregar(hijo, idxPadre); // insertamos el hijo en el lugar del padre
    		this.datos.eliminar(idxHijo);
    		this.datos.agregar(padre, idxHijo); // Insertamos el padre en el lugar del hijo
    		
    		idxHijo = idxPadre;
    		idxPadre = (idxHijo - 1) / 2;
    		
    		if (idxHijo > 0)
    		{
        		hijo = this.datos.obtener(idxHijo);
            	padre = this.datos.obtener(idxPadre);
    		}

    	}
    	
    }
    */
    
    /**
     * Reordena el Heap para mantener el invariante.
     * Desplaza datos hacia arriba, comparando el dato actual
     * con su padre, hasta cumplir con el invariante.
     * Inicia en el último dato del vector.
     * 
     * this.comparador.comparar(e1, e2) = -1 => e1 < e2
     * this.comparador.comparar(e1, e2) = 0 => e1 = e2
     * this.comparador.comparar(e1, e2) = 1 => e1 > e2
     * 
     */
    private void heapificarHaciaArriba() {
    	int tamanioHeap = this.tamanio();
    	int idxHijo = tamanioHeap - 1;
    	int idxPadre = (idxHijo - 1) / 2;
    	
    	T hijo = this.datos.obtener(idxHijo);
    	T padre = this.datos.obtener(idxPadre);
    	while (idxHijo > 0 && this.comparador.comparar(hijo, padre) == 1)
    	{
    		this.intercambiar(idxHijo, idxPadre); // Intercambiar el padre en lugar del hijo y visceversa.

    		idxHijo = idxPadre;
    		idxPadre = (idxHijo - 1) / 2;
    		
    		if (idxHijo > 0)
    		{
        		hijo = this.datos.obtener(idxHijo);
            	padre = this.datos.obtener(idxPadre);
    		}
    	}
    }
    
    /**
     * Reordena el Heap para mantener el invariante.
     * Desplaza datos hacia abajo, comparando el dato actual
     * con el hijo con mayor prioridad, hasta cumplir con el
     * invariante. Inicia en el primer dato del vector.
     *
    private void heapificarHaciaAbajo() {
    	int tamanioHeap = this.tamanio();
    	
    	int idxPadre = RAIZ;
    	int idxHijoIzq = 1;
    	int idxHijoDer = 2;
    	int idxHijo = -1;
    	T padre;
    	T hijo;
    	
    	
        if (idxHijoDer < tamanioHeap)
        {
            // Tiene ambos hijos
            if (this.comparador.comparar(this.datos.obtener(idxHijoIzq), this.datos.obtener(idxHijoDer)) >= 0)
                idxHijo = idxHijoIzq;
            else
                idxHijo = idxHijoDer;
            
        } else if (idxHijoIzq < tamanioHeap)
        {
            // Tiene SOLO el hijo izquierdo
            idxHijo = idxHijoIzq;
            
        }
        
        if (idxHijo != -1)
        {
        	padre = this.datos.obtener(idxPadre);
            hijo = this.datos.obtener(idxHijo);
        
    	
	    	while (idxHijo != -1 && this.comparador.comparar(hijo, padre) == 1)
	    	{
	    		this.datos.eliminar(idxPadre);
	    		this.datos.agregar(hijo, idxPadre);
	    		this.datos.eliminar(idxHijo);
	    		this.datos.agregar(padre, idxHijo);
	    		
	    		// Nuevo padre.
	    		idxPadre = idxHijo;
	    		padre = this.datos.obtener(idxPadre);
	    		
	    		// Nuevos Hijos.
	    		idxHijoIzq = 2 * idxPadre + 1; 
	    		idxHijoDer = 2 * idxPadre + 2; 
	    		
	    		if (idxHijoDer < tamanioHeap)
	    		{
	    			
	    			// Tiene ambos hijos
	    			if (this.comparador.comparar(this.datos.obtener(idxHijoIzq), this.datos.obtener(idxHijoDer)) >= 0)
	    	    		idxHijo = idxHijoIzq;
	    	    	else
	    	    		idxHijo = idxHijoDer;
	    	    	hijo = this.datos.obtener(idxHijo);
	    			
	    		} else if (idxHijoIzq < tamanioHeap)
	    		{
	    			// Tiene solo el hijo izquierdo
	    			idxHijo = idxHijoIzq;
	    			hijo = this.datos.obtener(idxHijo);
	    		} else
	    		{
	    			// Fin del vector
	    			idxHijo = -1;
	    		}
	    		
	    	}
        }
    }
    
    */
    
    /**
     * Reordena el Heap para mantener el invariante.
     * Desplaza datos hacia abajo, comparando el dato actual
     * con el hijo con mayor prioridad, hasta cumplir con el
     * invariante. Inicia en el primer dato del vector.
     */
    private void heapificarHaciaAbajo() {
    	int tamanioHeap = this.tamanio();
    	
    	int idxPadre = RAIZ;
    	int idxHijoIzq = 1;
    	int idxHijoDer = 2;
    	int idxHijo = -1;
    	T padre;
    	T hijo;
    	
    	
        if (idxHijoDer < tamanioHeap)
        {
            // Tiene ambos hijos
            if (this.comparador.comparar(this.datos.obtener(idxHijoIzq), this.datos.obtener(idxHijoDer)) >= 0)
                idxHijo = idxHijoIzq;
            else
                idxHijo = idxHijoDer;
            
        } else if (idxHijoIzq < tamanioHeap)
        {
            // Tiene SOLO el hijo izquierdo
            idxHijo = idxHijoIzq;
        }
        
        // Si tiene al menos un hijo...
        if (idxHijo != -1)
        {
        	padre = this.datos.obtener(idxPadre);
            hijo = this.datos.obtener(idxHijo);
        
    	
	    	while (idxHijo != -1 && this.comparador.comparar(hijo, padre) == 1)
	    	{
	    		this.intercambiar(idxPadre, idxHijo);
	    		
	    		// Nuevo padre.
	    		idxPadre = idxHijo;
	    		padre = this.datos.obtener(idxPadre);
	    		
	    		// Nuevos Hijos.
	    		idxHijoIzq = 2 * idxPadre + 1; 
	    		idxHijoDer = 2 * idxPadre + 2; 
	    		
	    		if (idxHijoDer < tamanioHeap)
	    		{
	    			// Tiene ambos hijos
	    			if (this.comparador.comparar(this.datos.obtener(idxHijoIzq), this.datos.obtener(idxHijoDer)) >= 0)
	    	    		idxHijo = idxHijoIzq;
	    	    	else
	    	    		idxHijo = idxHijoDer;
	    	    	hijo = this.datos.obtener(idxHijo);
	    			
	    		} else if (idxHijoIzq < tamanioHeap)
	    		{
	    			// Tiene solo el hijo izquierdo
	    			idxHijo = idxHijoIzq;
	    			hijo = this.datos.obtener(idxHijo);
	    		} else
	    		{
	    			// Fin del vector
	    			idxHijo = -1;
	    		}
	    	}
        }
    }

    /**
     * Constructor de ColaPrioridad.
     *
     * @param comparador Comparador a utilizar.
     *                   No puede ser nulo.
     * @throws ExcepcionColaPrioridad si el comparador es nulo.
     */
    public ColaPrioridad(Comparador<T> comparador) {
        if (comparador == null)
        	throw new ExcepcionColaPrioridad("ERROR: el comparador pasado al constructor es nulo");
        datos = new VectorDinamico<T>();
        this.comparador = comparador;
    }

    /**
     * Constructor de copia de ColaPrioridad.
     *
     * @param colaPrioridad Cola a copiar.
     *                      No puede ser nula.
     * @throws ExcepcionColaPrioridad si la cola es nula.
     */
    public ColaPrioridad(ColaPrioridad<T> colaPrioridad) {
        if (colaPrioridad == null)
        	throw new ExcepcionColaPrioridad("ERROR: La colaPrioridad a copiar por parametro no puede ser nula");
        this.datos = new VectorDinamico<T>(colaPrioridad.datos);
        this.comparador = colaPrioridad.comparador;
        
    }

    /**
     * Agrega el dato a la cola, manteniendo el invariante
     * del Heap.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
    	if (this.vacio())
    		this.datos.agregar(dato);
    	else
    	{
    		this.datos.agregar(dato);
        	this.heapificarHaciaArriba();
    	}
    		
    }

    /**
     * Elimina el siguiente dato de la cola (mayor prioridad),
     * manteniendo el invariante del Heap.
     *
     * @return el dato con mayor prioridad en la cola.
     * @throws ExcepcionColaPrioridad si la cola está vacía.
     */
    public T eliminar() {
    	if (this.vacio())
            throw new ExcepcionColaPrioridad("ERROR: Cola Prioridad vacía al eliminar");
    	
    	T eliminado = this.datos.obtener(RAIZ);
    	int tamanioHeap = this.tamanio();
    	int idxUltimo = tamanioHeap - 1;
    	
    	T ultimoDato = this.datos.obtener(idxUltimo); 

    	this.datos.cambiar(RAIZ, ultimoDato);
	    this.datos.eliminar(); // Eliminar el ultimo q ya fue llevado a la raiz [11, 20, 30, 40, ... , 11] (Eliminar el 11)
	    this.heapificarHaciaAbajo();
        return eliminado;
    }

    /**
     * Obtiene el siguiente dato de la cola (mayor prioridad).
     *
     * @return el dato con mayor prioridad en la cola.
     * @throws ExcepcionColaPrioridad si la cola está vacía.
     */
    public T siguiente() {
    	if (this.vacio())
    		throw new ExcepcionColaPrioridad("ERROR: Cola Prioridad vacía al consultar");

        return this.datos.obtener(RAIZ);
    }

    /**
     * Obtiene el tamaño de la cola.
     *
     * @return el tamaño de la cola.
     */
    public int tamanio() {

        return this.datos.tamanio();
    }

    /**
     * Evalúa si la cola está vacía.
     *
     * @return true si la cola está vacía.
     */
    public boolean vacio() {

        return (this.datos.tamanio() == 0);
    }
}
