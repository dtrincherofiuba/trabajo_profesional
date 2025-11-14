package ar.uba.fi.dtrinchero.tesis.model.domain;

import java.io.File;
import java.util.ArrayList;
import java.util.List;


public class Project {
	
	private String name;
	private boolean isRendered;
	private String filePath;
	private List<VideoTrack> videoTracks;
	
	//el path de archivos se construye como workingDir-projectfiledir + filename + /triangulated/ + ..
	
	public enum CameraType {
        CAMARA1("Camara1"),
        CAMARA1_STEREO("Camara1-Stereo"),
        CAMARA2("Camara2"),
		CAMARA2_STEREO("Camara2-Stereo");

        private String label;

        CameraType(String label) {
            this.label = label;
        }
        public String toString() {
            return label;
        }
    }

	public Project() {
		videoTracks = new ArrayList<VideoTrack>();
		isRendered = false;
	}
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath.substring(0, filePath.lastIndexOf('.'));
		this.setName(this.filePath.substring(this.filePath.lastIndexOf(File.separator)));
	}

	public List<VideoTrack> getVideoTracks() {
		return videoTracks;
	}

	public void addTrack(VideoTrack track) {
		videoTracks.add(track);
	}
	
	public void removeTrack(VideoTrack track) {
		videoTracks.remove(track);
	}
	
	public boolean hasTracks() {
		return (videoTracks.size() > 0);
	}
	
	public boolean isRenderable() {
		return (videoTracks.size() >= 2);
	}

	public boolean tracksAreProccessed() {
		for(VideoTrack track : videoTracks ) {
			if(! track.isProcessed() ) {
				return false;
			}
		}
		return true;
	}
	
	public void setProjectIsRendered(boolean rendered) {
		this.isRendered = true;
		
		/*for(VideoTrack track : videoTracks ) {
			if(! track.isRenderized() ) {
				this.isRendered = false;	
				//return false;
			}
		}
		this.isRendered = true;
		//return true; */
	}
	
	public boolean isProjectRendered() {
		return this.isRendered;
	}
	
	
	public void stopVideos() {
		for(VideoTrack track : videoTracks) {
			track.stop();
		}
	}
	
	public void playVideos() {
		for(VideoTrack track : videoTracks) {
			track.play();
		}
	}
	
	// esta validacion se llama en el momento de procesar y calibrar camaras..
	public boolean validateTracksCombination() {
		// las combinaciones permitidas para el procesamiento son 1 - 2 - 4 camaras:
		// No puede haber 2 camaras con el mismo CameraType;
		// Se validan los pares de camaras: cam1 - cam1-stereo / cam2 - cam2-stereo
		switch(this.videoTracks.size()) {
			case 1:	return true;
			case 2: // call match function..
				return this.matchStereoCams(videoTracks.get(0).getCameraType().toString(), 
											videoTracks.get(1).getCameraType().toString());
			case 4: return true; //garantizado que no hay camaras con el mismo tipo.(videotrackloadview)
		}
		//no cumple ninguna de las condiciones aceptadas..
		return false;
	}
	
	public boolean matchStereoCams(String cam1, String cam2) {
		if( (cam1 == CameraType.CAMARA1.toString() && cam2 == CameraType.CAMARA1_STEREO.toString() ) 
		 || (cam2 == CameraType.CAMARA1.toString() && cam1 == CameraType.CAMARA1_STEREO.toString() )) {
			return true;
		}
		if( (cam1 == CameraType.CAMARA2.toString() && cam2 == CameraType.CAMARA2_STEREO.toString() ) 
		 || (cam2 == CameraType.CAMARA2.toString() && cam1 == CameraType.CAMARA2_STEREO.toString() )) {
			return true;
		}
		return false;
	}
	
}
