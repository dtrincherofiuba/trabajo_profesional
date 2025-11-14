package ar.uba.fi.dtrinchero.tesis.presenter.project;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.util.Optional;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.AnyTypePermission;

import ar.uba.fi.dtrinchero.tesis.model.AppSettingsManager;
import ar.uba.fi.dtrinchero.tesis.model.Config;
import ar.uba.fi.dtrinchero.tesis.model.domain.Project;
import ar.uba.fi.dtrinchero.tesis.model.domain.VideoTrack;
import ar.uba.fi.dtrinchero.tesis.persistance.converter.EmptyConverter;
import ar.uba.fi.dtrinchero.tesis.view.project.ProjectView;
import ar.uba.fi.dtrinchero.tesis.view.videotrack.VideoTrackView;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationParams;
import ar.uba.fi.tesis.lib.presenter.AbstractPresenter;

public class ProjectPresenter extends AbstractPresenter<ProjectView>{

	private Project project;
	
	public ProjectPresenter(Project project) {
		super();
		this.setProject(project);
	}
	
	public void addVideoTrack(VideoTrack track) {
		getProject().addTrack(track);
		
		getView().addVideo(new VideoTrackView(track, this));
	}
	
	public void removeVideoTrack(VideoTrackView trackView) {
		getProject().removeTrack(trackView.getVideoTrack());
		getView().removeVideo(trackView);
	}
	
	public String getProjectFilePath() {
		return this.project.getFilePath();
	}
	public String getProjectFile() {
		return this.project.getFilePath() + ".amf";
	}
	public String getProjectName() {
		return this.project.getName();
	}

	
	public void newProject() {
		// TODO - borrar el project anterior?
		Project project = new Project();
		project.setName(Config.APP_NAME + " - Default");
		
		this.setProject(project);
		
		getView().cleanView();
	}
	
	public void saveProject(File file) {
		OutputStream outputStream;
		OutputStreamWriter writer;
		
		this.project.setFilePath(file.getAbsolutePath());
		
		try {
			outputStream = new FileOutputStream(file);
			writer = new OutputStreamWriter(outputStream, Charset.forName("UTF-8"));
			
			XStream xStream = new XStream();
	        xStream.addPermission(AnyTypePermission.ANY); // Permite cualquier tipo
			xStream.autodetectAnnotations(true);
			xStream.registerConverter(new EmptyConverter());
			
			xStream.toXML(getProject(), outputStream);
			
			outputStream.close();
			writer.close();
			
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public void openProject(File file) {
		XStream xStream = new XStream();
        xStream.addPermission(AnyTypePermission.ANY); // Permite cualquier tipo
		xStream.autodetectAnnotations(true);
		xStream.registerConverter(new EmptyConverter());

		this.setProject((Project) xStream.fromXML(file));

		getView().cleanView();
		
		for(VideoTrack track : project.getVideoTracks()) {
			getView().addVideo(new VideoTrackView(track, this));
			track.setRenderized(this.getProject().isProjectRendered());

			Optional<CalibrationParams> calibrationParams = AppSettingsManager.getInstance().findCalibrationParams(track.getCameraType());
			if(calibrationParams.isPresent()) {
				track.setCalibration(calibrationParams.get());
			}
		}
	}
	
	
	public void updateRenderState(boolean newValue) {
		for(VideoTrack track : project.getVideoTracks()) {
			track.setRenderized(newValue);
		}
		this.project.setProjectIsRendered(newValue);
	}


	public void exit() {
		getProject().stopVideos();
	}

	public Project getProject() {
		return project;
	}

	public void setProject(Project project) {
		this.project = project;
	}
	
}
