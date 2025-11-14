package ar.uba.fi.dtrinchero.tesis.view.settings;


import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import ar.uba.fi.dtrinchero.tesis.presenter.settings.SettingsPresenter;
import ar.uba.fi.tesis.lib.view.AbstractView;

public class SettingsView extends AbstractView<SettingsPresenter> {

	@FXML
	private ComboBox<String> cmbInput;
	
	public SettingsView(Stage stage, SettingsPresenter presenter) {
		super(stage, presenter);
	}

	@Override
	protected void initialiseView() {
		getStage().setTitle("Configuracion");
		
		cmbInput.getItems().add("Desde Archivo");
		cmbInput.getItems().addAll(this.getPresenter().getAvailableWebCams());
		
	}

}
