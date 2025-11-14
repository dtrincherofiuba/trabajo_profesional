package ar.uba.fi.dtrinchero.tesis.view.results;

import org.controlsfx.control.HiddenSidesPane;
import org.controlsfx.glyphfont.FontAwesome;
import org.controlsfx.glyphfont.Glyph;

import ar.uba.fi.dtrinchero.tesis.model.domain.Person3DModel;
import ar.uba.fi.dtrinchero.tesis.presenter.results.ResultsPresenter;
import ar.uba.fi.tesis.lib.assets.Resources;
import ar.uba.fi.tesis.lib.view.AbstractView;
import ar.uba.fi.tesis.lib.view.shapes.ShapeUtils;
import ar.uba.fi.tesis.lib.view.charts.LineChartView;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Side;
import javafx.scene.AmbientLight;
import javafx.scene.Camera;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;

public class ResultsView extends AbstractView<ResultsPresenter>{
	
	@FXML
	private Pane parentBorderPane;

	@FXML
	private VBox chartsVBox; 

	@FXML
	private HiddenSidesPane parentContent;

	@FXML
	private Button playButton;

	@FXML
	private Label playTime;
	
	@FXML
	private Slider timeSlider;

	private boolean isPlaying = false;

	//Tracks drag starting point for x and y
	private double anchorX, anchorY, anchorZ;
	private double panAnchorX, panAnchorY, panAnchorZ;

	//Keep track of current angle for x and y
	private double anchorAngleX = 0;
	private double anchorAngleY = 0;
	//We will update these after drag. Using JavaFX property to bind with object
	private DoubleProperty angleX;
	private DoubleProperty angleY;
	private DoubleProperty positionX;
	private DoubleProperty positionY;
	private DoubleProperty positionZ;
	private DoubleProperty sliderX;

	Person3DModel person;

	public ResultsView(Stage stage, ResultsPresenter presenter) {
		super(stage, presenter);
	}

	@Override
	protected void initialiseView() {
		//3D World
		Camera camera = buildCamera();
		Group world = buildWorld();

		SubScene subScene = new SubScene(
				world,
				800,800,
				true,
				SceneAntialiasing.BALANCED
		);
		subScene.setPickOnBounds(true);
		subScene.setFill(Color.web("#3C3D3C"));
		subScene.setCamera(camera);

		angleX = new SimpleDoubleProperty(0);
		angleY = new SimpleDoubleProperty(0);
		positionX = new SimpleDoubleProperty(0);
		positionY = new SimpleDoubleProperty(0);
		positionZ = new SimpleDoubleProperty(0);
		sliderX = new SimpleDoubleProperty(0);

		parentContent.setPinnedSide(Side.TOP);
		parentContent.setTop(buildTopToolBar());

		parentBorderPane.getChildren().addAll(subScene);
		subScene.heightProperty().bind(parentBorderPane.heightProperty());
		subScene.widthProperty().bind(parentBorderPane.widthProperty());

		initMouseControl(world, subScene);

		buildBottomToolBar();
	}

	private void initMouseControl(Group group, Node scene) {
        Rotate xRotate;
        Rotate yRotate;

        group.getTransforms().addAll(
            xRotate = new Rotate(0, Rotate.X_AXIS),
            yRotate = new Rotate(0, Rotate.Z_AXIS)
        );
		group.translateXProperty().bind(positionX);
		group.translateYProperty().bind(positionY);
		group.translateZProperty().bind(positionZ);
		
        xRotate.angleProperty().bind(angleX);
        yRotate.angleProperty().bind(angleY);

		scene.setOnScroll(event -> {
            angleX.set(anchorAngleX - (event.getTotalDeltaY()));
            angleY.set(anchorAngleY + event.getTotalDeltaX());
        });

        scene.setOnScrollStarted(event -> {
            anchorX = event.getSceneX();
            anchorY = event.getSceneY();
            anchorAngleX = angleX.get();
            anchorAngleY = angleY.get();
        });

    }

	private Node buildTopToolBar() {
		Button pan = new Button("", (new Glyph("FontAwesome", FontAwesome.Glyph.HAND_ALT_UP)).color(Color.web("#DCDCDC")).size(18));
		Button zoom =  new Button("", (new Glyph("FontAwesome", FontAwesome.Glyph.SEARCH)).color(Color.web("#DCDCDC")).size(18));
		Button rotate =  new Button("", (new Glyph("FontAwesome", FontAwesome.Glyph.ROTATE_LEFT)).color(Color.web("#DCDCDC")).size(18));

		TextField sizeInput = new TextField();
		sizeInput.setPromptText("Size");
		sizeInput.setPrefWidth(60);
		
		// Restrict input to numbers only
		sizeInput.textProperty().addListener((observable, oldValue, newValue) -> {
			if (!newValue.matches("\\d*")) {
				sizeInput.setText(newValue.replaceAll("[^\\d]", ""));
			}
			if (!newValue.isEmpty()) {
				System.out.println("New size: " + newValue);
			}
		});
		
		pan.getStylesheets().add(this.getStyleSheetResource());
		pan.getStyleClass().add("view-button");
		zoom.getStylesheets().addAll(this.getStyleSheetResource());
		zoom.getStyleClass().add("view-button");
		rotate.getStylesheets().addAll(this.getStyleSheetResource());
		rotate.getStyleClass().add("view-button");

		HBox toolbar = new HBox(
				pan,
				rotate,
				zoom
				//sizeInput
        );

		pan.setOnMousePressed(event -> {
			getRoot().getScene().setCursor(Cursor.NONE);

			panAnchorX = event.getSceneX();
			panAnchorY = event.getSceneY();

		});

		pan.setOnMouseDragged(draggedEvent -> {
			double panFactorY = 2;
            double panFactorX = 2;

            double deltaY = (panAnchorY - draggedEvent.getSceneY());
            double deltaX = (panAnchorX - draggedEvent.getSceneX());

            if(deltaY < 0)
                panFactorY = panFactorY * -1;
            else if(deltaY == 0)
                panFactorY = 0;

            if(deltaX < 0)
                panFactorX = panFactorX * -1;
            else if(deltaX == 0)
                panFactorX = 0;
            
            positionX.set(positionX.get() + panFactorX);
            positionY.set(positionY.get() + panFactorY);

            panAnchorX = draggedEvent.getSceneX();
            panAnchorY = draggedEvent.getSceneY();
		});

		pan.setOnMouseReleased(event -> {
			getRoot().getScene().setCursor(Cursor.DEFAULT);
		});

		zoom.setOnMousePressed(event -> {
			getRoot().getScene().setCursor(Cursor.NONE);

			anchorZ = event.getSceneY();
		});

		zoom.setOnMouseDragged(draggedEvent -> {
			double zoomFactor = 10;
			double delta = anchorZ - draggedEvent.getSceneY();

			if(delta == 0)
				zoomFactor = 0;
			else if (delta < 0)
				zoomFactor = zoomFactor * -1;

			positionZ.set(positionZ.get() + zoomFactor);

			anchorZ = draggedEvent.getSceneY();
		});

		zoom.setOnMouseReleased(event -> {
			getRoot().getScene().setCursor(Cursor.DEFAULT);
		});

		rotate.setOnMousePressed(event -> {
				getRoot().getScene().setCursor(Cursor.NONE);

				anchorX = event.getSceneX();
				anchorY = event.getSceneY();
				anchorAngleX = angleX.get();
				anchorAngleY = angleY.get();
		});

		rotate.setOnMouseDragged(draggedEvent -> {
			angleX.set(anchorAngleX + (anchorY - draggedEvent.getSceneY()));
			angleY.set(anchorAngleY + anchorX - draggedEvent.getSceneX());
		   });

		rotate.setOnMouseReleased(event -> {
			getRoot().getScene().setCursor(Cursor.DEFAULT);
		});

		toolbar.setMargin(pan, new Insets(10,10,10,10));
		toolbar.setMargin(rotate, new Insets(10,10,10,0));
		toolbar.setMargin(zoom, new Insets(10,10,10,0));
		//toolbar.setMargin(sizeInput, new Insets(10,10,10,10));


		return toolbar;
	}

	private Group buildWorld() {
		final Group axes = ShapeUtils.getAxes(0.1);
		final Group grid = ShapeUtils.createGrid(1000, 5);

		AmbientLight light = new AmbientLight();
		light.setColor(Color.WHITE);

		person = new Person3DModel(getPresenter().getProjectPath());
		person.buildPerson();

		return new Group(axes,grid,light,person);
	}

	private Camera buildCamera() {
		Rotate xRotate = new Rotate(0, Rotate.X_AXIS);
		Rotate yRotate = new Rotate(0, Rotate.Y_AXIS);
		Rotate zRotate = new Rotate(0, Rotate.Z_AXIS);

		PerspectiveCamera camera = new PerspectiveCamera(true);
		camera.setFarClip(Integer.MAX_VALUE);
        camera.setNearClip(0.01);
		camera.setTranslateZ(-200);
		camera.getTransforms().addAll (
			xRotate,
			yRotate,
			zRotate
		);

		return camera;
	}

	private void buildBottomToolBar() {
		//Player Controls
		playButton.setGraphic(new ImageView(new Image(Resources.ICON_PLAY)));
		playButton.setOnAction(new EventHandler<ActionEvent>() {
			
			@Override
			public void handle(ActionEvent event) {
				if(isPlaying)
					pause();
				else
					play();
			}
		});

		timeSlider.setMax(person.getMaxFrames());
		timeSlider.setSnapToTicks(true);
		timeSlider.setShowTickMarks(true);
		timeSlider.setMajorTickUnit(1);
		timeSlider.setBlockIncrement(1);
		timeSlider.setMinorTickCount(0); // Disable minor ticks
		timeSlider.valueProperty().bindBidirectional(person.getCurrentFrameProperty());

		timeSlider.valueProperty().addListener( new ChangeListener<Number>() {
            public void changed(ObservableValue<? extends Number> ov,
                Number old_val, Number new_val) {
            		if (new_val.doubleValue() != timeSlider.getMax()) {
	                    playTime.setText(String.format("%.2f", new_val)); 
						sliderX.set(new_val.doubleValue());
            		}
				}
			});
	}

	public void addChart(String title, XYChart.Series serie, Color color) {
		if(serie.getData().size() == 0) {
			return;
		}
		
		LineChartView chart = new LineChartView(title,serie, color);
		chart.mouseX.bind(sliderX);
		chartsVBox.getChildren().add(chart.getRoot());
	}

	public void play() {
		playButton.setGraphic(new ImageView(new Image(Resources.ICON_PAUSE)));

		isPlaying = true;
		person.start();
	}

	public void stop() {
		
	}

	public void pause() {
		playButton.setGraphic(new ImageView(new Image(Resources.ICON_PLAY)));

		isPlaying = false;
		person.pause();
	}

	

}
