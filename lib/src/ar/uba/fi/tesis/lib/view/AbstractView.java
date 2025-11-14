package ar.uba.fi.tesis.lib.view;

import ar.uba.fi.tesis.lib.presenter.AbstractPresenter;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * AbstractView es una clase abstracta que representa 
 * una vista del patrón MVP. Extiende la clase View 
 * para encapsular al objeto FXML
 * 
 * Es una clase template, cuyo parámetro es el presenter 
 * del patrón MVP
 * 
 * @param <P>
 */
@SuppressWarnings("rawtypes")
public abstract class AbstractView<P extends AbstractPresenter> extends View {

	private final P presenter;
	private Stage stage;
	private Scene scene;
	
	/**
	 * Constructor de la vista
	 * Recibe un Stage y el presenter asociado a esta vista.
	 * Stage: The JavaFX Stage class is the top level JavaFX container
	 * 
	 * El constructor incializa el presenter y la vista.
	 * @param stage
	 * @param presenter
	 */
    public AbstractView(Stage stage, P presenter) {
    	super();
    	
        this.setStage(stage);
    	this.getStage().setScene(new Scene(root));
        this.presenter = presenter;
        this.initialisePresenter();
        this.initialiseView();

		this.getStage().setOnCloseRequest(event -> {
			//releaseResourcesBeforeClosing();
		});
    }
 
    
	/** 
	 * Método abstracto que inicializa la vista.
	 * 
	 */
	abstract protected void initialiseView();

	/** 
	 * Método abstracto que liberar recursos.
	 * 
	 */
	//abstract protected void releaseResourcesBeforeClosing();

	/**
	 * Inicializa el presenter. 
	 * Si el presenter es null arroja excepción
	 * @exception IllegalStateException
	 */ 
	@SuppressWarnings("unchecked")
	private void initialisePresenter() {
        if (this.presenter == null){
            throw new IllegalStateException();
        }
 
        this.presenter.setView(this);
    }
 
    
	/** 
	 * Devuelve el presenter
	 * @return P
	 */
	protected P getPresenter() {
        return this.presenter;
    }
	
	/**
	 * Crea una escena y llama al método Show del stage
	 * Show: Attempts to show this Window by setting visibility to true
	 */
    public void show() {
    	//Scene scene = new Scene(root);
    	//getStage().setScene(scene);
    	getStage().show();
    }
    
	
	/** 
	 * Muestra la ventana como un modal.
	 * Recibe por parámetro la ventana padre
	 * @param parent
	 */
	public void showAsModal(Window parent) {
    	//Scene scene = new Scene(root);
    	//getStage().setScene(scene);
    	getStage().initModality(Modality.WINDOW_MODAL);
    	getStage().initOwner(parent);
    	getStage().show();
    }

	public void showAsWindow(Window parent) {
    	//Scene scene = new Scene(root);
    	//getStage().setScene(scene);
    	getStage().initOwner(parent);
    	getStage().show();
    }

	
	/** 
	 * Devuelve el stage
	 * @return Stage
	 */
	public Stage getStage() {
		return stage;
	}

	
	/** 
	 * Setea el stage
	 * @param stage
	 */
	public void setStage(Stage stage) {
		this.stage = stage;
	}
}
