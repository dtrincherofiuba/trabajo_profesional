package ar.uba.fi.tesis.lib.model.tracker;

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;


import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.model.Marker.MarkerName;
import ar.uba.fi.tesis.lib.model.Console;


/**
 * Clase abstracta para definir
 * la estrategia para etiquetar marcadores
 */
public abstract class MarkerTagger {
	
	protected int maxMarkersTagged;

	public int getMaxMarkersTagged() {
		return this.maxMarkersTagged;
	}

	/**
	 * Etiqueta los marcadores del cuadro actual
	 * @param processedFrames
	 * @param currentFrame
	 */

	public void tagg(List<Frame> processedFrames, Frame currentFrame, Integer maxMarkersTagged) {
		doTagg(processedFrames, currentFrame);
		
		Console.log("Se tagguearon " + currentFrame.getTaggedMarkers().size() + " marcadores");

		//TODO definir que debe pasar si no se puede etiquetar un marcador
		if(maxMarkersTagged != null && currentFrame.getTaggedMarkers().size() != maxMarkersTagged  ) {
			Console.log("No se tagguearon " + (maxMarkersTagged - currentFrame.getTaggedMarkers().size()) + " marcadores");
			Console.log("Total de marcadores de detectados" + currentFrame.getTotalDetectedMarkers());
		}
		
		if(currentFrame.getUntaggedMarkers().size() > 0) {
			//Console.log("No se tagguearon " + currentFrame.getUntaggedMarkers().size() + " marcadores");

			/*if(currentFrame.getUntaggedMarkers().size() == 1) {
				ArrayList<Marker> markersTagged =  new ArrayList<Marker>(processedFrames.get(processedFrames.size()-1).getTaggedMarkers().values());
				Iterator<Marker> iteratorTagged = markersTagged.iterator();

				while(iteratorTagged.hasNext()) {
					Marker markerTagged = iteratorTagged.next();
					if(currentFrame.getTaggedMarker(markerTagged) == null) {
						Console.log("Marcador " + MarkerName.values()[markerTagged.getId()] + " recuperado");

						Marker untaggedMarker = currentFrame.getUntaggedMarkers().get(0);
						untaggedMarker.setId(markerTagged.getId());

						currentFrame.addTaggedMarker(untaggedMarker);
						currentFrame.getUntaggedMarkers().remove(untaggedMarker);
					} 

				}
			}*/
		}
	}

	/**
	 * Método abstracto que efectivamente hace el tag
	 * @param processedFrames
	 * @param currentFrame
	 */
	public abstract void doTagg(List<Frame> processedFrames, Frame currentFrame);
	
	/**
	 * Función que devuelve verdadero si se considera que dos
	 * marcadores (de cuadros consecutivos son iguales)
	 * @param processedFrames
	 * @param currentFrame
	 */
	public abstract Boolean match(Marker markerToTagg,Marker markerTagged);
}
