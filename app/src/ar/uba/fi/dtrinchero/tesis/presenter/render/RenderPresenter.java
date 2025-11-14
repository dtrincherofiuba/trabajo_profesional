package ar.uba.fi.dtrinchero.tesis.presenter.render;

import java.util.List;

import ar.uba.fi.dtrinchero.tesis.model.domain.RenderManagerV2;
import ar.uba.fi.dtrinchero.tesis.model.domain.RenderManager;
import ar.uba.fi.dtrinchero.tesis.model.domain.VideoTrack;
import ar.uba.fi.dtrinchero.tesis.view.render.RenderView;
import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.presenter.AbstractPresenter;
import javafx.concurrent.WorkerStateEvent;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;

public class RenderPresenter extends AbstractPresenter<RenderView>{

	private List<VideoTrack> tracks;
	private RenderManager renderManager;
	
	
	public RenderPresenter(String name, List<VideoTrack> tracks) {
		super();

		//cargar algo mas? matriz? estado de calibrado??
		this.tracks = tracks;
		this.tracks.sort((vt1, vt2) -> {
			return vt1.getCameraType().compareTo(vt2.getCameraType()); });
		
		this.renderManager = new RenderManager(name, tracks);
	}

	public void init() {
	}
	

	public void startRendering(ProgressBar progressBar, Label status, ProgressBar progressBarDual, Label statusDual) {
		// procesar los pares de camaras: 1,1-stereo / 2,2-stereo..
		// la calibracion se inicializa con la lista de tracks ordenadas. calibro de a pares..
		doRender(progressBar, status);
	
	}
	
	private void doRender(ProgressBar progressBar, Label status ) 
	{		
		if(progressBar !=  null) {
			progressBar.progressProperty().unbind();
			progressBar.progressProperty().bind(renderManager.progressProperty());
		}

		if(status != null) {
			status.textProperty().bind(renderManager.messageProperty());
		}

		
		Thread th = new Thread(renderManager);	
		th.setDaemon(true);
		th.start();
		Console.log(th.getName() );
	}
	
	
	public boolean isCancelled() {
		return renderManager.isCancelled();
	}

	public void stopRendering() {		
		renderManager.cancel(true);
	}

	public boolean isRendering() {		
		return renderManager.isRunning();
	}

	public void setOnRenderEventHandler(EventType<WorkerStateEvent> eventType, EventHandler<WorkerStateEvent> eventHandler)
	{		
		renderManager.addEventHandler(eventType, eventHandler);
	}
	
	public boolean isRendered() {	
		return renderManager.isDone() && renderManager.isTriangulated3d();
	}
	

	public void save() {
		//el save ya se hace solo dentro del manager. cuand termina ya esta guardado..
		//................asigno tracks triangulados / renderizados.
		return; // en ppio nada...guarda en el manager.
		
	}
}