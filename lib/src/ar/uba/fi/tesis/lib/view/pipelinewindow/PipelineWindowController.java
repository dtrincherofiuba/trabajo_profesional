package ar.uba.fi.tesis.lib.view.pipelinewindow;

import java.io.IOException;

import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * PipelineWindowController es una clase que extiende
 * el comportamiento de BorderPane para mostrar 
 * los settings de un Pipelinefilter
 */
public class PipelineWindowController extends BorderPane {
	
	@FXML
	private VBox vbTrackBars;
	
	/**
	 * Devuelve las trackbars que tenga la vista
	 * @return
	 */
	public VBox getVbTrackBars() {
		return vbTrackBars;
	}

	/**
	 * Seta un componente VBox
	 */
	public void setVbTrackBars(VBox vbTrackBars) {
		this.vbTrackBars = vbTrackBars;
	}

	@FXML
	private ImageView ivImage;
	
	private final ObjectProperty<Image> imageProp = new SimpleObjectProperty<>();
	
	
	public PipelineWindowController() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("PipelineWindow.fxml"));
        fxmlLoader.setRoot(this);
        fxmlLoader.setController(this);
        
        try {
            fxmlLoader.load();        
            ivImage.imageProperty().bind(imageProp);  
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }
	
	
	/** 
	 * Agregar un trackbar de configuración
	 * @param labelText Titulo de la trackbar
	 * @param min Valor mínimo para el slider
	 * @param max Valor máximo para el slider
	 * @param value valor actual del slider
	 * @param listener Listener para cuando cambiar el valor del slider
	 */
	public void addTrackbar(String labelText, double min, double max, double value, ChangeListener<Number> listener) {
		Label label = new Label(labelText);
		Label valueLabel = new Label(String.format("%.2f",value) );
		Slider slider = new Slider(min, max, value);
		slider.setShowTickLabels(true);
		slider.setShowTickMarks(true);
		slider.valueProperty().addListener(listener);
		slider.valueProperty().addListener( new ChangeListener<Number>() {
            public void changed(ObservableValue<? extends Number> ov,
                Number old_val, Number new_val) {
                    valueLabel.setText(String.format("%.2f", new_val)); }
			});
		HBox hBox = new HBox();
		HBox.setHgrow(slider, Priority.ALWAYS);
		hBox.setPadding(new Insets(5));
		hBox.getChildren().addAll(label,slider, valueLabel);
		
		vbTrackBars.getChildren().add(hBox);
	}

	public void addCheckBox(String labelText, ChangeListener<Boolean> listener) {
		Label label = new Label(labelText);
		CheckBox checkBox = new CheckBox();
		checkBox.selectedProperty().addListener(listener);

		HBox hBox = new HBox();
		HBox.setHgrow(checkBox, Priority.ALWAYS);
		hBox.setPadding(new Insets(5));
		hBox.getChildren().addAll(label,checkBox);

		vbTrackBars.getChildren().add(hBox);
	}
	
	
	/** 
	 * Actualiza la imagen
	 * @param image
	 */
	public void setImage(Image image) {
		Platform.runLater(new Runnable() {
			@Override
			public void run() {
				imageProp.set(image);
			}
		});
		//imageProp.setValue(image);
	}

	
	/** 
	 * Devuelve el componente Imagen
	 * @return ImageView
	 */
	public ImageView getImageField() {
		return ivImage;
	}

	
	/** 
	 * Setea el componente Imagen
	 * @param ivImage
	 */
	public void setImageField(ImageView ivImage) {
		this.ivImage = ivImage;
	}

}
