package ar.uba.fi.tesis.lib.view.charts;

import javax.swing.plaf.basic.BasicTreeUI.TreeCancelEditingAction;

import javafx.beans.binding.DoubleBinding;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.ValueAxis;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

public class CustomLineChart extends LineChart<Number, Number> {
    private final DoubleProperty currentValue = new SimpleDoubleProperty();
    private final Line verticalLine = new Line();

    public CustomLineChart(ValueAxis<Number> xAxis, ValueAxis<Number> yAxis) {
        super(xAxis, yAxis);
        setupVerticalLine();
    }

    public CustomLineChart() {
        this(new NumberAxis(), new NumberAxis());
    }

    public void setCurrentValue(double value) {
        currentValue.set(value);
    }

    public double getCurrentValue() {
        return currentValue.get();
    }

    private void setupVerticalLine() {
        verticalLine.setStroke(Color.WHITE); // Set the line color to white
        verticalLine.setStrokeWidth(2); // Set the line thickness here
        verticalLine.setVisible(true);

        // Set the initial position of the vertical line
        NumberAxis xAxis = (NumberAxis) getXAxis();
        double chartWidth = getWidth();
    
        // Calculate the x-coordinate of the vertical line
        double x = xAxis.getDisplayPosition(currentValue.get());
        x += xAxis.getLayoutX() + chartWidth / xAxis.getTickUnit() / 2;
    
        // Set the start and end x-coordinates of the vertical line
        verticalLine.setStartX(x);
        verticalLine.setEndX(x);
    
        // Bind the vertical line's y-coordinates to the y-axis bounds
        NumberAxis yAxis = (NumberAxis) getYAxis();
        verticalLine.startYProperty().bind(yAxis.lowerBoundProperty());
        verticalLine.endYProperty().bind(yAxis.upperBoundProperty());

        /*NumberAxis yAxis = (NumberAxis) getYAxis();
        verticalLine.startYProperty().bind(yAxis.lowerBoundProperty());
        verticalLine.endYProperty().bind(yAxis.upperBoundProperty());

        NumberAxis xAxis = (NumberAxis) getXAxis();
        double axisWidth = xAxis.getWidth();
        double centerX = xAxis.getLayoutX() + axisWidth / 2;

        // Bind the x-position of the vertical line to the current value
        DoubleBinding xBinding = new DoubleBinding() {
            {
                super.bind(currentValue, getXAxis().widthProperty());
            }

            @Override
            protected double computeValue() {
                System.out.println("actulizar X");
                NumberAxis xAxis = (NumberAxis) getXAxis();
                double axisWidth = xAxis.getWidth();
                double axisHeight = xAxis.getHeight();
                double lowerBound = xAxis.getLowerBound();
                double upperBound = xAxis.getUpperBound();
                double x = (currentValue.get() - lowerBound) / (upperBound - lowerBound) * axisWidth;
                x += xAxis.getLayoutX() + axisWidth / xAxis.getTickUnit() / 2;
                return x;
            }
        };

        verticalLine.startXProperty().bind(xBinding);
        verticalLine.endXProperty().bind(xBinding);*/

        //getPlotChildren().add(verticalLine);
       AnchorPane parent = (AnchorPane) getParent();
       if(parent != null)
            parent.getChildren().add(verticalLine);
        //verticalLine.toFront(); 
        //getParent().
    }

}