package ar.uba.fi.tesis.lib.model.tracker;

import java.util.List;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.Marker;

/**
 * Predicción de la posición de un marcadores
 * por su trayectoria
 */
public class MarkerPredictorBySpeed extends MarkerPredictor {
	//Tiempo entre cuadros
	//TODO parametrizar
	private static final Double TIME = 1/33d;
	
	
	/** 
	 * Predice la siguiente posición de los marcadores detectados en el cuadro actual
	 * @param processedFrames
	 * @param currentFrame
	 */
	@Override
	public void predict(List<Frame> processedFrames, Frame currentFrame) {
		//Frame lastFrame = processedFrames.get(processedFrames.size()-1);
		//Frame anteUltimateFrame = processedFrames.get(processedFrames.size()-2);
		Frame lastFrame = currentFrame;
		Frame anteUltimateFrame = processedFrames.get(processedFrames.size()-1);

		//Para todos los marcadores etiquetados en el último cuadro
		//Obtengo el mismo marcadores en el cuadro anterior
		//Se calcula la velocidad en la que se mueve tanto en el eje x como en el y.
		for(Marker marker : lastFrame.getTaggedMarkers().values()) {
			Marker previousMarker = anteUltimateFrame.getTaggedMarkerById(marker.getId());
			
			Double speedX = getSpeed(previousMarker.getX(), marker.getX(), TIME);
			Double speedY = getSpeed(previousMarker.getY(), marker.getY(), TIME);
			Double accelerationX = getAcceleration(previousMarker.getSpeedX(), speedX, TIME);
			Double accelerationY = getAcceleration(previousMarker.getSpeedY(), speedY, TIME);

			
			//Con la velocidad, podemos predecir la posición siguiente
			marker.setSpeedX(speedX);
			marker.setSpeedY(speedY);
			marker.setAccelerationX(accelerationX);
			marker.setAccelerationY(accelerationY);

			//Movimiento rectilineo uniformemente acelerado
			marker.setNextX(marker.getX()+(speedX*TIME)+(marker.getAccelerationX()*Math.pow(TIME, 2))/2);
			marker.setNextY(marker.getY()+(speedY*TIME)+(marker.getAccelerationY()*Math.pow(TIME, 2))/2);

			//marker.setNextX((accelerationX*TIME+marker.getSpeedX())*TIME+marker.getX());
			//marker.setNextY((accelerationY*TIME+marker.getSpeedY())*TIME+marker.getY());
		}
		
	}
	
	
	/** 
	 * Cálculo de la velocidad de un marcador.
	 * Xfinal - XInicio / tiempo
	 * @param init
	 * @param end
	 * @param time
	 * @return Double
	 */
	private Double getSpeed(Long init, Long end, Double time) {
		return (end - init)/time;
	}

	private Double getAcceleration(Double init, Double end, Double time) {
		return (end - init)/time;
	}

}
