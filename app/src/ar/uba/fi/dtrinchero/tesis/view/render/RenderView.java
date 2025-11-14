package ar.uba.fi.dtrinchero.tesis.view.render;


import ar.uba.fi.dtrinchero.tesis.presenter.render.RenderPresenter;
import ar.uba.fi.tesis.lib.view.AbstractView;
import ar.uba.fi.tesis.lib.view.DialogBuilder;
import ar.uba.fi.tesis.lib.view.DialogBuilder.IDialogEventHandler;
import ar.uba.fi.tesis.lib.view.DialogBuilder.IDialogStage;
import ar.uba.fi.tesis.lib.view.message.MessageView;
import ar.uba.fi.tesis.lib.view.message.MessageView.MessageStyle;
import javafx.concurrent.WorkerStateEvent;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class RenderView extends AbstractView<RenderPresenter> {
    
	@FXML
	private VBox headerVBox;
	
	@FXML
	private ProgressBar renderProgress;
	@FXML
	private ProgressBar renderProgressDual;

	@FXML
	private Label labelRenderProgress;
	@FXML
	private Label labelRenderProgressDual;

	@FXML
	private Button btnAccept;
	@FXML
	private Button btnCancel;
	
	public RenderView(Stage stage, RenderPresenter presenter) {
		super(stage, presenter);
	}


	@Override
	protected void initialiseView() {
		getPresenter().init();
				
		labelRenderProgress.setVisible(true);
		renderProgress.setVisible(true);
		btnAccept.setDisable(true);

		
		getPresenter().startRendering(renderProgress, labelRenderProgress, 
										renderProgressDual, labelRenderProgressDual);
		getPresenter().setOnRenderEventHandler(WorkerStateEvent.WORKER_STATE_SUCCEEDED, new EventHandler<WorkerStateEvent>(){

			@Override
			public void handle(WorkerStateEvent event) {

				if(getPresenter().isRendering()) {
					//hay otro calibration en proceso..
					return;
				}
				if(!getPresenter().isRendered()) {
					headerVBox.getChildren().add((new MessageView("No se han podido triangular las pistas", MessageStyle.WARNING)).getRoot());
				}

				btnAccept.setDisable(false);
			}
						
		});

		getPresenter().setOnRenderEventHandler(WorkerStateEvent.WORKER_STATE_CANCELLED, new EventHandler<WorkerStateEvent>(){

			@Override
			public void handle(WorkerStateEvent event) {
				headerVBox.getChildren().add((new MessageView("El proceso fue cancelado.", MessageStyle.WARNING)).getRoot());
				btnAccept.setDisable(true);
				labelRenderProgress.setVisible(false);
				renderProgress.setVisible(false);
				labelRenderProgressDual.setVisible(false);
				renderProgressDual.setVisible(false);
				getPresenter().stopRendering();//??
			}
			
		});
		
		btnAccept.setOnAction(new EventHandler<ActionEvent>() {
			
			@Override
			public void handle(ActionEvent event) {
				if(getPresenter().isRendered()) {
					getPresenter().save();
				}
				RenderView.this.getStage().close();
			}
		});
		
		btnCancel.setOnAction(new EventHandler<ActionEvent>() {
			
			@Override
			public void handle(ActionEvent event) {
				getPresenter().stopRendering();
				RenderView.this.getStage().close();
			}
		});
		
		getStage().setOnCloseRequest(new EventHandler<WindowEvent>() {
			
			@Override
			public void handle(WindowEvent event) {
				getPresenter().stopRendering();
			}
		});
	}
	
	
	
	private void mostrarAdvertencia(String mensaje) {
		// muestra error en modal y sale.
		DialogBuilder builder = new DialogBuilder();
		builder.setTitle("Advertencia");
		builder.setMessage(mensaje);
		builder.setNeutralButton("Aceptar", new IDialogEventHandler() {
			@Override
			public void handle(ActionEvent event, IDialogStage stage) {
				stage.dismiss();
			}
		});
		builder.show();
	}


}
