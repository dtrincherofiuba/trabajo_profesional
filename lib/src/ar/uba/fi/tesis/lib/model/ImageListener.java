package ar.uba.fi.tesis.lib.model;

import java.util.Observable;
import java.util.Observer;

/**
 * ImageListener es una clase abstracta que implementa 
 * la interfaz observador.
 * Cada vez que un observable notifique un cambio FrameListener
 * espera recibir un ImageWrapper.
 */
public abstract class ImageListener  implements Observer {
	
	/** 
	 * Implementación del método update de clase Observer
	 * @param o
	 * @param object
	 */
	@Override
	public void update(Observable o, Object object) {
		ImageWrapper image = (ImageWrapper) object;
		
		update(image);
	}

	/** 
	* Método abstractor que permite a cada clase hija 
	* implementar una función que procese el ImageWrapper recibido
	* @param Frame
	*/
	abstract public void update(ImageWrapper image);
}
