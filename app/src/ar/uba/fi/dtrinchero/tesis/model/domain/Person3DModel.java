package ar.uba.fi.dtrinchero.tesis.model.domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.fxyz3d.shapes.composites.PolyLine3D;

import ar.uba.fi.tesis.lib.utils.GraphsUtils;
import javafx.animation.AnimationTimer;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.concurrent.Task;
import javafx.geometry.Point3D;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Affine;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

import java.util.List;

import javafx.geometry.Point3D;
import javafx.scene.Group;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Translate;

public class Person3DModel extends Group  {

    private List<Point3D> leftHipList;
    private List<Point3D> rightHipList;
    private List<Point3D> leftKneeList;
    private List<Point3D> rightKneeList;
    private List<Point3D> leftAnkleList;
    private List<Point3D> rightAnkleList;
    private List<Point3D> leftHeelList;
    private List<Point3D> rightHeelList;
    private List<Point3D> leftInStepList;
    private List<Point3D> rightInStepList;

    private PolyLine3D hip;
    private PolyLine3D rightFemur;
    private PolyLine3D leftFemur;
    private PolyLine3D rightShin;
    private PolyLine3D leftShin;
    private PolyLine3D rightAnkleHeel;
    private PolyLine3D leftAnkleHeel;
    private PolyLine3D rightAnkleInStep;
    private PolyLine3D leftAnkleInStep;

    private Sphere rightHip;
    private Sphere rightKnee;
    private Sphere rightAnkle;
    private Sphere rightHeel;
    private Sphere rightInStep;

    private Sphere leftHip;
    private Sphere leftKnee;
    private Sphere leftAnkle;
    private Sphere leftHeel;
    private Sphere leftInStep;

    PhongMaterial leftMaterial;
    PhongMaterial rightMaterial;

	private DoubleProperty positionXrightHip = new SimpleDoubleProperty(0);
	private DoubleProperty positionYrightHip = new SimpleDoubleProperty(0);
	private DoubleProperty positionZrightHip = new SimpleDoubleProperty(0);

	private DoubleProperty positionXrightKnee = new SimpleDoubleProperty(0);
	private DoubleProperty positionYrightKnee = new SimpleDoubleProperty(0);
	private DoubleProperty positionZrightKnee = new SimpleDoubleProperty(0);

    private DoubleProperty positionXrightAnkle = new SimpleDoubleProperty(0);
	private DoubleProperty positionYrightAnkle = new SimpleDoubleProperty(0);
	private DoubleProperty positionZrightAnkle = new SimpleDoubleProperty(0);

    private DoubleProperty positionXrightHeel = new SimpleDoubleProperty(0);
	private DoubleProperty positionYrightHeel = new SimpleDoubleProperty(0);
	private DoubleProperty positionZrightHeel = new SimpleDoubleProperty(0);

    private DoubleProperty positionXrightInStep = new SimpleDoubleProperty(0);
	private DoubleProperty positionYrightInStep = new SimpleDoubleProperty(0);
	private DoubleProperty positionZrightInStep = new SimpleDoubleProperty(0);

	private DoubleProperty positionXleftHip = new SimpleDoubleProperty(0);
	private DoubleProperty positionYleftHip = new SimpleDoubleProperty(0);
	private DoubleProperty positionZleftHip = new SimpleDoubleProperty(0);

	private DoubleProperty positionXleftKnee = new SimpleDoubleProperty(0);
	private DoubleProperty positionYleftKnee = new SimpleDoubleProperty(0);
	private DoubleProperty positionZleftKnee = new SimpleDoubleProperty(0);

    private DoubleProperty positionXleftAnkle = new SimpleDoubleProperty(0);
	private DoubleProperty positionYleftAnkle = new SimpleDoubleProperty(0);
	private DoubleProperty positionZleftAnkle = new SimpleDoubleProperty(0);

    private DoubleProperty positionXleftHeel = new SimpleDoubleProperty(0);
	private DoubleProperty positionYleftHeel = new SimpleDoubleProperty(0);
	private DoubleProperty positionZleftHeel = new SimpleDoubleProperty(0);

    private DoubleProperty positionXleftInStep = new SimpleDoubleProperty(0);
	private DoubleProperty positionYleftInStep = new SimpleDoubleProperty(0);
	private DoubleProperty positionZleftInStep = new SimpleDoubleProperty(0);

    private static double FACTOR = 0.2;
    private static double RADIO = 0.15;//3 * FACTOR;
    private static double CONNECTOR = 0.35;
    private static double SIZE = 0.35;//2 * FACTOR;
    private static double OFFSET_IZQ_Z = 0;
    private static double OFFSET_IZQ_X = 0;
    
    private IntegerProperty CURRENT_FRAME;
    private int MAX_FRAMES = 0;

    private Person3DModelTimer movement;

    

    public Person3DModel(String projectPath) {
        rightHipList = ProjectData.buildRightHip(projectPath);
        rightKneeList = ProjectData.buildRightKnee(projectPath);
        rightAnkleList  = ProjectData.buildRightAnkle(projectPath);
        rightHeelList = ProjectData.buildRightHeel(projectPath);
        rightInStepList = ProjectData.buildRightInStep(projectPath);

        leftHipList = ProjectData.buildLeftHip(projectPath);
        leftKneeList = ProjectData.buildLeftKnee(projectPath);
        leftAnkleList = ProjectData.buildLeftAnkle(projectPath);
        leftHeelList = ProjectData.buildLeftHeel(projectPath);
        leftInStepList = ProjectData.buildLeftInStep(projectPath);

        leftMaterial = new PhongMaterial();
        leftMaterial.setDiffuseColor(Color.RED);  // Aquí estableces el color de la esfera

        rightMaterial = new PhongMaterial();
        rightMaterial.setDiffuseColor(Color.GREEN); 
        
        movement = new Person3DModelTimer();

        CURRENT_FRAME = new SimpleIntegerProperty(-1);
        CURRENT_FRAME.addListener(new ChangeListener<Number>() {

            @Override
            public void changed(ObservableValue<? extends Number> observable, Number oldValue, Number newValue) {
                doGoToFrame(newValue.intValue());
            }
            
        });
        
        setMaxFrames(this.getMaxMarkersList() );//Math.max(leftHipList.size(),rightHipList.size() ) - 1);
    }
    public int getMaxMarkersList() {
    	List<List<Point3D>> lists = Arrays.asList(
    			leftHipList, leftKneeList, leftAnkleList, leftHeelList, leftInStepList,
    			rightHipList, rightKneeList, rightAnkleList, rightHeelList, rightInStepList);
    	
    	int maxSize = 0;
        for (List<Point3D> list : lists) {
            if (list.size() > maxSize) {
                maxSize = list.size();
                break;
            }
        }
        return maxSize;
    }
    
    public void buildPerson() {

    	if(rightHipList.size() > 0) {
    		
	        rightHip = new Sphere(RADIO);
            rightHip.setMaterial(rightMaterial);
	        rightHip.translateXProperty().bind(positionXrightHip);
	        rightHip.translateYProperty().bind(positionYrightHip);
	        rightHip.translateZProperty().bind(positionZrightHip);
	        this.getChildren().add(rightHip);
    	}
        if(rightKneeList.size() > 0) {
	
	        rightKnee = new Sphere(RADIO);
            rightKnee.setMaterial(rightMaterial);

	        rightKnee.translateXProperty().bind(positionXrightKnee);
	        rightKnee.translateYProperty().bind(positionYrightKnee);
	        rightKnee.translateZProperty().bind(positionZrightKnee);
	        this.getChildren().add(rightKnee);
        }
        if(rightAnkleList.size() > 0) {
	
	        rightAnkle = new Sphere(RADIO);
            rightAnkle.setMaterial(rightMaterial);

	        rightAnkle.translateXProperty().bind(positionXrightAnkle);
	        rightAnkle.translateYProperty().bind(positionYrightAnkle);
	        rightAnkle.translateZProperty().bind(positionZrightAnkle);
	        this.getChildren().add(rightAnkle);
        }
        if(rightHeelList.size() > 0) {
	
	        rightHeel = new Sphere(RADIO);
            rightHeel.setMaterial(rightMaterial);

            
	        rightHeel.translateXProperty().bind(positionXrightHeel);
	        rightHeel.translateYProperty().bind(positionYrightHeel);
	        rightHeel.translateZProperty().bind(positionZrightHeel);
	        this.getChildren().add(rightHeel);
        }
        if(rightInStepList.size() > 0) {
	
	        rightInStep = new Sphere(RADIO);
            rightInStep.setMaterial(rightMaterial);


	        rightInStep.translateXProperty().bind(positionXrightInStep);
	        rightInStep.translateYProperty().bind(positionYrightInStep);
	        rightInStep.translateZProperty().bind(positionZrightInStep);
	        this.getChildren().add(rightInStep);
        }        
	        
        if(leftHipList.size() > 0 ) {
	        leftHip = new Sphere(RADIO);
            leftHip.setMaterial(leftMaterial);


	        leftHip.translateXProperty().bind(positionXleftHip);
	        leftHip.translateYProperty().bind(positionYleftHip);
	        leftHip.translateZProperty().bind(positionZleftHip);
	        this.getChildren().add(leftHip);
        }
        if(leftKneeList.size() > 0 ) {
	        leftKnee = new Sphere(RADIO);
            leftKnee.setMaterial(leftMaterial);

	        leftKnee.translateXProperty().bind(positionXleftKnee);
	        leftKnee.translateYProperty().bind(positionYleftKnee);
	        leftKnee.translateZProperty().bind(positionZleftKnee);
	        this.getChildren().add(leftKnee);
        }
        if(leftAnkleList.size() > 0 ) {
	        leftAnkle = new Sphere(RADIO);
            leftAnkle.setMaterial(leftMaterial);

	        leftAnkle.translateXProperty().bind(positionXleftAnkle);
	        leftAnkle.translateYProperty().bind(positionYleftAnkle);
	        leftAnkle.translateZProperty().bind(positionZleftAnkle);
	        this.getChildren().add(leftAnkle);
        }
        if(leftHeelList.size() > 0 ) {
    	    
	        leftHeel = new Sphere(RADIO);
            leftHeel.setMaterial(leftMaterial);

	        leftHeel.translateXProperty().bind(positionXleftHeel);
	        leftHeel.translateYProperty().bind(positionYleftHeel);
	        leftHeel.translateZProperty().bind(positionZleftHeel);
	        this.getChildren().add(leftHeel);
        }
        if(leftInStepList.size() > 0 ) {
    	    
	        leftInStep = new Sphere(RADIO);
            leftInStep.setMaterial(leftMaterial);


	        leftInStep.translateXProperty().bind(positionXleftInStep);
	        leftInStep.translateYProperty().bind(positionYleftInStep);
	        leftInStep.translateZProperty().bind(positionZleftInStep);
	        this.getChildren().add(leftInStep); 
        }
	     
        
        nextFrame();

        Point3D point;
        point = getCenter(0);
        point = point.multiply(SIZE);
        var center = new Sphere(RADIO);
        center.setMaterial(new PhongMaterial(Color.RED));
        center.getTransforms().add(new Translate(point.getX(),point.getY(),point.getZ()));

        //this.getChildren().add(center);

        //this.getTransforms().add(new Translate(-1*point.getX(), -1*point.getY(), -1*point.getZ()));
        this.getTransforms().addAll(new Rotate(90, Rotate.X_AXIS)
            ,new Rotate(0, Rotate.Y_AXIS)
        );
        this.getTransforms().add(new Translate(-1*point.getX(), -1*point.getY(), -1*point.getZ()));
        
    }

    public int getMaxFrames() {
        return MAX_FRAMES;
    }

    public void setMaxFrames(int maxFrames) {
        MAX_FRAMES = maxFrames;
    }

    public int getCurrentFrame() {
        return CURRENT_FRAME.getValue().intValue();
    }

    public IntegerProperty getCurrentFrameProperty() {
        return CURRENT_FRAME;
    }

    private void incrementFrame() {
        CURRENT_FRAME.set(getCurrentFrame() + 1);
    }

    public Point3D getCenter(int frame) {
        List<Point3D> points = new ArrayList<Point3D>();
        double avgX = 0;
        double avgY = 0;
        double avgZ = 0;

        if(rightHipList.size() > frame) {
        	points.add( rightHipList.get(frame));
        } if(rightKneeList.size() > frame) {
        	points.add( rightKneeList.get(frame));
        } if(rightAnkleList.size() > frame) {
        	points.add( rightAnkleList.get(frame));
        } if(rightHeelList.size() > frame) {
        	points.add( rightHeelList.get(frame));
        } if(rightInStepList.size() > frame) {
        	points.add( rightInStepList.get(frame));
        }
        if(leftHipList.size() > frame) {
	        points.add( leftHipList.get(frame));
        } if(leftKneeList.size() > frame) {
	        points.add( leftKneeList.get(frame));
    	} if(leftAnkleList.size() > frame) {
	        points.add( leftAnkleList.get(frame));
    	} if(leftHeelList.size() > frame) {
    		points.add( leftHeelList.get(frame));
    	} if(leftInStepList.size() > frame) {
    		points.add( leftInStepList.get(frame));	        	
        }
        
        for(int i = 0; i < points.size(); i++) {
            Point3D currentPoint = points.get(i);
            avgX += currentPoint.getX();
            avgY += currentPoint.getY();
            avgZ += currentPoint.getZ();
        }

        avgX = avgX / points.size();
        avgY = avgY / points.size();
        avgZ = avgZ / points.size();

        return new Point3D(avgX, avgY, avgZ);
    }

    public void start() {
        movement.start();
    }

    public void pause() {
        movement.stop();
    }

    public void nextFrame() {
        incrementFrame();

        doGoToFrame(getCurrentFrame());
    }

    public void goToFrame(int frame) {
        int direction = 1;
        int currentFrame = getCurrentFrame();

        if(frame < currentFrame)
            direction = -1;

        for(int i=currentFrame + direction; currentFrame != (frame); i=i+direction) {
            currentFrame = i;

            doGoToFrame(currentFrame);
        }

    }

    private void doGoToFrame(int frame) {
        Point3D point;

        List<org.fxyz3d.geometry.Point3D> hipPoints = new ArrayList<org.fxyz3d.geometry.Point3D>();

        List<org.fxyz3d.geometry.Point3D> rightFemurPoints = new ArrayList<org.fxyz3d.geometry.Point3D>();
        List<org.fxyz3d.geometry.Point3D> rightShinPoints = new ArrayList<org.fxyz3d.geometry.Point3D>();
        List<org.fxyz3d.geometry.Point3D> rightAnkleHeelPoints = new ArrayList<org.fxyz3d.geometry.Point3D>();
        List<org.fxyz3d.geometry.Point3D> rightAnkleInStepPoints = new ArrayList<org.fxyz3d.geometry.Point3D>();

        List<org.fxyz3d.geometry.Point3D> leftShinPoints = new ArrayList<org.fxyz3d.geometry.Point3D>();
        List<org.fxyz3d.geometry.Point3D> leftFemurPoints = new ArrayList<org.fxyz3d.geometry.Point3D>();
        List<org.fxyz3d.geometry.Point3D> leftAnkleHeelPoints = new ArrayList<org.fxyz3d.geometry.Point3D>();
        List<org.fxyz3d.geometry.Point3D> leftAnkleInStepPoints = new ArrayList<org.fxyz3d.geometry.Point3D>();

        int currentFrame = frame;
        if(rightHipList.size() > currentFrame) {
            //RIGHT
        	point = rightHipList.get(currentFrame);
	        point = point.multiply(SIZE);
	
	        hipPoints.add(GraphsUtils.convertPoint(point));
	        rightFemurPoints.add(GraphsUtils.convertPoint(point));
	
	        positionXrightHip.set(point.getX());
	        positionYrightHip.set(point.getY());
	        positionZrightHip.set(point.getZ());
        }
        
        if(rightKneeList.size() > currentFrame) {	        
	        point = rightKneeList.get(currentFrame);
	        point = point.multiply(SIZE);
	        
	        rightFemurPoints.add(GraphsUtils.convertPoint(point));
	        rightShinPoints.add(GraphsUtils.convertPoint(point));
	
	        positionXrightKnee.set(point.getX());
	        positionYrightKnee.set(point.getY());
	        positionZrightKnee.set(point.getZ());
	        	        
	        if(rightFemurPoints.size()>=2) {        	        
		        
	            this.getChildren().remove(rightFemur);
	        	rightFemur = new PolyLine3D(rightFemurPoints, ((float)CONNECTOR), Color.BLUE);
		        this.getChildren().add(rightFemur);
		        
	        }
        }
        if(rightAnkleList.size() > currentFrame) {
	        point = rightAnkleList.get(currentFrame);
	        point = point.multiply(SIZE);
	
	        rightShinPoints.add(GraphsUtils.convertPoint(point));
	        rightAnkleHeelPoints.add(GraphsUtils.convertPoint(point));
	        rightAnkleInStepPoints.add(GraphsUtils.convertPoint(point));
	
	        if(rightShinPoints.size()>=2) {
	            this.getChildren().remove(rightShin);
	        	rightShin = new PolyLine3D(rightShinPoints, ((float)CONNECTOR), Color.BLUE);
		        this.getChildren().add(rightShin);
	        }
	        
	        positionXrightAnkle.set(point.getX());
	        positionYrightAnkle.set(point.getY());
	        positionZrightAnkle.set(point.getZ());
        }
        if(rightHeelList.size() > currentFrame) {
	        point = rightHeelList.get(currentFrame);
	        point = point.multiply(SIZE);
	
	        rightAnkleHeelPoints.add(GraphsUtils.convertPoint(point));
	        if(rightAnkleHeelPoints.size()>=2) {
	            this.getChildren().remove(rightAnkleHeel);
	        	rightAnkleHeel = new PolyLine3D(rightAnkleHeelPoints, ((float)CONNECTOR), Color.BLUE);
		        this.getChildren().add(rightAnkleHeel);
	        }
	        
	        positionXrightHeel.set(point.getX());
	        positionYrightHeel.set(point.getY());
	        positionZrightHeel.set(point.getZ());
        }
        if(rightInStepList.size() > currentFrame) {
	        point = rightInStepList.get(currentFrame);
	        point = point.multiply(SIZE);
	
	        rightAnkleInStepPoints.add(GraphsUtils.convertPoint(point));
	        if(rightAnkleInStepPoints.size()>=2) {        
	            this.getChildren().remove(rightAnkleInStep);
	        	rightAnkleInStep = new PolyLine3D(rightAnkleInStepPoints, ((float)CONNECTOR), Color.BLUE);
		        this.getChildren().add(rightAnkleInStep);
	        }
	        
	        positionXrightInStep.set(point.getX());
	        positionYrightInStep.set(point.getY());
	        positionZrightInStep.set(point.getZ());
        }

        //LEFT
        if(frame==0) {        	
	        OFFSET_IZQ_X = 0;//-Math.abs(leftHipList.get(currentFrame).getX()) * 5;
	        OFFSET_IZQ_Z = 0;//Math.abs(leftHipList.get(currentFrame).getX()) * 20;
        }
        
        if (leftHipList.size() > currentFrame) {	        
	        point = leftHipList.get(currentFrame);
	        point = point.multiply(SIZE);
	        point = point.add(OFFSET_IZQ_X, 0, OFFSET_IZQ_Z);
	        
	        hipPoints.add(GraphsUtils.convertPoint(point));
	        leftFemurPoints.add(GraphsUtils.convertPoint(point));
	
	        positionXleftHip.set(point.getX());
	        positionYleftHip.set(point.getY());
	        positionZleftHip.set(point.getZ());
        }
        if(leftKneeList.size() > currentFrame) {
	        point = leftKneeList.get(currentFrame);
	        point = point.multiply(SIZE);
	        point = point.add(OFFSET_IZQ_X, 0, OFFSET_IZQ_Z);
	        
	        leftFemurPoints.add(GraphsUtils.convertPoint(point));
	        leftShinPoints.add(GraphsUtils.convertPoint(point));

	        if(leftFemurPoints.size()>=2) {        	        
	            this.getChildren().remove(leftFemur);
	        	leftFemur = new PolyLine3D(leftFemurPoints, ((float)CONNECTOR), Color.BLUE);
		        this.getChildren().add(leftFemur);
	        }
	        
	        positionXleftKnee.set(point.getX());
	        positionYleftKnee.set(point.getY());
	        positionZleftKnee.set(point.getZ());
        }
        if(leftAnkleList.size() > currentFrame) {    
	        point = leftAnkleList.get(currentFrame);
	        point = point.multiply(SIZE);
	        point = point.add(OFFSET_IZQ_X, 0, OFFSET_IZQ_Z);
	        
	        leftShinPoints.add(GraphsUtils.convertPoint(point));
	        leftAnkleHeelPoints.add(GraphsUtils.convertPoint(point));
	        leftAnkleInStepPoints.add(GraphsUtils.convertPoint(point));

	        if(leftShinPoints.size()>=2) {        
	            this.getChildren().remove(leftShin);
	        	leftShin = new PolyLine3D(leftShinPoints, ((float)CONNECTOR), Color.BLUE);
		        this.getChildren().add(leftShin);
	        }
	
	        positionXleftAnkle.set(point.getX());
	        positionYleftAnkle.set(point.getY());
	        positionZleftAnkle.set(point.getZ());
        }
        if(leftHeelList.size() > currentFrame) {
	        point = leftHeelList.get(currentFrame);
	        point = point.multiply(SIZE);
	        point = point.add(OFFSET_IZQ_X, 0, OFFSET_IZQ_Z);
	        
	        leftAnkleHeelPoints.add(GraphsUtils.convertPoint(point));
	        if(leftAnkleHeelPoints.size()>=2) {
	            this.getChildren().remove(leftAnkleHeel);
	        	leftAnkleHeel = new PolyLine3D(leftAnkleHeelPoints, ((float)CONNECTOR), Color.BLUE);
		        this.getChildren().add(leftAnkleHeel);
	        }
	        
	        positionXleftHeel.set(point.getX());
	        positionYleftHeel.set(point.getY());
	        positionZleftHeel.set(point.getZ());
        }
        if(leftInStepList.size() > currentFrame) {
	        point = leftInStepList.get(currentFrame);
	        point = point.multiply(SIZE);
	        point = point.add(OFFSET_IZQ_X, 0, OFFSET_IZQ_Z);
	        
	        leftAnkleInStepPoints.add(GraphsUtils.convertPoint(point));
	        if(leftAnkleInStepPoints.size()>=2) {        
	            this.getChildren().remove(leftAnkleInStep);
	        	leftAnkleInStep = new PolyLine3D(leftAnkleInStepPoints, ((float)CONNECTOR), Color.BLUE);
		        this.getChildren().add(leftAnkleInStep);
	        }
	
	        positionXleftInStep.set(point.getX());
	        positionYleftInStep.set(point.getY());
	        positionZleftInStep.set(point.getZ());
        }
        if(hipPoints.size()>=2) {
            this.getChildren().remove(hip);
	        hip = new PolyLine3D(hipPoints, ((float)CONNECTOR), Color.BLUE);
	        this.getChildren().add(hip);
        }
    }

    private class Person3DModelTimer extends AnimationTimer {

        @Override
        public void handle(long now) {
            doHandle();
        }

        private void doHandle() {
            if(getCurrentFrame() >= MAX_FRAMES) {
                stop();
			}
            else
                Person3DModel.this.nextFrame();
        }
    }
   
}
