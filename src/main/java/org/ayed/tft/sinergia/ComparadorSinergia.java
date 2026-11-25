package org.ayed.tft.sinergia;

import org.ayed.tda.comparador.Comparador;

/**
 * Clase comparadora de sinergiasActivas en la partida (para ordenamiento).
 * 
 * Implementa comparador y compara segun la cantidad de campeones que tienen ese rasgo.
 * 
 */
public class ComparadorSinergia implements Comparador<SinergiaActiva> {
	/**
	 * Metodo para comparar sinergias segun cantidad de campeones con el mismo rasgo, que hacen la sinergia.
	 * 
	 * si la cantidad de aportantes a la primer sinergia es igual a la segunda, se basa en quien esta primero declarado en enum. (ordinal)
	 * @return  int < 0 si la segunda sinergia tiene mas que la primera.
	 * 			int > 0 si la primera sinergia tiene mas que la segunda.
	 * 			
	 */
    @Override
    public int comparar(SinergiaActiva primeraSinergia, SinergiaActiva segundaSinergia) {
        int cantidadAportantes = Integer.compare(primeraSinergia.obtenerCantidadAportantes(),
            segundaSinergia.obtenerCantidadAportantes()); 
        
        if (cantidadAportantes != 0)
        	cantidadAportantes = Integer.compare(primeraSinergia.obtenerRasgo().ordinal(),
                    segundaSinergia.obtenerRasgo().ordinal());
        
        return cantidadAportantes; 
    }
}