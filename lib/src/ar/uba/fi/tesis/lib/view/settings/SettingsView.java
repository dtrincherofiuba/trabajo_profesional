package ar.uba.fi.tesis.lib.view.settings;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import ar.uba.fi.tesis.lib.view.View;
import ar.uba.fi.tesis.lib.view.pipelinewindow.PipelineWindowController;;

public class SettingsView extends View {

	@FXML
	private VBox vbSettingsBars;
	
	public void addSetting(PipelineWindowController setting) {
		vbSettingsBars.getChildren().add(setting);
	}
}
