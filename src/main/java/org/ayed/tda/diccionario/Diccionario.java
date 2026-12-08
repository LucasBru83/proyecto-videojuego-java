package org.ayed.tda.diccionario;

import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.tupla.Tupla;
import org.ayed.tda.vector.VectorEstatico;

/**
 * Diccionario asociativo (clave, valor) que NO
 * mantiene necesariamente el orden de los datos.
 * Está implementado con un hash abierto.
 *
 * @param <C> El tipo de dato de la clave.
 *            Este tipo debe implementar el método {@code equals}
 *            e, idealmente, el método {@code hashCode}.
 * @param <V> El tipo de dato del valor.
 *            Este tipo no necesita ser comparable obligatoriamente,
 *            pero puede ser útil para el usuario si se decide
 *            implementar métodos para consultar si un valor está
 *            en el diccionario.
 */
public class Diccionario<C, V> {
    private VectorEstatico<Lista<Tupla<C, V>>> datos;
    private static final double FACTOR_DEFAULT = 0.8;
    private double factorDeCarga;
    private int tamanioTabla;
    private int cantidadDatos;

    /**
     * Función de hash. Obtiene el hash de la clave.
     *
     * @param clave Clave a hashear.
     * @return el hash.
     */
    private int hashear(C clave) {
        if (clave == null) {
            return 0;
        }
        int hash = clave.hashCode();
        return hash ^ hash >>> 16;
    }

    /**
     * Obtiene el índice de la tabla para la clave.
     *
     * @param clave Clave a acceder.
     * @return el índice de la clave.
     */
    private int obtenerIndice(C clave) {
        return hashear(clave) % tamanioTabla;
    }
    
    private int obtenerIndiceNormalizado(C clave, int tamanio) {
        int indice = hashear(clave) % tamanio;
        if (indice < 0)
            indice = indice + tamanio;
        return indice;
    }

    private int obtenerIndiceNormalizado(C clave) {
        return obtenerIndiceNormalizado(clave, this.tamanioTabla);
    }

    /**
     * Retorna true si el numero recibido por parametro es primo, false de lo contrario.
     * @param numero numero a evaluar
     * @return true o false.
     */
    private boolean esPrimo(int numero)
    {
    	boolean esPrimo = numero >= 2;
    	int i = 2;
    	
    	// seguir regla si Numero = a * b => a <= b => a <= raiz(numero). Basta con probar hasta raiz(n)
    	while (i <= (numero / i) && esPrimo)
    	{
    		if (numero % i == 0)
    			esPrimo = false;
    		i++;
    	}
    	
    	return esPrimo;
    }
    
    /*
     * Retorna true si el numero recibido por parametro es primo, false de lo contrario.
     * @param numero numero a evaluar
     * @return true o false.
     *
    private boolean esPrimo(int numero)
    {
    	boolean esPrimo = true;
    	int i = 2;
    	while (i < numero && esPrimo)
    	{
    		if (numero % i == 0)
    			esPrimo = false;
    		i++;
    	}
    	
    	return esPrimo;
    }
    */
    
    /**
     * Devuelve el menor primo estrictamente mayor que division.
     * Pre: Divsion debe no ser null
     * Post: devuelve un número primo >= 3 y > division.
     *
     * @param division valor de referencia.
     * @return el próximo primo.
     */
    private int proximoPrimo(double division) {
    	int candidato = (int) division + 1;
    	boolean primoEncontrado = false;
    	if (candidato < 3) 
    	{
    		candidato = 3;
    		primoEncontrado = true;
    	}
    	
    	while (!primoEncontrado)
    	{
    		if (esPrimo(candidato)) 
    			primoEncontrado = true;
    		else 
    			candidato++;
    	}
    	return candidato;
    }
    
    /**
     * Calcula el tamaño de la tabla.
     * Debe ser el primer número primo (mayor dispersion) que permita guardar
     * la cantidad de datos deseada, según el factor de
     * carga a utilizar.
     *
     * @param tamanio Cantidad de datos a guardar. NO puede ser negativo.
     *                Ya validado.
     * @return el tamaño de la tabla.
     */
    private int calcularTamanioTabla(int tamanio) {
        double division = tamanio / this.factorDeCarga;
        int tamanioTabla = Math.max(3, proximoPrimo(division));
    	return tamanioTabla;
    }
    
    /**
     * Recorrer el vector Estatico datos e inicializar sus listas.
     * Lista<Tupla<C, V>>
     */
    private void inicializarListas() {
    	for (int i = 0; i < tamanioTabla; i++) {
            this.datos.asignar(i, new Lista<>());
        }

    }
    
    /**
     * Busca en una lista de tuplas la clave indicada. Si la encuentra, devuelve el indice.
     * Si no la encuentra, devuelve -1.
     * 
     * @param lista Lista donde buscar
     * @param clave a buscar
     * @return posicion de la lista o -1 si no la encontró.
     */
    private int obtenerIndiceLista(Lista<Tupla<C, V>> lista, C clave) {
    	int indiceLista = -1;
    	boolean encontrado = false;
    	int i = 0;
    	Tupla<C, V> tuplaAux = null;
    	while (i < lista.tamanio() && !encontrado)
    	{
    		tuplaAux = lista.dato(i);
    		if (tuplaAux.clave().equals(clave))
    		{
    			encontrado = true;
    			indiceLista = i;
    		}
    		i++;
    	}
    	
    	return indiceLista;
    }
    
    /**
     * Redimensiona el diccionario cuando cantidadDatos + 1 supera al tamanio del a tabla.
     * Crea una tabla nueva, se reinsertan todos los pares con el nuevo modulo.
     */
    private void redimensionar() {
    	int nuevoTamanio = proximoPrimo(this.tamanioTabla * 2);
        VectorEstatico<Lista<Tupla<C, V>>> nuevaTabla = new VectorEstatico<>(nuevoTamanio);
        Lista<Tupla<C, V>> listaIndice;
        Tupla<C, V> tuplaAux;
        int nuevoIndice;
        for (int i = 0; i < nuevoTamanio; i++) 
            nuevaTabla.asignar(i, new Lista<>());
        

        for (int i = 0; i < this.tamanioTabla; i++)
        {
            listaIndice = this.datos.obtener(i);

            for (int j = 0; j < listaIndice.tamanio(); j++)
            {
                tuplaAux = listaIndice.dato(j);
                nuevoIndice = obtenerIndiceNormalizado(tuplaAux.clave(), nuevoTamanio);
                nuevaTabla.obtener(nuevoIndice).agregar(tuplaAux);
            }
        }

        datos = nuevaTabla;
        tamanioTabla = nuevoTamanio;
    }

    /**
     * Constructor.
     * <p>
     * NOTA: El tamaño de la tabla debe ser el primer número
     * primo que permita guardar la cantidad de datos deseada,
     * según el factor de carga a utilizar.
     *
     * @param tamanio       Cantidad de datos a guardar.
     *                      Debe ser positivo.
     * @param factorDeCarga Factor de carga a utilizar.
     *                      Debe estar entre 0 y 1.
     * @throws ExcepcionDiccionario si el tamaño o el factor
     *                              de carga no es válido.
     */
    public Diccionario(int tamanio, double factorDeCarga) {
    	 if (tamanio < 0)
    		 throw new ExcepcionDiccionario("ERROR: El tamaño no puede ser negativo.");
    	 if (factorDeCarga <= 0 || factorDeCarga > 1) 
    		 throw new ExcepcionDiccionario("ERROR: El factor de carga debe ser mayor a 0 y menor o igual a 1.");
    	    
    	 this.factorDeCarga = factorDeCarga;
    	 if (tamanio > 2)
    		 this.tamanioTabla = calcularTamanioTabla(tamanio); // Garantiza un minimo (3)
    	 else
    		 this.tamanioTabla = 3;
    	 
    	 this.cantidadDatos = 0;
    	 this.datos = new VectorEstatico<>(tamanioTabla);

    	 inicializarListas();
    }

    /**
     * Constructor. Usa el factor de carga por defecto.
     *
     * @param tamanio Cantidad de datos a guardar.
     *                Debe ser positivo.
     * @throws ExcepcionDiccionario si el tamaño no es válido.
     */
    public Diccionario(int tamanio) {
        this(tamanio, FACTOR_DEFAULT);
    }

    /**
     * Constructor de copia de Diccionario.
     *
     * @param diccionario Diccionario a copiar.
     *                    No puede ser nulo.
     * @throws ExcepcionDiccionario si el diccionario es nulo.
     */
    public Diccionario(Diccionario<C, V> diccionario) {
    	if (diccionario == null)
    		throw new ExcepcionDiccionario("ERROR: El diccionario a copiar es null");
    	
        this.factorDeCarga = diccionario.factorDeCarga;
        this.tamanioTabla = diccionario.tamanioTabla;
        datos = new VectorEstatico<>(tamanioTabla);
        
        Lista<Tupla<C, V>> copia;
        Lista<Tupla<C, V>> original;
        for (int i = 0; i < tamanioTabla; i++)
        {
            copia = new Lista<>();
            original = diccionario.datos.obtener(i);
            for (int j = 0; j < original.tamanio(); j++)
                copia.agregar(original.dato(j));
            
            datos.asignar(i, copia);
        }

        cantidadDatos = diccionario.cantidadDatos;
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
        V valorAnterior = null;
    	int indiceClave = obtenerIndiceNormalizado(clave);
    	int indiceLista;
    	Tupla<C, V> tuplaNueva = new Tupla<>(clave, valor);
    	Lista<Tupla<C,V>> listaIndice = this.datos.obtener(indiceClave);
    	
    	// Busca el valor por la clave hasheada
    	indiceLista = obtenerIndiceLista(listaIndice, clave); 
    	
    	if (indiceLista == -1)
    	{
    		if (this.cantidadDatos + 1 > this.tamanioTabla * this.factorDeCarga)
    		{
    			redimensionar();
    			indiceClave = obtenerIndiceNormalizado(clave);
    			listaIndice = this.datos.obtener(indiceClave);
    		}
    		listaIndice.agregar(tuplaNueva);
    		this.cantidadDatos++;
    	}
    	else
    	{
    		valorAnterior = listaIndice.eliminar(indiceLista).valor();
    		listaIndice.agregar(tuplaNueva);
    	}
        return valorAnterior;
    }

    /**
     * Elimina un mapeo {clave, valor} del diccionario,
     * si existe. Si no existe, el diccionario queda en
     * el mismo estado.
     * 
     *
     * @param clave Clave a eliminar.
     * @return el valor eliminado. Si no se eliminó
     * un valor, devuelve null.
     */
    public V eliminar(C clave) {
    	int indiceClave = obtenerIndiceNormalizado(clave);
    	boolean encontrado = false;
    	
    	Lista<Tupla<C, V>> listaIndice = this.datos.obtener(indiceClave);
    	Iterador<Tupla<C, V>> cursor = listaIndice.iterador();
    	Tupla<C, V> datoAux;
    	V valorEliminado = null;
    	
    	while (cursor.haySiguiente() && !encontrado)
    	{
    		datoAux = cursor.dato();
    		if (datoAux.clave().equals(clave))
    		{
    			datoAux = cursor.eliminar();
    			valorEliminado = datoAux.valor();
    			encontrado = true;
    			this.cantidadDatos--;
    		} else
    			cursor.siguiente();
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
    	V valorExistente = null;
    	boolean encontrado = false;
    	int indiceLista = obtenerIndiceNormalizado(clave);
    	
    	Lista<Tupla<C, V>> listaIndice = this.datos.obtener(indiceLista);
    	Iterador<Tupla<C, V>> cursor = listaIndice.iterador();
    	Tupla<C, V> datoAux;
    	
    	while (cursor.haySiguiente() && !encontrado)
    	{
    		datoAux = cursor.dato();
    		if (datoAux.clave().equals(clave))
    		{
    			valorExistente = datoAux.valor();
    			encontrado = true;
    		} else
    			cursor.siguiente();
    	}
        return valorExistente;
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

    /**
     * Obtiene una lista de todos los valores.
     * Este método es para testear el TDA, no
     * utilizar en el proyecto.
     *
     * @return los valores.
     */
    public Lista<V> valores() {
        Lista<V> valores = new Lista<>();
        Iterador<Tupla<C, V>> iterador;
        for (int i = 0; i < tamanioTabla; i++) {
            iterador = this.datos.obtener(i).iterador();
            while (iterador.haySiguiente()) {
                valores.agregar(iterador.dato().valor());
                iterador.siguiente();
            }
        }
        return valores;
    }
}
