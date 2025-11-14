package ar.uba.fi.tesis.lib.model.tracker;

import java.util.ArrayList;
import java.util.List;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.model.Marker.MarkerName;
import ar.uba.fi.tesis.lib.model.Console;

/**
 * Clase abstracta para manejar la oclusion de marcadores
 * Patron Strategy: puede haber diferentes estrategias
 * para resolver la oclusion
 */
public abstract class MarkerOclussion {

	
	/** 
	 * Dado un listado de cuadros procesados, y el cuadro actual,
	 * busca marcadores que hayan desaparecido
	 * @param processedFrames
	 * @param currentFrame
	 */
	public void findOclussion(List<Frame> processedFrames, Frame currentFrame, Integer maxMarkersTagged) {
		List<Marker> markersOcluded = new ArrayList<Marker>();
		//Obtengo los marcadores etiquetados del último cuadro procesado.
		List<Marker> markersToFind = new ArrayList<Marker>(processedFrames
				.get(processedFrames.size() - 1).getTaggedMarkers().values());	
		
		//Para cada marcador etiquetado del cuadro anterior, si no se encuentra
		//En el cuadro actual, lo agrego a la lista de marcadores ocultos
		for(Marker marker : markersToFind) {
			if(!currentFrame.getTaggedMarkers().containsKey(marker.getId())) {
				Console.log("Marcador ocluido:" + MarkerName.values()[marker.getId()]);
				markersOcluded.add(marker);
				currentFrame.setEmulatedMarkers(true);
			}
		}
		
		

		//Resuelvo los marcadores ocultos
		resolve(processedFrames, currentFrame, markersOcluded, maxMarkersTagged);
		
	}

	/**
	 * Método abstracto para resolver los marcadores
	 * @param processedFrames
	 * @param currentFrame
	 * @param markersOcluded
	 */
	public abstract void resolve(List<Frame> processedFrames, Frame currentFrame, List<Marker> markersOcluded, Integer maxMarkersTagged);
	//TODO Se debería cambiar public a protected
}
