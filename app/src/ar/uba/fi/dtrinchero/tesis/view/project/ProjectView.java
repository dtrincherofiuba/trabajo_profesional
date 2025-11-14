package ar.uba.fi.dtrinchero.tesis.view.project;

import java.io.File;

import de.jensd.fx.glyphs.GlyphsDude;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Menu;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ar.uba.fi.dtrinchero.tesis.model.Config;
import ar.uba.fi.dtrinchero.tesis.presenter.calibration.CalibrationStereoPresenter;
import ar.uba.fi.dtrinchero.tesis.presenter.calibration.CalibrationStereoTestPresenter;
import ar.uba.fi.dtrinchero.tesis.presenter.calibration.CalibrationTrackPresenter;
import ar.uba.fi.dtrinchero.tesis.presenter.project.ProjectPresenter;
import ar.uba.fi.dtrinchero.tesis.presenter.results.ResultsPresenter;
import ar.uba.fi.dtrinchero.tesis.presenter.videotrackload.VideoTrackLoadPresenter;
import ar.uba.fi.dtrinchero.tesis.view.calibrationStereo.CalibrationStereoTestView;
import ar.uba.fi.dtrinchero.tesis.view.calibrationStereo.CalibrationStereoView;
import ar.uba.fi.dtrinchero.tesis.view.calibrationTrack.CalibrationTrackView;
import ar.uba.fi.dtrinchero.tesis.view.console.ConsoleView;
import ar.uba.fi.dtrinchero.tesis.view.results.ResultsView;

import ar.uba.fi.dtrinchero.tesis.presenter.render.RenderPresenter;
import ar.uba.fi.dtrinchero.tesis.view.render.RenderView;
import ar.uba.fi.dtrinchero.tesis.view.videotrack.VideoTrackLoadView;
import ar.uba.fi.dtrinchero.tesis.view.videotrack.VideoTrackView;
import ar.uba.fi.tesis.lib.Settings;
import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.view.AbstractView;
import ar.uba.fi.tesis.lib.view.DialogBuilder;
import ar.uba.fi.tesis.lib.view.ModalStage;
import ar.uba.fi.tesis.lib.view.DialogBuilder.IDialogEventHandler;
import ar.uba.fi.tesis.lib.view.DialogBuilder.IDialogStage;

public class ProjectView extends AbstractView<ProjectPresenter> {

	@FXML
	private BorderPane parentContent;

	@FXML
	private Menu projectMenuFile;

	@FXML
	private Menu projectMenuVideo;

	@FXML
	private Menu projectSettings;

	@FXML
	private GridPane content;

	private ConsoleView consoleView;
	
	private int gridCounter = 0;
	
	private String filePath = "";

	private enum projectMenuFileItems {
		NEW, SEPARATOR_1, OPEN, SEPARATOR_2, SAVE, SAVE_AS, SEPARATOR_3, CLOSE
	}

	private enum projectMenuVideoItems {
		ADD, CALIBRATE_TRACK, CALIBRATE, TEST_CALIBRATION, RENDER
	}

	private enum projectSettingsItems {
		DEBUG, PER_FRAME, MANUAL_CORRECTION, RESULTS
	}

	public ProjectView(Stage stage, ProjectPresenter presenter) {
		super(stage, presenter);

	}

	@Override
	protected void initialiseView() {
		getStage().setTitle(getPresenter().getProjectName());

		/** 
			Menu de archivos
			----------------
		**/
		projectMenuFile.getItems().get(projectMenuFileItems.NEW.ordinal())
		.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
					ProjectView.this.getPresenter().newProject();
					
					
			}
		});
		
		
		projectMenuFile.getItems().get(projectMenuFileItems.OPEN.ordinal())
		.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				File file = openProjectDialog();

				if (file != null) {
					ProjectView.this.getPresenter().openProject(file);
					
					setFilePath(file);
				}
			}
		});
		
		projectMenuFile.getItems().get(projectMenuFileItems.SAVE.ordinal())
				.setOnAction(new EventHandler<ActionEvent>() {
					public void handle(ActionEvent t) {
						File file = getFilePath();

						if (file == null)
							file = saveProjectDialog();

						if (file != null) {
							if (!file.getPath().endsWith(".amf"))
								file = new File(file.getPath() + ".amf");

							ProjectView.this.getPresenter().saveProject(file);

							setFilePath(file);
						}
					}
				});
		
		projectMenuFile.getItems().get(projectMenuFileItems.SAVE.ordinal()).setGraphic(GlyphsDude
				.createIcon(FontAwesomeIcon.SAVE));
		
		projectMenuFile.getItems().get(projectMenuFileItems.SAVE_AS.ordinal())
			.setOnAction(new EventHandler<ActionEvent>() {
				public void handle(ActionEvent t) {
					File file = saveProjectDialog();
	
					if (file != null) {
						if (!file.getPath().endsWith(".amf"))
							file = new File(file.getPath() + ".amf");
	
						ProjectView.this.getPresenter().saveProject(file);
	
						setFilePath(file);
					}
				}
			});

		projectMenuFile.getItems().get(projectMenuFileItems.CLOSE.ordinal())
				.setOnAction(new EventHandler<ActionEvent>() {
					public void handle(ActionEvent t) {
						ProjectView.this.getPresenter().exit();
						Platform.exit();
						//System.exit(0);
					}
				});

		/** 
			Menu de Pistas
			----------------
		**/
		projectMenuVideo.getItems().get(projectMenuVideoItems.ADD.ordinal())
				.setOnAction(new EventHandler<ActionEvent>() {
					public void handle(ActionEvent t) {
						ModalStage stage = new ModalStage();
						stage.setTitle("Nueva pista");
						
						VideoTrackLoadPresenter presenter = new VideoTrackLoadPresenter(getPresenter());
						VideoTrackLoadView view = new VideoTrackLoadView(stage, presenter);
						
						view.showAsModal(getStage().getScene().getWindow());
					}
				});

		projectMenuVideo.getItems().get(projectMenuVideoItems.CALIBRATE_TRACK.ordinal())
				.setOnAction(new EventHandler<ActionEvent>() {
					public void handle(ActionEvent t) {
						ModalStage stage = new ModalStage();
						stage.setTitle("Calibrar pista");
						
						//VideoTrackLoadPresenter presenter = new VideoTrackLoadPresenter(getPresenter());
						CalibrationTrackView view = new CalibrationTrackView(stage, new CalibrationTrackPresenter(getPresenter().getProject()));
						
						view.showAsModal(getStage().getScene().getWindow());
					}
				});
	
		projectMenuVideo.getItems().get(projectMenuVideoItems.CALIBRATE.ordinal())
		.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				ModalStage stage = new ModalStage();
				stage.setTitle("Calibrar Stereo");
						
				//VideoTrackLoadPresenter presenter = new VideoTrackLoadPresenter(getPresenter());
				CalibrationStereoView view = new CalibrationStereoView(stage, new CalibrationStereoPresenter(getPresenter().getProject()));
				
				view.showAsModal(getStage().getScene().getWindow());
				
				/*if(! getPresenter().getProject().hasTracks()) {
					showWarning("Advertencia", "Antes de calibrar debe agregar al menos una pista");
				}
				else if(! getPresenter().getProject().validateTracksCombination() ) {
					
					showWarning("Advertencia", "Para calibrar mas de un video, deben estar asignadas ambas pistas del par stereo: \n"
							+ "- Camara1 - Camara1-Stereo;\n"
							+ "- Camara2 - Camara2-Stereo.\n\n"
							+ "Se puede pocesar solo un par; o simplemente un solo video sin el resultado 3D.");
				}
				
				else {
					CalibrationPresenter presenter = new CalibrationPresenter(getPresenter().getProject().getVideoTracks());
					CalibrationView view = new CalibrationView(stage, presenter);
					view.showAsModal(getStage().getScene().getWindow());

				} */
			}
		});

		projectMenuVideo.getItems().get(projectMenuVideoItems.TEST_CALIBRATION.ordinal())
		.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				ModalStage stage = new ModalStage();
				stage.setTitle("Probar calibracion Stereo");
						
				CalibrationStereoTestView view = new CalibrationStereoTestView(stage, new CalibrationStereoTestPresenter(getPresenter().getProject()));
				
				view.showAsModal(getStage().getScene().getWindow());
				
			}
		});
		projectMenuVideo.getItems().get(projectMenuVideoItems.RENDER.ordinal())
		.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				ModalStage stage = new ModalStage();
				stage.setTitle("Renderizar 3D");
				
				//if(! getPresenter().getProject().isRenderable()) {
				//	showWarning("Advertencia", "Para renderizar en 3D debe agregar al menos dos pistas.");
				//}
				if(! getPresenter().getProject().tracksAreProccessed() ) {
					showWarning("Advertencia", "Para renderizar debe procesar antes todas las camaras.");
				}
				
				else {
					// triangular posiciones.. luego renderizar, dentro de la ventana de proceso..					
					RenderPresenter presenter = new RenderPresenter(getPresenter().getProjectFilePath(), 
												getPresenter().getProject().getVideoTracks());
					RenderView view = new RenderView(stage, presenter);
					view.showAsModal(getStage().getScene().getWindow());
					
					getPresenter().updateRenderState(true);
		            Console.log("Triangulado ok.");
		            //stage.close();
		            
		            /*renderizo..
					ModalStage stageRes = new ModalStage();
					stageRes.setTitle("Resultados");
					ResultsPresenter respresenter = new ResultsPresenter(getPresenter().getProjectName());
					ResultsView resview = new ResultsView(stageRes, respresenter);
					resview.showAsModal(getStage().getScene().getWindow());

					respresenter.addCharts();
*/
				}
			}
		});
		
		/** 
			Menu de Settings
			----------------
		**/
		//Consola de Debug
		consoleView = new ConsoleView();
		parentContent.setBottom(consoleView.getRoot());

		if(Settings.instance.DEBUG) {
			projectSettings.getItems().get(projectSettingsItems.DEBUG.ordinal()).setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TOGGLE_ON));
			consoleView.enableConsole();
		}
		else {
			projectSettings.getItems().get(projectSettingsItems.DEBUG.ordinal()).setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TOGGLE_OFF));
			consoleView.disableConsole();
		}

		if(Settings.instance.PER_FRAME) {
			projectSettings.getItems().get(projectSettingsItems.PER_FRAME.ordinal()).setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TOGGLE_ON));
		} else {
			projectSettings.getItems().get(projectSettingsItems.PER_FRAME.ordinal()).setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TOGGLE_OFF));
		}

		if(Settings.instance.MANUAL_CORRECTION) {
			projectSettings.getItems().get(projectSettingsItems.MANUAL_CORRECTION.ordinal()).setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TOGGLE_ON));
		} else {
			projectSettings.getItems().get(projectSettingsItems.MANUAL_CORRECTION.ordinal()).setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TOGGLE_OFF));
		}


		projectSettings.getItems().get(projectSettingsItems.DEBUG.ordinal())
		.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if(Settings.instance.DEBUG) {
					Settings.instance.DEBUG = false;
					consoleView.disableConsole();
					projectSettings.getItems().get(projectSettingsItems.DEBUG.ordinal()).setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TOGGLE_OFF));
				}
				else {
					Settings.instance.DEBUG = true;
					projectSettings.getItems().get(projectSettingsItems.DEBUG.ordinal()).setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TOGGLE_ON));
					consoleView.enableConsole();
				}
			}
		});

		projectSettings.getItems().get(projectSettingsItems.PER_FRAME.ordinal())
		.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if(Settings.instance.PER_FRAME) {
					Settings.instance.PER_FRAME = false;
					projectSettings.getItems().get(projectSettingsItems.PER_FRAME.ordinal()).setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TOGGLE_OFF));
				}
				else {
					Settings.instance.PER_FRAME = true;
					projectSettings.getItems().get(projectSettingsItems.PER_FRAME.ordinal()).setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TOGGLE_ON));
				}
			}
		});

		projectSettings.getItems().get(projectSettingsItems.MANUAL_CORRECTION.ordinal())
		.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if(Settings.instance.MANUAL_CORRECTION) {
					Settings.instance.MANUAL_CORRECTION = false;
					projectSettings.getItems().get(projectSettingsItems.MANUAL_CORRECTION.ordinal()).setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TOGGLE_OFF));
				}
				else {
					Settings.instance.MANUAL_CORRECTION = true;
					projectSettings.getItems().get(projectSettingsItems.MANUAL_CORRECTION.ordinal()).setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TOGGLE_ON));
				}
			}
		});

		projectSettings.getItems().get(projectSettingsItems.RESULTS.ordinal())
		.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				ModalStage stage = new ModalStage();
				stage.setTitle("Resultados");

				ResultsPresenter presenter = new ResultsPresenter(getPresenter().getProjectFilePath());
				ResultsView view = new ResultsView(stage, presenter);
				view.showAsModal(getStage().getScene().getWindow());

				presenter.addCharts();
				
			}
		});

		setGridConstraints();
	}

	private void setGridConstraints() {
		// set some constraints so that the grid will fill the available area.
	    ColumnConstraints oneColumnHalf = new ColumnConstraints();
	    oneColumnHalf.setPercentWidth(100/2.0);
	    RowConstraints oneHalf = new RowConstraints();
	    oneHalf.setPercentHeight(100/2.0);
	    content.getRowConstraints().addAll(oneHalf, oneHalf);
	    content.getColumnConstraints().addAll(oneColumnHalf, oneColumnHalf);
	}

	public void addVideo(VideoTrackView videoTrackView) {
		
		if(gridCounter == 4) {
			DialogBuilder builder = new DialogBuilder();
			builder.setTitle("Advertencia");
			builder.setMessage("No se pueden agregar mas pistas");
			builder.setNeutralButton("Aceptar", new IDialogEventHandler() {
				
				@Override
				public void handle(ActionEvent event, IDialogStage stage) {
					stage.dismiss();
				}
			});
			
			builder.show();
			return;
		}
		
		int rowIndex = (gridCounter < 2) ? 0 : 1;
		int columnIndex = (gridCounter % 2 == 0) ? 0 : 1;
		content.add(videoTrackView.getRoot(), columnIndex, rowIndex);
		
		gridCounter++;
	}
	
	public void removeVideo(VideoTrackView videoTrackView) {
		// limpio el content y vuelvo a agregar sin el video borrado..
		content.getRowConstraints().clear();
		content.getColumnConstraints().clear();
		
		content.getChildren().remove(videoTrackView.getRoot());
		gridCounter--;
		if (gridCounter == 0 ) { 
			content.getChildren().clear();
			setGridConstraints();
			return; 
		}
		
		// reseteo y vuelvo a cargar los videos..
		ObservableList<Node> newContent = FXCollections.observableArrayList(); 
		for ( Node nodo : content.getChildren()) {
			newContent.add(nodo);
		}
		
		content.getChildren().clear();
		gridCounter = 0;
		setGridConstraints();
		
		for(Node child : newContent) {
			int rowIndex = (gridCounter < 2) ? 0 : 1;
			int colIndex = (gridCounter % 2 == 0) ? 0 : 1;
			content.add(child, colIndex, rowIndex);
			gridCounter++;
		}
		newContent.clear();
	}
	
	public void cleanView() {
		gridCounter = 0;
		content.getChildren().clear();
		getStage().setTitle(getPresenter().getProjectName());
	}
	
	private File saveProjectDialog() {
		FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(
				"AM Files (*.amf)", "*.amf");
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Guardar proyecto");
		fileChooser.getExtensionFilters().add(extFilter);

		return fileChooser.showSaveDialog(getStage());
	}
	
	private File openProjectDialog() {
		FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(
				"AM Files (*.amf)", "*.amf");
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Abrir proyecto");
		fileChooser.getExtensionFilters().add(extFilter);

		return fileChooser.showOpenDialog(getStage());
	}

	private File getFilePath() {
		if(!filePath.isEmpty())
			return new File(filePath);
		else
			return null;
	}

	private void setFilePath(File file) {
		if (file != null) {
			filePath = file.getPath();
			getStage().setTitle(Config.APP_NAME + " - " + file.getName());

		} else {
			filePath = "";
			getStage().setTitle(Config.APP_NAME + " - ");

		}
	}
	
	protected void showWarning(String title, String message) {
		DialogBuilder builder = new DialogBuilder();
		builder.setTitle(title);
		builder.setMessage(message);
		builder.setNeutralButton("Aceptar", new IDialogEventHandler() {
			@Override
			public void handle(ActionEvent event, IDialogStage stage) {
				stage.dismiss();
			}
		});
		builder.show();
	}

}
