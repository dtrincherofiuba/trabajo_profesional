package ar.uba.fi.tesis.lib.view.video;

import ar.uba.fi.tesis.lib.model.Video;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineManager;
import ar.uba.fi.tesis.lib.model.pipelinefilters.ColorHSV;
import ar.uba.fi.tesis.lib.model.pipelinefilters.Contour;
import ar.uba.fi.tesis.lib.model.pipelinefilters.GaussianBlur;
import ar.uba.fi.tesis.lib.view.View;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class VideoProcessedView extends View {

	private final ObjectProperty<Image> imageProcessed = new SimpleObjectProperty<>();
	
	@FXML
	private ImageView videoImage;

	private Video video;
	
	public VideoProcessedView(Video video) {
		super();
		
		this.video = video;
		
		initView();
	}
	
	private void initView() {
		videoImage.imageProperty().bind(imageProcessed);
		videoImage.setPreserveRatio(true);
		
		PipelineManager pipeline = new PipelineManager();
		pipeline.addFilter(new ColorHSV());
		pipeline.addFilter(new GaussianBlur());
		pipeline.addFilter(new Contour());
		//pipeline.addFilter(new Tracking());
		
		//pipeline.addProcessListener(new VideoViewImageListener(imageProcessed));
		
		video.addObserver(pipeline);
		//video.addObserver(new VideoViewFrameListener(imageProcessed));
		
	}
}
