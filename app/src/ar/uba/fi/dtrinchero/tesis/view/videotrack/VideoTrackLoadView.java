package ar.uba.fi.dtrinchero.tesis.view.videotrack;

import java.io.File;
import java.util.List;

import org.apache.commons.lang3.ArrayUtils;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ar.uba.fi.dtrinchero.tesis.model.domain.Project.CameraType;
import ar.uba.fi.dtrinchero.tesis.model.domain.VideoTrack;
import ar.uba.fi.dtrinchero.tesis.presenter.videotrackload.VideoTrackLoadPresenter;
import ar.uba.fi.tesis.lib.view.AbstractView;
import ar.uba.fi.tesis.lib.view.message.MessageView;
import ar.uba.fi.tesis.lib.view.message.MessageView.MessageStyle;

public class VideoTrackLoadView  extends AbstractView<VideoTrackLoadPresenter> {

	private static Integer id = 0;
	private File file;
	
	@FXML
	private BorderPane contentBorderPane;
	
	@FXML
	private Button btnSearchFile;
	@FXML
	private Button btnSave;
	@FXML
	private Button btnCancel;

	@FXML
	private TextField inputTrackName;
	@FXML
	private TextField inputFilePath;
	@FXML
	private ComboBox<CameraType> comboCamera;

		
	public VideoTrackLoadView(Stage stage, VideoTrackLoadPresenter presenter) {
		super(stage, presenter);
	}

	@Override
	protected void initialiseView() {
		
		CameraType[] camTypes = CameraType.values();
		//CameraType[] typesAvail = new CameraType[camTypes.length];
		//int i =0;
		List<VideoTrack> tracks = getPresenter().getProjectPresenter().getProject().getVideoTracks();
		id = tracks.size();
		for (VideoTrack track : tracks) {
			CameraType camType = track.getCameraType();
			camTypes = ArrayUtils.removeElement(camTypes, camType);
		}
		
		comboCamera.getItems().setAll(camTypes); //CameraType.values());
		
		inputTrackName.setText("Pista " + ++id);
		
		btnSearchFile.setOnAction(new EventHandler<ActionEvent>() {
			
			@Override
			public void handle(ActionEvent event) {
				setFile(openVideosDialog());
				
				if(getFile() != null) {
					inputFilePath.setText(getFile().getAbsolutePath());
					inputTrackName.setText(getFile().getName().replaceFirst("[.][^.]+$", ""));
				}
			}
		});
		
		btnSave.setOnAction(new EventHandler<ActionEvent>() {
			
			@Override
			public void handle(ActionEvent event) {
				try {
					if(validate()) {
						VideoTrackLoadView.this.getPresenter().save();
						VideoTrackLoadView.this.getStage().close();
					}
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
				VideoTrackLoadView.this.getStage().close();
			}
		});
	}
	
	private boolean validate() {
		boolean isValid = true;
		String message = "";
		
		if(getTrackNameText().isEmpty()) {
			isValid = false;
			message = "Debe completar el nombre de la pista\n";
		}
		
		if(getFile() == null) {
			isValid = false;
			message = "Debe seleccionar un video";
		}
		if(getCameraType() == null) {
			isValid = false;
			message = "Debe seleccionar un tipo de camara";
		}
		
		if(!isValid) {
			contentBorderPane.setTop((new MessageView(message, MessageStyle.DANGER)).getRoot());
			getStage().sizeToScene();
		}
		return isValid;
	}
	
	private File openVideosDialog() {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Seleccionar video");
		//fileChooser
		//		.setInitialDirectory(new File(Config.VIDEO_PATH));
		//fileChooser.getExtensionFilters().add(
		//		new ExtensionFilter("Video (Avi, Mpg)", "*.avi;*.mpg;*.mp4"));
		return fileChooser.showOpenDialog(getStage());
	}
	
	public File getFile() {
		return file;
	}
	
	public void setFile(File file) {
		this.file = file;
	}

	public String getTrackNameText() {
		return inputTrackName.getText();
	}

	public CameraType getCameraType() {
		return comboCamera.getValue();// .toString();
	}
	
}
