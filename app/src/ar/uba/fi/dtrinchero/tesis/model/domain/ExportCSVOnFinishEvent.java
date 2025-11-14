package ar.uba.fi.dtrinchero.tesis.model.domain;

import java.io.File;
import java.io.FileWriter;
import java.io.FilenameFilter;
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

public class ExportCSVOnFinishEvent implements IEventListener {

    private final String filePath;
    private final String fileName;

    private final Tracker tracker;
    private VideoTrack videoTrack;

    public ExportCSVOnFinishEvent(final String filePath, String fileName, Tracker tracker) {
        this.filePath = filePath;
        this.fileName = fileName;
        this.tracker = tracker;
        boolean madedir = true;
        File dir = new File(filePath);
        if(!dir.exists()) { 
            Console.log("no existe el directorio.");
        	madedir = dir.mkdirs();
    	}

        Console.log("directorio archivos creado:" + madedir);

    }
    
    public ExportCSVOnFinishEvent(final String filePath, String fileName, Tracker tracker, VideoTrack track) {
        this(filePath, fileName, tracker);
        this.videoTrack = track;
        
        //limpio directorio de procesado para un reproceso..
        String trackName = track.getName();
        File dir = new File(filePath);
        FilenameFilter fileFilter = new FilenameFilter() {
            @Override
            public boolean accept(File dir, String name) {
                return name.contains(trackName); //filtro viejos archivos procesados para este track.
            }
        };
        String[] oldFilesToRemove = dir.list(fileFilter);
        for (String oldFile : oldFilesToRemove) {
        	Console.log("file to remove: " + oldFile);
            File file = new File(dir, oldFile);
            file.delete();
        }
        track.clearProcessedFiles();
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
                    if(ID != Marker.MarkerName.IGNORAR.ordinal()) {
                        List<Marker> tmpList = new ArrayList<Marker>();
                        if(allMarkers.containsKey(ID))
                            tmpList = allMarkers.get(ID);

                        tmpList.add(frameMarkers.get(ID));

                        allMarkers.put(ID, tmpList);
                    }
                }
            }
            
            //Para cada ID de marcador exporto los valores x,y
            for(Integer id : allMarkers.keySet()){
                String markerName = (MarkerName.values()[id]).toString().toLowerCase();
                String fullName = filePath + File.separator +"marker_"+markerName+"__"+fileName;
                
                if(this.videoTrack != null) {
                    // nombre de marcadores: '<trackname>_<markername>__<name>.csv'
                    // ¿agregamos subcarpeta segun nombre proyecto procesado? 
                    videoTrack.addProcessedFile(fullName);
                }
                
                Console.log("File: " + fullName);
                
                csvWriter = new FileWriter(fullName);
                
                for(Marker marker : allMarkers.get(id)) {
                	
                    csvWriter.append(marker.getX()+",");
                    csvWriter.append(marker.getY().toString()+",");
                    csvWriter.append(marker.getEmulated().toString());
                    csvWriter.append("\n");
                }

                csvWriter.flush();
                csvWriter.close();
            }

            Console.log("Archivos exportados ... ");

        } catch (final IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

}