package ar.uba.fi.tesis.lib.model.tracker;

import java.util.Iterator;
import java.util.List;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.model.Console;

/**
 * Clase que resuelve la oclusión
 * Usando trayectoria como estrategia para predecir la posición
 * del marcador oculto
 */
public class MarkerOclussionByTrayectory extends MarkerOclussion {

	/** 
	 * Método resolve, recibe los cuadros procesados hasta el momento
	 * El cuadro actual
	 * Los marcadores ocultos
	 * @param processedFrames
	 * @param currentFrame
	 * @param markersOcluded
	 */
	@Override
	public void resolve(List<Frame> processedFrames, Frame currentFrame,
			List<Marker> markersOcluded, Integer maxMarkersTagged) {

		//Por cada marcador que no fue detectado se crea un marcador emulado
		//con el valor x,y extrapolado
		Iterator<Marker> iterator = markersOcluded.iterator();
		while(iterator.hasNext()) {
			Marker markerOccluded = iterator.next(); 
			Marker markerEmuled = new Marker();
			markerEmuled.setId(markerOccluded.getId());
			markerEmuled.setX(markerOccluded.getNextX().longValue());
			markerEmuled.setY(markerOccluded.getNextY().longValue());
			markerEmuled.setRadius(markerOccluded.getRadius());
			markerEmuled.setEmulated(true);
			
			currentFrame.addTaggedMarker(markerEmuled);
			iterator.remove();
		}

		if(maxMarkersTagged != null && currentFrame.getTaggedMarkers().size() != maxMarkersTagged)
			Console.log("Luego de resolver oclusion siguen habiendo marcadores sin detectar");
		
	}

}
