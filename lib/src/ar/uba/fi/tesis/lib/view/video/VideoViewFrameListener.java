package ar.uba.fi.tesis.lib.view.video;

import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.scene.image.Image;
import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.FrameListener;

public class VideoViewFrameListener extends FrameListener  {
	
	private ObjectProperty<Image> imageProperty;

	
	public VideoViewFrameListener(ObjectProperty<Image> imageProperty) {
		super();
		this.imageProperty = imageProperty;
	}

	@Override
	public void update(final Frame frame) {
		
		final Image image = frame.getImage().matToImage();
		
		Platform.runLater(new Runnable() {
			@Override
			public void run() {
				Console.log("Video Frame");

				imageProperty.set(image);
			}
		});
		
	}

	public ObjectProperty<Image> getImageProperty() {
		return imageProperty;
	}

	public void setImageProperty(ObjectProperty<Image> imageProperty) {
		this.imageProperty = imageProperty;
	}
	
	/*@Override
	public void updateCurrentPosition(Integer position, Integer total) {
		if(position != null && total != null) {
			positionSource.set(Formats.formatTime(position)+"/"+Formats.formatTime(total));
			timeSlider.setValue(position);
			timeSlider.setMax(total);
		}
	}*/

}
