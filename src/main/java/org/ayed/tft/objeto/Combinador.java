package org.ayed.tft.objeto;

import org.ayed.tda.diccionario.DiccionarioOrdenado;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tda.comparador.Comparador;
import org.ayed.tft.*;
import org.ayed.tft.ejercito.ArchivoNoExistenteException;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;


/**
 * Combinaciones de componentes conocidas.
 * <p>
 * Cada combinación asocia un par de componentes con el objeto que producen. El
 * par no está ordenado: combinar A con B y combinar B con A dan el mismo
 * resultado.
 */
public class Combinador {
	private DiccionarioOrdenado<ClaveCombinacion, Objeto> combinaciones;
	private VectorDinamico<Componente> componentes;
	
    /**
     * Comparacion entre Componentes mas detallada que Componente.equals(otro)
     * 
     * @param uno primer componente
     * @param otro segundo componente a evaluar
     * @return 0 si uno == otro, != 0 si se llaman igual pero no afectan la misma bonif. (Detectar inconsistencias)
     * 
     */
    private static int compararComponentes(Componente uno, Componente otro) {
        int comparacion = Integer.signum(uno.obtenerNombre().compareTo(otro.obtenerNombre())); // -1 0 1

        Estadistica[] valores = Estadistica.values();
        int i = 0;

        while (comparacion == 0 && i < valores.length) {
            comparacion = Integer.signum(Integer.compare(uno.obtenerBonificacion(valores[i]), otro.obtenerBonificacion(valores[i])));
            i++;
        }

        return comparacion;
    }
    
    /**
     * Procesa línea por línea el archivo de configuración de combinaciones.
     *
     * @param archivo    Archivo abierto para lectura.
     * @param combinador Combinador donde se agregan las combinaciones leídas.
     */
    private static void procesarArchivo(FileReader archivo, Combinador combinador, SerializadorObjetos serializador) {
        final String SECCION_COMBINACIONES = "[COMBINACIONES]";
        final int PARTE_COMPONENTE_A = 0;
        final int PARTE_COMPONENTE_B = 1;
        final int PARTE_NOMBRE_RESULTANTE = 2;
        final int PARTES_POR_COMBINACION = 3;

        String seccionActual = "";
        String linea;
        String[] partes;

        Scanner scanner = new Scanner(archivo);
        		
        while (scanner.hasNextLine())
        {
        	linea = scanner.nextLine().trim();

            if (!linea.isEmpty())
            {
               if (linea.startsWith("[") && linea.endsWith("]"))
               {
            	   seccionActual = linea;
               } else if (seccionActual.compareTo(SECCION_COMBINACIONES) == 0)
               {
            	   partes = linea.split(",");

            	   if (partes.length == PARTES_POR_COMBINACION)
            	   {
            		   combinador.agregar(
            				   (Componente) serializador.deserializar(partes[PARTE_COMPONENTE_A]),
            				   (Componente) serializador.deserializar(partes[PARTE_COMPONENTE_B]),
            				   partes[PARTE_NOMBRE_RESULTANTE].trim());
            	   }
               	}
            }
        }
        scanner.close();
        
    }
    
    /**
     * Registra un componente en la lista de componentes conocidos, sin repetirlo.
     *
     * @param componente componente a registrar.
     *                   No puede ser nulo.
     */
    private void registrarComponente(Componente componente) {
        boolean encontrado = false;
        int i = 0;

        while (i < this.componentes.tamanio() && !encontrado)
        {
            if (this.componentes.obtener(i).equals(componente))
                encontrado = true;
            i++;
        }

        if (!encontrado)
            this.componentes.agregar(componente);
    }
	
    /**
     * Constructor de Combinador.
     * <p>
     * Crea un combinador sin ninguna combinación conocida.
     */
    public Combinador() {
        this.combinaciones = new DiccionarioOrdenado<>(new ComparadorClaveCombinacion());
        this.componentes = new VectorDinamico<>();
    }

    /**
     * Constructor de combinador por medio de carga de un archivo con configuraciones
     * preestablecidas.
     * <p>
     * formato .txt
     * <pre>
     * [COMBINACIONES]
     * NOMBRE:ESTADISTICA:BONIFICACION,NOMBRE:ESTADISTICA:BONIFICACION,NOMBRE_RESULTANTE
     * Componente componenteA, Componente componenteB, String nombreResultante
     * </pre>
     * El metodo se invoca una unica vez al iniciar la partida.
     *
     * @param ruta Ruta del archivo de configuracion.
     *             No puede ser nula ni vacia.
     * @return el combinador con todas las combinaciones cargadas.
     * @throws IllegalArgumentException    si la ruta es nula o vacia.
     * @throws ArchivoNoExistenteException si el archivo no existe o no puede leerse.
     */
    public static Combinador cargar(String ruta) {
        if (ruta == null || ruta.trim().isEmpty())
            throw new IllegalArgumentException("ERROR: La ruta del archivo de combinaciones no puede ser nula ni vacía.");

        Combinador combinador = null;
        SerializadorObjetos serializador = null;
        FileReader archivo = null;
        
        try
        {
        	archivo = new FileReader(ruta);
            combinador = new Combinador();
            serializador = new SerializadorObjetos(combinador);
            procesarArchivo(archivo, combinador, serializador);
            archivo.close();
            
        } catch (FileNotFoundException e) {
            throw new ArchivoNoExistenteException("ERROR: El archivo de combinaciones no existe en la ruta: " + ruta);
        } catch (IOException e) {
            throw new ArchivoNoExistenteException("ERROR: Fallo al leer el archivo: " + ruta);
    	}

        return combinador;
    }
    
    /**
     * Obtiene una copia de los componentes únicos que participan de al menos
     * una combinación cargada.
     *
     * @return un vector nuevo con los componentes.
     */
    public VectorDinamico<Componente> obtenerComponentes() {
        VectorDinamico<Componente> copiaComponentes = new VectorDinamico<>();

        for (int i = 0; i < this.componentes.tamanio(); i++)
            copiaComponentes.agregar(this.componentes.obtener(i));

        return copiaComponentes;
    }
    
    /*
     * Deserializa un componente.
     * 
     * Estructura guardada: NOMBRE:ESTADISTICA:BONIFICACION.
     *
     * @param componenteSerializado Cadena serializada del componente.
     * @return el componente reconstruido o null si hay campos incorrectos (o no hay).
     
    private static Componente deserializarComponente(String componenteSerializado) {
        final int PARTE_NOMBRE = 0;
        final int PARTE_ESTADISTICA = 1;
        final int PARTE_BONIFICACION = 2;
        final int PARTES_POR_COMPONENTE = 3;
        
        Componente componente = null;
        String[] valores = componenteSerializado.trim().split(":");

        if (valores.length == PARTES_POR_COMPONENTE)
        {
        	componente = new Componente(
                    valores[PARTE_NOMBRE].trim(),
                    Estadistica.valueOf(valores[PARTE_ESTADISTICA].trim()),
                    Integer.parseInt(valores[PARTE_BONIFICACION].trim()));
        	
        }

        return componente;
    }

    */
    
    /**
     * Agrega una combinación.
     * <p>
     * Si ya existe una combinación para ese par de componentes, se reemplaza.
     *
     * @param primero          Primer componente de la combinación.
     *                         No puede ser nulo.
     * @param segundo          Segundo componente de la combinación.
     *                         No puede ser nulo.
     * @param nombreResultante Nombre del objeto que produce la combinación.
     *                         No puede ser nulo ni vacío.
     * @throws IllegalArgumentException si algún componente es nulo, o el nombre es nulo o vacío.
     */
    public void agregar(Componente primero, Componente segundo, String nombreResultante) {
        if (primero == null)
        	throw new IllegalArgumentException("ERROR: primer componente nulo al agregar");
        if (segundo == null)
        	throw new IllegalArgumentException("ERROR: segundo componente nulo al agregar");
        if (nombreResultante == null)
        	throw new IllegalArgumentException("ERROR: el nombre es nulo");
        if (nombreResultante.isBlank())
        	throw new IllegalArgumentException("ERROR: el nombre está vacío");
        
        registrarComponente(primero);
        registrarComponente(segundo);
        
        Objeto objeto = new ObjetoCombinado(primero, segundo, nombreResultante);
        
        ClaveCombinacion clave = new ClaveCombinacion(primero, segundo);
        
        if (this.combinaciones.obtenerValor(clave) == null)
        {
        	this.combinaciones.agregar(clave, objeto);
        } else
        {
        	this.combinaciones.eliminar(clave);
        	this.combinaciones.agregar(clave, objeto);
        }


    }

    /**
     * Combina dos componentes en el objeto que les corresponde.
     *
     * @param primero Primer componente a combinar.
     *                No puede ser nulo.
     * @param segundo Segundo componente a combinar.
     *                No puede ser nulo.
     * @return el objeto que producen.
     * @throws IllegalArgumentException         si algún componente es nulo.
     * @throws CombinacionNoEncontradaException si no hay una combinación para ese par
     *                                          de componentes.
     */
    public Objeto combinar(Componente primero, Componente segundo) {
        if (primero == null)
        	throw new IllegalArgumentException("ERROR: El primer componente es null al combinar");
        if (segundo == null)
        	throw new IllegalArgumentException("ERROR: El primer componente es null al combinar");
    	
        Objeto objeto = null;
        ClaveCombinacion clave = new ClaveCombinacion(primero, segundo);
        objeto = this.combinaciones.obtenerValor(clave);
        
        if (objeto == null)
            throw new CombinacionNoEncontradaException("ERROR: Combinacion no encontrada en la configuracion.");

        return objeto;
    }
    
    
    /**
     * Reconstruye un objeto combinado con sus componentes y el nombre guardado,
     * sin depender de que exista una receta cargada.
     *
     * @param primero primer componente del objeto.
     * @param segundo segundo componente del objeto.
     * @param nombre  nombre con el que se guardó el objeto.
     * @return el objeto combinado reconstruido.
     * @throws IllegalArgumentException si algún componente es nulo, o el nombre
     * 			es nulo o vacío.
     */
    public static Objeto crearObjetoCombinado(Componente primero, Componente segundo, String nombre) {
        if (primero == null || segundo == null)
            throw new IllegalArgumentException("ERROR: componente nulo al reconstruir un objeto combinado");
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("ERROR: nombre de objeto combinado nulo o vacío");

        return new ObjetoCombinado(primero, segundo, nombre);
    }
    
    
    /**
     * Clase privada del metodo para generar una clave a un par A B / B A de componentes.
     * <p>
     * Combinar A con B y combinar B con A dan el mismo resultado.
     */
    private static class ClaveCombinacion {
        private final Componente primero;
        private final Componente segundo;

        public ClaveCombinacion(Componente uno, Componente otro)
        {
            if (compararComponentes(uno, otro) <= 0)
            {
                this.primero = uno;
                this.segundo = otro;
            } else
            {
                this.primero = otro;
                this.segundo = uno;
            }
        }
    }

    /**
     * Comparador de claveCombinacion sin importar Par A B || B A
     * <p>
     * 
     */
    private static class ComparadorClaveCombinacion implements Comparador<ClaveCombinacion> {

    	/**
    	 * una claveCombinacion es igual a otra si sus dos componentes son iguales.
    	 * 
    	 * @param una ClaveCombinacion
    	 * @param otra ClaveCombinacio
    	 * @return 0 si una == otra, < 0 si una < otra y > 0 si una > otra
    	 */
    	@Override
    	public int comparar(ClaveCombinacion una, ClaveCombinacion otra)
    	{
    		int comparacion = compararComponentes(una.primero, otra.primero);

    		if (comparacion == 0)
    			comparacion = compararComponentes(una.segundo, otra.segundo);

    		return comparacion;
    	}
    }


    
    /**
     * Clase auxiliar de un objeto Combinado el cual guarda su nombre resultante
     * y los componentes que lo componen (no importa el orden).
     */
    private static class ObjetoCombinado implements Objeto, ComponentesObjeto {

    	private String nombre;
    	private Componente componenteA;
    	private Componente componenteB;
    	
    	public ObjetoCombinado(Componente uno, Componente dos, String nombreObjeto) {
    		this.nombre = nombreObjeto;
    		this.componenteA = uno;
    		this.componenteB = dos;
    	}
    	
		@Override
		public String obtenerNombre() {
			return this.nombre;
		}
		@Override
		public int obtenerBonificacion(Estadistica estadistica) {
			int bonificado = componenteA.obtenerBonificacion(estadistica) +
					componenteB.obtenerBonificacion(estadistica);
			return bonificado;
		}
		
		@Override
		public Componente obtenerPrimerComponente() {
			return this.componenteA;
		}
		
		@Override
		public Componente obtenerSegundoComponente() {
			return this.componenteB;
		}
    	
    }

}

