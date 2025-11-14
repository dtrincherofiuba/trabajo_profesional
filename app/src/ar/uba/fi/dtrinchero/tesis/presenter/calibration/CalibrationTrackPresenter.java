package ar.uba.fi.dtrinchero.tesis.presenter.calibration;

import java.io.File;

import ar.uba.fi.dtrinchero.tesis.model.AppSettingsManager;
import ar.uba.fi.dtrinchero.tesis.model.domain.Project;
import ar.uba.fi.dtrinchero.tesis.model.domain.VideoTrack;
import ar.uba.fi.dtrinchero.tesis.model.domain.Project.CameraType;
import ar.uba.fi.dtrinchero.tesis.view.calibrationTrack.CalibrationTrackView;
import ar.uba.fi.tesis.lib.model.Video;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineManager;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationCreator;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationParams;
import ar.uba.fi.tesis.lib.presenter.AbstractPresenter;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

public class CalibrationTrackPresenter extends AbstractPresenter<CalibrationTrackView>{

	private Video calibrationVideo;
	private PipelineManager pipelineManager;
	private CalibrationCreator calibrationFilter;
	private DoubleProperty calibrationResult;
	private Project project;

	public CalibrationTrackPresenter(Project project) {
		super();

		this.pipelineManager = new PipelineManager();
		this.calibrationFilter = new CalibrationCreator();
		this.calibrationResult = new SimpleDoubleProperty(Double.POSITIVE_INFINITY);
		this.project = project;
		
		init();
	}

	public void init() {
		pipelineManager.addFilter(calibrationFilter);
	}

	public void setVideo(File file) {
		calibrationVideo = new Video(file);
		calibrationFilter.setVideoFilePath(file.getAbsolutePath());
	}

	public void startCalibration() {
		getView().getClickLabel().textProperty().bind(calibrationFilter.getSuccesses().asString());

		calibrationFilter.setNumCornersHor(getView().getNumCornersHor()-1);
		calibrationFilter.setNumCornersVer(getView().getNumCornersVert()-1);
		calibrationFilter.setSizeChessboard(getView().getChessboardSize());
		calibrationFilter.initSettings();

		pipelineManager.addProcessListener(getView().getPreviewListener());
		calibrationVideo.addObserver(pipelineManager);
		calibrationVideo.setUseBuffer(false);
		calibrationVideo.play(getView().getSlider());
	} 

	public void stopCalibration() {
		calibrationVideo.stop();
	} 

	public boolean isCalibrating() {
		return false;
	}

	public void calculateCalibration() {
		calibrationFilter.calibrateCameraInBackground(calibrationResult);
	}

	public boolean selectImage() {
		return calibrationFilter.takeSnapShot();
	}

	public void reset() {
		calibrationFilter.reset();
	}

	public DoubleProperty getCalibrationResult() {
		return calibrationResult;
	}

	public void save() {
		stopCalibration();
		if(calibrationFilter.isCalibrated()) {
			CalibrationParams calibrationParams = new CalibrationParams(calibrationFilter);
			CameraType cameraType =  getView().getSelectedCameraType();

			for (VideoTrack videoTrack : project.getVideoTracks()) {
				if(videoTrack.getCameraType() == cameraType) {
					videoTrack.setCalibration(calibrationParams);
				}
			}

			AppSettingsManager.getInstance().addCameraSettings(calibrationParams, cameraType);
			AppSettingsManager.getInstance().saveSettings();
		}
	}
}