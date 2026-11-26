package org.ayed.tft.sinergia;

import org.ayed.tft.Estadistica;

/**
 * Rasgo de un campeon.
 */
public enum Rasgo {
	// Tipos de rasgos disponibles
    GUARDIA(2, Estadistica.VIDA, 150),
    ASESINO(2, Estadistica.DANIO, 20),
    MAGO(2, Estadistica.RANGO, 1);
	
    private final int umbral;
    private final Estadistica estadistica;
    private final int bonificacion;

    /**
     * Constructor privado de Enum (Solo es llamado por rasgos disponibles)
     * @param umbral cantidad de campeones necesarios para activar la sinergia
     * @param estadistica estadistica que afecta esa sinergia
     * @param bonificacion valor que afecte esa sinergía
     */
    Rasgo(int umbral, Estadistica estadistica, int bonificacion) {
        this.umbral = umbral;
        this.estadistica = estadistica;
        this.bonificacion = bonificacion;
    }

    /**
     * Obtener cantidad de campeones necesaria para activar la sinergia.
     * @return umbral
     */
    public int obtenerUmbral() {
    	return this.umbral;
    }
    
    /**
     * Obtener la estadistica afectada. Estadistica.ESTADISTICA
     * @return Estadistica
     */
    public Estadistica obtenerEstadistica() {
    	return this.estadistica;
    }
    
    /**
     * valor de la bonificacion hacia obtenerEstadistica()
     * @return int
     */
    public int obtenerBonificacion() {
    	return this.bonificacion;
    }
}
