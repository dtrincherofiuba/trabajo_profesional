package ar.uba.fi.tesis.lib.model;

import java.io.ByteArrayInputStream;

import javafx.scene.image.Image;

import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.imgcodecs.Imgcodecs;

/**
 * ImageWrapper es una clase que hace envuelve a un objeto Mat
 * The class Mat represents an n-dimensional dense numerical single-channel or multi-channel array. 
 * It can be used to store real or complex-valued vectors and 
 */

public class ImageWrapper implements Cloneable {
	private Mat image;

	public ImageWrapper() {}
	public ImageWrapper(Mat image) {
		this.image = image; 
	}
	
	
	/** 
	 * Devuelve el objeto Mat
	 * @return Mat
	 */
	public Mat getImage() {
		return image;
	}

	
	/** 
	 * Setea el objeto Mat
	 * @param image
	 */
	public void setImage(Mat image) {
		this.image = image;
	}
	
	
	/** 
	 * Transforma un Mat en una Imagen de JavaFX
	 * @return Image
	 */
	public Image matToImage() {
		MatOfByte buf = new MatOfByte();
		Imgcodecs.imencode(".png", image, buf);
		return new Image(new ByteArrayInputStream(buf.toArray()));
	}
	
	
	/** 
	 * Clona el objeto
	 * @return ImageWrapper
	 */
	public ImageWrapper clone() {
		if(image != null)
			return new ImageWrapper(image.clone());
		else
			return new ImageWrapper();
	}

}
