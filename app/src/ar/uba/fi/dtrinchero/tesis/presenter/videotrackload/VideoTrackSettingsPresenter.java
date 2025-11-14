package ar.uba.fi.dtrinchero.tesis.presenter.videotrackload;

import ar.uba.fi.dtrinchero.tesis.model.domain.VideoTrack;
import ar.uba.fi.dtrinchero.tesis.view.videotrack.VideoTrackSettingsView;
import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.FrameListener;
import ar.uba.fi.tesis.lib.model.Video;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineManager;
import ar.uba.fi.tesis.lib.model.pipelinefilters.Calibration;
import ar.uba.fi.tesis.lib.model.pipelinefilters.ColorHSV;
import ar.uba.fi.tesis.lib.model.pipelinefilters.GaussianBlur;
import ar.uba.fi.tesis.lib.model.tracker.MarkerDetector;
import ar.uba.fi.tesis.lib.presenter.AbstractPresenter;

public class VideoTrackSettingsPresenter  extends AbstractPresenter<VideoTrackSettingsView> {

	private VideoTrack videoTrack;
	private Video videoPreview;
	
	private PipelineManager previewPipeline;
	private ColorHSV hsvColorFilter;
	private GaussianBlur gaussianFilter;
	private Calibration calibrationFilter;
	
	private MarkerDetector detector;
	private MarkerDetectorVideoProcessor detectorProcessor;
	
	public VideoTrackSettingsPresenter(VideoTrack videoTrack) {
		this.videoTrack = videoTrack;
		this.videoPreview = new Video(videoTrack.getVideo().getFile());
				
		this.previewPipeline = new PipelineManager();
		//this.calibrationFilter = videoTrack.getCalibration().getCalibrationFilter();
		this.hsvColorFilter = new ColorHSV(videoTrack.getHsvColorFilter());
		this.gaussianFilter = videoTrack.getGaussianFilter();
		
		

		this.detector = new MarkerDetector(videoTrack.getMarkerDetector());
		this.detectorProcessor = new MarkerDetectorVideoProcessor();
		
		//if(calibrationFilter != null)
		//	this.previewPipeline.addFilter(calibrationFilter);
		
		this.previewPipeline.addFilter(hsvColorFilter);
		this.previewPipeline.addFilter(gaussianFilter);
	}
	
	public void init() {
		
		this.getView().addColorSettings(hsvColorFilter.getSettings().getVbTrackBars());
		this.getView().addDetectorSettings(detector.getSettings().getVbTrackBars());
		this.videoPreview.addObserver(previewPipeline);
		
		this.previewPipeline.addProcessListener(getView().getColorDetectorVideoFrameListener());
		this.previewPipeline.addProcessListener(detectorProcessor);
		this.previewPipeline.addProcessListener(getView().getDetectorVideoFrameListener());
		
		//if(this.videoTrack.getCalibration() != null) {
		//	this.videoPreview.setCalibratedMats(this.videoTrack.getCalibration()./getDistCoeffs1(),
		//	this.videoTrack.getCalibration().getIntrinsic1(), null, null, null, null, null);
		//}

		this.videoPreview.play();
	}

	public void save() {
		this.videoPreview.pause();
		this.videoTrack.setHsvColorFilter(new ColorHSV(hsvColorFilter));
		this.videoTrack.setMarkerDetector(new MarkerDetector(detector));
	}
	
	public void stopPreview() {
		this.videoPreview.stop();
		this.videoPreview.deleteObserver(previewPipeline);
	}
	
	private class MarkerDetectorVideoProcessor extends FrameListener {

		@Override
		public void update(Frame frame) {
			VideoTrackSettingsPresenter.this.detector.detect(frame);
			VideoTrackSettingsPresenter.this.detector.drawResults(frame.getUntaggedMarkers(),frame.getImage());
		}
		
	}
}
