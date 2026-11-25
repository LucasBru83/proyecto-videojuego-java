package org.ayed.tft.sinergia;

/**
 * Clase clave de Conjunto ordenado de campeones con el mismo Rasgo, que se activaron durante la partida (su sinergía)
 */
public class SinergiaActiva {
    private final Rasgo rasgo;
    private final int cantidadAportantes;

    /**
     * Constructor de Sinergía Activa
     * @param rasgo rasgo a acumular
     * @param cantidadAportantes Campeones con ese rasgo en partida.
     * @throws IllegalArgumentException si rasgo es nulo o cantidadAportantes es negativo.
     */
    public SinergiaActiva(Rasgo rasgo, int cantidadAportantes) {
        if (rasgo == null || cantidadAportantes < 0)
            throw new IllegalArgumentException("ERROR: Rasgo nulo o cantidad aportantes negativa a la hora de construir SinergiaActiva");
        this.rasgo = rasgo;
        this.cantidadAportantes = cantidadAportantes;
    }

    
    /**
     * obtener Rasgo a contar.
     * @return
     */
    public Rasgo obtenerRasgo() {
    	return this.rasgo;
    }
    
    /**
     * obtener la cantidad de campeones con el mismo rasgo.
     * @return
     */
    public int obtenerCantidadAportantes() {
    	return this.cantidadAportantes;
    }
}
