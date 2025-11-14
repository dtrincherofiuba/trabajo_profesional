package ar.uba.fi.tesis.lib.model.pipelinefilters;

import java.util.List;

import org.opencv.core.Mat;
import org.opencv.core.Size;

public class CalibrationParams {
    
    private Size imageSize;
    
    private Mat intrinsic1;
    private Mat distCoeffs1;
    
    private Mat projectionMat;
    
    private Mat RCruzada;
    private Mat TCruzada;
    
    private Mat R;
    private Mat T;
    private Mat E;
    private Mat F;

    private Mat map1x;
	private Mat map1y;
	private Mat map2x;
	private Mat map2y;

    private Mat R1;
    private Mat R2;
    private Mat P1;
    private Mat P2;
    private Mat Q;

    private List<Mat> rvecs1;
	private	List<Mat> tvecs1;
    
    public CalibrationParams() {

    }

    public CalibrationParams(CalibrationCreator filter) {
        this.setImageSize(filter.getImagSize());
        this.setIntrinsic1(filter.getIntrinsicMat().clone());
        this.setDistCoeffs1(filter.getDistorsionMat().clone());
		this.setRvecs1(filter.getRvecs());
		this.setTvecs1(filter.getTvecs());
    }

    public CalibrationParams(Size imageSize, List<Mat> rvecs1, List<Mat> tvecs1, Mat intrinsic1, Mat distCoeffs1, Mat p,
    						Mat R, Mat T, Mat E, Mat F) {
        this.setImageSize(imageSize);
        this.setRvecs1(rvecs1);
        this.setTvecs1(tvecs1);
        this.setIntrinsic1(intrinsic1);
        this.setDistCoeffs1(distCoeffs1);
        this.setProjectionMat(p);
        this.setRMat(R);
        this.setTMat(T);
        this.setEMat(E);
        this.setFMat(F);
    }

    public void setStereoParams(CalibrationStereo stereoCalibration) {
        this.setRMat(stereoCalibration.getR());
        this.setTMat(stereoCalibration.getT());
        this.setEMat(stereoCalibration.getE());
        this.setFMat(stereoCalibration.getF());
        this.setR1(stereoCalibration.getR1());
        this.setR2(stereoCalibration.getR2());
        this.setP1(stereoCalibration.getP1());
        this.setP2(stereoCalibration.getP2());
        this.setQ(stereoCalibration.getQ());
        this.setMap1x(stereoCalibration.getMap1x());
        this.setMap1y(stereoCalibration.getMap1y());
        this.setMap2x(stereoCalibration.getMap2x());
        this.setMap2y(stereoCalibration.getMap2y());
    }

	public Size getImageSize() {
        return imageSize;
    }

    public void setImageSize(Size imageSize) {
        this.imageSize = imageSize;
    }

    public List<Mat> getRvecs1() {
        return rvecs1;
    }

    public void setRvecs1(List<Mat> rvecs1) {
        this.rvecs1 = rvecs1;
    }

    public List<Mat> getTvecs1() {
        return tvecs1;
    }

    public void setTvecs1(List<Mat> tvecs1) {
        this.tvecs1 = tvecs1;
    }

    public Mat getIntrinsic1() {
        return intrinsic1;
    }

    public void setIntrinsic1(Mat intrinsic1) {
        this.intrinsic1 = intrinsic1;
    }

    public Mat getDistCoeffs1() {
        return distCoeffs1;
    }

    public void setDistCoeffs1(Mat distCoeffs1) {
        this.distCoeffs1 = distCoeffs1;
    }

    public Mat getProjectionMat() {
        return projectionMat;
    }
    
    public void setProjectionMat(Mat p) {
		this.projectionMat = p;
	}

	public Mat getRMat() {
		return R;
	}

	public void setRMat(Mat r) {
		R = r;
	}

	public Mat getTMat() {
		return T;
	}

	public void setTMat(Mat t) {
		T = t;
	}

	public Mat getEMat() {
		return E;
	}

	public void setEMat(Mat e) {
		E = e;
	}

	public Mat getFMat() {
		return F;
	}

	public void setFMat(Mat f) {
		F = f;
	}

    public Mat getMap1x() {
		return map1x;
	}

	public void setMap1x(Mat map1x) {
		this.map1x = map1x;
	}

	public Mat getMap1y() {
		return map1y;
	}

	public void setMap1y(Mat map1y) {
		this.map1y = map1y;
	}

	public Mat getMap2x() {
		return map2x;
	}

	public void setMap2x(Mat map2x) {
		this.map2x = map2x;
	}

	public Mat getMap2y() {
		return map2y;
	}

	public void setMap2y(Mat map2y) {
		this.map2y = map2y;
	}

	public Mat getR1() {
		return R1;
	}

	public void setR1(Mat r1) {
		R1 = r1;
	}

	public Mat getR2() {
		return R2;
	}

	public void setR2(Mat r2) {
		R2 = r2;
	}

	public Mat getP1() {
		return P1;
	}

	public void setP1(Mat p1) {
		P1 = p1;
	}

	public Mat getP2() {
		return P2;
	}

	public void setP2(Mat p2) {
		P2 = p2;
	}

	public Mat getQ() {
		return Q;
	}

	public void setQ(Mat q) {
		Q = q;
	}
	
	public void setRTCruzada(Mat r, Mat t) {
		this.RCruzada = r;
		this.TCruzada = t;
	}
	public void setRCruzada(Mat r) {
		this.RCruzada = r;
	}
	public void setTCruzada(Mat t) {
		this.TCruzada = t;
	}
	public Mat getRCruzada() {
		return this.RCruzada;
	}
	public Mat getTCruzada() {
		return this.TCruzada;
	}

}
