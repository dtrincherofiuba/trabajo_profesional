package ar.uba.fi.tesis.lib.model.pipelinefilters;

import java.util.ArrayList;
import java.util.List;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

import org.opencv.core.Mat;
import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;
import ar.uba.fi.tesis.lib.view.pipelinewindow.PipelineWindowController;

public class CircleDetector extends PipelineFilter {

	private Double[] parameters = { 2d, 39d, 100d, 50d, 0d, 47d };
	private Mat circles = new Mat(); 
	
	public CircleDetector(String name) {
		super(name);
		
		PipelineWindowController window = new PipelineWindowController();
		window.addTrackbar("Ratio Resolucion", 1, 5, 1.5, new ParameterChangeListener(0));
		window.addTrackbar("Min distance", 1, 100, 20, new ParameterChangeListener(1));
		window.addTrackbar("Param 1", 5, 100, 5, new ParameterChangeListener(2));
		window.addTrackbar("Param 2", 0, 100, 100, new ParameterChangeListener(3));
		window.addTrackbar("Min Radios", 0, 50, 12, new ParameterChangeListener(4));
		window.addTrackbar("Max Radios", 0, 50, 30, new ParameterChangeListener(5));
		//setWindow(window);
	}

	public CircleDetector() {
		this("Circle Detector");
	}
	
	public Mat getCircles() {
		return circles;
	}

	public void setCircles(Mat circles) {
		this.circles = circles;
	}
	
	public List<Marker> getMarkers()
	{
		List<Marker> markers = new ArrayList<Marker>();
		for (int i = 0; i < circles.cols(); i++) {
			double[] circle = circles.get(0, i);
			Marker marker = new Marker();
			marker.setX(Math.round(circle[0]));
			marker.setY(Math.round(circle[1]));
			marker.setRadius(Math.round(circle[2]));
			
			markers.add(marker);
		}
		
		return markers;
	}
	
	@Override
	protected void doApplyFilter(ImageWrapper image) {
		
		Imgproc.HoughCircles(image.getImage(), circles, Imgproc.CV_HOUGH_GRADIENT, 
				parameters[0], // dp, 1, ratio de tamaño ('2' divide el tamaño de la imagen)
				parameters[1], // mindist: minimo pixels entre centros de markers.. 20px aprox.
				parameters[2], //highthreshold.. value?
				parameters[3], // acumthreshold.. 0.8, 0.85..(prolijidad de contorno)
				Double.valueOf(parameters[4]).intValue(), //minradius: 15px..
				Double.valueOf(parameters[5]).intValue()); //maxradius: 35/40px?
		
	}
	

	@Override
	public ImageWrapper drawResults(ImageWrapper image) {
		for (int i = 0; i < circles.cols(); i++) {
			double[] circle = circles.get(0, i);

			Point pt = new Point(Math.round(circle[0]), Math.round(circle[1]));
			int radius = (int) Math.round(circle[2]);

			Imgproc.rectangle(image.getImage(), new Point(pt.x-radius, pt.y-radius), 
					new Point(pt.x+radius, pt.y+radius),
					new Scalar(255, 255, 255),2);
		}
		
		return image;
	}
	
	private class ParameterChangeListener implements ChangeListener<Number> {

		private int parameterPosition;

		public ParameterChangeListener(int parameterPosition) {
			super();
			this.parameterPosition = parameterPosition;
		}

		@Override
		public void changed(ObservableValue<? extends Number> observable,
				Number oldValue, Number newValue) {
			
			CircleDetector.this.parameters[parameterPosition] = newValue.doubleValue();
		}
	}

}
