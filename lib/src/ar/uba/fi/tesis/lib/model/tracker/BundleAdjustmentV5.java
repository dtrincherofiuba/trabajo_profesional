package ar.uba.fi.tesis.lib.model.tracker;

import org.opencv.core.Mat;
import org.opencv.core.Point;

import java.io.*;
import java.util.*;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * This class demonstrates how to send bundle-adjustment data
 * (camera matrices, 2D points, initial 3D points) to a Python script,
 * run SciPy's least_squares, and retrieve the optimized 3D.
 */
public class BundleAdjustmentV5 {

    private final Mat cameraMatrix1, cameraMatrix2, P1, P2;
    private final List<Point> points2DLeft, points2DRight;
    private final Mat points3D;  // Nx3 initial 3D guesses

    /**
     * Constructor that stores all parameters needed for bundle adjustment.
     * @param cameraMatrix1 3x3 intrinsics of the first camera (OpenCV Mat)
     * @param cameraMatrix2 3x3 intrinsics of the second camera (OpenCV Mat)
     * @param P1 3x4 projection matrix (R|t or Identity) for first camera
     * @param P2 3x4 projection matrix (R|t) for second camera
     * @param points2DLeft list of 2D observations in left camera
     * @param points2DRight list of 2D observations in right camera
     * @param points3D Nx3 Mat with initial 3D guesses for each point
     */
    public BundleAdjustmentV5(
            Mat cameraMatrix1,
            Mat cameraMatrix2,
            Mat P1,
            Mat P2,
            List<Point> points2DLeft,
            List<Point> points2DRight,
            Mat points3D
    ) {
        this.cameraMatrix1 = cameraMatrix1;
        this.cameraMatrix2 = cameraMatrix2;
        this.P1 = P1;
        this.P2 = P2;
        this.points2DLeft = points2DLeft;
        this.points2DRight = points2DRight;
        this.points3D = points3D;
    }

    /**
     * Runs the Python-based bundle adjustment and updates the 'points3D' Mat.
     * @return The same 'points3D' Mat, now containing the optimized 3D point coordinates.
     */
    public Mat runAdjustment() throws IOException, InterruptedException {

        // 1) Convert everything into standard Java arrays for JSON serialization
        double[][] cam1Arr = matToArray(cameraMatrix1);  // shape (3,3)
        double[][] cam2Arr = matToArray(cameraMatrix2);  // shape (3,3)
        double[][] p1Arr   = matToArray(P1);             // shape (3,4)
        double[][] p2Arr   = matToArray(P2);             // shape (3,4)

        double[] initialParams = matToFlattenedArray(points3D); // shape (3*nPoints)
        double[][] leftPoints  = pointsListTo2DArray(points2DLeft);  // shape (nPoints, 2)
        double[][] rightPoints = pointsListTo2DArray(points2DRight); // shape (nPoints, 2)

        // 2) Build a JSON map with the same keys your Python script expects
        Map<String, Object> data = new HashMap<>();
        data.put("initialParams",    initialParams);
        data.put("points2DLeft",     leftPoints);
        data.put("points2DRight",    rightPoints);
        data.put("P1",              p1Arr);
        data.put("P2",              p2Arr);
        data.put("cameraMatrix1",   cam1Arr);
        data.put("cameraMatrix2",   cam2Arr);

        // Convert map to JSON
        Gson gson = new GsonBuilder().create();
        String jsonInput = gson.toJson(data);

        // 3) Launch Python (bundle_adjust.py). Make sure the script is in your working directory or specify full path
        ProcessBuilder pb = new ProcessBuilder("/usr/bin/python3", "bundle_adjust.py");
        Process process = pb.start();

        // 4) Send the JSON input to Python's stdin
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(process.getOutputStream()))) {
            writer.write(jsonInput);
        }

        // 5) Read the script's stdout (the JSON output) into a String
        StringBuilder outputBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                outputBuilder.append(line).append("\n");
            }
        }

        // 6) Wait for the process to finish and check exit code
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            // If there's an error, read and print Python's stderr
            try (BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream()))) {
                String errLine;
                while ((errLine = errorReader.readLine()) != null) {
                    System.err.println("PYTHON ERR> " + errLine);
                }
            }
            System.err.println("Python script exited with code " + exitCode);
            // You might choose to throw an exception here
            return points3D;
        }

        // 7) Parse the JSON output from Python
        String jsonOutput = outputBuilder.toString();
        @SuppressWarnings("unchecked")
        Map<String, Object> resultData = gson.fromJson(jsonOutput, Map.class);

        // "optimizedParams" => flattened 3D coords, "rms" => double
        @SuppressWarnings("unchecked")
        List<Double> optimizedList = (List<Double>) resultData.get("optimizedParams");
        Double rms = (Double) resultData.get("rms");

        System.out.println("Python Bundle Adjustment RMS Error = " + rms);

        // 8) Copy the optimized values back into 'points3D' (replacing initial guess)
        double[] optParams = new double[optimizedList.size()];
        for (int i = 0; i < optParams.length; i++) {
            optParams[i] = optimizedList.get(i);
        }
        setMatFromFlattenedArray(points3D, optParams);

        // Return the updated Mat
        return points3D;
    }

    /**
     * Converts an OpenCV Mat (rows x cols) into a 2D double[][] array.
     * @param m Input Mat
     * @return 2D array [rows][cols]
     */
    private double[][] matToArray(Mat m) {
        int rows = m.rows();
        int cols = m.cols();
        double[][] arr = new double[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                arr[r][c] = m.get(r, c)[0]; 
            }
        }
        return arr;
    }

    /**
     * Flattens an Nx3 or NxM Mat into a 1D double[].
     * E.g., if Nx3, you get [X0, Y0, Z0, X1, Y1, Z1, ...].
     * @param m Mat of size (N x M)
     * @return flattened double[] of length N*M
     */
    private double[] matToFlattenedArray(Mat m) {
        int rows = m.rows();
        int cols = m.cols();
        double[] arr = new double[rows * cols];
        int index = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                arr[index++] = m.get(r, c)[0];
            }
        }
        return arr;
    }

    /**
     * Converts a List<Point> (OpenCV) to a double[][] of shape (nPoints, 2).
     */
    private double[][] pointsListTo2DArray(List<Point> points) {
        double[][] arr = new double[points.size()][2];
        for (int i = 0; i < points.size(); i++) {
            arr[i][0] = points.get(i).x;
            arr[i][1] = points.get(i).y;
        }
        return arr;
    }

    /**
     * Writes the flattened 3D array back into an existing Mat (rows x cols).
     * If the Mat is Nx3, data must be length 3*N.
     */
    private void setMatFromFlattenedArray(Mat m, double[] data) {
        int rows = m.rows();
        int cols = m.cols();
        int index = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                m.put(r, c, data[index++]);
            }
        }
    }
}
