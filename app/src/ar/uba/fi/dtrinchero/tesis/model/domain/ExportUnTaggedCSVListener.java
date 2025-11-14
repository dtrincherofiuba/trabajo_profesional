package ar.uba.fi.dtrinchero.tesis.model.domain;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.FrameListener;
import ar.uba.fi.tesis.lib.model.Marker;

public class ExportUnTaggedCSVListener extends FrameListener {

    private final String pathToFile;
    private int counter = 0;

    public ExportUnTaggedCSVListener(final String path) {
        pathToFile = path;
    }

    @Override
    public void update(final Frame frame) {
        FileWriter csvWriter = null;
        try {
            csvWriter = new FileWriter(pathToFile, true);

            final List<Marker> taggerMarkers = frame.getUntaggedMarkers();
            for (final Marker marker: taggerMarkers) {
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