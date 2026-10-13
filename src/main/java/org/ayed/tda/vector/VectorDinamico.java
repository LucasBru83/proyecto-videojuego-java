package org.ayed.tda.vector;

/**
 * Implementación de un Vector Dinámico.
 * <p>
 * Esta estructura de datos crece automáticamente cuando se llena y libera memoria
 * cuando se vacía significativamente. Permite acceso aleatorio, inserción y
 * eliminación de elementos.
 * <p>
 * Los métodos que modifican la estructura del vector (como {@link #agregar(Object, int)} y
 * {@link #eliminar(int)}) desplazan los elementos según sea necesario.
 *
 * @param <T> Tipo de dato a almacenar en el vector.
 */
public class VectorDinamico<T> {
    // La capacidad inicial NO se puede cambiar.
    private static final int CAPACIDAD_INICIAL = 0;
    private T[] datos; // Vector Dinamico
    private int cantidadElementos; // Maximo Logico
    private int capacidad; // Maximo fisico

    /**
     * Constructor de Vector.
     * Inicializa un vector con capacidad inicial 0.
     */
    @SuppressWarnings("unchecked")
    public VectorDinamico() {
    	this.cantidadElementos = CAPACIDAD_INICIAL;
    	this.capacidad = CAPACIDAD_INICIAL;
    	this.datos = (T[]) new Object[this.cantidadElementos];
    }

    /**
     * Constructor de copia de Vector.
     *
     * @param otro Vector a copiar.
     * @throws IllegalArgumentException si el vector a copiar es nulo.
     */
    @SuppressWarnings("unchecked")
    public VectorDinamico(VectorDinamico<T> otro) {
    	
    	if (otro == null)
    		throw new IllegalArgumentException("ERROR: El vector pasado por parametro es nulo.");
    
    	this.cantidadElementos = otro.cantidadElementos;
        this.capacidad = otro.capacidad;
        this.datos = (T[]) new Object[this.capacidad];
        System.arraycopy(otro.datos, 0, this.datos, 0, this.cantidadElementos);
    	 
    	
    		
    }
    /**
     * modificar la capacidad del vector segun sea necesario.
     * <p>
     * Reglas elegidas:.
     * 		Se disminuye la capacidad si el vector tiene menos del 25% de elementos en su capacidad.
     * 		Si es necesaria una mayor capacidad, se duplica la misma.
     * </p> 
     * 
     * @params 'nuevaCapacidad' capacidad nueva con la que el vector datos[] sera redimensionado.
     */
    @SuppressWarnings("unchecked")
    private void modificarCapacidad(int nuevaCapacidad)
    {
    	T[] nuevoDatos = (T[]) new Object[nuevaCapacidad];
        System.arraycopy(this.datos, 0, nuevoDatos, 0, this.cantidadElementos);

        this.datos = nuevoDatos;
        this.capacidad = nuevaCapacidad;
    }
    
    /**
     * Agrega un dato al final del vector.
     * <p>
     * Si el vector está lleno, aumenta su capacidad al doble de la misma.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
    	if (this.capacidad == 0)
    		modificarCapacidad(1);
    	else if (this.cantidadElementos >= this.capacidad)
    		modificarCapacidad(this.capacidad * 2);
    	
    	this.datos[this.cantidadElementos] = dato;
    	this.cantidadElementos++;
    	
    }

    /**
     * Mueve todos los elementos 1 posicion a la derecha desde indice hasta cantidadElementos e
     * inserta el dato T en la posicion indice.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * Vector<Integer> v = new Vector<>();
     * v.insertarDato(dato, 3);  // [dato1, dato2, dato3, dato4, dato5] => [dato1, dato2, dato3, dato, dato4, dato5]
     * }
     * </pre>
     *
     * @param dato   Dato a agregar.
     * @param indice Índice en el que se inserta el dato.
     *               Debe estar entre 0 y el tamaño lógico del vector (inclusive).
     *				 Ya verificado en agregar();
     */				
    
    private void insertarDato(T dato, int indice)
    {
    	
    	if (indice == this.cantidadElementos) // NO hay que desplazar elementos.
    		this.datos[indice] = dato;
    	else
    	{	
    		// Mover todos los elementos 1 posicion a la derecha desde indice cantidadElementos hasta el indice 'indice' 

    		for (int i = this.cantidadElementos; i > indice; i--)
    		{
    			this.datos[i] = this.datos[i - 1];
    			
    		}
    		this.datos[indice] = dato;
    	}
    }
    
    /**
     * Agrega un dato al vector en el índice indicado, desplazando los elementos posteriores.
     * Si quiero agregar el primer elemento de un vector le sumo 1 a capacidad.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * Vector<Integer> v = new Vector<>();
     * v.agregar(1); v.agregar(3); // [1, 3]
     * v.agregar(2, 1);            // [1, 2, 3]
     * }
     * </pre>
     *
     * @param dato   Dato a agregar.
     * @param indice Índice en el que se inserta el dato.
     *               Debe estar entre 0 y el tamaño lógico del vector (inclusive).
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor que el tamaño lógico.
     */
    public void agregar(T dato, int indice) {
    	if (0 > indice || this.cantidadElementos < indice)
    		throw new IndiceFueraDeRangoException("ERROR: Indice fuera de rango.");
    	
    	if (this.capacidad == 0)
    		modificarCapacidad(1);
    	else if (this.cantidadElementos >= this.capacidad)
    		modificarCapacidad(this.capacidad * 2);
    	
    	insertarDato(dato, indice);
		this.cantidadElementos++;
    	
    }
    
    
    /**
     * Elimina el último dato del vector.
     * <p>
     * Reduce la capacidad del vector si es necesario, dependiendo de la estrategia
     * Estrategia para REDIMENSIONAR: 
     * 		Si el vector ocupa con sus elementos menos de 1/3 del total de capacidad ...
     * 		... se hara una reduccion a la mitad de la misma capacidad (dejando una ventana entre
     * 		... la reduccion y los elementos.
     * </p>
     * @return el dato eliminado (T aux).
     * @throws VectorVacioException si el vector está vacío.
     */
	public T eliminar() {
    	if (this.cantidadElementos <= 0 || this.capacidad <= 0)
    		throw new VectorVacioException("ERROR: vector vacio.");
    	else
    	{
    		// El vector tiene elementos
    		this.cantidadElementos--;
    		T aux = this.datos[this.cantidadElementos]; // Guardo el ultimo elemento en una variable local
    		this.datos[this.cantidadElementos] = null; // Elimino el ultimo elemento
    		
    		// Reduccion de capacidad si es necesario
    		
    		if ((this.capacidad / 3 ) > this.cantidadElementos)
    			modificarCapacidad(this.capacidad / 2);
    		
    		return aux;
    	}
    	
    }

    /**
     * Elimina el dato del vector en el índice indicado, desplazando los elementos posteriores.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * Vector<Integer> v = ...; // [1, 2, 3]
     * v.eliminar(1);           // [1, 3]
     * }
     * </pre>
     *
     * @param indice Índice del dato a eliminar.
     *               Debe estar entre 0 y tamaño lógico - 1.
     * @return el dato eliminado.
     * @throws VectorVacioException        si el vector está vacío.
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor o igual al tamaño lógico.
     */
    public T eliminar(int indice) {
    	if (this.cantidadElementos <= 0)
    		throw new VectorVacioException("ERROR: vector vacio.");
    	else if (0 > indice || indice >= this.cantidadElementos)
    		throw new IndiceFueraDeRangoException("ERROR: Indice fuera de rango"); 
    	
    	T aux;
    	aux = this.datos[indice];
    	this.cantidadElementos--;
    	
    	// Desplazar los datos hasta indice, pisandolo
    	for (int i = indice; i < this.cantidadElementos; i++)
    		this.datos[i] = this.datos[i + 1];
    	this.datos[this.cantidadElementos] = null;
    	
    	// Reduccion de capacidad si es necesario
		
		if ((this.capacidad / 3 ) > this.cantidadElementos)
			modificarCapacidad(this.capacidad / 2);
    	
        return aux;
    }

    /**
     * Obtiene el dato del vector en el índice indicado.
     *
     * @param indice Índice del dato a obtener.
     *               Debe estar entre 0 y tamaño lógico - 1.
     * @return el dato en el índice indicado o null si el vector esta vacio aun.
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor o igual al tamaño lógico.
     */
    public T obtener(int indice) {
        if (0 > indice || this.cantidadElementos <= indice)
        	throw new IndiceFueraDeRangoException("ERROR: Indice fuera de rango.");
        T aux = null;
        
        if (this.cantidadElementos > 0)
        	aux = this.datos[indice];
        
        return aux;
    }

    /**
     * Modifica el dato del vector en el índice indicado.
     *
     * @param indice Índice del dato a modificar.
     *               Debe estar entre 0 y tamaño lógico - 1.
     * @param dato   Nuevo dato.
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor o igual al tamaño lógico.
     */
    public void cambiar(int indice, T dato) {
    	if (0 > indice || this.cantidadElementos <= indice)
        	throw new IndiceFueraDeRangoException("ERROR: Indice fuera de rango.");
  
        
        if (this.cantidadElementos > 0)
        	this.datos[indice] = dato;
        
    }

    /**
     * Obtiene el tamaño lógico del vector (cantidad de elementos almacenados).
     *
     * @return el tamaño del vector.
     */
    public int tamanio() {
 
        return cantidadElementos;
    }

    /**
     * Obtiene el tamaño físico actual del vector (capacidad).
     * <p>
     * NOTA: Este método es únicamente para probar el comportamiento dinámico.
     *
     * @return la capacidad actual del vector.
     */
    public int capacidad() {
        return datos.length;
    }

    /**
     * Evalúa si el vector está vacío.
     *
     * @return true si el vector está vacío.
     */
    public boolean vacio() {
    	boolean resultado = false;
        if (cantidadElementos == CAPACIDAD_INICIAL)
        	resultado = true;
        
        return resultado;
    }
}
