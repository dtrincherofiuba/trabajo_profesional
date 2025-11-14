package ar.uba.fi.tesis.lib.model.pipelinefilters;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;

/**
 * Filtro de color HSV
 * Extiende de PipelineFilter
 * Filtra los colores que no están en el rango HSV configurado
 * Ver: https://docs.opencv.org/3.4/da/d97/tutorial_threshold_inRange.html
 */
public class ColorHSV extends PipelineFilter {

	//TODO revisar parámetros iniciales
	private Double[] parameters = {7d, 24d, 86d, 255d, 171d, 255d, 5d};
	
	/**
	 * Constructor con nombre por defecto
	 * "Color filter"
	 */
	public ColorHSV() {
		this("Color filter");
	}
	
	/**
	 * Constructor Copia
	 * @param name
	 */
	public ColorHSV(ColorHSV filter) {
		super(filter.getName());
		this.parameters[0] = filter.parameters[0];
		this.parameters[1] = filter.parameters[1];
		this.parameters[2] = filter.parameters[2];
		this.parameters[3] = filter.parameters[3];
		this.parameters[4] = filter.parameters[4];
		this.parameters[5] = filter.parameters[5];
		this.parameters[6] = filter.parameters[6];
		init();
	}
	
	/**
	 * Constructor
	 * Crea las trackbar de configuración.
	 * @param name
	 */
	public ColorHSV(String name) {
		super(name);
		init();
		//getSettings().addTrackbar("Size", 0, 30, parameters[6], new ParameterChangeListener(6));
	}

	private void init() {
		getSettings().addTrackbar("Hue Low", 0, 180, parameters[0], new ParameterChangeListener(0));
		getSettings().addTrackbar("Hue High", 0, 180, parameters[1], new ParameterChangeListener(1));
		getSettings().addTrackbar("Saturation Low", 0, 255, parameters[2], new ParameterChangeListener(2));
		getSettings().addTrackbar("Saturation High", 0, 255, parameters[3], new ParameterChangeListener(3));
		getSettings().addTrackbar("Value Low", 0, 255, parameters[4], new ParameterChangeListener(4));
		getSettings().addTrackbar("Value High", 0, 255, parameters[5], new ParameterChangeListener(5));
		getSettings().addTrackbar("Morph", 1, 10, parameters[6], new ParameterChangeListener(6));

	}

	/** 
	 * Filtra los colores que no estén en el rango
	 * @param image
	 */
	@Override
	protected void doApplyFilter(ImageWrapper image) {
		Mat temp = new Mat();
		
		Scalar lowwer = new Scalar(parameters[0],parameters[2], parameters[4]);
		Scalar upper = new Scalar(parameters[1],parameters[3], parameters[5]);;
		
		//Cambia la imagen del modelo BGR a HSV
		Imgproc.cvtColor(image.getImage(), temp, Imgproc.COLOR_BGR2HSV);
		Core.inRange(temp, lowwer, upper, temp);
		
		Mat structure = Imgproc.getStructuringElement(Imgproc.MORPH_ELLIPSE, new Size(parameters[6], parameters[6]));
		Imgproc.erode(temp, temp, structure);
		Imgproc.dilate(temp, temp, structure);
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
				ColorHSV.this.setChanged();
			
			ColorHSV.this.parameters[parameterPosition] = newValue.doubleValue();
			ColorHSV.this.applyFilter(getSourceImage());
			ColorHSV.this.notifyObservers(ColorHSV.this);
		}
	}

}
