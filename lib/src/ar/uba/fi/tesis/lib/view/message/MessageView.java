package ar.uba.fi.tesis.lib.view.message;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import ar.uba.fi.tesis.lib.view.View;

public class MessageView extends View {

	@FXML
	private StackPane messagePane;
	
	public enum MessageStyle {
		INFO("info"),
		SUCCESS("success"),
		DANGER("danger"),
		WARNING("warning");
		
		private String styleName;
		
		private MessageStyle(String styleName) {
			this.styleName = styleName;
		}
		
		public String getStyle() {
			return "message-"+styleName;
		}
	};
	
	public MessageView(String message, MessageStyle style) {
		super();
		
		messagePane.getStyleClass().clear();
		messagePane.getStyleClass().add("message");
		messagePane.getStyleClass().add(style.getStyle());
		messagePane.getChildren().add(new Label(message));
	}
	
	
}
