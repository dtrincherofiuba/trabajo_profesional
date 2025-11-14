package ar.uba.fi.tesis.lib.model.tracker;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.model.Marker.MarkerName;
import ar.uba.fi.tesis.lib.model.Console;



/**
 * Estrategia  para etiquetar marcadores por distancia
 * Se considera que un marcador es el mismo
 * si su distancia entre el marcador a etiquetar
 * y la predicción de la posición siguiente del 
 * marcador ya etiquetado (de dos cuadros consecusitvos) 
 * es menor a MAX_ERROR
 */
public class MarkerTaggerByPredictionDEPECRATED extends MarkerTagger {

	private final Double MAX_ERROR = 17.5d;
	
	/** 
	 * Método para taggear los marcadores del cuadro actual
	 * @param processedFrames
	 * @param currentFrame
	 */
	@Override
	public void doTagg(List<Frame> processedFrames, Frame currentFrame) {
		
		ArrayList<Marker> markersTagged =  new ArrayList<Marker>(processedFrames.get(processedFrames.size()-1).getTaggedMarkers().values());
		//ArrayList<Marker> markersTagged = new ArrayList<Marker>();
		//ArrayList<Marker> markersTaggedTemp = new ArrayList<Marker>();
		//Collections.copy(markersTagged,);
		Iterator<Marker> iteratorToTagg = currentFrame.getUntaggedMarkers().iterator();
		while(iteratorToTagg.hasNext()) {
			Iterator<Marker> iteratorTagged = markersTagged.iterator();
			Marker markerToTagg = iteratorToTagg.next();

			boolean isTagged = false;
			
			while(iteratorTagged.hasNext()) {
				Marker markerTagged = iteratorTagged.next();
				
				if(match(markerToTagg, markerTagged)) {
					markerToTagg.setId(markerTagged.getId());
					currentFrame.addTaggedMarker(markerToTagg);
					isTagged = true;
					Console.log("Marcador taggeado: " + MarkerName.values()[markerTagged.getId()]);
					
					iteratorTagged.remove();
					iteratorToTagg.remove();
				}
			}
		}
	}

	/** 
	 * Calcula la distancia entre el marcador a
	 * etiquetar y el la predicción de posición del que ya está etiquetado.
	 * Si la distancia está dentro del margen de error 
	 * se considera un match (True)
	 * @param markerToTagg
	 * @param markerTagged
	 * @return Boolean
	 */
	@Override
	public Boolean match(Marker markerToTagg, Marker markerTagged) {
		Double x = markerToTagg.getX().doubleValue();
		Double y = markerToTagg.getY().doubleValue();
		Double eX = markerTagged.getNextX();
		Double eY = markerTagged.getNextY();
		
		Double termX = Math.pow(eX-x, 2);
		Double termY = Math.pow(eY-y, 2);
		
		return Math.sqrt(termX + termY) < MAX_ERROR;
	}


}
