package ar.uba.fi.tesis.lib.model;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
/**
 * Frame Representa un cuadro en un video
 */
public class Frame {

	private Integer id;
	private Integer frameIndex;
	private ImageWrapper image;
	private ImageWrapper postProcessedImage;
	private List<Marker> untaggedMarkers;
	private HashMap<Integer, Marker> taggedMarkers;
	private boolean emulatedMarkers = false;

	public Frame() {
		setTaggedMarkers(new HashMap<Integer, Marker>());
	}

	/**
	 * Devuelve el numero de frame en el que se detecto el marcador
	 * @return
	 */
	public Integer getFrameIndex() {
		return frameIndex;
	}

	public void setFrameIndex(Integer frameIndex) {
		this.frameIndex = frameIndex;
	}

	/**
	 * Devuelve el ID del frame
	 * 
	 * @return Integer
	 */
	public Integer getId() {
		return id;
	}
	
	
	/** 
	 * Setea el ID del frame
	 * 
	 * @param id
	 */
	public void setId(Integer id) {
		this.id = id;
	}
	
	
	/** 
	 * Devuelve la imagen original del frame
	 * @return ImageWrapper
	 */
	public ImageWrapper getImage() {
		return image;
	}
	
	
	/** 
	 *  Setea la imagen original del frame
	 * @param image
	 */
	public void setImage(ImageWrapper image) {
		this.image = image;
	}
	
	/** 
	 * Devuelve la imagen Procesada
	 * @return ImageWrapper
	 */
	public ImageWrapper getPostProcessedImage() {
		return postProcessedImage;
	}

	
	/** 
	 * Setea la imagen procesada
	 * @param postProcessedImage
	 */
	public void setPostProcessedImage(ImageWrapper postProcessedImage) {
		this.postProcessedImage = postProcessedImage;
	}
	
	
	/** 
	 * Devuelve una lista de marcadores sin etiquetar
	 * @return List<Marker>
	 */
	public List<Marker> getUntaggedMarkers() {
		return untaggedMarkers;
	}

	
	/** 
	 * Setea lista de marcadores sin etiquetar
	 * @param markers
	 */
	public void setUntaggedMarkers(List<Marker> markers) {
		this.untaggedMarkers = markers;
	}

	
	/** 
	 * Devuelve un Map ID,Marcador
	 * @return HashMap<Integer, Marker>
	 */
	public HashMap<Integer,Marker> getTaggedMarkers() {
		return taggedMarkers;
	}

	
	/** 
	 * Setea un Mapa ID,Marcador
	 * @param taggedMarkers
	 */
	public void setTaggedMarkers(HashMap<Integer,Marker> taggedMarkers) {
		this.taggedMarkers = taggedMarkers;
	}
	
	
	/** 
	 * Agrega un marcador al mapa de marcadores.
	 * @param marker
	 */
	public void addTaggedMarker(Marker marker) {
		getTaggedMarkers().put(marker.getId(), marker);
	}
	
	
	/** 
	 * Obtiene un Marcador del mapa de marcadores.
	 * @param marker
	 * @return Marker
	 */
	public Marker getTaggedMarker(Marker marker) {
		return getTaggedMarkers().get(marker.getId());
	}
	
	
	/** 
	 * Obtiene un Marcador del mapa de marcadores buscando por ID
	 * @param id
	 * @return Marker
	 */
	public Marker getTaggedMarkerById(Integer id) {
		return getTaggedMarkers().get(id);
	}
	
	public int getTotalDetectedMarkers() {
		return getTaggedMarkers().size() + getUntaggedMarkers().size();
	}

	public List<Marker> getAllMarkers() {
		List<Marker> allMarkers = new ArrayList<Marker>();

		allMarkers.addAll(this.getUntaggedMarkers());
		allMarkers.addAll(this.getTaggedMarkers().values());

		return allMarkers;
	}

	public boolean hasEmulatedMarkers() {
		return emulatedMarkers;
	}

	public void setEmulatedMarkers(boolean emulatedMarkers) {
		this.emulatedMarkers = emulatedMarkers;
	}

}
