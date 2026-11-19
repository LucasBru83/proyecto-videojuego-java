package org.ayed.tft.objeto;


/**
 * Interfaz de los dos componentes que hacen un objeto.
 * 
 */
public interface ComponentesObjeto {

	/**
	 * Obtiene el primer componente
	 * @return Componente A
	 */
	Componente obtenerPrimerComponente();
	
	/**
	 * Obtiene el segundo componente
	 * @return Componente B
	 */
	Componente obtenerSegundoComponente();
}
