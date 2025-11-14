package ar.uba.fi.tesis.lib.model.pipelinefilters;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.Scalar;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;
import ar.uba.fi.tesis.lib.view.pipelinewindow.PipelineWindowController;;

/**
 * Filtro de color BRG
 * Extiende de PipelineFilter
 * Filtra los colores que no están en el rango BRG configurado
 */
public class ColorBGR extends PipelineFilter {

	private Double[] parameters = {0d, 255d, 0d, 255d, 0d, 255d};
	
	/**
	 * Constructor con nombre por defecto
	 * "Color filter"
	 */
	public ColorBGR() {
		this("Color filter");
	}
	
	/**
	 * Constructor
	 * Crea las trackbar de configuración.
	 * @param name
	 */
	public ColorBGR(String name) {
		super(name);
		
		PipelineWindowController window = new PipelineWindowController();
		window.addTrackbar("Blue Low", 0d, 255d, parameters[0], new ParameterChangeListener(0));
		window.addTrackbar("Blue High", 0d, 255d, parameters[1], new ParameterChangeListener(1));
		window.addTrackbar("Green Low", 0d, 255d, parameters[2], new ParameterChangeListener(2));
		window.addTrackbar("Green High", 0d, 255d, parameters[3], new ParameterChangeListener(3));
		window.addTrackbar("Red Low", 0d, 255d, parameters[4], new ParameterChangeListener(4));
		window.addTrackbar("Red High", 0d, 255d, parameters[5], new ParameterChangeListener(5));
		//setWindow(window);
	}

	
	/** 
	 * Filtra los colores que no estén en el rango
	 * @param image
	 */
	@Override
	protected void doApplyFilter(ImageWrapper image) {
		Mat temp = new Mat();
		
		Scalar lower = new Scalar(parameters[0],parameters[2], parameters[4]);
		Scalar upper = new Scalar(parameters[1],parameters[3], parameters[5]);;
		
		Core.inRange(image.getImage(), lower, upper, temp);
		
		image.setImage(temp);
	}
	
	/**
	 * Listener que escucha si un parámetro cambia en los trackbars de configuración
	 */
	private class ParameterChangeListener implements ChangeListener<Number> {

		private int parameterPosition;
		
		/**
		 * En el constructor recibe el indice 
		 * del array parameters
		 * @param parameterPosition
		 */
		public ParameterChangeListener(int parameterPosition) {
			super();
			this.parameterPosition = parameterPosition;
		}
		/**
		 * Evento cuando se produce un cambio.
		 * Vuelve a aplicar el filtro a la imagen
		 * Notifica a los observadores
		 */
		@Override
		public void changed(ObservableValue<? extends Number> observable,
				Number oldValue, Number newValue) {
			if(oldValue != newValue)
				ColorBGR.this.setChanged();
			
			ColorBGR.this.parameters[parameterPosition] = newValue.doubleValue();
			ColorBGR.this.applyFilter(getSourceImage());
			ColorBGR.this.notifyObservers(ColorBGR.this);
		}
	}

}
