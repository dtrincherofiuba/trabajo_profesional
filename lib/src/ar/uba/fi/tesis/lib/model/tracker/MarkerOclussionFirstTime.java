package ar.uba.fi.tesis.lib.model.tracker;

import java.util.List;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.Marker;

/**
 * Clase que resuelve la oclusión para el primer cuadro
 */
public class MarkerOclussionFirstTime extends MarkerOclussion {

	@Override
	public void findOclussion(List<Frame> processedFrames, Frame currentFrame, Integer maxMarkersTagged) {
		//No hago nada, hipotesis que la primera vez estan todo los marcadores
	}
	
	@Override
	public void resolve(List<Frame> processedFrames, Frame currentFrame,
			List<Marker> markersOcluded, Integer maxMarkersTagged) {
		//No hago nada, hipotesis que la primera vez estan todo los marcadores
	}

}
