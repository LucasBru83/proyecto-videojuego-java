package org.ayed;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.ejercito.ArchivoNoExistenteException;
import org.ayed.tft.objeto.Combinador;
import org.ayed.tft.sinergia.Rasgo;
import org.ayed.tft.tienda.Catalogo;

/**
 * Clase para cargar la configuración inicial:
 * - Catalogo de campeones disponibles.
 * - Combinaciones de objetos disponibles.
 * 
 * Manejo de archivos de configuracion .txt
 */
public class ConfiguracionInicial {
	private static final String RUTA_CATALOGO = "catalogo.txt";
    private static final String RUTA_COMBINACIONES = "combinaciones_tft.txt";
    
    private final Catalogo catalogo;
    private final Combinador combinador;

    /**
     * Encadenamiento de constructores, inicializacion default con las constantes de produccion.
     * (Rutas constantes)
     * 
     */
    public ConfiguracionInicial() {
        this(RUTA_CATALOGO, RUTA_COMBINACIONES);
    }

    /**
     * Constructor para pruebas especificas con rutas de archivos alternativas (testing)
     * @param rutaCatalogo
     * @param rutaCombinaciones
     */
    public ConfiguracionInicial(String rutaCatalogo, String rutaCombinaciones) {
        this.catalogo = cargarCatalogo(rutaCatalogo);
        this.combinador = Combinador.cargar(rutaCombinaciones);
    }

    public Catalogo obtenerCatalogo() {
        return this.catalogo;
    }

    public Combinador obtenerCombinador() {
        return this.combinador;
    }

    /**
     * Procesar el archivo, crear los campeones y agregarlos al catalogo.
     * Garen,COMUN,650,60,1,1,80,10,GUARDIA
     * @param archivo
     * @param catalogo
     */
    private static void procesarArchivo(FileReader archivo, Catalogo catalogo)
    {
    	final int NOMBRE = 0;
    	final int RAREZA = 1;
    	final int VIDA = 2;
    	final int DANIO = 3;
    	final int RANGO = 4;
    	final int CADENCIA = 5;
    	final int MANA_MAXIMO = 6;
    	final int MANA_POR_ATAQUE = 7;
    	final int RASGO = 8;
    	final int LONGITUD_MINIMA = 8;
    	final int LONGITUD_MAXIMA = 9;
    	
    	String linea;
    	String[] partes;
    	Campeon campeon = null;
    	Estadisticas estadisticas = null;
    	Scanner scanner = new Scanner(archivo);
    	
    	// variables auxiliares
    	String nombre;
    	Rareza rareza;
    	int vida = 0, danio = 0, rango = 0, cadencia = 0, manaMaximo = 0, manaPorAtaque = 0;
    	
    	while (scanner.hasNextLine())
    	{
    		linea = scanner.nextLine().trim();
    		
    		if (!linea.isEmpty())
    		{
    			partes = linea.split(",");
    			
    			if (partes.length >= LONGITUD_MINIMA && partes.length <= LONGITUD_MAXIMA)
    			{
    				nombre = partes[NOMBRE].trim();
    				rareza = Rareza.valueOf(partes[RAREZA].trim());
    				vida = Integer.parseInt(partes[VIDA].trim());
    				danio = Integer.parseInt(partes[DANIO]);
    				rango = Integer.parseInt(partes[RANGO]);
    				cadencia = Integer.parseInt(partes[CADENCIA]);
    				manaMaximo = Integer.parseInt(partes[MANA_MAXIMO]);
    				manaPorAtaque = Integer.parseInt(partes[MANA_POR_ATAQUE]);
    				
    				if (vida > 0 && danio > 0 && rango > 0 && cadencia > 0 && manaMaximo >= 0 && manaPorAtaque >= 0 && !nombre.isEmpty() && rareza != null)
    				{
	    				estadisticas = new Estadisticas(vida, danio, rango, cadencia, manaMaximo, manaPorAtaque);
	    				
	    				if (partes.length == LONGITUD_MAXIMA && !partes[RASGO].trim().isEmpty())
	    					campeon = new Campeon(nombre, rareza, estadisticas, Rasgo.valueOf(partes[RASGO].trim()));
	    				else
	    					campeon = new Campeon(nombre, rareza, estadisticas); // Por las dudas de recibir un archivo con version antigua
	    				catalogo.agregar(campeon);
    				}
    			}
    		}
    	}
    	scanner.close();
    }
    /**
     * Cargar la configuracion inicial del catalogo con todos los campeones disponibles
     * 
     * formato del archivo:
     * campeon,rareza,vida,danio,rango,cadencia,manaMaximo,manaPorAtaque,Rasgo
     * 
     * @param ruta
     * @return catalogoActualizado el catalogo actualizado
     */
    private static Catalogo cargarCatalogo(String ruta) {
    	if (ruta == null || ruta.trim().isEmpty())
            throw new IllegalArgumentException("ERROR: La ruta no puede ser nula ni vacía al cargar la configuracion inicial.");
    	
    	Catalogo catalogoActualizado = null;
    	FileReader archivo = null;
    	try {
    		archivo = new FileReader(ruta);
    		catalogoActualizado = new Catalogo();
    		procesarArchivo(archivo, catalogoActualizado);
    		archivo.close();
    		
    	} catch (FileNotFoundException e) {
    		throw new ArchivoNoExistenteException("ERROR: El archivo no existe en la ruta: " + ruta);
    	} catch (IOException e) {
            throw new ArchivoNoExistenteException("ERROR: Fallo al leer el archivo: " + ruta);
    	}
    	
    	return catalogoActualizado;
    }

	
	
}
