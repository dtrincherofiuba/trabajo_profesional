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
import java.util.HashMap;
import java.util.List;

import org.opencv.calib3d.Calib3d;
import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Point;
import org.opencv.core.Point3;
import org.opencv.utils.Converters;

import com.thoughtworks.xstream.annotations.XStreamOmitField;

import ar.uba.fi.dtrinchero.tesis.model.domain.Project.CameraType;
import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.model.Marker.MarkerName;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationParams;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Task;
import org.opencv.core.Size;


public class RenderManagerV2 extends Task<RenderResult> {
	
	private String pathFilesTriangulated;
	
	private List<String> triangulatedFiles = new ArrayList<String>();
	@XStreamOmitField
	private HashMap<Integer,Mat> markers3d = new HashMap<Integer,Mat>();
	//@XStreamOmitField
	private BooleanProperty triangulated = new SimpleBooleanProperty(false);

	private List<VideoTrack> videoTracks;

	private double offsetX3d;
	private double offsetY3d;
	private double offsetZ3d;
	
	
	public Boolean isTriangulated3d() {
		return triangulated.get();
	}

	private void setTriangulated(Boolean value) {
		this.triangulated.set(value);
	}
	

	// el render manager guarda la informacion resultado del renderizado. 
	// posiciones3d y datos finales (angulos). 
	public RenderManagerV2(String projectName, List<VideoTrack> videoTracks) {
		//this.pathFilesTriangulated = ".."+File.separator+ projectName +File.separator+"triangulated";
		this.pathFilesTriangulated = projectName +File.separator+"triangulated";
		
		File path = new File(this.pathFilesTriangulated);
		File[] markers3d_files = path.listFiles(new FilenameFilter() {
		    @Override
		    public boolean accept(File path, String name) {
		        return name.endsWith("__3d.csv") && name.startsWith("marker_");
		    }
		}); //patron 'marker_*__3d.csv'
		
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
		
		this.updateProgress(0, 100);
		this.updateMessage("Estado: Triangulacion de 1 par de videos..");

		Console.log("Triangulacion de 1 par de videos..");
		this.triangulate3d(videoTracks.get(0), videoTracks.get(1));
		if(videoTracks.size() == 4) {
			Console.log("Triangulacion de 2do par de videos..");
			this.updateProgress(30, 100);
			this.updateMessage("Estado: Triangulacion de 2do par de videos..");
			this.triangulate3d(videoTracks.get(2), videoTracks.get(3));
		}
		this.setTriangulated(true);
        
		// markerid => map points.
		// guardo archivos 3d..
        this.updateProgress(80, 100);
        this.updateMessage("Estado: Guardando marcadores en 3d..");
        Console.log("Guardo archivos triangulados del proyecto.");
		this.saveTriangulatedFiles();
		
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
				markerSeq4d.put(i, 2, 0.0);            // z (1.0)
				markerSeq4d.put(i, 3, 1.0);            // w (0.0)
	        }
	        // Dividir todos los valores por 1000
			markerSeq4d.convertTo(markerSeq4d, CvType.CV_64F, 1.0 / 1000.0);
			this.markers3d.put(markerName.ordinal(), markerSeq4d);
		}
	}
	
	private void triangulate3d(VideoTrack trackLeft, VideoTrack trackRight) {
		
		Mat P1 = trackLeft.getCalibration().getP1();
		Mat P2 = trackRight.getCalibration().getP2();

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

			Mat leftMat = Converters.vector_Point2d_to_Mat(recordsLeft); // Mat(count, 1, CvType.CV_64FC2);
			Mat rightMat = Converters.vector_Point2d_to_Mat(recordsRight); // Mat(count, 1, CvType.CV_64FC2);
			
			Mat points3D = new Mat();
			Mat points4D = new Mat();

			System.out.println("Empieza Triangulacion");
			Calib3d.triangulatePoints(P1, P2, leftMat, rightMat, points4D);
			Calib3d.convertPointsFromHomogeneous(points4D.t(), points3D);
			
			this.markers3d.put(markerName.ordinal(), points3D);

			System.out.println("Termina Triangulacion");

			//Calib3d.triangulatePoints(P1,P2, leftMat, rightMat, markerSeq4d);
			//Core.transpose(markerSeq4d, markerSeq4d_trasposed);
			//this.markers3d.put(markerName.ordinal(), markerSeq4d_trasposed);
		}
		
		System.out.println("Termina procesar");

	}
	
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
		        //if (invertido) {
		        //	p.x = videoSize.width - p.x + getOffsetX(camType);// -20;
		        //	p.y = p.y + getOffsetY(camType); //- 14;  
		        //}
		        records.add(p);
		        i+=1;
		    }
		} catch (FileNotFoundException e) {
			// Error interno, volver a procesar.
		} catch (IOException e) {
			// TODO Error interno, volver a procesar.
			e.printStackTrace();
			
		}
		return records;
	}
	
	private void saveTriangulatedFiles() {
		double[] x,y,z,n;
		
		// inversa del load.
		for(Integer markerNameId : this.markers3d.keySet() ) {
			Mat recsMat = this.markers3d.get(markerNameId);
			Marker marker = new Marker();
			marker.setId(markerNameId);
			
				
			// definir path y nombre de los archivos..
			String fileName = this.pathFilesTriangulated+File.separator + "marker_"
							+ marker.getName().toString().toLowerCase()+"__3d.csv";
			File file = new File(fileName);			
			Console.log(fileName);
			file.getParentFile().mkdirs();
			try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
			
				for(Integer rowNum =0; rowNum < recsMat.rows(); rowNum++ ) {
					x = recsMat.get(rowNum, 0);
					y = recsMat.get(rowNum, 1);
					z = recsMat.get(rowNum, 2);
					//n = recsMat.get(rowNum, 3);
					
					Point3 point = new Point3( x[0] , y[0] , z[0] ); 
					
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
		CalibrationParams calibrationParams = this.videoTracks.get(0).getCalibration();
		Mat P1 = calibrationParams.getP1();
		Mat P2 = null;
		
		boolean derechoFirstPair = true;
		if (this.videoTracks.get(0).getProcessedFiles().get(0).contains("izquierd") ) {
			derechoFirstPair = false;
			P1 = null;
			P2 = calibrationParams.getP2();
		}
		
		if(videoTracks.size() == 4) {
			CalibrationParams calibrationParamsPair = this.videoTracks.get(2).getCalibration();
			if (derechoFirstPair) {
				P2 = calibrationParamsPair.getP2();			
			} else {
				P1 = calibrationParamsPair.getP1();	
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
			angulosCalc.calculateAngleKnee3d(perfil);
			Console.log("- Calculo angulo tobillo ok");
			angulosCalc.calculateAngleAnkle(perfil);
			angulosCalc.calculateAngleAnkle3d(perfil);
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
		

		try {
this.process();
        this.updateProgress(90, 100);
        this.updateMessage("Estado: Fin de la triangulacion 3d. Calculando angulos biomecanicos..");

			//this.calcularAngulosBiomedicos();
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
