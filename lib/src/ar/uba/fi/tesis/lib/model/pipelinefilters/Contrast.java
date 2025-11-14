package ar.uba.fi.tesis.lib.model.pipelinefilters;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;
import ar.uba.fi.tesis.lib.view.pipelinewindow.PipelineWindowController;

public class Contrast extends PipelineFilter {

	private double alpha = 2;
	private double beta = 50;
	
	public Contrast() {
		this("Contrast");
	}
	
	public Contrast(String name) {
		super(name);

		getSettings().addTrackbar("Alpha", 0, 180, 2, new AlphaChangeListener());
		getSettings().addTrackbar("Beta", 0, 100, 50, new BetaChangeListener());
	}

	@Override
	protected void doApplyFilter(ImageWrapper image) {
		image.getImage().convertTo(image.getImage(), image.getImage().type(), alpha, beta);
	}
	
	private class AlphaChangeListener implements ChangeListener<Number> {

		@Override
		public void changed(ObservableValue<? extends Number> observable,
				Number oldValue, Number newValue) {
			if(oldValue != newValue)
				Contrast.this.setChanged();
			Contrast.this.alpha = newValue.doubleValue();
			Contrast.this.applyFilter(getSourceImage());
			Contrast.this.notifyObservers(Contrast.this);
		}
	}
	
	private class BetaChangeListener implements ChangeListener<Number> {

		@Override
		public void changed(ObservableValue<? extends Number> observable,
				Number oldValue, Number newValue) {
			if(oldValue != newValue)
				Contrast.this.setChanged();
			Contrast.this.beta = newValue.doubleValue();
			Contrast.this.applyFilter(getSourceImage());
			Contrast.this.notifyObservers(Contrast.this);
		}
	}

}
