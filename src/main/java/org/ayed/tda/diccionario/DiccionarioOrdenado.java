package org.ayed.tda.diccionario;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.tupla.Tupla;

/* Anotaciones
 * 
 *  El diccionario es un ABB */

/**
 * Diccionario asociativo (clave, valor) que mantiene
 * el orden de los datos en base a su clave y al
 * comparador utilizado. Está implementado con un
 * árbol binario de búsqueda no balanceado.
 *
 * @param <C> El tipo de dato de la clave.
 *            Este tipo debe ser comparable.
 * @param <V> El tipo de dato del valor.
 *            Este tipo no necesita ser comparable obligatoriamente,
 *            pero puede ser útil para el usuario si se decide
 *            implementar métodos para consultar si un valor está
 *            en el diccionario.
 */
public class DiccionarioOrdenado<C, V> {
    private Nodo<C, V> raiz;
    private Comparador<C> comparador;
    private int cantidadDatos;

    /**
     * Constructor.
     *
     * @param comparador Comparador a utilizar.
     *                   No puede ser nulo.
     * @throws ExcepcionDiccionario si el comparador es nulo.
     */
    public DiccionarioOrdenado(Comparador<C> comparador) {
        if (comparador == null)
        	throw new ExcepcionDiccionario("ERROR: Comparador nulo al construir un DiccionarioOrdenado");
        
        raiz = null;
        this.comparador = comparador;
        this.cantidadDatos = 0;
    }

    /**
     * Clonar recursivamente un subarbol mediante un recorrido pre orden (raiz, hijo izq, hijo der)
     * 
     * @param raiz raiz del subarbol a copiar
     * @param padre padre de las sub-raiz de los subarboles (el primero viene null, ya que la raiz principal no tiene padre nunca)
     * @return la nueva raiz copiada
     */
    private Nodo<C, V> clonarSubarbol(Nodo<C, V> raiz, Nodo<C, V> padre) {
        if (raiz == null)
            return null;
        
        Nodo<C, V> copiaRaiz = new Nodo<>(raiz.clave, raiz.valor, padre);

        // RID (preorden)
        copiaRaiz.hijoIzquierdo = clonarSubarbol(raiz.hijoIzquierdo, copiaRaiz);
        copiaRaiz.hijoDerecho = clonarSubarbol(raiz.hijoDerecho, copiaRaiz);

        return copiaRaiz;
    }
    
    /**
     * Constructor de copia de DiccionarioOrdenado.
     * <p>
     * TIP: Implementar un método que clone un subárbol.
     *
     * @param diccionarioOrdenado Diccionario a copiar.
     *                            No puede ser nulo.
     * @throws ExcepcionDiccionario si el diccionario es nulo.
     */
    public DiccionarioOrdenado(DiccionarioOrdenado<C, V> diccionarioOrdenado) {
        if (diccionarioOrdenado == null)
        	throw new ExcepcionDiccionario("ERROR: Constructor copia obtuvo diccionarioOrdenado nulo");
        this.comparador = diccionarioOrdenado.comparador;
        this.cantidadDatos = diccionarioOrdenado.cantidadDatos;
        this.raiz = clonarSubarbol(diccionarioOrdenado.raiz, null);
    }

    /**
     * Obtiene el sucesor inmediato del nodo.
     *
     * @param nodo Nodo inicial.
     * @return el sucesor inmediato.
     */
    private Nodo<C, V> obtenerSucesorInmediato(Nodo<C, V> nodo) {
    	
    	Nodo<C, V> nodoAux;
    	if (nodo.hijoDerecho != null)
    	{
    		// Buscamos el inmediato superior
    		nodoAux = nodo.hijoDerecho;
    		while (nodoAux.hijoIzquierdo != null)
    			nodoAux = nodoAux.hijoIzquierdo;
    		
    	} else if (nodo.hijoIzquierdo != null)
    	{
    		// Buscamos el inmediato inferior
    		nodoAux = nodo.hijoIzquierdo;
    		while (nodoAux.hijoDerecho != null)
    			nodoAux = nodoAux.hijoDerecho;
    	} else
    		nodoAux = nodo;
    	
        return nodoAux;
    }

    /**
     * Agrega un mapeo {clave, valor} al diccionario.
     * Si ya existía la clave en el diccionario, reemplaza
     * el valor anterior y lo devuelve.
     *
     * @param clave Clave a agregar.
     * @param valor Valor a agregar.
     * @return el valor anterior. Si no había un valor
     * anterior, devuelve null.
     */
    public V agregar(C clave, V valor) {
        // TODO: Completar.
    	Nodo<C, V> nuevoNodo = new Nodo<>(clave, valor, null);
    	Nodo<C, V> nodoAux = raiz;
    	V valorAux = null;
    	int comparacion;
    	boolean terminado = false;
    	// Primer caso
    	if (raiz == null)
	    	raiz = nuevoNodo;
    	else
    	{
    		comparacion = this.comparador.comparar(clave, nodoAux.clave);
    		while (comparacion != 0 && !terminado)
    		{
    			if (comparacion == -1 && nodoAux.hijoIzquierdo == null)
    			{
    				// No tiene hijo izquierdo y la clave es menor al mismo = insercion.
    				nodoAux.hijoIzquierdo = nuevoNodo;
    				nuevoNodo.padre = nodoAux;
    				terminado = true;
    				this.cantidadDatos++;
    			}
    			else if (comparacion == 1 && nodoAux.hijoDerecho == null)
    			{
    				nodoAux.hijoDerecho = nuevoNodo;
    				nuevoNodo.padre = nodoAux;
    				terminado = true;
    				this.cantidadDatos++;
    			}
    			else if (comparacion == -1 && nodoAux.hijoIzquierdo != null)
    			{
    				nodoAux = nodoAux.hijoIzquierdo;
    				comparacion = this.comparador.comparar(clave, nodoAux.clave);
    			}
    			else if (comparacion == 1 && nodoAux.hijoDerecho != null)
    			{
    				nodoAux = nodoAux.hijoDerecho;
    				comparacion = this.comparador.comparar(clave, nodoAux.clave);
    			}
    			
    		}
    		
    		if (comparacion == 0)
    		{
    			valorAux = nodoAux.valor;
    			nodoAux.valor = valor;
    		}
    	}
        return valorAux;
    }

    /**
     * Elimina un mapeo {clave, valor} del diccionario,
     * si existe. Si no existe, el diccionario queda en
     * el mismo estado.
     * <p>
     * NOTA: Para eliminar nodos interiores, se utiliza
     * el sucesor inmediato.
     * Alternar bajas entre inferior y superior para que el árbol no quede desbalanceado.

     *
     * @param clave Clave a eliminar.
     * @return el valor eliminado. Si no se eliminó
     * un valor, devuelve null.
     */
    public V eliminar(C clave) {
        // TODO: Completar.
        return (V) new Object();
    }

    /**
     * Obtiene un mapeo {clave, valor} del diccionario,
     * si existe.
     *
     * @param clave Clave a buscar.
     * @return el valor buscado. Si no existe, devuelve
     * null.
     */
    public V obtenerValor(C clave) {
        // TODO: Completar.
        return (V) new Object();
    }

    /**
     * Devuelve el recorrido inorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> inorder() {
        // TODO: Completar.
        return new Lista<>();
    }

    /**
     * Devuelve el recorrido preorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> preorder() {
        // TODO: Completar.
        return new Lista<>();
    }

    /**
     * Devuelve el recorrido postorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> postorder() {
        // TODO: Completar.
        return new Lista<>();
    }

    /**
     * Devuelve el recorrido en ancho del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> ancho() {
        // TODO: Completar.
        return new Lista<>();
    }

    /**
     * Obtiene el tamaño del diccionario.
     *
     * @return el tamaño del diccionario.
     */
    public int tamanio() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Evalúa si el diccionario está vacío.
     *
     * @return true si el diccionario está vacío.
     */
    public boolean vacio() {
        // TODO: Completar.
        return true;
    }
}
