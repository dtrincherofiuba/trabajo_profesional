package ar.uba.fi.tesis.lib.view.charts;


import java.util.Set;

import ar.uba.fi.tesis.lib.utils.GraphsUtils;
import ar.uba.fi.tesis.lib.view.View;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.Axis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.chart.XYChart.Data;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.chart.NumberAxis;

public class LineChartView extends View {

    @FXML
	private LineChartWithMarkers lineChart;

	@FXML
	private Label chartTitle;

	@FXML
	private Label chartValue;

	private XYChart.Data<Number,Number> marker;
	public DoubleProperty mouseX,mouseY;
	
	public LineChartView(String title, XYChart.Series serie, Color color) {
		super();
		chartTitle.setText(title);
		mouseX = new SimpleDoubleProperty(600);
		mouseY = new SimpleDoubleProperty(500);

        lineChart.getData().add(serie);
		lineChart.setMaxHeight(200);
		lineChart.setCreateSymbols(false);
		lineChart.setLegendVisible(false);
		//lineChart.setCurrentValue(700);

		mouseX.addListener(new ChangeListener<Number>() {

			@Override
			public void changed(ObservableValue<? extends Number> observable, Number oldValue, Number newValue) {
				//System.out.println(serie.getData().get(newValue.intValue()));

				marker.setXValue(((XYChart.Data<Number, Number>)serie.getData().get(newValue.intValue())).getXValue());
				chartValue.setText(
					String.format(
						"(%.2f, %.2f)",
						((XYChart.Data<Number, Number>)serie.getData().get(newValue.intValue())).getXValue().doubleValue(),
						((XYChart.Data<Number, Number>)serie.getData().get(newValue.intValue())).getYValue().doubleValue())
					);
			}
			
		});
		
        marker = new Data<>(610, 500);
		//marker.XValueProperty().bind(mouseX);
		//marker.YValueProperty().bind(mouseY);

        lineChart.addVerticalValueMarker(marker);

		//lineChart.getXAxis().setTickLabelsVisible(false);
		//lineChart.getYAxis().setTickLabelsVisible(false);
		((NumberAxis)lineChart.getXAxis()).setForceZeroInRange(false);
		((NumberAxis)lineChart.getYAxis()).setForceZeroInRange(false);

		if(color != null) {
			String lineColor  = "-fx-stroke:" + GraphsUtils.colorToHexString(color) + ";";
			String valueColor  = "-fx-text-fill:" + GraphsUtils.colorToHexString(color) + ";";
			
			Set<Node> lineNode = lineChart.lookupAll(".series0");
			for (final Node line : lineNode) {
				line.setStyle(lineColor);             
			}

			chartValue.setStyle(valueColor);
		}

		final Axis<Number> xAxis = lineChart.getXAxis();
		final Axis<Number> yAxis = lineChart.getYAxis();

		final Node chartBackground = lineChart.lookup(".chart-plot-background");
		for (Node n: chartBackground.getParent().getChildrenUnmodifiable()) {
		  if (n != chartBackground && n != xAxis && n != yAxis) {
			n.setMouseTransparent(true);
		  }
		}
		
		chartBackground.setOnMouseMoved(new EventHandler<MouseEvent>() {
		  @Override public void handle(MouseEvent mouseEvent) {



			chartValue.setText(
			  String.format(
				"(%.2f, %.2f)",
				xAxis.getValueForDisplay(mouseEvent.getX()),
				yAxis.getValueForDisplay(mouseEvent.getY())
			  )
			);
			//lineChart.setCurrentValue(mouseEvent.getX());
		  }
		});
	}

	

}