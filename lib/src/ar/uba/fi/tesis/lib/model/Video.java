package ar.uba.fi.tesis.lib.model;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Observable;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.opencv.core.Mat;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;
import org.opencv.calib3d.Calib3d;

import com.thoughtworks.xstream.annotations.XStreamOmitField;

import ar.uba.fi.tesis.lib.Settings;
import ar.uba.fi.tesis.lib.utils.ResourceLoader;
import ar.uba.fi.tesis.lib.utils.ThreadManager;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Task;
import javafx.scene.control.Slider;

/**
 * Video representa un archivo de video (por ejemplo mp4) Implementa la interfaz
 * IVideo
 */
public class Video extends Observable implements IVideo, AutoCloseable {

	@XStreamOmitField
	private VideoTask task;
	@XStreamOmitField
	private VideoBuffer bufferTask;

	private String fileName;

	@XStreamOmitField
	private File file;

	@XStreamOmitField
	private Queue<Frame> buffer;

	private boolean useBuffer = false;
	private boolean loop = true;
	private boolean slow = false;

	@XStreamOmitField
	private BooleanProperty isPlaying;

	@XStreamOmitField
	private VideoCapture capture;// = new VideoCapture();

	@XStreamOmitField
	private int frameCounter = 0;
	
	@XStreamOmitField
	private Mat distMat;
	@XStreamOmitField
	private Mat intrinsicMat;
	@XStreamOmitField
	private boolean camCalibrada;

	@XStreamOmitField
	private List<IEventListener> onFinishListeners;
	@XStreamOmitField
	private Mat rMat;
	@XStreamOmitField
	private Mat tMat;
	@XStreamOmitField
	private Mat eMat;
	@XStreamOmitField
	private Mat fMat;
	@XStreamOmitField
	private Mat proyMat;
	@XStreamOmitField
	private Mat rMatCruzada;
	@XStreamOmitField
	private Mat tMatCruzada;

	private final Object lock = new Object(); // Lock object

	/**
	 * Constructor por defecto
	 *
	 */
	public Video() {
		buffer = new ConcurrentLinkedQueue<Frame>();
		onFinishListeners = new ArrayList<IEventListener>();
		isPlaying = new SimpleBooleanProperty(false);
	}

	/**
	 * Constructor a utilizar en caso de querer usar un video
	 * 
	 * @param file
	 */
	public Video(File file) {
		this();
		this.file = file;
		this.setFileName(file.getPath());

		capture = new VideoCapture(ResourceLoader.getPath(file.getPath()));
	}

	/**
	 * Constructor a utilizar en caso de querer usar una webcam
	 * @param deviceId
	 */
	public Video(Integer deviceId) { 
		this();
	  	capture = new VideoCapture(); 
	  	capture.open(deviceId);
	  	loop = false;
		useBuffer = false;
	}

	private void initTasks() {
		frameCounter=0;
		if(task == null)
			task = new VideoTask();
		if(bufferTask == null)
			bufferTask = new VideoBuffer();
		if(capture == null)
			capture = new VideoCapture(ResourceLoader.getPath(file.getPath()));
	}
	
	
	/** 
	 * Devuelve el nombre del archivo a usar como input
	 * @return String
	 */
	public String getFileName() {
		return fileName;
	}

	
	/** 
	 * Seta el nombre del archivo a usar como input
	 * @param fileName
	 */
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public boolean isSlow() {
		return slow;
	}

	public void setSlow(boolean slow) {
		this.slow = slow;
	}


	
	/** 
	 * Devuelve el archivo. Puede ser null
	 * @return File
	 */
	public File getFile() {
		return file;
	}

	
	/** 
	 * Seta el archivo que se va a usar como input
	 * @param file
	 */
	public void setFile(File file) {
		this.file = file;
	}

	/**
	 * Comienza la reproducción/captura del video
	 */
	@Override
	public void play() {
		start();
	}

	public void play(Slider slider) {
		start(slider);
	}

	/**
	 * Para la reproducción del video
	 */
	public void stop() {
		if (task != null && !task.isCancelled()) {
			task.cancel(true);
		}

		if(bufferTask != null && !bufferTask.isCancelled())
			bufferTask.cancel(true);

		isPlaying.set(false);
		task = null;
		bufferTask = null;
		frameCounter=0;
		
		releaseResources();
	}

	/**
	 * Pausa el video
	 */
	public void pause() {
		if (task != null && !task.isCancelled()) {
			System.out.println(task.cancel(true));
		}

		if(bufferTask != null && !bufferTask.isCancelled())
			System.out.println(bufferTask.cancel(true));

		isPlaying.set(false);
		task = null;
		bufferTask = null;
	}

	
	/** 
	 * Setea la posición del video
	 * @param position
	 */
	public void setVideoPosition(Double position) {
		capture.set(1, position / 1000 * 29);
	}

	/** 
	 * Devuelve verdero si el video se está reproduciendo
	 * @return boolean
	 */
	public synchronized boolean isPlaying() {
		if(task != null)
			return task.isRunning();
		else
			return false;
	}

	/**
	 * Agrego un listener al evento onStop
	 */
	public void addOnFinishEventListener(IEventListener eventListener) {
		onFinishListeners.add(eventListener);
	}

	/**
	 * Inicia los threas para cargar el buffer y leer los frames
	 */
	protected void start() {
		start(null);
	}

	protected void start(Slider slider) {
		System.out.println("Star");
		initTasks();
		isPlaying.set(true);

		if (capture.isOpened()) {

			if(slider!=null) {
				slider.setMin(0);
				slider.setMax(1);
				slider.valueChangingProperty().addListener((observable, wasChanging, isChanging) -> {
					//if (!isChanging) {
						double framePosition = slider.getValue();
						synchronized(lock) {
							capture.set(Videoio.CAP_PROP_POS_FRAMES, framePosition * capture.get(7)); // Seek to the selected frame
						}
					//}
				});

				slider.valueProperty().addListener((observable, oldValue, newValue) -> {
					if (!slider.isValueChanging()) {
						double framePosition = newValue.doubleValue();
						synchronized(lock) {
							capture.set(Videoio.CAP_PROP_POS_FRAMES, framePosition * capture.get(7)); // Seek to the selected frame
						}
					}
				});
				//slider.valueProperty().bind(task.progressProperty());
			}

			System.out.println("Start capture is opened");

			initTasks();
			
			if(buffer!=null && useBuffer)
				ThreadManager.startThread(bufferTask);
			
			ThreadManager.startThread(task);
		}
	}

	
	/** 
	 * Obtiene un Frame del dispositivo de captura elegido
	 * @return Frame
	 */
	private Frame grabFrame() {
		Frame frame = null;
		ImageWrapper image = null;
		Mat matFrame = new Mat();
		
		synchronized(lock) {
			if (capture.isOpened()) {
				try {
					capture.read(matFrame);
					
					//Si no hay un Mat vacio
					if (!matFrame.empty()) {
						frame = new Frame();
						
						// chequeo si existe matriz de calibracion, y la agrego al proceso del frame para mostrarlo..
						if (this.camCalibrada)
						{
							Mat undistored = matFrame.clone();
							Calib3d.undistort(matFrame, undistored, this.intrinsicMat, this.distMat);
							image = new ImageWrapper(undistored);
						}
						else {
							image = new ImageWrapper(matFrame);
						}
						
						frame.setFrameIndex(frameCounter);
						frame.setImage(image);
						frame.setId(Double.valueOf(capture.get(1) * 1000)
								.intValue());
						
						frameCounter++;
						
					} else {
						loop();
					}				
						

				} catch (Exception e) {
					//TODO Manejar excepción
					System.out.println("excepcion en Video.grabFrame!");
					e.printStackTrace();
				} finally {
					//matFrame.release(); // Asegurarse de liberar el Mat al final
				}
			}
		}

		return frame;
	}
	
	
	
	/** 
	 * Devuelve un booleano si el video tiene el modo loop activo
	 * @return boolean
	 */
	public boolean isLoop() {
		return loop;
	}

	
	/** 
	 * Seta el modo loop activo
	 * @param loop
	 */
	public void setLoop(boolean loop) {
		this.loop = loop;
	}

	
	/** 
	 * Devuelve un booleano indicando si el video tiene el buffer activo
	 * @return boolean
	 */
	public boolean isUseBuffer() {
		return useBuffer;
	}

	
	/** 
	 * Setea el uso de buffer para este video
	 * @param useBuffer
	 */
	public void setUseBuffer(boolean useBuffer) {
		this.useBuffer = useBuffer;
	}

	public void addPlayingListener(BooleanProperty listener) {
		if(isPlaying == null)
			isPlaying = new SimpleBooleanProperty(false);

		listener.bind(isPlaying);
	}
	
	/** 
	 * Setea la matriz de distorsion generada con la calibracion de la camara. 
	 * El Videotrack correspondiente asigna la mat.
	 * @param distMat
	 */
	public void setCalibratedMats(Mat distMat, Mat intrinsic, Mat rMat, Mat tMat, Mat eMat, Mat fMat, Mat proyMat) {
		releaseMats();

		this.distMat = distMat.clone();
		this.intrinsicMat = intrinsic.clone();
		this.camCalibrada = true;
		
		//R T E F..P
		this.rMat = rMat;
		this.tMat = tMat;
		this.eMat = eMat;
		this.fMat = fMat;
		this.proyMat = proyMat;
	}
	
	public void setCalibracionCruzada(Mat r, Mat t) {
		this.rMatCruzada = r;
		this.tMatCruzada = t;
	}

	/**
	 * Metodo que reinicia el video
	 */
	private void loop() {
		if(loop && frameCounter == capture.get(7)) {
			onFinish();
			frameCounter=0;
			capture.release();
			capture = new VideoCapture(ResourceLoader.getPath(file.getPath()));
		} else if(frameCounter == capture.get(7)) {
			capture.release();
			this.pause();
			onFinish();
		}
	}

	private void onFinish() {
		for(IEventListener eventListener : onFinishListeners) {
			eventListener.handleEvent();
		}
	}
	
	
	/** 
	 * Este metodo lo usar XStream al momento de deserializar.
	 * Sirve para como default constructor
	 * @return Object
	 */
	@Deprecated
	private Object readResolve() {
		this.file = new File(this.fileName);
		this.deleteObservers();

		task = new VideoTask();
		bufferTask = new VideoBuffer();
		capture = new VideoCapture(ResourceLoader.getPath(file.getPath()));
		buffer = new ConcurrentLinkedQueue<Frame>();
		onFinishListeners = new ArrayList<IEventListener>();

        return this;
    }

	/**
	 * VideoTask representa una tarea asincrónica
	 * que toma un cuadro de un video y se los notifica
	 * a todos los observadores 
	 */
	public class VideoTask extends Task<Void> {

		@Override
		protected Void call() throws Exception {
			//Si se está usando buffer espera 1 segundo antes de empezar
			//TODO parametrizar 1000
			
			if(buffer != null)
				Thread.sleep(1000);

			double totalFrames = capture.get(7);
			while (!isCancelled()) {
				if (!VideoTask.this.isCancelled()) {
					try {
						final Frame frame;

						//Si se usa el buffer saca un frame de la cola
						//en caso contrario toma un frame del capturador
						if (buffer != null && useBuffer)
							frame = buffer.poll();
						else
							frame = grabFrame();

						if (frame != null) {
							notifyObservers(frame);

							updateProgress(Double.valueOf(frameCounter)/totalFrames,  1);

							if(slow)
								Thread.sleep(1000);
								
							Console.log("Frame: " + frame.getFrameIndex());
						} else {
							//Si no hay frames espera 100
							//TODO parametrizar 100
							try {
								Thread.sleep(100);
							} catch (InterruptedException interrupted) {
								if (isCancelled()) {
									updateMessage("Cancelled");
									break;
								}
							}
						}
						
						if(Settings.instance.PER_FRAME) {
							Video.this.pause();
						}

					} catch(Exception ex) {
						ex.printStackTrace();
					}
				}

				//Una vez notificado a los observadores
				//Pone el thread en yield y espera 10milisegundos				
				//TODO parametrizar 10
				Thread.yield();
				Thread.sleep(10);
			}
		
			isPlaying.set(false);
			capture.release();
			System.out.println("release!");
			return null;
		}

		protected void notifyObservers(final Frame frame) {
			Video.this.setChanged();
			Video.this.notifyObservers(frame);
		}

	}
	
	/**
	 * VideoBuffer es una tarea asincrónica
	 * que cargar el buffer con cuadros
	 */
	public class VideoBuffer extends Task<Void> {

		@Override
		protected Void call() throws Exception {

			while (!isCancelled()) {
				//Mientras no se haya cancelado y el buffer tenga menos de 500 cuadros
				//TODO parametrizar el 500
				while(buffer.size() < 500 && !isCancelled()) {
					Frame frame = grabFrame();
					if(frame != null)
						buffer.offer(frame);
				}

				//Si ya cargo 500 elementos en el buffer, libero buffer y reinicio..
				//if(buffer.size()>=500) {
				//	buffer.clear();
				//}
				//else {
					//Pone el thread en yield y duerme 10 segundos
					//TODO parametrizar los 5000
					Thread.yield();
					Thread.sleep(5000);
				//}
			}
			//cierro el capture..
			capture.release();
			System.out.println("release!");
			return null;
		}

	}

	public void releaseResources() {
		if (capture != null) {
			capture.release();
			capture = null;
		}

		releaseMats();
	}

	private void releaseMats() {
		if (distMat != null) {
			distMat.release();
			distMat = null;
		}
		if (intrinsicMat != null) {
			intrinsicMat.release();
			intrinsicMat = null;
		}
		if (rMat != null) {
			rMat.release();
			rMat = null;
		}
		if (tMat != null) {
			tMat.release();
			tMat = null;
		}
		if (eMat != null) {
			eMat.release();
			eMat = null;
		}
		if (fMat != null) {
			fMat.release();
			fMat = null;
		}
		if (proyMat != null) {
			proyMat.release();
			proyMat = null;
		}
		if (rMatCruzada != null) {
			rMatCruzada.release();
			rMatCruzada = null;
		}
		if (tMatCruzada != null) {
			tMatCruzada.release();
			tMatCruzada = null;
		}
	}

	@Override
	public void close() throws Exception {
		stop();
		releaseResources();
	}
	
}
