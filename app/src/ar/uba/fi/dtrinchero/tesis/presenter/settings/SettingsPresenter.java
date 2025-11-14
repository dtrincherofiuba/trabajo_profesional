package ar.uba.fi.dtrinchero.tesis.presenter.settings;

import java.util.ArrayList;
import java.util.List;

import com.github.sarxos.webcam.Webcam;

import ar.uba.fi.dtrinchero.tesis.view.settings.SettingsView;
import ar.uba.fi.tesis.lib.presenter.AbstractPresenter;

public class SettingsPresenter extends AbstractPresenter<SettingsView>{

	public List<String> getAvailableWebCams() {
		
		List<String> availableWebCams = new ArrayList<String>();
				
		for(Webcam cam : Webcam.getWebcams())
			availableWebCams.add(cam.getName());
		
		return availableWebCams;
	}
	
}
