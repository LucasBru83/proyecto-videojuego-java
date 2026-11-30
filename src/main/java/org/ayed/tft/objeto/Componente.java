package org.ayed.tft.objeto;

import org.ayed.tft.Estadistica;

/**
 * Objeto básico, que bonifica una única estadística.
 * <p>
 * Dos componentes pueden combinarse para formar un objeto más poderoso, que
 * ocupa un único espacio en el campeón que lo lleva.
 */
public class Componente implements Objeto {
	private final String nombre;
	private final Estadistica estadistica; // estadistica a bonificar
	private final int bonificacion;
    /**
     * Constructor de Componente.
     *
     * @param nombre       Nombre del componente.
     *                     No puede ser nulo ni vacío.
     * @param estadistica  Estadística que bonifica.
     *                     No puede ser nula.
     * @param bonificacion Cantidad que suma a esa estadística.
     * @throws IllegalArgumentException si el nombre es nulo o vacío, o la estadística es nula.
     */
    public Componente(String nombre, Estadistica estadistica, int bonificacion) {
 
    
	    if (nombre == null || nombre.isBlank())
	    	throw new IllegalArgumentException("ERROR: El nombre esta vacio o es nulo");
	    if (estadistica == null)
	    	throw new IllegalArgumentException("ERROR: La estadistica es nula");
	    	
	    this.nombre = nombre;
	    this.estadistica = estadistica;
	    this.bonificacion = bonificacion; // Puede ser negativa
  
    }

    @Override
    public String obtenerNombre() {
        return this.nombre;
    }

    @Override
    public int obtenerBonificacion(Estadistica estadistica) {
    	int bonificacion = 0;
    	if (estadistica.equals(this.estadistica))
    		bonificacion = this.bonificacion;
        return bonificacion;
    }

    /**
     * Obtiene la estadistica que bonifica el componente
     * @return Estadistica
     */
    public Estadistica obtenerEstadisticaBonificada() {
    	return this.estadistica;
    }
    
    /**
     * Compara este componente con otro objeto.
     * <p>
     * Dos componentes son iguales si bonifican la misma estadística en la misma
     * cantidad y llevan el mismo nombre.
     *
     * @param otro Objeto a comparar.
     * @return true si representan el mismo componente, false en caso contrario.
     */
    @Override
    public boolean equals(Object otro) {
    	boolean sonIguales = false;
        if (otro != null && (otro.getClass() == this.getClass()) &&
        	this.nombre != null)
        {
        	// Casteo auxiliar
        	Componente otroAuxiliar = (Componente) otro;
        	if (this.nombre.equals(otroAuxiliar.nombre) &&
        		this.estadistica == otroAuxiliar.estadistica &&
        		this.bonificacion == otroAuxiliar.bonificacion)
        		sonIguales = true;
       
        }
        return sonIguales;
    }

    /**
     * Calcula el código de hash del componente.
     * <p>
     * Dos componentes iguales deben devolver el mismo código de hash.
     *
     * @return el código de hash.
     */
    @Override
    public int hashCode() {
        int resultado = this.nombre.hashCode();
        resultado = 11 * resultado + this.estadistica.ordinal();
        resultado = 11 * resultado + Integer.hashCode(this.bonificacion);
        return resultado;
    }
}
