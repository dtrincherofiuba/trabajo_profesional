package ar.uba.fi.dtrinchero.tesis.model.domain;

import java.util.ArrayList;
import java.util.List;

import com.thoughtworks.xstream.annotations.XStreamOmitField;

import ar.uba.fi.dtrinchero.tesis.model.domain.Project.CameraType;
import ar.uba.fi.tesis.lib.model.Video;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationParams;
import ar.uba.fi.tesis.lib.model.pipelinefilters.ColorHSV;
import ar.uba.fi.tesis.lib.model.pipelinefilters.GaussianBlur;
import ar.uba.fi.tesis.lib.model.tracker.MarkerDetector;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;

public class VideoTrack {
	private String name;
	private Video video;
	
	@XStreamOmitField
	private CalibrationParams calibration;
	private CameraType cameraType;
	
	private List<String> processedFiles;

	@XStreamOmitField
	private BooleanProperty renderized = new SimpleBooleanProperty(false);
	@XStreamOmitField
	private BooleanProperty processed = new SimpleBooleanProperty(false);
	@XStreamOmitField
	private BooleanProperty calibrated = new SimpleBooleanProperty(false);
	
	private ColorHSV hsvColorFilter;
	private GaussianBlur gaussianFilter;
	private MarkerDetector markerDetector;
	
	
	public VideoTrack() {
		super();
		this.hsvColorFilter = new ColorHSV();
		this.gaussianFilter = new GaussianBlur();
		this.markerDetector = new MarkerDetector();
	}
	
	public VideoTrack(Video video) {
		this();
		this.video = video;
	}

	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}
	
	public CameraType getCameraType() {
		return cameraType;
	}
	
	public void setCameraType(CameraType type) {
		this.cameraType = type;
	}
	
	public Video getVideo() {
		return video;
	}
	
	public void setVideo(Video video) {
		this.video = video;
	}

	public CalibrationParams getCalibration() {
		return calibration;
	}

	public void setCalibration(CalibrationParams calibration) {
		if(calibration == null) {
			this.calibrated.set(false);
			return;
		}

		this.calibrated.set(true);
		this.calibration = calibration;
	}
	

	public void onTrackCalibrated(ChangeListener<Boolean> listener) {
		this.calibrated.addListener(listener);
	}
	
	public ColorHSV getHsvColorFilter() {
		return hsvColorFilter;
	}

	public void setHsvColorFilter(ColorHSV hsvColorFilter) {
		this.hsvColorFilter = hsvColorFilter;
	}

	public GaussianBlur getGaussianFilter() {
		return gaussianFilter;
	}

	public void setGaussianFilter(GaussianBlur gaussianFilter) {
		this.gaussianFilter = gaussianFilter;
	}

	public MarkerDetector getMarkerDetector() {
		return markerDetector;
	}

	public void setMarkerDetector(MarkerDetector markerDetector) {
		this.markerDetector = markerDetector;
	}

	public void play() {
		//if(calibrated.getValue()) {
		//	this.video.setCalibratedMats(calibration.getDistCoeffs1(), calibration.getIntrinsic1(), null, null, null, null, null);
		//}
		this.video.play();		
	}

	public void stop() {
		this.video.stop();				
	}

	public void next() {
		this.video.play();
	}

	public boolean isCalibrated() {
		return this.calibrated.get();
	}

	public void onTrackProcessed(ChangeListener<Boolean> listener) {
		this.processed.addListener(listener);
	}
	
	public List<String> getProcessedFiles(){
		return this.processedFiles;
	}
	public void addProcessedFile(String processedFileName) {
		if(this.processedFiles == null) {
			this.processedFiles = new ArrayList<String>();
		}
		this.processedFiles.add(processedFileName);
	}
	public void clearProcessedFiles() {
		if(this.processedFiles != null) {
			this.processedFiles.clear();
		}
	}
	
	public boolean isProcessed() {
		if(this.processedFiles!=null && this.processedFiles.size() > 0 ) {
			this.processed.set(true);
		}
		return this.processed.get();
	}
	
	public void setProcessed(boolean processed) {
		this.processed.set(processed);
	}
	
	public void onTrackRenderized(ChangeListener<Boolean> listener) {
		if(this.renderized == null  ) {
			this.renderized.set(false);
		}	
		this.renderized.addListener(listener);
	}
	
	public boolean isRenderized() {
		return this.renderized.get();
	}
	
	public void setRenderized(boolean renderized) {
		this.renderized.set(renderized);
	}
	
	/** 
	 * Este metodo lo usa XStream al momento de deserializar.
	 * Sirve para como default constructor
	 * @return Object
	 */
	private Object readResolve() {
		if(this.calibration == null)
			calibrated = new SimpleBooleanProperty(false);
		else {
			calibrated = new SimpleBooleanProperty(true);
			getVideo().setCalibratedMats(calibration.getDistCoeffs1(), calibration.getIntrinsic1(), calibration.getRMat(), 
										calibration.getTMat(), calibration.getEMat(), calibration.getFMat(), calibration.getProjectionMat() ); 
		}
		
		//agregar archivos procesados? no triangulados.
		processed = new SimpleBooleanProperty(false);
		if(this.processedFiles!=null && this.processedFiles.size() > 0) {
			processed = new SimpleBooleanProperty(true);
			
		}
		
		renderized = new SimpleBooleanProperty(false);
        return this;
    }
	
}
