package ar.uba.fi.tesis.lib.model.pipelinefilters;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.SerializationUtils;
import org.opencv.calib3d.Calib3d;
import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfDouble;
import org.opencv.core.MatOfPoint2f;
import org.opencv.core.MatOfPoint3f;
import org.opencv.core.Point;
import org.opencv.core.Point3;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.core.TermCriteria;
import org.opencv.imgproc.Imgproc;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.thoughtworks.xstream.annotations.XStreamOmitField;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.utils.GraphsUtils;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.concurrent.Task;
import javafx.scene.image.Image;


public class CalibrationStereo {

	private int numCornersHor = 4;
	private int numCornersVer = 4;
	private int boardsNumber = 20;
	private IntegerProperty successes;
	private String calibrationVideoFilePath;
	private String calibrationVideoStereoFilePath;
	
	@XStreamOmitField
	private volatile MatOfPoint2f imageCorners = new MatOfPoint2f();
	@XStreamOmitField
	private volatile MatOfPoint2f imageCornersStereo = new MatOfPoint2f();
	@XStreamOmitField
	private MatOfPoint3f obj = new MatOfPoint3f();

	@XStreamOmitField //no se necesitan guardar.. esto se usa para sacar el intrinsic final..
	private List<Mat> imagePoints;
	@XStreamOmitField
	private List<Mat> imagePointsStereo;
	@XStreamOmitField //no se necesitan guardar.. esto se usa para sacar el intrinsic final..
	private List<Mat> objectPoints;

	@XStreamOmitField
	private volatile boolean found;
	private volatile boolean foundStereo;

	private boolean calibrated = false;
	private Size size;
	private Size imagSize;

	@XStreamOmitField
	Task<Void> calibrationTask;
	
	@XStreamOmitField
	ObjectProperty<Image>  view;
	@XStreamOmitField
	ObjectProperty<Image> viewStereo;

	@XStreamOmitField
	private Mat cameraMatrixLeft;
	@XStreamOmitField
    private MatOfDouble distCoeffsLeft;
	@XStreamOmitField
    private Mat cameraMatrixRight;
	@XStreamOmitField
    private MatOfDouble distCoeffsRight;

    private Mat R = new Mat(3, 3, CvType.CV_32F);
    private Mat T = new Mat(3, 1, CvType.CV_32F);
    private Mat E = new Mat(3, 3, CvType.CV_32F);
    private Mat F = new Mat(3, 3, CvType.CV_32F);

	private Mat map1x = new Mat();
	private Mat map1y = new Mat();
	private Mat map2x = new Mat();
	private Mat map2y = new Mat();

	private Mat R1 = new Mat();
	private Mat R2 = new Mat();
	private Mat P1 = new Mat();
	private Mat P2 = new Mat();
	private Mat Q = new Mat();

	@XStreamOmitField
	private volatile Mat imageLeft;
	@XStreamOmitField
	private volatile Mat imageRight;

	@XStreamOmitField
	private final Object lock = new Object(); // Lock object

	public CalibrationStereo(ObjectProperty<Image>  view,ObjectProperty<Image>  viewStereo) {
		this.successes = new SimpleIntegerProperty(0);
		this.imagePoints = new ArrayList<>();
		this.imagePointsStereo = new ArrayList<>();
        this.objectPoints = new ArrayList<>();

		this.view = view;
		this.viewStereo = viewStereo;
		initSettings();
	}

	public void initSettings() {
		size = new Size(getNumCornersHor(), getNumCornersVer());
		
		int numSquares = (this.getNumCornersHor()) * (this.getNumCornersVer());
		obj = new MatOfPoint3f();

		for (int i = 0; i < numCornersVer; i++) {
			for (int j = 0; j < numCornersHor; j++) {
				obj.push_back(new MatOfPoint3f(new Point3(j * 1, i * 1, 0.0)));
			}
		}

		//for (int j = 0; j < numSquares; j++)
		//	obj.push_back(new MatOfPoint3f(new Point3(j / this.getNumCornersHor(), j
		//			% this.getNumCornersVer(), 0.0f))); //?? puntos: (0-4)x, (0-4)y - para tablero 6x4? 

	}

	public void start() {
		if(calibrationTask != null) {
			calibrationTask.cancel();
			calibrationTask = null;
		}

		calibrationTask = new Task<>() {
            @Override
            protected Void call() {
                calibrateStereo();
                return null;
            }
        };

        // Ejecutar el task en un hilo separado
        new Thread(calibrationTask).start();
	}

	private void calibrateStereo() {
        // Abrir los videos
        VideoCapture video = new VideoCapture(calibrationVideoFilePath);
        VideoCapture videoStereo = new VideoCapture(calibrationVideoStereoFilePath);

        if (!video.isOpened() || !videoStereo.isOpened()) {
            return;
        }

		while(!Thread.currentThread().isInterrupted()) {
			
			Mat frame = new Mat();
			Mat frameStereo = new Mat();

			boolean videoReadSuccess = video.read(frame);
			boolean videoStereoReadSuccess = videoStereo.read(frameStereo);

			if (!videoReadSuccess || !videoStereoReadSuccess) {
				// Restart videos if frames can't be read
				video.set(Videoio.CAP_PROP_POS_FRAMES, 0);
				videoStereo.set(Videoio.CAP_PROP_POS_FRAMES, 0);
				continue;
			}

			if(frame  != null && frameStereo != null) {
				imagSize = frame.size();

				ImageWrapper wrapper = new ImageWrapper(frame);
				ImageWrapper wrapperStereo = new ImageWrapper(frameStereo);

				detectFrames(frame,frameStereo);

				updateImageView(wrapper, wrapperStereo);

			}
		}

        // Cerrar los videos
        video.release();
        videoStereo.release();
    }

	protected void detectFrames(Mat image, Mat imageStereo) {
		synchronized (lock) {
				Mat gray = new Mat();
				Mat grayStereo = new Mat();

				imageCorners = new MatOfPoint2f();
				imageCornersStereo = new MatOfPoint2f();

				Imgproc.cvtColor(image, gray, Imgproc.COLOR_BGR2GRAY);
				Imgproc.cvtColor(imageStereo, grayStereo, Imgproc.COLOR_BGR2GRAY);

				found = Calib3d.findChessboardCorners(gray, size, imageCorners,
				Calib3d.CALIB_CB_ADAPTIVE_THRESH + Calib3d.CALIB_CB_NORMALIZE_IMAGE); // + Calib3d.CALIB_CB_FAST_CHECK); //fast_check
				foundStereo = Calib3d.findChessboardCorners(grayStereo, size, imageCornersStereo,
				Calib3d.CALIB_CB_ADAPTIVE_THRESH + Calib3d.CALIB_CB_NORMALIZE_IMAGE);
				
				if(found && foundStereo) {
					imageLeft = image;
					imageRight = imageStereo;

					TermCriteria term = new TermCriteria(TermCriteria.EPS
							| TermCriteria.MAX_ITER, 30, 0.1);
					Imgproc.cornerSubPix(gray, imageCorners, new Size(11, 11),
							new Size(-1, -1), term);
					Imgproc.cornerSubPix(grayStereo, imageCornersStereo, new Size(11, 11),
							new Size(-1, -1), term);
					Calib3d.drawChessboardCorners(image, size, imageCorners,
							found);
					Calib3d.drawChessboardCorners(imageStereo, size, imageCornersStereo,
							found);
				}

				if(calibrated) {
					//checkCalibration(image, imageStereo);
					Imgproc.remap(image, image, map1x, map1y, Imgproc.INTER_LANCZOS4);
					Imgproc.remap(imageStereo, imageStereo, map2x, map2y, Imgproc.INTER_LANCZOS4);
				}
				
				ImageWrapper wrapper = new ImageWrapper(image);
				ImageWrapper wrapperStereo = new ImageWrapper(imageStereo);
				updateImageView(wrapper, wrapperStereo);
		}
	}

	public synchronized  boolean takeSnapShot() {
		synchronized (lock) {
			if (this.found && this.foundStereo) {
				MatOfPoint2f localImageCorners = new MatOfPoint2f(imageCorners.clone());
				MatOfPoint2f localImageCornersStereo = new MatOfPoint2f(imageCornersStereo.clone());

				// save all the needed values
				this.imagePoints.add(localImageCorners);
				this.imagePointsStereo.add(localImageCornersStereo);
				this.objectPoints.add(obj);

				String leftImageName = "cameraLeft" + String.valueOf(this.getSuccesses().get() + 1) + ".png";
				String rightImageName = "cameraRight" + String.valueOf(this.getSuccesses().get() + 1) + ".png";

				this.setSuccesses(this.getSuccesses().get() + 1);

				GraphsUtils.saveMatAsPng(imageLeft, "cal_stereo/left/", leftImageName);
				GraphsUtils.saveMatAsPng(imageRight, "cal_stereo/right/", rightImageName);

				return true;
			}
		}
		 return false;
	}

	public void pause() {
		if (this.calibrationTask != null && !this.calibrationTask.isCancelled()) {
			this.calibrationTask.cancel(true);
		}
	
		this.calibrationTask = null;
	}

	private void updateImageView(ImageWrapper image, ImageWrapper imageStereo) {
        if (image != null && imageStereo != null) {
            //javafx.application.Platform.runLater(() -> {
				view.set(image.matToImage());
				viewStereo.set(imageStereo.matToImage());
			//});
        }
    }

	//TODO LIBERAR MEMORIA AL CERRA VENTANA
	public void calibrateCameraInBackground(DoubleProperty result) {
		// Create a Task to perform the calibration
		Task<Double> calibrationTask = new Task<Double>() {
			@Override
			protected Double call() throws Exception {
				// init needed variables according to OpenCV docs
				R = new Mat();
				T = new Mat();
				E = new Mat();
				F = new Mat();
		
				double rms = Calib3d.stereoCalibrate(objectPoints, imagePoints, imagePointsStereo,
						cameraMatrixLeft, distCoeffsLeft,
						cameraMatrixRight, distCoeffsRight,
						imagSize, R, T, E, F,
						Calib3d.CALIB_FIX_INTRINSIC,
						new TermCriteria(TermCriteria.MAX_ITER + TermCriteria.EPS, 30, 0.001));
		
				calibrated = true;
				System.out.println("Stereo RMS error: " + rms);
				System.out.println("R" + R.dump());
				System.out.println("T" + T.dump());
				System.out.println("E" + E.dump());
				System.out.println("F" + F.dump());
				

				map1x = new Mat();
				map1y = new Mat();
				map2x = new Mat();
				map2y = new Mat();
				R1 = new Mat();
				R2 = new Mat();
				P1 = new Mat();
				P2 = new Mat();
				Q = new Mat();

				Calib3d.stereoRectify(cameraMatrixLeft, distCoeffsLeft,
										  cameraMatrixRight, distCoeffsRight,
										  imagSize, R, T,
										  R1, R2, P1, P2, Q,
										  Calib3d.CALIB_ZERO_DISPARITY, -1, imagSize, null, null);

				Mat newCameraMatrixLeft = Calib3d.getOptimalNewCameraMatrix(cameraMatrixLeft, distCoeffsLeft, imagSize, 1);
				Mat newCameraMatrixRight = Calib3d.getOptimalNewCameraMatrix(cameraMatrixRight, distCoeffsRight, imagSize, 1);

				// Calcular los mapas de remapeo
				Calib3d.initUndistortRectifyMap(cameraMatrixLeft, distCoeffsLeft, R1, newCameraMatrixLeft, imagSize, CvType.CV_32FC1, map1x, map1y);
				Calib3d.initUndistortRectifyMap(cameraMatrixRight, distCoeffsRight, R2, newCameraMatrixRight, imagSize, CvType.CV_32FC1, map2x, map2y);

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
			calibrationTask.getException().printStackTrace();
			result.setValue(Double.POSITIVE_INFINITY);
		});

		// Run the task in a background thread
		Thread calibrationThread = new Thread(calibrationTask);
		calibrationThread.setDaemon(true); // Ensure the thread does not prevent application exit
		calibrationThread.start();
	}

	public void checkCalibration(Mat image, Mat imageStereo) {
		MatOfPoint3f coordinatePoints = new MatOfPoint3f(
            new Point3(0., 0., 0.),  // Origen
            new Point3(1., 0., 0.),  // Eje X
            new Point3(0., 1., 0.),  // Eje Y
            new Point3(0., 0., 1.)   // Eje Z
        );

        // Desplazamiento en Z
        double zShiftValue = 60;  // Suponiendo que _zshift es una variable definida
        Mat zShift = new Mat(1, 3, CvType.CV_64F);
        zShift.put(0, 0, 0, 0, zShiftValue);

		List<Point3> axesPointsList = new ArrayList<>();
        for (Point3 point : coordinatePoints.toList()) {
            axesPointsList.add(new Point3(point.x * 5, point.y * 5, point.z * 5));
        }

		Scalar[] colors = {
            new Scalar(0, 0, 255),  // Rojo para el eje Z
            new Scalar(0, 255, 0),  // Verde para el eje Y
            new Scalar(255, 0, 0)   // Azul para el eje X


        };

		MatOfPoint3f objectPoints = new MatOfPoint3f();
        objectPoints.fromList(axesPointsList);
        
		MatOfPoint2f imagePointsCamera0 = new MatOfPoint2f();
        MatOfPoint2f imagePointsCamera1 = new MatOfPoint2f();

        // Proyectar los puntos 3D a la cámara 0
		Mat T0 = Mat.zeros(3, 1, CvType.CV_64F);  // Sin traslación para la cámara 0
        Calib3d.projectPoints(objectPoints, R1, T, cameraMatrixLeft, distCoeffsLeft, imagePointsCamera0);

        // Proyectar los puntos 3D a la cámara 1 usando la matriz de rotación R2 y el vector de traslación T
        Calib3d.projectPoints(objectPoints, R2, T, cameraMatrixRight, distCoeffsRight, imagePointsCamera1);

        // Convertir los puntos proyectados a listas para su uso posterior
        List<Point> pixelPointsCamera0 = imagePointsCamera0.toList();
        List<Point> pixelPointsCamera1 = imagePointsCamera1.toList();

		Point origin0 = pixelPointsCamera0.get(0);
		for (int i = 1; i < pixelPointsCamera0.size(); i++) {
			Imgproc.line(image, origin0, pixelPointsCamera0.get(i), colors[i - 1], 2);
		}

		// Dibujar las proyecciones en la cámara 1
		Point origin1 = pixelPointsCamera1.get(0);
		for (int i = 1; i < pixelPointsCamera1.size(); i++) {
			Imgproc.line(imageStereo, origin1, pixelPointsCamera1.get(i), colors[i - 1], 2);
		}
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
	
	public void setCameraMatrix(Mat cameraMatrix) {
		this.cameraMatrixLeft = cameraMatrix;
	}
	public void setCameraMatrixStereo(Mat cameraMatrixStereo) {
		this.cameraMatrixRight = cameraMatrixStereo;
	}

	public void setCameraDistorsion(Mat cameraDist) {
		// Crear un MatOfDouble vacío
		MatOfDouble matOfDouble = new MatOfDouble();

		// Extraer los datos del Mat original y pasarlos al MatOfDouble
		double[] data = new double[(int) (cameraDist.total() * cameraDist.channels())];
		cameraDist.get(0, 0, data);
		matOfDouble.fromArray(data);

		this.distCoeffsLeft = matOfDouble;
	}
	public void setCameraDistorsionStereo(Mat cameraDist) {
		// Crear un MatOfDouble vacío
		MatOfDouble matOfDouble = new MatOfDouble();

		// Extraer los datos del Mat original y pasarlos al MatOfDouble
		double[] data = new double[(int) (cameraDist.total() * cameraDist.channels())];
		cameraDist.get(0, 0, data);
		matOfDouble.fromArray(data);

		this.distCoeffsRight = matOfDouble;
	}
	
	public String getVideoFilePath() {
		return this.calibrationVideoFilePath;		
	}
	
	public void setVideoFilePath(String absolutePath) {
		this.calibrationVideoFilePath = absolutePath;
	}
	public void setVideoFilePathStereo(String absolutePathStereo) {
		this.calibrationVideoStereoFilePath = absolutePathStereo;
	}

	public Mat getR() {
		return R;
	}

	public void setR(Mat r) {
		R = r;
	}

	public Mat getT() {
		return T;
	}

	public void setT(Mat t) {
		T = t;
	}

	public Mat getE() {
		return E;
	}

	public void setE(Mat e) {
		E = e;
	}

	public Mat getF() {
		return F;
	}

	public void setF(Mat f) {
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

	public void reset() {
		setSuccesses(0);
		this.calibrated = false;
		this.objectPoints.clear();
		this.imagePoints.clear();
		this.imagePointsStereo.clear();
		this.imagePoints = new ArrayList<>();
		this.imagePointsStereo = new ArrayList<>();
        this.objectPoints = new ArrayList<>();
	}
	
	public static String matToJson(Mat mat){
	    JsonObject obj = new JsonObject();

	    if(mat.isContinuous()){
	        int cols = mat.cols();
	        int rows = mat.rows();
	        int elemSize = (int) mat.elemSize();
	        int type = mat.type();

	        obj.addProperty("rows", rows);
	        obj.addProperty("cols", cols);
	        obj.addProperty("type", type);

	        // We cannot set binary data to a json object, so:
	        // Encoding data byte array to Base64.
	        String dataString;

	        if( type == CvType.CV_32S || type == CvType.CV_32SC2 || type == CvType.CV_32SC3 || type == CvType.CV_16S) {
	            int[] data = new int[cols * rows * elemSize];
	            mat.get(0, 0, data);
	            dataString = new String(Base64.encodeBase64(SerializationUtils.serialize(data)));
	        }
	        else if( type == CvType.CV_32F || type == CvType.CV_32FC2) {
	            float[] data = new float[cols * rows * elemSize];
	            mat.get(0, 0, data);
	            dataString = new String(Base64.encodeBase64(SerializationUtils.serialize(data)));
	        }
	        else if( type == CvType.CV_64F || type == CvType.CV_64FC2) {
	            double[] data = new double[cols * rows * elemSize];
	            mat.get(0, 0, data);
	            dataString = new String(Base64.encodeBase64(SerializationUtils.serialize(data)));
	        }
	        else if( type == CvType.CV_8U ) {
	            byte[] data = new byte[cols * rows * elemSize];
	            mat.get(0, 0, data);
	            dataString = new String(Base64.encodeBase64(data));
	        }
	        else {

	            throw new UnsupportedOperationException("unknown type");
	        }
	        obj.addProperty("data", dataString);

	        Gson gson = new Gson();
	        String json = gson.toJson(obj);

	        return json;
	    } else {
	        System.out.println("Mat not continuous.");
	    }
	    return "{}";
	}

	public static Mat matFromJson(String json)
	{
	    JsonParser parser = new JsonParser();
	    JsonObject JsonObject = parser.parse(json).getAsJsonObject();

	    int rows = JsonObject.get("rows").getAsInt();
	    int cols = JsonObject.get("cols").getAsInt();
	    int type = JsonObject.get("type").getAsInt();

	    Mat mat = new Mat(rows, cols, type);

	    String dataString = JsonObject.get("data").getAsString();
	    if( type == CvType.CV_32S || type == CvType.CV_32SC2 || type == CvType.CV_32SC3 || type == CvType.CV_16S) {
	        int[] data = (int[]) SerializationUtils.deserialize(Base64.decodeBase64(dataString.getBytes()));
	        mat.put(0, 0, data);
	    }
	    else if( type == CvType.CV_32F || type == CvType.CV_32FC2) {
	        float[] data = (float[]) SerializationUtils.deserialize(Base64.decodeBase64(dataString.getBytes()));
	        mat.put(0, 0, data);
	    }
	    else if( type == CvType.CV_64F || type == CvType.CV_64FC2) {
	        double[] data = (double[]) SerializationUtils.deserialize(Base64.decodeBase64(dataString.getBytes()));
	        mat.put(0, 0, data);
	    }
	    else if( type == CvType.CV_8U ) {
	        byte[] data = Base64.decodeBase64(dataString.getBytes());
	        mat.put(0, 0, data);
	    }
	    else {
	        throw new UnsupportedOperationException("unknown type");
	    }
	    return mat;
	}
}
