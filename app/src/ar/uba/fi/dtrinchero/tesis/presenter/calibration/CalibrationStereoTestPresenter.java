package ar.uba.fi.dtrinchero.tesis.presenter.calibration;

import java.io.File;
import java.util.Optional;

import ar.uba.fi.dtrinchero.tesis.model.AppSettingsManager;
import ar.uba.fi.dtrinchero.tesis.model.domain.Project;
import ar.uba.fi.dtrinchero.tesis.model.domain.Project.CameraType;
import ar.uba.fi.dtrinchero.tesis.view.calibrationStereo.CalibrationStereoTestView;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationParams;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationStereoTest;
import ar.uba.fi.tesis.lib.presenter.AbstractPresenter;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

public class CalibrationStereoTestPresenter extends AbstractPresenter<CalibrationStereoTestView>{

	private CalibrationStereoTest calibrationStereoTest;

	private DoubleProperty calibrationResult;
	private Project project;

	public CalibrationStereoTestPresenter(Project project) {
		super();

		this.calibrationResult = new SimpleDoubleProperty(Double.POSITIVE_INFINITY);
		this.project = project;
	}

	public void init() {
		this.calibrationStereoTest = new CalibrationStereoTest(getView().getImageProperty(), getView().getImageStereoProperty());
	}

	public void setVideo(File file) {
		calibrationStereoTest.setVideoFilePath(file.getAbsolutePath());
	}

	public void setVideoStereo(File fileStereo) {
		calibrationStereoTest.setVideoFilePathStereo(fileStereo.getAbsolutePath());
	}

	public void startTest() {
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

		calibrationStereoTest.setImagSize(calibration.get().getImageSize());
		calibrationStereoTest.setCameraDistorsion(calibration.get().getDistCoeffs1());
		calibrationStereoTest.setCameraMatrix(calibration.get().getIntrinsic1());
		calibrationStereoTest.setCameraDistorsionStereo(calibrationStereo.get().getDistCoeffs1());
		calibrationStereoTest.setCameraMatrixStereo(calibrationStereo.get().getIntrinsic1());
		calibrationStereoTest.setE(calibration.get().getEMat());
		calibrationStereoTest.setF(calibration.get().getFMat());
		calibrationStereoTest.setT(calibration.get().getTMat());
		calibrationStereoTest.setR(calibration.get().getRMat());

		calibrationStereoTest.setP1(calibration.get().getP1());
		calibrationStereoTest.setP2(calibration.get().getP2());
		calibrationStereoTest.setR1(calibration.get().getR1());
		calibrationStereoTest.setR2(calibration.get().getR2());
		calibrationStereoTest.setQ(calibration.get().getQ());


		calibrationStereoTest.initSettings();

		calibrationStereoTest.start();
	} 

	public void stopTest() {
		calibrationStereoTest.pause();
	} 

}