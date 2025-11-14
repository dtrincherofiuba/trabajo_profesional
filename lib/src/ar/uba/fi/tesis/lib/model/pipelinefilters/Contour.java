package ar.uba.fi.tesis.lib.model.pipelinefilters;

import java.util.ArrayList;
import java.util.List;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint;
import org.opencv.core.MatOfPoint2f;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;
import ar.uba.fi.tesis.lib.view.pipelinewindow.PipelineWindowController;

public class Contour extends PipelineFilter {

	private double thresh = 100;
	private Double areaMin = 10d;
	private Double areaMax = 100d;
	private List<MatOfPoint> finalContours = new ArrayList<MatOfPoint>();

	public Contour() {
		this("Contour");
	}

	public Contour(String name) {
		super(name);

		PipelineWindowController window = new PipelineWindowController();
		window.addTrackbar("Threshold", 0, 255, thresh, new ThresholdListener());
		window.addTrackbar("Area Maxima", 0, 50000, areaMax, new AreaMaxListener());
		window.addTrackbar("Area Minima", 0, 50000, areaMin, new AreaMinListener());
		//setWindow(window);
	}

	public List<MatOfPoint> getFinalContours() {
		return finalContours;
	}

	public void setFinalContours(List<MatOfPoint> finalContours) {
		this.finalContours = finalContours;
	}

	@Override
	protected void doApplyFilter(ImageWrapper image) {

		final List<MatOfPoint> contours = new ArrayList<>();
		final Mat hierarchy = new Mat();
		getFinalContours().clear();
		
		Imgproc.threshold(image.getImage(), image.getImage(), thresh, 255,
				Imgproc.THRESH_BINARY);
		
		Imgproc.findContours(image.getImage(), contours, hierarchy,
				Imgproc.RETR_TREE, Imgproc.CHAIN_APPROX_SIMPLE);
		Imgproc.cvtColor(image.getImage(), image.getImage(),
				Imgproc.COLOR_GRAY2BGR);

		for (int i = 0; i < contours.size(); i++) {
			MatOfPoint2f contour = new MatOfPoint2f(contours.get(i).toArray());
			MatOfPoint2f countourPoly = new MatOfPoint2f();

			// double approxDistance = Imgproc.arcLength(contour2f, true)*0.02;
			Imgproc.approxPolyDP(contour, countourPoly, 3, true);
			MatOfPoint points = new MatOfPoint(countourPoly.toArray());
			Double contourArea = Imgproc.contourArea(points);

			if (contourArea < areaMax && contourArea > areaMin) {
				getFinalContours().add(points);
				Rect rect = Imgproc.boundingRect(points);
				Imgproc.rectangle(image.getImage(), rect.br(), rect.tl(),
						new Scalar(0, 255, 0));
			}
		}
	}

	private class ThresholdListener implements ChangeListener<Number> {

		@Override
		public void changed(ObservableValue<? extends Number> observable,
				Number oldValue, Number newValue) {
			if (oldValue != newValue)
				Contour.this.setChanged();

			Contour.this.thresh = newValue.doubleValue();
			Contour.this.applyFilter(getSourceImage());
			Contour.this.notifyObservers(Contour.this);
		}

	}

	private class AreaMaxListener implements ChangeListener<Number> {

		@Override
		public void changed(ObservableValue<? extends Number> observable,
				Number oldValue, Number newValue) {
			if (oldValue != newValue)
				Contour.this.setChanged();

			Contour.this.areaMax = newValue.doubleValue();
			Contour.this.applyFilter(getSourceImage());
			Contour.this.notifyObservers(Contour.this);
		}

	}
	
	private class AreaMinListener implements ChangeListener<Number> {

		@Override
		public void changed(ObservableValue<? extends Number> observable,
				Number oldValue, Number newValue) {
			if (oldValue != newValue)
				Contour.this.setChanged();

			Contour.this.areaMin = newValue.doubleValue();
			Contour.this.applyFilter(getSourceImage());
			Contour.this.notifyObservers(Contour.this);
		}

	}

}
