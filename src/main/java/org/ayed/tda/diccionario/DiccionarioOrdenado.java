package org.ayed.tda.diccionario;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.lista.Cola;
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

        // Recorrido RID (preorden)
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
    	
    	Nodo<C, V> nodoSucesor;
    	if (nodo.hijoDerecho != null)
    	{
    		// Tiene hijo derecho
    		nodoSucesor = nodo.hijoDerecho;
    		while (nodoSucesor.hijoIzquierdo != null)
    			nodoSucesor = nodoSucesor.hijoIzquierdo;
    		
    	} else
    	{ 
    		// No tiene hijo derecho, escalar y el primer padre de h izquierdo
    		nodoSucesor = nodo;
            while (nodoSucesor.padre != null && nodoSucesor == nodoSucesor.padre.hijoDerecho)
                nodoSucesor = nodoSucesor.padre;
            nodoSucesor = nodoSucesor.padre;
    		
    	} 
        return nodoSucesor;
    }
    
    /**
     * Busca un nodo en el arbol a partir de su clave
     * @param clave clave del nodo a buscar
     * @return el nodo o null si no se encuentra en el arbol
     */
    private Nodo<C, V> buscarNodo(C clave) {
        Nodo<C, V> nodoActual = this.raiz;
        boolean encontrado = false;
        int comparacion = 0;

        while (nodoActual != null && !encontrado) {
            comparacion = this.comparador.comparar(clave, nodoActual.clave);
            if (comparacion == 0)
                encontrado = true;
            else if (comparacion == -1)
                nodoActual = nodoActual.hijoIzquierdo;
            else
                nodoActual = nodoActual.hijoDerecho;
        }

        return nodoActual;
    }
    
    /**
     * Actualiza las referencias del padre del nodo a reemplazar (original)
     * @param original Nodo que será reemplazado, no puede ser nulo.
     * @param reemplazo Nodo a reemplazar, puede ser nulo.
     * 
     */
    private void reemplazarEnPadre(Nodo<C, V> original, Nodo<C, V> reemplazo)
    {
    	Nodo<C, V> padreOriginal = original.padre;

    	if (padreOriginal == null) // No tiene padre (caso raiz)
            this.raiz = reemplazo;
        else if (padreOriginal.hijoIzquierdo == original) // Es hijo izquierdo
            padreOriginal.hijoIzquierdo = reemplazo;
        else
            padreOriginal.hijoDerecho = reemplazo; // Es hijo derecho

        if (reemplazo != null)
            reemplazo.padre = padreOriginal;

    }
    
    /**
     * Elimina un nodo con un hijo solo (izquierdo o derecho)
     * @param nodoEliminado nodo a eliminar, no puede ser nulo.
     */
    private void eliminarNodoConUnHijo(Nodo<C, V> nodoEliminado) {
        Nodo<C, V> nodoHijo;

        if (nodoEliminado.hijoIzquierdo != null)
            nodoHijo = nodoEliminado.hijoIzquierdo;
        else
            nodoHijo = nodoEliminado.hijoDerecho;

        reemplazarEnPadre(nodoEliminado, nodoHijo);
    }
    
    /**
     * Elimina del árbol un nodo con dos hijos usando su sucesor inmediato.
     *
     * @param nodoEliminado Nodo a eliminar. No puede ser nulo.
     *
     * Pre: nodoEliminado.hijoIzquierdo != null y nodoEliminado.hijoDerecho != null.
     * Post: el sucesor inmediato ocupa el lugar del eliminado y se conserva
     *       el orden del ABB.
     */
    private void eliminarNodoConDosHijos(Nodo<C, V> nodoEliminado) {
        Nodo<C, V> nodoSucesor = obtenerSucesorInmediato(nodoEliminado);
        Nodo<C, V> padreSucesor = nodoSucesor.padre;
        Nodo<C, V> hijoDerechoSucesor = nodoSucesor.hijoDerecho;

        if (padreSucesor != nodoEliminado) {
            padreSucesor.hijoIzquierdo = hijoDerechoSucesor;
            if (hijoDerechoSucesor != null)
                hijoDerechoSucesor.padre = padreSucesor;

            nodoSucesor.hijoDerecho = nodoEliminado.hijoDerecho;
            nodoEliminado.hijoDerecho.padre = nodoSucesor;
        }

        nodoSucesor.hijoIzquierdo = nodoEliminado.hijoIzquierdo;
        nodoEliminado.hijoIzquierdo.padre = nodoSucesor;

        reemplazarEnPadre(nodoEliminado, nodoSucesor);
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
    	{
	    	raiz = nuevoNodo;
	    	this.cantidadDatos++;
    	}
    	else
    	{
    		// nodoAux = nodo del arbol recorrido en ese momento del bucle (raiz de un subarbol)
    		comparacion = this.comparador.comparar(clave, nodoAux.clave);
    		while (comparacion != 0 && !terminado)
    		{
    			// Caso 1 y 2 de inserción. Caso 3 y 4 Bucle.
    			if (comparacion == -1 && nodoAux.hijoIzquierdo == null)
    			{
    				// 1
    				// No tiene hijo izquierdo y la clave es menor a la clave
    				// comparada del arbol => insercion.
    				nodoAux.hijoIzquierdo = nuevoNodo;
    				nuevoNodo.padre = nodoAux;
    				terminado = true;
    				this.cantidadDatos++;
    			}
    			else if (comparacion == 1 && nodoAux.hijoDerecho == null)
    			{
    				// 2
    				// clave del nodo a agregar es mayor que la clave de nodoAux
    				// y no tiene hijo derecho (insercion)
    				nodoAux.hijoDerecho = nuevoNodo;
    				nuevoNodo.padre = nodoAux;
    				terminado = true;
    				this.cantidadDatos++;
    			}
    			else if (comparacion == -1 && nodoAux.hijoIzquierdo != null)
    			{
    				//3
    				// nodo a agregar es MENOR que la clave de nodoAux y tiene hijo izquierdo
    				nodoAux = nodoAux.hijoIzquierdo;
    				comparacion = this.comparador.comparar(clave, nodoAux.clave);
    			}
    			else if (comparacion == 1 && nodoAux.hijoDerecho != null)
    			{
    				// 4
    				// nodo a agregar es MAYOR que la clave de nodoAux y tiene hijo derecho
    				nodoAux = nodoAux.hijoDerecho;
    				comparacion = this.comparador.comparar(clave, nodoAux.clave);
    			}
    			
    		}
    		
    		// 5
    		// En caso de que finalice el bucle porque lo encontró en el árbol:
    		// Devolver anterior y reemplazar por nuevo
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
        // Casos: c) eliminar hoja, b) eliminar interno 1 hijo y a) eliminar interno con 2 hijos.
    	
    	V valorEliminado = null;
    	int comparacion;

    	Nodo<C, V> nodoEliminado = buscarNodo(clave);
    	if (nodoEliminado != null)
    	{	
    		valorEliminado = nodoEliminado.valor;
    		// c
    		if (nodoEliminado.hijoDerecho != null && nodoEliminado.hijoIzquierdo != null)
    			eliminarNodoConDosHijos(nodoEliminado);
    		// b
    		else if (nodoEliminado.hijoDerecho != null || nodoEliminado.hijoIzquierdo != null)
    			eliminarNodoConUnHijo(nodoEliminado);
    		// a
    		else
    			reemplazarEnPadre(nodoEliminado, null);
    		this.cantidadDatos--;
    	}
    	
        return valorEliminado;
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
        Nodo<C, V> nodoBuscado = null;
        V valorBuscado = null;
        nodoBuscado = buscarNodo(clave);
        if (nodoBuscado != null)
        	valorBuscado = nodoBuscado.valor;
        
        return valorBuscado;
    }

    /**
     * Fórmula recursiva para recorrer en in Order el ABB
     * 
     * <p>
     * 	NOTA: el metodo devuelve el ABB ordenado
     * @param raizAux sub raices que se irán iterando por el arbol (primera llamada raiz original)
     * @param recorrido lista final en in orden del ABB
     */
    private void recorrerInorder(Nodo<C, V> raizAux, Lista<Tupla<C, V>> recorrido)
    {
    	if (raizAux != null)
    	{
    		recorrerInorder(raizAux.hijoIzquierdo, recorrido);
    		Tupla<C, V> dato = new Tupla<>(raizAux.clave, raizAux.valor);
    		recorrido.agregar(dato);
    		recorrerInorder(raizAux.hijoDerecho, recorrido);
    	}
    		
    }
    
    /**
     * Devuelve el recorrido inorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> inorder() {
    	
    	Lista<Tupla<C, V>> listaInorder = new Lista<>();
    	
    	if (this.raiz != null)
    		recorrerInorder(this.raiz, listaInorder);	
    	
        return listaInorder;
    }

    /**
     * Fórmula recursiva para recorrer en Pre Order el ABB
     * 
     * @param raizAux sub raices que se irán iterando por el arbol (primera llamada raiz original)
     * @param recorrido lista final en pre order del ABB
     */
    private void recorrerPreorder(Nodo<C, V> raizAux, Lista<Tupla<C, V>> recorrido)
    {
    	if (raizAux != null)
    	{
    		Tupla<C, V> dato = new Tupla<>(raizAux.clave, raizAux.valor);
    		recorrido.agregar(dato);
    		recorrerPreorder(raizAux.hijoIzquierdo, recorrido);
    		recorrerPreorder(raizAux.hijoDerecho, recorrido);
    	}
    		
    }
    
    /**
     * Devuelve el recorrido preorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> preorder() {
    	Lista<Tupla<C, V>> listaPreorder = new Lista<>();

    	if (this.raiz != null)
    		recorrerPreorder(this.raiz, listaPreorder);
    	
        return listaPreorder;
    }
    /**
     * Fórmula recursiva para recorrer en Post Order el ABB
     * 
     * @param raizAux sub raices que se irán iterando por el arbol (primera llamada raiz original)
     * @param recorrido lista final en post order del ABB
     */
    private void recorrerPostorder(Nodo<C, V> raizAux, Lista<Tupla<C, V>> recorrido)
    {
    	if (raizAux != null)
    	{
    		recorrerPostorder(raizAux.hijoIzquierdo, recorrido);
    		recorrerPostorder(raizAux.hijoDerecho, recorrido);
    		Tupla<C, V> dato = new Tupla<>(raizAux.clave, raizAux.valor);
    		recorrido.agregar(dato);
    	}
    		
    }

    /**
     * Devuelve el recorrido postorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> postorder() {
    	Lista<Tupla<C, V>> listaPostorder = new Lista<>();

    	if (this.raiz != null)
    		recorrerPostorder(this.raiz, listaPostorder);

        return listaPostorder;
    }

    /**
     * Devuelve el recorrido en ancho del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> ancho() {
    	Lista<Tupla<C, V>> listaAncho = new Lista<>();
    	Cola<Nodo<C, V>> cola = new Cola<>();
    	
    	Nodo<C, V> nodoIterador = this.raiz;
    	if (this.raiz != null)
    	{
    		cola.agregar(nodoIterador);
        	
        	while (!cola.vacio())
        	{
        		nodoIterador = cola.eliminar();
        		listaAncho.agregar(new Tupla<>(nodoIterador.clave, nodoIterador.valor));
        		
        		if (nodoIterador.hijoIzquierdo != null)
        			cola.agregar(nodoIterador.hijoIzquierdo);
        		if (nodoIterador.hijoDerecho != null)
        			cola.agregar(nodoIterador.hijoDerecho);
        	}
    	}

        return listaAncho;
    }

    /**
     * Obtiene el tamaño del diccionario.
     *
     * @return el tamaño del diccionario.
     */
    public int tamanio() {
        return this.cantidadDatos;
    }

    /**
     * Evalúa si el diccionario está vacío.
     *
     * @return true si el diccionario está vacío.
     */
    public boolean vacio() {
        return (this.cantidadDatos == 0);
    }
}
