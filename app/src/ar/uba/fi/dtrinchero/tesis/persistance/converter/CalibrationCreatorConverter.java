package ar.uba.fi.dtrinchero.tesis.persistance.converter;

import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationCreator;
import ar.uba.fi.tesis.lib.utils.MatUtils;

import com.thoughtworks.xstream.converters.Converter;
import com.thoughtworks.xstream.converters.MarshallingContext;
import com.thoughtworks.xstream.converters.UnmarshallingContext;
import com.thoughtworks.xstream.io.HierarchicalStreamReader;
import com.thoughtworks.xstream.io.HierarchicalStreamWriter;

public class CalibrationCreatorConverter implements Converter {
	@Override
	public void marshal(Object value, HierarchicalStreamWriter writer,
			MarshallingContext context) {
		CalibrationCreator calib = (CalibrationCreator) value;
		String filePath= calib.getVideoFilePath()==null? "": calib.getVideoFilePath();
		writer.startNode("calibrationVideoFilePath");
		writer.setValue( filePath );
		writer.endNode();
		writer.startNode("numCornersHor");
		writer.setValue(Integer.toString(calib.getNumCornersHor()) );
		writer.endNode();
		writer.startNode("numCornersVer");
		writer.setValue(Integer.toString(calib.getNumCornersVer()) );
		writer.endNode();
		writer.startNode("boardsNumber");
		writer.setValue( Integer.toString(calib.getBoardsNumber()) );
		writer.endNode();
		writer.startNode("successes");
		writer.setValue( Integer.toString(calib.getSuccesses().get()) );
		writer.endNode();
		writer.startNode("calibrated");
		writer.setValue(Boolean.toString(calib.isCalibrated()) );
		writer.endNode();
		
		if ( calib.isCalibrated() ) {
			writer.startNode("intrinsic");
			writer.setValue(MatUtils.matToJson(calib.getIntrinsicMat()) );
			writer.endNode();
			writer.startNode("distcoeffs");
			writer.setValue(MatUtils.matToJson(calib.getDistorsionMat()) );
			writer.endNode();
		}
		
	}

	@Override
	public Object unmarshal(HierarchicalStreamReader reader,
			UnmarshallingContext context) 
	{
		//Mat intrinsic = new Mat(3, 3, CvType.CV_32FC1);
		//Mat distcoeffs = new Mat();
		CalibrationCreator calib = new CalibrationCreator();

		while (reader.hasMoreChildren()) {
			reader.moveDown();
		    if ("intrinsic".equals(reader.getNodeName()) ) {
		    	calib.setIntrinsicMat(MatUtils.matFromJson(reader.getValue()) );
		    }
		    if ("distcoeffs".equals(reader.getNodeName()) ) {
		    	calib.setDistorsionMat( MatUtils.matFromJson(reader.getValue()) );
		    }
		    if ("calibrated".equals(reader.getNodeName()) ) {
		    	calib.setCalibrated( Boolean.parseBoolean(reader.getValue()) );
		    }
		    if ("numCornersHor".equals(reader.getNodeName()) ) {
		    	calib.setNumCornersHor( Integer.parseInt(reader.getValue()) );
		    }
		    if ("numCornersVer".equals(reader.getNodeName()) ) {
		    	calib.setNumCornersVer(Integer.parseInt(reader.getValue()) );
		    }
		    if ("boardsNumber".equals(reader.getNodeName()) ) {
		    	calib.setBoardsNumber(Integer.parseInt(reader.getValue()) );
		    }
		    if ("successes".equals(reader.getNodeName()) ) {
		    	calib.setSuccesses(Integer.parseInt( reader.getValue()) );
		    }
		    if ("calibrationVideoFilePath".equals(reader.getNodeName()) ) {
		    	calib.setVideoFilePath( reader.getValue());
		    }
			reader.moveUp();
		}
		
	    return calib;
	}

	@Override
	public boolean canConvert(Class clazz) {
		return clazz.equals(CalibrationCreator.class);
	}
}
