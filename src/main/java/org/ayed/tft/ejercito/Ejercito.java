package org.ayed.tft.ejercito;

import org.ayed.tda.matriz.Matriz;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.ObjetosLlenosException;
import org.ayed.tft.objeto.Combinador;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.objeto.SerializadorObjetos;
import org.ayed.tft.tablero.EspacioOcupadoException;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.CampeonNoEncontradoException;
import org.ayed.tft.tienda.Catalogo;
import org.ayed.tft.tienda.OfertaVaciaException;
import org.ayed.tft.tienda.ReservaCopias;
import org.ayed.tft.tienda.Tienda;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;


/**
 * Ejército del jugador.
 * <p>
 * Coordina la tienda, el banco, el tablero, el inventario de objetos y el oro.
 * Es el único punto por el que pasan las operaciones de la fase de preparación:
 * comprar, vender, refrescar la tienda, desplegar y replegar campeones, y
 * equipar objetos.
 * <p>
 * El jugador solamente puede desplegar en su mitad del tablero, y a lo sumo
 * tantos campeones como indique su nivel.
 */
public class Ejercito {
	private static final int NIVEL_INICIAL = 1;
	private static final int ORO_INICIAL = 0;
	private static final int FILAS_TABLERO = 8;
	private static final int COLUMNAS_TABLERO = 8;
	private static final int CAPACIDAD_MAXIMA_BANCO = 9;
	private static final int COSTO_REFRESCAR_TIENDA = 2;
	private static final int COMBATE_INICIAL = 1;
	private static final int COMBATE_MAXIMO = 10;
	
	private static final String SECCION_BANCO = "[BANCO]";
	private static final String SECCION_TABLERO = "[TABLERO]";
	private static final String SECCION_INVENTARIO = "[INVENTARIO]";
	private static final String SECCION_RESERVA_TIENDA = "[RESERVA_TIENDA]";
	private static final String SECCION_OFERTAS_TIENDA = "[OFERTAS_TIENDA]";

	private static final String PREFIJO_ORO = "ORO:";
	private static final String PREFIJO_NIVEL = "NIVEL:";
	private static final String PREFIJO_COMBATE = "COMBATE:";

	private static final String SEPARADOR_CAMPOS = ",";
	private static final String SEPARADOR_OBJETOS = "\\|";
	private static final String SIN_OBJETOS = "NINGUNO";
	private static final String OFERTA_VACIA = "VACIO";
	private static final String NOMBRE_NULO = "null";

	private static final int PARTE_VALOR_GLOBAL = 1;

	private static final int PARTE_INDICE_BANCO = 0;
	private static final int PARTE_CAMPEON_BANCO = 1;
	private static final int PARTE_ESTRELLAS_BANCO = 2;
	private static final int PARTE_OBJETOS_BANCO = 3;

	private static final int PARTE_FILA_TABLERO = 0;
	private static final int PARTE_COLUMNA_TABLERO = 1;
	private static final int PARTE_NOMBRE_TABLERO = 2;
	private static final int PARTE_ESTRELLAS_TABLERO = 3;
	private static final int PARTE_OBJETOS_TABLERO = 4;

	private static final int PARTE_NOMBRE_RESERVA = 0;
	private static final int PARTE_COPIAS_RESERVA = 1;
	
	private Tienda tienda;
	private Banco banco;
	private Tablero tablero;
	private VectorDinamico<Objeto> inventarioObjetos;
	private int oro;
	private int nivel;
	private int combateActual = COMBATE_INICIAL;
	
	
    /**
     * Constructor de Ejercito.
     * <p>
     * El ejército arranca en nivel uno, sin oro y sin objetos.
     *
     * @param tienda  Tienda en la que compra el jugador.
     *                No puede ser nula.
     * @param banco   Banco de campeones del jugador.
     *                No puede ser nulo.
     * @param tablero Tablero sobre el que despliega el jugador.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si algún parámetro es nulo.
     */
    public Ejercito(Tienda tienda, Banco banco, Tablero tablero) {

    	if (tienda == null || banco == null || tablero == null)
    		throw new IllegalArgumentException("ERROR: algún parametro para el constructor de Ejercito es nulo");
    	
    	this.tienda = tienda;
    	this.banco = banco;
    	this.tablero = tablero;
    	this.inventarioObjetos = new VectorDinamico<>();
    	this.oro = ORO_INICIAL;
    	this.nivel = NIVEL_INICIAL;
    	this.combateActual = COMBATE_INICIAL;
    }

    /**
     * Obtiene el oro del jugador.
     *
     * @return la cantidad de oro disponible.
     */
    public int obtenerOro() {
        return this.oro;
    }

    /**
     * Suma oro al jugador.
     *
     * @param cantidad Oro a sumar.
     *                 No puede ser negativa.
     * @throws IllegalArgumentException si la cantidad es negativa.
     */
    public void agregarOro(int cantidad) {
    	if (cantidad < 0)
    		throw new IllegalArgumentException("ERROR: Cantidad de oro a agregar negativa");
    	
        this.oro += cantidad;
    }

    /**
     * Obtiene el nivel del jugador.
     *
     * @return el nivel actual, que es también el máximo de campeones desplegables.
     */
    public int obtenerNivel() {
        return this.nivel;
    }

    /**
     * Sube al jugador un nivel, permitiéndole desplegar un campeón más.
     */
    public void subirNivel() {
    	this.nivel++;
    }
    
    /**
     * 
     * @param campeonAEliminar
     */
    private void desequiparObjetos(Campeon campeonAEliminar)
    {
    	if (campeonAEliminar == null)
    		throw new IllegalArgumentException("ERROR: No se pueden vaciar objetos de un campeon nulo");
    	for (int i = 0; i < campeonAEliminar.obtenerCantidadObjetos(); i++)
			this.inventarioObjetos.agregar(campeonAEliminar.desequipar(0));
    }
    
    /**
     * Devuelve un vector de indices de campeones que sean iguales a campeon que estén en el banco o el tablero.
     * <p>
     * 	Devuelve un vector con sus indices dentro de banco.
.
     * 
     * @param campeon campeon a igualar, recien comprado de la oferta.
     * @return indices VectorEstatico de los indices iguales a campeon en banco.
     */
    private VectorDinamico<Integer> contarCampeonesIgualesBanco(Campeon campeon) {
    	
    	int contador = 0;
    	int i = 0;
    	VectorDinamico<Integer> indices = new VectorDinamico<>();
    	Campeon campeonActual = null;
    	
    	while (i < this.banco.obtenerCapacidad() && contador < 3)
    	{
    		campeonActual = this.banco.obtener(i);
    		if (campeonActual != null && campeonActual.equals(campeon))
    		{
    			indices.agregar(i);
    			contador++;
    		}
    		i++;
    	}
    	
    	return indices;
    }	
    
    /**
     * 
     * Convierte 3 campeones de 1 o 2 estrellas en uno de 2 o 3 estrellas respectivamente.
     * SOLO PARA 3 CAMPEONES IGUALES EN EL BANCO. NO UTILIZAR PARA CAMPEONES EN EL TABLERO.
     * <p>
     * 	Pasos a seguir: Recorre los primeros dos campeones, por cada uno:
     *  los desequipa, colcando	todos sus objetos dentro del inventario del jugador para
     *  prepararlos a devolver.
     *  Una vez desequipados, los elimina del banco. 
     * 
     * @return campeon devuelve el campeon con la estrella actualizada
     * @param indices vectorEstatico de los indices pertenecientes al campeon a convertir
     * 			(El ultimo indice es el campeon que se quedara en el banco transformado)
     */
    private Campeon convertirCampeon(VectorDinamico<Integer> indices)
    {
    	// Antes de devolverlos, tengo que agregar sus objetos al inventario.
    	int indiceCampeonPromovido = indices.obtener(0);
        int indiceCampeonEliminar1 = indices.obtener(1);
        int indiceCampeonEliminar2 = indices.obtener(2);
        
        
    	Campeon campeonAConservar = this.banco.obtener(indiceCampeonPromovido);
    	campeonAConservar.subirEstrella();
    	
    	desequiparObjetos(this.banco.quitar(indiceCampeonEliminar1));
    	desequiparObjetos(this.banco.quitar(indiceCampeonEliminar2));
  	
    	return campeonAConservar;
    }

    /**
     * Obtiene las ubicaciones de campeones iguales a campeon (param) en el tablero del jugador.
     * 
     * @param campeon campeon a ubicar en el tablero
     * @return posicionesTablero matriz [[posicionTableroFilaCampeon1, posicionTableroColumnaCampeon1], [posicionTableroFilaCampeon2, posicionTableroColumnaCampeon2]]
     * 
     */
    private Matriz<Integer> contarCampeonesIgualesTablero(Campeon campeon) {
    	Matriz<Integer> posicionesTablero = new Matriz<>(2, 2);
    	
    	Campeon campeonActual = null;
    	int contadorCampeonesIguales = 0;
    	int i = 0;
    	int j = 0;
    	int filas = this.tablero.obtenerFilas();
    	int columnas = this.tablero.obtenerColumnas();
    	
    	while (i < filas && contadorCampeonesIguales < 2)
    	{
    		j = 0;
    		while (j < columnas && contadorCampeonesIguales < 2)
    		{
    			campeonActual = this.tablero.obtener(i, j);
    			if (campeonActual != null && campeonActual.equals(campeon))
    			{
    				posicionesTablero.asignar(contadorCampeonesIguales, 0, i);
    				posicionesTablero.asignar(contadorCampeonesIguales, 1, j);
    				contadorCampeonesIguales++;
    			}
    			j++;
    		}
    		i++;
    	}
    	return posicionesTablero;
    }
    


    /**
     * Compra el campeón que la tienda ofrece en la oferta indicada y lo coloca en el banco.
     * <p>
     * Al incorporarse el campeón, tres copias de un mismo campeón con la misma
     * cantidad de estrellas, estén donde estén, se combinan en una sola con una
     * estrella más, y esa combinación puede volver a disparar otra (hasta el máximo).
     * Los objetos que llevaran las copias combinadas vuelven al inventario del jugador.
     * El primer campeon que coincide con la busqueda se asigna como el campeon principal (el que se conserva en esa misma posicion Fila, Columna).
     * <p>
     * La operación es atómica: si el jugador no tiene oro suficiente o no hay lugar
     * en el banco, no se descuenta oro, no se consume la copia de la reserva y la
     * oferta de la tienda queda intacta.
     *
     * @param oferta Oferta de la tienda a comprar.
     *               Debe estar entre cero y la cantidad de ofertas de la tienda
     *               menos uno, y no estar vacía.
     * @throws PosicionInvalidaException si la oferta está fuera de rango.
     * @throws OfertaVaciaException      si la oferta está vacía.
     * @throws OroInsuficienteException  si el jugador no tiene oro para pagarlo.
     * @throws BancoLlenoException       si no hay lugar en el banco.
     */
    public void comprar(int oferta) {
    	// THROWS f Atomica
        if (0 > oferta || this.tienda.obtenerCantidadOfertas() <= oferta)
        	throw new PosicionInvalidaException("ERROR: Oferta fuera de rango.");
        
        Campeon ofertaTienda = this.tienda.obtenerOferta(oferta);
        
        if (ofertaTienda == null)
        	throw new OfertaVaciaException("ERROR: No hay un campeon disponible en la oferta seleccionada");
        
        int costoCampeon = ofertaTienda.obtenerRareza().obtenerCosto();
        
        if (costoCampeon > this.oro)
        	throw new OroInsuficienteException("ERROR: No tenes suficiente oro para comprar este campeon");
        
        int tamanioBanco = this.banco.obtenerCantidad();
        
        if (tamanioBanco >= this.banco.obtenerCapacidad())
        	throw new BancoLlenoException("ERROR: Banco lleno");
        
        // PROGRAMA
        
        // Filas de la matriz indicesTablero de posiciones de campeones iguales en el tablero
        final int FILA_1 = 0;
        final int FILA_2 = 1;
        
       
        int filaCampeonIgualTablero = -1;
        int columnaCampeonIgualTablero = -1;
        int indiceBanco = 0;
        int tamanioIndicesBanco = 0;
        int i;
        
        boolean procesado = true;
        
        VectorDinamico<Integer> indicesBanco = null;
        Matriz<Integer> indicesTablero = null; // Matriz 2x2 (maximo de campeones de 1/2 estrellas en el tablero).
        										// Ej: [[fila,columna], [null, null] => "hay solo un campeon igual en el tablero", en la celda fila columna.
        Campeon campeonAConservar = null;
        Campeon campeonAEliminar = null;
        Campeon campeonAProcesar = null;
        Campeon campeonComprado = this.tienda.comprar(oferta); // Obtiene una copia
        
        // el unico caso en que tienda devuelve null es cuando la tienda muestra un campeon
        // sin copias disponibles en reserva.
        
        // Agregar la oferta al banco.
        if (campeonComprado != null)
        {
            this.banco.colocar(campeonComprado);
            this.oro -= costoCampeon;
            tamanioBanco = this.banco.obtenerCantidad();
        

	        campeonAProcesar = campeonComprado;
	        
	        // Uno de 3 estrellas no puede ser convertido
	        while (procesado && campeonAProcesar.obtenerEstrellas() < 3)
	        {
	
	            indicesBanco = contarCampeonesIgualesBanco(campeonAProcesar); 
	            indicesTablero = contarCampeonesIgualesTablero(campeonAProcesar);
	            
	            tamanioIndicesBanco = indicesBanco.tamanio(); // Tamanio de los indices que contienen el campeon buscado
	            
	            // CASO A
	            // Si en el tablero no hay ningun campeon igual, en el banco tienen que haber 3.
	            if (indicesTablero.vacio() && tamanioIndicesBanco > 2)
	            {
	            	campeonAProcesar = convertirCampeon(indicesBanco);
	            	procesado = true;
	            }
	            	
	            
	            // CASO B
	            // Si en el tablero hay solo 1 campeon igual, en el banco hay 2:
	            else if (!indicesTablero.filaVacia(FILA_1) && tamanioIndicesBanco == 2)
	            {
	            	// Subir estrella al campeon que conservo
	            	filaCampeonIgualTablero = indicesTablero.elemento(0, 0);
	            	columnaCampeonIgualTablero = indicesTablero.elemento(0, 1);
	            	campeonAConservar = this.tablero.obtener(filaCampeonIgualTablero, columnaCampeonIgualTablero);
	            	campeonAConservar.subirEstrella();
	            	campeonAProcesar = campeonAConservar;
	            	//
	            	
	            	// Desequipar y eliminar los dos del banco.
	            	for (i = 0; i < 2; i++)
	            	{
	            		indiceBanco = indicesBanco.obtener(i);
	            		campeonAEliminar = this.banco.quitar(indiceBanco); 
	            		
	            		// Recorro todos sus objetos, uno por uno voy desequipando y, a su vez, agregando al inventario.
	            		desequiparObjetos(campeonAEliminar);
	            		
	            	}
	            	procesado = true;
	            }
	            
	            // CASO C
	            // Si en el tablero hay 2 campeones iguales, en el banco hay solo 1 (El recien comprado):
	            else if (!indicesTablero.filaVacia(FILA_2) && tamanioIndicesBanco == 1) 
	            {
	            	// Subir estrella al campeon que conservo
	            	filaCampeonIgualTablero = indicesTablero.elemento(FILA_1, 0);
	            	columnaCampeonIgualTablero = indicesTablero.elemento(FILA_1, 1);
	            	campeonAConservar = this.tablero.obtener(filaCampeonIgualTablero, columnaCampeonIgualTablero);
	            	campeonAConservar.subirEstrella();
	            	campeonAProcesar = campeonAConservar;
	            	//
	            	
	            	// Eliminar el campeon sobrante del tablero
	            	filaCampeonIgualTablero = indicesTablero.elemento(FILA_2, 0);
	            	columnaCampeonIgualTablero = indicesTablero.elemento(FILA_2, 1);
	            	campeonAEliminar = this.tablero.quitar(filaCampeonIgualTablero, columnaCampeonIgualTablero);
	            	// Recorro todos sus objetos, uno por uno voy desequipando y, a su vez, agregando al inventario.
	            	desequiparObjetos(campeonAEliminar);
	            	
	            	//
	            	
	            	// Eliminar el campeon del banco
	            	indiceBanco = indicesBanco.obtener(0);
	        		campeonAEliminar = this.banco.quitar(indiceBanco);
	        		
	        		// Recorro todos sus objetos, uno por uno voy desequipando y, a su vez, agregando al inventario.
	        		desequiparObjetos(campeonAEliminar);
	        		
	        		procesado = true;
	   
	            }
	            else
	            	procesado = false;
	           
	        }
        }
    }
    
    /**
     * Devuelve el oro que le corresponde al jugador por el campeon pasado por parámetro.
     * 
     * @param campeon campeon a evaluar.
     * 
     */
    private void devolverOro(Campeon campeon) {
    	int estrellas;
    	int oroDevolver = 0;
    	
    	estrellas = campeon.obtenerEstrellas();
    	if (estrellas == 1)
    		oroDevolver = campeon.obtenerRareza().obtenerCosto();
    	else if (estrellas == 2)
    		oroDevolver = campeon.obtenerRareza().obtenerCosto() * 3;
    	else if (estrellas == 3)
    		oroDevolver = campeon.obtenerRareza().obtenerCosto() * 9;
    	
    	this.oro += oroDevolver;
    }
    	

    /**
     * Vende el campeón que está en la posición indicada del banco.
     * <p>
     * Devuelve al jugador el oro que corresponde a la rareza y las estrellas del
     * campeón, devuelve sus copias a la reserva de la tienda, y sus objetos
     * equipados al inventario del jugador.
     *
     * @param indice Posición del banco.
     *               Debe estar entre 0 y la capacidad del banco menos uno, y estar ocupada.
     * @throws PosicionInvalidaException si el índice está fuera de rango o la posición está libre.
     */
    public void venderDelBanco(int indice) {
    	if (0 > indice || this.banco.obtenerCapacidad() <= indice)
    		throw new PosicionInvalidaException("ERROR: indice fuera del rango del banco");
    	
    	Campeon campeonBanco = this.banco.obtener(indice);
    	if (campeonBanco == null)
    		throw new PosicionInvalidaException("ERROR: en el indice indicado no hay un campeon (banco)");

    	campeonBanco = this.banco.quitar(indice);
    	
    	this.devolverOro(campeonBanco);
    	
    	this.desequiparObjetos(campeonBanco);
   	
    	this.tienda.devolver(campeonBanco);
   
    }

    /**
     * Vende el campeón que está en la celda indicada del tablero.
     * <p>
     * Devuelve al jugador el oro que corresponde a la rareza y las estrellas del
     * campeón, devuelve sus copias a la reserva de la tienda, y sus objetos
     * equipados al inventario del jugador.
     *
     * @param fila    Fila de la celda. Debe estar dentro de la mitad del jugador.
     * @param columna Columna de la celda. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException si la celda está fuera del tablero o está vacía.
     * @throws ZonaNoPermitidaException  si la celda no pertenece a la mitad del jugador.
     */
    public void venderDelTablero(int fila, int columna) {
    	if (0 > fila || this.tablero.obtenerFilas() <= fila)
    		throw new PosicionInvalidaException("ERROR: fila fuera de rango de filas del tablero");
    	if (0 > columna || this.tablero.obtenerColumnas() <= columna)
    		throw new PosicionInvalidaException("ERROR: columna fuera de rango de columnas del tablero");
    	
    	if (this.tablero.obtenerFilas() / 2 > fila)
    		throw new ZonaNoPermitidaException("ERROR: fila fuera de la mitad del jugador");
    	
    	Campeon campeonTablero = this.tablero.obtener(fila, columna);
    	if (campeonTablero == null)
    		throw new PosicionInvalidaException("ERROR: Celda del campeon a vender del tablero vacia.");

    	campeonTablero = this.tablero.quitar(fila, columna);

    	this.devolverOro(campeonTablero);

    	this.desequiparObjetos(campeonTablero);
   	
    	this.tienda.devolver(campeonTablero);
    }

    /**
     * Refresca la tienda a cambio de oro.
     *
     * @throws OroInsuficienteException si el jugador no tiene oro suficiente para
     *                                  refrescarla.
     */
    public void refrescarTienda() {
    	if (this.oro < COSTO_REFRESCAR_TIENDA)
    		throw new OroInsuficienteException("ERROR: Oro insuficiente para refrescar la tienda");
    	this.oro -= COSTO_REFRESCAR_TIENDA;
    	this.tienda.refrescar();
    }

    /**
     * Mueve un campeón del banco a una celda del tablero.
     *
     * @param indiceBanco Posición del banco.
     *                    Debe estar dentro del banco y estar ocupada.
     * @param fila        Fila de destino. Debe estar dentro de la mitad del jugador.
     * @param columna     Columna de destino. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException   si la posición del banco o la celda no son válidas.
     * @throws ZonaNoPermitidaException    si la celda no pertenece a la mitad del jugador.
     * @throws EspacioOcupadoException     si la celda ya aloja un campeón.
     * @throws LimiteDeUnidadesException   si el jugador ya tiene desplegados tantos
     *                                     campeones como su nivel.
     */
    public void desplegar(int indiceBanco, int fila, int columna) {
    	if (this.tablero.obtenerCantidad() >= this.nivel)
    		throw new LimiteDeUnidadesException("ERROR: Limite de unidades alcanzado");
    	
    	if (0 > indiceBanco || this.banco.obtenerCapacidad() <= indiceBanco)
    		throw new PosicionInvalidaException("ERROR: Posicion en el banco invalida");
    	
    	if (this.banco.obtener(indiceBanco) == null)
    		throw new PosicionInvalidaException("ERROR: el banco no tiene luga en el indiceBanco indicado");
    	
    	if (0 > fila || this.tablero.obtenerFilas() <= fila)
    		throw new PosicionInvalidaException("ERROR: fila fuera de rango de filas del tablero");
    	if (0 > columna || this.tablero.obtenerColumnas() <= columna)
    		throw new PosicionInvalidaException("ERROR: columna fuera de rango de columnas del tablero");
    	
    	if (this.tablero.obtenerFilas() / 2 > fila)
    		throw new ZonaNoPermitidaException("ERROR: fila fuera de la mitad del jugador");

    	if (this.tablero.obtener(fila, columna) != null)
    		throw new EspacioOcupadoException("ERROR: Espacio ocupado en el tablero");
    	
    	
    	this.tablero.colocar(fila, columna, this.banco.quitar(indiceBanco));
    }

    /**
     * Mueve un campeón del tablero al banco.
     *
     * @param fila    Fila de la celda. Debe estar dentro de la mitad del jugador.
     * @param columna Columna de la celda. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException si la celda está fuera del tablero o está vacía.
     * @throws ZonaNoPermitidaException  si la celda no pertenece a la mitad del jugador.
     * @throws BancoLlenoException       si no hay lugar en el banco.
     */
    public void replegar(int fila, int columna) {
    	if (0 > fila || this.tablero.obtenerFilas() <= fila)
    		throw new PosicionInvalidaException("ERROR: fila fuera de rango de filas del tablero");
    	if (0 > columna || this.tablero.obtenerColumnas() <= columna)
    		throw new PosicionInvalidaException("ERROR: columna fuera de rango de columnas del tablero");
    	
    	
    	if (this.tablero.obtenerFilas() / 2 > fila)
    		throw new ZonaNoPermitidaException("ERROR: fila fuera de la mitad del jugador");
    	
    	if (this.banco.obtenerCantidad() >= CAPACIDAD_MAXIMA_BANCO)
    		throw new BancoLlenoException("ERROR: Banco lleno al replegar");
    	
    	this.banco.colocar(this.tablero.quitar(fila, columna));
    }

    /**
     * Agrega un objeto al inventario del jugador.
     *
     * @param objeto Objeto a agregar.
     *               No puede ser nulo.
     * @throws IllegalArgumentException si el objeto es nulo.
     */
    public void agregarObjeto(Objeto objeto) {
    	if (objeto == null)
    		throw new IllegalArgumentException("ERROR: objeto es nulo");
    	this.inventarioObjetos.agregar(objeto);
    }
    
    /**
     * Combina dos componentes del inventario en un único objeto.
     * <p>
     * La operación es atómica: primero se resuelve la combinación y recién
     * después se modifican los índices del inventario. Si la combinación no
     * existe o algún índice es inválido, el inventario queda intacto.
     * 
     * Si no existe la combinacion, Combinador.java lanza la exception.
     *
     * @param indiceA posición del primer componente.
     * @param indiceB posición del segundo componente.
     * @param combinador combinador con las recetas cargadas.
     * @return el objeto combinado que queda en el inventario.
     * @throws IllegalArgumentException si el combinador es nulo, los índices son
     *			iguales o alguno de los objetos no es un componente.
     * @throws PosicionInvalidaException si algún índice está fuera de rango.
     */
    public Objeto combinarObjetos(int indiceA, int indiceB, Combinador combinador) {
        if (combinador == null)
            throw new IllegalArgumentException("ERROR: combinador nulo al combinar objetos");

        if (indiceA == indiceB)
            throw new IllegalArgumentException("ERROR: no se puede combinar un objeto consigo mismo");

        if (0 > indiceA || indiceA >= this.inventarioObjetos.tamanio())
            throw new PosicionInvalidaException("ERROR: indiceA fuera de rango en el inventario");

        if (0 > indiceB || indiceB >= this.inventarioObjetos.tamanio())
            throw new PosicionInvalidaException("ERROR: indiceB fuera de rango en el inventario");

        Objeto objetoA = this.inventarioObjetos.obtener(indiceA);
        Objeto objetoB = this.inventarioObjetos.obtener(indiceB);

        if (!(objetoA instanceof Componente) || !(objetoB instanceof Componente))
            throw new IllegalArgumentException("ERROR: solo se pueden combinar componentes");

        Objeto combinado = combinador.combinar((Componente) objetoA, (Componente) objetoB);

        int indiceMayor = indiceA;
        int indiceMenor = indiceB;

        if (indiceB > indiceA) {
            indiceMayor = indiceB;
            indiceMenor = indiceA;
        }

        this.inventarioObjetos.eliminar(indiceMayor);
        this.inventarioObjetos.eliminar(indiceMenor);
        this.inventarioObjetos.agregar(combinado);

        return combinado;
    }

    /**
     * Equipa un objeto del inventario a un campeón del tablero.
     * <p>
     * El objeto sale del inventario del jugador.
     *
     * @param indiceObjeto Posición del objeto en el inventario.
     *                     Debe estar entre 0 y obtenerCantidadObjetos() - 1.
     * @param fila         Fila del campeón. Debe estar dentro de la mitad del jugador.
     * @param columna      Columna del campeón. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException si el índice o la celda no son válidos, o la
     *                                   celda está vacía.
     * @throws ZonaNoPermitidaException  si la celda no pertenece a la mitad del jugador.
     * @throws ObjetosLlenosException    si el campeón ya lleva la cantidad máxima de
     *                                   objetos.
     */
    public void equiparDesdeInventario(int indiceObjeto, int fila, int columna) {
    	if (0 > indiceObjeto || this.inventarioObjetos.tamanio() <= indiceObjeto)
    		throw new PosicionInvalidaException("ERROR: Indice de objeto fuera de rango en el inventario");
    	
    	
    	if (0 > fila || this.tablero.obtenerFilas() <= fila)
    		throw new PosicionInvalidaException("ERROR: fila fuera de rango de filas del tablero");
    	if (0 > columna || this.tablero.obtenerColumnas() <= columna)
    		throw new PosicionInvalidaException("ERROR: columna fuera de rango de columnas del tablero");
    	
    	
    	if (this.tablero.obtenerFilas() / 2 > fila)
    		throw new ZonaNoPermitidaException("ERROR: fila fuera de la mitad del jugador");
    	
    	if (this.tablero.obtener(fila, columna) == null)
    		throw new PosicionInvalidaException("ERROR: la celda esta vacia.");
    	
    	if (this.tablero.obtener(fila, columna).obtenerCantidadObjetos() >= 3)
    		throw new ObjetosLlenosException("ERROR: el campeón ya lleva la cantidad máxima de objetos.");
    	
    	Objeto objetoAuxiliar;
    	Campeon campeonEnTablero;
    	
    	objetoAuxiliar = this.inventarioObjetos.obtener(indiceObjeto);// No deberia fallar por agarrar un null, ya q no hay nulls intercalados
    	campeonEnTablero = this.tablero.obtener(fila, columna);
    	campeonEnTablero.equipar(objetoAuxiliar);
    	this.inventarioObjetos.eliminar(indiceObjeto);
    	
    }

    /**
     * Obtiene la cantidad de objetos que hay en el inventario del jugador.
     *
     * @return la cantidad de objetos sin equipar.
     */
    public int obtenerCantidadObjetos() {
    	return this.inventarioObjetos.tamanio();
    }
    
    /**
     * Obtiene la cantidad de campeones desplegados en el tablero.
     *
     * @return la cantidad int de campeones.
     */
    public int obtenerCantidadCampeonesTablero() {
    	return this.tablero.obtenerCantidad();
    }
    
    /**
     * Obtiene la cantidad de campeones desplegados en el banco.
     *
     * @return la cantidad int de campeones.
     */
    public int obtenerCantidadCampeonesBanco() {
    	return this.banco.obtenerCantidad();
    }

    /**
     * Obtiene un objeto del inventario del jugador, sin quitarlo.
     *
     * @param indice Posición del objeto.
     *               Debe estar entre 0 y obtenerCantidadObjetos() - 1.
     * @return el objeto en esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Objeto obtenerObjeto(int indice) {
        if (0 > indice || indice >= obtenerCantidadObjetos())
    		throw new PosicionInvalidaException("ERROR: indice fuera de rango al obtenerCantidadObjetos");
        
        return this.inventarioObjetos.obtener(indice);
    }

    /**
     * Obtiene la cantidad de posiciones que tiene el banco del jugador.
     *
     * @return la capacidad del banco.
     */
    public int obtenerCapacidadDelBanco() {

        return this.banco.obtenerCapacidad();
    }

    /**
     * Obtiene el campeón que ocupa una posición del banco, sin quitarlo.
     *
     * @param indice Posición del banco.
     *               Debe estar entre 0 y obtenerCapacidadDelBanco() - 1.
     * @return el campeón en esa posición, o null si está libre.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Campeon obtenerDelBanco(int indice) {
    	if (0 > indice || indice >= this.banco.obtenerCapacidad())
    		throw new PosicionInvalidaException("ERROR: indice fuera de rango al obtenerDelBanco");

        return this.banco.obtener(indice);
    }

    /**
     * Obtiene la cantidad de filas del tablero sobre el que juega el jugador.
     *
     * @return la cantidad de filas.
     */
    public int obtenerFilasDelTablero() {
        return this.tablero.obtenerFilas();
    }

    /**
     * Obtiene la cantidad de columnas del tablero sobre el que juega el jugador.
     *
     * @return la cantidad de columnas.
     */
    public int obtenerColumnasDelTablero() {
        return this.tablero.obtenerColumnas();
    }

    /**
     * Obtiene el campeón que ocupa una celda del tablero, sin quitarlo.
     *
     * @param fila    Fila de la celda. Debe estar entre 0 y obtenerFilasDelTablero() - 1.
     * @param columna Columna de la celda. Debe estar entre 0 y obtenerColumnasDelTablero() - 1.
     * @return el campeón en esa celda, o null si está vacía.
     * @throws PosicionInvalidaException si la celda está fuera del tablero.
     */
    public Campeon obtenerDelTablero(int fila, int columna) {
    	if (0 > fila || fila >= obtenerFilasDelTablero())
    		throw new PosicionInvalidaException("ERROR: fila fuera de rango al obtenerDelTablero");
    	if (0 > columna || columna >= obtenerColumnasDelTablero())
    		throw new PosicionInvalidaException("ERROR: columna fuera de rango al obtenerDelTablero");
    		
    	
        return this.tablero.obtener(fila, columna);
    }

    /**
     * Obtiene cuántas copias de un campeón quedan en la reserva de la tienda.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo.
     * @return la cantidad de copias disponibles.
     * @throws IllegalArgumentException     si el nombre es nulo.
     * @throws CampeonNoEncontradoException si no hay un campeón con ese nombre en el catálogo de la tienda.
     */
    public int obtenerCopiasEnReserva(String nombre) {
    	if (nombre == null)
    		throw new IllegalArgumentException("ERROR: Nombre pedido para obtener copias es nulo");
    	VectorDinamico<String> nombresReserva = this.tienda.obtenerNombresReserva();
    	int i = 0;
    	boolean encontrado = false;
    	while (i < nombresReserva.tamanio() && !encontrado)
    	{
    		if (nombresReserva.obtener(i).compareTo(nombre) == 0)
    			encontrado = true;
    		i++;
    	}
    		
    	
    	if (!encontrado)
    		throw new CampeonNoEncontradoException("ERROR: Campeon no encontrado en la Reserva.");
    	
        return this.tienda.obtenerCopiasDisponibles(nombre);
 
    }
    
    /*
    
    SERIALIZADORES UTILIZADOS EN ENTREGA 1 YA NO SIRVEN PARA ENTREGA 3
    
    
    /**
     * Serializar COMPONENTE para guardar sus estadisticas (entrega1). No sirve para objetos.
     * El méotodo a partir de la entrega 3 queda obsoleto pero lo tengo que dejar porque
     * los test lo evalúan.
     * <p>
     * 		Convertir el componente en un formato lineal con sus componentes
     * <p>
     * 		NOMBRE:estadisticaAfectada:Bonificacion
     * 
     * @param objeto objeto a serializar
     * @return objeto String serializado (con sus partes divididas por ":" para un futuro split) o "NINGUNO" si no hay estadistica coincidiente
     *
    private String serializarObjeto(Objeto objeto) {
        String estadisticaNombre = "NINGUNO";
        int valor = 0;
        int bonificacion = 0;
        boolean encontrado = false;
        
        Estadistica[] estadisticas = Estadistica.values();
        
        int i = 0;
        

        // Si no encuentra estadistica devuelve "NINGUNO"
        while (i < estadisticas.length && !encontrado)
        {
            bonificacion = objeto.obtenerBonificacion(estadisticas[i]);
            if (bonificacion != 0)
            {
                estadisticaNombre = estadisticas[i].name();
                valor = bonificacion;
                encontrado = true;
            }
            i++;
        }

        return objeto.obtenerNombre() + ":" + estadisticaNombre + ":" + valor;
    }
    
    

    /**
     * Lee la cadena serializada, lee cada campo y con cada uno instancia un nuevo componente
     * igual al objeto que tenia el campeon guardado
     * <p>
     * 			Desserializacion del objeto serializado asi:
     * 			NOMBRE:estadisticaAfectada:Bonificacion
     * @param objetoSerializado (cadena serializada de los valores de un objeto)
     * @return Instancia de objeto nuevo con los valores cargados
     
    private static Objeto deserializarObjeto(String objetoSerializado) {
    	final int SERIAL_NOMBRE = 0;
    	final int SERIAL_ESTADISTICA_BONIFICADA = 1;
    	final int SERIAL_VALOR_BONIFICACION = 2;

    	
        String[] valoresSerializados = objetoSerializado.split(":");
        String nombre = valoresSerializados[SERIAL_NOMBRE];
        Estadistica estadistica = Estadistica.valueOf(valoresSerializados[SERIAL_ESTADISTICA_BONIFICADA]);
        int valor = Integer.parseInt(valoresSerializados[SERIAL_VALOR_BONIFICACION]);

        return new Componente(nombre, estadistica, valor); // Un componente es un objeto
    }
    
    */
    
    
    /**
     * Guarda el estado completo del ejército en un archivo.
     * <p>
     * Se conserva por compatibilidad a serializar entrega 1. Delega en la versión con combinador,
     * usando un combinador vacío si no se dispone de uno.
     *
     * @param ruta Ruta del archivo a escribir.
     * @throws IllegalArgumentException si la ruta es nula o vacía.
     */
    public void guardar(String ruta) {
        guardar(ruta, null);
    }
    
    /**
     * Escribe las 3 primeras lineas del archivo. (ORO, NIVEL, COMBATE)
     * @return la serializacion ORO:xx\nNIVEL:xx\COMBATE:xx\n
     */
    private String obtenerValoresSimples() {
    	return "ORO:" + this.oro + "\n"
    			+ "NIVEL:" + this.nivel + "\n"
    			+ "COMBATE:" + this.combateActual + "\n";
    }
    
    /**
     * Obtiene la lista de objetos de un campeon en formato serializado.
     * @param serializador el serializador utilizado para los objetos.
     * @param campeonBanco campeon a serializar.
     * @return Ejemplo de objetos: "C:Espada:DANIO:10|O:Filo de Maná:Lágrimas:MANA_POR_ATAQUE:20:Espada:DANIO:10"
     */
    private String obtenerListaObjetosSerializada(SerializadorObjetos serializador, Campeon campeonBanco) {
    	String listaObjetos = "";
    	for (int j = 0; j < campeonBanco.obtenerCantidadObjetos(); j++)
    	{
    	    if (j > 0) // El primero y ultimo no
    	        listaObjetos += "|"; // separador entre objetos
    	    // listaObjetos += serializarObjeto(campeonBanco.obtenerObjeto(j));
    	    listaObjetos += serializador.serializar(campeonBanco.obtenerObjeto(j));
    	}
    	return listaObjetos;
    }

    
    /**
     * Guarda el estado completo del ejército en un archivo usando la
     * serialización V.2, que conserva componentes y objetos combinados.
     * <p>
     * Se guarda el oro, el nivel, los campeones del banco y del tablero con sus
     * posiciones, estrellas y objetos equipados, los objetos del inventario y las
     * copias que quedan en la reserva de la tienda.
     *
     * @param ruta Ruta del archivo a escribir.
     *             No puede ser nula ni vacía.
     * @throws IllegalArgumentException si la ruta es nula o vacía.
     */
    public void guardar(String ruta, Combinador combinador) {
    	if (ruta == null || ruta.trim().isEmpty())
            throw new IllegalArgumentException("ERROR: La ruta no puede ser nula ni vacía.");
    	if (combinador == null)
    		combinador = new Combinador();
    	
    	SerializadorObjetos serializador = new SerializadorObjetos(combinador);
        
    	int copiasRestantes;
    	Campeon campeonBanco = null;
    	Campeon campeonTablero = null;
    	Campeon campeonOferta = null;
    	Objeto objeto = null;
    	String listaObjetos;
    	String nombreCampeon;
    	VectorDinamico<String> nombresReserva = null;
    	
    	// Atributos dinamicos del jugador
    	try (FileWriter archivo = new FileWriter(ruta))
    	{
            // Oro, nivel y combate
            archivo.write(obtenerValoresSimples());
            
            // Campeones del Banco 
            archivo.write("[BANCO]\n");
            for (int idxCampeon = 0; idxCampeon < this.banco.obtenerCapacidad(); idxCampeon++)
            {
                campeonBanco = this.banco.obtener(idxCampeon);
                
                if (campeonBanco != null)
                {
                	if (campeonBanco.obtenerCantidadObjetos() > 0)
                		// texto de los objetos
                		listaObjetos = obtenerListaObjetosSerializada(serializador, campeonBanco);
                	else
                		listaObjetos = SIN_OBJETOS;

                	// indice, nombre,estrellas,lista|de|objetos \n
                	archivo.write(idxCampeon + "," + campeonBanco.obtenerNombre() + "," + campeonBanco.obtenerEstrellas() + "," + listaObjetos + "\n");
                }
            }

            // Campeones del Tablero (Como es una matriz guardar fila y columna ademas)
            archivo.write("[TABLERO]\n");
            for (int fila = 0; fila < this.tablero.obtenerFilas(); fila++)
            {
                for (int columna = 0; columna < this.tablero.obtenerColumnas(); columna++)
                {
                    campeonTablero = this.tablero.obtener(fila, columna);
                    
                    if (campeonTablero != null)
                    {
                    	if (campeonTablero.obtenerCantidadObjetos() > 0)
                    		listaObjetos = obtenerListaObjetosSerializada(serializador, campeonTablero);
                    	else
                        	listaObjetos = SIN_OBJETOS;
                        archivo.write(fila + "," + columna + "," + campeonTablero.obtenerNombre() + "," + campeonTablero.obtenerEstrellas() + "," + listaObjetos + "\n");
                    } 
                }
            }
            
            // Objetos en el Inventario del Jugador
            archivo.write("[INVENTARIO]\n");
            
            for (int i = 0; i < this.inventarioObjetos.tamanio(); i++)
            {
                objeto = this.inventarioObjetos.obtener(i);
                if (objeto != null) 
                	archivo.write(serializador.serializar(objeto) + "\n");
            }
            
            // Copias restantes en la Reserva de la Tienda
            archivo.write("[RESERVA_TIENDA]\n");
            nombresReserva = this.tienda.obtenerNombresReserva();
            
            for (int j = 0; j < nombresReserva.tamanio(); j++)
            {
            	nombreCampeon = nombresReserva.obtener(j);
                copiasRestantes = this.tienda.obtenerCopiasDisponibles(nombreCampeon);
                archivo.write(nombreCampeon + "," + copiasRestantes + "\n");
            }
            
            // OFERTAS DE LA TIENDA
            archivo.write("[OFERTAS_TIENDA]\n");

            for (int i = 0; i < 5; i++)
            {
                campeonOferta = this.obtenerOferta(i);
                
                if (campeonOferta != null)
                    archivo.write(campeonOferta.obtenerNombre() + "\n");
                else 
                    archivo.write("VACIO\n");
            }
            
            
    	} catch (IOException e) {
    		System.out.println("Error al escribir el archivo de guardado: " + e.getMessage());
    	}
    }
    
    /**
     * Procesa el archivo de partida línea por línea y delega cada sección en su
     * cargador correspondiente.
     * <p>
     * Formato:
     * 				ORO:13
     *			NIVEL:2
     *			COMBATE:2
     *			[BANCO]
     *			[TABLERO]
     *			4,4,Blitzcrank,2,C:Espada:DANIO:10|O:Filo de Maná:Lágrimas:MANA_POR_ATAQUE:20:Espada:DANIO:10
     *			5,4,Garen,1,NINGUNO
     *			[INVENTARIO]
     *			C:Lágrimas:MANA_POR_ATAQUE:20
     *			C:Arco:CADENCIA:-1
     *			C:Arco:CADENCIA:-1
     *			C:Lágrimas:MANA_POR_ATAQUE:2
     *			C:Lágrimas:MANA_POR_ATAQUE:2
     *			C:Vara Innecesariamente Larga:DANIO:20
     *			C:Vara Innecesariamente Larga:DANIO:20
     *			C:Cinturón de Gigante:VIDA:150
     *			C:Cinturón de Gigante:VIDA:150
     *			[RESERVA_TIENDA]
     *			Garen,80
     *			Nidalee,81
     *			Ahri,63
     *			Blitzcrank,60
	 *			Veigar,36
	 *			Draven,18
	 *			Yasuo,9
	 *			Lux,81
	 *			Annie,36
	 *			[OFERTAS_TIENDA]
	 *			VACIO
	 *			Yasuo
	 *			Draven
	 *			Annie
	 *			VACIO
	 *
     *
     * @param archivo archivo abierto para lectura.
     * @param ejercito ejercito a completar con los datos del archivo.
     * @param catalogo catalogo con el que se resuelven los campeones.
     * @param serializador serializador de objetos equipados e inventario.
     * @throws CampeonNoEncontradoException si el archivo menciona un campeon que no esta en el catalogo.
     */
    private static void procesarArchivo(FileReader archivo, Ejercito ejercito, Catalogo catalogo, SerializadorObjetos serializador) {
        String seccionActual = "";
        String linea;
        int ofertasInsertadas = 0;

        try (Scanner scanner = new Scanner(archivo))
        {
            while (scanner.hasNextLine())
            {
                linea = scanner.nextLine().trim();

                if (!linea.isEmpty())
                {
                    if (esCabeceraDeSeccion(linea))
                        seccionActual = linea;
                    else if (linea.startsWith(PREFIJO_ORO))
                        ejercito.oro = obtenerValorDeClave(linea);
                    else if (linea.startsWith(PREFIJO_NIVEL))
                        ejercito.nivel = obtenerValorDeClave(linea);
                    else if (linea.startsWith(PREFIJO_COMBATE))
                        ejercito.establecerCombateActual(obtenerValorDeClave(linea));
                    else if (seccionActual.compareTo(SECCION_BANCO) == 0)
                        cargarCampeonDeBanco(linea, ejercito, catalogo, serializador);
                    else if (seccionActual.compareTo(SECCION_TABLERO) == 0)
                        cargarCampeonDeTablero(linea, ejercito, catalogo, serializador);
                    else if (seccionActual.compareTo(SECCION_INVENTARIO) == 0)
                        cargarObjetoDeInventario(linea, ejercito, serializador);
                    else if (seccionActual.compareTo(SECCION_RESERVA_TIENDA) == 0)
                        cargarReservaTienda(linea, ejercito);
                    else if (seccionActual.compareTo(SECCION_OFERTAS_TIENDA) == 0)
                        ofertasInsertadas = cargarOfertaTienda(linea, ofertasInsertadas, ejercito, catalogo);
                }
            }
        }
    }
    
    /**
     * Indica si la linea es una cabecera de seccion [SECCCION].
     *
     * @param linea línea leida del archivo.
     * @return true si empieza con "[" y termina con "]".
     */
    private static boolean esCabeceraDeSeccion(String linea) {
        return linea.startsWith("[") && linea.endsWith("]");
    }
    
    /**
     * Obtiene el valor numerico de una linea CLAVE:VALOR.
     * Ej.
     * 	ORO:12 -> Devuelve 12 entero
     * @param linea linea leida del archivo.
     * @return el entero posterior a los dos puntos.
     */
    private static int obtenerValorDeClave(String linea) {
        return Integer.parseInt(linea.split(":")[PARTE_VALOR_GLOBAL]);
    }
    
    /**
     * Carga un campeon del banco desde una linea indice,nombre,estrellas,objetos.
     *
     * @param linea linea leida del archivo.
     * @param ejercito ejercito destino.
     * @param catalogo catalogo de campeones.
     * @param serializador serializador de objetos.
     * @throws CampeonNoEncontradoException si el campeon no esta en el catalogo.
     */
    private static void cargarCampeonDeBanco(String linea, Ejercito ejercito, Catalogo catalogo, SerializadorObjetos serializador) {
    	String[] partes = linea.split(SEPARADOR_CAMPOS);
        int indice = Integer.parseInt(partes[PARTE_INDICE_BANCO]);
        int estrellas = Integer.parseInt(partes[PARTE_ESTRELLAS_BANCO]);
        String objetos = obtenerObjetos(partes, PARTE_OBJETOS_BANCO);
        Campeon campeon = construirCampeon(partes[PARTE_CAMPEON_BANCO], estrellas, objetos, catalogo, serializador);

        ejercito.banco.insertar(indice, campeon);
    }
    


	/**
	 * Carga un campeon del tablero desde una linea fila,columna,nombre,estrellas,objetos.
	 *
	 * @param linea linea leida del archvo.
	 * @param ejercito ejercito destino.
	 * @param catalogo catalogo de campeones.
	 * @param serializador serializador de objetos.
	 * @throws CampeonNoEncontradoException si el campeon no esta en el catalogo.
	 */
	private static void cargarCampeonDeTablero(String linea, Ejercito ejercito, Catalogo catalogo, SerializadorObjetos serializador) {
	    String[] partes = linea.split(SEPARADOR_CAMPOS);
	    int fila = Integer.parseInt(partes[PARTE_FILA_TABLERO]);
	    int columna = Integer.parseInt(partes[PARTE_COLUMNA_TABLERO]);
	    int estrellas = Integer.parseInt(partes[PARTE_ESTRELLAS_TABLERO]);
	    String objetos = obtenerObjetos(partes, PARTE_OBJETOS_TABLERO);
	    Campeon campeon = construirCampeon(partes[PARTE_NOMBRE_TABLERO], estrellas, objetos, catalogo, serializador);
	
	    ejercito.tablero.colocar(fila, columna, campeon);
	}
	
	/**
	 * Devuelve el campo de objetos de una linea, o "NINGUNO" si la linea no lo trae.
	 *
	 * @param partes campos de la linea.
	 * @param indiceObjetos posicion del campo de objetos.
	 * @return el campo de objetos o "NINGUNO".
	 */
	private static String obtenerObjetos(String[] partes, int indiceObjetos) {
	    String objetos = SIN_OBJETOS;
	
	    if (partes.length > indiceObjetos)
	        objetos = partes[indiceObjetos];
	
	    return objetos;
	}
	
	/**
	 * Construye un campeon a partir de su plantilla del catalogo, sus estrellas
	 * y sus objetos serializados.
	 *
	 * @param nombre nombre del campeon.
	 * @param estrellas cantidad de estrellas.
	 * @param objetos objetos serializados separados por "|".
	 * @param catalogo catalogo de campeones.
	 * @param serializador serializador de objetos.
	 * @return el campeon reconstruido.
	 * @throws CampeonNoEncontradoException si el campeon no se encuentra en el catalogo.
	 */
	private static Campeon construirCampeon(String nombre, int estrellas, String objetos, Catalogo catalogo, SerializadorObjetos serializador) {
	    Campeon plantillaCampeon = null;
	    Campeon copiaCampeon;
	
	    if (nombre.compareTo(NOMBRE_NULO) != 0)
	        plantillaCampeon = catalogo.obtener(nombre);
	
	    if (plantillaCampeon == null)
	        throw new CampeonNoEncontradoException("ERROR: Campeón no encontrado en catálogo: " + nombre);
	
	    copiaCampeon = new Campeon(plantillaCampeon);
	
	    for (int i = 1; i < estrellas; i++)
	        copiaCampeon.subirEstrella();
	
	    equiparObjetos(copiaCampeon, objetos, serializador);
	
	    return copiaCampeon;
	}
	
	/**
	 * Equipa en el campeon todos los objetos serializados de una lista "objeto1|obj2|obj3".
	 *
	 * @param campeon campeon destino.
	 * @param objetosSerializados objetos serializados o "NINGUNO".
	 * @param serializador serializador de objetos.
	 */
	private static void equiparObjetos(Campeon campeon, String objetosSerializados, SerializadorObjetos serializador) {
	    String[] valoresObjeto = null;
	    Objeto objeto = null;
	
	    if (objetosSerializados != null && objetosSerializados.compareTo(SIN_OBJETOS) != 0)
	    {
	        valoresObjeto = objetosSerializados.split(SEPARADOR_OBJETOS);
	
	        for (int j = 0; j < valoresObjeto.length; j++)
	        {
	            objeto = serializador.deserializar(valoresObjeto[j]);
	
	            if (objeto != null)
	                campeon.equipar(objeto);
	        }
	    }
	}
	
	/**
	 * Carga un objeto del inventario desde su representacion serializada.
	 *
	 * @param llinea leida del archivo.
	 * @param ejercito ejercito destino.
	 * @param serializador serializador de objetos.
	 */
	private static void cargarObjetoDeInventario(String linea, Ejercito ejercito, SerializadorObjetos serializador) {
	    Objeto objeto = serializador.deserializar(linea);
	
	    if (objeto != null)
	        ejercito.inventarioObjetos.agregar(objeto);
	}
	
	/**
	 * Carga las copias restantes de un campeon en la reserva de la tienda.
	 *
	 * @param linea linea leida del archivo. formato nombre,copias.
	 * @param ejercito ejercito destino.
	 */
	private static void cargarReservaTienda(String linea, Ejercito ejercito) {
	    String[] partes = linea.split(SEPARADOR_CAMPOS);
	    String nombre = partes[PARTE_NOMBRE_RESERVA];
	    int copias = Integer.parseInt(partes[PARTE_COPIAS_RESERVA]);
	
	    ejercito.tienda.establecerCopiasRestantes(nombre, copias);
	}
	
	/**
	 * Carga una oferta de la tienda en el indice indicado.
	 *
	 * @param linea línea leida; "VACIO" o el nombre del campeon.
	 * @param indiceOferta indice de la oferta a completar.
	 * @param ejercito ejercito destino.
	 * @param catalogo catalogo de campeones.
	 * @return el indice siguiente de oferta. (Hasta 5 ofertas)
	 * @throws CampeonNoEncontradoException si el campeon no esta en el catalogo.
	 */
	private static int cargarOfertaTienda(String linea, int indiceOferta, Ejercito ejercito, Catalogo catalogo) {
	    Campeon plantillaCampeon = null;
	    Campeon ofertaCampeon = null;
	
	    if (linea.compareTo(OFERTA_VACIA) != 0)
	    {
	        plantillaCampeon = catalogo.obtener(linea);
	
	        if (plantillaCampeon == null)
	            throw new CampeonNoEncontradoException("ERROR: Campeón no encontrado en catálogo: " + linea);
	
	        ofertaCampeon = new Campeon(plantillaCampeon);
	    }
	
	    ejercito.tienda.establecerOferta(indiceOferta, ofertaCampeon);
	
	    return indiceOferta + 1;
	}
    
   
    /**
     * Procesa el archivo con Scanner por lectura línea por línea.
     * <p>
     * Ejemplo de como se veria el archivo:
     * 		ORO:9
	 *		NIVEL:1
	 *		COMBATE:1
	 *		[BANCO]
	 *		0,Blitzcrank,1,NINGUNO
	 *		1,Veigar,2,NINGUNO
	 *		[TABLERO]
	 *		4,7,Veigar,1,NINGUNO
	 *		[INVENTARIO]
	 *		Espadón:DANIO:15
	 *		Cinturón de Gigante:VIDA:150
	 *		Vara Innecesariamente Larga:DANIO:20
	 *		[RESERVA_TIENDA]
	 *		Garen,81
	 *		Nidalee,81
	 *		Ahri,63
	 *		Blitzcrank,62
	 *		Veigar,32
	 *		Draven,18
	 *		Yasuo,9
	 *		[OFERTAS_TIENDA]
	 *		VACIO
	 *		Nidalee
	 *		VACIO
	 *		VACIO
	 *		VACIO
	 *
     * 
     * @param archivo almacenamiento partida guardada
     * @param ejercito plantilla de Ejercito con valores base
     * @param catalogo de campeones 
     * @throws CampeonNoEncontradoException si no hay un campeon en el catalogo con ese nombre
     * 			
     * 
     *
    private static void procesarArchivo(FileReader archivo, Ejercito ejercito, Catalogo catalogo, SerializadorObjetos serializador) {
    	final int VALOR_ORO = 1;
    	final int PARTE_NIVEL = 1;
    	final int PARTE_COMBATE = 1;
    	final int PARTE_INDICE_BANCO = 0;
    	final int PARTE_CAMPEON_BANCO = 1;
    	final int PARTE_ESTRELLAS_BANCO = 2;
    	final int PARTE_OBJETOS_BANCO = 3;
    	final int PARTE_FILA_TABLERO = 0;
    	final int PARTE_COLUMNA_TABLERO = 1;
    	final int PARTE_NOMBRE_TABLERO = 2;
    	final int PARTE_ESTRELLAS_TABLERO = 3;
    	final int PARTE_OBJETOS_TABLERO = 4;
    	final int PARTE_NOMBRES_RESERVA = 0;
        final int PARTE_COPIAS_RESERVA = 1;

    	Scanner scanner = new Scanner(archivo);
    	
    	Campeon plantillaCampeonBanco = null;
    	Campeon plantillaCampeonTablero = null;
    	Campeon plantillaCampeonOferta = null;
    	
    	Campeon campeonActualizadoBanco = null;
    	Campeon campeonActualizadoTablero = null;
    	
    	
        String seccionActual = "";
        String linea = "";
        String[] partesBanco; // (Para recibir .split(","))
        String[] partesTablero;
        String[] valoresObjetoBanco;
        String[] valoresObjetoTablero;
        String[] partesReserva;
        String nombreCampeonReserva;
        String nombreCampeonBanco;
        String nombreCampeonTablero;
        
        Objeto objetoCargadoBanco;
        Objeto objetoCargadoTablero;
        Objeto objetoInventario;
        

        int estrellasBanco;
        
        int filaTablero;
        int columnaTablero;
        int estrellasTablero;
        int indiceCampeonBanco;
        int ofertasInsertadas = 0;

        int copiasRestantesReserva;

        while (scanner.hasNextLine())
        {
        	linea = scanner.nextLine().trim();

            if (!linea.isEmpty())
            {
            	// Estoy parado en la [SECCION]
            	if (linea.startsWith("[") && linea.endsWith("]"))
                    seccionActual = linea;
            	
            	 // CLAVE: VALOR (ORO: 123)
            	else if (linea.startsWith("ORO:"))
            	{
                    ejercito.oro = Integer.parseInt(linea.split(":")[VALOR_ORO]);
                } 
                else if (linea.startsWith("NIVEL:"))
                {
                    ejercito.nivel = Integer.parseInt(linea.split(":")[PARTE_NIVEL]);
                }
                else if (linea.startsWith("COMBATE:"))
                {
                	ejercito.establecerCombateActual(Integer.parseInt(linea.split(":")[PARTE_COMBATE]));
                }
                else if (seccionActual.compareTo("[BANCO]") == 0) // indice,nombre,estrellas,lista|de|objetos = partesBanco 
                {
                    partesBanco = linea.split(","); // Separacion
                    // indice
                    indiceCampeonBanco = Integer.parseInt(partesBanco[PARTE_INDICE_BANCO]);
                    // Nombre
                    nombreCampeonBanco = partesBanco[PARTE_CAMPEON_BANCO];
                    // Estrellas
                    estrellasBanco = Integer.parseInt(partesBanco[PARTE_ESTRELLAS_BANCO]);
                    // Plantilla de Campeon
                    
                	plantillaCampeonBanco = catalogo.obtener(nombreCampeonBanco);
               
                    if (plantillaCampeonBanco != null)
                    {
                    	// Copia de campeon a partir de la plantilla
                        campeonActualizadoBanco = new Campeon(plantillaCampeonBanco);
                    }
                    
                    // Actualizar estrellas
                    for (int i = 1; i < estrellasBanco; i++)
                        campeonActualizadoBanco.subirEstrella();
                    
                    // Actualizar Objetos del campeon en el banco
                    if (partesBanco.length > 3 && partesBanco[PARTE_OBJETOS_BANCO].compareTo("NINGUNO") != 0)
                    {
                    	// nombre:estadistica:valor|nombre1:estadistica1:valor1|...
                        valoresObjetoBanco = partesBanco[PARTE_OBJETOS_BANCO].split("\\|"); // divide los objetos
                        for (int j = 0; j < valoresObjetoBanco.length; j++)
                        {
                        	
                            // objetoCargadoBanco = deserializarObjeto(valoresObjetoBanco[j]); formato viejo
                        	objetoCargadoBanco = serializador.deserializar(valoresObjetoBanco[j]); // nuevo
                            if (objetoCargadoBanco != null) 
                                campeonActualizadoBanco.equipar(objetoCargadoBanco); 
                        }
                    }

                    ejercito.banco.insertar(indiceCampeonBanco, campeonActualizadoBanco);
                } 
                else if (seccionActual.compareTo("[TABLERO]") == 0)
                {
                	// Agregar campeones del tablero
                    partesTablero = linea.split(","); // Separacion
                    
                    // Posicion
                    filaTablero = Integer.parseInt(partesTablero[PARTE_FILA_TABLERO]);
                    columnaTablero = Integer.parseInt(partesTablero[PARTE_COLUMNA_TABLERO]);
                    nombreCampeonTablero = partesTablero[PARTE_NOMBRE_TABLERO];              
                    estrellasTablero = Integer.parseInt(partesTablero[PARTE_ESTRELLAS_TABLERO]);

                    plantillaCampeonTablero = catalogo.obtener(nombreCampeonTablero);
                    
                    if (plantillaCampeonTablero != null)
                    	campeonActualizadoTablero = new Campeon(plantillaCampeonTablero);
                    
                    for (int i = 1; i < estrellasTablero; i++)
                        campeonActualizadoTablero.subirEstrella();
                    
                    if (partesTablero.length > 4 && partesTablero[PARTE_OBJETOS_TABLERO].compareTo("NINGUNO") != 0)
                    {
                        valoresObjetoTablero = partesTablero[PARTE_OBJETOS_TABLERO].split("\\|");
                        for (int j = 0; j < valoresObjetoTablero.length; j++)
                        {
                        	
                            // objetoCargadoTablero = deserializarObjeto(valoresObjetoTablero[j]);
                        	objetoCargadoTablero = serializador.deserializar(valoresObjetoTablero[j]);
                            if (objetoCargadoTablero != null)
                                campeonActualizadoTablero.equipar(objetoCargadoTablero);
                            
                        }
                    }

                    ejercito.tablero.colocar(filaTablero, columnaTablero, campeonActualizadoTablero);
                    
                }
                else if (seccionActual.compareTo("[INVENTARIO]") == 0)
                {
                    // objetoInventario = deserializarObjeto(linea);
                	objetoInventario = serializador.deserializar(linea);
                    if (objetoInventario != null)
                        ejercito.inventarioObjetos.agregar(objetoInventario);
                    
                }
                else if (seccionActual.compareTo("[RESERVA_TIENDA]") == 0)
                {
                    partesReserva = linea.split(",");
                    nombreCampeonReserva = partesReserva[PARTE_NOMBRES_RESERVA];
                    copiasRestantesReserva = Integer.parseInt(partesReserva[PARTE_COPIAS_RESERVA]);
                    ejercito.tienda.establecerCopiasRestantes(nombreCampeonReserva, copiasRestantesReserva);
                }
                else if (seccionActual.compareTo("[OFERTAS_TIENDA]") == 0)
                {
                	if (linea.compareTo("VACIO") == 0)
                		ejercito.tienda.establecerOferta(ofertasInsertadas, null);
                	else
                	{

                		plantillaCampeonOferta = catalogo.obtener(linea);
                		
                		ejercito.tienda.establecerOferta(ofertasInsertadas, new Campeon(plantillaCampeonOferta));
                	}
                	ofertasInsertadas++;
                }
            }
        }
        
        scanner.close();
    }
    */
    
    /**
     * Reconstruye un ejército a partir de un archivo guardado.
     * <p>
     * Se conserva por compatibilidad. Delega en la versión con combinador.
     * 
     * Sobrecarga para mantener compatibilidad entrega 1 (solo componentes) con entrega 2 (componentes y objetos).
     *
     * @param ruta Ruta del archivo a leer.
     * @param catalogo Catálogo con el que se resuelven los campeones.
     * @param rng Fuente de aleatoriedad para la tienda reconstruida.
     * @return el ejército reconstruido.
     */
    public static Ejercito cargar(String ruta, Catalogo catalogo, RNG rng) {
        return cargar(ruta, catalogo, rng, null);
    }



    /**
     * Reconstruye un ejército a partir de un archivo guardado.
     * plan: Construir una plantilla default y pisar los datos dinamicos.
     *
     * @param ruta Ruta del archivo a leer.
     * 			No puede ser nula ni vacía y debe existir.
     * @param catalogo  Catálogo con el que se resuelven los campeones guardados.
     *  				No puede ser nulo.
     * @param rng Fuente de aleatoriedad para la tienda reconstruida.
     * 				 No puede ser nula.
     * @return el ejército reconstruido.
     * @throws IllegalArgumentException	 	si algún parámetro es nulo, o la ruta es vacía.
     * @throws ArchivoNoExistenteException 	si el archivo no existe o no puede leerse.
     * @throws CampeonNoEncontradoException si el archivo menciona un campeon que no esta
     *                                      en el catalogo.
     */
    public static Ejercito cargar(String ruta, Catalogo catalogo, RNG rng, Combinador combinador) {
    	if (ruta == null || ruta.trim().isEmpty() || catalogo == null || rng == null)
            throw new IllegalArgumentException("ERROR: Ningún parámetro puede ser nulo ni la ruta vacía.");
    	if (combinador == null)
    		combinador = new Combinador();
    	SerializadorObjetos serializador = new SerializadorObjetos(combinador);

    	FileReader archivo = null;
    	try {
    		archivo = new FileReader(ruta);
    		VectorDinamico<ReservaCopias> reservaDefecto = new VectorDinamico<>();
    		ReservaCopias reservaCopia;
    		// Plantilla de la reservaGlobal del catalogo
    		for (int i = 0; i < catalogo.obtenerCantidad(); i++)
    		{
    			reservaCopia = new ReservaCopias(catalogo.obtener(i));
    			reservaDefecto.agregar(reservaCopia, i);
    		}
    		
        	Tienda tiendaDefecto = new Tienda(catalogo, rng, reservaDefecto);
        	Banco bancoDefecto = new Banco(CAPACIDAD_MAXIMA_BANCO);
        	Tablero tableroDefecto = new Tablero(FILAS_TABLERO, COLUMNAS_TABLERO);

        	tiendaDefecto.limpiarTienda();

            for (int i = 0; i < CAPACIDAD_MAXIMA_BANCO; i++) 
            {
            	if (bancoDefecto.obtener(i) != null)
            		bancoDefecto.limpiar(i);
            }
               

            tableroDefecto.limpiar();
            
            Ejercito ejercito = new Ejercito(tiendaDefecto, bancoDefecto, tableroDefecto); // Ejercito default
            procesarArchivo(archivo, ejercito, catalogo, serializador); // pisar los datos
            
            archivo.close();
            return ejercito;
        } catch (FileNotFoundException e) {
            throw new ArchivoNoExistenteException("ERROR: El archivo no existe en la ruta: " + ruta);
        } catch (IOException e) {
            throw new ArchivoNoExistenteException("ERROR: Fallo al leer el archivo: " + ruta);
        }
    }

    /**
     * 
     * @return tienda.obtenerCantidadOfertas campeones ofertados
     */
	public int obtenerCantidadOfertas() {
		return this.tienda.obtenerCantidadOfertas();
	}

	/**
	 * 
	 * @param i indice de la oferta
	 * @return el campeon en esa oferta o null si esta vacia
	 */
	public Campeon obtenerOferta(int i) {
		Campeon campeon = null;
		if (0 <= i && i < 5)
			campeon = this.tienda.obtenerOferta(i);
		
		return campeon;
	}
	
	/**
	 * Obtiene el combate actual.
	 * @return
	 */
	public int obtenerCombateActual() {
		return this.combateActual;
	}
	
	/**
	 * Insertar el numero de combate. Sirve para cargar una partida.
	 * 
	 * @param combate combate a establecer. No puede ser menor a 1 ni mayor a 10.
	 * @throws IllegalArgumentException si es menor a 1 o mayor a 10.
	 */
	public void establecerCombateActual(int combate) {
		if (combate < COMBATE_INICIAL || combate > COMBATE_MAXIMO)
			throw new IllegalArgumentException("ERROR: combate incorrecto a insertar");
		
		this.combateActual = combate;
	}
	
	/**
	 * Reinicia los campeones aliados desplegados en el tablero. 
	 * Cuando llega a la totalidad de campeones deja de recorrer el tablero.
	 */
	public void reiniciarCampeonesDesplegados() {
		int i = this.tablero.obtenerFilas()/2, j;
		boolean terminado = false;
		int campeonesReiniciados = 0;
		Campeon campeon;
		while (i < this.tablero.obtenerFilas() && !terminado)
		{
			j = 0;
			while (j < this.tablero.obtenerColumnas() && !terminado)
			{
				if (this.tablero.obtenerCantidad() <= campeonesReiniciados)
					terminado = true;
				campeon = this.tablero.obtener(i, j);
				
				if (campeon != null)
				{
					campeon.reiniciar();
					campeonesReiniciados++;
				}
				j++;
			}
			i++;
		}
	}
	
	/**
	 * reinicia el ejercito a su estado Inicial.
	 */
	public void reiniciarEjercito() {
    	this.oro = ORO_INICIAL;
    	this.nivel = NIVEL_INICIAL;
    	this.combateActual = COMBATE_INICIAL;
    	
    	int cantidadCampeonesBanco = this.banco.obtenerCantidad();
    	int cantidadCampeonesTablero = this.tablero.obtenerCantidad();
    	int i = 0, j = 0, k = 0;
    	
		// Replegar todo del tablero.
    	while (i < this.obtenerFilasDelTablero() && cantidadCampeonesTablero > 0)
    	{
    		j = 0;
    		while (j < this.obtenerColumnasDelTablero() && cantidadCampeonesTablero > 0)
    		{
    			if (this.tablero.obtener(i, j) != null)
    			{
    				this.venderDelTablero(i, j);
    				cantidadCampeonesTablero--;
    			}
    			j++;
    		}
    		i++;
    	}

		// Replegar todo del banco.
		while (k < this.banco.obtenerCapacidad() && cantidadCampeonesBanco > 0)
		{
			if (this.banco.obtener(k) != null)
			{
				this.venderDelBanco(k);
				cantidadCampeonesBanco--;
			}
			k++;
		}
			
				
		
		// Refrescamos la tienda
    	this.tienda.refrescar();

	}
}
