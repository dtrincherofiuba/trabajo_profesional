package ar.uba.fi.tesis.lib.presenter;

import ar.uba.fi.tesis.lib.view.AbstractView;

/**
 * AbstractPresenter es una clase abstracta que representa 
 * un presenter del patrón MVP.
 * 
 * Es una clase template, cuyo parámetro es la vista 
 * del patrón MVP
 * @param <V>
 */
@SuppressWarnings("rawtypes")
public class AbstractPresenter<V extends AbstractView> {

	private V view;
	
	
    /** 
     * Devuelve la vista
     * @return V
     */
    protected final V getView() {
        return this.view;
    }
 
    
    /** 
     * Setea la vista.
     * La vista no puede ser null. No se puede setear la vista
     * una vez que ya se seteo
     * @param view
     * @exception NullPointerException
     * @exception IllegalStateException
     */
    public final void setView(V view) {
        if (view == null) {
            throw new NullPointerException("view cannot be null.");
        }
 
        if (this.view != null) {
            throw new IllegalStateException("View has already been set.");
        }
 
        this.view = view;
    }
}
