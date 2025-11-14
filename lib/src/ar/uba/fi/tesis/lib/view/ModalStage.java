package ar.uba.fi.tesis.lib.view;

import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * ModalStage extiende de Stage
 * y setea su comportamiento para que sea por defecto
 * un modal
 */

public class ModalStage extends Stage {
	
	public ModalStage() {
		this.initModality(Modality.WINDOW_MODAL);
		this.initStyle(StageStyle.UTILITY);
		this.resizableProperty().set(false);
	}

}
