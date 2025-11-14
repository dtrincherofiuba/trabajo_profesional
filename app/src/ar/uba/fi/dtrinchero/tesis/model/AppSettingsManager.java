package ar.uba.fi.dtrinchero.tesis.model;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Optional;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.XStreamException;
import com.thoughtworks.xstream.annotations.XStreamOmitField;
import com.thoughtworks.xstream.security.AnyTypePermission;

import ar.uba.fi.dtrinchero.tesis.model.domain.Project.CameraType;
import ar.uba.fi.dtrinchero.tesis.persistance.converter.CalibrationCreatorConverter;
import ar.uba.fi.dtrinchero.tesis.persistance.converter.CalibrationParamsConverter;
import ar.uba.fi.dtrinchero.tesis.persistance.converter.EmptyConverter;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationCreator;
import ar.uba.fi.tesis.lib.model.pipelinefilters.CalibrationParams;

public class AppSettingsManager {
    
    @XStreamOmitField
    private static AppSettingsManager instance;
    
    @XStreamOmitField
    private File file;

    private HashMap<CameraType, CalibrationParams> cameraParams;


    // Private constructor to prevent instantiation
    private AppSettingsManager() {
        cameraParams = new HashMap<>();
        loadFile();
        loadSettings();
    }

    // Public method to provide access to the instance
    public static synchronized AppSettingsManager getInstance() {
        if (instance == null) {
            instance = new AppSettingsManager();
        }
        return instance;
    }

    private void loadFile() {
        if (file == null) {
            String userDir = System.getProperty("user.dir"); // Get the current working directory
            String filePath = userDir + File.separator + "settings.conf";
        
            file = new File(filePath);
        }
    }

    private XStream initXStream() {
        XStream xStream = new XStream();
        xStream.addPermission(AnyTypePermission.ANY); // Permite cualquier tipo
        xStream.autodetectAnnotations(true);
        xStream.registerConverter(new CalibrationParamsConverter());

        return xStream;
    }
 
    // Load settings from the file
    private void loadSettings() {
        if(file.exists()) {
            XStream xStream = initXStream();

            AppSettingsManager temp = (AppSettingsManager) xStream.fromXML(file);
            cameraParams.clear();

            for (CameraType key : temp.cameraParams.keySet()) {
                cameraParams.put(key, temp.cameraParams.get(key));
            }
        }
    }

    // Save settings to the file
    public void saveSettings() {
        OutputStream outputStream;
		OutputStreamWriter writer;

        try {
			outputStream = new FileOutputStream(file);
			writer = new OutputStreamWriter(outputStream, Charset.forName("UTF-8"));
			
			XStream xStream = initXStream();

            xStream.toXML(this, outputStream);
			
			outputStream.close();
			writer.close();
			
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
        
    }

    public void addCameraSettings(CalibrationParams settings, CameraType type) {
        cameraParams.put(type, settings);
    }

    public Optional<CalibrationParams> findCalibrationParams(CameraType type) {
        return Optional.ofNullable(cameraParams.get(type));
    }
}