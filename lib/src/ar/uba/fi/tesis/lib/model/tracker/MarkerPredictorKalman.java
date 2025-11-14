package ar.uba.fi.tesis.lib.model.tracker;

import java.util.HashMap;
import java.util.List;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.Marker;

import org.opencv.core.Mat;
import org.opencv.video.KalmanFilter;

/**
 * Predictor de Kalman
 * Estrategia para predecir la posición siguiente de un marcador
 * Usando filtros de Kalman: https://www.kalmanfilter.net/
 */
public class MarkerPredictorKalman extends MarkerPredictor {
	
	HashMap<Integer,KalmanFilter> filters;


	public MarkerPredictorKalman() {
		filters = new HashMap<Integer,KalmanFilter>();
	}
	
	@Override
	public void predict(List<Frame> processedFrames, Frame currentFrame) {
		
		if(processedFrames.size() == 0) {
			for(Marker marker : currentFrame.getTaggedMarkers().values()) {
				KalmanFilter filter = KalmanFilterFactory.createKalmanFilter(marker.getX(), marker.getY(), 0,0);
				filters.put(marker.getId(), filter);
				filter.predict();

			}
		}
		else {
			for(Marker marker : currentFrame.getTaggedMarkers().values()) {
				
				KalmanFilter filter = filters.get(marker.getId());
				filter.get_transitionMatrix().put(0, 2, 0.03d);
				filter.get_transitionMatrix().put(1, 3, 0.03d);
				filter.get_transitionMatrix().put(2, 4, 0.03d);
				filter.get_transitionMatrix().put(3, 5, 0.03d);

				filter.correct(KalmanFilterFactory.getMeasurement(marker.getX(), marker.getY()));

				Mat prediction = filter.predict();
				marker.setNextX(prediction.get(0, 0)[0]);
				marker.setNextY(prediction.get(1, 0)[0]);

				//System.out.println(marker.getName() + " - Valor actual: - " + String.valueOf(marker.getX()) + " - " + String.valueOf(marker.getY()) + " - Valor estimado: -" + String.valueOf(marker.getNextX()) + " - " + String.valueOf(marker.getNextY()));

				//filterX.predict();
				//marker.setNextX(filterX.getStateEstimation()[0]);

				//filterX.correct(new double[] {marker.getX()});

				//filterY.predict();
				///marker.setNextY(filterY.getStateEstimation()[0]);

				//filterY.correct(new double[] {marker.getY()});
				
				//double pX = marker.getKalman().getStateEstimation()[0];
				//double pY = marker.getKalman().getStateEstimation()[1];
				//return new Position2D(pX, pY);
			}
		}
	}
	
	
	
}
