package org.ayed;

import java.util.Scanner;

import org.ayed.tda.lista.Lista;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.*;
import org.ayed.tft.combate.Combate;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.ejercito.*;
import org.ayed.tft.objeto.*;
import org.ayed.tft.rng.*;
import org.ayed.tft.sinergia.CalculadorSinergias;
import org.ayed.tft.sinergia.Rasgo;
import org.ayed.tft.sinergia.SinergiaActiva;
import org.ayed.tft.tablero.*;
import org.ayed.tft.tienda.*;

public class Main {
	private static final Scanner SCANNER = new Scanner(System.in);
	private static final int OPCION_ESTADO_GRAL = 1;
	private static final int OPCION_TIENDA = 2;
	private static final int OPCION_BANCO_TABLERO = 3;
	private static final int OPCION_VENDER = 4;
	private static final int OPCION_INVENTARIO = 5;
	private static final int OPCION_PERSISTENCIA = 6;
	private static final int OPCION_COMBATE = 6;
	private static final int OPCION_GUARDAR_PARTIDA = 7;
	private static final int OPCION_MODO_PRUEBAS = 7;
	private static final int OPCION_SALIR = 8;
	private static final int OPCION_JUGAR_PARTIDA = 9;
	private static final int CICLOS_MAXIMOS_SIMULACION = 1000;
	private static final int COPIAS_INICIALES_POR_COMPONENTE = 2;
	private static final int ORO_INICIAL = 25;
	private static final int COMBATES_TOTALES = 10;
	

	/**
	 * Programa principal en forma de menús desplegables en la consola donde se prueba el comportamiento
	 * del juego.
	 * 
	 * <p>	
	 * ¿Que se puede hacer?
	 * 
	 * 	Ver Estado General
	 * 		--- ESTADO GENERAL DEL EJÉRCITO ---
	 * 		💰 Oro actual: 25
	 *		⭐ Nivel actual: 1 (Límite de despliegue: 1 campeones)
	 *
	 *		📦 BANCO (Capacidad 9):
	 *		  Slot 0: [Vacío]
	 *		  Slot 1: [Vacío]
	 *		  Slot 2: [Vacío]
	 *		  Slot 3: [Vacío]
	 *		  Slot 4: [Vacío]
	 * 		  Slot 5: [Vacío]
	 *		  Slot 6: [Vacío]
	 *		  Slot 7: [Vacío]
	 *		  Slot 8: [Vacío]
	 *		
	 *		⚔️ TABLERO (Grilla 8x8 - Mitad del Jugador: Filas 4 a 7):
	 *		  [Sin campeones desplegados]
	 *		
	 *		🎒 INVENTARIO DE OBJETOS (3 objetos):
	 *		  Slot 0: Espadón
	 *		  Slot 1: Cinturón de Gigante
	 *		  Slot 2: Vara Innecesariamente Larga
	 *
     *  Tienda
	 *    --- TIENDA DE CAMPEONES ---
	 *	 	💰 Oro disponible: 25
	 *	 	
	 *	 	OFERTAS ACTUALES: (ejemplo ilustrativo)
	 *	 	  [0] Blitzcrank | Rareza: POCO_COMUN | Costo: $2 (Copias en reserva: 63)
	 *	 	  [1] Blitzcrank | Rareza: POCO_COMUN | Costo: $2 (Copias en reserva: 63)
	 *	 	  [2] Garen | Rareza: COMUN | Costo: $1 (Copias en reserva: 81)
	 *	 	  [3] Garen | Rareza: COMUN | Costo: $1 (Copias en reserva: 81)
	 *	 	  [4] Ahri | Rareza: POCO_COMUN | Costo: $2 (Copias en reserva: 63)
	 *	 	
	 *	 	OPCIONES DE TIENDA:
	 *	 	1. Comprar Oferta
	 *	 	2. Refrescar Tienda (Cuesta $2)
	 *	 	3. Volver al menú principal
	 *
     *  Banco y Tablero
     *  	--- GESTIÓN DE BANCO Y TABLERO ---
	 *		1. Desplegar del Banco al Tablero
	 *		2. Replegar del Tablero al Banco
	 *		3. Subir de Nivel al Jugador
	 *		4. Volver al menú principal
     *  
     *  Vender Campeón
     *  	Vender desde el banco
     *  	Vender desde el tablero
     *  
     *  
     *  Inventario y Objetos
     *  	Equipar un objeto a un campeon en el tablero
     *  	Desequipar un objeto a un campeon (no implementado)
     *  
     *  Guardar / Cargar Partida
     *   
	 * 		
	 * @param args
	 */
    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("            INICIALIZANDO SIMULADOR TFT             ");
        System.out.println("====================================================\n");
        int opcion;
        RNG rng = new RNGConSemilla(12345L);
        // RNGconSemilla(System.currentTimeMillis()) semilla dinamica (hora actual del sistema en milisegundos)
        
        ConfiguracionInicial configuracion = cargarConfiguracionInicial();
        if (configuracion != null)
        {
        	Catalogo catalogo = configuracion.obtenerCatalogo();
        	Combinador combinador = configuracion.obtenerCombinador();
            
            Banco banco = new Banco(9);
            Tablero tablero = new Tablero(8, 8);
            VectorDinamico<ReservaCopias> reservaGlobal = new VectorDinamico<>();
            
            // Llenar la reserva con el catalogo
            for (int i = 0; i < catalogo.obtenerCantidad() ; i++)
            	reservaGlobal.agregar(new ReservaCopias(catalogo.obtener(i)));
            
            Ejercito ejercito = new Ejercito(new Tienda(catalogo, rng, reservaGlobal), banco, tablero);
            

            prepararEjercitoInicial(ejercito, combinador);

            // Bucle del menu principal
            boolean salir = false;
            while (!salir)
            {
                mostrarMenuPrincipal();
                opcion = leerEntero("Seleccione una opción: ");
                if (opcion == OPCION_SALIR)
                	salir = true;
                else
                	ejercito = procesarOpcionPrincipal(opcion, ejercito, catalogo, rng, combinador);
            }

            System.out.println("\n¡Gracias por jugar! Finalizando simulación...");
        }
        else
        	System.out.println("\n No se puede iniciar el juego sin la configuracion inicial.");
    	
    }
    
    /**
     * Auxiliar para cargar la configuracion y salvarse de cargar la partida sin los archivos
     * de configuracion correspondientes.
     * @return la configuracion cargada o null para no iniciar la partida hasta que 
     * 			se carguen los archivos combinaciones_tft.txt y catalogo.txt
     */
    private static ConfiguracionInicial cargarConfiguracionInicial() {
        ConfiguracionInicial configuracion = null;

        try {
            configuracion = new ConfiguracionInicial();
        } catch (ArchivoNoExistenteException e) {
            System.err.println("ERROR: Es necesario combinaciones_txt y catalogo.txt (README.md): " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("ERROR: Configuración inicial inválida: " + e.getMessage());
        }

        return configuracion;
    }

    // -------------------------------------------------------------------------
    // MÉTODOS DE LECTURA E INICIALIZACIÓN
    // -------------------------------------------------------------------------
    
    /**
     * Espera la lectura de un numero por stdin (teclado)
     * y convierte ese string en un entero.
     * 
     * @param mensaje mensaje a mostrarle al usuario para indicarle que ingrese un numero
     * @return el numero ingresado por el usuario o -1 si no es un numero (o es negativo)
     */
    private static int leerEntero(String mensaje) {
        int numero = -1;
        System.out.print(mensaje);
        String entrada = SCANNER.nextLine().trim();
        try {
            numero = Integer.parseInt(entrada);
            if (numero < 0)
            	numero = -1;
        } catch (NumberFormatException e) {
            numero = -1;
        }
        return numero;
    }


    /**
     * Carga el estado inicial del ejército: oro y componentes definidos
     * en las recetas de combinación.
     *
     * @param ejercito ejército del jugador.
     * @param combinador combinador con las recetas y componentes cargados.
     * @throws IllegalArgumentException si el ejército o el combinador son nulos.
     */
    private static void prepararEjercitoInicial(Ejercito ejercito, Combinador combinador) {
        if (ejercito == null || combinador == null)
            throw new IllegalArgumentException("ERROR: ejercito o combinador nulo al preparar el estado inicial");

        ejercito.agregarOro(ORO_INICIAL);

        VectorDinamico<Componente> componentes = combinador.obtenerComponentes();
        int i;
        int copia;

        for (i = 0; i < componentes.tamanio(); i++)
            for (copia = 0; copia < COPIAS_INICIALES_POR_COMPONENTE; copia++)
                ejercito.agregarObjeto(componentes.obtener(i));
    }

    // -------------------------------------------------------------------------
    // MÉTODOS DE IMPRESIÓN (RESPONSABILIDAD ÚNICA)
    // -------------------------------------------------------------------------
    
    /**
     * Imprime el menú principal
     */
    private static void mostrarMenuPrincipal() {
        System.out.println("\n====================================================");
        System.out.println("                MENÚ PRINCIPAL TFT                 ");
        System.out.println("====================================================");
        System.out.println("1. Ver Estado General");
        System.out.println("2. Tienda");
        System.out.println("3. Banco y Tablero");
        System.out.println("4. Vender Campeón");
        System.out.println("5. Inventario y Objetos");
        System.out.println("6. Guardar / Cargar Partida");
        System.out.println("7. Modo pruebas E1/E2");
        System.out.println("8. Salir");
        System.out.println("9. Jugar partida completa");
    }
    
    /**
     * Muestra la información de un campeón en este formato:
     * 
     * Nombre: Blitzcrank | ★1 | Vida: 800 | Daño: 70 | Rango: 1 | Cadencia: 1 | Mana por ataque: 20
     * Objetos: Slot 0: Espadón| 
     * 
     * @param campeon campeon a mostrar
     */
    private static void mostrarCampeon(Campeon campeon) {
        System.out.println("    Nombre: " + campeon.obtenerNombre() +
        		" | Rareza: " + campeon.obtenerRareza() + 
                " | ★" + campeon.obtenerEstrellas() + 
                " | Vida Actual: " + campeon.obtenerVidaActual() +
                " | Vida Maxima: " + campeon.obtenerEstadistica(Estadistica.VIDA) +
                " | Daño: " + campeon.obtenerEstadistica(Estadistica.DANIO) +
                " | Rango: " + campeon.obtenerEstadistica(Estadistica.RANGO) + 
                " | Cadencia: " + campeon.obtenerEstadistica(Estadistica.CADENCIA) +
                " | Mana por ataque: " + campeon.obtenerEstadistica(Estadistica.MANA_POR_ATAQUE));
        
        System.out.print("    Objetos: ");
        if (campeon.obtenerCantidadObjetos() > 0)
        	for (int i = 0; i < campeon.obtenerCantidadObjetos(); i++)
        		System.out.println("      Slot " + i + ": " + campeon.obtenerObjeto(i).obtenerNombre() + "| ");
        else
        	System.out.println("Sin objetos colocados");
     	
    }

    /**
     * Imprimir el "header" de la información del jugador
     * <p>
     * 	Imprime el oro y el nivel actual.
     * 
     * @param ejercito ejercito del jugador
     */
    private static void imprimirEstadoJugador(Ejercito ejercito) {
        System.out.println("\n--- ESTADO GENERAL DEL EJÉRCITO ---");
        System.out.println("💰 Oro actual: " + ejercito.obtenerOro());
        System.out.println("⭐ Nivel actual: " + ejercito.obtenerNivel() + " (Límite de despliegue: " + ejercito.obtenerNivel() + " campeones)");
    }

    /**
     * 
     * Imprime todos los campeones que hay en el banco
     * 	Ejemplo:
     * 📦 BANCO (Capacidad 9):
	 *	  Slot 0: [Vacío]
	 *	  Slot 1: [Vacío]
	 *	  Slot 2: 
	 *	    Nombre: Garen | ★1 | Vida: 650 | Daño: 60 | Rango: 1 | Cadencia: 1 | Mana por ataque: 10
	 *	    Objetos:     Sin objetos colocados
	 *	  Slot 3: 
	 *	    Nombre: Veigar | ★1 | Vida: 500 | Daño: 40 | Rango: 4 | Cadencia: 1 | Mana por ataque: 10
	 *	    Objetos:     Sin objetos colocados
	 *	  Slot 4: 
	 *	    Nombre: Veigar | ★1 | Vida: 500 | Daño: 40 | Rango: 4 | Cadencia: 1 | Mana por ataque: 10
	 *	    Objetos:     Sin objetos colocados
	 *	  Slot 5: [Vacío]
	 *	  Slot 6: [Vacío]
	 *	  Slot 7: [Vacío]
	 *	  Slot 8: [Vacío]
     * 
     * @param ejercito ejercito del jugador
     */
    private static void imprimirBanco(Ejercito ejercito) {
        System.out.println("\n📦 BANCO (Capacidad " + ejercito.obtenerCapacidadDelBanco() + "):");
        for (int i = 0; i < ejercito.obtenerCapacidadDelBanco(); i++) {
            Campeon c = ejercito.obtenerDelBanco(i);
            if (c != null)
            {
                System.out.println("  Slot " + i + ": ");
                mostrarCampeon(c);
            } else 
                System.out.println("  Slot " + i + ": [Vacío]");
            
        }
    }

    /**
     * Imprime el tablero del jugador
     * <p>
     * 	(Su ejercito desplegado en ese momento de la partida en el tablero)
     * 
     * 
     * @param ejercito ejercito del jugador
     */
    private static void imprimirTablero(Ejercito ejercito) {
        System.out.println("\n⚔️ TABLERO (Grilla 8x8 - Mitad del Jugador: Filas 4 a 7):");
        int desplegados = 0;
        int campeonesTablero = ejercito.obtenerCantidadCampeonesTablero();
        Campeon campeon;
        
        int i = 0, j = 0;
        while (i < ejercito.obtenerFilasDelTablero() && desplegados < campeonesTablero)
        {
        	j = 0;
        	while (j < ejercito.obtenerColumnasDelTablero() && desplegados < campeonesTablero)
        	{
        		campeon = ejercito.obtenerDelTablero(i, j);
        		if (campeon != null)
        		{
                    desplegados++;
                    System.out.println("  Posición (" + i + ", " + j + "): ");
                    mostrarCampeon(campeon);
        		}
        		j++;
        	}
        	i++;
        }
        
        if (desplegados == 0)
            System.out.println("  [Sin campeones desplegados]");
        
    }
    
    /**
     * Imprime las sinergias activas del ejercito desplegado (aliado) sin modificar.
     * @param ejercito
     */
    private static void imprimirSinergias(Ejercito ejercito) {
        VectorDinamico<Campeon> desplegados = new VectorDinamico<>();
        Campeon campeon = null;
        for (int i = 0; i < ejercito.obtenerFilasDelTablero(); i++)
            for (int j = 0; j < ejercito.obtenerColumnasDelTablero(); j++)
            {
                campeon = ejercito.obtenerDelTablero(i, j);
                if (campeon != null)
                    desplegados.agregar(campeon);
            }

        Lista<SinergiaActiva> activas = CalculadorSinergias.calcular(desplegados).elementos();

        System.out.println("\n--- SINERGIAS DEL EJÉRCITO DESPLEGADO ---");
        if (activas.vacio()) 
            System.out.println("  (sin sinergias activas)");
        else
        {
        	for (int i = 0; i < activas.tamanio(); i++)
            {
                SinergiaActiva sinergia = activas.dato(i);
                Rasgo rasgo = sinergia.obtenerRasgo();
                System.out.println("  " + rasgo +
                    " (" + sinergia.obtenerCantidadAportantes() + "): +" +
                    rasgo.obtenerBonificacion() + " " + rasgo.obtenerEstadistica());
            }
        }

    }
    
    
    /**
     * Imprime una lista de los objetos en el inventario
     * 
     * @param ejercito ejercito del jugador, ejercito.obtenerCantidadObjetos() > 0
     */
    private static void imprimirInventario(Ejercito ejercito) {
        System.out.println("\n🎒 INVENTARIO DE OBJETOS (" + ejercito.obtenerCantidadObjetos() + " objetos):");
        Objeto objeto;
        for (int i = 0; i < ejercito.obtenerCantidadObjetos(); i++)
        {
        	objeto = ejercito.obtenerObjeto(i);
            System.out.println("  Slot " + i + ": " + objeto.obtenerNombre());
        }
    }

    /**
     * main de la opción 1 - Mostrar estado general
     * 
     * @param ejercito ejercito del jugador
     */
    private static void mostrarEstadoGeneral(Ejercito ejercito) {
        imprimirEstadoJugador(ejercito);
        imprimirBanco(ejercito);
        imprimirTablero(ejercito);
        imprimirSinergias(ejercito);
        imprimirInventario(ejercito);
    }

    /**
     * Mostrar las ofertas actuales de la tienda y el oro disponible del jugador
     * 
     * @param ejercito ejercito del jugador
     * @param tienda tienda de la partida
     */
    private static void mostrarOfertasTienda(Ejercito ejercito) {
        System.out.println("\n--- TIENDA DE CAMPEONES ---");
        System.out.println("💰 Oro disponible: " + ejercito.obtenerOro());
        System.out.println("\nOFERTAS ACTUALES:");
        Campeon oferta;
        
        for (int i = 0; i < ejercito.obtenerCantidadOfertas(); i++)
        {
            oferta = ejercito.obtenerOferta(i);
            if (oferta != null)
            {
                int copiasRestantes = ejercito.obtenerCopiasEnReserva(oferta.obtenerNombre());
                System.out.println("  [" + i + "] " + oferta.obtenerNombre() + 
                                   " | Rareza: " + oferta.obtenerRareza() + 
                                   " | Costo: $" + oferta.obtenerRareza().obtenerCosto() + 
                                   " (Copias en reserva: " + copiasRestantes + ")");
            } else
                System.out.println("  [" + i + "] [Agotado]");
        }
    }

    
    // -------------------------------------------------------------------------
    // ACCIONES DE LA TIENDA
    // -------------------------------------------------------------------------
    
    /**
     * sub-menu para atrapar la compra efectuada (ingreso de indice)
     * 
     * <p>
     * 	Solo efectua la compra si el usuario ingresa un numero dentro del rango. Despues, si hay
     * 	o no un campeón dentro depende de ejercito.comprar()
     * 
     * @param ejercito ejercito del jugador
     */
    private static void ejecutarCompraTienda(Ejercito ejercito) {
        int indice = leerEntero("Ingrese el índice de la oferta a comprar (0-4): ");
        if (indice >= 0 && indice < 5)
        {
            ejercito.comprar(indice);
            System.out.println("✅ Intento de compra procesado...");
        } else 
            System.out.println("❌ Índice fuera de rango...");
        
    }

    
    /**
     * Ejecutar refrescar la tienda (ejercito.refrescarTienda()
     * 
     * @param ejercito ejercito.obtenerOro > 2
     */
    private static void ejecutarRefrescoTienda(Ejercito ejercito) {
    	if (ejercito.obtenerOro() > 1)
    	{
    		ejercito.refrescarTienda();
    		System.out.println("✅ Tienda refrescada correctamente.");
    	}
    	else
    		System.out.println("❌ oro insuficiente");
        
    }

    /**
     * Bucle main menu de la opción 2 (2. Tienda)
     * 
     * @param ejercito ejercito del jugador
     * @param tienda tienda de la partida
     */
    private static void menuTienda(Ejercito ejercito) {
        boolean volver = false;
        while (!volver)
        {
            mostrarOfertasTienda(ejercito);
            System.out.println("\nOPCIONES DE TIENDA:");
            System.out.println("1. Comprar Oferta");
            System.out.println("2. Refrescar Tienda (Cuesta $2)");
            System.out.println("3. Volver al menú principal");

            int opcion = leerEntero("Seleccione una opción: ");
            if (opcion == 1) 
                ejecutarCompraTienda(ejercito);
             else if (opcion == 2) 
                ejecutarRefrescoTienda(ejercito);
            else if (opcion == 3)
                volver = true;
             else 
                System.out.println("❌ Opción inválida.");
            
        }
    }

    // -------------------------------------------------------------------------
    // ACCIONES DE BANCO Y TABLERO
    // -------------------------------------------------------------------------
    private static void ejecutarDespliegue(Ejercito ejercito) {
    	imprimirBanco(ejercito);
    	int idxBanco = leerEntero("Índice del Banco (0-8): ");
    	imprimirTablero(ejercito);
        int fila = leerEntero("Fila del Tablero (4-7): ");
        int col = leerEntero("Columna del Tablero (0-7): ");

        ejercito.desplegar(idxBanco, fila, col);
        System.out.println("✅ Operación de despliegue procesada.");
    }

    private static void ejecutarRepliegue(Ejercito ejercito) {
    	imprimirTablero(ejercito);
        int fRep = leerEntero("Fila del Tablero (0-7): ");
        int cRep = leerEntero("Columna del Tablero (0-7): ");

        ejercito.replegar(fRep, cRep);
        System.out.println("✅ Operación de repliegue procesada.");
    }

    private static void ejecutarSubirNivel(Ejercito ejercito) {
        ejercito.subirNivel();
        System.out.println("⭐ ¡Nivel subido! Nuevo nivel: " + ejercito.obtenerNivel());
    }

    private static void menuBancoYTablero(Ejercito ejercito) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE BANCO Y TABLERO ---");
            System.out.println("1. Desplegar del Banco al Tablero");
            System.out.println("2. Replegar del Tablero al Banco");
            System.out.println("3. Subir de Nivel al Jugador");
            System.out.println("4. Volver al menú principal");

            int opcion = leerEntero("Seleccione una opción: ");
            if (opcion == 1)
            {
            	if (ejercito.obtenerCapacidadDelBanco() > 0)
            		ejecutarDespliegue(ejercito);
            	else
                    System.out.println("No hay campeones en el banco");
            } else if (opcion == 2)
            {
            	if (ejercito.obtenerCantidadCampeonesTablero() > 0)
            		ejecutarRepliegue(ejercito);
            	else
                    System.out.println("No hay campeones en el tablero");

            } else if (opcion == 3)
            {
                ejecutarSubirNivel(ejercito);
            } else if (opcion == 4)
            {
                volver = true;
            } else 
                System.out.println("❌ Opción inválida.");
            
        }
    }

    // -------------------------------------------------------------------------
    // ACCIONES DE VENTA
    // -------------------------------------------------------------------------
    private static void ejecutarVentaBanco(Ejercito ejercito) {
    	imprimirBanco(ejercito);
        int idx = leerEntero("Índice del Banco (0-8): ");
        ejercito.venderDelBanco(idx);
        System.out.println("✅ Campeón vendido desde el banco.");
    }

    private static void ejecutarVentaTablero(Ejercito ejercito) {
    	imprimirTablero(ejercito);
        int f = leerEntero("Fila del Tablero: ");
        int c = leerEntero("Columna del Tablero: ");
        ejercito.venderDelTablero(f, c);
        System.out.println("✅ Campeón vendido desde el tablero.");
    }

    private static void menuVender(Ejercito ejercito) {
        boolean volver = false;
        while (!volver)
        {
            System.out.println("\n--- VENDER CAMPEÓN ---");
            System.out.println("1. Vender desde el Banco");
            System.out.println("2. Vender desde el Tablero");
            System.out.println("3. Volver al menú principal");

            int opcion = leerEntero("Seleccione una opción: ");
            if (opcion == 1)
            {
            	if (ejercito.obtenerCantidadCampeonesBanco() > 0)
            		ejecutarVentaBanco(ejercito);
            	else
            		System.out.println("No hay campeones en el banco");
            	
            } else if (opcion == 2)
            {
            	if (ejercito.obtenerCantidadCampeonesTablero() > 0)
            		ejecutarVentaTablero(ejercito);
            	else
            		System.out.println("No hay campeones desplegados en el tablero");
            } else if (opcion == 3)
                volver = true;
            else
                System.out.println("❌ Opción inválida.");
            
        }
    }

    // -------------------------------------------------------------------------
    // ACCIONES DE OBJETOS
    // -------------------------------------------------------------------------
    private static void ejecutarEquiparObjeto(Ejercito ejercito) {
        if (ejercito.obtenerCantidadObjetos() == 0) {
            System.out.println("  No tienes objetos disponibles en el inventario.");
        } else {
            imprimirInventario(ejercito);
            int idxObj = leerEntero("\nSeleccione el índice del objeto a equipar: ");
            imprimirTablero(ejercito);
            int f = leerEntero("Fila del campeón en el Tablero: ");
            int c = leerEntero("Columna del campeón en el Tablero: ");

            ejercito.equiparDesdeInventario(idxObj, f, c);
            Campeon camp = ejercito.obtenerDelTablero(f, c);
            
            System.out.println("Campeon seleccionado: ");
            System.out.println("  Posición (" + f + ", " + c + "): ");
            mostrarCampeon(camp);

            System.out.println("✅ Objeto equipado con éxito.");
        }
    }
    
    /**
     * Pide dos índices del inventario y combina los componentes correspondientes.
     *
     * @param ejercito ejército del jugador.
     * @param combinador combinador con las recetas cargadas.
     */
    private static void ejecutarCombinarObjetos(Ejercito ejercito, Combinador combinador) {
        if (ejercito.obtenerCantidadObjetos() < 2)
            System.out.println("  Necesitás al menos dos objetos en el inventario para combinar.");
        else
        {
        	imprimirInventario(ejercito);

            int indiceA = leerEntero("Índice del primer componente: ");
            int indiceB = leerEntero("Índice del segundo componente: ");
            Objeto resultado;
            try {
                resultado = ejercito.combinarObjetos(indiceA, indiceB, combinador);
                System.out.println("✅ Combinación exitosa: " + resultado.obtenerNombre());
                imprimirInventario(ejercito);
            } catch (Exception e) {
                System.out.println("❌ No se pudo combinar: " + e.getMessage());
            }
        }

    }

    /**
     * Menú para pruebas de objetos
     * @param ejercito ejercito del jugador
     * @param combinador combinador utilizado
     */
    private static void menuObjetos(Ejercito ejercito, Combinador combinador) {
        boolean volver = false;

        while (!volver) {
            System.out.println("\n--- INVENTARIO Y EQUIPAMIENTO DE OBJETOS ---");
            System.out.println("1. Equipar Objeto desde el Inventario");
            System.out.println("2. Combinar dos componentes del Inventario");
            System.out.println("3. Volver al menú principal");

            int opcion = leerEntero("Seleccione una opción: ");

            if (opcion == 1)
                ejecutarEquiparObjeto(ejercito);
            else if (opcion == 2)
                ejecutarCombinarObjetos(ejercito, combinador);
            else if (opcion == 3)
                volver = true;
            else
                System.out.println("❌ Opción inválida.");
        }
    }

    // -------------------------------------------------------------------------
    // PERSISTENCIA
    // -------------------------------------------------------------------------
    
    /**
     * Llama a ejercito.guardar()
     * @param ejercito
     * @param rutaArchivo
     */
    private static void ejecutarGuardado(Ejercito ejercito, String rutaArchivo, Combinador combinador) {
        ejercito.guardar(rutaArchivo, combinador);
        System.out.println("💾 Partida guardada exitosamente en: " + rutaArchivo);
    }

    /**
     * Llama a ejercito.cargar() y prepara todo el ejercito a cargar. Si falla, mantener la partida actual.
     * @param ejercitoActual
     * @param catalogo
     * @param rng
     * @param rutaArchivo
     * @return el ejercito cargado o el ejercito actual si falla al cargar. (Operacion atomica)
     */
    private static Ejercito ejecutarCarga(Ejercito ejercitoActual, Catalogo catalogo, RNG rng, String rutaArchivo, Combinador combinador) {
        Ejercito resultado = ejercitoActual;
        Ejercito cargado = Ejercito.cargar(rutaArchivo, catalogo, rng, combinador);
        if (cargado != null)
        {
            resultado = cargado;
            System.out.println("📂 Partida cargada exitosamente.");
        } else 
            System.out.println("❌ No se pudo restaurar la partida.");
        
        return resultado;
    }

    /**
     * Menu para delegar funciones al usuario (Ejercito.cargar y ejercito.guardar).
     * @param ejercito
     * @param catalogo
     * @param rng
     * @return el ejercito cargado o el mismo desde donde se ejecuto el menu si es que falla alguna operacion.
     */
    private static Ejercito menuPersistencia(Ejercito ejercito, Catalogo catalogo, RNG rng, Combinador combinador) {
    	Ejercito ejercitoResultado = ejercito;
        boolean volver = false;
        String rutaArchivo = "partida_tft.txt";

        while (!volver)
        {
            System.out.println("\n--- PERSISTENCIA DE PARTIDA ---");
            System.out.println("1. Guardar Estado de la Partida");
            System.out.println("2. Cargar Estado de la Partida desde Archivo");
            System.out.println("3. Volver al menú principal");

            int opcion = leerEntero("Seleccione una opción: ");
            if (opcion == 1) 
                ejecutarGuardado(ejercito, rutaArchivo, combinador);
            else if (opcion == 2)
            	ejercitoResultado = ejecutarCarga(ejercitoResultado, catalogo, rng, rutaArchivo, combinador);
            else if (opcion == 3)
                volver = true;
            else
                System.out.println("❌ Opción inválida.");
            
        }
        
        return ejercitoResultado;
    }
    
    // -------------------------------------------------------------------------
    // PRUEBAS ENTREGA 2
    // -------------------------------------------------------------------------
    
    private static void simularCombate(Ejercito ejercito, Catalogo catalogo, RNG rng) {
        if (ejercito.obtenerCantidadCampeonesTablero() > 0)
        {
        	int numeroCombate =  1; //leerEntero("Número de combate enemigo (Enter = 1): ");
            if (numeroCombate < 1)
                numeroCombate = 1;

            Tablero tablero = crearTableroDeCombate(ejercito, numeroCombate, catalogo);
            Combate combate = new Combate(tablero, rng, CICLOS_MAXIMOS_SIMULACION);

            try {
                new ConsolaCombate().ejecutar(combate);
            } finally
            // Evitar fallo y persistencia de danio en campeones.
            {
                reiniciarAliados(tablero, ejercito.obtenerFilasDelTablero() / 2);
            }
        } else
        {
        	System.out.println("❌ No hay campeones aliados desplegados.");
            System.out.println("   Desplegá al menos uno desde «Banco y Tablero» antes de simular.");
        }

        
    }
    
    /**
     * Crear tablero de combate, donde estarán los aliados y también los enemigos.
     * @param ejercito del jugador
     * @param numeroCombate combate inicial
     * @param catalogo catalogo disponible
     * @return tablero compartido
     */
    private static Tablero crearTableroDeCombate(Ejercito ejercito, int numeroCombate, Catalogo catalogo) {
        int filas = ejercito.obtenerFilasDelTablero();
        int columnas = ejercito.obtenerColumnasDelTablero();
        int filaInicioAliados = filas / 2;

        Tablero tablero = new Tablero(filas, columnas);
        Campeon campeon;

        for (int i = filaInicioAliados; i < filas; i++)
        {
            for (int j = 0; j < columnas; j++)
            {
                campeon = ejercito.obtenerDelTablero(i, j);
                if (campeon != null)
                    tablero.colocar(i, j, campeon);
            }
        }

        new FabricaEnemigos().colocarEnemigos(tablero, numeroCombate, catalogo);
        return tablero;
    }
    
    /**
     * Reinicia todos los campeones aliados.
     * 
     * @param tablero tablero compartido / de combate.
     * @param filaInicioAliados fila donde empiezan a estar los campeones aliados.
     */
    private static void reiniciarAliados(Tablero tablero, int filaInicioAliados) {
        Campeon campeon;

        for (int i = filaInicioAliados; i < tablero.obtenerFilas(); i++)
            for (int j = 0; j < tablero.obtenerColumnas(); j++)
            {
                campeon = tablero.obtener(i, j);
                if (campeon != null)
                    campeon.reiniciar();
            }
    }
    
    /**
     * menú desplegable para las pruebas de la entrega 2. (Desplegable desde el menú principal)
     * @param ejercito
     * @param catalogo
     * @param rng
     */
    private static void menuModoPruebas(Ejercito ejercito, Catalogo catalogo, RNG rng) {
        boolean volver = false;

        while (!volver)
        {
            System.out.println("\n--- MODO PRUEBAS E1/E2 ---");
            System.out.println("1. Ver estado general (E1)");
            System.out.println("2. Simular combate (E2)");
            System.out.println("3. Volver al menú principal");

            int opcion = leerEntero("Seleccione una opción: ");
            if (opcion == 1)
                mostrarEstadoGeneral(ejercito);
            else if (opcion == 2)
            {
                try {
                    simularCombate(ejercito, catalogo, rng);
                } catch (Exception e) {
                    System.err.println("⚠️ ERROR EN LA SIMULACIÓN: " + e.getMessage());
                }
            } else if (opcion == 3)
                volver = true;
            else
                System.out.println("❌ Opción inválida.");
        }
    }
    
    // -------------------------------------------------------------------------
	// PARTIDA COMPLETA (OPCIÓN 9)
	// -------------------------------------------------------------------------
	
	/**
	 * Juega una partida completa de 10 combates con preparación entre rondas.
	 * <p>
	 * Reutiliza los menús de estado, tienda, banco, venta y objetos. Si el jugador
	 * vuelve al menú principal antes de terminar, la partida se abandona sin
	 * informar derrota.
	 *
	 * @param ejercito ejercito del jugador.
	 * @param catalogo catalogo de campeones.
	 * @param rng fuente de aleatoriedad.
	 * @param combinador combinador con las recetas cargadas.
	 */
	 private static void menuPartida(Ejercito ejercito, Catalogo catalogo, RNG rng, Combinador combinador) {
		 Partida partida = new Partida(catalogo, ejercito, rng, new FabricaEnemigos());
		 boolean volver = false;
		 String rutaArchivo = "partida_tft.txt";
	
		 while (!volver && !partida.estaTerminada() && partida.obtenerCombateActual() <= COMBATES_TOTALES)
		 {
			 System.out.println("[PREPARACION]");
			 System.out.println("\n--- COMBATE " + partida.obtenerCombateActual() + "/" + COMBATES_TOTALES + " ---");
	 		 System.out.println("Oro: " + ejercito.obtenerOro() + " | Nivel: " + ejercito.obtenerNivel());
	 		 System.out.println("1. Ver estado general");
	 		 System.out.println("2. Tienda");
	 		 System.out.println("3. Banco y Tablero");
	 		 System.out.println("4. Vender");
	 		 System.out.println("5. Inventario y Objetos");
	 		 System.out.println("6. Combatir combate actual");
	 		 System.out.println("7. Guardar partida");
	 		 System.out.println("8. Volver al menú principal");
	
	 		 int opcion = leerEntero("Seleccione una opción: ");
	 		 if (opcion == OPCION_ESTADO_GRAL)
	 			 mostrarEstadoGeneral(ejercito);
	 		 else if (opcion == OPCION_TIENDA)
	 			 menuTienda(ejercito);
	 		 else if (opcion == OPCION_BANCO_TABLERO)
	 			 menuBancoYTablero(ejercito);
	 		 else if (opcion == OPCION_VENDER)
	 			 menuVender(ejercito);
	 		 else if (opcion == OPCION_INVENTARIO)
	 			 menuObjetos(ejercito, combinador);
	 		 else if (opcion == OPCION_COMBATE)
	 			 combatirEnPartida(partida, ejercito);
	 		 else if (opcion == OPCION_GUARDAR_PARTIDA)
	 			 ejecutarGuardado(ejercito, rutaArchivo, combinador);
	 		 else if (opcion == OPCION_SALIR)
	 			 volver = true;
	 		 else
	 			 System.out.println("Opción inválida.");
	 		}
	
		 if (partida.estaTerminada())
		 		informarFinDePartida(partida);
	 }
	
	/**
	 * Ejecuta el combate actual si hay al menos un campeón desplegado.
	 *
	 * @param partida partida en curso.
	 * @param ejercito ejercito del jugador.
	 */
	 private static void combatirEnPartida(Partida partida, Ejercito ejercito) {
		 if (ejercito.obtenerCantidadCampeonesTablero() == 0)
			 System.out.println("No hay campeones desplegados. Desplegá al menos uno antes de combatir.");
		 else
		 {
			 try {
			 		Resultado resultado = partida.ejecutarCombateActual();
			 		imprimirResultadoCombate(resultado);
			 	} catch (Exception e) {
			 		System.err.println("ERROR EN EL COMBATE: " + e.getMessage());
			 	}
			 }
		 }
	 	
	
	 /**
	  * Informa el resultado de un combate.
	  *
	  * @param resultado resultado devuelto por la partida.
	  */
	 private static void imprimirResultadoCombate(Resultado resultado) {
	 	if (resultado == Resultado.GANAN_ALIADOS)
	 		System.out.println("Resultado: victoria de los aliados.");
	 	else if (resultado == Resultado.GANAN_ENEMIGOS)
	 		System.out.println("Resultado: victoria de los enemigos.");
	 	else if (resultado == Resultado.EMPATE)
	 		System.out.println("Resultado: empate (se agotaron los ciclos).");
	 	else
	 		System.out.println("El combate quedó en curso.");
	 }
	
	 /**
	  * Informa victoria o derrota al terminar la partida.
	  *
	  * @param partida partida finalizada.
	  */
	 private static void informarFinDePartida(Partida partida) {
	 	if (partida.fueGanada())
	 		System.out.println("PARTIDA GANADA: se completaron los " + COMBATES_TOTALES + " combates.");
	 	else
	 		System.out.println("PARTIDA PERDIDA en el combate " + partida.obtenerCombateActual() + ".");
	 }    
    

    // -------------------------------------------------------------------------
    // DESPACHO DEL MENÚ PRINCIPAL
    // -------------------------------------------------------------------------
    /**
     * Procesamiento de lo que el usuario envie producto de su eleccion del menu principal.
     * 
     * @param opcion
     * @param ejercito
     * @param catalogo
     * @param rng
     * @param combinador
     * @return
     */
    private static Ejercito procesarOpcionPrincipal(int opcion, Ejercito ejercito, Catalogo catalogo, RNG rng, Combinador combinador) {
        Ejercito ejercitoActualizado = ejercito;
        try {
            if (opcion == OPCION_ESTADO_GRAL)
                mostrarEstadoGeneral(ejercito);
            else if (opcion == OPCION_TIENDA)
                menuTienda(ejercito);
            else if (opcion == OPCION_BANCO_TABLERO)
                menuBancoYTablero(ejercito);
            else if (opcion == OPCION_VENDER)
                menuVender(ejercito);
            else if (opcion == OPCION_INVENTARIO)
                menuObjetos(ejercito, combinador);
            else if (opcion == OPCION_PERSISTENCIA)
                ejercitoActualizado = menuPersistencia(ejercito, catalogo, rng, combinador);
            else if (opcion == OPCION_MODO_PRUEBAS)
                menuModoPruebas(ejercito, catalogo, rng);
            else if (opcion == OPCION_JUGAR_PARTIDA)
            	menuPartida(ejercito, catalogo, rng, combinador);
            else
                System.out.println("❌ Opción inválida.");
        } catch (Exception e) {
            System.err.println("⚠️ ERROR EN OPERACIÓN: " + e.getMessage());
        }
        return ejercitoActualizado;
    }
    
}
