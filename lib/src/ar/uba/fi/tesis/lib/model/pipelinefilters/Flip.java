package ar.uba.fi.tesis.lib.model.pipelinefilters;

import org.opencv.core.Core;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;

public class Flip extends PipelineFilter {

	public static enum FlipType {HORIZONTAL, VERTICAL}

	private FlipType type;
	
	public Flip(String name, FlipType type) {
		super(name);
		this.type = type;
	}
	
	public Flip(FlipType type) {
		super("Flip");
		this.type =  type;
	}

	@Override
	protected void doApplyFilter(ImageWrapper image) {
		Core.flip(image.getImage(), image.getImage(), type.ordinal());
	}

}
