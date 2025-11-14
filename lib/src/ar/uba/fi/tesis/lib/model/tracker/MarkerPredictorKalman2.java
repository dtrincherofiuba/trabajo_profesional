package ar.uba.fi.tesis.lib.model.tracker;

import java.util.List;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.Marker;

/**
 * Predictor de Kalman
 * Estrategia para predecir la posición siguiente de un marcador
 * Usando filtros de Kalman: https://www.kalmanfilter.net/
 */
public class MarkerPredictorKalman2 extends MarkerPredictor {
	private KalmanFilter2 filterX;
	private KalmanFilter2 filterY;
	private Boolean firstPrediction = true;
	
	public MarkerPredictorKalman2() {
		filterX = new KalmanFilter2();
		filterY = new KalmanFilter2();
	}
	
	@Override
	public void predict(List<Frame> processedFrames, Frame currentFrame) {
		
		for(Marker marker : currentFrame.getUntaggedMarkers()) {
			
			double X = marker.getX();
			double Y = marker.getY();
			
			if(firstPrediction == true) {
				filterX.init(X);
				filterY.init(Y);
			} else {
				filterX.predict();
				filterX.correction(X);
				filterY.predict();
				filterY.correction(Y);
			}
			
			marker.setNextX(filterX.getEstimation());
			marker.setNextY(filterY.getEstimation());
		}
		
	}
	
	
	
}
