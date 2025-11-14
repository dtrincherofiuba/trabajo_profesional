package ar.uba.fi.tesis.lib.model.tracker;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.math3.analysis.MultivariateVectorFunction;
import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Point;

public class ReprojectionError implements MultivariateVectorFunction {
    private final Mat cameraMatrix1, cameraMatrix2, P1, P2;
    private final List<Point> points2DLeft, points2DRight;
    private final int nPoints;

    public ReprojectionError(Mat cameraMatrix1, Mat cameraMatrix2, Mat P1, Mat P2,
                             List<Point> points2DLeft, List<Point> points2DRight, int nPoints) {
        this.cameraMatrix1 = cameraMatrix1;
        this.cameraMatrix2 = cameraMatrix2;
        this.P1 = P1;
        this.P2 = P2;
        this.points2DLeft = points2DLeft;
        this.points2DRight = points2DRight;
        this.nPoints = nPoints;
    }

    @Override
    public double[] value(double[] params) {
        Mat points3D = new Mat(nPoints, 3, CvType.CV_64F);
        points3D.put(0, 0, params);

        List<Double> errors = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            Mat P = (i == 0) ? P1 : P2;
            Mat cameraMatrix = (i == 0) ? cameraMatrix1 : cameraMatrix2;
            List<Point> points2D = (i == 0) ? points2DLeft : points2DRight;

            for (int j = 0; j < nPoints; j++) {
                double[] point3D = new double[3];
                points3D.get(j, 0, point3D);

                Mat pointHomogeneous = new Mat(4, 1, CvType.CV_64F);
                pointHomogeneous.put(0, 0, point3D[0], point3D[1], point3D[2], 1);

                Mat projected = new Mat();
                Core.gemm(P, pointHomogeneous, 1, new Mat(), 0, projected);
                Core.gemm(cameraMatrix, projected, 1, new Mat(), 0, projected);

                double x = projected.get(0, 0)[0] / projected.get(2, 0)[0];
                double y = projected.get(1, 0)[0] / projected.get(2, 0)[0];

                Point observed = points2D.get(j);
                errors.add(100 * (observed.x - x));
                errors.add(100 * (observed.y - y));
            }
        }
        return errors.stream().mapToDouble(Double::doubleValue).toArray();
    }
}