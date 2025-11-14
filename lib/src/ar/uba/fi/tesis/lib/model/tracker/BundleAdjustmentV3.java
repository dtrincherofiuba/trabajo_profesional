package ar.uba.fi.tesis.lib.model.tracker;

import java.util.List;

import org.apache.commons.math3.fitting.leastsquares.*;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.ArrayRealVector;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.linear.RealVector;
import org.apache.commons.math3.util.Pair;
import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Point;

public class BundleAdjustmentV3 {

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

                    double u = projected.get(0, 0)[0] / projected.get(2, 0)[0];
                    double v = projected.get(1, 0)[0] / projected.get(2, 0)[0];

                    Point observed = points2D.get(i);
                    residuals[idx] = observed.x - u;
                    residuals[idx + 1] = observed.y - v;

                    jacobian.setEntry(idx, 3 * i, -1);
                    jacobian.setEntry(idx, 3 * i + 1, 0);
                    jacobian.setEntry(idx, 3 * i + 2, u / Z);
                    jacobian.setEntry(idx + 1, 3 * i, 0);
                    jacobian.setEntry(idx + 1, 3 * i + 1, -1);
                    jacobian.setEntry(idx + 1, 3 * i + 2, v / Z);
                }
            }

            return new Pair<>(new ArrayRealVector(residuals), null);
        }
    }

    public static Mat optimizePoints(Mat points3D, List<Point> points2DLeft, List<Point> points2DRight,
                                     Mat P1, Mat P2, Mat cameraMatrix1, Mat cameraMatrix2) {
        int nPoints = points3D.rows();
        double[] initialGuess = new double[nPoints * 3];
        points3D.get(0, 0, initialGuess);

        //for (int i = 0; i < initialGuess.length; i++) {
        //    initialGuess[i] /= 1000.0;  // Escala a un rango más pequeño
        //}

        MultivariateJacobianFunction model = new ReprojectionError(cameraMatrix1, cameraMatrix2, P1, P2, points2DLeft, points2DRight, nPoints);

        LeastSquaresOptimizer optimizer = new LevenbergMarquardtOptimizer();
        //.withCostRelativeTolerance(1e-10)  // Tolerancia menor
        //.withParameterRelativeTolerance(1e-8)
        //.withInitialStepBoundFactor(1e1);  // Factor de paso inicial ajustado
        LeastSquaresProblem problem = new LeastSquaresBuilder()
                .start(initialGuess)
                .model(model)
                .target(new double[2 * nPoints * 2])
                .lazyEvaluation(true)
                .maxEvaluations(1000)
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
        return optimizedPoints;
    }
}

