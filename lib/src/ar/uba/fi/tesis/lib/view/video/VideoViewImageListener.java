package ar.uba.fi.tesis.lib.view.video;

import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.scene.image.Image;
import ar.uba.fi.tesis.lib.model.ImageListener;
import ar.uba.fi.tesis.lib.model.ImageWrapper;

public class VideoViewImageListener extends ImageListener  {
	
	private ObjectProperty<Image> imageProperty;

	
	public VideoViewImageListener(ObjectProperty<Image> imageProperty) {
		super();
		this.imageProperty = imageProperty;
	}

	@Override
	public void update(ImageWrapper imageW) {
		
		final Image image = imageW.matToImage();
		
		Platform.runLater(new Runnable() {
			@Override
			public void run() {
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

}
