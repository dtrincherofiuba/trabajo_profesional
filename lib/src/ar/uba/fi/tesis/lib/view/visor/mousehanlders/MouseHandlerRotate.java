package ar.uba.fi.tesis.lib.view.visor.mousehanlders;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.transform.Rotate;

public class MouseHandlerRotate extends MouseHandler{

    public MouseHandlerRotate(Group group, Node scene) {
        super(group, scene);
    }

    @Override
    public void initBehaviour(Group group, Node scene) {
        scene.setOnMousePressed(event -> {
			anchorX = event.getSceneX();
			anchorY = event.getSceneY();
			anchorAngleX = angleX.get();
			anchorAngleY = angleY.get();
        });
      
        scene.setOnMouseDragged(event -> {
         	angleX.set(anchorAngleX + (anchorY - event.getSceneY()));
          	angleY.set(anchorAngleY + anchorX - event.getSceneX());
        });

		scene.setOnScroll(event -> {
            angleX.set(anchorAngleX - (event.getTotalDeltaY()));
            angleY.set(anchorAngleY + event.getTotalDeltaX());
        });

        scene.setOnScrollStarted(event -> {
            anchorX = event.getSceneX();
            anchorY = event.getSceneY();
            anchorAngleX = angleX.get();
            anchorAngleY = angleY.get();
        });
      }
}
