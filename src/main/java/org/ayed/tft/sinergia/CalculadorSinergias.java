package org.ayed.tft.sinergia;

import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.conjunto.ConjuntoOrdenado;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.campeon.Campeon;

public class CalculadorSinergias {
    private static final int CAPACIDAD_APORTANTES = 10; 
    
    /**
     * Filtra aquellas sinergías que superen el umbral y NO aplica bonificaciones.
     * A partir del diccionario {Rasgo, ConjuntoAportantes} si el conjunto >= umbral activo una SinergiaActiva (correspondiente a ese rasgo).
     * 
     * @param aportantes Diccionario clave: Rasgo valor: {conjunto nombres aportantes}
     * @return ConjuntoOrdenado de sinergias activas.
     */
    private static ConjuntoOrdenado<SinergiaActiva> filtrarSinergiasActivas(Diccionario<Rasgo, Conjunto<String>> aportantes) {
    	
    	ConjuntoOrdenado<SinergiaActiva> sinergiasActivas = new ConjuntoOrdenado<>(new ComparadorSinergia());
    	Rasgo[] rasgos = Rasgo.values();
    	Conjunto<String> nombres;
    	
    	for (int i = 0; i < rasgos.length; i++)
    	{
    		nombres = aportantes.obtenerValor(rasgos[i]);
            if (nombres != null && nombres.tamanio() >= rasgos[i].obtenerUmbral())
            	sinergiasActivas.agregar(new SinergiaActiva(rasgos[i], nombres.tamanio()));
    	}
         
        return sinergiasActivas;
    }
    
    /**
     *  Agrupa por rasgo los nombres únicos de campeones aportantes.
     * 
     *  Conjunto<String> es el conjunto de nombres de campeones que aportan a un rasgo.
     *  Si supera rasgo.obtenerUmbral() activa sinergia correspondiente
     *  
     * @param bando
     * @return ConjuntoOrdenado conjunto de sinergias activas ordenadas por
     * 			cantidad de campeones aportantes a esa sinergia (mismo rasgo)
     * 			ConjuntoOrdenado.vacio() si no hay sinergias Activas en ese fin de preparacion.
     */
    public static Diccionario<Rasgo, Conjunto<String>> cantidadAportantes(VectorDinamico<Campeon> bando) {
        if (bando == null)
            throw new IllegalArgumentException("ERROR: Bando a calcular sinergias nulo");

        Diccionario<Rasgo, Conjunto<String>> aportantes = new Diccionario<>(Rasgo.values().length);
        Campeon campeon = null;
        Rasgo rasgo = null;
        Conjunto<String> nombres = null;
        
        for (int i = 0; i < bando.tamanio(); i++)
        {
            campeon = bando.obtener(i);
            rasgo = campeon.obtenerRasgo();

            nombres = aportantes.obtenerValor(rasgo);
            if (nombres == null) // (primera vez)
            {
                nombres = new Conjunto<>(CAPACIDAD_APORTANTES);
                aportantes.agregar(rasgo, nombres);
            }
            nombres.agregar(campeon.obtenerNombre());
        }

        return aportantes;
    }

    /**
     * Devuelve solo las sinergias activas, no muta campeones.
     * @param aportantes Diccionario clave: Rasgo valor: {conjunto nombres aportantes}
     * @return ConjuntoOrdenado de sinergias activas.
     */
    public static ConjuntoOrdenado<SinergiaActiva> SinergiasActivas(VectorDinamico<Campeon> bando) {
        return filtrarSinergiasActivas(cantidadAportantes(bando));
    }
   
    
    /**
     * Arma el conjunto ordenado con todos los rasgos y sus aportantes, incluso con 0 aportantes.
     * Reaprovecha SinergiaActiva (La clase) que funciona como un registro de Rasgo - cantidadAportantes
     * para ir agregando una a una al ABB (todas) y que se vaya ordenando sola por la capacidad
     * de su invariante.
     * @param aportantes
     * @return ConjuntoOrdenado<Sinergia> todas las sinergias con 0 aportantes o el tamanio del Conjunto<String> de nombres que aportan a ese Rasgo.
     */
    public static ConjuntoOrdenado<SinergiaActiva> obtenerTotalSinergias(Diccionario<Rasgo, Conjunto<String>> aportantes) {
        if (aportantes == null)
            throw new IllegalArgumentException("ERROR: Diccionario de aportantes nulo");

        ConjuntoOrdenado<SinergiaActiva> todas = new ConjuntoOrdenado<>(new ComparadorSinergia());
        Conjunto<String> nombres;
        int cantidad;
        Rasgo[] rasgos = Rasgo.values();

        // Suma TODAS las sinergias y reutiliza SinergiasActivas con cantidades 0 - 10
        for (int i = 0; i < rasgos.length; i++)
        {
            nombres = aportantes.obtenerValor(rasgos[i]);
            cantidad = (nombres == null) ? 0 : nombres.tamanio();
            todas.agregar(new SinergiaActiva(rasgos[i], cantidad));
        }

        return todas;
    }

    /**
     * Aplicar las bonificaciones de las sinergiasActivas a todo el bando,
     * recalcula la vida al máximo (En caso de que el rasgo modifique vida),
     * no es idempotente.
     * 
     * <p>
     * 	APLICAR UNA SOLA VEZ POR BANDO (o se multiplican x la cantidad de veces aplicada).
     * 	Por cada sinergía activa y por cada campeon del bando, le suma la bonificacion correspondiente
     * 	de la sinergiaActiva a todo el bando que aporte a un rasgo. (Solo los desplegados).
     * @param bando VectorDinamico de campeones.
     * @return ConjuntoOrdenado de sinergias ACtivas.
     */
    public static ConjuntoOrdenado<SinergiaActiva> aplicar(Diccionario<Rasgo, Conjunto<String>> aportantes, VectorDinamico<Campeon> bando) {
    	ConjuntoOrdenado<SinergiaActiva> sinergiasActivas = filtrarSinergiasActivas(aportantes);

        Lista<SinergiaActiva> lista = sinergiasActivas.elementos();
        SinergiaActiva sinergia = null;
        Rasgo rasgo = null;
        Campeon campeon = null;

        for (int i = 0; i < lista.tamanio(); i++)
        {
            sinergia = lista.dato(i);
            rasgo = sinergia.obtenerRasgo();
            for (int j = 0; j < bando.tamanio(); j++)
            {
                campeon = bando.obtener(j);
                campeon.agregarBonificacionSinergia(rasgo.obtenerEstadistica(), rasgo.obtenerBonificacion());
            }
        }

        for (int j = 0; j < bando.tamanio(); j++)
            bando.obtener(j).recalcularVidaAlMaximo();

        return sinergiasActivas;
    }
    
    public static ConjuntoOrdenado<SinergiaActiva> aplicar(VectorDinamico<Campeon> bando) {
        return aplicar(cantidadAportantes(bando), bando);
    }
}
