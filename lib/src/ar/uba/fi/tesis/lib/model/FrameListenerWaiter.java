package ar.uba.fi.tesis.lib.model;

import java.util.Observable;
import java.util.Observer;

import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.event.EventHandler;

/**
 * FrameListener es una clase abstracta que implementa la interfaz observador.
 * Cada vez que un observable notifique un cambio FrameListener espera recibir
 * un Frame.
 */
public class FrameListenerWaiter implements Observer, EventHandler<ActionEvent> {

	/*private Video video;

	public FrameListenerWaiter(Video video) {
		this.video = video;
	}*/

	/**
	 * Implementación del método update de clase Observer
	 * 
	 * @param o
	 * @param object
	 */
	@Override
	public void update(Observable o, Object object) {
		Frame frame = (Frame) object;

		update(frame);

	}

	/**
	 * Método abstractor que permite a cada clase hija implementar una función que
	 * procese el frame recibido
	 * 
	 * @param Frame
	 */
	public void update(Frame frame) {
		try {
			Console.log("Esperando");
			synchronized(this) {
				wait();
			}
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	@Override
	public void handle(ActionEvent event) {
		Console.log("Cumplido");
		synchronized(this) {
			notify();
		}
	}

}
