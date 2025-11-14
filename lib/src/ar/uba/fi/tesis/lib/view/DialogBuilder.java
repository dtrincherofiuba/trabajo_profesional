package ar.uba.fi.tesis.lib.view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Patrón Builder para implementar
 * un cuadro de dialogo
 */

public class DialogBuilder {

	private DialogStage dialogStage;
	private VBox contentBox;
	private GridPane buttonsGrid;
	private Text messageText;
	
	public DialogBuilder() {
		dialogStage = new DialogStage();
		contentBox = new VBox();
		buttonsGrid = new GridPane();
		messageText = new Text();
	}
	
	
	/** 
	 * Setea el título del cuadro de dialogo
	 * @param title
	 * @return DialogBuilder
	 */
	public DialogBuilder setTitle(String title) {
		dialogStage.setTitle(title);
		return this;
	}
	
	
	/** 
	 * Setea el mensaje del cuadro de dialogo
	 * @param message
	 * @return DialogBuilder
	 */
	public DialogBuilder setMessage(String message) {
		messageText.setText(message);
		return this;
	}
	
	
	/** 
	 * Setea el botón aceptar
	 * @param buttonText
	 * @param dialogEventHandler
	 * @return DialogBuilder
	 */
	public DialogBuilder setPositiveButton(String buttonText,IDialogEventHandler dialogEventHandler) {
		buttonsGrid.add(createButton(buttonText,dialogEventHandler), 0, 0);
		return this;
	}
	
	
	/** 
	 * Setea el botón neutro
	 * @param buttonText
	 * @param dialogEventHandler
	 * @return DialogBuilder
	 */
	public DialogBuilder setNeutralButton(String buttonText,IDialogEventHandler dialogEventHandler) {
		buttonsGrid.add(createButton(buttonText,dialogEventHandler),1, 0);
		return this;
	}
	
	
	/** 
	 * Setea el botón cancelar
	 * @param buttonText
	 * @param dialogEventHandler
	 * @return DialogBuilder
	 */
	public DialogBuilder setNegativeButton(String buttonText,IDialogEventHandler dialogEventHandler) {
		buttonsGrid.add(createButton(buttonText,dialogEventHandler),2, 0);
		return this;
	}
	
	
	/** 
	 * Método privado que crea el botón
	 * @param buttonText
	 * @param dialogEventHandler
	 * @return Button
	 */
	private Button createButton(String buttonText,IDialogEventHandler dialogEventHandler) {
		final IDialogStage stage = dialogStage;
		Button button = new Button(buttonText);
		button.setOnAction( new EventHandler<ActionEvent>() {
	        @Override public void handle(ActionEvent event ) {
	        	dialogEventHandler.handle(event, stage);
	        }
	    } );
		
		return button;
	}
	
	/**
	 * Muestra el cartol del dialogo
	 */
	public void show() {
		contentBox.getChildren().add(messageText);
		contentBox.getChildren().add(buttonsGrid);
		contentBox.setPadding(new Insets(5));
		
		buttonsGrid.alignmentProperty().set(Pos.CENTER);
		buttonsGrid.paddingProperty().set(new Insets(5));
		
		dialogStage.initModality(Modality.WINDOW_MODAL);
		dialogStage.initStyle(StageStyle.UTILITY);
		dialogStage.setResizable(false);
		dialogStage.setScene(new Scene(contentBox));
		dialogStage.show();
	}
	
	/**
	 * Interfaz para define el cierre
	 * de un cadro de dialogo
	 */
	public interface IDialogStage {
		public void dismiss();
	}
	
	/**
	 * Clase que extiende de Stage y representa un cuadro de dialogo
	 */
	public class DialogStage extends Stage implements IDialogStage {

		@Override
		public void dismiss() {
			this.close();
		}
		
	}
	
	/**
	 * Interfaz que define el manejo de eventos
	 */
	public interface IDialogEventHandler {

		public void handle(ActionEvent event, IDialogStage stage);
	}
	
	
}
