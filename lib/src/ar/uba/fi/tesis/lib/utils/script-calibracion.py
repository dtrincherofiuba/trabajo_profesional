import numpy as np
import cv2
import argparse
import json

class StereoCalibration(object):
    def __init__(self, video_left, video_right, chess_size_x, chess_size_y, max_found, flipped=False):
        # termination criteria
        #self.flipped = flipped
        invertido = flipped
        
        self.path_left = video_left
        self.path_right = video_right
        
        self.criteria = (cv2.TERM_CRITERIA_EPS +
                         cv2.TERM_CRITERIA_MAX_ITER, 130, 0.001)
        self.criteria_cal = (cv2.TERM_CRITERIA_EPS +
                             cv2.TERM_CRITERIA_MAX_ITER, 130, 1e-5)    

        self.chessboard_criteria = (cv2.CALIB_CB_ADAPTIVE_THRESH +
                                    cv2.CALIB_CB_NORMALIZE_IMAGE + 
                                    cv2.CALIB_CB_FAST_CHECK)

        self.chessboard_size = (chess_size_x,chess_size_y)
        # prepare object points, like (0,0,0), (1,0,0), (2,0,0) ....,(6,5,0)
        self.objp = np.zeros((np.prod(self.chessboard_size),3),dtype=np.float32)
        self.objp[:,:2] = np.mgrid[0:self.chessboard_size[0], 0:self.chessboard_size[1]].T.reshape(-1,2)

        # Arrays to store object points and image points from all the images.
        self.objpoints_left = []  # 3d point in real world space
        self.objpoints_right = []  # 3d point in real world space
        self.imgpoints_l = []  # 2d points in image plane.
        self.imgpoints_r = []  # 2d points in image plane.
        self.objpoints_stereo = []  # 3d point in real world space
        self.imgpoints_l_stereo = []  # 2d points for stereo plane.
        self.imgpoints_r_stereo = []  # 2d points for stero plane.

        self.read_videos(invertido) 


    def read_videos(self, invertido=False):
        img_shape = []
		
        vidcap_left = cv2.VideoCapture(self.path_left)
        vidcap_right = cv2.VideoCapture(self.path_right)
        #if invertido:
        #    vidcap_left = cv2.VideoCapture(self.path_right)
        #    vidcap_right = cv2.VideoCapture(self.path_left)
        
        f = open('/Users/daniel/Downloads/TestRecording/test12/01/test12/04/output.txt', 'w')


        success_left,img_l = vidcap_left.read()
        success_right,img_r = vidcap_right.read()
        
        if invertido:
            flip_img = cv2.flip(img_r, 1)
            img_r = flip_img
            flip_img = cv2.flip(img_l, 1)
            img_l = flip_img

        found_left = 0
        found_right = 0
        found_stereo = 0
        count = 0
        while success_left: 
            print("Procesando imagen " + str(count) + "\r", file=f, flush=True)
            print("Cuadros encontrados Left "+ str(found_left) + " Right " + str(found_right) + "\r", file=f, flush=True)

            gray_l = cv2.cvtColor(img_l, cv2.COLOR_BGR2GRAY)
            gray_r = cv2.cvtColor(img_r, cv2.COLOR_BGR2GRAY)
            img_shape = gray_l.shape[::-1]

            # Find the chess board corners
            ret_l, corners_l = cv2.findChessboardCorners(gray_l, self.chessboard_size, self.chessboard_criteria)
            ret_r, corners_r = cv2.findChessboardCorners(gray_r, self.chessboard_size, self.chessboard_criteria)

            if ret_l is True:
                found_left+= 1
                self.objpoints_left.append(self.objp)
                rt = cv2.cornerSubPix(gray_l, corners_l, (11, 11), (-1, -1), self.criteria)
                self.imgpoints_l.append(corners_l)

            if ret_r is True:
                found_right+= 1
                self.objpoints_right.append(self.objp)
                rt = cv2.cornerSubPix(gray_r, corners_r, (11, 11), (-1, -1), self.criteria)
                self.imgpoints_r.append(corners_r)


            if ret_l is True and ret_r is True:
                found_stereo+= 1
                #print(found, end="\r")
                # If found, add object points, image points (after refining them)
                self.objpoints_stereo.append(self.objp)

                rt = cv2.cornerSubPix(gray_l, corners_l, (11, 11), (-1, -1), self.criteria)
                self.imgpoints_l_stereo.append(corners_l)

                rt = cv2.cornerSubPix(gray_r, corners_r, (11, 11), (-1, -1), self.criteria)
                self.imgpoints_r_stereo.append(corners_r)
                
            if max_found <= found_left and max_found <= found_right and found_stereo > 15:
                break;

            success_right,img_r = vidcap_right.read()
            success_left,img_l = vidcap_left.read()
            if invertido:
                flip_img = cv2.flip(img_r, 1)
                img_r = flip_img
                flip_img = cv2.flip(img_l, 1)
                img_l = flip_img
            
        print("Termine de detectar cuadros, empezando calibracion", file=f, flush=True)
        #print("tableros procesados: "+str(found)+"; size objects: "+str(len(self.objpoints)), end="\r")
        rt1, self.M1, self.d1, self.r1, self.t1 = cv2.calibrateCamera(self.objpoints_left, self.imgpoints_l, (img_shape[0],img_shape[1]), None, None)
        rt2, self.M2, self.d2, self.r2, self.t2 = cv2.calibrateCamera(self.objpoints_right, self.imgpoints_r, (img_shape[0],img_shape[1]), None, None)

        self.camera_model = self.stereo_calibrate(img_shape, f)

        f.close()


    def stereo_calibrate(self, dims, printFile):
        flags = 0
        flags |= cv2.CALIB_FIX_INTRINSIC
        flags |= cv2.CALIB_USE_INTRINSIC_GUESS
        flags |= cv2.CALIB_FIX_FOCAL_LENGTH
        flags |= cv2.CALIB_ZERO_TANGENT_DIST

        print("Empezando calibracion Stereo", file=printFile, flush=True)


        stereocalib_criteria = (cv2.TERM_CRITERIA_MAX_ITER +
                                cv2.TERM_CRITERIA_EPS, 100, 1e-5)

        ret, M1, d1, M2, d2, R, T, E, F = cv2.stereoCalibrate(
            self.objpoints_stereo, self.imgpoints_l_stereo,
            self.imgpoints_r_stereo, self.M1, self.d1, self.M2,
            self.d2, dims,
            criteria=stereocalib_criteria, flags=flags)

        R1 = np.zeros(shape=(3,3))
        R2 = np.zeros(shape=(3,3))
        P1 = np.zeros(shape=(3,3))
        P2 = np.zeros(shape=(3,3))

        print("Empezando Rectify Stereo", file=printFile, flush=True)

        R1, R2, P1, P2, Q, validPixROI1, validPixROI2 = cv2.stereoRectify(M1,d1, M2,d2, dims, R, T, R1, R2, P1, P2, 
							Q=None, alpha=-1, newImageSize=dims)

        camera_model = dict([ ('M1', M1.tolist()), ('M2', M2.tolist()), 
			    ('dist1', d1.tolist() ), ('dist2', d2.tolist()), 
			('R', R.tolist()), ('T', T.tolist()),
                            ('E', E.tolist()), ('F', F.tolist()), 
        		('R1', R1.tolist()), ('R2', R2.tolist()), ('P1', P1.tolist()), ('P2',P2.tolist()),
                            ('dims', dims ) ])

        cv2.destroyAllWindows()
        #self.save_camera_model(camera_model)
        return camera_model


import argparse

parser = argparse.ArgumentParser()
parser.add_argument('parametro1', type=str)
parser.add_argument('parametro2', type=str)
parser.add_argument('parametro3', type=str)
parser.add_argument('parametro4', type=str)
parser.add_argument('parametro5', type=str)
parser.add_argument('parametro6', type=str)
args = parser.parse_args()
video_left = args.parametro1
video_right = args.parametro2
chess_size_x = int(args.parametro3)
chess_size_y = int(args.parametro4)
max_found = int(args.parametro5)
flipped = bool(int(args.parametro6))

#Calibrar Camaras
stereoCalib = StereoCalibration(video_left, video_right, chess_size_x, chess_size_y, max_found, flipped)

#return stereoCalib.camera_model
print( json.dumps(stereoCalib.camera_model) )


