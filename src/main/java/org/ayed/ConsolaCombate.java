package org.ayed;

import org.ayed.tda.lista.Lista;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;
import org.ayed.tft.combate.EventoCombate;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.sinergia.Rasgo;
import org.ayed.tft.sinergia.SinergiaActiva;
import org.ayed.tft.tablero.Tablero;

/**
 * Clase ejecutadora del motor de combate sin hilos. Dibujar e imprimir los ciclos y eventos
 * de cada ciclo por consola (apartado visual) y mostrar el resultado final.
 */
public class ConsolaCombate {
    public static final int CICLO_MS_POR_DEFECTO = 250;
    private static final int LARGO_NOMBRE = 3;

    private final int duracionCicloMs;

    /**
     * Constructor de consola comabte sin indicar duración de ciclo.
     */
    public ConsolaCombate() {
    	this(CICLO_MS_POR_DEFECTO);
    }
    
    /**
     * Constructor de consolaCombate indicando la duración de un ciclo.
     * @param duracionCicloMs la duración indicada de un ciclo.
     */
    public ConsolaCombate(int duracionCicloMs) {
    	this.duracionCicloMs = duracionCicloMs;
    }
    
    /**
     * Motor del combate.
     * Ejecuta el loop del combate en un motor sincrónico sin hilos adicionales.
     * Por cada ciclo imprime el tablero y los eventos de ese ciclo. 
     *
     * 
     * @param combate
     * @return resultado resultado del combate.
     */
    public Resultado ejecutar(Combate combate) {
        if (combate == null) 
            throw new IllegalArgumentException("ERROR: El combate es nulo");
        
        Resultado resultado = combate.obtenerResultado();

        // Motor asincronico sin hilos
        if (resultado == Resultado.EN_CURSO)
        {
        	imprimirSinergias(combate);
            while (resultado == Resultado.EN_CURSO && !Thread.currentThread().isInterrupted())
            {
                combate.avanzar();
                
                resultado = combate.obtenerResultado();
                
                imprimirCiclo(combate, resultado != Resultado.EN_CURSO);
                esperarCiclo();
            }
        } else {
            dibujarTablero(combate.obtenerTablero());
            System.out.println("El combate no fue iniciado por falta de requisitos para realizarlo.");
        }

        imprimirResultado(combate);
        return resultado;
    }
    
    
    /**
     * Duerme el hilo del motor (loop) con la funcion Thread.sleep().
     * No crea ningun hilo nuevo.
     */
    public void esperarCiclo() {
        if (this.duracionCicloMs > 0)
        	try {
                Thread.sleep(this.duracionCicloMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

    }

    /**
     * Formato para final de la partida.
     * @param combate combate utilizado.
     */
    private void imprimirResultado(Combate combate) {
        Resultado resultado = combate.obtenerResultado();

        System.out.println();
        System.out.println("============================================================");

        if (resultado == Resultado.GANAN_ALIADOS)
            System.out.println(" RESULTADO: ¡Ganaron los aliados!");
        else if (resultado == Resultado.GANAN_ENEMIGOS)
            System.out.println(" RESULTADO: Ganaron los enemigos.");
        else if (resultado == Resultado.EMPATE)
            System.out.println(" RESULTADO: Empate. Se agotaron los ciclos.");
        else
            System.out.println(" RESULTADO: El combate sigue en curso.");
        

        System.out.println(" Ciclos utilizados: " + combate.obtenerCicloActual());
        System.out.println("============================================================");
    }
    
    /**
     * imprime un ciclo con formato
     * @param combate
     * @param esFinal
     */
    private void imprimirCiclo(Combate combate, boolean esFinal) {
        System.out.println();
        System.out.println("============================================================");

        if (esFinal) 
            System.out.println(" TABLERO FINAL - CICLO " + combate.obtenerCicloActual());
        else 
            System.out.println(" CICLO " + combate.obtenerCicloActual());

        System.out.println("============================================================");

        dibujarTablero(combate.obtenerTablero());
        imprimirEventos(combate.obtenerEventos());
    }
    
    /**
     * Imprime, si los hubo, los eventos de cada ciclo.
     *
     *	Formato:
     *
     * @param eventos eventos de ese ciclo. Si esta vacío imprime que no hubo eventos en ese ciclo.
     */
    private void imprimirEventos(VectorDinamico<EventoCombate> eventos) {
        System.out.println("Eventos del ciclo:");
        
        if (eventos != null && !eventos.vacio())
        {
        	EventoCombate evento;
        	Campeon atacante;
        	Campeon objetivo;
        	String equipoAtacante;
        	String equipoObjetivo;
        	
        	
        	for (int i = 0; i < eventos.tamanio(); i++)
        	{
                evento = eventos.obtener(i);
                if (evento.esMovimiento())
                {
                	atacante = evento.obtenerAtacante().obtenerCampeon();
                	if (evento.atacanteEsAliado())
                	{
                		equipoAtacante = "[ALIADO]";
                		equipoObjetivo = "[ENEMIGO]";
                	}
                    else
                    {
                    	equipoAtacante = "[ENEMIGO]";
                    	equipoObjetivo = "[ALIADO]";
                    }
	
                	
                	System.out.println("[MOVIMIENTO]: " +
        					atacante.obtenerNombre() + " (" + atacante.obtenerEstrellas() + ") "
                			+ " " + equipoAtacante + " " +
        					"Se traslada desde la posicion" + evento.obtenerPosicionOrigen().toString() + 
        					" hasta la posicion: " + evento.obtenerPosicionDestino().toString() +
        					" para atacar a " + evento.obtenerObjetivo().obtenerCampeon().obtenerNombre() + 
        					" " + equipoObjetivo);
                }
                else
                {
                	 atacante = evento.obtenerAtacante().obtenerCampeon();
                     objetivo = evento.obtenerObjetivo().obtenerCampeon();
                     
                     if (evento.atacanteEsAliado())
                     {
                     	equipoAtacante = "[ALIADO]";
                     	equipoObjetivo = "[ENEMIGO]";
                     }
                     else
                     {
                     	equipoAtacante = "[ENEMIGO]";
                     	equipoObjetivo = "[ALIADO]";
                     }
                     System.out.print("[ATAQUE]:");
                     System.out.print("  " + equipoAtacante + " " +
                             abreviarNombre(atacante.obtenerNombre()) + "★" + atacante.obtenerEstrellas() +
                             " -> " + equipoObjetivo + " " +
                             abreviarNombre(objetivo.obtenerNombre()) + "★" + objetivo.obtenerEstrellas() +
                             ": " + evento.obtenerDanio() + " de daño");
                     if (evento.lanzoHabilidad())
                    	 System.out.print(" [HABILIDAD LANZADA +100 daño]");
                     
                     if (evento.objetivoMurio()) 
                         System.out.print(" [DERROTADO]");
                     

                     System.out.println();
                }
               
            }
        } else
        	System.out.println("Sin eventos en este ciclo");

    }
    

    
    /**
     * FORMATO: Imprimir el tablero por consola.
     * @param tablero
     */
    private void dibujarTablero(Tablero tablero) {
        int filas = tablero.obtenerFilas();
        int columnas = tablero.obtenerColumnas();
        Campeon campeon = null;
        
        imprimirEncabezadoColumnas(columnas);
        System.out.println();
        imprimirBorde(columnas);

        for (int i = 0; i < filas; i++)
        {
            System.out.printf("%2d ", i);

            for (int j = 0; j < columnas; j++)
            {
                campeon = tablero.obtener(i, j);
                System.out.print(formatearCelda(campeon));
            }

            System.out.println("|");

            if (i == (filas / 2) - 1)
            	imprimirBorde(columnas);

        }
        imprimirBorde(columnas);
    }
    
    /**
     * Formatear una celda del tablero con un ancho fijo.
     * Ejemplo:
     * 		| GAR★1   650 |
     * 
     * 	Acepta null para cuando no haya campeones imprime la celda vacía:
     * 	"|             "
     * 	
     * @param campeon campeon a mostrar
     * @return
     */
    private String formatearCelda(Campeon campeon) {
        String formateado = "|              "; // 14 espacios
        String nombreAbreviado = null;
        int estrellas, vida;
        
    	if (campeon != null)
    	{
    		nombreAbreviado = abreviarNombre(campeon.obtenerNombre());
            estrellas = campeon.obtenerEstrellas();
            vida = campeon.obtenerVidaActual();
            formateado = String.format("| %-3s★%d %4d♥  ", nombreAbreviado, estrellas, vida);
        }

        return formateado;
    }
    
    /**
     * Reducir el nombre para imprimir en en tablero.
     * 
     * @param nombre nombre del campeon en el tablero.
     * @return el nombre acotado a 3 caracteres.
     */
    private String abreviarNombre(String nombre) {
        String abreviado = nombre;

        if (nombre.length() > LARGO_NOMBRE) 
            abreviado = nombre.substring(0, LARGO_NOMBRE);
        
        return abreviado.toUpperCase();
    }
    
    /**
     * Formato para los numeros de las columnas.
     * @param columnas columnas del tablero
     */
    private void imprimirEncabezadoColumnas(int columnas) {
    	System.out.print("   ");
    	for (int i = 0; i < columnas; i++)
    		System.out.print("|      " + i + "       ");
    }
    
    /**
     * Formato para linea separadora.
     * @param columnas columnas del tablero
     */
    private void imprimirBorde(int columnas) {
    	System.out.print("---");
    	for (int i = 0; i < columnas; i++)
    		System.out.print("+--------------");
    	System.out.println();
    }
    
    /**
     * Imprimir por pantalla Seccion sinergias activas
     * @param combate
     */
    private void imprimirSinergias(Combate combate) {
        System.out.println("============================================================");
        System.out.println(" SINERGIAS ACTIVAS");
        System.out.println("============================================================");
        imprimirBando("ALIADOS", combate.obtenerSinergiasAliadas());
        imprimirBando("ENEMIGOS", combate.obtenerSinergiasEnemigas());

        System.out.println("============================================================");
        System.out.println(" TODAS LAS SINERGIAS");
        System.out.println("============================================================");
        imprimirBandoTodas("ALIADOS", combate.obtenerTodasLasSinergiasAliadas());
        imprimirBandoTodas("ENEMIGOS", combate.obtenerTodasLasSinergiasEnemigas());
    }
    
    /**
     * 
     * @param bando
     * @param sinergias
     */
    private void imprimirBandoTodas(String bando, Lista<SinergiaActiva> sinergias) {
        System.out.println(bando + ":");

        if (sinergias == null || sinergias.vacio()) {
            System.out.println("  (sin datos)");
        } else {
            SinergiaActiva sinergia;
            Rasgo rasgo;
            for (int i = 0; i < sinergias.tamanio(); i++) {
                sinergia = sinergias.dato(i);
                rasgo = sinergia.obtenerRasgo();
                System.out.println("  " + rasgo + " "
                        + sinergia.obtenerCantidadAportantes()
                        + "/" + rasgo.obtenerUmbral());
            }
        }
    }
    
    /**
     * Formato para imprimir cada bando con sus sinergiasActivas, cantidad aportantes,
     * bonificacion y a que estadistica afecta.
     * @param bando bando a imprimir
     * @param sinergias sinergiasActivas en ese momento de la partida
     * 			(justo antes del combate y despues de la preparacion).
     */
    private void imprimirBando(String bando, Lista<SinergiaActiva> sinergias) {
        System.out.println(bando + ":");
        
        if (sinergias == null || sinergias.vacio()) 
            System.out.println("  (sin sinergias activas)");
        else
        {
        	SinergiaActiva sinergia = null;
        	Rasgo rasgo = null;
        	for (int i = 0; i < sinergias.tamanio(); i++)
        	{
        		sinergia = sinergias.dato(i);
                rasgo = sinergia.obtenerRasgo();
                
                System.out.println("  " + rasgo +
                    " (" + sinergia.obtenerCantidadAportantes() + "): +" +
                    rasgo.obtenerBonificacion() + " " + rasgo.obtenerEstadistica());
            }
        }

    }


}
