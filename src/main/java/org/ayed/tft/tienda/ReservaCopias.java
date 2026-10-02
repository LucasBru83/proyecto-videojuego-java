package org.ayed.tft.tienda;

import org.ayed.tft.campeon.Campeon;
import java.util.logging.*;

/**
 * Reserva de copias.
 * <p>
 * Asocia un campeon dado a las copias disponibles durante la partida.
 * Si las copias disminuyen durante la partida, ser verían reflejadas en 
 * el objeto que instancie esta clase dentro de tienda.
 * <p>
 * Cada campeon del catalogo tiene su reserva unica.
 * 
 */
public class ReservaCopias {
		private static final Logger logger = Logger.getLogger(ReservaCopias.class.getName());
	
        private final Campeon campeon;
        private int copiasIniciales;
        private int copiasDisponibles;

        /**
         * Constructor de ReservaCopias.
         * <p>
         * La reserva arranca con tantas copias de cada campeón del catálogo como
         * indique su rareza.
         *
         * @param campeon Campeon a reservar Copias segun su rareza.
         *                 No puede ser nulo.
         * 
         * @throws IllegalArgumentException si el campeon es nulo.
         */
        public ReservaCopias(Campeon campeon) {
        	if (campeon == null)
        		throw new IllegalArgumentException("ERROR: El campeon es nulo");
            this.campeon = campeon;
            this.copiasDisponibles = campeon.obtenerRareza().obtenerCopiasIniciales();
            this.copiasIniciales = copiasDisponibles;
            
            logger.setLevel(Level.WARNING);
        }

        
        
        /**
         * Devuelve el campeon guardado.
         *
         * @return el campeon.
         */
        public Campeon obtenerCampeon() {
        	return this.campeon; 
        }
        
        /**
         * Obtiene las copias disponibles.
         *
         * @return copias disponibles del campeon guardado.
         */
        public int obtenerCopias() {
        	return this.copiasDisponibles;
        }
        
        /**
         * Suma una copia.
         *
         * @throws logger.warning si hay mas o igual cantidad de copiasDisponibles que la cantidadInicial.
         */
        public void sumarCopia() {
        	// if (this.copiasDisponibles >= this.copiasIniciales)
        		// throw new IllegalStateException("ERROR: Las copias disponibles no pueden superar la cantidad inicial");
        	this.copiasDisponibles++;
        	
        	if (this.copiasDisponibles > this.copiasIniciales)
        	{
                logger.warning("[ADVERTENCIA] Las copias de " + this.campeon.obtenerNombre() + " superaron el límite inicial. Copias actuales: "
                				+ this.copiasDisponibles + ", copiasIniciales: " + this.copiasIniciales);
            }
        }
        
        /**
         * Suma una copia.
         *
         * @throws logger.Warning si hay mas o igual cantidad de copiasDisponibles que la cantidadInicial.
         */
        public void insertarCopias(int nuevaCantidad)
        {
        	// if (this.copiasDisponibles >= this.copiasIniciales)
        		// throw new IllegalStateException("ERROR: Las copias disponibles no pueden superar la cantidad inicial");
        	this.copiasDisponibles = nuevaCantidad;
        	
        	if (this.copiasDisponibles > this.copiasIniciales)
        	{
                logger.warning("[ADVERTENCIA] Las copias de " + this.campeon.obtenerNombre() + " superaron el límite inicial. Copias actuales: "
                				+ this.copiasDisponibles + ", copiasIniciales: " + this.copiasIniciales);
            }
        }
        
        /**
         * resta una copia.
         *
         * @return el campeon.
         */
        public void restarCopia() {
        	if (this.copiasDisponibles <= 0)
        		throw new IllegalStateException("ERROR: Las copias disponibles no pueden ser negativas");
    	   this.copiasDisponibles--;   
        }
    
}
