package ar.uba.fi.dtrinchero.tesis.view.calibrationTrack;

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
import ar.uba.fi.dtrinchero.tesis.presenter.calibration.CalibrationTrackPresenter;
import ar.uba.fi.tesis.lib.view.AbstractView;
import ar.uba.fi.tesis.lib.view.video.VideoViewFrameProcessedListener;

public class CalibrationTrackView extends AbstractView<CalibrationTrackPresenter> {


    @FXML
    private ComboBox<CameraType> comboCamera;
    @FXML
    private ImageView imageView;
    @FXML
    private Slider progressSlider;
    @FXML
    private Label clickCountLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label selectedFileLabel;
    @FXML
    private Button selectFile;
    @FXML
    private Button startButton;
    @FXML
    private Button stopButton;
    @FXML
    private Button calibrateButton;
    @FXML
    private TextField numHorCorners;
    @FXML
    private TextField numVertCorners;
    @FXML
    private TextField sizeChessboard;


    private BooleanProperty calibrating;
    private StringProperty selectedFileProperty;
    private ObjectProperty<Image> imageProperty;
    private VideoViewFrameProcessedListener previewListener;

    public CalibrationTrackView(Stage stage, CalibrationTrackPresenter presenter) {
        super(stage, presenter);
    }

    public int getNumCornersHor() {
        return Integer.valueOf(numHorCorners.getText());
    }

    public int getNumCornersVert() {
        return Integer.valueOf(numVertCorners.getText());
    }

    public int getChessboardSize() {
        return Integer.valueOf(sizeChessboard.getText());
    }

    public Slider getSlider() {
        return progressSlider;
    }

    public Label getStatusLabel() {
        return statusLabel;
    }

    public VideoViewFrameProcessedListener getPreviewListener() {
        return previewListener;
    }

    public Label getClickLabel() {
        return clickCountLabel;
    }

    public CameraType getSelectedCameraType() {
        return comboCamera.getValue();
    }

    @Override
    public void initialiseView() {
        calibrating = new SimpleBooleanProperty(false);
        calibrating.addListener((observable, oldValue, newValue) -> {
            if(newValue) {
                startButton.setVisible(false);
                stopButton.setVisible(true);
                numHorCorners.setDisable(true);
                numVertCorners.setDisable(true);
                comboCamera.setDisable(true);
                selectFile.setDisable(true);


            } else {
                startButton.setVisible(true);
                stopButton.setVisible(false);
                numHorCorners.setDisable(false);
                numVertCorners.setDisable(false);
                comboCamera.setDisable(false);
                selectFile.setDisable(false);
            }
        });

        selectedFileProperty = new SimpleStringProperty("");
        selectedFileLabel.textProperty().bind(selectedFileProperty);

        comboCamera.getItems().setAll(CameraType.values()); //TODO Agregar validacion de que la cámara no fue grabada

        imageProperty = new SimpleObjectProperty<>();
        imageView.imageProperty().bind(imageProperty);
        previewListener = new VideoViewFrameProcessedListener(imageProperty);

        getPresenter().getCalibrationResult().addListener(new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> observable, Number oldValue, Number newValue) {
                if(newValue.doubleValue() < 1d) {
                        statusLabel.setText("Calibración Correcta. RMS: " + newValue.toString());
                } else {
                    statusLabel.setText("Calibración Incorrecta. RMS: " + newValue.toString());
                }
            }
        });
    }

    @FXML
    private void handleSelectFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Image File");
        File file = fileChooser.showOpenDialog(new Stage());
        if (file != null) {
            selectedFileProperty.set(file.getName());

            getPresenter().setVideo(file);
        }
    }

    @FXML
    private void handleImageClick() {
        if(calibrating.getValue()) {
            getPresenter().selectImage();
        }
    }

    @FXML
    private void handleStart() {
        calibrating.set(true);
        getPresenter().startCalibration();
    }

    @FXML
    private void handleStop() {
        calibrating.set(false);
        getPresenter().stopCalibration();
    }

    @FXML
    private void handleCalibrate() {
        getPresenter().calculateCalibration();
    }

    @FXML
    private void handleReset() {
        getPresenter().reset();
    }

    @FXML
    private void handleSave() {
        calibrating.set(false);
        getPresenter().save();
        getStage().close();
    }

    @FXML
    private void handleCancel() {
        getPresenter().stopCalibration();
        getStage().close();

    }
}
