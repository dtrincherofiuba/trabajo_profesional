package ar.uba.fi.dtrinchero.tesis.model.domain;

import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map.Entry;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.FrameListener;
import ar.uba.fi.tesis.lib.model.Marker;

public class ExportTaggedJSONListener extends FrameListener {

    private final String pathToFile;
    private int counter = 0;

    public ExportTaggedJSONListener(final String path) {
        pathToFile = path;
    }

    @Override
    public void update(final Frame frame) {
        FileWriter csvWriter = null;
        try {
            csvWriter = new FileWriter(pathToFile, true);
    
            final HashMap<Integer,Marker> taggerMarkers = frame.getTaggedMarkers();

            for (final Entry<Integer,Marker> entry : taggerMarkers.entrySet()) {
                final Marker marker = entry.getValue();

                csvWriter.append("{");
                    csvWriter.append("translateX:"+ marker.getX()+",");
                    csvWriter.append("translateY:"+ marker.getY());
                    csvWriter.append("},");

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