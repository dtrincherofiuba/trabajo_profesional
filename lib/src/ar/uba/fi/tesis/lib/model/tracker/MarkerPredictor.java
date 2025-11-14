package ar.uba.fi.tesis.lib.model.tracker;

import java.util.List;

import ar.uba.fi.tesis.lib.model.Frame;

/**
 * Clases abstracta para precedir la posición de un marcador
 * Patron Strategy: puede haber diferentes estrategias
 * para resolver la predicción de marcadores
 */
public abstract class MarkerPredictor {

	/** Metodo abstracto para predecir la siguiente posicion de los marcadores */
	public abstract void predict(List<Frame> processedFrames, Frame currentFrame);
}
