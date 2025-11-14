package ar.uba.fi.tesis.lib.utils;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.imgcodecs.Imgcodecs;

import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Point3D;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

public class GraphsUtils {
    
    public static String colorToHexString(Color value) {
        return "#" + (format(value.getRed()) + format(value.getGreen()) + format(value.getBlue()) + format(value.getOpacity()))
                .toUpperCase();
    }

    private static String format(double val) {
        String in = Integer.toHexString((int) Math.round(val * 255));
        return in.length() == 1 ? "0" + in : in;
    }

    public static org.fxyz3d.geometry.Point3D convertPoint(Point3D point) {
        return new org.fxyz3d.geometry.Point3D(point.getX(),point.getY(),point.getZ());
    }

    public static void saveImage(Image image, String directoryPath, String fileName) {
        // Convert javafx.scene.image.Image to BufferedImage
        BufferedImage bufferedImage = SwingFXUtils.fromFXImage(image, null);

        // Create the directory if it doesn't exist
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Create the file
        File outputFile = new File(directoryPath + fileName);

        // Write the BufferedImage to the file
        try {
            ImageIO.write(bufferedImage, "png", outputFile);
            System.out.println("Image saved successfully: " + outputFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to save the image: " + e.getMessage());
        }
    }

    public static void saveMatAsPng(Mat mat, String directoryPath, String fileName) {
        MatOfByte buf = new MatOfByte();
		Imgcodecs.imencode(".png", mat, buf);
		Image image =  new Image(new ByteArrayInputStream(buf.toArray()));
        
        GraphsUtils.saveImage(image, directoryPath, fileName);
    }
}
