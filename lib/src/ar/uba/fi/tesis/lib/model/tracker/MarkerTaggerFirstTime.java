package ar.uba.fi.tesis.lib.model.tracker;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.ImageListener;
import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.view.tracker.tagger.IMarkerListView;
import javafx.application.Platform;

/**
 * Estrategia para etiquetar marcadores en el primer cuadro Dado que no hay
 * suficiente información a cada marcador le agrega un ID único
 * autoincrementable
 */
public class MarkerTaggerFirstTime extends MarkerTagger {

	private IMarkerListView view;
	private ImageListener videoListener;
	private Frame currentFrame;
	//private int maxMarkersTagged;

	public MarkerTaggerFirstTime(IMarkerListView view) {
		this.view = view;
	}

	public ImageListener getVideoListener() {
		return videoListener;
	}

	public void setVideoListener(ImageListener videoListener) {
		this.videoListener = videoListener;
	}

	//paso el atributo a la clase abstracta para ser consultada por cualquier hijo..
	/*public int getMaxMarkersTagged() {
		return this.maxMarkersTagged;
	}*/

	@Override
	public void doTagg(List<Frame> processedFrames, Frame currentFrame) {
		
		this.currentFrame = currentFrame;

		try {
			synchronized(this) {
				updateView(view, currentFrame.getAllMarkers());
				getVideoListener().update(currentFrame.getImage());
				wait();
			}
		} catch (InterruptedException e) {
			e.printStackTrace();
		}

		Iterator<Marker> markers = currentFrame.getUntaggedMarkers().iterator();

		while(markers.hasNext()) {
			Marker marker = markers.next();

			if(marker.getId() != Marker.MarkerName.SIN_DEFINIR.ordinal()) {
				if(marker.getId() != Marker.MarkerName.IGNORAR.ordinal()) {
					currentFrame.addTaggedMarker(marker);
					maxMarkersTagged++;
				}

				markers.remove();
			}
		}
			
	}

	@Override
	public Boolean match(Marker markerToTagg, Marker markerTagged) {
		return null;
	}

	public boolean validateTagging() {
		Iterator<Marker> markers = currentFrame.getAllMarkers().iterator();

		List<Integer> checkMap = new ArrayList<Integer>();
		while(markers.hasNext()) {
			Marker marker = markers.next();
			if(marker.getId() ==  Marker.MarkerName.SIN_DEFINIR.ordinal() 
				|| checkMap.contains(marker.getId()))
				return false;

			if(marker.getId() != Marker.MarkerName.IGNORAR.ordinal())
				checkMap.add(marker.getId());
		}

		return true;
	}

	public void finishTagging() {
		Console.log("Marcadores etiquetados");
		synchronized(this) {
			notify();
		}
	}

	public void updateView(IMarkerListView view, List<Marker>markers) {
		Platform.runLater(new Runnable() {
			@Override
			public void run() {
				view.updateMarkerList(markers);
			}
		});
	}

	public void selectMarker(Marker marker) {
		ImageWrapper original = currentFrame.getImage().clone();

		//Recuadro en la posicion detectada
		Imgproc.rectangle(original.getImage(),
				new Point(marker.getX()-marker.getRadius(), marker.getY()-marker.getRadius()), 
				new Point(marker.getX()+marker.getRadius(), marker.getY()+marker.getRadius()),
				new Scalar(0, 0, 255),2);
		//Circulo rojo en el centro detectado
		Imgproc.circle(original.getImage(), new Point(marker.getX(),marker.getY()), 2, new Scalar(0,0,255));
		
		//Circulo azul en el lugar estimado
		if(marker.getNextX() != null && marker.getNextY() != null)
			Imgproc.circle(original.getImage(), new Point(marker.getNextX(),marker.getNextY()), 2, new Scalar(255,0,0));
		
		getVideoListener().update(original);
	}



}
