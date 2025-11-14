package ar.uba.fi.dtrinchero.tesis.view.videotrack;

import java.io.File;
import java.util.List;

import ar.uba.fi.dtrinchero.tesis.presenter.videotrackprocess.VideoTrackProcessPresenter;
import ar.uba.fi.tesis.lib.model.IEventListener;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.model.Marker.MarkerName;
import ar.uba.fi.tesis.lib.view.AbstractView;
import ar.uba.fi.tesis.lib.view.DialogBuilder;
import ar.uba.fi.tesis.lib.view.DialogBuilder.IDialogEventHandler;
import ar.uba.fi.tesis.lib.view.DialogBuilder.IDialogStage;
import ar.uba.fi.tesis.lib.view.message.MessageView;
import ar.uba.fi.tesis.lib.view.message.MessageView.MessageStyle;
import ar.uba.fi.tesis.lib.view.tracker.tagger.IMarkerListView;
import ar.uba.fi.tesis.lib.view.video.VideoViewImageListener;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.ChoiceBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class VideoTrackProcessView extends AbstractView<VideoTrackProcessPresenter> implements IMarkerListView, IEventListener {

	@FXML
	private BorderPane contentBorderPane;

    @FXML
	private StackPane imageContainerPane;

    @FXML
    private Button processButton;

    @FXML
    private Button nextButton;

    @FXML
    private Button cancelButton;

    @FXML
    private TableView<Marker> markersTable;

    @FXML
    private TableColumn<Marker, Integer> markerIdColumn;

    @FXML
    private TableColumn<Marker, Marker.MarkerName> markerNameColumn;

    @FXML
    private TableColumn<Marker, Boolean> markerEmulatedColumn;

    @FXML
    private TableColumn<Marker, String> markerPositionColumn;

    @FXML
    private ImageView imagePreview;

    @FXML
    private Label mousePositionLabel;

    private VideoViewImageListener previewListener;

    public VideoTrackProcessView(Stage stage, VideoTrackProcessPresenter presenter) {
        super(stage, presenter);
    }

    @Override
    protected void initialiseView() {
        ObjectProperty<Image> imageProperty = new SimpleObjectProperty<>();

        imagePreview.imageProperty().bind(imageProperty);
        /*imagePreview.imageProperty().addListener((obs, oldImage, newImage) -> {
            if (newImage != null) {
                double imageWidth = newImage.getWidth();
                double imageHeight = newImage.getHeight();

                // Set the StackPane to the size of the image
                imageContainerPane.setPrefWidth(imageWidth);
                imageContainerPane.setPrefHeight(imageHeight);

                // Optionally, resize the ImageView to fit the image exactly
                imagePreview.setFitWidth(imageWidth);
                imagePreview.setFitHeight(imageHeight);

                 // Get the height of the center and bottom regions
                 double centerHeight = contentBorderPane.getCenter() != null ? contentBorderPane.getCenter().prefHeight(-1) : 0;
                 double bottomHeight = contentBorderPane.getBottom() != null ? contentBorderPane.getBottom().prefHeight(-1) : 0;
 
                 // Resize the BorderPane to match the size of the image plus the height of the center and bottom regions
                 //contentBorderPane.setPrefWidth(imageWidth);
                 contentBorderPane.setPrefHeight(imageHeight + centerHeight + bottomHeight);

                updateParentContent();
            }
        });*/
        imagePreview.addEventHandler(MouseEvent.MOUSE_MOVED, event -> updateMousePosition(event));
        imagePreview.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> updateSelectedMarkerData(event));

        setPreviewListener(new VideoViewImageListener(imageProperty));

        markersTable.setEditable(true);
        markersTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Marker>() {

            @Override
            public void changed(ObservableValue<? extends Marker> observable, Marker oldValue, Marker newValue) {
                if(newValue != null)
                    getPresenter().selectMarker(newValue);
            }
            
        });
        markersTable.itemsProperty().addListener((obs, oldItems, newItems) -> resizeTableView());
        markersTable.getItems().addListener((ListChangeListener<Marker>) change -> resizeTableView());

        markerIdColumn.setCellValueFactory(new PropertyValueFactory<Marker, Integer>("id"));
        markerEmulatedColumn.setCellValueFactory(new PropertyValueFactory<Marker, Boolean>("emulated"));
        markerPositionColumn.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(cellData.getValue().toString());
        });

        markerNameColumn.setCellFactory(ChoiceBoxTableCell.forTableColumn(MarkerName.values()));
        markerNameColumn.setCellValueFactory(new PropertyValueFactory<Marker, MarkerName>("name"));
        markerNameColumn.setOnEditCommit(data -> {
            data.getRowValue().setId(data.getNewValue().ordinal());
            data.getRowValue().setName(data.getNewValue());
            markersTable.refresh();
        });

        processButton.setOnAction(new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent event) {
                // cambio file por el nombre del videotrack..
				getPresenter().process("", "", "",  VideoTrackProcessView.this);
                nextButton.setDisable(false);
                processButton.setDisable(true);
                
				/*File file = exportDialog();
				
                if (file != null) {
                    String fileName = file.getName();  
                    String fileExtension = fileName.substring(fileName.lastIndexOf(".") + 1, file.getName().length());

                    getPresenter().process(file.getParent(),file.getName(), fileExtension,  VideoTrackProcessView.this);
                    
                    nextButton.setDisable(false);
                    processButton.setDisable(true);
				}*/
			}		
        });

        nextButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
			public void handle(ActionEvent event) {

                if(getPresenter().validateTagging()) {
                    getPresenter().taggedFinished();

                    //VideoTrackProcessView.this.contentBorderPane.setTop((new MessageView("Aguarde mientras se procesa la pista", MessageStyle.WARNING)).getRoot());
                    //VideoTrackProcessView.this.nextButton.setDisable(true);
                    VideoTrackProcessView.this.cancelButton.setDisable(true);
                    //VideoTrackProcessView.this.getStage().close();
                }
                else {
                    DialogBuilder builder = new DialogBuilder();
                    builder.setTitle("Advertencia");
                    builder.setMessage("Hay marcadores sin etiquetar o etiquetas repetidas");
                    builder.setNeutralButton("Aceptar", new IDialogEventHandler() {
                        
                        @Override
                        public void handle(ActionEvent event, IDialogStage stage) {
                            stage.dismiss();
                        }
                    });
                    
                    builder.show();
                }

			}	
        });

        cancelButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
			public void handle(ActionEvent event) {
                getStage().close();
			}	
        });
        
    }

    private File exportDialog() {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Exportar proyecto");
		fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
            "CSV (*.csv)", "*.csv"));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
            "JSON (*.json)", "*.json"));

		return fileChooser.showSaveDialog(this.getRoot().getScene().getWindow());
	}

    @Override
    public void updateMarkerList(List<Marker> markers) {
        markersTable.getItems().setAll(markers);
        markersTable.refresh();

    }

    public VideoViewImageListener getPreviewListener() {
        return previewListener;
    }

    public void setPreviewListener(VideoViewImageListener previewListener) {
        this.previewListener = previewListener;
    }

    private void updateMousePosition(MouseEvent event) {
        double x = event.getX();
        double y = event.getY();
        mousePositionLabel.setText(String.format("Mouse Position: [%.0f, %.0f]", x, y));
    }

    private void updateSelectedMarkerData(MouseEvent event) {
        Double x = event.getX();
        Double y = event.getY();

        // Get the selected Marker
        Marker selectedMarker = markersTable.getSelectionModel().getSelectedItem();

        if (selectedMarker != null) {
            // Update the selected marker data with the mouse coordinates or other logic
            selectedMarker.setX(x.longValue());
            selectedMarker.setY(y.longValue());

            // Refresh the TableView to show the updated data
            markersTable.refresh();
        }
    }

    @Override
    public void handleEvent() {
        Platform.runLater(new Runnable() {
			@Override
			public void run() {
				VideoTrackProcessView.this.contentBorderPane.setTop((new MessageView("La pista se ha procesado con éxito", MessageStyle.SUCCESS)).getRoot());
				cancelButton.setText("Aceptar");
                cancelButton.setDisable(false);
                
                nextButton.setDisable(true);
			}
		});

    }

    private void resizeTableView() {
        double rowHeight = markersTable.getFixedCellSize();
        if (rowHeight == -1) {
            // If fixed cell size is not set, calculate row height dynamically
            markersTable.setFixedCellSize(25.0); // Default value, you can adjust it
            rowHeight = markersTable.getFixedCellSize();
        }
        int rowCount = markersTable.getItems().size();
        double headerHeight = markersTable.lookup("TableHeaderRow").prefHeight(-1);
        
        double tableHeight = rowCount * rowHeight + headerHeight;

        markersTable.setPrefHeight(tableHeight);

        // Optionally, trigger layout update if needed
        updateParentContent();
    }

    private void updateParentContent() {
        // Trigger the layout pass to ensure everything is sized correctly
        Platform.runLater(() -> {
            Stage stage = (Stage) contentBorderPane.getScene().getWindow();
            stage.sizeToScene();
        });
    }
    
}
