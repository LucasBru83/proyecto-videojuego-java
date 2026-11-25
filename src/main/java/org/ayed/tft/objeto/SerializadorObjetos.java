package org.ayed.tft.objeto;

import org.ayed.tft.Estadistica;

/**
 * Clase serializadora de Objetos (Componente u ObjetoCombinado).
 * Recibe un objeto y lo devuelve en formato String
 * Utiliza el combinador de la partida. Unico y pre configurado.
 */
public class SerializadorObjetos {
    private final Combinador combinador;
    
    /**
     * Convierte el objeto Componente en un String
     * Formato: C:NOMBRE_COMPONENTE:ESTADISTICA_BONIFICADA:BONIFICACION
     * Ej: C:Espada:DANIO:10
     * 
     * @param componente componente a serializar
     * @return String componente serializado
     */
    private String serializarComponente(Componente componente) {
        return "C:" + componente.obtenerNombre()
                + ":" + componente.obtenerEstadisticaBonificada().name()
                + ":" + componente.obtenerBonificacion(componente.obtenerEstadisticaBonificada());
    }

    /**
     * Recibe un String y lo convierte a su Componente correspondiente
     * @param serializado String serializado de un Componente
     * @return el Componente o null si el String esta vacio
     */
    private Componente deserializarComponente(String serializado) {
    	final int SERIAL_NOMBRE = 1;
    	final int SERIAL_ESTADISTICA = 2;
    	final int SERIAL_BONIFICACION = 3;
    	Componente componente = null;
    	String nombre;
    	Estadistica estadistica;
    	int bonificacion = 0;
    	if (serializado != null && !serializado.isEmpty() && !serializado.isBlank())
    	{
    		String[] valoresSerializados = serializado.split(":");

    		if (valoresSerializados.length > 3)
    		{
    			nombre = valoresSerializados[SERIAL_NOMBRE];
        		estadistica = Estadistica.valueOf(valoresSerializados[SERIAL_ESTADISTICA]);
        		bonificacion = Integer.parseInt(valoresSerializados[SERIAL_BONIFICACION]);
    		} else
    		{
    			// Serializacion V1 (entrega 1) y carga de configuracion
    			nombre = valoresSerializados[SERIAL_NOMBRE - 1];
        		estadistica = Estadistica.valueOf(valoresSerializados[SERIAL_ESTADISTICA - 1]);
        		bonificacion = Integer.parseInt(valoresSerializados[SERIAL_BONIFICACION - 1]);
    		} 

    		componente = new Componente(nombre, estadistica, bonificacion);
    	}
    	
        return componente;
    }

    /**
     * Recibe un objeto que implementa ComponentesObjeto para obtener los componentes que lo forman y asi
     * poder serializarlo en un String del formato:
     * 
     * Formato:
     * 	O:NOMBRE_OBJETO:NOMBRE_COMPONENTE_PRIMERO:ESTADISTICA_BONIFICADA_PRIMERO:BONIFICACION_PRIMERO:NOMBRE_COMPONENTE_SEGUNDO:ESTADISTICA_BONIFICADA_SEGUNDO:BONIFICACION_SEGUNDO
     * @param objeto el objeto a combinar
     * @return el objeto serializado con cada uno de sus componentes
     */
    private String serializarCombinado(ComponentesObjeto objeto) {
        Componente primerComponente = objeto.obtenerPrimerComponente();
        Componente segundoComponente = objeto.obtenerSegundoComponente();

        return "O:" + ((Objeto) objeto).obtenerNombre()
                + ":" + primerComponente.obtenerNombre()
                + ":" + primerComponente.obtenerEstadisticaBonificada().name()
                + ":" + primerComponente.obtenerBonificacion(primerComponente.obtenerEstadisticaBonificada())
                + ":" + segundoComponente.obtenerNombre()
                + ":" + segundoComponente.obtenerEstadisticaBonificada().name()
                + ":" + segundoComponente.obtenerBonificacion(segundoComponente.obtenerEstadisticaBonificada());
    }

    /**
     * Convertir el String serializado de un objeto combinado a el propio objeto, utilizando los dos
     * componentes que lo componen y un combinador con las combinaciones ya pre-configuradas.
     * @param serializado string del objeto serializado
     * @return el objeto combinado
     */
    private Objeto deserializarCombinado(String serializado) {
    	final int NOMBRE_OBJETO = 1;
    	final int NOMBRE_COMPONENTE_UNO = 2;
    	final int ESTADISTICA_COMPONENTE_UNO = 3;
    	final int BONIFICACION_COMPONENTE_UNO = 4;
    	final int NOMBRE_COMPONENTE_DOS = 5;
    	final int ESTADISTICA_COMPONENTE_DOS = 6;
    	final int BONIFICACION_COMPONENTE_DOS = 7;
    	
    	Objeto objetoResultante = null;
    	if (serializado != null && !serializado.isBlank() && !serializado.isEmpty())
    	{
    		String[] valoresSerializados = serializado.split(":");
    		
    		// Primer componente
    		String nombrePrimerComponente = valoresSerializados[NOMBRE_COMPONENTE_UNO];
    		Estadistica estadisticaPrimerComponente = Estadistica.valueOf(valoresSerializados[ESTADISTICA_COMPONENTE_UNO]);
    		int bonificacionPrimerComponente = Integer.parseInt(valoresSerializados[BONIFICACION_COMPONENTE_UNO]);
    		
    		Componente primerComponente = new Componente(nombrePrimerComponente, estadisticaPrimerComponente, bonificacionPrimerComponente);
    		
    		// Segundo componente
    		String nombreSegundoComponente = valoresSerializados[NOMBRE_COMPONENTE_DOS];
    		Estadistica estadisticaSegundoComponente = Estadistica.valueOf(valoresSerializados[ESTADISTICA_COMPONENTE_DOS]);
    		int bonificacionSegundoComponente = Integer.parseInt(valoresSerializados[BONIFICACION_COMPONENTE_DOS]);
    		
    		Componente segundoComponente = new Componente(nombreSegundoComponente, estadisticaSegundoComponente, bonificacionSegundoComponente);
    		
    		// Nombre del objeto resultante
    		String nombreObjeto = valoresSerializados[NOMBRE_OBJETO];

    		objetoResultante = reconstruirCombinado(primerComponente, segundoComponente, nombreObjeto);
    		// Lanza error si no hay una combinacion existente para ese par de componentes

    	}
    	
    	return objetoResultante;
    }
    
    /**
     * Reconstruye un objeto combinado priorizando la receta cargada, pero sin depender de ella.
     * Si la receta no existe o su nombre no coincide con el guardado, se reconstruye
     * directamente desde los componentes serializados.
     *
     * @param primero primer componente guardado.
     * @param segundo segundo componente guardado.
     * @param nombreObjeto nombre guardado del objeto.
     * @return el objeto combinado reconstruido.
     */
    private Objeto reconstruirCombinado(Componente primero, Componente segundo, String nombreObjeto) {
        Objeto combinado = null;

        try {
            combinado = this.combinador.combinar(primero, segundo);
        } catch (CombinacionNoEncontradaException e) {
            combinado = null;
        }

        if (combinado == null || !nombreObjeto.equals(combinado.obtenerNombre()))
            combinado = Combinador.crearObjetoCombinado(primero, segundo, nombreObjeto);

        return combinado;
    }
    
    /**
     * Convierte el string serializado en un componente desde el formato del archivo Combinaciones.txt
     * @param serializado Componente serializado NOMBRE:ESTADISTICA:BONIFICACION
     * @return el componente equivalente
     */
    private Componente deserializarComponenteCombinaciones(String serializado) {
    	final int NOMBRE_COMPONENTE = 0;
    	final int ESTADISTICA_COMPONENTE = 1;
    	final int BONIFICACION_COMPONENTE = 2;
    	
    	Componente componenteResultante = null;
    	if (serializado != null && !serializado.isBlank() && !serializado.isEmpty())
    	{
    		String[] valoresSerializados = serializado.split(":");
    		
    		// Primer componente
    		String nombre = valoresSerializados[NOMBRE_COMPONENTE];
    		Estadistica estadistica = Estadistica.valueOf(valoresSerializados[ESTADISTICA_COMPONENTE]);
    		int bonificacion = Integer.parseInt(valoresSerializados[BONIFICACION_COMPONENTE]);
    		
    		componenteResultante = new Componente(nombre, estadistica, bonificacion);
    	}
    	
    	return componenteResultante;

    }

    /**
     * Constructor del Serializador de Objetos con las combinaciones posibles
     * @param combinador
     */
    public SerializadorObjetos(Combinador combinador) {
        if (combinador == null)
            throw new IllegalArgumentException("ERROR: combinador nulo");
        this.combinador = combinador;
    }

    /**
     * Funcion principal de Serializar:
     * Recibe el objeto y, segun el tipo de objeto guardado: (Componente u Objeto)
     * delega las serializaciones correspondientes a cada uno.
     * @param objeto objeto a serializar
     * @return el string correspondiente a cada tipo.
     * @throws IllegalArgumentException si el objeto a serializar es null (Fallo interno)
     * 		   IllegalArgumentException si el objeto es de un tipo erroneo. (Fallo interno)
     */
    public String serializar(Objeto objeto) {
        if (objeto == null)
            throw new IllegalArgumentException("ERROR: objeto nulo al serializar");
        
        String objetoSerializado = "NINGUNO";

        if (objeto instanceof ComponentesObjeto)
        	objetoSerializado = serializarCombinado((ComponentesObjeto) objeto);

        else if (objeto instanceof Componente)
            objetoSerializado = serializarComponente((Componente) objeto);
        else
        	throw new IllegalArgumentException("ERROR: tipo de objeto no serializable");
        
        return objetoSerializado;
    }

    /**
     * Recibe un string serializado y devuelve el objeto que corresponda:
     * 
     * Componente: 
     * 	C:Espada:DANIO:10
     * 
     * Objeto:
     * 	O:Filo de Maná:Espada:DANIO:10:Lágrimas:MANA_POR_ATAQUE:2
     * 
     * 
     * @param serializado string formateado
     * @return el objeto al que pertenece el string o null si falla por algun motivo la serializacion
     */
    public Objeto deserializar(String serializado) {
    	Objeto objetoResultante = null;
    	
    	if (serializado != null && !serializado.isBlank() && !serializado.equals("NINGUNO"))
    	{
    		// Serializar Componente
	        if (serializado.startsWith("C:"))
	        	objetoResultante = deserializarComponente(serializado);
	        
	        // Serializar Objeto
	        else if (serializado.startsWith("O:"))
	        	objetoResultante = deserializarCombinado(serializado);
	        
	        // Formato viejo || formato del archivo combinaciones.txt
	        else
	        	objetoResultante = deserializarComponenteCombinaciones(serializado);
    	}
        return objetoResultante;
    }


}