package ar.uba.fi.dtrinchero.tesis.model.domain;

import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Point3;
import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.model.Marker.MarkerName;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;


public class AngleCalculator {

	private String angleFilepath;
	private HashMap<Integer,Mat> markers3d;
	private Mat projMatDerecha;
	private Mat projMatIzquierda;
	
    public AngleCalculator(String filepath, HashMap<Integer,Mat> markers3d, Mat projDer, Mat projIzq) 
    {
    	this.angleFilepath = filepath + File.separator + "angulos";
    	this.markers3d = markers3d;
    	this.projMatDerecha = projDer;
    	this.projMatIzquierda = projIzq;
    }

    
    /*private double dotProduct(Mat mat1, Mat mat2) {
        Mat result = new Mat();
        Core.gemm(mat1, mat2, 1, new Mat(), 0, result, 0);
        return result.get(0, 0)[0];
    }*/
    
    private Point3 restar_punto(Point3 p1, Point3 p2) {
    	return new Point3(p1.x - p2.x, p1.y - p2.y, p1.z - p2.z);
    }

    private double norma_punto(Point3 p) {
    	return Math.sqrt(p.x*p.x + p.y*p.y + p.z*p.z);
    }

    
    public void calculateAngleHip(String perfil, int indice_blender) 
    {
    	Mat pelvis;
    	Mat pelvis3d = new Mat(4, 1, CvType.CV_64FC1);
    	Mat pelvis2d = new Mat(3, 1, CvType.CV_64FC1);
    	Mat rodilla = new Mat(4, 1, CvType.CV_64FC1);
    	Mat rodilla3d = new Mat(4, 1, CvType.CV_64FC1);
    	Mat rodilla2d = new Mat(3, 1, CvType.CV_64FC1);
    	Mat projMat;
    	Mat pelvisTransposed = new Mat();
    	Mat rodillaTransposed = new Mat();
    	
    	if ( perfil.contains("derecho") ){
    		pelvis = this.markers3d.get(MarkerName.PELVIS_LADO_DERECHO.ordinal() );
    		rodilla = this.markers3d.get(MarkerName.ROTULA_DERECHA.ordinal() );
    		projMat = this.projMatDerecha;
    	} else {
    		pelvis = this.markers3d.get(MarkerName.PELVIS_LADO_IZQUIERDO.ordinal() );
    		rodilla = this.markers3d.get(MarkerName.ROTULA_IZQUIERDA.ordinal() );
    		projMat = this.projMatIzquierda;
    	}
    	
    	File file = new File(this.angleFilepath + File.separator + "angulo_cadera_" + perfil);
		file.getParentFile().mkdirs();
        Point3 cr_vector = new Point3();
        Point3 cn_vector = new Point3();
    	Point3 normal = new Point3();
		
    	Point3 p3_pelvis = new Point3();
    	Point3 p3_rodilla= new Point3();
        double prod_int , modulo, angulo, res;
    	try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
		
			for (int i=0; i < pelvis.rows(); i++ ) {
				//Core.transpose(pelvis.row(i), pelvis3d);
				//pelvis3d.push_back(new Mat(1,1,CvType.CV_64FC1));
				Core.transpose(pelvis.row(i), pelvisTransposed);
				pelvis3d = Mat.zeros(4, 1, CvType.CV_64FC1); // Matriz [4 x 1] inicializada en ceros
				for (int r = 0; r < 3; r++) {
				    pelvis3d.put(r, 0, pelvisTransposed.get(r, 0)[0]);
				}
				pelvis3d.put(3, 0, 1); 
		        Core.gemm(projMat, pelvis3d,  1, new Mat(), 0, pelvis2d);
		        
		        //Core.transpose(rodilla.row(i), rodilla3d);
				//rodilla3d.push_back(new Mat(1,1,CvType.CV_64FC1));
		        Core.transpose(rodilla.row(i), rodillaTransposed);
				rodilla3d = Mat.zeros(4, 1, CvType.CV_64FC1); // Matriz [4 x 1] inicializada en ceros
				for (int r = 0; r < 3; r++) {
				    rodilla3d.put(r, 0, rodillaTransposed.get(r, 0)[0]);
				}
		        rodilla3d.put(3, 0, 1);
		        Core.gemm(projMat,rodilla3d,  1, new Mat(), 0, rodilla2d );
		        
		        p3_pelvis.x = pelvis2d.get(0, 0)[0] / pelvis2d.get(2,0)[0];
		        p3_pelvis.y = pelvis2d.get(1, 0)[0] / pelvis2d.get(2,0)[0];
		        p3_pelvis.z = 1.0;
		        
		        p3_rodilla.x = rodilla2d.get(0, 0)[0] / rodilla2d.get(2,0)[0];
		        p3_rodilla.y = rodilla2d.get(1, 0)[0] / rodilla2d.get(2,0)[0];
		        p3_rodilla.z = 1.0;
		        
		        cn_vector.x=0; cn_vector.y=-1;cn_vector.z=0;
				cr_vector = this.restar_punto(p3_rodilla, p3_pelvis);

		        double corr = 1;
		        if (cr_vector.x < 0) { 
		            corr = -1;
		        }
		        
	        	prod_int = cr_vector.dot(cn_vector);
		        modulo = this.norma_punto(cr_vector) * this.norma_punto(cn_vector);
		        angulo = Math.toDegrees(Math.acos(prod_int / modulo));
		        
		        
		        //res = angulo;
		        res = corr * (180 - angulo); 

				bw.write(String.valueOf(res) );
			    bw.newLine();
				
			}
		    bw.flush();
		    bw.close();
		} 
		catch (IOException e) {
			Console.log("No se puede escribir o crear el archivo.");
		}
		catch (Exception e) {
			Console.log("No se puede escribir o crear el archivo.");
		}

    }
    
    public void calculateAngleKnee(String perfil) 
    {
    	Mat pelvis;
    	Mat pelvis3d = new Mat(4, 1, CvType.CV_64FC1);
    	Mat pelvis2d = new Mat(3, 1, CvType.CV_64FC1);
    	Mat rodilla;
    	Mat rodilla3d = new Mat(4, 1, CvType.CV_64FC1);
    	Mat rodilla2d = new Mat(3, 1, CvType.CV_64FC1);
    	Mat tobillo;
    	Mat tobillo3d = new Mat(4, 1, CvType.CV_64FC1);
    	Mat tobillo2d = new Mat(3, 1, CvType.CV_64FC1);
    	Mat projMat;
    	Mat pelvisTransposed = new Mat();
    	Mat rodillaTransposed = new Mat();
    	Mat tobilloTransposed = new Mat();

    	if ( perfil.contains("derecho") ){
    		pelvis = this.markers3d.get(MarkerName.PELVIS_LADO_DERECHO.ordinal() );
    		rodilla = this.markers3d.get(MarkerName.ROTULA_DERECHA.ordinal() );
    		tobillo = this.markers3d.get(MarkerName.TOBILLO_DERECHO.ordinal() );
    		projMat = this.projMatDerecha;
    	} else {
    		pelvis = this.markers3d.get(MarkerName.PELVIS_LADO_IZQUIERDO.ordinal() );
    		rodilla = this.markers3d.get(MarkerName.ROTULA_IZQUIERDA.ordinal() );
    		tobillo = this.markers3d.get(MarkerName.TOBILLO_IZQUIERDO.ordinal() );
    		projMat = this.projMatIzquierda;
    	}
    	
    	
		File file = new File(this.angleFilepath + File.separator + "angulo_rodilla_" + perfil);
		file.getParentFile().mkdirs();
		Point3 rc_vector = new Point3();
        Point3 rt_vector = new Point3();
        Point3 p3_pelvis = new Point3();
        Point3 p3_rodilla = new Point3();
        Point3 p3_tobillo = new Point3();
        double prod_int, modulo, angulo;

		try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
		
			for (int i=0; i < pelvis.rows(); i++ ) {
				Core.transpose(pelvis.row(i), pelvisTransposed);
				pelvis3d = Mat.zeros(4, 1, CvType.CV_64FC1); // Matriz [4 x 1] inicializada en ceros
				for (int r = 0; r < 3; r++) {
				    pelvis3d.put(r, 0, pelvisTransposed.get(r, 0)[0]);
				}
				pelvis3d.put(3, 0, 1); 
				//pelvis3d.push_back(new Mat(1,1,CvType.CV_64FC1));
		        Core.gemm(projMat, pelvis3d,  1, new Mat(), 0, pelvis2d);
		        
		        p3_pelvis.x = pelvis2d.get(0, 0)[0] / pelvis2d.get(2,0)[0];
		        p3_pelvis.y = pelvis2d.get(1, 0)[0] / pelvis2d.get(2,0)[0];
		        p3_pelvis.z = 1;
		        
		        Core.transpose(rodilla.row(i), rodillaTransposed);
				rodilla3d = Mat.zeros(4, 1, CvType.CV_64FC1); // Matriz [4 x 1] inicializada en ceros
				for (int r = 0; r < 3; r++) {
		        	rodilla3d.put(r, 0, rodillaTransposed.get(r, 0)[0]);
				}
		        rodilla3d.put(3, 0, 1);
		        Core.gemm(projMat,rodilla3d,  1, new Mat(), 0, rodilla2d );
		        
		        p3_rodilla.x = rodilla2d.get(0, 0)[0] / rodilla2d.get(2,0)[0];
		        p3_rodilla.y = rodilla2d.get(1, 0)[0] / rodilla2d.get(2,0)[0];
		        p3_rodilla.z = 1;
		        
		        Core.transpose(tobillo.row(i), tobilloTransposed);
				tobillo3d = Mat.zeros(4, 1, CvType.CV_64FC1); // Matriz [4 x 1] inicializada en ceros
		        for (int r = 0; r < 3; r++) {
		        	tobillo3d.put(r, 0, tobilloTransposed.get(r, 0)[0]);
				}
		        tobillo3d.put(3, 0, 1);
		        Core.gemm(projMat,tobillo3d,  1, new Mat(), 0, tobillo2d );
		        
		        p3_tobillo.x = tobillo2d.get(0, 0)[0] / tobillo2d.get(2,0)[0];
		        p3_tobillo.y = tobillo2d.get(1, 0)[0] / tobillo2d.get(2,0)[0];
		        p3_tobillo.z = 1;
		        
		        rc_vector = this.restar_punto(p3_rodilla, p3_pelvis); 		        
		        rt_vector = this.restar_punto(p3_rodilla, p3_tobillo);
		        
		        prod_int = rc_vector.dot(rt_vector);
		        modulo = this.norma_punto(rc_vector) * this.norma_punto(rt_vector);
		        angulo = 180 - Math.toDegrees(Math.acos(prod_int / modulo));

				bw.write(String.valueOf(angulo) );
			    bw.newLine();				
			}
		    bw.flush();
		    bw.close();
		} 
		catch (IOException e) {
			Console.log("No se puede escribir o crear el archivo.");
		}
				
    }

    
    public void calculateAngleAbductionHip() 
    {
    	Mat pelvis_left = this.markers3d.get(MarkerName.PELVIS_LADO_IZQUIERDO.ordinal() );
    	Mat pelvis_right = this.markers3d.get(MarkerName.PELVIS_LADO_DERECHO.ordinal() );  	
    	
        Point3 cp_vector = new Point3();
        Point3 cn_vector = new Point3();
    	
    	Point3 p3_pelvis_right = new Point3();
    	Point3 p3_pelvis_left = new Point3();
        double corr, prod_int, modulo, angulo, angul90;
		
		File file = new File(this.angleFilepath + File.separator + "angulo_abduccion_cadera" );
		file.getParentFile().mkdirs();
		try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
			int frames = Math.min(pelvis_right.rows(), pelvis_left.rows());
			for (int i=0; i < frames; i++ ) {
				p3_pelvis_left.x = pelvis_left.get(i,0)[0];
				p3_pelvis_left.y = pelvis_left.get(i,1)[0]; 
				p3_pelvis_left.z = pelvis_left.get(i,2)[0] - p3_pelvis_left.y/4;
				
				p3_pelvis_right.x = pelvis_right.get(i,0)[0]; 
				p3_pelvis_right.y = p3_pelvis_left.y; 
				p3_pelvis_right.z = pelvis_right.get(i,2)[0];

				if (i==0) {			
					// esto supone que las caderas empiezan rectas 
					// y ambos puntos de la pelvis estan alineados.
					// Opcion b: habria que calcular el angulo sobre la normal del eje z, 
					//   desde el punto proyectado en la camara frontal.
					cn_vector = this.restar_punto(p3_pelvis_right, p3_pelvis_left);
				}
				cp_vector = this.restar_punto(p3_pelvis_right, p3_pelvis_left);
		        corr = 1;
		        if (cp_vector.x < 0) { 
		        	corr = -1;
		        }
		        prod_int = cp_vector.dot(cn_vector);
		        modulo = this.norma_punto(cp_vector) * this.norma_punto(cn_vector);
		        angulo = Math.toDegrees(Math.acos( prod_int / modulo));

		        angul90 = corr * angulo;
				bw.write(String.valueOf(angul90) );
			    bw.newLine();
				
			}
		    bw.flush();
		    bw.close();
		} 
		catch (IOException e) {
			Console.log("No se puede escribir o crear el archivo.");
		}
    }
    
    public void calculateAngleAnkle(String perfil) 
    {
    	Mat rodilla;
    	Mat rodilla3d = new Mat(4, 1, CvType.CV_64FC1);
    	Mat rodilla2d = new Mat(3, 1, CvType.CV_64FC1);
    	Mat tobillo;
    	Mat tobillo3d = new Mat(4, 1, CvType.CV_64FC1);
    	Mat tobillo2d = new Mat(3, 1, CvType.CV_64FC1);
    	Mat talon;
    	Mat talon3d = new Mat(4, 1, CvType.CV_64FC1);
    	Mat talon2d = new Mat(3, 1, CvType.CV_64FC1);
    	Mat empeine;
    	Mat empeine3d = new Mat(4, 1, CvType.CV_64FC1);
    	Mat empeine2d = new Mat(3, 1, CvType.CV_64FC1);
    	Mat projMat;

    	Mat tobilloTransposed = new Mat();
    	Mat rodillaTransposed = new Mat();
    	Mat talonTransposed = new Mat();
    	Mat empeineTransposed = new Mat();
    	
    	if ( perfil.contains("derecho") ){
    		rodilla = this.markers3d.get(MarkerName.ROTULA_DERECHA.ordinal() );
    		tobillo = this.markers3d.get(MarkerName.TOBILLO_DERECHO.ordinal() );
    		talon = this.markers3d.get(MarkerName.TALON_DERECHO.ordinal() );
    		empeine = this.markers3d.get(MarkerName.EMPEINE_DERECHO.ordinal() );
    		projMat = this.projMatDerecha;
    	} else {
    		rodilla = this.markers3d.get(MarkerName.ROTULA_IZQUIERDA.ordinal() );
    		tobillo = this.markers3d.get(MarkerName.TOBILLO_IZQUIERDO.ordinal() );
    		talon = this.markers3d.get(MarkerName.TALON_IZQUIERDO.ordinal() );
    		empeine = this.markers3d.get(MarkerName.EMPEINE_IZQUIERDO.ordinal() );
    		projMat = this.projMatIzquierda;
    	}
    	
    	
    	Point3 tob_rod_vector = new Point3();
    	Point3 tal_emp_vector = new Point3();
		File file = new File(this.angleFilepath + File.separator + "angulo_tobillo_" + perfil);
		file.getParentFile().mkdirs();
		
		Point3 p3_talon = new Point3();
		Point3 p3_empeine = new Point3();
		Point3 p3_tobillo = new Point3();
		Point3 p3_rodilla = new Point3();
		double prod_int, modulo, angulo, angul90;
		try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
		
			for (int i=0; i < rodilla.rows(); i++ ) {
		        //Core.transpose(rodilla.row(i), rodilla3d);
				//rodilla3d.push_back(new Mat(1,1,CvType.CV_64FC1));
		        Core.transpose(rodilla.row(i), rodillaTransposed);
				rodilla3d = Mat.zeros(4, 1, CvType.CV_64FC1); // Matriz [4 x 1] inicializada en ceros
				for (int r = 0; r < 3; r++) {
		        	rodilla3d.put(r, 0, rodillaTransposed.get(r, 0)[0]);
				}
		        rodilla3d.put(3, 0, 1);
		        Core.gemm(projMat,rodilla3d,  1, new Mat(), 0, rodilla2d );
		        
		        p3_rodilla.x = rodilla2d.get(0, 0)[0] / rodilla2d.get(2,0)[0]; 
		        p3_rodilla.y = rodilla2d.get(1, 0)[0] / rodilla2d.get(2,0)[0];
		        p3_rodilla.z = 1.0;

				//Core.transpose(tobillo.row(i), tobillo3d);
				//tobillo3d.push_back(new Mat(1,1,CvType.CV_64FC1));
		        Core.transpose(tobillo.row(i), tobilloTransposed);
				tobillo3d = Mat.zeros(4, 1, CvType.CV_64FC1); // Matriz [4 x 1] inicializada en ceros
				for (int r = 0; r < 3; r++) {
		        	tobillo3d.put(r, 0, tobilloTransposed.get(r, 0)[0]);
				}
				tobillo3d.put(3, 0, 1); 
		        Core.gemm(projMat, tobillo3d,  1, new Mat(), 0, tobillo2d);
		        
		        p3_tobillo.x = tobillo2d.get(0, 0)[0] / tobillo2d.get(2,0)[0]; 
		        p3_tobillo.y = tobillo2d.get(1, 0)[0] / tobillo2d.get(2,0)[0];
		        p3_tobillo.z = 1.0;
		        
		        //Core.transpose(talon.row(i), talon3d);
		        //talon3d.push_back(new Mat(1,1,CvType.CV_64FC1));
		        Core.transpose(talon.row(i), talonTransposed);
				talon3d = Mat.zeros(4, 1, CvType.CV_64FC1); // Matriz [4 x 1] inicializada en ceros
				for (int r = 0; r < 3; r++) {
		        	talon3d.put(r, 0, talonTransposed.get(r, 0)[0]);
				}
				talon3d.put(3, 0, 1); 
		        Core.gemm(projMat, talon3d,  1, new Mat(), 0, talon2d);
		        
		        p3_talon.x = talon2d.get(0, 0)[0] / talon2d.get(2,0)[0]; 
		        p3_talon.y = talon2d.get(1, 0)[0] / talon2d.get(2,0)[0];
		        p3_talon.z = 1.0;
		        
		        //Core.transpose(empeine.row(i), empeine3d);
		        //empeine3d.push_back(new Mat(1,1,CvType.CV_64FC1));
		        Core.transpose(empeine.row(i), empeineTransposed);
				empeine3d = Mat.zeros(4, 1, CvType.CV_64FC1); // Matriz [4 x 1] inicializada en ceros
				for (int r = 0; r < 3; r++) {
		        	empeine3d.put(r, 0, empeineTransposed.get(r, 0)[0]);
				}
		        empeine3d.put(3, 0, 1); 
		        Core.gemm(projMat, empeine3d,  1, new Mat(), 0, empeine2d);
		        
		        p3_empeine.x = empeine2d.get(0, 0)[0] / empeine2d.get(2,0)[0]; 
		        p3_empeine.y = empeine2d.get(1, 0)[0] / empeine2d.get(2,0)[0];
		        p3_empeine.z = 1.0;
		        
				//p3_rodilla.x = rodilla.get(i,0)[0]; p3_rodilla.y = rodilla.get(i,1)[0]; p3_rodilla.z = rodilla.get(i,2)[0] ;		
				//p3_tobillo.x = tobillo.get(i,0)[0]; p3_tobillo.y = tobillo.get(i,1)[0]; p3_tobillo.z = tobillo.get(i,2)[0] ;		
				//p3_talon.x = talon.get(i,0)[0]; p3_talon.y = talon.get(i,1)[0]; p3_talon.z = talon.get(i,2)[0] ;		
				//p3_empeine.x = empeine.get(i,0)[0]; p3_empeine.y = empeine.get(i,1)[0]; p3_empeine.z = empeine.get(i,2)[0] ;		
				
		        tob_rod_vector = this.restar_punto(p3_rodilla, p3_tobillo);
		        tal_emp_vector = this.restar_punto(p3_empeine, p3_tobillo);

		        prod_int = tob_rod_vector.dot(tal_emp_vector);
		        modulo = this.norma_punto(tob_rod_vector) * this.norma_punto(tal_emp_vector);
		        angulo = Math.toDegrees(Math.acos(prod_int / modulo));
		        angul90 = 90 - angulo;
				bw.write(String.valueOf(angul90) );
			    bw.newLine();
				
			}
		    bw.flush();
		    bw.close();
		} 
		catch (IOException e) {
			Console.log("No se puede escribir o crear el archivo.");
		}
    }
    
    
    // no lo usamos. calculamos los angulos en 2d proyectados en la camara frontal.
    public void calculateAngleHip3d(String perfil, int indice_blender) 
    {
    	Mat pelvis;
    	Mat rodilla;
    	if ( perfil.contains("derecho") ){
    		pelvis = this.markers3d.get(MarkerName.PELVIS_LADO_DERECHO.ordinal() );
    		rodilla = this.markers3d.get(MarkerName.ROTULA_DERECHA.ordinal() );
    	} else {
    		pelvis = this.markers3d.get(MarkerName.PELVIS_LADO_IZQUIERDO.ordinal() );
    		rodilla = this.markers3d.get(MarkerName.ROTULA_IZQUIERDA.ordinal() );
    	}
    	
    	File file = new File(this.angleFilepath + File.separator + "angulo_cadera_3d_" + perfil);
		file.getParentFile().mkdirs();
        Point3 cr_vector = new Point3();
        Point3 cn_vector = new Point3();
    	Point3 normal = new Point3();
		
    	Point3 p3_pelvis = new Point3();
    	Point3 p3_rodilla= new Point3();
        double prod_int , modulo, angulo, res;
    	try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
		
			for (int i=0; i < pelvis.rows(); i++ ) {
				p3_pelvis.x = pelvis.get(i,0)[0]; 
				p3_pelvis.y = pelvis.get(i,1)[0]; 
				p3_pelvis.z = pelvis.get(i,2)[0];
				p3_rodilla.x = rodilla.get(i,0)[0]; 
				p3_rodilla.y = rodilla.get(i,1)[0]; 
				p3_rodilla.z = rodilla.get(i,2)[0];	
				
		        normal.x=p3_pelvis.x; normal.y= 0; normal.z = p3_pelvis.z;
				
				cr_vector = this.restar_punto(p3_rodilla, p3_pelvis); 		        
		        cn_vector = this.restar_punto(normal, p3_pelvis);

		        double corr = 1;
		        if (cr_vector.x > 0) { 
		            corr = -1;
		        }
		        
	        	prod_int = cr_vector.dot(cn_vector); //dotProduct(cr_vector, cn_vector);
		        modulo = this.norma_punto(cr_vector) * this.norma_punto(cn_vector);
		        angulo = Math.toDegrees(Math.acos(prod_int / modulo));
		        
		        //res = angulo;
		        res = corr * ( angulo) * indice_blender;

				bw.write(String.valueOf(res) );
			    bw.newLine();
				
			}
		    bw.flush();
		    bw.close();
		} 
		catch (IOException e) {
			Console.log("No se puede escribir o crear el archivo.");
		}

    }
    
    public void calculateAngleKnee3d(String perfil) 
    {
    	Mat pelvis;
    	Mat rodilla;
    	Mat tobillo;
    	if ( perfil.contains("derecho") ){
    		pelvis = this.markers3d.get(MarkerName.PELVIS_LADO_DERECHO.ordinal() );
    		rodilla = this.markers3d.get(MarkerName.ROTULA_DERECHA.ordinal() );
    		tobillo = this.markers3d.get(MarkerName.TOBILLO_DERECHO.ordinal() );
    	} else {
    		pelvis = this.markers3d.get(MarkerName.PELVIS_LADO_IZQUIERDO.ordinal() );
    		rodilla = this.markers3d.get(MarkerName.ROTULA_IZQUIERDA.ordinal() );
    		tobillo = this.markers3d.get(MarkerName.TOBILLO_IZQUIERDO.ordinal() );
    	}
    	
    	
		File file = new File(this.angleFilepath + File.separator + "angulo_rodilla_3d_" + perfil);
		file.getParentFile().mkdirs();
		Point3 rc_vector = new Point3();
        Point3 rt_vector = new Point3();
        Point3 p3_pelvis = new Point3();
        Point3 p3_rodilla = new Point3();
        Point3 p3_tobillo = new Point3();
        double prod_int, modulo, angulo;

		try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
		
			for (int i=0; i < pelvis.rows(); i++ ) {

				p3_pelvis.x = pelvis.get(i,0)[0]; p3_pelvis.y = pelvis.get(i,1)[0]; p3_pelvis.z = pelvis.get(i,2)[0] ;		
				p3_rodilla.x = rodilla.get(i,0)[0]; p3_rodilla.y = rodilla.get(i,1)[0]; p3_rodilla.z = rodilla.get(i,2)[0] ;		
				p3_tobillo.x = tobillo.get(i,0)[0]; p3_tobillo.y = tobillo.get(i,1)[0]; p3_tobillo.z = tobillo.get(i,2)[0] ;		

//				normal.x=p3_pelvis.x; normal.y= 1; normal.z = p3_pelvis.z;
		        rc_vector = this.restar_punto(p3_rodilla, p3_pelvis); 		        
		        rt_vector = this.restar_punto(p3_rodilla, p3_tobillo);

		        
		        prod_int = rc_vector.dot(rt_vector);
		        modulo = this.norma_punto(rc_vector) * this.norma_punto(rt_vector);
		        angulo = 180 - Math.toDegrees(Math.acos(prod_int / modulo));

				bw.write(String.valueOf(angulo) );
			    bw.newLine();				
			}
		    bw.flush();
		    bw.close();
		} 
		catch (IOException e) {
			Console.log("No se puede escribir o crear el archivo.");
		}
				
    }

    public void calculateAngleAnkle3d(String perfil) 
    {
    	Mat rodilla;
    	Mat tobillo;
    	Mat talon;
    	Mat empeine;
    	if ( perfil.contains("derecho") ){
    		rodilla = this.markers3d.get(MarkerName.ROTULA_DERECHA.ordinal() );
    		tobillo = this.markers3d.get(MarkerName.TOBILLO_DERECHO.ordinal() );
    		talon = this.markers3d.get(MarkerName.TALON_DERECHO.ordinal() );
    		empeine = this.markers3d.get(MarkerName.EMPEINE_DERECHO.ordinal() );
    	} else {
    		rodilla = this.markers3d.get(MarkerName.ROTULA_IZQUIERDA.ordinal() );
    		tobillo = this.markers3d.get(MarkerName.TOBILLO_IZQUIERDO.ordinal() );
    		talon = this.markers3d.get(MarkerName.TALON_IZQUIERDO.ordinal() );
    		empeine = this.markers3d.get(MarkerName.EMPEINE_IZQUIERDO.ordinal() );
    	}
    	
    	Point3 tr_vector = new Point3();
    	Point3 te_vector = new Point3();
		File file = new File(this.angleFilepath + File.separator + "angulo_tobillo_3d_" + perfil);
		file.getParentFile().mkdirs();
		
		Point3 p3_talon = new Point3();
		Point3 p3_empeine = new Point3();
		Point3 p3_tobillo = new Point3();
		Point3 p3_rodilla = new Point3();
		double prod_int, modulo, angulo, angul90;
		try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
		
			for (int i=0; i < rodilla.rows(); i++ ) {
				
				p3_rodilla.x = rodilla.get(i,0)[0]; p3_rodilla.y = rodilla.get(i,1)[0]; p3_rodilla.z = rodilla.get(i,2)[0] ;		
				p3_tobillo.x = tobillo.get(i,0)[0]; p3_tobillo.y = tobillo.get(i,1)[0]; p3_tobillo.z = tobillo.get(i,2)[0] ;		
				p3_talon.x = talon.get(i,0)[0]; p3_talon.y = talon.get(i,1)[0]; p3_talon.z = talon.get(i,2)[0] ;		
				p3_empeine.x = empeine.get(i,0)[0]; p3_empeine.y = empeine.get(i,1)[0]; p3_empeine.z = empeine.get(i,2)[0] ;		
				
		        tr_vector = this.restar_punto(p3_rodilla, p3_tobillo);
		        te_vector = this.restar_punto(p3_empeine, p3_talon);

		        prod_int = tr_vector.dot(te_vector);
		        modulo = this.norma_punto(tr_vector) * this.norma_punto(te_vector);
		        angulo = Math.toDegrees(Math.acos(prod_int / modulo));
		        angul90 = 90 - angulo;
				bw.write(String.valueOf(angul90) );
			    bw.newLine();
				
			}
		    bw.flush();
		    bw.close();
		} 
		catch (IOException e) {
			Console.log("No se puede escribir o crear el archivo.");
		}
    }
    

    
    // todo - agregar guardado en archivo.
    public double calculateHipRotation(Mat pelvis_right, Mat pelvis_left) 
    {
        return pelvis_right.get(0, 0)[0] - pelvis_left.get(0, 0)[0];
    }

   
}

