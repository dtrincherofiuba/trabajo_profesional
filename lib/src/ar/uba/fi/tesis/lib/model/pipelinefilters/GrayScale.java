package ar.uba.fi.tesis.lib.model.pipelinefilters;

import org.opencv.imgproc.Imgproc;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;

public class GrayScale extends PipelineFilter {

	public GrayScale(String name) {
		super(name);
	}
	
	public GrayScale() {
		this("GrayScale");
	}

	@Override
	protected void doApplyFilter(ImageWrapper image) {
		Imgproc.cvtColor(image.getImage(), image.getImage(), Imgproc.COLOR_BGR2GRAY);
	}

}
