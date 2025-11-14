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
import javafx.geometry.Point3D;

public class PersonData {
	/*
    public static List<Point3D> buildRightHip(String projectPath) {
        return loadMarkersFile(Config.HIP_RIGHT);
    }

    public static List<Point3D> buildRightKnee(String projectPath) {
        return loadMarkersFile(Config.KNEE_RIGHT);
    }

    public static List<Point3D> buildRightAnkle(String projectPath) {
        return loadMarkersFile(Config.ANKLE_RIGHT);
    }

    public static List<Point3D> buildRightHeel(String projectPath) {
        return loadMarkersFile(Config.HEEL_RIGHT);
    }

    public static List<Point3D> buildRightInStep(String projectPath) {
        return loadMarkersFile(Config.INSTEP_RIGHT);
    }

    public static List<Point3D> buildLeftHip(String projectPath) {
        return loadMarkersFile(Config.HIP_LEFT);
    }
    
    public static List<Point3D> buildLeftKnee(String projectPath) {
        return loadMarkersFile(Config.KNEE_LEFT);
    }

    public static List<Point3D> buildLeftAnkle() {
        return loadMarkersFile(Config.ANKLE_LEFT);
    }

    public static List<Point3D> buildLeftHeel() {
        return loadMarkersFile(Config.HEEL_LEFT);
    }

    public static List<Point3D> buildLeftInStep() {
        return loadMarkersFile(Config.INSTEP_LEFT);
    }*/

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
}

