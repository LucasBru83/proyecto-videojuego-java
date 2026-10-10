package org.ayed;

import java.util.Scanner;

import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.*;
import org.ayed.tft.ejercito.*;
import org.ayed.tft.objeto.*;
import org.ayed.tft.rng.*;
import org.ayed.tft.tablero.*;
import org.ayed.tft.tienda.*;

public class Main {
	private static final Scanner SCANNER = new Scanner(System.in);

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
        System.out.println("     INICIALIZANDO SIMULADOR TFT - ENTREGA 1       ");
        System.out.println("====================================================\n");

        Catalogo catalogo = inicializarCatalogo();
        RNG rng = new RNGConSemilla(12345L);
        // RNGconSemilla(System.currentTimeMillis()) semilla dinamica (hora actual del sistema en milisegundos)
        Tienda tienda = new Tienda(catalogo, rng);
        Banco banco = new Banco(9);
        Tablero tablero = new Tablero(8, 8);
        Ejercito ejercito = new Ejercito(tienda, banco, tablero);

        prepararEjercitoInicial(ejercito);

        boolean salir = false;
        while (!salir) {
            mostrarMenuPrincipal();
            int opcion = leerEntero("Seleccione una opción: ");
            if (opcion == 7)
            	salir = true;
            else
            	ejercito = procesarOpcionPrincipal(opcion, ejercito, tienda, catalogo, rng);
        }

        System.out.println("\n¡Gracias por jugar! Finalizando simulación...");
    }

    // -------------------------------------------------------------------------
    // MÉTODOS DE LECTURA E INICIALIZACIÓN
    // -------------------------------------------------------------------------
    private static int leerEntero(String mensaje) {
        int numero = -1;
        System.out.print(mensaje);
        String entrada = SCANNER.nextLine().trim();
        try {
            numero = Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            numero = -1;
        }
        return numero;
    }

    private static Catalogo inicializarCatalogo() {
        Catalogo catalogo = new Catalogo();

        catalogo.agregar(new Campeon("Garen", Rareza.COMUN, new Estadisticas(650, 60, 1, 1, 80, 10)));
        catalogo.agregar(new Campeon("Nidalee", Rareza.COMUN, new Estadisticas(500, 50, 3, 1, 60, 10)));
        catalogo.agregar(new Campeon("Ahri", Rareza.POCO_COMUN, new Estadisticas(550, 45, 4, 1, 100, 15)));
        catalogo.agregar(new Campeon("Blitzcrank", Rareza.POCO_COMUN, new Estadisticas(800, 55, 1, 1, 120, 20)));
        catalogo.agregar(new Campeon("Veigar", Rareza.RARA, new Estadisticas(500, 40, 4, 1, 75, 10)));
        catalogo.agregar(new Campeon("Draven", Rareza.EPICA, new Estadisticas(700, 85, 3, 1, 50, 10)));
        catalogo.agregar(new Campeon("Yasuo", Rareza.LEGENDARIA, new Estadisticas(950, 90, 1, 1, 40, 10)));

        return catalogo;
    }

    private static void prepararEjercitoInicial(Ejercito ejercito) {
        ejercito.agregarOro(25);
        ejercito.agregarObjeto(new Componente("Espadón", Estadistica.DANIO, 15));
        ejercito.agregarObjeto(new Componente("Cinturón de Gigante", Estadistica.VIDA, 150));
        ejercito.agregarObjeto(new Componente("Vara Innecesariamente Larga", Estadistica.DANIO, 20));
    }

    // -------------------------------------------------------------------------
    // MÉTODOS DE IMPRESIÓN (RESPONSABILIDAD ÚNICA)
    // -------------------------------------------------------------------------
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
        System.out.println("7. Salir");
    }
    
    private static void mostrarCampeon(Campeon camp) {
        System.out.println("Nombre: " + camp.obtenerNombre() + 
                " | ★" + camp.obtenerEstrellas() + 
                " | Vida: " + camp.obtenerVidaActual() + 
                " | Daño: " + camp.obtenerEstadistica(Estadistica.DANIO) +
                " | Rango: " + camp.obtenerEstadistica(Estadistica.RANGO) + 
                " | Cadencia: " + camp.obtenerEstadistica(Estadistica.CADENCIA) +
                " | Mana por ataque: " + camp.obtenerEstadistica(Estadistica.MANA_POR_ATAQUE));
        
        System.out.print("Objetos: ");
        if (camp.obtenerCantidadObjetos() > 0)
        	for (int i = 0; i < camp.obtenerCantidadObjetos(); i++)
        		System.out.print("Slot " + i + ": " + camp.obtenerObjeto(i).obtenerNombre() + "| ");
        else
        	System.out.println("Sin objetos colocados");
     	
    }

    private static void imprimirEstadoJugador(Ejercito ejercito) {
        System.out.println("\n--- ESTADO GENERAL DEL EJÉRCITO ---");
        System.out.println("💰 Oro actual: " + ejercito.obtenerOro());
        System.out.println("⭐ Nivel actual: " + ejercito.obtenerNivel() + " (Límite de despliegue: " + ejercito.obtenerNivel() + " campeones)");
    }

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

    private static void imprimirTablero(Ejercito ejercito) {
        System.out.println("\n⚔️ TABLERO (Grilla 8x8 - Mitad del Jugador: Filas 4 a 7):");
        int desplegados = 0;
        for (int f = 0; f < ejercito.obtenerFilasDelTablero(); f++) {
            for (int c = 0; c < ejercito.obtenerColumnasDelTablero(); c++) {
                Campeon camp = ejercito.obtenerDelTablero(f, c);
                if (camp != null) {
                    desplegados++;
                    System.out.println("  Posición (" + f + ", " + c + "): ");
                    mostrarCampeon(camp);
                }
            }
        }
        if (desplegados == 0) {
            System.out.println("  [Sin campeones desplegados]");
        }
    }

    private static void imprimirInventario(Ejercito ejercito) {
        System.out.println("\n🎒 INVENTARIO DE OBJETOS (" + ejercito.obtenerCantidadObjetos() + " objetos):");
        for (int i = 0; i < ejercito.obtenerCantidadObjetos(); i++) {
            Objeto obj = ejercito.obtenerObjeto(i);
            System.out.println("  Slot " + i + ": " + obj.obtenerNombre());
        }
    }

    private static void mostrarEstadoGeneral(Ejercito ejercito) {
        imprimirEstadoJugador(ejercito);
        imprimirBanco(ejercito);
        imprimirTablero(ejercito);
        imprimirInventario(ejercito);
    }

    private static void mostrarOfertasTienda(Ejercito ejercito, Tienda tienda) {
        System.out.println("\n--- TIENDA DE CAMPEONES ---");
        System.out.println("💰 Oro disponible: " + ejercito.obtenerOro());
        System.out.println("\nOFERTAS ACTUALES:");

        for (int i = 0; i < tienda.obtenerCantidadOfertas(); i++) {
            Campeon oferta = tienda.obtenerOferta(i);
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
    private static void ejecutarCompraTienda(Ejercito ejercito) {
        int indice = leerEntero("Ingrese el índice de la oferta a comprar (0-4): ");
        if (indice >= 0 && indice < 5)
        {
            ejercito.comprar(indice);
            System.out.println("✅ Intento de compra procesado.");
        } else 
            System.out.println("❌ Índice fuera de rango.");
        
    }

    private static void ejecutarRefrescoTienda(Ejercito ejercito) {
        ejercito.refrescarTienda();
        System.out.println("✅ Tienda refrescada correctamente.");
    }

    private static void menuTienda(Ejercito ejercito, Tienda tienda) {
        boolean volver = false;
        while (!volver)
        {
            mostrarOfertasTienda(ejercito, tienda);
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

    private static void menuObjetos(Ejercito ejercito) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- INVENTARIO Y EQUIPAMIENTO DE OBJETOS ---");
            System.out.println("1. Equipar Objeto desde el Inventario");
            System.out.println("2. Volver al menú principal");

            int opcion = leerEntero("Seleccione una opción: ");
            if (opcion == 1)
                ejecutarEquiparObjeto(ejercito);
            else if (opcion == 2) {
                volver = true;
            } else {
                System.out.println("❌ Opción inválida.");
            }
        }
    }

    // -------------------------------------------------------------------------
    // PERSISTENCIA
    // -------------------------------------------------------------------------
    private static void ejecutarGuardado(Ejercito ejercito, String rutaArchivo) {
        ejercito.guardar(rutaArchivo);
        System.out.println("💾 Partida guardada exitosamente en: " + rutaArchivo);
    }

    private static Ejercito ejecutarCarga(Ejercito ejercitoActual, Catalogo catalogo, RNG rng, String rutaArchivo) {
        Ejercito resultado = ejercitoActual;
        Ejercito cargado = Ejercito.cargar(rutaArchivo, catalogo, rng);
        if (cargado != null)
        {
            resultado = cargado;
            System.out.println("📂 Partida cargada exitosamente.");
        } else 
            System.out.println("❌ No se pudo restaurar la partida.");
        
        return resultado;
    }

    private static Ejercito menuPersistencia(Ejercito ejercito, Catalogo catalogo, RNG rng) {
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
                ejecutarGuardado(ejercito, rutaArchivo);
            else if (opcion == 2)
            	ejercitoResultado = ejecutarCarga(ejercitoResultado, catalogo, rng, rutaArchivo);
            else if (opcion == 3)
                volver = true;
            else
                System.out.println("❌ Opción inválida.");
            
        }
        
        return ejercitoResultado;
    }

    // -------------------------------------------------------------------------
    // DESPACHO DEL MENÚ PRINCIPAL
    // -------------------------------------------------------------------------
    private static Ejercito procesarOpcionPrincipal(int opcion, Ejercito ejercito, Tienda tienda, Catalogo catalogo, RNG rng) {
    	Ejercito ejercitoActualizado = ejercito;
        try {
            if (opcion == 1)
                mostrarEstadoGeneral(ejercito);
            else if (opcion == 2)
                menuTienda(ejercito, tienda);
            else if (opcion == 3)
                menuBancoYTablero(ejercito);
            else if (opcion == 4)
                menuVender(ejercito);
            else if (opcion == 5) 
                menuObjetos(ejercito);
            else if (opcion == 6) 
                ejercitoActualizado = menuPersistencia(ejercito, catalogo, rng);
            else {
                System.out.println("❌ Opción inválida.");
            }
        } catch (Exception e) {
            System.err.println("⚠️ ERROR EN OPERACIÓN: " + e.getMessage());
        }
        return ejercitoActualizado;
    }
    
}
