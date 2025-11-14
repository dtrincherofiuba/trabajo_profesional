package ar.uba.fi.tesis.lib.model.tracker;

import org.apache.commons.math3.analysis.MultivariateVectorFunction;
import org.apache.commons.math3.analysis.differentiation.FiniteDifferencesDifferentiator;
import org.apache.commons.math3.fitting.leastsquares.*;
import org.apache.commons.math3.linear.*;
import org.apache.commons.math3.util.Pair;
import org.opencv.core.*;

import java.util.List;

public class BundleAdjustmentV4 {

    static class ReprojectionError implements MultivariateVectorFunction {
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
            double[] residuals = new double[2 * nPoints * 2];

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
                }
            }
            return residuals;
        }
    }

    public static Mat optimizePoints(Mat points3D, List<Point> points2DLeft, List<Point> points2DRight,
                                     Mat P1, Mat P2, Mat cameraMatrix1, Mat cameraMatrix2) {
        int nPoints = points3D.rows();
        double[] initialGuess = new double[nPoints * 3];
        points3D.get(0, 0, initialGuess);

        for (int i = 0; i < initialGuess.length; i++) {
            initialGuess[i] /= 1000.0;  // Escala a un rango más pequeño
        }

        ReprojectionError residualFunction = new ReprojectionError(cameraMatrix1, cameraMatrix2, P1, P2, points2DLeft, points2DRight, nPoints);

        System.out.println("Jacobian Matrix:");

        // Compute Jacobian using finite differences
        MultivariateJacobianFunction model = point -> {
            double[] residuals = residualFunction.value(point.toArray());
            RealMatrix jacobian = computeJacobian(residualFunction, point.toArray(), 1e-3);
            for (int row = 0; row < jacobian.getRowDimension(); row++) {
                for (int col = 0; col < jacobian.getColumnDimension(); col++) {
                    System.out.printf("%.6f ", jacobian.getEntry(row, col));
                }
                System.out.println();
            }
            
            return new Pair<>(new ArrayRealVector(residuals), jacobian);
        };

        LeastSquaresProblem problem = new LeastSquaresBuilder()
                .start(initialGuess)
                .model(model)
                .target(new double[residualFunction.value(initialGuess).length])
                .lazyEvaluation(false)
                .maxEvaluations(200)
                .maxIterations(50)
                .build();

        LeastSquaresOptimizer optimizer = new LevenbergMarquardtOptimizer()
        .withInitialStepBoundFactor(1e-2) // Smaller step bound
        .withCostRelativeTolerance(1e-8)  // Better precision
        .withOrthoTolerance(1e-8);// Ensure small changes still count

        System.out.println("Starting optimization...");
        LeastSquaresOptimizer.Optimum optimum = optimizer.optimize(problem);

        System.out.println("Iterations: " + optimum.getIterations());
        System.out.println("Evaluations: " + optimum.getEvaluations());
        System.out.println("RMS: " + optimum.getRMS());

        Mat optimizedPoints = new Mat(nPoints, 3, CvType.CV_64F);
        optimizedPoints.put(0, 0, optimum.getPoint().toArray());

        // Scale back each value
        for (int i = 0; i < nPoints; i++) {
            double[] point = new double[3];
            optimizedPoints.get(i, 0, point); // Retrieve the 3D point
            point[0] *= 1000.0; // Scale back X
            point[1] *= 1000.0; // Scale back Y
            point[2] *= 1000.0; // Scale back Z
            optimizedPoints.put(i, 0, point); // Store the scaled point back
        }
        return optimizedPoints;
    }

    private static RealMatrix computeJacobian(MultivariateVectorFunction function, double[] params, double epsilon) {
        int numParams = params.length;
        int numResiduals = function.value(params).length;
        RealMatrix jacobian = new Array2DRowRealMatrix(numResiduals, numParams);
    
        double[] baselineResiduals = function.value(params);
        System.out.println("Jacobian Matrix:");

        for (int i = 0; i < numParams; i++) {
            double[] perturbedParams = params.clone();
            double delta = Math.max(epsilon, 1e-8 * Math.abs(perturbedParams[i]));
            perturbedParams[i] += delta;
            double[] perturbedResiduals = function.value(perturbedParams);
    
            for (int j = 0; j < numResiduals; j++) {
                double derivative = (perturbedResiduals[j] - baselineResiduals[j]) / delta;
                jacobian.setEntry(j, i, derivative);
            }
        }
        return jacobian;
    }
}
