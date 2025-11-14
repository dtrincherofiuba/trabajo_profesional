package ar.uba.fi.dtrinchero.tesis.presenter.videotrackload;

import java.util.Optional;

import ar.uba.fi.dtrinchero.tesis.model.AppSettingsManager;
import ar.uba.fi.dtrinchero.tesis.model.domain.VideoTrack;
import ar.uba.fi.dtrinchero.tesis.presenter.project.ProjectPresenter;
import ar.uba.fi.dtrinchero.tesis.view.videotrack.VideoTrackLoadView;
import ar.uba.fi.tesis.lib.model.Video;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationParams;
import ar.uba.fi.tesis.lib.presenter.AbstractPresenter;

public class VideoTrackLoadPresenter  extends AbstractPresenter<VideoTrackLoadView> {

	private ProjectPresenter projectPresenter;
	
	public VideoTrackLoadPresenter(ProjectPresenter projectPresenter) {
		this.projectPresenter = projectPresenter;
	}
	
	public void save() {
		Video video = new Video(getView().getFile());
		VideoTrack track = new VideoTrack();
		track.setVideo(video);
		track.setName(getView().getTrackNameText());
		track.setCameraType(getView().getCameraType());
		track.setCalibration(getTrackCalibration());
		
		projectPresenter.addVideoTrack(track);
	}
	
	public ProjectPresenter getProjectPresenter() {
		return projectPresenter;
	}

	private CalibrationParams getTrackCalibration() {
		Optional<CalibrationParams> calibrationParams = AppSettingsManager.getInstance().findCalibrationParams(getView().getCameraType());
		if(!calibrationParams.isPresent())
			return null;

		return calibrationParams.get();
	}
	
}
