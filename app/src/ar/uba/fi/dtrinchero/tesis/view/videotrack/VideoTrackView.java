package ar.uba.fi.dtrinchero.tesis.view.videotrack;

import java.io.File;

import ar.uba.fi.dtrinchero.tesis.model.domain.VideoTrack;
import ar.uba.fi.dtrinchero.tesis.presenter.project.ProjectPresenter;
import ar.uba.fi.dtrinchero.tesis.presenter.videotrackload.VideoTrackSettingsPresenter;
import ar.uba.fi.dtrinchero.tesis.presenter.videotrackprocess.VideoTrackProcessPresenter;
import ar.uba.fi.tesis.lib.assets.Resources;
import ar.uba.fi.tesis.lib.view.ModalStage;
import ar.uba.fi.tesis.lib.view.video.VideoView;
import de.jensd.fx.glyphs.GlyphsDude;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.WindowEvent;

public class VideoTrackView extends VideoView {

	@FXML
	private AnchorPane content;

	@FXML
	private HBox contentHBox;

	@FXML
	private MenuButton trackMenuButton;

	@FXML
	private MenuItem settingsMenuButton;

	//@FXML
	//private MenuItem calibrationMenuButton;

	@FXML
	private MenuItem processMenuButton;
	
	@FXML
	private MenuItem removeMenuButton;

	@FXML
	private Label trackLabel;

	@FXML
	private Label trackCalibrated;
	@FXML
	private Label trackProcessed;
	@FXML
	private Label trackRenderized;
	
	@FXML
	private Button nextButton;

	private VideoTrack videoTrack;
	private ProjectPresenter projectPresenter;

	public VideoTrackView(VideoTrack videoTrack, ProjectPresenter projPresenter) {
		super(videoTrack.getVideo());
		this.setVideoTrack(videoTrack);
		this.projectPresenter = projPresenter;

		initView();
	}

	private void initView() {
		getVideoImage().fitHeightProperty().bind(content.heightProperty());

		nextButton.setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.STEP_FORWARD));
		nextButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent event) {
				videoTrack.next();
			}
		});

		trackLabel.setText(videoTrack.getName()+" - Tipo: "+videoTrack.getCameraType().toString());
		trackMenuButton.setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.BARS));

		settingsMenuButton.setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.WRENCH));
		settingsMenuButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent event) {
				ModalStage stage = new ModalStage();
				stage.setTitle("Configuracion de pista: "
						+ videoTrack.getName());

				VideoTrackSettingsPresenter presenter = new VideoTrackSettingsPresenter(getVideoTrack());
				VideoTrackSettingsView view = new VideoTrackSettingsView(stage, presenter);

				view.showAsModal(getRoot().getScene().getWindow());
				presenter.init();
			}
		});
		
		removeMenuButton.setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TRASH));
		removeMenuButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				// remove track...
				removeVideoTrackView();
			}
		});

		videoTrack.onTrackCalibrated(new ChangeListener<Boolean>(){
			@Override
			public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
				videoCalibrateStatus(newValue);
			}
		});
		videoTrack.onTrackProcessed(new ChangeListener<Boolean>(){
			@Override
			public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
				videoProcessStatus(newValue);
				if( newValue == false) {
					videoRenderStatus(newValue);
				}
			}
		});
		
		videoTrack.onTrackRenderized(new ChangeListener<Boolean>(){
			@Override
			public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
				videoRenderStatus(newValue);
			}
		});
		
		videoCalibrateStatus(videoTrack.isCalibrated());
		videoProcessStatus(videoTrack.isProcessed());
		videoRenderStatus(videoTrack.isRenderized());
		
		
		/*calibrationMenuButton.setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.VIDEO_CAMERA));
		calibrationMenuButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent event) {
				ModalStage stage = new ModalStage();
				stage.setTitle("Calibrar camara <id>");
				
				CalibrationPresenter presenter = new CalibrationPresenter(getVideoTrack());
				CalibrationView view = new CalibrationView(stage, presenter);
				view.showAsModal(getRoot().getScene().getWindow());
			}
		});*/

		processMenuButton.setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.BOLT));
		processMenuButton.setOnAction(new EventHandler<ActionEvent>() {
			
			@Override
			public void handle(ActionEvent event) {

				ModalStage stage = new ModalStage();
				stage.setTitle("Procesando "
						+ videoTrack.getName());

				VideoTrackProcessPresenter presenter = new VideoTrackProcessPresenter(getVideoTrack(), projectPresenter.getProjectFile() );
				VideoTrackProcessView view = new VideoTrackProcessView(stage, presenter);

				view.showAsWindow(getRoot().getScene().getWindow());

				stage.setOnHiding(new EventHandler<WindowEvent>() {
					@Override
					public void handle(WindowEvent event) {
						videoTrack.isProcessed(); //check de mensaje..
						checkIsRenderVideo();
					}
				});
				
			}
		});
	}

	protected void removeVideoTrackView() {
		projectPresenter.removeVideoTrack(this);
	}
	
	protected void checkIsRenderVideo() {
		if (!this.videoTrack.isRenderized()) {
			projectPresenter.updateRenderState(false);
		}
	}
	
	private File exportDialog() {
		FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(
				"CSV (*.csv)", "*.csv");
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Exportar proyecto");
		fileChooser.getExtensionFilters().add(extFilter);

		return fileChooser.showSaveDialog(this.getRoot().getScene().getWindow());
	}

	public VideoTrack getVideoTrack() {
		return videoTrack;
	}

	public void setVideoTrack(VideoTrack videoTrack) {
		this.videoTrack = videoTrack;
	}

	private void videoCalibrateStatus(boolean calibrated) {
		if(calibrated) {
			trackCalibrated.setText("Calibrada");
			trackCalibrated.getStyleClass().clear();
			trackCalibrated.getStyleClass().add("track-calibrated");
		} else  {
			trackCalibrated.setText("Sin calibrar");
			trackCalibrated.getStyleClass().clear();
			trackCalibrated.getStyleClass().add("track-notcalibrated");
		}
	}
	
	@Override
	public void play() {
		videoTrack.play();
	}

	private void videoProcessStatus(boolean processed) {
		if(processed) {
			trackProcessed.setText("Camara Procesada");
		} else  {
			trackProcessed.setText("");
			
		}
	}

	private void videoRenderStatus(boolean renderized) {
		if(renderized) {
			trackRenderized.setText("Camara Renderizada 3D");
		} else  {
			trackRenderized.setText("");
			
		}
	}
	
}
