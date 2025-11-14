package ar.uba.fi.dtrinchero.tesis.presenter.calibration;

import java.io.File;
import java.util.Optional;

import ar.uba.fi.dtrinchero.tesis.model.AppSettingsManager;
import ar.uba.fi.dtrinchero.tesis.model.domain.Project;
import ar.uba.fi.dtrinchero.tesis.model.domain.Project.CameraType;
import ar.uba.fi.dtrinchero.tesis.model.domain.VideoTrack;
import ar.uba.fi.dtrinchero.tesis.view.calibrationStereo.CalibrationStereoView;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationParams;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationStereo;
import ar.uba.fi.tesis.lib.presenter.AbstractPresenter;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

public class CalibrationStereoPresenter extends AbstractPresenter<CalibrationStereoView>{

	private CalibrationStereo calibrationFilter;

	private DoubleProperty calibrationResult;
	private Project project;

	public CalibrationStereoPresenter(Project project) {
		super();

		this.calibrationResult = new SimpleDoubleProperty(Double.POSITIVE_INFINITY);
		this.project = project;
	}

	public void init() {
		this.calibrationFilter = new CalibrationStereo(getView().getImageProperty(), getView().getImageStereoProperty());
	}

	public void setVideo(File file) {
		calibrationFilter.setVideoFilePath(file.getAbsolutePath());
	}

	public void setVideoStereo(File fileStereo) {
		calibrationFilter.setVideoFilePathStereo(fileStereo.getAbsolutePath());
	}

	public void startCalibration() {
		getView().getClickLabel().textProperty().bind(calibrationFilter.getSuccesses().asString());

		Optional<CalibrationParams> calibration = AppSettingsManager.getInstance().findCalibrationParams(CameraType.CAMARA1);
		Optional<CalibrationParams> calibrationStereo = AppSettingsManager.getInstance().findCalibrationParams(CameraType.CAMARA1_STEREO);
	
		if(getView().getSelectedCameraType() == CameraType.CAMARA2) {
			calibration = AppSettingsManager.getInstance().findCalibrationParams(CameraType.CAMARA2);
			calibrationStereo = AppSettingsManager.getInstance().findCalibrationParams(CameraType.CAMARA2_STEREO);
		}

		if(!calibration.isPresent() || !calibrationStereo.isPresent()) {
			//TODO: Throw error
			return;
		}

		calibrationFilter.setCameraDistorsion(calibration.get().getDistCoeffs1());
		calibrationFilter.setCameraMatrix(calibration.get().getIntrinsic1());
		calibrationFilter.setCameraDistorsionStereo(calibrationStereo.get().getDistCoeffs1());
		calibrationFilter.setCameraMatrixStereo(calibrationStereo.get().getIntrinsic1());

		calibrationFilter.setNumCornersHor(getView().getNumCornersHor()-1);
		calibrationFilter.setNumCornersVer(getView().getNumCornersVert()-1);
		calibrationFilter.initSettings();

		calibrationFilter.start();
	} 

	public void stopCalibration() {
		calibrationFilter.pause();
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
		if(calibrationFilter.isCalibrated()) {
			CameraType cameraType = getView().getSelectedCameraType();
			CameraType cameraTypeStereo = CameraType.CAMARA1_STEREO;

			Optional<CalibrationParams> calibrationParam = AppSettingsManager.getInstance().findCalibrationParams(CameraType.CAMARA1);
			Optional<CalibrationParams> calibrationParamStereo = AppSettingsManager.getInstance().findCalibrationParams(CameraType.CAMARA1_STEREO);

			if(cameraType == CameraType.CAMARA2) {
				cameraTypeStereo = CameraType.CAMARA2_STEREO;
				calibrationParam = AppSettingsManager.getInstance().findCalibrationParams(CameraType.CAMARA2);
				calibrationParamStereo = AppSettingsManager.getInstance().findCalibrationParams(CameraType.CAMARA2_STEREO);
			}

			if(!calibrationParam.isPresent() || !calibrationParamStereo.isPresent()) {
				return;
				//TODO Throw error no puede no estar calibrada la cámara.
			}

			calibrationParam.get().setStereoParams(calibrationFilter);
			calibrationParamStereo.get().setStereoParams(calibrationFilter);

			updateVideoTrackSettings(calibrationParam.get(), cameraType);
			updateVideoTrackSettings(calibrationParam.get(), cameraTypeStereo);

			AppSettingsManager.getInstance().saveSettings();
		}
	}

	public void updateVideoTrackSettings(CalibrationParams calibrationParam, CameraType type ) {
		for (VideoTrack videoTrack : project.getVideoTracks()) {
			if(videoTrack.getCameraType() == getView().getSelectedCameraType())
				videoTrack.setCalibration(calibrationParam);
		}
	}
}