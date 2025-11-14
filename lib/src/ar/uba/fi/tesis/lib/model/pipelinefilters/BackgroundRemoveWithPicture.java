package ar.uba.fi.tesis.lib.model.pipelinefilters;

import java.io.File;

import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

public class BackgroundRemoveWithPicture extends PipelineFilter {

	private Mat background = null;
	private double umbral = 20;

	public BackgroundRemoveWithPicture(String name) {
		super(name);

		getSettings().addTrackbar("Umbral", 0, 255, 20, new ThreadholdChangeListener());
	}
	
	/**
	 * Constructor con nombre por defecto
	 * "BackgroundRemove Filter"
	 */
	public BackgroundRemoveWithPicture() {
		this("Background Remove");
	}

	public BackgroundRemoveWithPicture(File file) {
		this();
		
		setBackgroundImage(file);
	}

	public void setBackgroundImage(File file) {
		background = Imgcodecs.imread(file.getAbsolutePath());
	}
	
	
	/** 
	 * Aplica filtro Background Remove
	 * https://docs.opencv.org/master/d4/d13/tutorial_py_filtering.html
	 * @param image
	 */
	@Override
	protected void doApplyFilter(ImageWrapper image) {

		Mat foreground = image.getImage();

		/*if(background != null) {
			System.out.println("Background Size" + background.size());
			System.out.println("Foreground Size" + foreground.size());

			BackgroundSubtractorMOG2 backgroundSubtractor =  Video.createBackgroundSubtractorMOG2();
			backgroundSubtractor.apply(background, new Mat(), 1);

			Mat mask = new Mat();
			backgroundSubtractor.apply(foreground, mask, 0);

			Imgproc.morphologyEx(mask, mask, Imgproc.MORPH_OPEN, Mat.ones(3, 3, CvType.CV_8U));
        	Imgproc.morphologyEx(mask, mask, Imgproc.MORPH_CLOSE, Mat.ones(3, 3, CvType.CV_8U));

			Mat result = new Mat();
			Core.bitwise_and(foreground, foreground, result, mask);

			image.setImage(result);
		} */


		if (background != null && background.size().equals(foreground.size())) {
            // Subtract the background from the foreground
            Mat diff = new Mat();
            Core.absdiff(foreground, background, diff);

            // Convert to grayscale
            Mat grayDiff = new Mat();
            Imgproc.cvtColor(diff, grayDiff, Imgproc.COLOR_BGR2GRAY);

            // Threshold the difference to create a binary mask
            Mat mask = new Mat();
            Imgproc.threshold(grayDiff, mask, umbral, 255, Imgproc.THRESH_BINARY);

            // Apply morphological operations to clean up the mask
            Imgproc.morphologyEx(mask, mask, Imgproc.MORPH_OPEN, Mat.ones(3, 3, CvType.CV_8U));
            Imgproc.morphologyEx(mask, mask, Imgproc.MORPH_CLOSE, Mat.ones(3, 3, CvType.CV_8U));

            // Use the mask to remove the background
            Mat result = new Mat();
            Core.bitwise_and(foreground, foreground, result, mask);

            image.setImage(result);
        } else {
            System.out.println("The background and foreground images must be of the same size.");
        }
	}

	private class ThreadholdChangeListener implements ChangeListener<Number> {

		@Override
		public void changed(ObservableValue<? extends Number> observable,
				Number oldValue, Number newValue) {
			if(oldValue != newValue)
				BackgroundRemoveWithPicture.this.setChanged();
			
			BackgroundRemoveWithPicture.this.umbral = newValue.doubleValue();
			BackgroundRemoveWithPicture.this.applyFilter(getSourceImage());
			BackgroundRemoveWithPicture.this.notifyObservers(BackgroundRemoveWithPicture.this);
		}
	}
}
