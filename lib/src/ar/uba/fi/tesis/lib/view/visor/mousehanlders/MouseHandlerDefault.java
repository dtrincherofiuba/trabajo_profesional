package ar.uba.fi.tesis.lib.view.visor.mousehanlders;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.transform.Rotate;

public class MouseHandlerDefault extends MouseHandler{

    public MouseHandlerDefault(Group group, Node scene) {
        super(group, scene);
    }

    @Override
    public void initBehaviour(Group group, Node scene) {      
        scene.setOnMousePressed(null);
        scene.setOnMouseDragged(null);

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
