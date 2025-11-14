package ar.uba.fi.tesis.lib.model.tracker;

import java.util.ArrayList;
import java.util.List;

import org.opencv.calib3d.Calib3d;
import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

import ar.uba.fi.tesis.lib.Settings;
import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.FrameListener;
import ar.uba.fi.tesis.lib.model.ImageListener;
import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationParams;

/**
 * Tracker representa a una entidad que genera 
 * las coordenadas x,y de un marcador detectado en un cuadro
 *
 * Sus atributos son: 
 *  - Detector de marcadores
 *  - Etiqueteador de marcadores
 *  - Predictor de marcadores
 *  - Oclusion de marcadores
 */
public class Tracker extends FrameListener {
	
	private MarkerDetector markerDetector;
	private MarkerTagger markerTagger;
	private MarkerPredictor markerPredictor;
	private MarkerPredictor markerPredictor2;

	private MarkerOclussion markerOcclusion;
	private MarkerTagger markerManualTagger;
	
	private List<Frame> processedFrames;
	private List<ImageListener> listeners;
	private List<FrameListener> frameListeners;
	private Integer maxMarkersTagged = null; 
	private CalibrationParams calibrationParams = null;


	public Tracker() {
		listeners = new ArrayList<ImageListener>();
		frameListeners = new ArrayList<FrameListener>();
		processedFrames = new ArrayList<Frame>();
		
		//La estrategia para el primer cuadro (cuadro = 0)
		markerDetector = new MarkerDetector();
		//markerPredictor = new MarkerPredictorFirstTime();
		markerPredictor = new MarkerPredictorKalman();
		markerOcclusion = new MarkerOclussionFirstTime();
	}

	public Tracker(MarkerDetector detector, MarkerTaggerFirstTime firstTimeTagger) {
		this();
		
		markerDetector = detector;
		markerTagger = firstTimeTagger;
		markerManualTagger = firstTimeTagger;
	}
	
	
	/** 
	 * @param processedFrames
	 * @param currentFrame
	 */
	public void track(List<Frame> processedFrames, Frame currentFrame) {
		markerDetector.detect(currentFrame);
		markerTagger.tagg(processedFrames, currentFrame, maxMarkersTagged);

		if(currentFrame.getUntaggedMarkers().size() > 0)
			markerManualTagger.tagg(processedFrames, currentFrame, maxMarkersTagged);

		markerOcclusion.findOclussion(processedFrames, currentFrame, maxMarkersTagged);
		markerPredictor.predict(processedFrames, currentFrame);

		if(currentFrame.hasEmulatedMarkers() && Settings.instance.MANUAL_CORRECTION) { //TODO: Agregar sin etiquetar o con prediccion
			markerManualTagger.tagg(processedFrames, currentFrame, maxMarkersTagged);
			markerPredictor.predict(processedFrames, currentFrame);
		}

		//TODO ELMINAR Y REEMPLAZAR COMO RPEDICTOR DEFINITIVO
		//if(processedFrames.size() > 0)
		//markerPredictor2.predict(processedFrames, currentFrame);
		
		processedFrames.add(currentFrame);
	}

	
	/** 
	 * @param currentFrame
	 */
	@Override
	public void update(Frame currentFrame) {
		//Chequeo de la estragia
		//Para el segundo cuadro
		if(processedFrames.size() == 1) {
			maxMarkersTagged = markerTagger.getMaxMarkersTagged();

			markerTagger = new MarkerTaggerByDistance();
			markerPredictor = new MarkerPredictorByTrajectory();
			markerOcclusion = new MarkerOclussionByTrayectory();
		} else if(processedFrames.size() == 2) { 
			//Del tercer cuadro en adelante
			markerTagger = new MarkerTaggerByPrediction();
			//markerPredictor = new MarkerPredictorBySpeed();
		}
		
		Console.log("Frame procesados:" +  processedFrames.size());

		track(processedFrames, currentFrame);
		notifiyListeners(currentFrame);
		drawResults(new ArrayList<Marker>(currentFrame.getTaggedMarkers().values()), currentFrame.getImage());
	}
	
	
	/** 
	 * @param markers
	 * @param original
	 */
	public void drawResults(List<Marker> markers, ImageWrapper original) {

		ImageWrapper image = original.clone();

		for(Marker marker : markers) {
			//Recuadro en la posicion detectada
			Scalar color = new Scalar(0, 255, 0);
			if(marker.getEmulated())
				color = new Scalar(255, 255, 255);

			Imgproc.rectangle(image.getImage(),
					new Point(marker.getX()-marker.getRadius(), marker.getY()-marker.getRadius()), 
					new Point(marker.getX()+marker.getRadius(), marker.getY()+marker.getRadius()),
					color,2);
			//Circulo rojo en el centro detectado
			Imgproc.circle(image.getImage(), new Point(marker.getX(),marker.getY()), 2, new Scalar(0,0,255));
			
			//Circulo azul en el lugar estimado
			if(marker.getNextX() != null && marker.getNextY() != null)
				Imgproc.circle(image.getImage(), new Point(marker.getNextX(),marker.getNextY()), 2, new Scalar(255,0,0));
			
		}
		
		notifiyListeners(image);
	}
	
	
	/** 
	 * @param listener
	 */
	public void addProcessListener(ImageListener listener) {
		listeners.add(listener);
	}
	
	/** 
	 * @param listener
	 */
	public void removeProcessListener(ImageListener listener) {
		listeners.remove(listener);
	}

	/** 
	 * @param listener
	 */
	public void addProcessListener(FrameListener listener) {
		frameListeners.add(listener);
	}
	
	public List<Frame> getProcessedFrames() {
		return processedFrames;
	}
	
	/** 
	 * @param image
	 */
	private void notifiyListeners(ImageWrapper image) {
		for(ImageListener listener : listeners) {
			listener.update(image);
		}
	}

	/** 
	 * @param image
	 */
	private void notifiyListeners(Frame frame) {
		for(FrameListener listener : frameListeners) {
			listener.update(frame);
		}
	}

	public void setCalibrationParams(CalibrationParams calibrationParams) {
		System.out.println(calibrationParams.getDistCoeffs1().dump());
		System.out.println(calibrationParams.getIntrinsic1().dump());

		this.calibrationParams = calibrationParams;
	}

}
