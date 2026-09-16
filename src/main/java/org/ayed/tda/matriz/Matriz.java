package org.ayed.tda.matriz;

/**
 * Implementación de una matriz genérica de tamaño fijo.
 *
 * @param <T> Tipo de dato a almacenar en la matriz.
 */
public class Matriz<T> {
	
	// Atributos
	
	private T[][] matriz;
	private int dimensionFilas;
	private int dimensionColumnas;
	
    /**
     * Constructor para matriz cuadrada inicializada con un valor.
     *
     * @param tamanio Dimensiones de la matriz (tamanio * tamanio). No puede ser menor que 1.
     * @param valor   Valor inicial para todas las celdas.
     * @throws IllegalArgumentException Si el tamaño es menor que 1.
     */
    @SuppressWarnings("unchecked")
    public Matriz(int tamanio, T valor) {

    	if (tamanio < 1)
    		throw new IllegalArgumentException("'tamanio' debe ser mayor o igual que 1.");
    	else
    	{
    		this.dimensionFilas = tamanio;
    		this.dimensionColumnas = tamanio;
    		this.matriz = (T[][]) new Object[dimensionFilas][dimensionColumnas];
    		
    		for (int i = 0; i < dimensionFilas; i++)
    			for (int j = 0; j < dimensionColumnas; j++)
    				matriz[i][j] = valor;
    	}
    	
    }

    /**
     * Constructor para matriz cuadrada vacía (inicializada en null).
     *
     * @param tamanio Dimensiones de la matriz (tamanio * tamanio). No puede ser menor que 1.
     * @throws IllegalArgumentException Si el tamaño es menor que 1.
     */
    @SuppressWarnings("unchecked")
    public Matriz(int tamanio) {
        // TODO: Completar.
    	if (tamanio < 1)
    		throw new IllegalArgumentException("'tamanio' debe ser mayor o igual que 1.");
    	
    	this.dimensionFilas = tamanio;
    	this.dimensionColumnas = tamanio;
    	this.matriz = (T[][]) new Object[dimensionFilas][dimensionColumnas];
    	for (int i = 0; i < dimensionFilas; i++)
			for (int j = 0; j < dimensionColumnas; j++)
				matriz[i][j] = null;
    	
    }

    /**
     * Constructor para matriz rectangular inicializada con un valor.
     *
     * @param filas    Cantidad de filas. No puede ser menor que 1.
     * @param columnas Cantidad de columnas. No puede ser menor que 1.
     * @param valor    Valor inicial para todas las celdas.
     * @throws IllegalArgumentException Si filas o columnas son menores que 1.
     */
    @SuppressWarnings("unchecked")
    public Matriz(int filas, int columnas, T valor) {
        if (filas < 1)
        	throw new IllegalArgumentException("la cantidad de filas debe ser mayor o igual a 1.");
        else if (columnas < 1)
        	throw new IllegalArgumentException("la cantidad de columnas debe ser mayor o igual a 1.");
        
        this.dimensionColumnas = columnas;
        this.dimensionFilas = filas;
        this.matriz = (T[][]) new Object[dimensionFilas][dimensionColumnas];
        
        for (int i = 0; i < dimensionFilas; i++)
        	for (int j = 0; j < dimensionColumnas; j++)
        		matriz[i][j] = valor;
    }

    /**
     * Constructor para matriz rectangular vacía (inicializada en null).
     *
     * @param filas    Cantidad de filas. No puede ser menor que 1.
     * @param columnas Cantidad de columnas. No puede ser menor que 1.
     * @throws IllegalArgumentException Si filas o columnas son menores que 1.
     */
    @SuppressWarnings("unchecked")
    public Matriz(int filas, int columnas) {
        if (filas < 1)
        	throw new IllegalArgumentException("la cantidad de filas debe ser mayor o igual a 1.");
        else if (columnas < 1)
        	throw new IllegalArgumentException("la cantidad de columnas debe ser mayor o igual a 1.");
        
        this.dimensionColumnas = columnas;
        this.dimensionFilas = filas;
        this.matriz = (T[][]) new Object[dimensionFilas][dimensionColumnas];
        
        for (int i = 0; i < dimensionFilas; i++)
        	for (int j = 0; j < dimensionColumnas; j++)
        		matriz[i][j] = null;

    }

    /**
     * Constructor por copia.
     *
     * @param otra Matriz a copiar.
     * @throws IllegalArgumentException Si la matriz a copiar es nula.
     */
    @SuppressWarnings("unchecked")
    public Matriz(Matriz<T> otra) {
    	if (otra == null)
    		throw new IllegalArgumentException("La matriz a copiar es nula.");
    	
        this.dimensionColumnas = otra.dimensionColumnas;
        this.dimensionFilas = otra.dimensionFilas;
        this.matriz = (T[][]) new Object[dimensionFilas][dimensionColumnas];
        
        for (int i = 0; i < dimensionFilas; i++)
        {
        	for (int j = 0; j < dimensionColumnas; j++)
        		this.matriz[i][j] = otra.elemento(i, j);
        }
        
    }

    /**
     * Obtiene el elemento en la posición indicada.
     * <p>
     * El índice debe ser válido (0 <= i < filas, 0 <= j < columnas).
     *
     * @param i Índice de la fila.
     * @param j Índice de la columna.
     * @return El elemento en (i, j).
     * @throws IndiceNoValidoException Si el índice está fuera de rango.
     */
    public T elemento(int i, int j) {

    	if (0 > i || i >= dimensionFilas)
    		throw new IndiceNoValidoException("El indice 'fila' no es válido");
    	else if (0 > j || j >= dimensionColumnas)
    		throw new IndiceNoValidoException("El indice 'columna' no es válido");
    	
    	return this.matriz[i][j];
    }

    /**
     * Asigna un valor en la posición indicada.
     * <p>
     * El índice debe ser válido (0 <= i < filas, 0 <= j < columnas).
     *
     * @param i     Índice de la fila.
     * @param j     Índice de la columna.
     * @param valor Valor a asignar.
     * @throws IndiceNoValidoException Si el índice está fuera de rango.
     */
    public void asignar(int i, int j, T valor) {
        // TODO: Completar.
    	if (0 > i || i >= dimensionFilas)
    		throw new IndiceNoValidoException("El indice 'fila' no es válido");
    	else if (0 > j || j >= dimensionColumnas)
    		throw new IndiceNoValidoException("El indice 'columna' no es válido");
    	
    	this.matriz[i][j] = valor;
    	
    }

    /**
     * Devuelve la cantidad de filas de la matriz.
     *
     * @return Cantidad de filas.
     */
    public int filas() {
        return dimensionFilas;
    }

    /**
     * Devuelve la cantidad de columnas de la matriz.
     *
     * @return Cantidad de columnas.
     */
    public int columnas() {
        return dimensionColumnas;
    }
}
