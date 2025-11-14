package ar.uba.fi.dtrinchero.tesis.model.domain;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.model.Frame;
import ar.uba.fi.tesis.lib.model.IEventListener;
import ar.uba.fi.tesis.lib.model.Marker;
import ar.uba.fi.tesis.lib.model.Marker.MarkerName;
import ar.uba.fi.tesis.lib.model.tracker.Tracker;

public class ExportJSONOnFinishEvent implements IEventListener {

    private final String filePath;
    private final String fileName;

    private final Tracker tracker;

    public ExportJSONOnFinishEvent(final String filePath, String fileName, Tracker tracker) {
        this.filePath = filePath;
        this.fileName = fileName;
        this.tracker = tracker;
    }

    @Override
    public void handleEvent() {
        FileWriter csvWriter = null;
        try {
            Console.log("Exportando archivo ... ");
    
            //Creo un mapa con clave ID del marcador y valor una lista de marcadores de todos los cuadros
            HashMap<Integer,List<Marker>> allMarkers = new HashMap<Integer,List<Marker>>();

            //Para cada cuadro, tomos los marcadores taggeados
            //y los agrego al mapa
            for(Frame frame : tracker.getProcessedFrames()) {
                final HashMap<Integer,Marker> frameMarkers = frame.getTaggedMarkers();
                for (Integer ID : frameMarkers.keySet()) {
                    List<Marker> tmpList = new ArrayList<Marker>();
                    if(allMarkers.containsKey(ID))
                        tmpList = allMarkers.get(ID);

                    tmpList.add(frameMarkers.get(ID));

                    allMarkers.put(ID, tmpList);
                }
            }
            
            //Para cada ID de marcador exporto los valores x,y
            for(Integer id : allMarkers.keySet()){
                String markerName = (MarkerName.values()[id]).toString().toLowerCase();
                String fullName = filePath + File.separator +"marker_"+markerName+"_"+fileName;
                Console.log("File: " + fullName);

                csvWriter = new FileWriter(fullName);

                csvWriter.append("/* MARCADOR "+  markerName +  "*/ ");
                csvWriter.append("\n");
                csvWriter.append("var data_"+id+"= [");


                for(Marker marker : allMarkers.get(id)) {
                    csvWriter.append("{");
                    csvWriter.append("'translateX':"+ marker.getX()+",");
                    csvWriter.append("'translateY':"+ marker.getY());
                    csvWriter.append("},");
                    csvWriter.append("\n");
                }

                csvWriter.append("]; \n");
                csvWriter.flush();
                csvWriter.close();
            }

            Console.log("Archivo exportado ... ");

        } catch (final IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

}