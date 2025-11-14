#!/usr/bin/env python3
import sys
import json
import numpy as np
from scipy.optimize import least_squares

def bundle_adjustment(params, points_2d_left, points_2d_right, P1, P2, K1, K2):
    """
    params: shape (3*n_points,) => Flattened [X0, Y0, Z0, X1, Y1, Z1, ...]
    points_2d_left, points_2d_right: shape (n_points, 2) each
    P1, P2: 3x4
    K1, K2: 3x3
    Returns the residual vector (observed - predicted).
    """
    n_points = len(points_2d_left)
    points_3d = params.reshape((n_points, 3))

    residuals = []
    # Evaluate error for two cameras
    for (points_2d, P, K) in [
        (points_2d_left, P1, K1),
        (points_2d_right, P2, K2),
    ]:
        for i in range(n_points):
            X, Y, Z = points_3d[i]
            x_obs, y_obs = points_2d[i]

            # Project
            point_h = np.array([X, Y, Z, 1.0])
            # camera coords
            cam_coords = P @ point_h  # shape (3,)
            pix_coords = K @ cam_coords  # shape (3,)
            u = pix_coords[0] / pix_coords[2]
            v = pix_coords[1] / pix_coords[2]

            residuals.append(x_obs - u)
            residuals.append(y_obs - v)

    return np.array(residuals)

def smooth_3d_points_moving_average(points_3d, window_size=5):
    """
    Apply a simple moving-average filter across the time dimension.
    
    points_3d: Nx3 array of 3D points (each row is [x, y, z])
    window_size: how many frames to average over (must be <= n_points)
    
    Returns an Nx3 array of smoothed 3D points.
    """
    n_points = len(points_3d)
    # To handle edges smoothly, we'll pad the array
    half_w = window_size // 2
    
    # Pad at start and end with the edge values so the smoothing window
    # doesn't cause a shorter output
    padded = np.pad(points_3d, ((half_w, half_w), (0, 0)), mode='edge')
    
    smoothed = []
    for i in range(n_points):
        start = i
        end = i + window_size
        segment = padded[start:end]
        smoothed_point = np.mean(segment, axis=0)
        smoothed.append(smoothed_point)
        
    return np.array(smoothed)


def main():
    data = json.load(sys.stdin)

    # Extract inputs
    initial_params = np.array(data["initialParams"], dtype=float)
    points_2d_left = np.array(data["points2DLeft"], dtype=float)
    points_2d_right = np.array(data["points2DRight"], dtype=float)
    P1 = np.array(data["P1"], dtype=float)
    P2 = np.array(data["P2"], dtype=float)
    K1 = np.array(data["cameraMatrix1"], dtype=float)
    K2 = np.array(data["cameraMatrix2"], dtype=float)

    # Define function for least_squares
    def fun(p):
        return bundle_adjustment(p, points_2d_left, points_2d_right, P1, P2, K1, K2)

    # Run optimization
    result = least_squares(fun, initial_params, method='lm')
    residuals = result.fun
    rms = float(np.sqrt(np.mean(residuals**2)))

     # 2) Convert the optimized 1D array into Nx3
    n_points = len(points_2d_left)  # or len(points_2d_right)
    optimized_3d = result.x.reshape((n_points, 3))

    # 3) Smooth the optimized 3D points (moving-average)
    smoothed_3d = smooth_3d_points_moving_average(optimized_3d, window_size=5)

    # 4) Flatten back to 1D for output
    smoothed_params = smoothed_3d.flatten()


    # Prepare output
    output = {
        "optimizedParams": smoothed_params.tolist(),  # shape (3*n_points,)
        "rms": rms
    }
    print(json.dumps(output))


if __name__ == "__main__":
    main()
