package ar.uba.fi.dtrinchero.tesis.model.domain;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.opencv.core.Point;

import ar.uba.fi.dtrinchero.tesis.model.Config;
import javafx.geometry.Point2D;
import javafx.geometry.Point3D;
import javafx.scene.chart.XYChart;

public class ProjectData {

	
    public static List<Point3D> buildRightHip(String m3dFilePath) {
        return loadMarkersFile(m3dFilePath + Config.HIP_RIGHT);
    }

    public static List<Point3D> buildRightKnee(String m3dFilePath) {
        return loadMarkersFile(m3dFilePath + Config.KNEE_RIGHT);
    }

    public static List<Point3D> buildRightAnkle(String m3dFilePath) {
        return loadMarkersFile(m3dFilePath + Config.ANKLE_RIGHT);
    }

    public static List<Point3D> buildRightHeel(String m3dFilePath) {
        return loadMarkersFile(m3dFilePath + Config.HEEL_RIGHT);
    }

    public static List<Point3D> buildRightInStep(String m3dFilePath) {
        return loadMarkersFile(m3dFilePath + Config.INSTEP_RIGHT);
    }

    public static List<Point3D> buildLeftHip(String m3dFilePath) {
        return loadMarkersFile(m3dFilePath + Config.HIP_LEFT);
    }
    
    public static List<Point3D> buildLeftKnee(String m3dFilePath) {
        return loadMarkersFile(m3dFilePath + Config.KNEE_LEFT);
    }

    public static List<Point3D> buildLeftAnkle(String m3dFilePath) {
        return loadMarkersFile(m3dFilePath + Config.ANKLE_LEFT);
    }

    public static List<Point3D> buildLeftHeel(String m3dFilePath) {
        return loadMarkersFile(m3dFilePath + Config.HEEL_LEFT);
    }

    public static List<Point3D> buildLeftInStep(String m3dFilePath) {
        return loadMarkersFile(m3dFilePath + Config.INSTEP_LEFT);
    }

    public static XYChart.Series<Double,Double> buildLeftHipAngle(String anglePath) {
        return loadAnglesFile(anglePath + Config.HIP_ANGLE_LEFT);
    }

    public static XYChart.Series<Double,Double> buildRightHipAngle(String anglePath) {
        return loadAnglesFile(anglePath + Config.HIP_ANGLE_RIGHT);
    }
    
    public static XYChart.Series<Double,Double> buildRightHipAngle3d(String anglePath) {
        return loadAnglesFile(anglePath + Config.HIP_ANGLE_RIGHT_3D);
    }

    public static XYChart.Series<Double,Double> buildLeftKneeAngle(String anglePath) {
        return loadAnglesFile(anglePath + Config.KNEE_ANGLE_LEFT);
    }

    public static XYChart.Series<Double,Double> buildLeftKneeAngle3d(String anglePath) {
        return loadAnglesFile(anglePath + Config.KNEE_ANGLE_LEFT_3D);
    }
    
    public static XYChart.Series<Double,Double> buildRightKneeAngle(String anglePath) {
        return loadAnglesFile(anglePath + Config.KNEE_ANGLE_RIGHT);
    }

    public static XYChart.Series<Double,Double> buildRightKneeAngle3d(String anglePath) {
        return loadAnglesFile(anglePath + Config.KNEE_ANGLE_RIGHT_3D);
    }

    public static XYChart.Series<Double,Double> buildLeftAnkleAngle(String anglePath) {
        return loadAnglesFile(anglePath + Config.ANKLE_ANGLE_LEFT);
    }

    public static XYChart.Series<Double,Double> buildLeftAnkleAngle3d(String anglePath) {
        return loadAnglesFile(anglePath + Config.ANKLE_ANGLE_LEFT_3D);
    }
    
    public static XYChart.Series<Double,Double> buildRightAnkleAngle(String anglePath) {
        return loadAnglesFile(anglePath + Config.ANKLE_ANGLE_RIGHT);
    }

    public static XYChart.Series<Double,Double> buildRightAnkleAngle3d(String anglePath) {
        return loadAnglesFile(anglePath + Config.ANKLE_ANGLE_RIGHT_3D);
    }
    
    public static XYChart.Series<Double,Double> buildAbductionHipAngle(String anglePath) {
        return loadAnglesFile(anglePath + Config.ABDUCTION_HIP_ANGLE);
    }

    private static List<Point3D> loadMarkersFile(String filename) {
		List<Point3D> records = new ArrayList<>();
		try (BufferedReader br = new BufferedReader(new FileReader(new File(filename)))) {
		    String line;
		    while ((line = br.readLine()) != null) {
		        String[] values = line.split(",");
		        Point3D p = new Point3D(Double.parseDouble(values[0]), Double.parseDouble(values[1]), Double.parseDouble(values[2]) );
		        records.add(p);
		    }
		} catch (FileNotFoundException e) {
			// Error interno, volver a procesar.
		} catch (IOException e) {
			// TODO Error interno, volver a procesar.
			e.printStackTrace();
			
		}

		return records;
	}

    private static XYChart.Series<Double,Double> loadAnglesFile(String filename) {
        XYChart.Series<Double,Double> records = new XYChart.Series<Double,Double>();
		try (BufferedReader br = new BufferedReader(new FileReader(new File(filename)))) {
		    String line;
            Double i = 0d;
		    while ((line = br.readLine()) != null) {
		        String[] values = line.split(",");
		        XYChart.Data<Double,Double> p = new XYChart.Data<Double,Double>(i,Double.parseDouble(values[0]));
		        records.getData().add(p);
                i++;
		    }
		} catch (FileNotFoundException e) {
			// Error interno, volver a procesar.
		} catch (IOException e) {
			// TODO Error interno, volver a procesar.
			e.printStackTrace();
			
		}

		return records;
	}
}

