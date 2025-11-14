package ar.uba.fi.dtrinchero.tesis.presenter.results;

import java.io.File;

import ar.uba.fi.dtrinchero.tesis.model.domain.ProjectData;
import ar.uba.fi.dtrinchero.tesis.view.results.ResultsView;
import ar.uba.fi.tesis.lib.presenter.AbstractPresenter;
import javafx.collections.FXCollections;
import javafx.scene.chart.XYChart;
import javafx.scene.paint.Color;

public class ResultsPresenter extends AbstractPresenter<ResultsView> {

	private String projectPath;
	
	public ResultsPresenter(String projectPath) {
		
		//this.projectPath = ".." + File.separator + projectName + File.separator+"triangulated"+ File.separator;
		this.projectPath = projectPath + File.separator + "triangulated" + File.separator;
	}
	
	public String getProjectPath() {
		return this.projectPath;
	}
	
    public void addCharts() {
    	String anglePath = this.projectPath + "angulos" + File.separator;
        getView().addChart("Left Hip",ProjectData.buildLeftHipAngle(anglePath), Color.YELLOW);
        getView().addChart("Right Hip",ProjectData.buildRightHipAngle(anglePath), Color.GREEN);
        //getView().addChart("Right Hip 3d",ProjectData.buildRightHipAngle3d(anglePath), Color.YELLOW);
		getView().addChart("Left Knee",ProjectData.buildLeftKneeAngle(anglePath), Color.YELLOW);
		getView().addChart("Right Knee",ProjectData.buildRightKneeAngle(anglePath), Color.GREEN);
	//	getView().addChart("Right Knee 3d",ProjectData.buildRightKneeAngle3d(anglePath), Color.YELLOW);
	//	getView().addChart("Left Knee 3d",ProjectData.buildLeftKneeAngle3d(anglePath), Color.GREEN);

		getView().addChart("Left Ankle",ProjectData.buildLeftAnkleAngle(anglePath), Color.YELLOW);
		getView().addChart("Right Ankle",ProjectData.buildRightAnkleAngle(anglePath), Color.GREEN);
	//	getView().addChart("Right Ankle 3d",ProjectData.buildRightAnkleAngle3d(anglePath), Color.YELLOW);
	//	getView().addChart("Left Ankle 3d",ProjectData.buildLeftAnkleAngle3d(anglePath), Color.GREEN);
		getView().addChart("Abduction Hip",ProjectData.buildAbductionHipAngle(anglePath), Color.GREEN);

    }
    
}
