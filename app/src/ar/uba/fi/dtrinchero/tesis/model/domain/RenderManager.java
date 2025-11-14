package ar.uba.fi.dtrinchero.tesis.model.domain;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import org.opencv.calib3d.Calib3d;
import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint2f;
import org.opencv.core.Point;
import org.opencv.core.Point3;
import org.opencv.core.Size;
import org.opencv.core.Scalar;
import org.opencv.utils.Converters;

import com.thoughtworks.xstream.annotations.XStreamOmitField;

import ar.uba.fi.dtrinchero.tesis.model.domain.Project.CameraType;
import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.model.Marker.MarkerName;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationParams;
import ar.uba.fi.tesis.lib.model.tracker.BundleAdjustment;
import ar.uba.fi.tesis.lib.model.tracker.BundleAdjustmentV2;
import ar.uba.fi.tesis.lib.model.tracker.BundleAdjustmentV3;
import ar.uba.fi.tesis.lib.model.tracker.BundleAdjustmentV4;
import ar.uba.fi.tesis.lib.model.tracker.BundleAdjustmentV5;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Task;
import org.opencv.core.TermCriteria;
import org.opencv.imgproc.Imgproc;


public class RenderManager extends Task<RenderResult> {
	
	private String pathFilesTriangulated;
	
	private List<String> triangulatedFiles = new ArrayList<String>();
	@XStreamOmitField
	private HashMap<Integer,Mat> markers3d = new HashMap<Integer,Mat>();
	//@XStreamOmitField
	private BooleanProperty triangulated = new SimpleBooleanProperty(false);

	private List<VideoTrack> videoTracks;

	private double posCaderaXLeft;
	private double posCaderaXRight;
	private double offsetXLeft;
	private double offsetXRight;
	private double posCaderaYLeft;
	private double posCaderaYRight;
	private double offsetYLeft;
	private double offsetYRight;
	private double offsetX3d;
	private double offsetY3d;
	private double offsetZ3d;
	
	private Mat P1;
	private Mat P2;
	private Mat map1x;
	private Mat map1y;
	private Mat map2x;
	private Mat map2y;
	
	public Boolean isTriangulated3d() {
		return triangulated.get();
	}

	private void setTriangulated(Boolean value) {
		this.triangulated.set(value);
	}
	

	// el render manager guarda la informacion resultado del renderizado. 
	// posiciones3d y datos finales (angulos). 
	public RenderManager(String projectName, List<VideoTrack> videoTracks) {
		//this.pathFilesTriangulated = ".."+File.separator+ projectName +File.separator+"triangulated";
		this.pathFilesTriangulated = projectName +File.separator+"triangulated";
		
		File path = new File(this.pathFilesTriangulated);
		File[] markers3d_files = path.listFiles(new FilenameFilter() {
		    @Override
		    public boolean accept(File path, String name) {
		        return name.endsWith("__3d.csv") && name.startsWith("marker_");
		    }
		}); //patron 'marker_*__3d.csv'
		
		// unir posicion de caderas de primer frame.. se calcula el offset en loadMarkers..
		this.posCaderaXLeft = 0;
		this.posCaderaXRight = 0;
		this.posCaderaYLeft = 0;
		this.posCaderaYRight = 0;
		this.offsetXLeft = 0;
		this.offsetYLeft = 0;
		this.offsetXRight = 0;
		this.offsetYRight = 0;
		this.offsetX3d = 0;
		this.offsetY3d = 0;
		this.offsetZ3d = 0;
        
		
		if(markers3d_files !=null && markers3d_files.length > 4) {
			for(File file : markers3d_files) {
				this.triangulatedFiles.add(file.getAbsolutePath());	
			}
			
			this.setTriangulated(true);
		}
        Console.log("Carga de archivos a renderizar..");
        this.videoTracks = videoTracks;
		
	}

	public void process() {
		// Triangulo todos los videos para calcular la informacion a exportar, 
		// angulos y posiciones 3d.
		// 1. triangulacion
		if(this.isTriangulated3d() )
		{
			Console.log("carga de archivos triangulados..");
			this.updateMessage("Estado: Se cargan archivos de triangulacion.");
			this.loadTriangulatedFiles();
			this.updateProgress(90, 100);
	        this.updateMessage("Estado: Archivos de triangulado 3d cargados con exito.");
			return ;
		}
		// no estan cargadas las posiciones de los archivos.. 
		if (videoTracks.size() == 1) {
			this.updateProgress(0, 100);
	        this.updateMessage("Estado: Simulacion de 1 camara..");
			this.triangulate2dCamera();
		}
		// se cargan las posiciones 3d de todos los marcadores en markers3d.
		// 2 o 4 camaras..
		else {
	        this.updateProgress(0, 100);
	        this.updateMessage("Estado: Triangulacion de 1 par de videos..");
	
	        this.calculateOffset();
	        //this.calculateOffset();
	        Console.log("Triangulacion de 1 par de videos..");
	        
	        this.P1 = videoTracks.get(0).getCalibration().getP1();
			this.P2 = videoTracks.get(0).getCalibration().getP2();
			this.triangulate3d(videoTracks.get(0), videoTracks.get(1), 0);
			
			Console.log(videoTracks.get(0).getCameraType().toString());
			if(videoTracks.size() == 4) {
	            Console.log("Triangulacion de 2do par de videos..");
	            
				this.updateProgress(30, 100);
		        this.updateMessage("Estado: Triangulacion de 2do par de videos..");

				Console.log(videoTracks.get(2).getCameraType().toString());

		        this.triangulate3d(videoTracks.get(2), videoTracks.get(3), 2);
			}
		}
		this.setTriangulated(true);
		
		// markerid => map points.
		// guardo archivos 3d..
		this.updateProgress(80, 100);
		this.updateMessage("Estado: Guardando marcadores en 3d..");
		Console.log("Guardo archivos triangulados del proyecto.");
		this.saveTriangulatedFiles();
	}
	
	void calibratePerfil(VideoTrack trackLeft, VideoTrack trackRight) {
		List<Point> objsLeft = new ArrayList<Point>();
		List<Point> objsRight = new ArrayList<Point>();
		
		for (String leftFileName: trackLeft.getProcessedFiles() )
		{
			String lName = leftFileName.substring(leftFileName.lastIndexOf(File.separator)+1 );
			String markernameStr = lName.substring(lName.indexOf("_")+1, lName.indexOf("__"));
			MarkerName markerName = MarkerName.getIdFromName(markernameStr);
			// cargo mismo marker de la otra camara..
			String rightFileName = this.getFileNameFromMarker(markernameStr, trackRight.getProcessedFiles());
			//leo filas de los archivos y triangulo directo..
			List<Point> recordsLeft = this.loadMarkersFile(leftFileName, trackLeft.getCalibration().getImageSize(), trackLeft.getCameraType() ); 
			List<Point> recordsRight = this.loadMarkersFile(rightFileName, trackRight.getCalibration().getImageSize(), trackRight.getCameraType() );		
			
			if( recordsLeft.size()!= recordsRight.size() ) {
				//error de puntos registrados..
				Console.log("la cantidad de cuadros para el marcador "+ markernameStr +" difiere entre ambas camaras.");
				int diff = recordsLeft.size() - recordsRight.size(); //numero positivo o negativo. si da positivo es que el corto es derecho. si da negativo es que el corto es el izquierdo
				List<Point> records; 
				if(diff > 0)
					records = recordsLeft;
				else
					records = recordsRight;
	
				for(int i=0; i < Math.abs(diff); i++) {
					records.remove(records.size() - 1 -i);
				}
				Console.log("Cantidad de cuadros corregida:" + String.valueOf(recordsLeft.size() - recordsRight.size()));
			}
			objsLeft.addAll(recordsLeft);
			objsRight.addAll(recordsRight);
		}
		MatOfPoint2f matPointsLeft = new MatOfPoint2f();
        MatOfPoint2f matPointsRight = new MatOfPoint2f();
        matPointsLeft.fromList(objsLeft);
        matPointsRight.fromList(objsRight);
		Mat R = new Mat();
		Mat T = new Mat();
		Mat cameraMatrixLeft = trackLeft.getCalibration().getIntrinsic1();
		Mat cameraMatrixRight = trackRight.getCalibration().getIntrinsic1();
		Mat distLeft = trackLeft.getCalibration().getDistCoeffs1();
		Mat distRight = trackRight.getCalibration().getDistCoeffs1();
		System.out.println("M1" + cameraMatrixLeft.dump());
		System.out.println("M2" + cameraMatrixRight.dump());
		System.out.println("dist1" + distLeft.dump());
		System.out.println("dist2" + distRight.dump());
		
		//Mat E = Calib3d.findEssentialMat(matPointsLeft, matPointsRight, cameraMatrixLeft, distLeft, cameraMatrixRight, distRight);
		Mat E = Calib3d.findEssentialMat(matPointsLeft, matPointsRight, cameraMatrixLeft, Calib3d.RANSAC, 0.999, 1.0);
		
		System.out.println("E" + E.dump());
		Calib3d.recoverPose(E, matPointsLeft, matPointsRight, cameraMatrixLeft, R, T);
		System.out.println("E - posed:" + R.dump());
		System.out.println("R" + R.dump());
		System.out.println("T" + T.dump());
		
        // Calcular las matrices de proyección para ambas cámaras
        Mat P1 = new Mat(3, 4, CvType.CV_64F);
        Mat P2 = new Mat(3, 4, CvType.CV_64F);
        // La matriz de proyección para la primera cámara es K1 * [I | 0]
        //Mat I = Mat.eye(3, 3, CvType.CV_64F);
        Mat Z = Mat.zeros(3, 1, CvType.CV_64F);
        Core.hconcat(Arrays.asList(cameraMatrixLeft, Z), P1);
        // La matriz de proyección para la segunda cámara es K2 * [R | T]
        Mat RT = new Mat(3, 4, CvType.CV_64F);
        Core.hconcat(Arrays.asList(R, T), RT);
        Core.gemm(cameraMatrixRight, RT, 1, new Mat(), 0, P2);
        
		System.out.println("P1" + P1.dump());
		System.out.println("P2" + P2.dump());        
		
		if(this.P1 == null && this.P2 == null) {
			this.P1 = P1;
			this.P2 = P2;
		}
		trackLeft.getCalibration().setRMat(R);
		trackLeft.getCalibration().setTMat(T);
		trackRight.getCalibration().setRMat(R);
		trackRight.getCalibration().setTMat(T);		
		trackLeft.getCalibration().setP1(P1);
		trackLeft.getCalibration().setP2(P2);
		trackRight.getCalibration().setP1(P1);
		trackRight.getCalibration().setP2(P2);
	}
	
	
	private void triangulate2dCamera() {
		VideoTrack track = this.videoTracks.get(0);
		for (String fileName: track.getProcessedFiles() )
		{
			String name = fileName.substring(fileName.lastIndexOf(File.separator)+1 );
			String markernameStr = name.substring(name.indexOf("_")+1, name.indexOf("__"));
			MarkerName markerName = MarkerName.getIdFromName(markernameStr);
			
			//leo filas de los archivos y triangulo directo..
			//List<Point> records = this.loadMarkersFile(fileName, track.getCalibration().getImageSize(), track.getCameraType() );
			List<Point> records = this.loadMarkersFile(fileName, track.getCalibration().getImageSize(), track.getCameraType() );
			Mat markerSeq4d = new Mat(records.size(), 4, CvType.CV_64F);
			for (int i = 0; i < records.size(); i++) {
				markerSeq4d.put(i, 0, records.get(i).x); // x
				markerSeq4d.put(i, 1, records.get(i).y); // y
				markerSeq4d.put(i, 2, 1.0);            // z (1.0)
				markerSeq4d.put(i, 3, 1.0);            // w (0.0)
	        }
	        // Dividir todos los valores por 1000
			markerSeq4d.convertTo(markerSeq4d, CvType.CV_64F, 1.0 / 100.0);
			this.markers3d.put(markerName.ordinal(), markerSeq4d);
		}
	}
	
	private void triangulate3d(VideoTrack trackLeft, VideoTrack trackRight, int cameraSide) {
		Mat cameraMatrix1 = trackLeft.getCalibration().getIntrinsic1();
		Mat distCoeffs1 = trackLeft.getCalibration().getDistCoeffs1();
		//Mat P1 = trackLeft.getCalibration().getP1();
		//Mat R1 = trackLeft.getCalibration().getR1();

		Mat cameraMatrix2 = trackRight.getCalibration().getIntrinsic1();
		Mat distCoeffs2 = trackRight.getCalibration().getDistCoeffs1();
		//Mat P2 = trackRight.getCalibration().getP2();
		//Mat R2 = trackRight.getCalibration().getR2();

		Mat R = trackLeft.getCalibration().getRMat();
		Mat T = trackLeft.getCalibration().getTMat();

		System.out.println("CamMatrix1"+ cameraMatrix1.dump());
		System.out.println("distCoeffs1"+ distCoeffs1.dump());

		System.out.println("cameraMatrix2"+ cameraMatrix2.dump());
		System.out.println("distCoeffs2"+ distCoeffs2.dump());

		System.out.println("R"+ R.dump());
		System.out.println("T"+ T.dump());


		try {
		
			for (String leftFileName: trackLeft.getProcessedFiles() )
			{
				String lName = leftFileName.substring(leftFileName.lastIndexOf(File.separator)+1 );
				String markernameStr = lName.substring(lName.indexOf("_")+1, lName.indexOf("__"));
				MarkerName markerName = MarkerName.getIdFromName(markernameStr);

				// cargo mismo marker de la otra camara..
				String rightFileName = this.getFileNameFromMarker(markernameStr, trackRight.getProcessedFiles());
				
				//leo filas de los archivos y triangulo directo..
				List<Point> recordsLeft = this.loadMarkersFile(leftFileName, trackLeft.getCalibration().getImageSize(), trackLeft.getCameraType() ); 
				List<Point> recordsRight = this.loadMarkersFile(rightFileName, trackRight.getCalibration().getImageSize(), trackRight.getCameraType() );		
				
				if( recordsLeft.size()!= recordsRight.size() ) {
					//error de puntos registrados..
					Console.log("la cantidad de cuadros para el marcador "+ markernameStr +" difiere entre ambas camaras.");
					//TODO falta el break
					int diff = recordsLeft.size() - recordsRight.size(); //numero positivo o negativo. si da positivo es que el corto es derecho. si da negativo es que el corto es el izquierdo
					List<Point> records; 
					if(diff > 0)
						records = recordsLeft;
					else
						records = recordsRight;

					for(int i=0; i < Math.abs(diff); i++) {
						records.remove(records.size() - 1 -i);
					}

					Console.log("Cantidad de cuadros corregida:" + String.valueOf(recordsLeft.size() - recordsRight.size()));
				}

				MatOfPoint2f leftPoints = new MatOfPoint2f();
				leftPoints.fromList(recordsLeft);

				MatOfPoint2f rightPoints = new MatOfPoint2f();
				rightPoints.fromList(recordsRight);

				MatOfPoint2f undistortedLeftPoints = new MatOfPoint2f();
				MatOfPoint2f undistortedRightPoints = new MatOfPoint2f();

				// Create a 3x3 identity matrix
				Mat identityMatrix = Mat.eye(3, 3, CvType.CV_64F);

				// Create a 3x1 zero column vector
				Mat zeroColumn = Mat.zeros(3, 1, CvType.CV_64F);

				// Horizontally concatenate the identity matrix and zero column
				Mat P1 = new Mat();
				List<Mat> matrices1 = new ArrayList<>();
				matrices1.add(identityMatrix);
				matrices1.add(zeroColumn);
				Core.hconcat(matrices1, P1);

				Mat P2 = new Mat();
				List<Mat> matrices2 = new ArrayList<>();
				matrices2.add(R);
				matrices2.add(T);
				Core.hconcat(matrices2, P2);

				//Mat leftMat = Converters.vector_Point2d_to_Mat(recordsLeft); // Input points for the left camera
				//Mat rightMat = Converters.vector_Point2d_to_Mat(recordsRight); // Input points for the right camera

				// Create a matrix to store the triangulated points in homogeneous coordinates (4D)
				Mat markerSeq4d = new Mat(4, recordsLeft.size(), CvType.CV_64F); // Use CV_64FC1 for homogeneous coordinates

				// Matrix for the transposed result
				Mat markerSeq4d_transposed = new Mat(recordsLeft.size(), 4, CvType.CV_64F); 

				Calib3d.undistortPoints(leftPoints, undistortedLeftPoints, cameraMatrix1, distCoeffs1, R, P1); // Corrected the call for left points
				Calib3d.undistortPoints(rightPoints, undistortedRightPoints, cameraMatrix2, distCoeffs2, R, P2); // Corrected the call for right points

				//Mat leftMat = new Mat();
				//undistortedLeftPoints.convertTo(leftMat, CvType.CV_32F);
				//Mat leftMatReshaped = leftMat.reshape(2, leftMat.rows());

				//Mat rightMat = new Mat();
				//undistortedRightPoints.convertTo(rightMat, CvType.CV_32F);
				//Mat rightMatReshaped = rightMat.reshape(2, rightMat.rows());

				// Perform triangulation
				Calib3d.triangulatePoints(P1, P2, undistortedLeftPoints, undistortedRightPoints, markerSeq4d);

				// Transpose the result to match the expected format
				Core.transpose(markerSeq4d, markerSeq4d_transposed);
				
				Mat points3D = new Mat(markerSeq4d.cols(), 3, CvType.CV_64F);
				// Loop through each point and normalize
				for (int i = 0; i < markerSeq4d.cols(); i++) {
					double w = markerSeq4d.get(3, i)[0]; // Get the w component
					if (w != 0) { // Avoid division by zero
						double x = markerSeq4d.get(0, i)[0] / w;
						double y = markerSeq4d.get(1, i)[0] / w;
						double z = markerSeq4d.get(2, i)[0] / w;
						points3D.put(i, 0, x); // Add the x-coordinate
						points3D.put(i, 1, y); // Add the y-coordinate
						points3D.put(i, 2, z); // Add the z-coordinate
					}
				}

				//System.out.println("Trian " + markerName + " " + points3D.dump());

				// Create the bundle adjustment object
				BundleAdjustmentV5 ba = new BundleAdjustmentV5(
					cameraMatrix1, cameraMatrix2,
					P1, P2,
					recordsLeft, recordsRight,
					points3D
				);

				try {
					// Run the process
					Mat optimizedPoints = ba.runAdjustment();

					
					if(cameraSide == 2) { 
						Mat rotationFix = Mat.zeros(3, 3, CvType.CV_64F);
						// Fill in the values: [-1 0 0; 0 -1 0; 0 0 1]
						rotationFix.put(0, 0, -1.0);  rotationFix.put(0, 1,  0.0);  rotationFix.put(0, 2,  0.0);
						rotationFix.put(1, 0,  0.0);  rotationFix.put(1, 1, 1.0);  rotationFix.put(1, 2,  0.0);
						rotationFix.put(2, 0,  0.0);  rotationFix.put(2, 1,  0.0);  rotationFix.put(2, 2,  -1.0);
						
						Core.gemm(optimizedPoints, rotationFix, 1.0, new Mat(), 0.0, optimizedPoints);
					}

					// Now 'optimized3D' holds the refined 3D point coordinates
					System.out.println("Optimized 3D points: " + optimizedPoints.dump());
					this.markers3d.put(markerName.ordinal(), optimizedPoints);


				} catch (IOException | InterruptedException e) {
					e.printStackTrace();
				}


				//Mat optimizedPoints = BundleAdjustment.optimizePoints(points3D, recordsLeft, recordsRight, P1, P2, cameraMatrix1, cameraMatrix2);

				//System.out.println("Optimized " + markerName + " " + optimizedPoints.dump());
				//this.markers3d.put(markerName.ordinal(), optimizedPoints);
				//this.markers3d.put(markerName.ordinal(), points3D);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	List<Point> rectifyPoints(List<Point> pointsLeft, VideoTrack trackLeft, int perfil) {
		Mat map1x;
		Mat map1y;
//		if(trackLeft.getCameraType().ordinal() == CameraType.CAMARA1.ordinal() ||
	//		trackLeft.getCameraType().ordinal() == CameraType.CAMARA2.ordinal() ){
		if(perfil==1) {
			map1x = this.map1x; //trackLeft.getCalibration().getMap1x();
			map1y = this.map1y; //trackLeft.getCalibration().getMap1y();
		} 
		else {
			map1x = this.map2x; //trackLeft.getCalibration().getMap2x();
			map1y = this.map2y; //trackLeft.getCalibration().getMap2y();
		}
		List<Point> rectifiedPoints1 = new ArrayList<Point>();
		Console.log("rectifico puntos..no funciona.");
		Console.log("map1x: "+ map1x.get((int)pointsLeft.get(0).x, (int)pointsLeft.get(0).y)[0] );
		for (Point point : pointsLeft) {
			Point rectifiedPoint1 = new Point( map1x.get((int)point.x, (int)point.y)[0], map1y.get((int)point.x, (int)point.y)[0]);
			rectifiedPoints1.add(rectifiedPoint1);
		}
		return rectifiedPoints1;
	}
	
	/*private void proyectarPuntosEnCoordenadaX(VideoTrack trackLeft, VideoTrack trackRight) 
	{
		Mat RR = trackRight.getCalibration().getRMat();
		Mat TR = trackRight.getCalibration().getTMat();
		if (trackLeft.getCameraType().toString().contains("Camara1-Stereo")) {
			RR = trackRight.getCalibration().getRCruzada();
			TR = trackRight.getCalibration().getTCruzada();
		}
		
		Mat rotoT = new Mat(3, 4, CvType.CV_64FC1);
		Mat rotoTExt = new Mat(4, 4, CvType.CV_64FC1);
		
		List<Mat> listRT = new ArrayList<Mat>();
		listRT.add(RR);
		listRT.add(TR);
		Core.hconcat(listRT, rotoT);
		
		Mat extendedMat = new Mat(1,4,CvType.CV_64FC1);
		double[] indentRow = {0,0,0,1};
		extendedMat.put(0, 0, indentRow);
		
		listRT.clear();
		listRT.add(rotoT);
		listRT.add( extendedMat );
		Core.vconcat(listRT, rotoTExt);
		
		Mat matPoint = new Mat(4, 1, CvType.CV_64FC1);
		Mat matPointProy = new Mat(4, 1, CvType.CV_64FC1);
		for (String leftFileName: trackLeft.getProcessedFiles() )
		{
			String lName = leftFileName.substring(leftFileName.lastIndexOf(File.separator)+1 );
			String markernameStr = lName.substring(lName.indexOf("_")+1, lName.indexOf("__"));
			MarkerName markerName = MarkerName.getIdFromName(markernameStr);
			
			// leo los puntos 3d del marker..
			Mat marker4d = this.markers3d.get(markerName.ordinal());
			for( int row=0; row < marker4d.rows(); row++ ) {
				// matPoint = marker4d.row(row);
				Core.transpose(marker4d.row(row), matPoint);
				matPoint.put(3, 0, 1.0 );
				
				Core.gemm(rotoTExt, matPoint, 1, new Mat(), 0, matPointProy );
				double[] point = {matPointProy.get(0,0)[0], matPointProy.get(1,0)[0], matPointProy.get(2,0)[0] };
				
				marker4d.put(row, 0, point );
			}
			this.markers3d.put(markerName.ordinal(), marker4d);
		}		
		
	}*/


	private String getFileNameFromMarker(String markername, List<String> rightFiles) {
		for(String file : rightFiles)
		{
			String rName = file.substring(file.lastIndexOf(File.separator)+1 );
			if(rName.contains(markername) ) {
				return file;
			}
		}
		return null;
	}
	
	private List<Point> loadMarkersFile(String filename, Size videoSize, CameraType camType) {
		List<Point> records = new ArrayList<>();
		boolean invertido = false;
		String archivo = filename.substring(filename.lastIndexOf(File.separator)+1) ;
		if( archivo.contains("_izquierd") ) {
			invertido = true;
		}
		
		try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
		    String line;
		    int i = 0;
		    while ((line = br.readLine()) != null) {
		        String[] values = line.split(",");
		        Point p = new Point(Long.parseLong(values[0]), Long.parseLong(values[1]) );     
				
		        //invierto puntos de perfil izquierdo
		        if (invertido) {
		        	//p.x = videoSize.width - p.x + getOffsetX(camType);
		        	p.y = p.y + getOffsetY(camType);  
		        }
		        records.add(p);
		        i+=1;
		    }
		} catch (FileNotFoundException e) {
			e.printStackTrace();

		} catch (IOException e) {
			// TODO Error interno, volver a procesar.
			e.printStackTrace();
		}
		return records;
	}
	
	private void calculateOffset() {
		CameraType camType;
		Size videoSize;
		for (VideoTrack track : this.videoTracks ) {
			camType = track.getCameraType();
			videoSize = track.getCalibration().getImageSize();
			System.out.println("Video Size (calc. offset): " + videoSize.toString());
			for (String file : track.getProcessedFiles()) {
				if ( file.indexOf("pelvis_lado_derecho") >= 0 ||
					file.indexOf("pelvis_lado_izquierdo") >= 0 ) {
					try (BufferedReader br = new BufferedReader(new FileReader(file))) {
					    String line = br.readLine();
				        String[] values = line.split(",");
				        Point p = new Point(Long.parseLong(values[0]), Long.parseLong(values[1]) );
			
			        	setOffsetPerfil(file, camType, p, videoSize.width);
					} 
					catch (FileNotFoundException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					} catch (IOException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}					
				}
			}
		}
	}
	
	private double getOffsetX(CameraType camType) {
		double offsetX = 0;
		if( camType.ordinal() == CameraType.CAMARA1.ordinal() || camType.ordinal() == CameraType.CAMARA2.ordinal() ) {
			offsetX = this.offsetXLeft;
		} 
		if( camType.ordinal() == CameraType.CAMARA1_STEREO.ordinal() || camType.ordinal() == CameraType.CAMARA2_STEREO.ordinal() ) {
			offsetX = this.offsetXRight;
		}
		return offsetX;
	}
	private double getOffsetY(CameraType camType) {
		double offsetY = 0;
		if( camType.ordinal() == CameraType.CAMARA1.ordinal() || camType.ordinal() == CameraType.CAMARA2.ordinal() ) {
			offsetY = this.offsetYLeft;
		} 
		if( camType.ordinal() == CameraType.CAMARA1_STEREO.ordinal() || camType.ordinal() == CameraType.CAMARA2_STEREO.ordinal() ) {
			offsetY = this.offsetYRight;
		}
		return offsetY;
	}

	private void setOffsetPerfil(String archivo, CameraType camType, Point p, double width) {
		if(archivo.contains("pelvis_lado_derecho")) { 
			if( camType.ordinal() == CameraType.CAMARA1.ordinal() || camType.ordinal() == CameraType.CAMARA2.ordinal() ) {
				this.posCaderaXLeft = p.x;
				this.posCaderaYLeft = p.y;
			} else if( camType.ordinal() == CameraType.CAMARA1_STEREO.ordinal() || camType.ordinal() == CameraType.CAMARA2_STEREO.ordinal() ) {
				this.posCaderaXRight = p.x;
				this.posCaderaYRight = p.y;
			}
		}
		if(archivo.contains("pelvis_lado_izquierdo")) { 
			if( camType.ordinal() == CameraType.CAMARA2.ordinal() || camType.ordinal() == CameraType.CAMARA1.ordinal() ) {
				this.offsetXLeft = this.posCaderaXLeft - (width - p.x);
				this.offsetYLeft = this.posCaderaYLeft - p.y;
			} else if( camType.ordinal() == CameraType.CAMARA2_STEREO.ordinal() || camType.ordinal() == CameraType.CAMARA1_STEREO.ordinal() ) {
				this.offsetXRight = this.posCaderaXRight - (width - p.x);
				this.offsetYRight = this.posCaderaYRight - p.y;
			}
		}
	}
	private void setOffsetLeft3d() {
		Mat pelvis3dDer = this.markers3d.get(MarkerName.PELVIS_LADO_DERECHO.ordinal());
		Mat pelvis3dIzq = this.markers3d.get(MarkerName.PELVIS_LADO_IZQUIERDO.ordinal());
		double normDer = 1;//pelvis3dDer.get(0,3)[0];
		double normIzq = 1;//pelvis3dIzq.get(0,3)[0];
		
		this.offsetX3d = pelvis3dDer.get(0,0)[0] /normDer - pelvis3dIzq.get(0,0)[0] /normIzq;// + pelvis3dDer.get(0,2)[0]/100;
		this.offsetY3d = pelvis3dDer.get(0,1)[0] /normDer - pelvis3dIzq.get(0,1)[0] /normIzq;
		//Console.log("offset z: " + String.valueOf(pelvis3dDer.get(0,2)[0] - pelvis3dIzq.get(0,2)[0]));
		this.offsetZ3d = pelvis3dDer.get(0,2)[0] /normDer - pelvis3dIzq.get(0,2)[0] /normIzq + pelvis3dDer.get(0,2)[0]/20;
	}

	private void saveTriangulatedFiles() {
		double x,y,z,n;
		
		if(this.videoTracks.size() == 4) {
			setOffsetLeft3d();
		}
		
		// inversa del load.
		for(Integer markerNameId : this.markers3d.keySet() ) {
			Mat recsMat = this.markers3d.get(markerNameId);
			Marker marker = new Marker();
			marker.setId(markerNameId);
			
				
			// definir path y nombre de los archivos..
			String fileName = this.pathFilesTriangulated+File.separator + "marker_"
							+ marker.getName().toString().toLowerCase()+"__3d.csv";
			File file = new File(fileName);			
			file.getParentFile().mkdirs();
			try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
			
				for(Integer rowNum = 0; rowNum < recsMat.rows(); rowNum++ ) {
					x = recsMat.get(rowNum, 0)[0];
					y = recsMat.get(rowNum, 1)[0];
					z = recsMat.get(rowNum, 2)[0];
					n = 1; //recsMat.get(rowNum, 3)[0] *10;
					
					Point3 point = new Point3( x/n , y/n , z/n ); 
					
					if(fileName.contains("izquierd")) {
						point.x += this.offsetX3d;
						point.y += this.offsetY3d;
						point.z += this.offsetZ3d;
					}
										
					bw.write(point.x+","+point.y+","+point.z );
				    bw.newLine();
				}
			    bw.flush();
			    bw.close();
			} 
			catch (IOException e) {
				Console.log("No se puede escribir o crear el archivo.");
			}
			this.triangulatedFiles.add(fileName);
		}	
	}
	
	
	public Mat rotarPerfil(Mat points, Mat R, Mat T) {
		Console.log("rototrasling.22s");
        // Crear un Mat para el punto 3D en forma de columna
		Mat mat3d = new Mat(points.rows()-1,points.cols() , CvType.CV_64FC1);
        for (int row = 0; row < points.rows()-1; row++) {
        	points.row(row).copyTo(mat3d.row(row));
        }
        
        Mat transformedPoints = new Mat(mat3d.size(), CvType.CV_64FC1);
        Console.log("rotando");
        
        Mat rotM= new Mat(3, 3, CvType.CV_64FC1);
        rotM.put(0, 0, -1); // Elemento (0,0)
        rotM.put(0, 1, 0);  // Elemento (0,1)
        rotM.put(0, 2, 0);  // Elemento (0,2)
        rotM.put(1, 0, 0);  // Elemento (1,0)
        rotM.put(1, 1, 1);  // Elemento (1,1)
        rotM.put(1, 2, 0);  // Elemento (1,2)
        rotM.put(2, 0, 0);  // Elemento (2,0)
        rotM.put(2, 1, 0);  // Elemento (2,1)
        rotM.put(2, 2, -1); // Elemento (2,2)
        
        //Mat Rmitad = new Mat(R.size(), R.type());
        //Core.divide(R, new Mat(R.size(), R.type(), Scalar.all(2)), Rmitad);
        Console.log("mitad");
		//System.out.println("Rmitad" + Rmitad.dump());

        
        Core.gemm(R, mat3d, 1, new Mat(), 0, transformedPoints);        
        Mat repeatedT = new Mat(T.size(), CvType.CV_64F);
        Core.repeat(T, 1, mat3d.cols(), repeatedT);
        Core.add(transformedPoints, repeatedT, transformedPoints);

        //Core.gemm(rotM, mat3d, 1, new Mat(), 0, transformedPoints);
        Console.log("girado");
        return transformedPoints;
    }
	
	private void projectToCamera(Point3 point) {
		Mat R = this.videoTracks.get(2).getCalibration().getRMat();
		Mat T = this.videoTracks.get(2).getCalibration().getTMat();
		
		// Convertir el punto Point3 a Mat para multiplicar
        Mat pointMat = new Mat(3, 1, CvType.CV_64F);
        pointMat.put(0, 0, point.x);
        pointMat.put(1, 0, point.y);
        pointMat.put(2, 0, point.z);
        // Multiplicar el punto por la matriz de rotación
        Mat pointRotated = new Mat();
        Core.gemm(R, pointMat, 1, new Mat(), 0, pointRotated); // R * pointLeft
        // Sumar la traslación
        Mat pointTransformed = new Mat();
        Core.add(pointRotated, T, pointTransformed); // R * pointLeft + T
        // Convertir de nuevo a Point3
        point.x = pointTransformed.get(0, 0)[0];
        point.y = pointTransformed.get(1, 0)[0];
        point.z = pointTransformed.get(2, 0)[0];
        //Point3 pointRight = new Point3(pointTransformed.get(0, 0)[0], 
        //                               pointTransformed.get(1, 0)[0], 
        //                               pointTransformed.get(2, 0)[0]);		
		//return pointRight;
	}
	
	private void loadTriangulatedFiles() {
		
		for (String fileName: triangulatedFiles )
		{
			String name = fileName.substring(fileName.lastIndexOf(File.separator) +1 );			
			String markernameStr = name.substring(name.indexOf("_") +1, name.indexOf("__"));
			MarkerName markerName = MarkerName.getIdFromName(markernameStr);
			int lines=0;
			
			try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
				lines = (int)br.lines().count();
			} catch (IOException e) {
				e.printStackTrace();
			}
			double x,y,z;
			try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
				String line;
			    int row = 0;
				Mat records = new Mat(lines, 4, CvType.CV_64FC1);
				
				while ((line = br.readLine()) != null) {
			        String[] values = line.split(",");
			        //Point3 p = new Point3(Double.parseDouble(values[0]),Double.parseDouble(values[1]),Double.parseDouble(values[2]) );
			        x = Double.parseDouble(values[0]);
			        y = Double.parseDouble(values[1]);
			        z = Double.parseDouble(values[2]);
			        double[] fila = {x,y,z,1};
			        records.put(row, 0, fila );
			        //records.put(row, 1, Double.parseDouble(values[1]) );
			        //records.put(row, 2, Double.parseDouble(values[2]) );
			        row+=1;
			    }
				this.markers3d.put(markerName.ordinal(), records );
				
			} catch (FileNotFoundException e) {
				// Error interno, volver a procesar.
			} catch (IOException e) {
				// TODO Error interno, volver a procesar.
				e.printStackTrace();
			}
		}	
	}

	public void calcularAngulosBiomedicos() {
		Mat P1 = null;
		Mat P2 = null;
		for(VideoTrack track: this.videoTracks) {
			if(track.getProcessedFiles().get(0).contains("derech")) {
				if(track.getCameraType().ordinal() == CameraType.CAMARA1.ordinal() ||
					track.getCameraType().ordinal() == CameraType.CAMARA2.ordinal()) {
					P1 = track.getCalibration().getP1();
				}
			}
			if(track.getProcessedFiles().get(0).contains("izquierd")) {
				if(track.getCameraType().ordinal() == CameraType.CAMARA1_STEREO.ordinal() ||
					track.getCameraType().ordinal() == CameraType.CAMARA2_STEREO.ordinal()) {
					P2 = track.getCalibration().getP1();
				}
			}
			
		}
		
		AngleCalculator angulosCalc = new AngleCalculator(this.pathFilesTriangulated, this.markers3d, P1, P2);
		List<String> perfiles = new ArrayList<String>();
		if (this.markers3d.containsKey(MarkerName.PELVIS_LADO_DERECHO.ordinal())) {
			perfiles.add("derecho");
		}
		if (this.markers3d.containsKey(MarkerName.PELVIS_LADO_IZQUIERDO.ordinal())) {
			perfiles.add("izquierdo");
		}
		
		//se guardaron los angulos en cada archivo, para cada perfil
		for(String perfil : perfiles ) {
			angulosCalc.calculateAngleHip(perfil, 1);
			//angulosCalc.calculateAngleHip3d(perfil, 1);
			Console.log("- Calculo angulo cadera ok");
			angulosCalc.calculateAngleKnee(perfil);
			//angulosCalc.calculateAngleKnee3d(perfil);
			Console.log("- Calculo angulo tobillo ok");
			angulosCalc.calculateAngleAnkle(perfil);
			//angulosCalc.calculateAngleAnkle3d(perfil);
			Console.log("- Calculo angulo rodilla ok");
		}
		if (perfiles.size() == 2) {
			angulosCalc.calculateAngleAbductionHip();
			Console.log("- Calculo angulo abduccion cadera ok");
		}
		
	}
	
	
	@Override
	protected RenderResult call() throws Exception {
		RenderResult result = new RenderResult();
		this.process();
        this.updateProgress(90, 100);
        this.updateMessage("Estado: Fin de la triangulacion 3d. Calculando angulos biomecanicos..");

		try {
			this.calcularAngulosBiomedicos();
			this.updateProgress(100, 100);
			this.updateMessage("Estado: Fin de la triangulacion 3d. Angulos calculados. Listo para visualizar.");
		} catch (Exception e) {
			e.printStackTrace();
			this.updateProgress(100, 100);
			this.updateMessage("Estado: Fin de la triangulacion 3d. No se pudieron calcular los angulos. Listo para visualizar.");
		}
       
		//cargar result con info.. files?
		return result;
	}

	
}
