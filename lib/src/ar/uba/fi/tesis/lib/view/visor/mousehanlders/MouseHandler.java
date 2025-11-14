package ar.uba.fi.tesis.lib.view.visor.mousehanlders;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.transform.Rotate;

public abstract class MouseHandler {

    protected Group group;
    protected Node scene;

    //Tracks drag starting point for x and y
	protected static double anchorX, anchorY;
	//Keep track of current angle for x and y
	protected static double anchorAngleX = 0;
	protected static double anchorAngleY = 0;
	//We will update these after drag. Using JavaFX property to bind with object
	protected static DoubleProperty angleX = new SimpleDoubleProperty(0);
	protected static DoubleProperty angleY = new SimpleDoubleProperty(0);

    protected static Rotate xRotate = new Rotate(0, Rotate.X_AXIS);
    protected static Rotate yRotate = new Rotate(0, Rotate.Z_AXIS);

    public MouseHandler(Group group, Node scene) {
        this.group = group;
        this.scene = scene;

        group.getTransforms().addAll(
            xRotate,
            yRotate
        );
        
        xRotate.angleProperty().bind(angleX);
        yRotate.angleProperty().bind(angleY);
    }

    abstract public void initBehaviour(Group group, Node scene);
    
}
