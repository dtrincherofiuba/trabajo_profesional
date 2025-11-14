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
 * si su cierta distancia entre dos marcadores (de dos cuadros consecusitvos) es menor a MAX_ERROR
 */
public class MarkerTaggerByPrediction extends MarkerTagger {

	private final Double MAX_ERROR = 30d;
	
	
	/** 
	 * Método para taggear los marcadores del cuadro actual
	 * @param processedFrames
	 * @param currentFrame
	 */
	@Override
	public void doTagg(List<Frame> processedFrames, Frame currentFrame) {
		//Lista de marcadores etiquetados
		ArrayList<Marker> markersTagged =  new ArrayList<Marker>(processedFrames.get(processedFrames.size()-1).getTaggedMarkers().values());
		//ArrayList<Marker> markersTagged = new ArrayList<Marker>();
		//ArrayList<Marker> markersTaggedTemp = new ArrayList<Marker>();
		//Collections.copy(markersTagged,);

		//Lista de marcadores por etiquetar
		Iterator<Marker> iteratorToTagg = currentFrame.getUntaggedMarkers().iterator();
		while(iteratorToTagg.hasNext()) {
			Iterator<Marker> iteratorTagged = markersTagged.iterator();
			Marker markerToTagg = iteratorToTagg.next();

			double minDistance = Double.MAX_VALUE;
			int markerId = -1;
			
			while(iteratorTagged.hasNext()) {
				Marker markerTagged = iteratorTagged.next();

				double tmpDistance = distance(markerToTagg, markerTagged);
				if(tmpDistance < MAX_ERROR) {
					if(tmpDistance < minDistance) {
						markerId = markerTagged.getId();
						minDistance = tmpDistance;
					}

				}
			}

			if(markerId != -1) {
				markerToTagg.setId(markerId);
				currentFrame.addTaggedMarker(markerToTagg);
				iteratorToTagg.remove();

				Console.log("Marcador taggeado por distancia: " + MarkerName.values()[markerId]);
			}

		}
	}

	
	private double distance(Marker markerToTagg, Marker markerTagged) {
		Double x = markerToTagg.getX().doubleValue();
		Double y = markerToTagg.getY().doubleValue();
		Double eX = markerTagged.getNextX().doubleValue();
		Double eY = markerTagged.getNextY().doubleValue();
		
		Double termX = Math.pow(eX-x, 2);
		Double termY = Math.pow(eY-y, 2);

		return Math.sqrt(termX + termY);
	}

	/** 
	 * Calcula la distancia entre el marcador a
	 * etiquetar y el que ya está etiquetado.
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
		Double eX = markerTagged.getX().doubleValue();
		Double eY = markerTagged.getY().doubleValue();
		
		Double termX = Math.pow(eX-x, 2);
		Double termY = Math.pow(eY-y, 2);

		Console.log("Comparando: " + markerTagged.getName() + "(" + markerTagged.toString() + ") con " + markerToTagg.toString());
		//Console.log("Marcador #: " + MarkerName.values()[markerTagged.getId()]+ "offset pos, "+termX+ ' '+termY+' '+Math.sqrt(termX + termY));
		
		return Math.sqrt(termX + termY) < MAX_ERROR;
	}


}
