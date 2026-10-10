package org.ayed.tft.campeon;

import org.ayed.tft.Estadistica;

/**
 * Conjunto de estadísticas base de un campeón.
 * <p>
 * Representa los valores del campeón sin objetos equipados y sin escalado por
 * estrellas.
 */
public class Estadisticas {
	private int vida, danio, rango, cadencia, manaMaximo, manaPorAtaque;
    /**
     * Constructor de Estadisticas.
     *
     * @param vida          Puntos de vida máximos. Debe ser mayor a cero.
     * @param danio         Daño por ataque. Debe ser mayor a cero.
     * @param rango         Alcance en celdas. Debe ser mayor a cero.
     * @param cadencia      Ciclos entre acciones. Debe ser mayor a cero.
     * @param manaMaximo    Maná necesario para lanzar la habilidad. No puede ser negativo.
     * @param manaPorAtaque Maná ganado por ataque. No puede ser negativo.
     * @throws IllegalArgumentException si algún valor no cumple su precondición.
     */
    public Estadisticas(int vida, int danio, int rango, int cadencia,
                        int manaMaximo, int manaPorAtaque) {
    	if (vida <= 0 ||
    		danio <= 0 ||
    		rango <= 0 ||
    		cadencia <= 0 ||
    		manaMaximo < 0 ||
    		manaPorAtaque < 0) {
    		throw new IllegalArgumentException("ERROR: Estadistica invalida");
    	}
    		
        this.vida = vida;
        this.danio = danio;
        this.rango = rango;
        this.cadencia = cadencia;
        this.manaMaximo = manaMaximo;
        this.manaPorAtaque = manaPorAtaque;
    }
    
    /**
     * Constructor de copia de Estadistica
     * 
     * @param estadisticaOriginal estadistica a copiar
     */
    public Estadisticas(Estadisticas estadisticaOriginal) {
    	if (estadisticaOriginal == null) {
            throw new IllegalArgumentException("ERROR: Estadisticas a copiar nulas");
        }
        this.vida = estadisticaOriginal.vida;
        this.danio = estadisticaOriginal.danio;
        this.rango = estadisticaOriginal.rango;
        this.cadencia = estadisticaOriginal.cadencia;
        this.manaMaximo = estadisticaOriginal.manaMaximo;
        this.manaPorAtaque = estadisticaOriginal.manaPorAtaque;
    }

    /**
     * Obtiene el valor base de una estadística.
     *
     * @param estadistica Estadística a consultar.
     *                    No puede ser nula.
     * @return el valor base de esa estadística.
     * @throws IllegalArgumentException si la estadística es nula.
     */
    public int obtenerValor(Estadistica estadistica) {
    	if (estadistica == null)
    		throw new IllegalArgumentException("ERROR: Estadistica no puede ser nula");

        switch (estadistica)
        {
        	case VIDA:
        		return this.vida;
        	case DANIO:
        		return this.danio;
        	case RANGO:
        		return this.rango;
        	case CADENCIA:
        		return this.cadencia;
        	case MANA_MAXIMO:
        		return this.manaMaximo;
        	case MANA_POR_ATAQUE:
        		return this.manaPorAtaque;
        	default:
        		throw new IllegalArgumentException("ERROR: Estadistica incorrecta");
        }
    }
    
    /**
     * Aumenta el valor de una estadísticaActual.
     *
     * @param estadistica Estadística a modificar, cantidad cantidad a modificar.
     *                    No puede ser nula.
     * @throws IllegalArgumentException si la estadística es nula o si cantidad es negativa.
     */
    public void aumentarValor(Estadistica estadistica, int cantidad) {
    	if (estadistica == null)
    		throw new IllegalArgumentException("ERROR: Estadistica no puede ser nula");
    	if (cantidad < 0)
    		throw new IllegalArgumentException("ERROR: La cantidad no puede ser negativa");
    	
    	switch (estadistica)
        {
        	case VIDA:
        		this.vida = Math.max(1, this.vida + cantidad);
        		break;
        	case DANIO:
        		this.danio = Math.max(1,this.danio + cantidad);
        		break;
        	case RANGO:
        		this.rango = Math.max(1, this.rango + cantidad);
        		break;
        	case CADENCIA:
        		this.cadencia = Math.max(1, this.cadencia + cantidad);
        		break;
        	case MANA_MAXIMO:
        		this.manaMaximo = Math.max(0, this.manaMaximo + cantidad);
        		break;
        	case MANA_POR_ATAQUE:
        		this.manaPorAtaque = Math.max(0, this.manaPorAtaque + cantidad);
        		break;
        	default:
        		throw new IllegalArgumentException("ERROR: Estadistica incorrecta");
        }
        
    }
    /**
     * Disminuir el valor de una estadísticaActual.
     *
     * @param estadistica Estadística a modificar, cantidad cantidad a modificar.
     *                    No puede ser nula.
     * @throws IllegalArgumentException si la estadística es nula o si cantidad es negativa.
     */
    public void disminuirValor(Estadistica estadistica, int cantidad) {
    	if (estadistica == null)
    		throw new IllegalArgumentException("ERROR: Estadistica no puede ser nula");
    	if (cantidad < 0)
    		throw new IllegalArgumentException("ERROR: La cantidad no puede ser negativa");
    	
    	switch (estadistica)
        {
        	case VIDA:
        		this.vida = Math.max(1, this.vida - cantidad);
        		break;
        	case DANIO:
        		this.danio = Math.max(1,this.danio - cantidad);
        		break;
        	case RANGO:
        		this.rango = Math.max(1, this.rango - cantidad);
        		break;
        	case CADENCIA:
        		this.cadencia = Math.max(1, this.cadencia - cantidad);
        		break;
        	case MANA_MAXIMO:
        		this.manaMaximo = Math.max(0, this.manaMaximo - cantidad);
        		break;
        	case MANA_POR_ATAQUE:
        		this.manaPorAtaque = Math.max(0, this.manaPorAtaque - cantidad);
        		break;
        	default:
        		throw new IllegalArgumentException("ERROR: Estadistica incorrecta");
        }
        
    }
    
    /*
     * Insertar el valor de una estadística.
     * <p>
     * Por ejemplo, para reiniciar un valor a su valor base.
     *
     * @param estadistica Estadística a modificar, cantidad cantidad a modificar, debe cumplir con las restricciones.
     *                    No puede ser nula.
     * @throws IllegalArgumentException si la estadística es nula y si la cantidad a insertar es incorrecta.
     */
    public void insertarValor(Estadistica estadistica, int cantidad) {
    	if (estadistica == null)
    		throw new IllegalArgumentException("ERROR: Estadistica no puede ser nula");
    	if (cantidad < 0)
    		throw new IllegalArgumentException("ERROR: La cantidad no puede ser negativa");
    	
    	switch (estadistica)
        {
        	case VIDA:
        		this.vida = Math.max(1, cantidad);
        		break;
        	case DANIO:
        		this.danio = Math.max(1, cantidad);
        		break;
        	case RANGO:
        		this.rango = Math.max(1, cantidad);
        		break;
        	case CADENCIA:
        		this.cadencia = Math.max(1, cantidad);
        		break;
        	case MANA_MAXIMO:
        		this.manaMaximo = Math.max(0, cantidad);
        		break;
        	case MANA_POR_ATAQUE:
        		this.manaPorAtaque = Math.max(0, cantidad);
        		break;
        	default:
        		throw new IllegalArgumentException("ERROR: Estadistica incorrecta");
        }
        
    	
    }
    
}
