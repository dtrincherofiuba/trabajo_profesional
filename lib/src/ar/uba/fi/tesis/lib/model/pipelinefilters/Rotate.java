package ar.uba.fi.tesis.lib.model.pipelinefilters;

import org.opencv.core.Mat;
import org.opencv.core.Point;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;

import ar.uba.fi.tesis.lib.model.ImageWrapper;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;

public class Rotate extends PipelineFilter {

	private Double angle = 0d; 
	
	public Rotate(String name, Double angle) {
		super("name");
		this.angle = angle;
	}
	
	public Rotate(Double angle) {
		super("Rotation");
		this.angle = angle;
	}
	
	@Override
	protected void doApplyFilter(ImageWrapper image) {
		Mat mat = image.getImage();
		Point center;
		int rows = mat.rows();
		int cols = mat.cols();
		int len = cols;
		
		if(rows > cols)
			len = rows;
		
		center = new Point(len/2, len/2);

		Mat r = Imgproc.getRotationMatrix2D(center, angle, 1);
		
		Imgproc.warpAffine(mat, mat, r, new Size(len,len));
		
		image.setImage(mat);
		
	}

}
