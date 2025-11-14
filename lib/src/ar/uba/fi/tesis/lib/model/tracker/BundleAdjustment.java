package ar.uba.fi.tesis.lib.model.tracker;

import java.util.List;

import org.apache.commons.math3.fitting.leastsquares.*;
import org.apache.commons.math3.linear.*;
import org.apache.commons.math3.util.Pair;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Point;

public class BundleAdjustment {

    public static Mat optimizePoints(Mat points3D, List<Point> points2DLeft, List<Point> points2DRight,
                                     Mat P1, Mat P2, Mat cameraMatrix1, Mat cameraMatrix2) {
        int nPoints = points3D.rows();
        double[] initialGuess = new double[nPoints * 3];
        points3D.get(0, 0, initialGuess);

        double[] computedResiduals = new ReprojectionError(cameraMatrix1, cameraMatrix2, P1, P2, points2DLeft, points2DRight, nPoints).value(initialGuess);


        MultivariateJacobianFunction model = new MultivariateJacobianFunction() {
            @Override
            public Pair<RealVector, RealMatrix> value(RealVector point) {
                double[] residuals = new ReprojectionError(cameraMatrix1, cameraMatrix2, P1, P2, points2DLeft, points2DRight, nPoints).value(point.toArray());
                return new Pair<>(new ArrayRealVector(residuals), new Array2DRowRealMatrix(residuals.length, initialGuess.length));
            }
        };

        LeastSquaresOptimizer optimizer = new LevenbergMarquardtOptimizer()
        .withCostRelativeTolerance(1e-6)
        .withInitialStepBoundFactor(1e2);

        LeastSquaresProblem problem = new LeastSquaresBuilder()
                .start(initialGuess)
                .model(model)
                .target(new double[computedResiduals.length])
                .lazyEvaluation(false)
                .maxEvaluations(Integer.MAX_VALUE)
                .maxIterations(Integer.MAX_VALUE)
                .build();

        System.out.println("Starting optimization...");
        LeastSquaresOptimizer.Optimum optimum = optimizer.optimize(problem);
        System.out.println("Optimization complete.");
        
        System.out.println("Iterations: " + optimum.getIterations());
        System.out.println("Evaluations: " + optimum.getEvaluations());
        System.out.println("RMS: " + optimum.getRMS());
        //System.out.println("Point: " + Arrays.toString(optimum.getPoint().toArray()));
        //System.out.println("Residuals: " + Arrays.toString(optimum.getResiduals().toArray()));
        Mat optimizedPoints = new Mat(nPoints, 3, CvType.CV_64F);
        optimizedPoints.put(0, 0, optimum.getPoint().toArray());
        return optimizedPoints;
    }
}

