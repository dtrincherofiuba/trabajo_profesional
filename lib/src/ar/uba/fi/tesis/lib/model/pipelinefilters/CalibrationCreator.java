package ar.uba.fi.tesis.lib.model.pipelinefilters;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.SerializationUtils;
import org.opencv.calib3d.Calib3d;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint2f;
import org.opencv.core.MatOfPoint3f;
import org.opencv.core.Point3;
import org.opencv.core.Size;
import org.opencv.core.TermCriteria;
import org.opencv.imgproc.Imgproc;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.thoughtworks.xstream.annotations.XStreamOmitField;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;
import ar.uba.fi.tesis.lib.utils.GraphsUtils;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.concurrent.Task;
import javafx.scene.image.Image;


public class CalibrationCreator extends PipelineFilter {

	private int numCornersHor = 4;
	private int numCornersVer = 4;
	private int boardsNumber = 20;
	private int sizeChessboard = 1;

	private IntegerProperty successes;
	private String calibrationVideoFilePath;
	
	@XStreamOmitField
	private volatile MatOfPoint2f imageCorners = new MatOfPoint2f();

	@XStreamOmitField
	private MatOfPoint3f obj = new MatOfPoint3f();

	@XStreamOmitField //no se necesitan guardar.. esto se usa para sacar el intrinsic final..
	private List<Mat> imagePoints;

	@XStreamOmitField //no se necesitan guardar.. esto se usa para sacar el intrinsic final..
	private List<Mat> objectPoints;

	@XStreamOmitField //parsear mat, usa metodos mattojson y matfromjson
	private Mat intrinsic;

	@XStreamOmitField //parsear mat,usa metodos mattojson y matfromjson
	private Mat distCoeffs;

	@XStreamOmitField
	private List<Mat> rvecs;

	@XStreamOmitField
	private List<Mat> tvecs;

	@XStreamOmitField
	private volatile boolean found;
	private boolean calibrated = false;
	private Size size;
	private Size imagSize;

	@XStreamOmitField
	private volatile Image imageCal;

	@XStreamOmitField
	private final Object lock = new Object(); // Lock object


	public CalibrationCreator() {
		super("Calibration Filter");
		this.successes = new SimpleIntegerProperty(0);
		this.imagePoints = new ArrayList<>();
        this.objectPoints = new ArrayList<>();
		this.intrinsic = new Mat(3, 3, CvType.CV_32F);
		this.distCoeffs = Mat.zeros(5, 1, CvType.CV_32F);
		this.rvecs = new ArrayList<>();
		this.tvecs = new ArrayList<>();
	}

	//constructor que carga de xstream las matrices..
	public CalibrationCreator(Mat intrinsic, Mat dist) {
		this();
		this.intrinsic = intrinsic;
		this.distCoeffs = dist;
	}

	public void initSettings() {
		size = new Size(getNumCornersHor(), getNumCornersVer());
		obj = new MatOfPoint3f();

		List<Point3> points = new ArrayList<>();
		for (int i = 0; i < numCornersVer; i++) {
			for (int j = 0; j < numCornersHor; j++) {
				points.add(new Point3(j * sizeChessboard, i * sizeChessboard, 0.0));
			}
		}
		obj.fromList(points);

		/*for (int i = 0; i < numCornersVer; i++) {
			for (int j = 0; j < numCornersHor; j++) {
				obj.push_back(new MatOfPoint3f(new Point3(j * sizeChessboard, i * sizeChessboard, 0.0)));
			}
		}*/
	}

	@Override
	protected void doApplyFilter(ImageWrapper image) {
		synchronized (lock) {
				Mat gray = new Mat();

				imageCorners = new MatOfPoint2f();

				Imgproc.cvtColor(image.getImage(), gray, Imgproc.COLOR_BGR2GRAY);

				found = Calib3d.findChessboardCorners(gray, size, imageCorners,
				Calib3d.CALIB_CB_ADAPTIVE_THRESH + Calib3d.CALIB_CB_NORMALIZE_IMAGE); // + Calib3d.CALIB_CB_FAST_CHECK); //fast_check

				if(found) {
					//boolean found = Calib3d.findCirclesGrid(image.getImage(), size, imageCorners, Calib3d.CALIB_CB_ASYMMETRIC_GRID);
					imageCal = image.matToImage();

					TermCriteria term = new TermCriteria(TermCriteria.EPS
							| TermCriteria.MAX_ITER, 30, 0.1);
					Imgproc.cornerSubPix(gray, imageCorners, new Size(11, 11),
							new Size(-1, -1), term);
					Calib3d.drawChessboardCorners(image.getImage(), size, imageCorners,
							found);
				}
		}

		if(calibrated) {
			Mat newCameraMatrix = Calib3d.getOptimalNewCameraMatrix(intrinsic, distCoeffs, image.getImage().size(), 1);

			Calib3d.undistort(image.clone().getImage(), image.getImage(), intrinsic, distCoeffs, newCameraMatrix);
			Imgproc.cvtColor(image.getImage(), image.getImage(), Imgproc.COLOR_BGR2GRAY);
		}
	}

	public synchronized  boolean takeSnapShot() {
		synchronized (lock) {
			if (this.found) {
				MatOfPoint2f localImageCorners = new MatOfPoint2f(imageCorners.clone());
				// save all the needed values
				this.imagePoints.add(localImageCorners);
				this.objectPoints.add(obj);

				String fileName = "camera" + String.valueOf(this.getSuccesses().get() + ".png");

				this.setSuccesses(this.getSuccesses().get() + 1);

				GraphsUtils.saveImage(imageCal, "cal/", fileName);
				return true;
			}
		}
		 return false;
	}

	public void calibrateCamera() {
		// init needed variables according to OpenCV docs
		//intrinsic.put(0, 0, 1);
		//intrinsic.put(1, 1, 1);

		Calib3d.calibrateCamera(objectPoints, imagePoints, getSourceImage().getImage().size(),
				intrinsic, distCoeffs, rvecs, tvecs);
		
		this.calibrated = true;
	}

	//TODO LIBERAR MEMORIA AL CERRA VENTANA
	public void calibrateCameraInBackground(DoubleProperty result) {
		// Create a Task to perform the calibration
		Task<Double> calibrationTask = new Task<Double>() {
			@Override
			protected Double call() throws Exception {
				// init needed variables according to OpenCV docs
				//intrinsic.put(0, 0, 1);
				//intrinsic.put(1, 1, 1);
				
				double rms = Calib3d.calibrateCamera(CalibrationCreator.this.objectPoints, 
						CalibrationCreator.this.imagePoints, getSourceImage().getImage().size(),
						intrinsic, distCoeffs, rvecs, tvecs);
				
				imagSize = getSourceImage().getImage().size();
				if(rms < 1) 
					CalibrationCreator.this.calibrated = true;

				System.err.println("Intrinsic" + intrinsic.dump());
				System.err.println("distCoeffs" + distCoeffs.dump());


				return rms;
			}
		};

		// Handle the result of the calibration
		calibrationTask.setOnSucceeded(event -> {
			double rms = calibrationTask.getValue();
			System.out.println("Calibration completed. RMS error: " + rms);
			result.setValue(rms);
		});

		calibrationTask.setOnFailed(event -> {
			Throwable exception = calibrationTask.getException();
			result.setValue(Double.POSITIVE_INFINITY);
		});

		// Run the task in a background thread
		Thread calibrationThread = new Thread(calibrationTask);
		calibrationThread.setDaemon(true); // Ensure the thread does not prevent application exit
		calibrationThread.start();
	}

	public int getNumCornersHor() {
		return numCornersHor;
	}

	public void setNumCornersHor(int numCornersHor) {
		this.numCornersHor = numCornersHor;
	}

	public int getNumCornersVer() {
		return numCornersVer;
	}

	public void setNumCornersVer(int numCornersVer) {
		this.numCornersVer = numCornersVer;
	}

	public int getBoardsNumber() {
		return boardsNumber;
	}

	public void setBoardsNumber(int boardsNumber) {
		this.boardsNumber = boardsNumber;
	}

	public int getSizeChessboard() {
		return sizeChessboard;
	}

	public void setSizeChessboard(int sizeChessboard) {
		this.sizeChessboard = sizeChessboard;
	}

	public IntegerProperty getSuccesses() {
		return successes;
	}

	public void setSuccesses(int successes) {
		this.successes.set(successes);
	}
	
	public boolean isCalibrated() {
		return calibrated;
	}
	
	public void setCalibrated(boolean calibrated) {
		this.calibrated=calibrated;
	}

	public Size getImagSize() {
		return imagSize;
	}

	public Mat getDistorsionMat() {
		return this.distCoeffs;		
	}
	public Mat getIntrinsicMat() {
		return this.intrinsic;		
	}
	public void setDistorsionMat(Mat dist) {
		this.distCoeffs = dist;		
	}
	public void setIntrinsicMat(Mat intrinsic) {
		this.intrinsic = intrinsic;		
	}

	public List<Mat> getRvecs() {
		return rvecs;
	}

	public List<Mat> getTvecs() {
		return tvecs;
	}
	
	public String getVideoFilePath() {
		return this.calibrationVideoFilePath;		
	}
	
	public void setVideoFilePath(String absolutePath) {
		this.calibrationVideoFilePath = absolutePath;
	}

	public CalibrationParams getCalibrationParams() {
		return new CalibrationParams(this);
	}
	
	public void reset() {
		setSuccesses(0);
		this.calibrated = false;
		this.objectPoints.clear();
		this.imagePoints.clear();
		this.imagePoints = new ArrayList<>();
        this.objectPoints = new ArrayList<>();
		this.intrinsic = new Mat(3, 3, CvType.CV_32FC1);
		this.distCoeffs = new Mat();
	}
}
