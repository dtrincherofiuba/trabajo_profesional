package ar.uba.fi.tesis.lib.model.pipelinefilters;

import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;
import org.opencv.imgproc.Moments;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;

public class Tracking extends PipelineFilter {

	private Moments moments;
	private Integer lastX = -1;
	private Integer lastY = -1;
	private Mat trackLines;

	public Tracking(String name) {
		super(name);
	}
	
	public Tracking() {
		super("Tracking");
	}

	@Override
	protected void doApplyFilter(ImageWrapper image) {
		
		//CircleDetector cd = new CircleDetector();
		//cd.applyFilter(image);
		
		Mat element = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, new Size(5,5));
		Imgproc.erode(image.getImage(), image.getImage(), element);
		Imgproc.dilate(image.getImage(), image.getImage(), element); 
		
		
		moments = Imgproc.moments(image.getImage());
	}

	@Override
	public ImageWrapper drawResults(ImageWrapper image) {
		if(trackLines == null)
			trackLines = new Mat(image.getImage().size(), CvType.CV_8UC3);
		
		double dM01 = moments.get_m01();
		double dM10 = moments.get_m10();
		double dArea = moments.get_m00();

		if (dArea > 10000) {
			// calculate the position of the ball
			int posX = Double.valueOf(dM10 / dArea).intValue();
			int posY = Double.valueOf(dM01 / dArea).intValue();

			if (lastX >= 0 && lastY >= 0 && posX >= 0 && posY >= 0) {
				// Draw a red line from the previous point to the current point
				Imgproc.line(trackLines, new Point(posX, posY), new Point(lastX, lastY),
						new Scalar(0, 0, 255), 2);
			}

			lastX = posX;
			lastY = posY;

			Core.add(image.getImage(), trackLines, image.getImage());
		}

		return image;
	}
}
