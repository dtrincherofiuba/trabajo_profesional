package ar.uba.fi.tesis.lib.view;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

/**
 * View es una clase abstracta que representa a 
 * que encapsula una vista FXML de JavaFX
 */
public abstract class View {
	
	protected Parent root;

	/**
	 * En el constructor inicializa el atributo root
	 * con la estructura de objetos del FXML que tiene 
	 * el mismo nombre que la clase
	 */
	public View() {
		FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(this.getClass().getSimpleName() + ".fxml"));
        fxmlLoader.setController(this);

        try {
            root = fxmlLoader.load();            
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }

	
	/** 
	 * Obtiene el nodo padre de esta vista
	 * @return Parent
	 */
	public Parent getRoot() {
		return root;
	}

	
	/**
	 * Setea el nodo padre de esta vista
	 * @param root
	 */
	public void setRoot(Parent root) {
		this.root = root;
	}

	protected String getStyleSheetResource() {
		return getClass().getResource(this.getClass().getSimpleName() + ".css").toExternalForm();
	}
}
