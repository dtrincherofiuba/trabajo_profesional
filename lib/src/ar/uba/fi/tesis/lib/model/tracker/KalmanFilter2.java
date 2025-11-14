package ar.uba.fi.tesis.lib.model.tracker;

public class KalmanFilter2 {
	
	//Parameters
	private double A = 2;
	private double B = 0;
	private double H = 0.85d;
	private double Q = 0;
	private double R = 0.5d; //Desvio
	
	// Prediccion
	private double Xpredicted = 0; //Variable
	private double Ppredicted = 1; //Covarianza

	//Estimation
	private double K;
	private double X;
	private double P;
	
	
	public double getA() {
		return A;
	}
	public void setA(double a) {
		A = a;
	}
	public double getB() {
		return B;
	}
	public void setB(double b) {
		B = b;
	}
	public double getH() {
		return H;
	}
	public void setH(double h) {
		H = h;
	}
	public double getQ() {
		return Q;
	}
	public void setQ(double q) {
		Q = q;
	}
	public double getR() {
		return R;
	}
	public void setR(double r) {
		R = r;
	}
	
	public Double getEstimation() {
		return X;
	}
	
	public void init(double Xk) {
		correction(Xk);
	}
	
	public void predict() {
		this.Xpredicted = A * X;
		this.Ppredicted = Math.pow(A,2) * P + Q;
	}
	
	public void correction(double Xk) {
		calculateK();
		calculateX(Xk);
		calculateP();
	}
	
	public void correction() {
		calculateK();
		calculateP();
	}

	private void calculateK() {
		this.K = (Ppredicted * H)/((Math.pow(H, 2)*Ppredicted)+R);
	}
	
	private void calculateX(double Xk) {
		this.X = Xpredicted + K*(H*Xk - Xpredicted);
	}
	
	private void calculateP() {
		this.P = Ppredicted * (1 - (H*K));
	}
	
	
	

	
}
