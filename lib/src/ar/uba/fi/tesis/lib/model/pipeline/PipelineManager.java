package ar.uba.fi.tesis.lib.model.pipeline;

import java.util.ArrayList;
import java.util.List;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.FrameListener;
import ar.uba.fi.tesis.lib.model.ImageWrapper;

/**
 * Clase que representa un Pipeline
 * Extiende de FrameListener. 
 * Atributos
 * - filters: Lista de filtros a aplicar
 * - listeners: Lista de FrameListener que serán notificados al finalizar de procesar la imagen
 * - sourceImage: Imagen original antes de pasar por el pipeline
 * - processedImage: Imagen final, luego de pasar por el pipeline
 */
public class PipelineManager extends FrameListener {
	
	private List<PipelineFilter> filters;
	private List<FrameListener> listeners;
	private ImageWrapper sourceImage;
	private ImageWrapper processedImage;

	
	public PipelineManager() {
		filters = new ArrayList<PipelineFilter>();
		listeners = new ArrayList<FrameListener>();
	}
	
	
	/** 
	 * Agrega un filtro al pipeline
	 * @param filter
	 */
	public void addFilter(PipelineFilter filter) {
		filters.add(filter);
	}
	
	
	/** 
	 * Remueve un filtro del pipeline
	 * @param filter
	 */
	public void removeFilter(PipelineFilter filter) {
		filters.remove(filter);
	}
	
	
	/**
	 * Agregar un listener
	 * @param listener
	 */
	public void addProcessListener(FrameListener listener) {
		listeners.add(listener);
	}
	
	
	/** 
	 * Remueve un listener
	 * @param listener
	 */
	public void removeProcessListener(FrameListener listener) {
		listeners.remove(listener);
	}
	
	
	/** 
	 * Recorre todos los filtros procesa la imagen
	 * del cuadro recibido
	 * 
	 * @param frame
	 */
	public void process(Frame frame) {
		setSourceImage(frame.getImage().clone());
		setProcessedImage(frame.getImage().clone());
		for(PipelineFilter filter : filters) {
			filter.applyFilter(getProcessedImage());
		}
		
		frame.setPostProcessedImage(getProcessedImage());
		
		notifiyListeners(frame);
	}
	

	
	/** 
	 * Dibuja en la imagen los resultados
	 * de cada filtro
	 * @param image
	 */
	public void drawResults(ImageWrapper image) {
		for(PipelineFilter filter : filters) {
			filter.drawResults(image);
		}
	}

	
	/** 
	 * Implementación del método update
	 * del observador.
	 * @param frame
	 */
	@Override
	public void update(Frame frame) {
		process(frame);
	}
	
	
	/** 
	 * Notifica a la lista de listeners que
	 * hay una actualización en el frame procesado
	 * @param frame
	 */
	private void notifiyListeners(Frame frame) {
		for(FrameListener listener : listeners) {
			listener.update(frame);
		}
	}

	
	/** 
	 * De vuelve la imagen original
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
	
	
}
