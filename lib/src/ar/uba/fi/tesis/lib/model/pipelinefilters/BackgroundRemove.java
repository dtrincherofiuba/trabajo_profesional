package ar.uba.fi.tesis.lib.model.pipelinefilters;

import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;
import org.opencv.video.BackgroundSubtractorMOG2;
import org.opencv.video.Video;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;

public class BackgroundRemove extends PipelineFilter {

	private BackgroundSubtractorMOG2 backgroundRemover;

	public BackgroundRemove(String name) {
		super(name);
	}
	
	/**
	 * Constructor con nombre por defecto
	 * "BackgroundRemove Filter"
	 */
	public BackgroundRemove() {
		this("Background Remove");
		backgroundRemover = Video.createBackgroundSubtractorMOG2(50,200,false);
	}
	
	
	/** 
	 * Aplica filtro Background Remove
	 * https://docs.opencv.org/master/d4/d13/tutorial_py_filtering.html
	 * @param image
	 */
	@Override
	protected void doApplyFilter(ImageWrapper image) {
		//TODO Revisar parámetros de GaussianBlur
		Mat mask = new Mat();
		backgroundRemover.apply(image.getImage(), image.getImage());
        
		Imgproc.morphologyEx(image.getImage(), image.getImage(), Imgproc.MORPH_OPEN, Mat.ones(3, 3, CvType.CV_8U));
		
		//Core.bitwise_and(image.getImage(), image.getImage(), image.getImage(), mask);


		//Imgproc.GaussianBlur(image.getImage(), image.getImage(),new Size(9, 9), 2, 2 );
	}

}
