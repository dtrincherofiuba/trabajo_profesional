package ar.uba.fi.dtrinchero.tesis.persistance.converter;

import java.util.Observable;

import ar.uba.fi.tesis.lib.model.Video.VideoBuffer;
import ar.uba.fi.tesis.lib.model.Video.VideoTask;
import ar.uba.fi.tesis.lib.model.pipeline.PipelineFilter;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationCreator;
import ar.uba.fi.tesis.lib.view.video.VideoViewFrameListener;

import com.thoughtworks.xstream.converters.Converter;
import com.thoughtworks.xstream.converters.MarshallingContext;
import com.thoughtworks.xstream.converters.UnmarshallingContext;
import com.thoughtworks.xstream.io.HierarchicalStreamReader;
import com.thoughtworks.xstream.io.HierarchicalStreamWriter;

public class EmptyConverter implements Converter {
	@Override
	public void marshal(Object value, HierarchicalStreamWriter writer,
			MarshallingContext context) {
	}

	@Override
	public Object unmarshal(HierarchicalStreamReader reader,
			UnmarshallingContext context) {
		return null;
	}

	@Override
	public boolean canConvert(Class clazz) {
		if(clazz.equals(CalibrationCreator.class))
			return false;
		
		if(clazz.equals(Observable.class)
		|| clazz.equals(PipelineFilter.class)
		|| clazz.equals(VideoViewFrameListener.class)
		|| clazz.equals(VideoTask.class)
		|| clazz.equals(VideoBuffer.class))
			return true;
		else 
			return false;
	}
}
