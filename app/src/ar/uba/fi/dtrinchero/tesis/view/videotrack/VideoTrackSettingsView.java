package ar.uba.fi.dtrinchero.tesis.view.videotrack;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import ar.uba.fi.dtrinchero.tesis.presenter.videotrackload.VideoTrackSettingsPresenter;
import ar.uba.fi.tesis.lib.view.AbstractView;
import ar.uba.fi.tesis.lib.view.message.MessageView;
import ar.uba.fi.tesis.lib.view.message.MessageView.MessageStyle;
import ar.uba.fi.tesis.lib.view.video.VideoViewFrameListener;
import ar.uba.fi.tesis.lib.view.video.VideoViewFrameProcessedListener;

public class VideoTrackSettingsView  extends AbstractView<VideoTrackSettingsPresenter> {

	@FXML
	private BorderPane contentBorderPane;
	@FXML
	private GridPane content;
	@FXML
	private HBox previewBox;
	@FXML
	private HBox previewDetectorBox;
	
	@FXML
	private Tab colorSettingsTab;
	@FXML
	private Tab detectorSettingsTab;
	
	@FXML
	private ImageView previewImage;
	@FXML
	private ImageView previewDetectorImage;
	
	@FXML
	private Button btnSave;
	@FXML
	private Button btnCancel;

	private VideoViewFrameProcessedListener colorDetectorVideoFrameListener;
	private VideoViewFrameListener detectorVideoFrameListener;
	
	
	public VideoTrackSettingsView(Stage stage, VideoTrackSettingsPresenter presenter) {
		super(stage, presenter);
	}

	@Override
	protected void initialiseView() {
		ObjectProperty<Image> imageProperty = new SimpleObjectProperty<>();
		ObjectProperty<Image> imageDetectorProperty = new SimpleObjectProperty<>();
		
		previewImage.imageProperty().bind(imageProperty);
		previewImage.fitWidthProperty().bind(previewBox.widthProperty());
		previewDetectorImage.imageProperty().bind(imageDetectorProperty);
		previewDetectorImage.fitWidthProperty().bind(previewDetectorBox.widthProperty());
		
		setColorDetectorVideoFrameListener(new VideoViewFrameProcessedListener(imageProperty));
		setDetectorVideoFrameListener(new VideoViewFrameListener(imageDetectorProperty));


		/*btnBackground.setOnAction(new EventHandler<ActionEvent>() {
			
			@Override
			public void handle(ActionEvent event) {
				try {
					FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(
							"JPG (*.jpg)", "*.jpg");
					FileChooser fileChooser = new FileChooser();
					fileChooser.setTitle("Abrir foto de fondo");
					fileChooser.getExtensionFilters().add(extFilter);

					File file = fileChooser.showOpenDialog(VideoTrackSettingsView.this.getStage());
					
					if(file != null) {
						VideoTrackSettingsView.this.getPresenter().setBackgroundImage(file);
					}

				} catch (Exception e) {
					e.printStackTrace();
					contentBorderPane.setTop((new MessageView("Ha ocurrido un error inesperado.", MessageStyle.DANGER)).getRoot());
					getStage().sizeToScene();
				}
			}
		});*/

		
		btnSave.setOnAction(new EventHandler<ActionEvent>() {
			
			@Override
			public void handle(ActionEvent event) {
				try {
					VideoTrackSettingsView.this.getPresenter().save();
					VideoTrackSettingsView.this.getStage().close();
				} catch (Exception e) {
					e.printStackTrace();
					contentBorderPane.setTop((new MessageView("Ha ocurrido un error inesperado.", MessageStyle.DANGER)).getRoot());
					getStage().sizeToScene();
				}
			}
		});

		btnCancel.setOnAction(new EventHandler<ActionEvent>() {
			
			@Override
			public void handle(ActionEvent event) {
				VideoTrackSettingsView.this.getPresenter().stopPreview();
				VideoTrackSettingsView.this.getStage().close();
			}
		});
		
		getStage().setOnCloseRequest(new EventHandler<WindowEvent>() {
			
			@Override
			public void handle(WindowEvent event) {
				VideoTrackSettingsView.this.getPresenter().stopPreview();
			}
		});
		
	}

	public VideoViewFrameProcessedListener getColorDetectorVideoFrameListener() {
		return colorDetectorVideoFrameListener;
	}

	public void setColorDetectorVideoFrameListener(VideoViewFrameProcessedListener videoFrameListener) {
		this.colorDetectorVideoFrameListener = videoFrameListener;
	}
	
	public VideoViewFrameListener getDetectorVideoFrameListener() {
		return detectorVideoFrameListener;
	}

	public void setDetectorVideoFrameListener(VideoViewFrameListener detectorVideoFrameListener) {
		this.detectorVideoFrameListener = detectorVideoFrameListener;
	}

	public void addColorSettings(Node node) {
		this.colorSettingsTab.setContent(node);
	}
	
	public void addDetectorSettings(Node node) {
		this.detectorSettingsTab.setContent(node);
	}


}
