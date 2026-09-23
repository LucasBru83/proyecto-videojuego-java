package org.ayed.tft.campeon;

/**
 * Rareza de un campeón.
 * <p>
 * Determina cuánto cuesta comprarlo en la tienda, cuánto se recupera al venderlo,
 * y cuántas copias suyas existen en la reserva de la tienda: cuanto más rara,
 * menos copias hay.
 */
public enum Rareza {
    COMUN,
    POCO_COMUN,
    RARA,
    EPICA,
    LEGENDARIA;

    /**
     * Obtiene el costo en oro de un campeón de esta rareza.
     *
     * @return el costo en oro.
     */
    public int obtenerCosto() {
        switch (this) {
        	case COMUN:
        		return 1;
        	case POCO_COMUN:
        		return 2;
        	case RARA:
        		return 3;
        	case EPICA:
        		return 4;
        	case LEGENDARIA:
        		return 5;
        	default:
        		throw new NullPointerException("ERROR: Campeón sin rareza");
        }
        
    }

    /**
     * Obtiene cuántas copias de cada campeón de esta rareza tiene la reserva de la
     * tienda al comenzar la partida.
     *
     * @return la cantidad de copias iniciales.
     */
    public int obtenerCopiasIniciales() {
    	switch (this) {
    	case COMUN:
    		return 81; 
    	case POCO_COMUN:
    		return 63;
    	case RARA:
    		return 36;
    	case EPICA:
    		return 18;
    	case LEGENDARIA:
    		return 9; 
    	default:
    		throw new NullPointerException("ERROR: Campeón sin rareza");
    }
    }
}
