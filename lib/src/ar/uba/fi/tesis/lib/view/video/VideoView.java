package ar.uba.fi.tesis.lib.view.video;

import ar.uba.fi.tesis.lib.assets.Resources;
import ar.uba.fi.tesis.lib.model.IVideo;
import ar.uba.fi.tesis.lib.model.Video;
import ar.uba.fi.tesis.lib.view.View;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

public class VideoView extends View implements IVideo {

	private final ObjectProperty<String> positionSource = new SimpleObjectProperty<>();
	
	@FXML
	private Button playButton;
	@FXML
	private Label playTime;
	@FXML
	private Slider timeSlider;
	@FXML
	private ImageView videoImage;
	@FXML
	private HBox mediaBar;

	private ContextMenu menu;
	
	private Video video;

	private BooleanProperty isPlaying;

	public VideoView(Video video) {
		super();
		this.isPlaying = new SimpleBooleanProperty(false);		
		this.video = video;
		this.video.addPlayingListener(isPlaying);
		
		initView();
	}
	
	private void initView() {
		menu = createMenu();
		
		ObjectProperty<Image> imageSource = new SimpleObjectProperty<>();
		getVideoImage().imageProperty().bind(imageSource);
		getVideoImage().setPreserveRatio(true);
		getVideoImage().setOnMousePressed(new EventHandler<MouseEvent>() {

			@Override
			public void handle(MouseEvent event) {
				if(event.isSecondaryButtonDown())
					menu.show(getVideoImage(), event.getScreenX(), event.getScreenY());
				else
					menu.hide();
			}
		});
		
		video.addObserver(new VideoViewFrameListener(imageSource));
		
		playTime.textProperty().bind(positionSource);
		playButton.setGraphic(new ImageView(new Image(Resources.ICON_PLAY)));
		playButton.setOnAction(new EventHandler<ActionEvent>() {
			
			@Override
			public void handle(ActionEvent event) {
				if(video.isPlaying())
					pause();
				else
					play();
			}
		});
		
		timeSlider.setDisable(true);

		isPlaying.addListener((observable, oldValue, newValue) -> {		
			if(newValue) {
				playButton.setGraphic(new ImageView(new Image(Resources.ICON_PAUSE)));
			}
			else {
				playButton.setGraphic(new ImageView(new Image(Resources.ICON_PLAY)));
			}
		});
	}
	
	private ContextMenu createMenu() {
		ContextMenu contextMenu = new ContextMenu();
		
		MenuItem calibrate = new MenuItem("Calibrar");
		contextMenu.getItems().addAll(calibrate);
		
		return contextMenu;
	}

	public ImageView getVideoImage() {
		return videoImage;
	}

	public void setVideoImage(ImageView videoImage) {
		this.videoImage = videoImage;
	}

	@Override
	public void play() {
		video.play();
	}

	@Override
	public void stop() {
		
	}

	@Override
	public void pause() {
		video.pause();
	}

}
