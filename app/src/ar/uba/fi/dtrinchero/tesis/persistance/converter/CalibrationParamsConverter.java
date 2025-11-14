package ar.uba.fi.dtrinchero.tesis.persistance.converter;

import org.opencv.core.Size;

import com.thoughtworks.xstream.converters.Converter;
import com.thoughtworks.xstream.converters.MarshallingContext;
import com.thoughtworks.xstream.converters.UnmarshallingContext;
import com.thoughtworks.xstream.io.HierarchicalStreamReader;
import com.thoughtworks.xstream.io.HierarchicalStreamWriter;

import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationParams;
import ar.uba.fi.tesis.lib.utils.MatUtils;

public class CalibrationParamsConverter implements Converter {
	@Override
	public void marshal(Object value, HierarchicalStreamWriter writer,
			MarshallingContext context) {
		CalibrationParams calib = (CalibrationParams) value;
		writer.startNode("size_width");
		writer.setValue(Double.toString(calib.getImageSize().width));
		writer.endNode();
		writer.startNode("size_height");
		writer.setValue(Double.toString(calib.getImageSize().height));
		writer.endNode();
		writer.startNode("intrinsic");
		writer.setValue(MatUtils.matToJson(calib.getIntrinsic1()));
		writer.endNode();
		writer.startNode("distcoeffs");
		writer.setValue(MatUtils.matToJson(calib.getDistCoeffs1()));
		writer.endNode();
		writer.startNode("rotation");
		writer.setValue(MatUtils.matToJson(calib.getRMat()));
		writer.endNode();
		writer.startNode("traslation");
		writer.setValue(MatUtils.matToJson(calib.getTMat()));
		writer.endNode();
		writer.startNode("fundamental");
		writer.setValue(MatUtils.matToJson(calib.getFMat()));
		writer.endNode();
		writer.startNode("essential");
		writer.setValue(MatUtils.matToJson(calib.getEMat()));
		writer.endNode();
		writer.startNode("projection");
		writer.setValue(MatUtils.matToJson(calib.getProjectionMat()));
		writer.endNode();
		writer.startNode("R1");
		writer.setValue(MatUtils.matToJson(calib.getR1()));
		writer.endNode();
		writer.startNode("R2");
		writer.setValue(MatUtils.matToJson(calib.getR2()));
		writer.endNode();
		writer.startNode("P1");
		writer.setValue(MatUtils.matToJson(calib.getP1()));
		writer.endNode();
		writer.startNode("P2");
		writer.setValue(MatUtils.matToJson(calib.getP2()));
		writer.endNode();
		writer.startNode("Q");
		writer.setValue(MatUtils.matToJson(calib.getQ()));
		writer.endNode();

		if(calib.getRCruzada() != null && !calib.getRCruzada().empty() ) {
			writer.startNode("rotation_cruzada");
			writer.setValue(MatUtils.matToJson(calib.getRCruzada()) );
			writer.endNode();
		}
		if(calib.getTCruzada() != null && ! calib.getTCruzada().empty() ) {
			writer.startNode("traslation_cruzada");
			writer.setValue(MatUtils.matToJson(calib.getTCruzada()) );
			writer.endNode();
		}
	}

	@Override
	public Object unmarshal(HierarchicalStreamReader reader,
			UnmarshallingContext context) 
	{
		CalibrationParams calib = new CalibrationParams();
		double width = 0, height = 0;
		while (reader.hasMoreChildren()) {
			reader.moveDown();
		    if ("intrinsic".equals(reader.getNodeName()) ) {
		    	calib.setIntrinsic1(MatUtils.matFromJson(reader.getValue()) );
		    }
		    if ("distcoeffs".equals(reader.getNodeName()) ) {
		    	calib.setDistCoeffs1( MatUtils.matFromJson(reader.getValue()) );
		    }
		    if ("rotation".equals(reader.getNodeName()) ) {
		    	calib.setRMat( MatUtils.matFromJson(reader.getValue()) );
		    }
		    if ("traslation".equals(reader.getNodeName()) ) {
		    	calib.setTMat( MatUtils.matFromJson(reader.getValue()) );
		    }
		    if ("fundamental".equals(reader.getNodeName()) ) {
		    	calib.setFMat( MatUtils.matFromJson(reader.getValue()) );
		    }
		    if ("essential".equals(reader.getNodeName()) ) {
		    	calib.setEMat( MatUtils.matFromJson(reader.getValue()) );
		    }
		    if ("projection".equals(reader.getNodeName()) ) {
		    	calib.setProjectionMat( MatUtils.matFromJson(reader.getValue()) );
		    }
		    if ("rotation_cruzada".equals(reader.getNodeName()) ) {
	    		calib.setRCruzada( MatUtils.matFromJson(reader.getValue()) );
		    }
		    if ("traslation_cruzada".equals(reader.getNodeName()) ) {
	    		calib.setTCruzada( MatUtils.matFromJson(reader.getValue()) );
		    }

			if ("R1".equals(reader.getNodeName()) ) {
	    		calib.setR1(MatUtils.matFromJson(reader.getValue()) );
		    }

			if ("R2".equals(reader.getNodeName()) ) {
	    		calib.setR2(MatUtils.matFromJson(reader.getValue()) );
		    }

			if ("P1".equals(reader.getNodeName()) ) {
	    		calib.setP1(MatUtils.matFromJson(reader.getValue()) );
		    }

			if ("P2".equals(reader.getNodeName()) ) {
	    		calib.setP2(MatUtils.matFromJson(reader.getValue()) );
		    }

			if ("Q".equals(reader.getNodeName()) ) {
	    		calib.setQ(MatUtils.matFromJson(reader.getValue()) );
		    }

		    if ("size_width".equals(reader.getNodeName()) ) {
				width = Double.parseDouble(reader.getValue());
		    }
		    if ("size_height".equals(reader.getNodeName()) ) {
				height = Double.parseDouble(reader.getValue());
		    }

		    calib.setImageSize(new Size(width,height));
			reader.moveUp();
		}
		
	    return calib;
	}

	@Override
	public boolean canConvert(Class clazz) {
		return clazz.equals(CalibrationParams.class);
	}
}
