package ar.uba.fi.dtrinchero.tesis.model.domain;

import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.FrameListener;
import ar.uba.fi.tesis.lib.model.Marker;

public class ExportCSVListener extends FrameListener {

    private final String pathToFile;
    private int counter = 0;

    public ExportCSVListener(final String path) {
        pathToFile = path;
    }

    @Override
    public void update(final Frame frame) {
        FileWriter csvWriter = null;
        try {
            csvWriter = new FileWriter(pathToFile, true);
        
        
            final HashMap<Integer,Marker> taggerMarkers = frame.getTaggedMarkers();

            for (final Entry<Integer,Marker> entry : taggerMarkers.entrySet()) {
                final String markerID = entry.getKey().toString();

                csvWriter.append("ID:"+ markerID);
                csvWriter.append("Position:"+ entry.getValue().toString());
                csvWriter.append(",");

            }

            final List<Marker> unTaggerMarkers = frame.getUntaggedMarkers();
            for (final Marker marker: unTaggerMarkers) {
                csvWriter.append("ID:"+ String.valueOf(counter));
                csvWriter.append("Position:"+ marker.toString());
                csvWriter.append(",");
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