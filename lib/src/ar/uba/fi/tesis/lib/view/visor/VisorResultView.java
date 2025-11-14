package ar.uba.fi.tesis.lib.view.visor;

import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.view.AbstractView;
import ar.uba.fi.tesis.lib.view.View;
import ar.uba.fi.tesis.lib.view.shapes.ShapeUtils;
import ar.uba.fi.tesis.lib.view.charts.LineChartView;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import javafx.stage.Stage;

public class VisorResultView extends View {
	
	@FXML
	private Pane parentBorderPane;

	private Group content3d = new Group();

	private double anchorX, anchorY;
	private double anchorAngleX = 0;
	private double anchorAngleY = 0;

	public VisorResultView() {

		final Group axes = ShapeUtils.getAxes(0.1);
		final Group grid = ShapeUtils.createGrid(600, 5);
		final Sphere sphere = new Sphere(5);
		sphere.getTransforms().add(new Translate(20, 15, 40));

		Translate pivot = new Translate();
		Rotate xRotate = new Rotate(-135, Rotate.X_AXIS);
		Rotate yRotate = new Rotate(0, Rotate.Y_AXIS);
		Rotate zRotate = new Rotate(0, Rotate.Z_AXIS);

		PerspectiveCamera camera = new PerspectiveCamera(true);
		camera.setFarClip(Integer.MAX_VALUE);
        camera.setNearClip(0.1);
		camera.getTransforms().addAll (
			xRotate,
			yRotate,
			zRotate,
			new Translate(0, 20, -75)
		);

		content3d = new Group();
        content3d.getChildren().addAll(axes,grid,sphere,camera);
		
		//getRoot().getScene().setCamera(camera);
		/*getRoot().getScene().setOnKeyPressed((KeyEvent e) -> {
            KeyCode code = e.getCode();
			Console.log("Tecla" + e.getCode());

            switch (code) {
                case LEFT:
					camera.setTranslateX(camera.getTranslateX() - 10);
                    break;
                case RIGHT:
					camera.setTranslateX(camera.getTranslateX() + 10);

                    break;
                case UP:
                    camera.setTranslateY(camera.getTranslateY() - 10);
                    break;
                case DOWN:
                    camera.setTranslateY(camera.getTranslateY() + 10);
                    break;
                case HOME:
                    xRotate.setAngle(0);
                    yRotate.setAngle(0);
                    zRotate.setAngle(0);
					camera.setTranslateX(0);
                    camera.setTranslateY(0);
                    camera.setTranslateZ(0);
                    break;
                default:
                    break;
            }
        });

		getRoot().getScene().setOnMousePressed(event -> {
			//Save start points
			anchorX = event.getSceneX();
			anchorY = event.getSceneY();
			//Save current rotation angle
			anchorAngleX = xRotate.getAngle();
			anchorAngleY = yRotate.getAngle();
		  });

		getRoot().getScene().setOnMouseDragged(event -> {
			xRotate.setAngle(anchorAngleX - (anchorY - event.getSceneY()));
			yRotate.setAngle(anchorAngleY + anchorX - event.getSceneX());
		});
		
		//Attach a scroll listener
		getRoot().getScene().addEventHandler(ScrollEvent.SCROLL, event -> {
			//Get how much scroll was done in Y axis.
			double delta = event.getDeltaY();
				//Add it to the Z-axis location.
				content3d.translateZProperty().set(content3d.getTranslateZ() + delta);
		});*/

		SubScene subScene = new SubScene(
				content3d,
				600,600,
				true,
				SceneAntialiasing.BALANCED
		);
		subScene.setFill(Color.web("#3C3D3D"));
		subScene.setCamera(camera);

		parentBorderPane.getChildren().add(subScene);
		subScene.heightProperty().bind(parentBorderPane.heightProperty());
		subScene.widthProperty().bind(parentBorderPane.widthProperty());
				//this.setRoot(root);
		//Scene scene = new Scene(root, 600, 600);  


	} 


	/*@Override
	protected void initialiseView() {
		final Group axes = ShapeUtils.getAxes(0.5);
		final Group grid = ShapeUtils.createGrid(600, 10);

		final Sphere sphere = new Sphere(5);
		sphere.getTransforms().add(new Translate(20, 15, 40));

		Translate pivot = new Translate();
		Rotate xRotate = new Rotate(-20, Rotate.X_AXIS);
		Rotate yRotate = new Rotate(0, Rotate.Y_AXIS);
		Rotate zRotate = new Rotate(0, Rotate.Y_AXIS);

		PerspectiveCamera camera = new PerspectiveCamera(true);
		camera.getTransforms().addAll (
			xRotate,
			yRotate,
			zRotate,
			new Translate(0, 0, -50)
		);

        Group root = new Group();       
        root.getChildren().addAll(axes,grid,sphere,camera);

		SubScene subScene = new SubScene(
				root,
				600,600,
				true,
				SceneAntialiasing.BALANCED
		);
		subScene.setFill(Color.ALICEBLUE);
		subScene.setCamera(camera);
		
		//Creating a Group object   
		content3d.getChildren().addAll(root);
		root.requestFocus();
		root.setOnMousePressed((MouseEvent event) -> {
			Console.log("mouse" + event.toString());
		});	
		root.setOn((KeyEvent e) -> {
            KeyCode code = e.getCode();
			Console.log("Tecla" + e.getCode());

            switch (code) {
                case LEFT:
					zRotate.setAngle(zRotate.getAngle() + 10);
                    break;
                case RIGHT:
                    zRotate.setAngle(zRotate.getAngle() - 10);
                    break;
                case UP:
                    camera.setTranslateZ(camera.getTranslateZ() - 100);
                    break;
                case DOWN:
                    camera.setTranslateZ(camera.getTranslateZ() + 100);
                    break;
                case HOME:
                    xRotate.setAngle(0);
                    yRotate.setAngle(0);
                    zRotate.setAngle(0);
					camera.setTranslateX(0);
                    camera.setTranslateY(0);
                    camera.setTranslateZ(0);
                    break;
                default:
                    break;
            }
        });

	}*/

	

}
