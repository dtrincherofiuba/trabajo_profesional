package ar.uba.fi.dtrinchero.tesis.model.domain;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.FrameListener;
import ar.uba.fi.tesis.lib.model.Marker;

public class ExportJSONListener extends FrameListener {

    private final String pathToFile;
    private int counter = 0;

    public ExportJSONListener(final String path) {
        pathToFile = path;
    }

    @Override
    public void update(final Frame frame) {
        FileWriter csvWriter = null;
        try {
            csvWriter = new FileWriter(pathToFile, true);
    
            final List<Marker> unTaggerMarkers = frame.getUntaggedMarkers();
            //int i = 0;
            for (final Marker marker: unTaggerMarkers) {
                //if(i%2 != 0) {
                    csvWriter.append("{");
                    csvWriter.append("translateX:"+ marker.getX()+",");
                    csvWriter.append("translateY:"+ marker.getY());
                    csvWriter.append("},");
                //}
                //i++;
                counter++;
            }
            
            csvWriter.append("\n");
            csvWriter.flush();
            csvWriter.close();
        } catch (final IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
    
}