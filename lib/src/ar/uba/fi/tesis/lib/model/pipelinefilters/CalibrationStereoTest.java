package ar.uba.fi.tesis.lib.model.pipelinefilters;

import java.util.ArrayList;
import java.util.List;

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

import com.thoughtworks.xstream.annotations.XStreamOmitField;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import javafx.beans.property.ObjectProperty;
import javafx.concurrent.Task;
import javafx.scene.image.Image;


public class CalibrationStereoTest {

	private String calibrationVideoFilePath;
	private String calibrationVideoStereoFilePath;
	private boolean calibrated = false;
	private Size imagSize;

	public void setImagSize(Size imagSize) {
		this.imagSize = imagSize;
	}

	Task<Void> calibrationTask;
	
	ObjectProperty<Image>  view;
	ObjectProperty<Image> viewStereo;

	private Mat cameraMatrixLeft;
    private MatOfDouble distCoeffsLeft;
    private Mat cameraMatrixRight;
    private MatOfDouble distCoeffsRight;

    private Mat R;
    private Mat T;
    private Mat E;
    private Mat F;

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
	private final Object lock = new Object(); // Lock object

	public CalibrationStereoTest(ObjectProperty<Image>  view,ObjectProperty<Image>  viewStereo) {
		this.view = view;
		this.viewStereo = viewStereo;
	}

	public void initSettings() {
		Mat newCameraMatrixLeft = Calib3d.getOptimalNewCameraMatrix(cameraMatrixLeft, distCoeffsLeft, imagSize, 1);
		Mat newCameraMatrixRight = Calib3d.getOptimalNewCameraMatrix(cameraMatrixRight, distCoeffsRight, imagSize, 1);

		// Calcular los mapas de remapeo
		Calib3d.initUndistortRectifyMap(cameraMatrixLeft, distCoeffsLeft, R1, newCameraMatrixLeft, imagSize, CvType.CV_32FC1, map1x, map1y);
		Calib3d.initUndistortRectifyMap(cameraMatrixRight, distCoeffsRight, R2, newCameraMatrixRight, imagSize, CvType.CV_32FC1, map2x, map2y);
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

			video.read(frame);
			videoStereo.read(frameStereo);

			if(frame  != null && frameStereo != null) {
				imagSize = frame.size();

				//epipolar(frame, frameStereo);
				Imgproc.remap(frame, frame, map1x, map1y, Imgproc.INTER_LANCZOS4);
				Imgproc.remap(frameStereo, frameStereo, map2x, map2y, Imgproc.INTER_LANCZOS4);
				ImageWrapper wrapper = new ImageWrapper(frame);
				ImageWrapper wrapperStereo = new ImageWrapper(frameStereo);
				updateImageView(wrapper, wrapperStereo);

			}
		}

        // Cerrar los videos
        video.release();
        videoStereo.release();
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

	public void checkCalibration(Mat image, Mat imageStereo) {
		MatOfPoint3f coordinatePoints = new MatOfPoint3f(
            new Point3(0., 0., 0.),  // Origen
            new Point3(1., 0., 0.),  // Eje X
            new Point3(0., 1., 0.),  // Eje Y
            new Point3(0., 0., 1.)   // Eje Z
        );

        // Desplazamiento en Z
        double zShiftValue = 1;  // Suponiendo que _zshift es una variable definida
        Mat zShift = new Mat(1, 3, CvType.CV_64F);
        zShift.put(0, 0, 0, 0, zShiftValue);

		List<Point3> axesPointsList = new ArrayList<>();
        for (Point3 point : coordinatePoints.toList()) {
            axesPointsList.add(new Point3(point.x * 50, point.y * 50, (point.z * 50)+60));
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
		Mat R0 = Mat.zeros(3, 1, CvType.CV_64F); 
		Mat T0 = Mat.zeros(3, 1, CvType.CV_64F);  // Sin traslación para la cámara 0
        Calib3d.projectPoints(objectPoints, R0, T0, cameraMatrixLeft, distCoeffsLeft, imagePointsCamera0);

        // Proyectar los puntos 3D a la cámara 1 usando la matriz de rotación R2 y el vector de traslación T
        Calib3d.projectPoints(objectPoints, R, T, cameraMatrixRight, distCoeffsRight, imagePointsCamera1);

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

	public void epipolar(Mat image, Mat imageStereo) {
		System.out.println("Epipolar");
		Mat gray = new Mat();
		Size size = new Size(8,5);

		MatOfPoint2f imageCorners = new MatOfPoint2f();

		Imgproc.cvtColor(image, gray, Imgproc.COLOR_BGR2GRAY);

		boolean found = Calib3d.findChessboardCorners(gray, size, imageCorners,
				Calib3d.CALIB_CB_ADAPTIVE_THRESH + Calib3d.CALIB_CB_NORMALIZE_IMAGE);

			
		
		if(found) {
			System.out.println("Founded");

			Mat lines = new Mat();

			TermCriteria term = new TermCriteria(TermCriteria.EPS
							| TermCriteria.MAX_ITER, 30, 0.1);
			Imgproc.cornerSubPix(gray, imageCorners, new Size(11, 11),
					new Size(-1, -1), term);
			Calib3d.drawChessboardCorners(image, size, imageCorners,
					found);

			MatOfPoint2f points2 = new MatOfPoint2f();
			
			Calib3d.computeCorrespondEpilines(imageCorners, 1, F, lines);
			System.out.println(lines.dump());
			// Dibuja las líneas epipolares y los puntos en la imagen 2
			Scalar color = new Scalar(0, 255, 0);
			int width = imageStereo.cols();

			for (int i = 0; i < lines.rows(); i++) {
				double[] line = lines.get(i, 0);
				double a = line[0], b = line[1], c = line[2];
	
				if (Math.abs(b) < 1e-6) continue;
	
				Point pt1 = new Point(0, -c / b);
				Point pt2 = new Point(width, -(c + a * width) / b);
	
				Imgproc.line(imageStereo, pt1, pt2, color, 1);
			}
		}
		
		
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

}
