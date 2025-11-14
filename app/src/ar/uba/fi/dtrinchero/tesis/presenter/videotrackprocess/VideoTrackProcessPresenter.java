package ar.uba.fi.dtrinchero.tesis.presenter.videotrackprocess;

import java.io.File;

import ar.uba.fi.dtrinchero.tesis.model.domain.ExportCSVOnFinishEvent;
//import ar.uba.fi.dtrinchero.tesis.model.domain.ExportJSONOnFinishEvent;
import ar.uba.fi.dtrinchero.tesis.model.domain.VideoTrack;
import ar.uba.fi.dtrinchero.tesis.view.videotrack.VideoTrackProcessView;
import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.model.IEventListener;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.model.Video;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineManager;
import ar.uba.fi.tesis.lib.model.pipelinefilters.Calibration;
import ar.uba.fi.tesis.lib.model.tracker.MarkerTaggerFirstTime;
import ar.uba.fi.tesis.lib.model.tracker.Tracker;
import ar.uba.fi.tesis.lib.presenter.AbstractPresenter;

public class VideoTrackProcessPresenter extends AbstractPresenter<VideoTrackProcessView> {
    
    private MarkerTaggerFirstTime firstTimeTagger;
	private VideoTrack track;
	private String projectFilePath;
	private Video video;

    public VideoTrackProcessPresenter(VideoTrack track, String projectFile) {
		this.track = track;
		this.projectFilePath = projectFile.substring(0, projectFile.lastIndexOf('.'));
		this.video = new Video(track.getVideo().getFile()); 
    }

    public void process(String pathToFile, String fileName, String fileExtension, IEventListener handlerAfterProcess) {
		//PipelineManager: El pipeline debe observar el video
		//    - HSV
		//    - GaussianFilter
		// Tracker: Debe escuchar al pipeline manager
		//    - Detector
		//ExportTaggedJSONListener csvListener = new ExportTaggedJSONListener(pathToFile + File.separator + "byFrame" + fileName);
		//ExportCSVListener csvListener = new ExportCSVListener(pathToFile);
        //ExportUnTaggedCSVListener csvListener = new ExportUnTaggedCSVListener(pathToFile);
    	
		firstTimeTagger = new  MarkerTaggerFirstTime(getView());
		firstTimeTagger.setVideoListener(getView().getPreviewListener());

		Tracker tracker = new Tracker(track.getMarkerDetector(),firstTimeTagger);
		String filetrackPath = this.projectFilePath + File.separator + "data-process";
		String filetrackName = track.getName(); //+fileName;
		IEventListener internCsvOnFinishEvent = new ExportCSVOnFinishEvent(filetrackPath, filetrackName, tracker, track);
		
		//limpio archivos triangulados, procesado y pongo en falso..
		this.clearOldTriangulatedFiles();
		track.setRenderized(false);
        track.setProcessed(false);
		
		Calibration calibrationFilter = new Calibration();
		calibrationFilter.setIntrinsic(track.getCalibration().getIntrinsic1());
		calibrationFilter.setDistCoeffs(track.getCalibration().getDistCoeffs1());

		
		PipelineManager pipeline = new PipelineManager();
		//pipeline.addFilter(calibrationFilter);
		pipeline.addFilter(track.getHsvColorFilter());
		pipeline.addFilter(track.getGaussianFilter());
		pipeline.addProcessListener(tracker);

		tracker.addProcessListener(getView().getPreviewListener());
		//tracker.setCalibrationParams(track.getCalibration());

		video.addObserver(pipeline);
		video.addOnFinishEventListener(internCsvOnFinishEvent);
		video.addOnFinishEventListener(handlerAfterProcess);
		//if(track.getCalibration() != null)
		//	video.setCalibratedMats(track.getCalibration().getDistCoeffs1(), track.getCalibration().//getIntrinsic1(), null, null, null, null, null);
		video.setLoop(false);
		video.setUseBuffer(false);
        video.play();
        Console.log("Empezando a procesar");
        
	}

    private void clearOldTriangulatedFiles() {
    	//String triangulatedPath = new File("..").getAbsolutePath() + File.separator
			//	+ this.projectName + File.separator + "triangulated";
    	String triangulatedPath = this.projectFilePath + File.separator + "triangulated";
    	File[] oldTriangulatedFiles = new File(triangulatedPath).listFiles();
		
		if (oldTriangulatedFiles == null) {
			return;
		}
		for(File oldFile : oldTriangulatedFiles) {
			if(oldFile.isFile()) {				
				Console.log("file to remove: " + oldFile);
				oldFile.delete();
			}
		}
    }
    
	public boolean validateTagging() {
		return this.firstTimeTagger.validateTagging();
	}

	public void taggedFinished() {
        if(firstTimeTagger != null)
            this.firstTimeTagger.finishTagging();
	}

	public void selectMarker(Marker marker) {
		if(firstTimeTagger != null)
			this.firstTimeTagger.selectMarker(marker);
	}


}
