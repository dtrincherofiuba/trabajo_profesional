package ar.uba.fi.tesis.lib.model.pipeline;

import java.io.File;
import java.util.Observable;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.opencv.videoio.VideoCapture;

import com.thoughtworks.xstream.annotations.XStreamOmitField;

import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.Video.VideoBuffer;
import ar.uba.fi.tesis.lib.model.Video.VideoTask;
import ar.uba.fi.tesis.lib.utils.ResourceLoader;
import ar.uba.fi.tesis.lib.view.pipelinewindow.PipelineWindowController;;

/**
 * PipelineFilter Representa un filtro que se aplica a un frame
 * dentro de un pipeline. Extiende de la clase Observable
 * 
 * Atributos:
 * - name: Nombre del filtro
 * - sourceImage: imagen original
 * - processedImage: imagen luego de aplicar el filtro
 * - showSettings: booleano que indica si muestra los settings
 * - settings: Es una vista para controlar la setting 
 */
public abstract class PipelineFilter extends Observable {

	private String name;
	@XStreamOmitField
	private ImageWrapper sourceImage;
	@XStreamOmitField
	private ImageWrapper processedImage;
	@XStreamOmitField
	private boolean showSettings = false;
	@XStreamOmitField
	//TODO Tal vez se pueda sacar de aca la vista para configurar el filtro
	private PipelineWindowController settings = new PipelineWindowController();

	/**
	 * Constructor
	 * @param name nombre del filtro
	 */
	public PipelineFilter(String name) {
		this.name = name;
	}

	
	/** 
	 * Devuelve el nombre de un filtro
	 * @return String
	 */
	public String getName() {
		return name;
	}

	
	/** 
	 * Setea el nombre de un filtro
	 * @param name
	 */
	public void setName(String name) {
		this.name = name;
	}

	
	/** 
	 * Devuelve la imagen original
	 * @return ImageWrapper
	 */
	public ImageWrapper getSourceImage() {
		return sourceImage;
	}

	
	/** 
	 * Setea la imagen original
	 * @param sourceImage
	 */
	public void setSourceImage(ImageWrapper sourceImage) {
		this.sourceImage = sourceImage;
	}

	
	/** 
	 * Devuelve la imagen procesada
	 * @return ImageWrapper
	 */
	public ImageWrapper getProcessedImage() {
		return processedImage;
	}

	
	/** 
	 * Setea la imagen procesada
	 * @param processedImage
	 */
	public void setProcessedImage(ImageWrapper processedImage) {
		this.processedImage = processedImage;
	}
	
	
	/** 
	 * Devulve la vista de configuración
	 * @return PipelineWindowController
	 */
	public PipelineWindowController getSettings() {
		return settings;
	}

	
	/** 
	 * Setea la vista de configuración
	 * @param settings
	 */
	public void setSettings(PipelineWindowController settings) {
		this.settings = settings;
	}

	
	/** 
	 * Devuelve si se pueden mostrar la ventana de configuración
	 * @return boolean
	 */
	public boolean isShowSettings() {
		return showSettings;
	}

	
	/** 
	 * Seta si se puede mostrar la ventana de configuración
	 * @param showSettings
	 */
	public void setShowSettings(boolean showSettings) {
		this.showSettings = showSettings;
	}

	
	/** 
	 * Aplica el filtro a una imagen
	 * Copia la imagen antes de aplicar el filtro
	 * y luego copia la imagen después de aplicar el filtro
	 * La imagen pasada por parámetro es modificada.
	 * @param image
	 */
	public void applyFilter(ImageWrapper image) {
		Console.log("Filtro " + getName());

		sourceImage = image.clone();
		doApplyFilter(image);
		showInSettings(image);
		processedImage = image.clone();
	}
	
	
	/** 
	 * 
	 * @param image
	 * @return ImageWrapper
	 */
	public ImageWrapper drawResults(ImageWrapper image) {
		return image;
	}

	
	/** 
	 * Muestra una imagen en la opción de imagen de la vista de configuración
	 * @param image
	 */
	protected void showInSettings(ImageWrapper image) {
		settings.setImage(image.matToImage());
	}
	
	
	/** 
	 * Método abstracto para immplementar el filtro
	 * @param image
	 */
	protected abstract void doApplyFilter(ImageWrapper image);
	
	
	/** 
	 * @return Object
	 */
	private Object readResolve() {
		this.deleteObservers();
		this.settings = new PipelineWindowController();

        return this;
    }


}
