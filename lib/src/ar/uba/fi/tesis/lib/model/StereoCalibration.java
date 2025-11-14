package ar.uba.fi.tesis.lib.model;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.DoubleBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.naming.directory.DirContext;

import org.opencv.calib3d.Calib3d;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint2f;
import org.opencv.core.MatOfPoint3f;
import org.opencv.core.Point3;
import org.opencv.core.Size;
import org.opencv.core.TermCriteria;
import org.opencv.imgproc.Imgproc;
import org.opencv.utils.Converters;
import org.opencv.videoio.VideoCapture;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

//import ar.uba.fi.dtrinchero.tesis.model.domain;
import ar.uba.fi.tesis.lib.utils.ResourceLoader;
import javafx.concurrent.Task;
import javafx.util.Pair;


public class StereoCalibration extends Task<StereoCalibrationResult>{

    private VideoCapture camera1Capture;
    private VideoCapture camera2Capture;
    private String cam1type;
    private String cam2type;
    private String cam1FilePath;
    private String cam2FilePath;
    
    private Size chessBoardSize;
    private int framesCount;
    private int maxChessboardFounded;

    private List<Mat> imagePointsCamera1 = new ArrayList<>();
    private List<Mat> imagePointsCamera2 = new ArrayList<>();
    private List<Mat> objectPoints = new ArrayList<>();
    private boolean calibrated = false;

    public StereoCalibration(File camera1Video, String cam1Type, 
                File camera2Video, String cam2Type,
                int numCornersHor,
                int numCornersVer,
                int maxChessboardFounded) {
    	this.cam1FilePath = ResourceLoader.getPath(camera1Video.getPath() );
    	this.cam2FilePath = ResourceLoader.getPath(camera2Video.getPath() );
        this.camera1Capture = new VideoCapture(this.cam1FilePath );
        this.cam1type =  cam1Type;
        this.camera2Capture = new VideoCapture(this.cam2FilePath );
        this.cam2type =  cam2Type;
        this.chessBoardSize = new Size(numCornersHor, numCornersVer);
        this.maxChessboardFounded = maxChessboardFounded;
    }

    private Mat convertJsonToMat(String json) {
        // Deserializar la cadena JSON en una lista de listas
        Gson gson = new Gson();
        List<List<Double>> jsonList = gson.fromJson(json, List.class);
        // Obtener el tamaño de la matriz
        int rows = jsonList.size();
        int cols = jsonList.get(0).size();

        // Crear un nuevo objeto Mat
        Mat mat = new Mat(new Size(cols, rows), CvType.CV_64FC1);

        int col_index = 0;
        int row_index = 0;
        for (List<Double> row : jsonList) {
            for (Double value : row) {
                mat.put(row_index, col_index, value );
                col_index+=1;
            }
            row_index+=1;
            col_index=0;
        }
        return mat;
    }
    
    
    @Override
    protected StereoCalibrationResult call() throws Exception {
        this.updateMessage("Estado: Preparando proceso");
        this.updateProgress(maxChessboardFounded * 0.2, maxChessboardFounded * 2);
        
        StereoCalibrationResult result = new StereoCalibrationResult();
        Console.log("Estado: Preparando proceso");
        //codigo python script para calibrar en stereo. y obtener matrices de proyeccion.
        // Ruta al intérprete de Python y al script que deseas ejecutar
        String pythonInterpreter = "python3";
        
        String sDirectorioTrabajo = System.getProperty("user.dir");  
        String pythonScript = sDirectorioTrabajo + "/lib/src/ar/uba/fi/tesis/lib/utils/script-calibracion.py";
        Console.log(pythonScript);

        String flipped = "0";
        String parCamaras = this.cam1type;
        
        String archivo = this.cam1FilePath.substring(this.cam1FilePath.lastIndexOf(File.separator)+1);
        if( archivo.contains("zquierd") ) {
        	flipped="1"; //sin flip. directo.
        }
        
        // Parámetros adicionales para el script de Python, ruta de los videos + lado del tablero.
        String[] scriptParameters = { this.cam1FilePath, this.cam2FilePath, 
        		String.valueOf( (int) this.chessBoardSize.width), 
        		String.valueOf( (int) this.chessBoardSize.height),
        		String.valueOf( (int) this.maxChessboardFounded), flipped };
        // Construir el comando completo        
        String[] command = new String[2 + scriptParameters.length];
        command[0] = pythonInterpreter;
        command[1] = pythonScript;
        System.arraycopy(scriptParameters, 0, command, 2, scriptParameters.length);
    	
        if(this.cam1type.equals("Camara1-Stereo") && this.cam2type.equals("Camara2") ) {
        	parCamaras = "cruzado perspectivas";
        }
        
        // Ejecutar el comando
        this.updateMessage("Estado: Ejecutando comando python..");
        Process process = Runtime.getRuntime().exec(command);
        this.updateMessage("Estado: Calibrando par " + parCamaras + "..");
        this.updateProgress(maxChessboardFounded * 0.6, maxChessboardFounded * 2);
        // Esperar a que el proceso termine
        int exitCode = process.waitFor();	
        if(this.isCancelled())
            return null;
        
        this.updateMessage("Estado: Fin Calibración " + parCamaras + ". Procesando matrices..");
        this.updateProgress(maxChessboardFounded * 1.5, maxChessboardFounded * 2);

        // Obtener la salida del proceso
        InputStream inputStream = process.getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

        StringBuilder output = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            // Agregar la línea a la salida
            output.append(line);
        }
        
        BufferedReader errReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
        StringBuilder errOutput = new StringBuilder();
        String errLine;
        while ((errLine = errReader.readLine()) != null) {
            // Agregar la línea a la salida
            errOutput.append(errLine);
        }

        if(exitCode!=0) {
            Console.log("Estado: La calibracion falló con código de salida: "+ exitCode);
            Console.log(errOutput.toString());
        	return null;
        }
        
        // Convertir la salida en un objeto JSON
        JsonObject jsonObject = JsonParser.parseString(output.toString()).getAsJsonObject();
        
     	// Convertir el objeto JSON a un diccionario de Java utilizando Gson
        //Console.log("json: "+ jsonObject.get("M1").toString() );
        result.intrinsic1 = this.convertJsonToMat( jsonObject.get("M1").toString() );
        result.intrinsic2 = this.convertJsonToMat( jsonObject.get("M2").toString() );
        result.distCoeffs1 = this.convertJsonToMat( jsonObject.get("dist1").toString() );
        result.distCoeffs2 = this.convertJsonToMat( jsonObject.get("dist2").toString() );
        result.R = this.convertJsonToMat( jsonObject.get("R").toString() );
        result.T = this.convertJsonToMat( jsonObject.get("T").toString() );
        result.E = this.convertJsonToMat( jsonObject.get("E").toString() );
        result.F = this.convertJsonToMat( jsonObject.get("F").toString() );
        result.R1 = this.convertJsonToMat( jsonObject.get("R1").toString() );
        result.R2 = this.convertJsonToMat( jsonObject.get("R2").toString() );
        result.P1 = this.convertJsonToMat( jsonObject.get("P1").toString() );
        result.P2 = this.convertJsonToMat( jsonObject.get("P2").toString() );
        
        String dims = jsonObject.get("dims").toString();
        List<Integer> list = new ArrayList<Integer>();
        List<String> strList = Arrays.asList(dims.replaceAll("[\\[\\] \" ]", "" ).split("\\s*,\\s*"));
        
        for(String s : strList) list.add(Integer.valueOf(s));
        result.imageSize = new Size(list.get(0), list.get(1) );

        this.updateMessage("Estado: convertidas las matrices. Ok.");
        this.updateProgress(maxChessboardFounded * 2, maxChessboardFounded * 2);
        calibrated = true;
        return result;
        
        
        /*
        MatOfPoint3f obj = new MatOfPoint3f();
        int numSquares = (int)(chessBoardSize.height * chessBoardSize.width);

        //voy a calibrar hasta la menor cantidad de cuadros
        framesCount = (int) camera1Capture.get(7);
        if(framesCount > (int) camera2Capture.get(7))
            framesCount = (int) camera2Capture.get(7);

		for (int j = 0; j < numSquares; j++)
			obj.push_back(new MatOfPoint3f(new Point3(j / chessBoardSize.width,j
					% chessBoardSize.height, 0.0f))); //?? puntos: (0-4)x, (0-4)y - para tablero 6x4? 

        int calibratedFrames = 0;
        for(int i = 0; i < framesCount; i++) {
            this.updateMessage("Estado: Procesando " + i + " de " + framesCount +  " cuadros");

            if(this.isCancelled())
                break;

            if(calibratedFrames == maxChessboardFounded)
                break;

            Pair<Mat,Mat> frames = getFrames(i);

            Mat imageCamera1 = frames.getKey();
            Mat imageCamera2 = frames.getValue();
            Mat imageCamera1Gray = new Mat();
            Mat imageCamera2Gray = new Mat();

            MatOfPoint2f imageCornersCamera1 = new MatOfPoint2f();
            MatOfPoint2f imageCornersCamera2 = new MatOfPoint2f();

            result.imageSize = imageCamera1.size();

            TermCriteria term = new TermCriteria(TermCriteria.EPS
            | TermCriteria.MAX_ITER, framesCount, 0.001);

            //Paso a blanco y negro
            Imgproc.cvtColor(imageCamera1, imageCamera1Gray, Imgproc.COLOR_BGR2GRAY);
            Imgproc.cvtColor(imageCamera2, imageCamera2Gray, Imgproc.COLOR_BGR2GRAY);
            
            boolean foundCamera1 = Calib3d.findChessboardCorners(imageCamera1Gray, chessBoardSize, imageCornersCamera1,
            Calib3d.CALIB_CB_ADAPTIVE_THRESH
                    | Calib3d.CALIB_CB_NORMALIZE_IMAGE);
                    //| Calib3d.CALIB_CB_FAST_CHECK);
            boolean foundCamera2 = Calib3d.findChessboardCorners(imageCamera2Gray, chessBoardSize, imageCornersCamera2,
            Calib3d.CALIB_CB_ADAPTIVE_THRESH
                    | Calib3d.CALIB_CB_NORMALIZE_IMAGE);
                    //| Calib3d.CALIB_CB_FAST_CHECK); 
            
            if(foundCamera1 && foundCamera2) {
                Console.log("Chessboards found");
                objectPoints.add(obj);

                Imgproc.cornerSubPix(imageCamera1Gray, imageCornersCamera1, new Size(11, 11),
                        new Size(-1, -1), term);
                Imgproc.cornerSubPix(imageCamera2Gray, imageCornersCamera2, new Size(11, 11),
                        new Size(-1, -1), term);

                imagePointsCamera1.add(imageCornersCamera1);
                imagePointsCamera2.add(imageCornersCamera2);
                calibratedFrames++;
            }

            Console.log("Frame " + i + "procesado");
            this.updateProgress(i+1, maxChessboardFounded * 2);
        }

        if(this.isCancelled())
            return null;

        if(objectPoints.size() < maxChessboardFounded)
            return null;
        
        this.updateMessage("Estado: Calibrando par de cámaras: "+ this.cam1type +" (esto proceso puede demorar varios minutos)");
        
        Calib3d.calibrateCamera(objectPoints, imagePointsCamera1, result.imageSize,
            result.intrinsic1, result.distCoeffs1, result.rvecs1, result.tvecs1);
    
        this.updateProgress(maxChessboardFounded * 1.2, maxChessboardFounded * 2);
        this.updateMessage("Estado: Calibrando Par de cámaras: "+ this.cam2type +" (esto proceso puede demorar varios minutos)");

        Calib3d.calibrateCamera(objectPoints, imagePointsCamera2, result.imageSize,
            result.intrinsic2, result.distCoeffs2, result.rvecs2, result.tvecs2);
        
        this.updateProgress(maxChessboardFounded * 1.4, maxChessboardFounded * 2);
        
        this.stereoCalibrate(imagePointsCamera1,imagePointsCamera2, result);
        
        this.updateProgress(maxChessboardFounded * 2, maxChessboardFounded * 2);
        this.updateMessage("Estado: Par Cámaras calibradas");

        calibrated = true;
        Console.log("Termina proceso de calibración");

        return result;*/
    }

	private Pair<Mat, Mat> getFrames(int frameIndex) {
        Mat matFrameCamera1 = new Mat();
        Mat matFrameCamera2 = new Mat();

        if (camera1Capture.isOpened() && camera2Capture.isOpened()) {
            Console.log("Reading Frame");
            try {
                camera1Capture.read(matFrameCamera1);
                camera2Capture.read(matFrameCamera2);	

            } catch (Exception e) {
                //TODO Manejar excepción
                e.printStackTrace();
            }
        }
        return new Pair<Mat,Mat>(matFrameCamera1,matFrameCamera2);
    }

    public boolean isCalibrated() {
        return this.calibrated;
    }
    
    private void stereoCalibrate(List<Mat> imagePoints1, List<Mat> imagePoints2, StereoCalibrationResult result)
    {
    	int flags = 0;
    	// flags |= Calib3d.CALIB_SAME_FOCAL_LENGTH;
    	flags |= Calib3d.CALIB_FIX_INTRINSIC;
		flags |= Calib3d.CALIB_USE_INTRINSIC_GUESS;
        flags |= Calib3d.CALIB_FIX_FOCAL_LENGTH;
        flags |= Calib3d.CALIB_ZERO_TANGENT_DIST;
        

        this.updateProgress(maxChessboardFounded * 1.5, maxChessboardFounded * 2);
        this.updateMessage("Estado: Calibrado Stereo, detectando matrices de relacion..");
        
        TermCriteria criteria= new TermCriteria(TermCriteria.MAX_ITER + TermCriteria.EPS, 100, 1e-5);
        Calib3d.stereoCalibrate( objectPoints, imagePoints1, imagePoints2, 
        		result.intrinsic1, result.distCoeffs1, result.intrinsic2, result.distCoeffs2, 
        		result.imageSize, result.R, result.T,result.E,result.F, flags, criteria);
        
        this.updateProgress(maxChessboardFounded * 1.7, maxChessboardFounded * 2);
        this.updateMessage("Estado: Rectificando distorsiones..");

        // rectify..
    	Calib3d.stereoRectify(result.intrinsic1 ,result.distCoeffs1, 
               result.intrinsic2,result.distCoeffs2, result.imageSize, 
               result.R, result.T, result.R1, result.R2, result.P1, result.P2, 
               result.Q, 0, -1); 
    	
    	//flags en 0 (anteultimo), hace que no mantenga las mismas coordenadas de pixeles. 
    	// ajusta la imagen de cada camara.

	}
    
}
