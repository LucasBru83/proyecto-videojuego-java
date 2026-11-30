package org.ayed.tft.campeon;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.sinergia.Rasgo;
import org.ayed.tft.objeto.Objeto;

/**
 * Campeón del juego.
 * <p>
 * Lleva estadísticas base que escalan con su cantidad de estrellas, hasta tres
 * objetos equipados que las bonifican, y el estado que necesita para combatir:
 * vida actual y maná acumulado, entre otros.
 */
public class Campeon {
	private static final int DANIO_HABILIDAD = 100;
	private static final int MIN_RNG_ATACAR = -15;
	private static final int MAX_RNG_ATACAR = 15;
	private static final int CANT_OBJ_MAXIMA = 3;
	private final int[] bonificacionesSinergia;
	private String nombre;
	private Rareza rareza;
	private Rasgo rasgo;
	private Estadisticas estadisticasBase;
	private Estadisticas estadisticasActuales;
	private int vidaEnCombate;
	private int manaEnCombate;
	private byte estrellas;
	private VectorDinamico<Objeto> objetos;
	
	
    /**
     * Constructor de Campeon.
     * <p>
     * El campeón se crea con una estrella, con la vida completa, sin maná, y
     * con todas las estadísticas base que sean necesarias.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo ni vacío.
     * @param rareza Rareza del campeón.
     *               No puede ser nula.
     * @param base   Estadísticas base, sin escalar y sin objetos.
     *               No puede ser nula.
     * @throws IllegalArgumentException si el nombre es nulo o vacío, o la rareza o las
     *                                  estadísticas son nulas.
     */
    public Campeon(String nombre, Rareza rareza, Estadisticas base, Rasgo rasgo) {
    	if (nombre == null ||
    		nombre.isBlank()||
    		rareza == null ||
    		base == null || 
    		rasgo == null)
    		throw new IllegalArgumentException("ERROR: Constructor de campeon con parametros invalidos.");
    	
    	// Identificador propio del campeon particular.
        this.nombre = nombre;
        this.rareza = rareza;
        
        // La base de estadisticas para un campeon particular.
        this.estadisticasBase = base;
        
        // Los Maximos de las estadisticas que iran mutando a medida que el campeon sume estrellas.
        this.estadisticasActuales = new Estadisticas(
        		base.obtenerValor(Estadistica.VIDA),
        		base.obtenerValor(Estadistica.DANIO),
        		base.obtenerValor(Estadistica.RANGO),
        		base.obtenerValor(Estadistica.CADENCIA),
        		base.obtenerValor(Estadistica.MANA_MAXIMO),
        		base.obtenerValor(Estadistica.MANA_POR_ATAQUE));
        
        // Los Metodos dinamicos que variaran en el transcurso de una partida.
        this.vidaEnCombate = base.obtenerValor(Estadistica.VIDA);
        this.manaEnCombate = 0;       
        this.estrellas = 1;
        this.objetos = new VectorDinamico<>();
        this.rasgo = rasgo;
        this.bonificacionesSinergia = new int[Estadistica.values().length]; // Bonificacion de la sinergia aparte para no perder los valores base.
    }

    /**
     * Sobrecarga del constructor para con rasgo default (Guardia si no aclara el rasgo).
     * @param nombre nombre del campeon.
     * @param rareza rareza del campeon.
     * @param base estadisticas base del campeon.
     */
    public Campeon(String nombre, Rareza rareza, Estadisticas base) {
        this(nombre, rareza, base, Rasgo.GUARDIA);
    }
    
    /**
     * Constructor de copia de Campeon.
     * <p>
     * Crea un campeón con el mismo nombre, rareza, estadísticas base y cantidad de
     * estrellas que el original, con la vida completa, sin maná y sin objetos.
     *
     * @param campeon Campeón a copiar.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si el campeón es nulo.
     */
    public Campeon(Campeon campeon) {
    	if (campeon == null)
    		throw new IllegalArgumentException("ERROR: El campeon a copiar es nulo.");
    	
    	this.nombre = campeon.nombre; // String
    	this.rareza = campeon.rareza; // enum
    	
        this.estadisticasBase = new Estadisticas(campeon.estadisticasBase);
        this.estadisticasActuales = new Estadisticas(campeon.estadisticasActuales);
        
        this.vidaEnCombate = campeon.estadisticasActuales.obtenerValor(Estadistica.VIDA);
        this.manaEnCombate = 0;
        
        this.estrellas = campeon.estrellas; // tipo primitivo int
        this.objetos = new VectorDinamico<>();
        
        this.rasgo = campeon.rasgo;
        this.bonificacionesSinergia = new int[Estadistica.values().length];
        
    }

    /**
     * Obtiene el rasgo del campeon.
     * @return Rasgo.value
     */
    public Rasgo obtenerRasgo() {
        return this.rasgo;
    }

    /**
     * Modificar el rasgo del campeon.
     * @param rasgo
     */
    public void asignarRasgo(Rasgo rasgo) {
        if (rasgo == null)
            throw new IllegalArgumentException("ERROR: Rasgo nuevo nulo al modificar");
        this.rasgo = rasgo;
    }

    /**
     * En el vector estatico de enteros le sumo la bonificacion producto de la sinergia al indice
     * equivalente a estadistica.ordinal() donde:
     * VIDA = 0, DANIO = 1, RANGO = 2, CADENCIA = 3, MANA_MAXIMO = 4, MANA_POR_ATAQUE = 5
     * @param estadistica estadistica a bonificar
     * @param cantidad cantidad bonificada
     */
    public void agregarBonificacionSinergia(Estadistica estadistica, int cantidad) {
        if (estadistica == null || cantidad < 0)
            throw new IllegalArgumentException("ERROR: estadistica nula a bonificar o cantidad negativa");
        this.bonificacionesSinergia[estadistica.ordinal()] += cantidad;
    }

    /**
     * Limpia todas las bonificaciones (caso de uso: cuando la cantidad de campeones de un rasgo
     * pasa a estar por debajo de su umbral)
     */
    public void limpiarBonificacionesSinergia() {
        for (int i = 0; i < this.bonificacionesSinergia.length; i++)
            this.bonificacionesSinergia[i] = 0;
    }

    /**
     * Recalcular vida
     */
    public void recalcularVidaAlMaximo() {
        this.vidaEnCombate = this.obtenerEstadistica(Estadistica.VIDA);
    }
    
    /**
     * Obtiene el nombre del campeón.
     *
     * @return el nombre del campeón.
     */
    public String obtenerNombre() {
        return this.nombre;
    }

    /**
     * Obtiene la rareza del campeón.
     *
     * @return la rareza del campeón.
     */
    public Rareza obtenerRareza() {
        return this.rareza;
    }

    /**
     * Obtiene la cantidad de estrellas del campeón.
     *
     * @return la cantidad de estrellas, entre una y el máximo que un campeón
     *         puede alcanzar.
     */
    public int obtenerEstrellas() {
    	
        return this.estrellas;
    }

    /**
     * Sube al campeón una estrella.
     * <p>
     * El campeón queda con la vida completa y sin maná.
     *
     * @throws IllegalStateException si el campeón ya alcanzó el máximo de estrellas.
     */
    public void subirEstrella() {
    	
        if (this.estrellas >= 3 || this.estrellas < 1)
        	throw new IllegalStateException("ERROR: Cantidad maxima de estrellas alcanzada");
        this.estrellas++;
        
        if (this.estrellas == 2)
        {
        	this.estadisticasActuales.aumentarValor(Estadistica.VIDA, estadisticasBase.obtenerValor(Estadistica.VIDA));
        	this.estadisticasActuales.aumentarValor(Estadistica.DANIO, estadisticasBase.obtenerValor(Estadistica.DANIO));
        	this.vidaEnCombate = estadisticasActuales.obtenerValor(Estadistica.VIDA); 
        	this.manaEnCombate = 0;
        } else
        {
        	this.estadisticasActuales.aumentarValor(Estadistica.VIDA, estadisticasActuales.obtenerValor(Estadistica.VIDA));
        	this.estadisticasActuales.aumentarValor(Estadistica.DANIO, estadisticasActuales.obtenerValor(Estadistica.DANIO));
        	this.vidaEnCombate = estadisticasActuales.obtenerValor(Estadistica.VIDA); 
        	this.manaEnCombate = 0;
        }
    }

    /**
     * Obtiene el valor efectivo de una estadística.
     * <p>
     * Es el valor base escalado por la cantidad de estrellas, más la suma de las
     * bonificaciones de todos los objetos equipados.
     *
     * @param estadistica Estadística a consultar.
     *                    No puede ser nula.
     * @return el valor efectivo de esa estadística.
     * @throws IllegalArgumentException si la estadística es nula.
     */
    public int obtenerEstadistica(Estadistica estadistica) {
    	if (estadistica == null)
    		throw new IllegalArgumentException("ERROR: Estadistica nula");
    	
    	// Valor sin influencia de los objetos.
    	int valorTotal = this.estadisticasActuales.obtenerValor(estadistica); 
    	
    	// Por cada objeto que haya, sumar quienes modifiquen la estadistica pedida.
    	for (int i = 0; i < obtenerCantidadObjetos(); i++)
    		valorTotal += this.objetos.obtener(i).obtenerBonificacion(estadistica);
    	
    	// Impacto de la sinergia (si no esta activada es 0)
    	valorTotal += this.bonificacionesSinergia[estadistica.ordinal()];
    	
    	// Si de casualidad un valor es negativo (o 0 en los casos else) se devuelve el mínimo que puede adquirir.
    	

    	if (estadistica == Estadistica.MANA_MAXIMO || estadistica == Estadistica.MANA_POR_ATAQUE)
    		valorTotal = Math.max(0, valorTotal);
    	else
    		valorTotal = Math.max(1, valorTotal);
    	
    	
    	return valorTotal;
    	
    }

    /**
     * Equipa un objeto al campeón.
     *
     * @param objeto Objeto a equipar.
     *               No puede ser nulo.
     * @throws IllegalArgumentException si el objeto es nulo.
     * @throws ObjetosLlenosException   si el campeón ya lleva la cantidad máxima de objetos.
     *         (Un campeón puede llevar hasta 3 objetos).
     */
    public void equipar(Objeto objeto) {
    	if (objeto == null)
    		throw new IllegalArgumentException("ERROR: El objeto es nulo");
    	
    	if (obtenerCantidadObjetos() >= CANT_OBJ_MAXIMA)
    		throw new ObjetosLlenosException("ERROR: El campeon lleva el maximo de objetos permitidos");
    	
    	// Agregar al Atributo vectorDinamico de objetos (maximo 3 objetos) un objeto 
    	objetos.agregar(objeto);
    	
    	// Para saber como afecta finalmente en las estadisticas cada objeto se hace una consulta dinamica desde el juego
    	// y se calcula cuando se consulta.

    }

    /**
     * Quita del campeón el objeto que ocupa la posición indicada.
     *
     * @param indice Posición del objeto.
     *               Debe estar entre 0 y obtenerCantidadObjetos() - 1.
     * @return el objeto que ocupaba esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Objeto desequipar(int indice) {
        if (0 > indice || obtenerCantidadObjetos() <= indice)
        	throw new PosicionInvalidaException("");
    	
    	Objeto aux;
    	aux = objetos.obtener(indice);
    	objetos.eliminar(indice);
        return aux;
    }

    /**
     * Obtiene la cantidad de objetos que el campeón lleva equipados.
     *
     * @return la cantidad de objetos equipados.
     */
    public int obtenerCantidadObjetos() {
        
        return objetos.tamanio();
    }

    /**
     * Obtiene el objeto que ocupa la posición indicada, sin quitarlo.
     *
     * @param indice Posición del objeto.
     *               Debe estar entre 0 y obtenerCantidadObjetos() - 1.
     * @return el objeto en esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Objeto obtenerObjeto(int indice) {
    	if (0 > indice || obtenerCantidadObjetos() <= indice)
        	throw new PosicionInvalidaException("");
    	
        return objetos.obtener(indice);
    }

    /**
     * Devuelve al campeón a su estado inicial de combate.
     * <p>
     * La vida vuelve a su valor máximo y el maná acumulado vuelve a cero. No altera
     * las estrellas del campeón ni los objetos que lleva equipados.
     */
    public void reiniciar() {
    	this.limpiarBonificacionesSinergia();
    	this.vidaEnCombate = this.obtenerEstadistica(Estadistica.VIDA);
    	this.manaEnCombate = 0;
    }

    /**
     * Obtiene la vida que le queda al campeón.
     *
     * @return la vida actual, nunca menor o igual a cero.
     */
    public int obtenerVidaActual() {
        return this.vidaEnCombate;
    }

    /**
     * Descuenta daño de la vida del campeón.
     * <p>
     * La vida nunca queda por debajo de cero.
     *
     * @param danio Daño a descontar.
     *              No puede ser negativo.
     * @throws IllegalArgumentException si el daño es negativo.
     */
    public void recibirDanio(int danio) {
    	if (danio < 0)
    		throw new IllegalArgumentException("ERROR: Daño negativo");
    	
    	if (this.vidaEnCombate > 0)
    		this.vidaEnCombate = Math.max(0, this.vidaEnCombate - danio);
    	
    }

    /**
     * Indica si el campeón sigue en combate.
     *
     * @return true si le queda vida, false si fue derrotado.
     */
    public boolean estaVivo() {
        return (this.vidaEnCombate > 0);
    }

    /**
     * Obtiene el maná acumulado por el campeón.
     *
     * @return el maná actual.
     */
    public int obtenerMana() {
        return this.manaEnCombate;
    }

    /**
     * Ataca a otro campeón.
     * <p>
     * Descuenta al objetivo el daño del campeón, afectado por una variación
     * aleatoria, y suma al atacante el maná que gana por atacar.
     *
     * @param objetivo  Campeón atacado.
     *                  No puede ser nulo y debe estar vivo.
     * @param rng       Fuente de aleatoriedad con la que se calcula la variación de daño.
     *                  No puede ser nula.
     * @throws IllegalArgumentException si el objetivo o la fuente de aleatoriedad son nulos.
     * @throws IllegalStateException    si el campeón atacante fue derrotado.
     */
    public void atacar(Campeon objetivo, RNG rng) {
    	if (objetivo == null || rng == null)
    		throw new IllegalArgumentException("ERROR: Objetivo o rng nulos al atacar");
    	if (!this.estaVivo())
    		throw new IllegalStateException("ERROR: El campeon que intenta atacar NO esta vivo");
    	int danioHabilidad = DANIO_HABILIDAD;
    	
    	int danioTotal = Math.max(0, this.obtenerEstadistica(Estadistica.DANIO) + rng.entero(MIN_RNG_ATACAR, MAX_RNG_ATACAR));
    	
    	if (this.manaEnCombate == this.obtenerEstadistica(Estadistica.MANA_MAXIMO))
    	{
    		danioTotal += danioHabilidad;
    		this.manaEnCombate = 0;
    	}
    		
    	
    	if (objetivo.estaVivo())
    		objetivo.recibirDanio(danioTotal);
    	
    	this.manaEnCombate = Math.min(this.obtenerEstadistica(Estadistica.MANA_MAXIMO), this.manaEnCombate + this.obtenerEstadistica(Estadistica.MANA_POR_ATAQUE));
    }

    /**
     * Compara este campeón con otro objeto.
     * <p>
     * Dos campeones son iguales si tienen el mismo nombre y la misma cantidad de
     * estrellas.
     *
     * @param otro Objeto a comparar.
     * @return true si representan el mismo campeón, false en caso contrario.
     */
    @Override
    public boolean equals(Object otro) {
    	boolean sonIguales = false;

        if (otro != null && otro.getClass() == this.getClass())
        {
        	Campeon otroAuxiliar = (Campeon) otro;
        	if (this.nombre.compareTo(otroAuxiliar.nombre) == 0 && this.estrellas == otroAuxiliar.obtenerEstrellas())
        		sonIguales = true;
        }
        return sonIguales;
    }

    /**
     * Calcula el código de hash del campeón.
     * <p>
     * Dos campeones iguales deben devolver el mismo código de hash.
     *
     * @return el código de hash.
     */
    @Override
    public int hashCode() {
        int resultado = this.nombre.hashCode();
        resultado = 11 * resultado + Byte.hashCode(this.estrellas);
        return resultado;
    }
}
