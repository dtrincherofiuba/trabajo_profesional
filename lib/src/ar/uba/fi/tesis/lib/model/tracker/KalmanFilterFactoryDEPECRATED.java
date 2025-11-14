package ar.uba.fi.tesis.lib.model.tracker;

import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Scalar;
import org.opencv.video.KalmanFilter;

import javafx.scene.control.skin.MenuBarSkin;


public class KalmanFilterFactoryDEPECRATED {
    
    private static int stateSize = 6; //[x,y,vx,vy]
    private static int measSize = 4; //[zx,zy]
    private static int contrSize = 0;
	private static double noise = 0.5;

	public static KalmanFilter createKalmanFilter(long x, long y, double speedX, double speedY) {

		KalmanFilter kalman = new KalmanFilter(stateSize, measSize, contrSize, CvType.CV_32F);

        Mat transitionMatrix = new Mat(stateSize, stateSize, CvType.CV_32F, new Scalar(0));
		float[] tM = { 
			    1, 0, 1, 0, 0, 0, 
			    0, 1, 0, 1, 0, 0,
			    0, 0, 1, 0, 1, 0, 
			    0, 0, 0, 1, 0, 1,
			    0, 0, 0, 0, 1, 0,
				0, 0, 0, 0, 0, 1} ;
		transitionMatrix.put(0,0,tM);
		kalman.set_transitionMatrix(transitionMatrix);
		
        Mat measurmentMatrix = new Mat(measSize, stateSize, CvType.CV_32F, new Scalar(0));
		float[] mM = { 
			1, 0, 0, 0, 0, 0, 
			0, 1, 0, 0, 0, 0, 
			0, 0, 1, 0, 0, 0,
			0, 0, 0, 1, 0, 0} ;
		
		measurmentMatrix.put(0,0,mM);

		// variables medidas x variables de estado
		//kalman.set_measurementMatrix(Mat.eye(measSize,stateSize, CvType.CV_32F));
		kalman.set_measurementMatrix(measurmentMatrix);

		Mat statePre = new Mat(stateSize, 1, CvType.CV_32F, new Scalar(0));
		statePre.put(0, 0, x);
		statePre.put(1, 0, y);
		statePre.put(2, 0, speedX);
		statePre.put(3, 0, speedY);
		kalman.set_statePre(statePre);

		kalman.set_statePost(statePre);

		Mat processNoiseCov = Mat.eye(stateSize, stateSize, CvType.CV_32F);
		processNoiseCov = processNoiseCov.mul(processNoiseCov, noise);
		kalman.set_processNoiseCov(processNoiseCov);

        return kalman;
    }

	public static Mat getMeasurement(long x, long y, double speedX, double speedY) {
		Mat measurement = new Mat(measSize, 1, CvType.CV_32F, new Scalar(0));
		measurement.put(0, 0, x);
		measurement.put(1, 0, y);
		measurement.put(2, 0, speedX);
		measurement.put(3, 0, speedY);

		return measurement;
	}

}
