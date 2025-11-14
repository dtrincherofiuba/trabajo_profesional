package ar.uba.fi.tesis.lib.model.pipelinefilters;

import org.opencv.core.Mat;
import org.opencv.imgproc.Imgproc;
import org.opencv.calib3d.Calib3d;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;

public class Calibration extends PipelineFilter {

	private Mat intrinsic;
	private Mat distCoeffs;
	
	public Calibration() {
		this("Calibration filter");
	}
	
	public Calibration(String name) {
		super(name);
	}
	
	public Mat getIntrinsic() {
		return intrinsic;
	}

	public void setIntrinsic(Mat intrinsic) {
		this.intrinsic = intrinsic;
	}
	
	public Mat getDistCoeffs() {
		return distCoeffs;
	}

	public void setDistCoeffs(Mat distCoeffs) {
		this.distCoeffs = distCoeffs;
	}


	@Override
	protected void doApplyFilter(ImageWrapper image) {
		Calib3d.undistort(image.getImage().clone(), image.getImage(), getIntrinsic(), getDistCoeffs());
	}

	
	

}
