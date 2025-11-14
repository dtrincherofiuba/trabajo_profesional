package ar.uba.fi.tesis.lib.model.pipelinefilters;

import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;

public class GaussianBlur extends PipelineFilter {

	public GaussianBlur(String name) {
		super(name);
	}
	
	/**
	 * Constructor con nombre por defecto
	 * "Gaussian filter"
	 */
	public GaussianBlur() {
		this("Gaussian Blur");
	}
	
	
	/** 
	 * Aplica filtro Gaussiano
	 * https://docs.opencv.org/master/d4/d13/tutorial_py_filtering.html
	 * @param image
	 */
	@Override
	protected void doApplyFilter(ImageWrapper image) {
		//TODO Revisar parámetros de GaussianBlur
		Imgproc.GaussianBlur(image.getImage(), image.getImage(),new Size(9, 9), 2, 2 );
	}

}
