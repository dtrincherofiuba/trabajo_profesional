package ar.uba.fi.dtrinchero.tesis.view.calibrationStereo;

import java.io.File;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ar.uba.fi.dtrinchero.tesis.model.domain.Project.CameraType;
import ar.uba.fi.dtrinchero.tesis.presenter.calibration.CalibrationStereoTestPresenter;
import ar.uba.fi.tesis.lib.view.AbstractView;
import ar.uba.fi.tesis.lib.view.video.VideoViewFrameProcessedListener;

public class CalibrationStereoTestView extends AbstractView<CalibrationStereoTestPresenter> {


    @FXML
    private ComboBox<CameraType> comboCamera;
    @FXML
    private ImageView imageView;
    @FXML
    private ImageView imageStereoView;
    @FXML
    private Label selectedFileLabel;
    @FXML
    private Label selectedStereoFileLabel;
    @FXML
    private Button selectFile;
    @FXML
    private Button selectFileStereo;
    @FXML
    private Button startButton;
    @FXML
    private Button stopButton;

    private StringProperty selectedFileProperty;
    private StringProperty selectedStereoFileProperty;
    private ObjectProperty<Image> imageProperty;
    public ObjectProperty<Image> getImageProperty() {
        return imageProperty;
    }

    private ObjectProperty<Image> imageStereoProperty;
    public ObjectProperty<Image> getImageStereoProperty() {
        return imageStereoProperty;
    }

    private VideoViewFrameProcessedListener previewListener;


    public CalibrationStereoTestView(Stage stage, CalibrationStereoTestPresenter presenter) {
        super(stage, presenter);
    }

    public ImageView getImageView() {
        return imageView;
    }

    public ImageView getImageViewStereo() {
        return imageStereoView;
    }

    public VideoViewFrameProcessedListener getPreviewListener() {
        return previewListener;
    }

    public CameraType getSelectedCameraType() {
        return comboCamera.getValue();
    }

    @Override
    public void initialiseView() {
        selectedFileProperty = new SimpleStringProperty("");
        selectedFileLabel.textProperty().bind(selectedFileProperty);

        selectedStereoFileProperty = new SimpleStringProperty("");
        selectedStereoFileLabel.textProperty().bind(selectedFileProperty);

        comboCamera.getItems().add(CameraType.CAMARA1); //TODO Agregar validacion de que la cámara no fue grabada
        comboCamera.getItems().add(CameraType.CAMARA2); //TODO Agregar validacion de que la cámara no fue grabada

        imageProperty = new SimpleObjectProperty<>();
        imageView.imageProperty().bind(imageProperty);

        imageStereoProperty = new SimpleObjectProperty<>();
        imageStereoView.imageProperty().bind(imageStereoProperty);

        previewListener = new VideoViewFrameProcessedListener(imageProperty);

        getPresenter().init();
    }

    @FXML
    private void handleSelectFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Video");
        File file = fileChooser.showOpenDialog(new Stage());
        if (file != null) {
            selectedFileProperty.set(file.getName());

            getPresenter().setVideo(file);
        }
    }

    @FXML
    private void handleSelectFileStereo() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Stereo Video");
        File file = fileChooser.showOpenDialog(new Stage());
        if (file != null) {
            selectedStereoFileProperty.set(file.getName());

            getPresenter().setVideoStereo(file);
        }
    }

    @FXML
    private void handleStart() {
        getPresenter().startTest();
    }

    @FXML
    private void handleStop() {
        getPresenter().stopTest();
    }

    @FXML
    private void handleCancel() {
        getPresenter().stopTest();
        getStage().close();
    }
}
