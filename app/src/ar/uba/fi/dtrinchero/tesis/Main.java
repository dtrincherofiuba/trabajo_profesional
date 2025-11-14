package ar.uba.fi.dtrinchero.tesis;

import org.opencv.core.Core;

import ar.uba.fi.dtrinchero.tesis.model.Config;
import ar.uba.fi.dtrinchero.tesis.model.domain.Project;
import ar.uba.fi.dtrinchero.tesis.presenter.project.ProjectPresenter;
import ar.uba.fi.dtrinchero.tesis.view.project.ProjectView;
import ar.uba.fi.dtrinchero.tesis.view.splash.Splash;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class Main extends Application {
	
	static {
		//String libraryPath = "/opt/homebrew/Cellar/opencv/4.8.0_1/share/java/opencv4/libopencv_java480.dylib";

		//System.load(libraryPath);

		System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
	}
	

	public static String APP_STYLE = "application.css";
	private Stage splahStage = new Stage();
	
	@Override
	public void start(Stage primaryStage) {
		try {
			showSplash();
			Timeline timeline = new Timeline(new KeyFrame(
			        Duration.millis(5000),
			        ae -> main(primaryStage)));
			timeline.play();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void showSplash() {
		splahStage.initModality(Modality.WINDOW_MODAL);
		splahStage.initStyle(StageStyle.UNDECORATED);
		
		Splash splash = new Splash();
		
		splahStage.setScene(new Scene(splash.getRoot()));
		splahStage.show();
		
	}
	
	public void main(Stage primaryStage) {
		Screen screen = Screen.getPrimary();
		Rectangle2D bounds = screen.getVisualBounds();
		
		primaryStage.setX(bounds.getMinX());
		primaryStage.setY(bounds.getMinY());
		primaryStage.setWidth(bounds.getWidth());
		primaryStage.setHeight(bounds.getHeight());
		
		Project project = new Project();
		project.setName(Config.APP_NAME + " - Default");
		//todo - popup para asignar el nombre del paciente.
		
		ProjectPresenter presenter = new ProjectPresenter(project);
		ProjectView view = new ProjectView(primaryStage,presenter);
		
		view.show();
		splahStage.close();
	}

	public static void main(String[] args) {
		launch(args);
	}
	
}
