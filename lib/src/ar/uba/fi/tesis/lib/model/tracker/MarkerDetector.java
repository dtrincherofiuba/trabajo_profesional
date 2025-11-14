package ar.uba.fi.tesis.lib.model.tracker;

import java.util.ArrayList;
import java.util.List;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint;
import org.opencv.core.MatOfPoint2f;
import org.opencv.core.Point;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

import com.thoughtworks.xstream.annotations.XStreamOmitField;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.view.pipelinewindow.PipelineWindowController;

/**
 * MarkDetector representa a una entidad que detecta 
 * marcadores en un cuadro. settings deteccion:
 * //cam-lateral
	dp 1.5
	mindist: 20px
	highthreshold: 90?
	accumtrhes: 0.8
	minradio: 20px
	maxradio: 40px
	////////
	// cam-perspectiva (falla las primeras)
	dp- 1.5
	mindist: 17px
	highthreshold: 82
	accumtrhes: 24.2
	minradio: 12px
	maxradio: 30px
 *
 */
public class MarkerDetector  {

	private Double[] parameters = { 1.5d, 17d, 85d, 20d, 10d, 40d };//{ 2d, 39d, 100d, 50d, 0d, 47d };
	private Double[] parametersCountour = { 100d, 10d, 100d };
	private Boolean useContour = false;

	@XStreamOmitField
	private Mat circles = new Mat(); 
	@XStreamOmitField
	private PipelineWindowController settings = new PipelineWindowController();
	
	public MarkerDetector() {
		init();
	}
	
	public MarkerDetector(MarkerDetector detector) {
		this.parameters[0] = detector.parameters[0];
		this.parameters[1] = detector.parameters[1];
		this.parameters[2] = detector.parameters[2];
		this.parameters[3] = detector.parameters[3];
		this.parameters[4] = detector.parameters[4];
		this.parameters[5] = detector.parameters[5];

		if(detector.parametersCountour != null) {
			this.parametersCountour[0] = detector.parametersCountour[0];
			this.parametersCountour[1] = detector.parametersCountour[1];
			this.parametersCountour[2] = detector.parametersCountour[2];
		}
		init();
	}

	/** 
	 * Inicializa la vista de configuración
	 * 
	 * dp: This parameter is the inverse ratio of the accumulator resolution to the image resolution (see Yuen et al. for more details). Essentially, the larger the dp gets, the smaller the accumulator array gets.
	 * minDist: Minimum distance between the center (x, y) coordinates of detected circles. If the minDist is too small, multiple circles in the same neighborhood as the original may be (falsely) detected. If the minDist is too large, then some circles may not be detected at all.
	 * param1: Gradient value used to handle edge detection in the Yuen et al. method.
	 * param2: Accumulator threshold value for the cv2.HOUGH_GRADIENT method. The smaller the threshold is, the more circles will be detected (including false circles). The larger the threshold is, the more circles will potentially be returned.
	 * minRadius: Minimum size of the radius (in pixels).
	 * maxRadius: Maximum size of the radius (in pixels).
	 */
	private void init() {
		getSettings().addTrackbar("DP", 1, 3, parameters[0], new ParameterChangeListener(0));
		getSettings().addTrackbar("Min Dist", 1, 100, parameters[1], new ParameterChangeListener(1));
		getSettings().addTrackbar("Higher Threshold", 1, 100, parameters[2], new ParameterChangeListener(2));
		getSettings().addTrackbar("Accumulator threshold ", 1, 100, parameters[3], new ParameterChangeListener(3));
		getSettings().addTrackbar("Radio Minimo", 1, 150, parameters[4], new ParameterChangeListener(4));
		getSettings().addTrackbar("Radio Maximo", 10, 150, parameters[5], new ParameterChangeListener(5));
		// getSettings().addCheckBox("New Contour", new ChangeListener<Boolean>() {
		// 	@Override
		// 	public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
		// 		useContour = newValue;
		// 	}
			
		// });

		// getSettings().addTrackbar("Threshold", 0, 255, parametersCountour[0], new ParameterChangeListener(0));
		// getSettings().addTrackbar("Area Minimo", 0, 200, parametersCountour[1], new ParameterChangeListener(1));
		// getSettings().addTrackbar("Area Maximo", 0, 200, parametersCountour[2], new ParameterChangeListener(2));
	}

	
	/** 
	 * Detecta circulos en una imagen.
	 * @param image
	 */
	public void detect(ImageWrapper image) {
		circles = new Mat(); 
		if(!useContour) {
			Imgproc.HoughCircles(image.getImage(), circles, Imgproc.CV_HOUGH_GRADIENT, 
					parameters[0], // dp, 1, ratio de tamaño ('2' divide el tamaño de la imagen)
					parameters[1], // mindist: minimo pixels entre centros de markers.. 20px aprox.
					parameters[2], //highthreshold.. value?
					parameters[3], // acumthreshold.. 0.8, 0.85..(prolijidad de contorno)
					Double.valueOf(parameters[4]).intValue(), //minradius: 15px..
					Double.valueOf(parameters[5]).intValue()); //maxradius: 35/40px?
		} else {
			circles = findCirclesUsingContours(image);
		}
	}

	public Mat findCirclesUsingContours(ImageWrapper image) {
		Mat edges = new Mat();
        //Imgproc.Canny(image.getImage(), edges, 100, 200);

        // Find contours
        List<MatOfPoint> contours = new ArrayList<>();
        Mat hierarchy = new Mat();
        Imgproc.findContours(edges, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE);

        // Prepare the Mat to store circles [x, y, radius]
        Mat circles = new Mat(contours.size(), 1, CvType.CV_32FC3);

        // Loop through the contours and filter for circular shapes
        int circleIndex = 0;
        for (MatOfPoint contour : contours) {
            // Convert contour to MatOfPoint2f to use minEnclosingCircle
            MatOfPoint2f contour2f = new MatOfPoint2f(contour.toArray());

            // Get minimum enclosing circle
            Point center = new Point();
            float[] radius = new float[1];
            Imgproc.minEnclosingCircle(contour2f, center, radius);

            // Calculate contour area and circle area
            double contourArea = Imgproc.contourArea(contour);
            double circleArea = Math.PI * Math.pow(radius[0], 2);

            // Filter based on circularity and area size
            double circularity = contourArea / circleArea;
            if (contourArea > parametersCountour[1]) {
                // Add the circle to the Mat [x, y, radius]
                circles.put(circleIndex, 0, new float[]{(float) center.x, (float) center.y, radius[0]});
                circleIndex++;
            }
        }

        // Resize the Mat to include only detected circles
        return circles.rowRange(0, circleIndex);
    }
	
	
	/**
	 * Detecta circulos en un frame
	 * @param currentFrame
	 */
	public void detect(Frame currentFrame) {
		detect(currentFrame.getPostProcessedImage());
		
		currentFrame.setUntaggedMarkers(getMarkers());
	}
	
	
	/** 
	 * De vuelve una lista de marcadores con los circulos detectados
	 * @return List<Marker>
	 */
	public List<Marker> getMarkers()
	{
		List<Marker> markers = new ArrayList<Marker>();
		for (int i = 0; i < circles.cols(); i++) {
			//double[] circle = circles.get(0, i); //comento para reducir memoria.
			Marker marker = new Marker();
			marker.setX(Math.round(circles.get(0, i)[0]));
			marker.setY(Math.round(circles.get(0, i)[1]));
			marker.setRadius(Math.round(circles.get(0, i)[2]));
			
			markers.add(marker);
		}
		
		return markers;
	}

	
	/** 
	 * Devuelve la ventana de configuración
	 * @return PipelineWindowController
	 */
	public PipelineWindowController getSettings() {
		return settings;
	}

	
	/** 
	 * Setea la ventana de configuración
	 * @param settings
	 */
	public void setSettings(PipelineWindowController settings) {
		this.settings = settings;
	}
	
	
	/** 
	 * Dibuja en la imagen pasada por parámetro 
	 * un rectangulo verde con un circulo rojo en su centro
	 * por cada marcadador en el listado pasado por parámetro
	 * @param markers
	 * @param original
	 */
	public void drawResults(List<Marker> markers, ImageWrapper original) {
		for(Marker marker : markers) {
			Imgproc.rectangle(original.getImage(),
					new Point(marker.getX()-marker.getRadius(), marker.getY()-marker.getRadius()), 
					new Point(marker.getX()+marker.getRadius(), marker.getY()+marker.getRadius()),
					new Scalar(255, 255, 255),2);
			Imgproc.circle(original.getImage(), new Point(marker.getX(),marker.getY()), 5, new Scalar(0,0,255));
		}
	}

	/** 
	 * Este metodo lo usar XStream al momento de deserializar.
	 * Sirve para como default constructor
	 * @return Object
	 */
	private Object readResolve() {
		circles = new Mat(); 
		settings = new PipelineWindowController();

        return this;
    }
	
	
	/**
	 * Listener para actualizar los parámetros de MarkDetector
	 * cuando se modifican los settings
	 */
	private class ParameterChangeListener implements ChangeListener<Number> {

		private int parameterPosition;
		
		public ParameterChangeListener(int parameterPosition) {
			super();
			this.parameterPosition = parameterPosition;
		}

		@Override
		public void changed(ObservableValue<? extends Number> observable,
				Number oldValue, Number newValue) {
			if(oldValue != newValue)
				MarkerDetector.this.parameters[parameterPosition] = newValue.doubleValue();
		}
	}
	
	private class ParameterCountorChangeListener implements ChangeListener<Number> {

		private int parameterPosition;
		
		public ParameterCountorChangeListener(int parameterPosition) {
			super();
			this.parameterPosition = parameterPosition;
		}

		@Override
		public void changed(ObservableValue<? extends Number> observable,
				Number oldValue, Number newValue) {
			if(oldValue != newValue)
				MarkerDetector.this.parametersCountour[parameterPosition] = newValue.doubleValue();
		}
	}
}
