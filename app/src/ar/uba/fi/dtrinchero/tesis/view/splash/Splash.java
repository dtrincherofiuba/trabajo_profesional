package ar.uba.fi.dtrinchero.tesis.view.splash;

import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import ar.uba.fi.dtrinchero.tesis.model.AppSettingsManager;
import ar.uba.fi.dtrinchero.tesis.model.Config;
import ar.uba.fi.tesis.lib.view.View;

public class Splash extends View {
	
	@FXML
	private ImageView logo;
	
	public Splash() {
		logo.setImage(new Image(Config.LOGO_PATH));
		AppSettingsManager.getInstance();
	}

}
