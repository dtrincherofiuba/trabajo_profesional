package ar.uba.fi.tesis.lib.model.tracker;

import java.util.List;

import ar.uba.fi.tesis.lib.model.Frame;

/**
 * Estrategia para la predicción de marcadores
 * en el primer cuadro
 */
public class MarkerPredictorFirstTime extends MarkerPredictor {

	@Override
	public void predict(List<Frame> processedFrames, Frame currentFrame) {
		//No hace nada, no hay suficiente información
	}

}
