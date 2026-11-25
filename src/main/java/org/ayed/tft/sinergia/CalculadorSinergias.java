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
     * A partir del diccionario {Rasgo, ConjuntoAportantes} si el conjunto >= umbral activo una SinergiaActiva (correspondiente a ese rasgo)
     * 
     * Activar sinergia: crear la clase SinergiaActiva y aplicar la bonificacion en cada campeon aportante.
     * @param nombres nombres de los campeones aportantes
     * @param aportantes Diccionario clave: Rasgo valor: {conjunto nombres aportantes}
     * @return ConjuntoOrdenado de sinergias activas.
     */
    private static ConjuntoOrdenado<SinergiaActiva> agregarSinergiasActivas(Conjunto<String> nombres,
    		Diccionario<Rasgo, Conjunto<String>> aportantes) {
    	
    	ConjuntoOrdenado<SinergiaActiva> sinergiasActivas = new ConjuntoOrdenado<>(new ComparadorSinergia());
    	Rasgo[] rasgos = Rasgo.values();
    	for (int i = 0; i < rasgos.length; i++)
    	{
    		nombres = aportantes.obtenerValor(rasgos[i]);
            if (nombres != null && nombres.tamanio() >= rasgos[i].obtenerUmbral())
            	sinergiasActivas.agregar(new SinergiaActiva(rasgos[i], nombres.tamanio()));
    	}
         
        return sinergiasActivas;
    }

    /**
     * Arma las sinergias activas de un bando (aliado o enemigo).
     * 
     *  Conjunto<String> es el conjunto de nombres de campeones que aportan a un rasgo. Si supera rasgo.obtenerUmbral() activa sinergia correspondiente
     * @param bando
     * @return ConjuntoOrdenado conjunto de sinergias activas ordenadas por
     * 			cantidad de campeones aportantes a esa sinergia (mismo rasgo)
     * 			null si no hay sinergias Activas en ese fin de preparacion.
     */
    public static ConjuntoOrdenado<SinergiaActiva> calcular(VectorDinamico<Campeon> bando) {
        if (bando == null)
            throw new IllegalArgumentException("ERROR: Bando a cargar sinergias nulo");

        Diccionario<Rasgo, Conjunto<String>> aportantes = new Diccionario<>(Rasgo.values().length);
        Campeon campeon = null;
        Rasgo rasgo = null;
        Conjunto<String> nombres = null;
        ConjuntoOrdenado<SinergiaActiva> sinergiasActivas = null;
        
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
        
        if (nombres != null)
        // 	Ordenar las sinergias Activas (y crearlas)
        	sinergiasActivas = agregarSinergiasActivas(nombres, aportantes);
        
        return sinergiasActivas;
    }

    /**
     * Aplicar las bonificaciones de las sinergiasActivas a los correspondientes de cada bando.
     * 
     * <p>
     * 	APLICAR UNA SOLA VEZ POR BANDO (o se multiplican x la cantidad de veces aplicada).
     * 	Por cada sinergía activa y por cada campeon del bando, le suma la bonificacion correspondiente
     * 	de la sinergiaActiva (si corresponde).
     * @param bando
     * @return
     */
    public static ConjuntoOrdenado<SinergiaActiva> aplicar(VectorDinamico<Campeon> bando) {

        ConjuntoOrdenado<SinergiaActiva> sinergiasActivas = calcular(bando);
        Lista<SinergiaActiva> lista = sinergiasActivas.elementos();
        SinergiaActiva sinergia = null;
        Rasgo rasgo = null;
        Campeon campeon;
        
        for (int i = 0; i < lista.tamanio(); i++)
        {
            sinergia = lista.dato(i);
            rasgo = sinergia.obtenerRasgo();

            for (int j = 0; j < bando.tamanio(); j++)
            {
                campeon = bando.obtener(j);

                if (campeon.obtenerRasgo() == rasgo)
                {
                    campeon.agregarBonificacionSinergia(rasgo.obtenerEstadistica(), rasgo.obtenerBonificacion());
                    campeon.recalcularVidaAlMaximo();
                }
            }
        }

        return sinergiasActivas;
    }
}
