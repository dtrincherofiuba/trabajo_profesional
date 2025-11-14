package ar.uba.fi.tesis.lib.model.tracker;

import java.util.Arrays;
import java.util.List;

import org.apache.commons.math3.fitting.leastsquares.*;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.ArrayRealVector;
import org.apache.commons.math3.linear.DiagonalMatrix;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.linear.RealVector;
import org.apache.commons.math3.util.Pair;
import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Point;

public class BundleAdjustmentV2 {

    static class ReprojectionError implements MultivariateJacobianFunction {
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
        public Pair<RealVector, RealMatrix> value(RealVector point) {
            double[] params = point.toArray();
            double[] residuals = new double[2 * nPoints * 2];
            RealMatrix jacobian = new Array2DRowRealMatrix(residuals.length, params.length);

            for (int cam = 0; cam < 2; cam++) {
                Mat P = (cam == 0) ? P1 : P2;
                Mat cameraMatrix = (cam == 0) ? cameraMatrix1 : cameraMatrix2;
                List<Point> points2D = (cam == 0) ? points2DLeft : points2DRight;

                for (int i = 0; i < nPoints; i++) {
                    int idx = 2 * (cam * nPoints + i);
                    double X = params[3 * i];
                    double Y = params[3 * i + 1];
                    double Z = params[3 * i + 2];

                    Mat point3D = new Mat(4, 1, CvType.CV_64F);
                    point3D.put(0, 0, X, Y, Z, 1);
                    Mat projected = new Mat();
                    Core.gemm(P, point3D, 1, new Mat(), 0, projected);
                    Core.gemm(cameraMatrix, projected, 1, new Mat(), 0, projected);


                    double px = projected.get(0, 0)[0];
                    double py = projected.get(1, 0)[0];
                    double pz = projected.get(2, 0)[0];

                    double u = px/ pz;
                    double v = py / pz;

                    Point observed = points2D.get(i);
                    residuals[idx] = (observed.x - u);
                    residuals[idx + 1] = (observed.y - v);

                    // Compute derivatives (Jacobian entries)
                    double du_dX = (P.get(0, 0)[0] * pz - px * P.get(2, 0)[0]) / (pz * pz);
                    double du_dY = (P.get(0, 1)[0] * pz - px * P.get(2, 1)[0]) / (pz * pz);
                    double du_dZ = (P.get(0, 2)[0] * pz - px * P.get(2, 2)[0]) / (pz * pz);

                    double dv_dX = (P.get(1, 0)[0] * pz - py * P.get(2, 0)[0]) / (pz * pz);
                    double dv_dY = (P.get(1, 1)[0] * pz - py * P.get(2, 1)[0]) / (pz * pz);
                    double dv_dZ = (P.get(1, 2)[0] * pz - py * P.get(2, 2)[0]) / (pz * pz);

                    // Store Jacobian entries
                    jacobian.setEntry(idx, 3 * i, du_dX);
                    jacobian.setEntry(idx, 3 * i + 1, du_dY);
                    jacobian.setEntry(idx, 3 * i + 2, du_dZ);
                    jacobian.setEntry(idx + 1, 3 * i, dv_dX);
                    jacobian.setEntry(idx + 1, 3 * i + 1, dv_dY);
                    jacobian.setEntry(idx + 1, 3 * i + 2, dv_dZ);
                }
            }

            return new Pair<>(new ArrayRealVector(residuals), jacobian);
        }
    }

    public static Mat optimizePoints(Mat points3D, List<Point> points2DLeft, List<Point> points2DRight,
                                     Mat P1, Mat P2, Mat cameraMatrix1, Mat cameraMatrix2) {
        int nPoints = points3D.rows();
        double[] initialGuess = new double[nPoints * 3];
        points3D.get(0, 0, initialGuess);

        double[] weights = new double[2 * nPoints * 2];
        Arrays.fill(weights, 1.0);

        for (int i = 0; i < initialGuess.length; i++) {
            initialGuess[i] /= 100.0;  // Escala a un rango más pequeño
        }

        MultivariateJacobianFunction model = new ReprojectionError(cameraMatrix1, cameraMatrix2, P1, P2, points2DLeft, points2DRight, nPoints);

        LeastSquaresOptimizer optimizer = new LevenbergMarquardtOptimizer()
        .withCostRelativeTolerance(1e-8)  // Higher precision
        .withInitialStepBoundFactor(1e-3) // Smaller steps to avoid jumps
        .withParameterRelativeTolerance(1e-8) // Ensure small changes still count
        .withOrthoTolerance(1e-8);
        LeastSquaresProblem problem = new LeastSquaresBuilder()
                .start(initialGuess)
                .model(model)
                .target(new double[2 * nPoints * 2])
                .weight(new DiagonalMatrix(weights))
                .lazyEvaluation(false)
                .maxEvaluations(5000)
                .maxIterations(1000)
                .build();

        System.out.println("Starting optimization...");
        LeastSquaresOptimizer.Optimum optimum = optimizer.optimize(problem);
        System.out.println("Optimization complete.");
        System.out.println("Iterations: " + optimum.getIterations());
        System.out.println("Evaluations: " + optimum.getEvaluations());
        System.out.println("RMS: " + optimum.getRMS());

        Mat optimizedPoints = new Mat(nPoints, 3, CvType.CV_64F);
        optimizedPoints.put(0, 0, optimum.getPoint().toArray());
        // Scale back each value
        for (int i = 0; i < nPoints; i++) {
            double[] point = new double[3];
            optimizedPoints.get(i, 0, point); // Retrieve the 3D point
            point[0] *= 100.0; // Scale back X
            point[1] *= 100.0; // Scale back Y
            point[2] *= 100.0; // Scale back Z
            optimizedPoints.put(i, 0, point); // Store the scaled point back
        }

        return optimizedPoints;
    }
}

