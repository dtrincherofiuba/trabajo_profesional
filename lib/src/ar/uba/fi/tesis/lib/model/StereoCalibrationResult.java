package ar.uba.fi.tesis.lib.model;

import java.util.ArrayList;
import java.util.List;

import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Size;

public class StereoCalibrationResult {
    public Size imageSize;
    public List<Mat> rvecs1 = new ArrayList<>();
	public	List<Mat> tvecs1 = new ArrayList<>();
    public Mat intrinsic1 = new Mat(3, 3, CvType.CV_64FC1);
    public Mat distCoeffs1 = new Mat();

    public List<Mat> rvecs2 = new ArrayList<>();
	public	List<Mat> tvecs2 = new ArrayList<>();
    public Mat intrinsic2 = new Mat(3, 3, CvType.CV_64FC1);
    public Mat distCoeffs2 = new Mat();
	public Mat R = new Mat();
	public Mat T = new Mat();
	public Mat E = new Mat();
	public Mat F = new Mat();
	
	public Mat R1 = new Mat(3,3, CvType.CV_64FC1);
	public Mat R2 = new Mat(3,3, CvType.CV_64FC1);
	public Mat P1 = new Mat(3,4, CvType.CV_64FC1);
	public Mat P2 = new Mat(3,4, CvType.CV_64FC1);
	public Mat Q = new Mat(4,4, CvType.CV_64FC1);

    public StereoCalibrationResult() {
        intrinsic1.put(0, 0, 1);
		intrinsic1.put(1, 1, 1);

        intrinsic2.put(0, 0, 1);
		intrinsic2.put(1, 1, 1);
    }
}