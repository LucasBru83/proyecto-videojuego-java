package org.ayed.tft.tienda;

import org.ayed.tda.vector.VectorDinamico;
import java.util.logging.*;
import org.ayed.tda.vector.VectorEstatico;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Rareza;

/**
 * Tienda de campeones.
 * <p>
 * Ofrece una cantidad fija de campeones tomados de una reserva compartida de
 * copias. Una copia sale de la reserva únicamente cuando se compra, y vuelve a
 * ella cuando el jugador vende el campeón: la cantidad total de copias de cada
 * campeón se conserva a lo largo de toda la partida.
 * <p>
 * Un mismo campeón puede aparecer en más de una oferta del mismo refresco.
 */
public class Tienda {
	private static final Logger logger = Logger.getLogger(Tienda.class.getName());
	private static final int CAPACIDAD_FIJA = 5;
	private static final int CANTIDAD_RAREZAS_DISPONIBLES = Rareza.values().length; // .values() devuelve un array de los enum declarados. Lenght la cantidad.
	private static final int COPIAS_DOS_ESTRELLAS = 3;
	private static final int COPIAS_TRES_ESTRELLAS = 9;
	
	private VectorEstatico<Campeon> tienda;
	private VectorDinamico<ReservaCopias> reservaCopias;
	
	private Catalogo catalogo;
	private RNG rng;
	
    /**
     * Constructor de Tienda con tienda propia.
     * <p>
     * La reserva arranca con tantas copias de cada campeón del catálogo como
     * indique su rareza, y la tienda queda refrescada.
     *
     * @param catalogo Catálogo del que salen los campeones ofrecidos.
     *                 No puede ser nulo.
     * @param rng      Fuente de aleatoriedad con la que se sortean las ofertas.
     *                 No puede ser nula.
     * @throws IllegalArgumentException si el catálogo o la fuente de aleatoriedad son nulos.
     */
    public Tienda(Catalogo catalogo, RNG rng) {
        if (catalogo == null || rng == null)
        	throw new IllegalArgumentException("ERROR: Catalogo y/o rng son nulos");
        
        this.tienda = new VectorEstatico<>(CAPACIDAD_FIJA);
        this.reservaCopias = new VectorDinamico<>();
        
        for (int i = 0; i < catalogo.obtenerCantidad(); i++)
        	this.reservaCopias.agregar(new ReservaCopias(catalogo.obtener(i)));
        
        this.catalogo = catalogo;
        this.rng = rng;
        	
        refrescar();
        
    }
    
    /**
     * Constructor de Tienda con reserva Global.
     * <p>
     * La reserva arranca con tantas copias de cada campeón del catálogo como
     * indique su rareza, y la tienda queda refrescada.
     *
     * @param catalogo Catálogo del que salen los campeones ofrecidos.
     *                 No puede ser nulo.
     * @param rng      Fuente de aleatoriedad con la que se sortean las ofertas.
     *                 No puede ser nula.
     * @throws IllegalArgumentException si el catálogo o la fuente de aleatoriedad son nulos.
     */
    public Tienda(Catalogo catalogo, RNG rng, VectorDinamico<ReservaCopias> reservaGlobal) {
        if (catalogo == null || rng == null)
        	throw new IllegalArgumentException("ERROR: Catalogo y/o rng son nulos");
        
        this.tienda = new VectorEstatico<>(CAPACIDAD_FIJA);
        this.reservaCopias = reservaGlobal;
        this.catalogo = catalogo;
        this.rng = rng;
        	
        refrescar();
        
    }
    
    /**
     * Busca en la reserva la instancia de ReservaCopias asociada a un Campeon.
     * 
     * @param campeon Campeón a buscar en la reserva.
     * @return El registro ReservaCopias si existe o null si no pertenece a la reserva.
     * 
     * 
     */
    private ReservaCopias buscarReserva(Campeon campeon) {

       ReservaCopias reservaActual;
       ReservaCopias respuesta = null;
       boolean encontrado = false;
       int i = 0;
       while (!encontrado && i < this.reservaCopias.tamanio())
       {
    	   reservaActual = this.reservaCopias.obtener(i);
    	   
    	   if (reservaActual.obtenerCampeon().obtenerNombre().compareTo(campeon.obtenerNombre()) == 0)
    	   {
    		   encontrado = true;
    		   respuesta = reservaActual;
    	   }
    	   i++;
       }

        return respuesta; 
    }
    
    /**
     * Busca en la reserva la instancia de ReservaCopias asociada a un NOMBRE de Campeon.
     * 
     * @param nombreCampeon Campeón a buscar en la reserva.
     * @return El registro ReservaCopias si existe o null si no pertenece a la reserva.
     * 
     * 
     */
    private ReservaCopias buscarReserva(String nombreCampeon) {

       ReservaCopias reservaActual;
       ReservaCopias respuesta = null;
       boolean encontrado = false;
       int i = 0;
       while (!encontrado && i < this.reservaCopias.tamanio())
       {
    	   reservaActual = this.reservaCopias.obtener(i);
    	   
    	   if (reservaActual.obtenerCampeon().obtenerNombre().compareTo(nombreCampeon) == 0)
    	   {
    		   encontrado = true;
    		   respuesta = reservaActual;
    	   }
    	   i++;
       }

        return respuesta; 
    }

    
    /**
     * Cuenta cuántas veces está exhibido un campeón en la oferta de la tienda actual.
     */
    private int contarEnTienda(Campeon campeon) {
        int contador = 0;
        for (int i = 0; i < CAPACIDAD_FIJA; i++) {
            Campeon ofertado = this.tienda.obtener(i);
            if (ofertado != null && ofertado.equals(campeon)) {
                contador++;
            }
        }
        return contador;
    }
    
    
    /**
     * Limpia la tienda.
     *
     */
    public void limpiarTienda()
    {
    	Campeon campeonAux;
    	
    	// CAPACIDAD_FIJA = capacidad del vector this.tienda
    	for (int i = 0; i < CAPACIDAD_FIJA; i++)
    	{
    		campeonAux = this.tienda.obtener(i);
    		if (campeonAux != null)
    			this.tienda.limpiar(i);
    	}
    }
    /**
     * Busqueda secuencial de un elemento generico dentro de un vector de elementos genericos
     * 
     * @return respuesta devuelve true si lo encuentra, false de lo contrario.	
     * 
     * @param datoBuscado elemento a buscar
     * 		  No puede ser nulo
     * @param vector VectorDinamico donde buscar.
     * 		  No puede ser nulo ni estar vacio
     * 
     * @throws IllegalArgumentException si datoBuscado es null o vector es null.
     */
    private <T> boolean buscarElemento(T datoBuscado, VectorDinamico<T> vector)
    {
    	if (datoBuscado == null || vector == null)
    		throw new IllegalArgumentException("ERROR: datoBuscado o el vector es null");
    	boolean encontrado = false;
    	int i = 0;
    	T elementoActual;
    	while (i < vector.tamanio() && !encontrado)
    	{
    		elementoActual = vector.obtener(i);
    		if (elementoActual != null && elementoActual.equals(datoBuscado))
    			encontrado = true;
    		i++;
    	}
    	return encontrado;
    }
    
    
    /**
     * Generar un vector Dinámico de rarezas disponibles 
     * <p>
     * 	En el vector Dinámico rarezas disponibles no puede haber rarezas repetidas.
     *  La condicion para que las rarezas se acumulen en el vectorDinamico es que tenga
     *  al menos una copia disponible en la reserva global.
     * 
     * @return rarezasDisponibles vector de rarezas Disponibles
     */
    private VectorDinamico<Rareza> obtenerRarezasDisponibles() {
    	VectorDinamico<Rareza> rarezasDisponibles = new VectorDinamico<>();
    	ReservaCopias reservaAux;
    	Rareza rarezaAux;
    	int copiasActuales = 0;
    	int copiasYaOfertadas = 0;
    	int i = 0;
    	
    	
    	while (i < this.reservaCopias.tamanio() && rarezasDisponibles.tamanio() < CANTIDAD_RAREZAS_DISPONIBLES)
    	{
    		// Datos de la reservaCopias(i)
    		reservaAux =  this.reservaCopias.obtener(i);
    		copiasYaOfertadas = contarEnTienda(reservaAux.obtenerCampeon()); // Devuelve las copas ya ofertadas
    		copiasActuales = reservaAux.obtenerCopias() - copiasYaOfertadas;
    		rarezaAux = reservaAux.obtenerCampeon().obtenerRareza(); // Rareza del campeon en esa iteracion
    		
    		// Se agrega la rareza si tiene copias y ademas no esta ya en el vector.
    		if (copiasActuales > 0 && !buscarElemento(rarezaAux, rarezasDisponibles))
    			rarezasDisponibles.agregar(rarezaAux); // Busqueda secuencial! (O(N))
    		
    		i++;
    	}
    	
    	
    	return rarezasDisponibles;
    }

    /**
     * Dado un vector dinámico de cualquier tipo, sortea y devuelve un elemento al azar.
     * <p>
     * firma: <T> T el cual le avisa de la utilizacion generica y el retorno de T.
     * @param <T> Tipo de elemento alojado en el vector.
     * @param candidatos VectorDinamico con los elementos disponibles.
     * @return Un elemento al azar o null si el vector esta vacio.
     * @throws IllegalArgumentException si candidatos es nulo
     */
    private <T> T sortearElemento(VectorDinamico<T> candidatos) {
        if (candidatos == null)
            throw new IllegalArgumentException("ERROR: Candidatos a sortear esta vacio o es nulo");
        
        T respuesta;
        int indiceSorteado;
        
        if (!candidatos.vacio())
        {
        	indiceSorteado = this.rng.entero(0, candidatos.tamanio());
        	respuesta = candidatos.obtener(indiceSorteado);
        } else
        	respuesta = null;
       
        return respuesta;
    }

    /**
     * Crea un vector de ReservaCopias que almacena los campeones que tienen copias disponibles Y son de la rareza indicada por parámetro.
     * 	
     * @return rarezaSorteada rareza que salió sorteada, si no hay rarezas devuelve null.
     * @param rareza rareza a filtrar
     * 		  No puede ser nulo
     * @throws IllegalArgumentException si la rareza es nula
     */
    private VectorDinamico<ReservaCopias> obtenerCampeonesDisponibles(Rareza rareza)
    {
    	if (rareza == null)
    		throw new IllegalArgumentException("ERROR: La rareza es nula");
    	
    	VectorDinamico<ReservaCopias> campeonesDisponibles = new VectorDinamico<>();
    	Campeon campeonAux;
    	ReservaCopias reservaAux;
    	int copiasDisponibles;
    	int copiasYaOfertadas;
    	
    	for (int i = 0; i < this.reservaCopias.tamanio(); i++)
    	{
    		reservaAux = this.reservaCopias.obtener(i); // REFERENCIA al item i del vector reservaCopias
    		campeonAux = reservaAux.obtenerCampeon();
    		copiasYaOfertadas = contarEnTienda(campeonAux);
    		copiasDisponibles = reservaAux.obtenerCopias() - copiasYaOfertadas;
    		
    		if (copiasDisponibles > 0 && campeonAux.obtenerRareza().equals(rareza))
    			campeonesDisponibles.agregar(reservaAux);
    		// guardo la REFERENCIA, no una copia. Modificar esta referencia modifica directamente el mismo espacio de memoria [...]
    		// [...] asignado para esa reserva de campeon.
    	}
    	
    	
    	return campeonesDisponibles;
    }
    

    
    /**
     * Vuelve a sortear los campeones que la tienda ofrece.
     * <p>
     * Cada oferta se resuelve sorteando primero una rareza entre las que todavía
     * tienen copias disponibles, y después un campeón entre los de esa rareza que
     * tienen copias. Una oferta queda vacía solamente si ningún campeón del
     * catálogo tiene copias disponibles.
     * 
     * 
     */
    public void refrescar() {
    	VectorDinamico<Rareza> rarezasDisponibles; // Vector de rarezas que tengan copias
    	VectorDinamico<ReservaCopias> campeonesDisponibles; // Vector de campeones que tengan copias y sean de x rareza
    	
    	ReservaCopias campeonSorteado;
    	Rareza rarezaSorteada;
    	
    	int campeonesInsertados = 0;
    	//int posiciones = 0;
    	
    	boolean reservaAgotada = false;
    	
    	/*PARTE 1: LIMPIAR Y ACTUALIZAR COPIAS*/
    	
    	limpiarTienda();
    	
    	/*PARTE 2: ARMAR NUEVAMENTE LA TIENDA*/
    	
    	// CAPACIDAD_FIJA = capacidad del vector this.tienda
    	while (campeonesInsertados < CAPACIDAD_FIJA && !reservaAgotada)
    	{
	    	// Vector Rarezas con las cuales tengan disponible copias
	    	rarezasDisponibles = obtenerRarezasDisponibles();
	    	// Sortear rareza entre las que tengan campeones disponibles (null si no hay)
	    	rarezaSorteada = sortearElemento(rarezasDisponibles);
	
	    	if (rarezaSorteada != null)
	    	{
	    		// devolvió una rareza, entonces hay campeones disponibles para sortear e insertar en la tienda.
	    		// Vector de referencias a ReservaCopias que contiene los campeones de la rareza indicada con copias disponibles.
	    		campeonesDisponibles = obtenerCampeonesDisponibles(rarezaSorteada);
	    		
	    		// Sortear la reserva de campeon que quiero insertar en la tienda
	    		campeonSorteado = sortearElemento(campeonesDisponibles);
	    		if (campeonSorteado != null)
	    		{
	    			this.tienda.asignar(campeonesInsertados, campeonSorteado.obtenerCampeon());
	    			campeonesInsertados++; // = 0 => No quedan campeones con copias Disponibles.
	    		}
	    		
	    	} else
	    		reservaAgotada = true;
    	}
    	
 
    }

    /**
     * Obtiene la cantidad de campeones que la tienda ofrece a la vez.
     *
     * @return la cantidad de ofertas.
     */
    public int obtenerCantidadOfertas() {
        return CAPACIDAD_FIJA;
    }

    /**
     * Obtiene el campeón que la tienda ofrece en la oferta indicada, sin comprarlo.
     *
     * @param indice Oferta a consultar.
     *               Debe estar entre 0 y obtenerCantidadOfertas() - 1.
     * @return el campeón ofrecido, o null si la oferta está vacía.
     * @throws PosicionInvalidaException si la oferta está fuera de rango.
     */
    public Campeon obtenerOferta(int indice) {
        if (0 > indice || this.obtenerCantidadOfertas() <= indice)
        	throw new PosicionInvalidaException("ERROR: Posicion invalida en la tienda");
        Campeon copiaMuestreo = null;
        Campeon referenciaTienda = this.tienda.obtener(indice);
        if (referenciaTienda != null)
        		copiaMuestreo = new Campeon(referenciaTienda);
       
        return copiaMuestreo;
    }

    /**
     * Compra el campeón ofrecido en la oferta indicada.
     * <p>
     * Descuenta una copia de la reserva y deja la oferta vacía. No verifica el oro
     * del jugador ni el espacio disponible: eso es responsabilidad de quien compra.
     *
     * @param indice Oferta a comprar.
     *               Debe estar entre 0 y obtenerCantidadOfertas() - 1 y no estar vacía.
     * @return el campeón comprado.
     * @throws PosicionInvalidaException si la oferta está fuera de rango.
     * @throws OfertaVaciaException      si la oferta está vacía.
     */
    public Campeon comprar(int indice) {
    	
    	if (0 > indice || this.obtenerCantidadOfertas() <= indice)
    		throw new PosicionInvalidaException("ERROR: Posicion invalida");
    	
    	if (this.tienda.obtener(indice) == null)
    		throw new OfertaVaciaException("ERROR: Oferta esta vacia");
    	
    	Campeon campeonComprado;
    	Campeon copiaCampeon = null;
    	ReservaCopias reservaAux;
    	campeonComprado = this.tienda.obtener(indice);
    	
    	reservaAux = buscarReserva(campeonComprado);
    	if (reservaAux.obtenerCopias() > 0)
    	{
    		reservaAux.restarCopia();
    		copiaCampeon = new Campeon(campeonComprado);
    	} else
    	{
    		logger.warning("[ADVERTENCIA]: La tienda muestra un campeón sin copias disponibles");
    		copiaCampeon = null;
    	}
    	
    	this.tienda.limpiar(indice); 	
        return copiaCampeon;
    }

    /**
     * Devuelve a la reserva las copias que representa un campeón.
     * <p>
     * Un campeón de una estrella devuelve una copia, uno de dos estrellas devuelve
     * tres, y uno de tres estrellas devuelve nueve.
     *
     * @param campeon Campeón a devolver.
     *                No puede ser nulo y debe pertenecer al catálogo.
     * @throws IllegalArgumentException     si el campeón es nulo.
     * @throws CampeonNoEncontradoException si el campeón no pertenece al catálogo.
     */
    public void devolver(Campeon campeon) {
    	if (campeon == null)
    		throw new IllegalArgumentException("ERROR: El campeon a devolver es nulo");
    	
    	ReservaCopias reservaAux = buscarReserva(campeon);
    	if (reservaAux == null)
    		throw new CampeonNoEncontradoException("ERROR: Campeon no encontrado en el catalogo reserva Copias");
    	int copiasASumar = 1;
    	
    	if (campeon.obtenerEstrellas() == 2)
    		copiasASumar = COPIAS_DOS_ESTRELLAS; 
    	else if (campeon.obtenerEstrellas() == 3)
    		copiasASumar = COPIAS_TRES_ESTRELLAS; 
    	
    	
    	for (int i = 0; i < copiasASumar; i++)
    		reservaAux.sumarCopia();

    }

    /**
     * Obtiene cuántas copias de un campeón quedan en la reserva.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo.
     * @return la cantidad de copias disponibles.
     * @throws IllegalArgumentException     si el nombre es nulo.
     * @throws CampeonNoEncontradoException si no hay un campeón con ese nombre en el catálogo.
     */
    public int obtenerCopiasDisponibles(String nombre) {
    	
    	if (nombre == null)
    		throw new IllegalArgumentException("ERROR: El nombre no puede ser nulo");
    	
    	boolean encontrado = false;
    	
    	int copiasDisponibles = 0;
    	int i = 0;
    	
    	ReservaCopias reserva;
    	String nombreReserva;
    	while (i < this.reservaCopias.tamanio() && !encontrado)
    	{
    		reserva = this.reservaCopias.obtener(i);
    		nombreReserva = reserva.obtenerCampeon().obtenerNombre();
    		
    		if (nombreReserva.equals(nombre))
    		{
    			encontrado = true;
    			copiasDisponibles = reserva.obtenerCopias();
    		}
    			
    		i++;
    	}
    	
    	if (!encontrado)
    		throw new CampeonNoEncontradoException("ERROR: Campeon no encontrado en la reserva");
    	
        return copiasDisponibles;
    }
    
    /**
     * 
     * @return cantidad de campeones con copias inicializados en la reserva.
     */
    public int obtenerCantidadCampeonesReserva() {
    	return this.reservaCopias.tamanio();
    }
    
    /**
     * Obtiene un vector de todos los nombres de los campeones agregados en reservaCopias
     * 
     * @return nombres vector de nombres (String)
     */
    public VectorDinamico<String> obtenerNombresReserva() {
    	VectorDinamico<String> nombres = new VectorDinamico<>();
    	for (int i = 0; i < this.reservaCopias.tamanio(); i++)
    		nombres.agregar(this.reservaCopias.obtener(i).obtenerCampeon().obtenerNombre());
    	
    	return nombres;
    }
    
    /**
     * Insertar copias restantes.
     * <p>
     * Solo valido para uso en cargar Partida.
     * 
     * @param nombreCampeon nombre del campeon a insertar copias
     * @param cantidadNuevaCopias valor int a insertar
     * @throws IllegalArgumentException si nombreCampeon es nulo o esta vacio o cantidadNuevaCopas es negativo
     */
    public void establecerCopiasRestantes(String nombreCampeon, int cantidadNuevaCopias) {
        if (nombreCampeon == null || nombreCampeon.isBlank() || cantidadNuevaCopias < 0)
            throw new IllegalArgumentException("ERROR: Parámetros inválidos para establecer copias.");

        ReservaCopias reserva = buscarReserva(nombreCampeon);
        if (reserva != null)
        	reserva.insertarCopias(cantidadNuevaCopias);
        else
    		logger.warning("[ADVERTENCIA]: El nombre " + nombreCampeon +
    				" no fue encontrado en la reserva de copias al cargar la partida");

      
    }
    
    /**
     * Asignar un campeon campeon en en indice indice de la tienda
     * 
     * @param indice indice de la tienda a agregar el campeon (guardado)
     * @param campeon a insertar
     */
    public void establecerOferta(int indice, Campeon campeon) {
    	if (0 <= indice && indice < 5)
    		this.tienda.asignar(indice, campeon);
    		
    }
    
    /**
     * obtener el catalogo actual
     * @return Catalogo actual
     */
    public Catalogo obtenerCatalogo() {
    	return this.catalogo;
    }
    
}
