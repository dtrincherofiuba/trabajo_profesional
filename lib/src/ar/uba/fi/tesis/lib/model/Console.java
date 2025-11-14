package ar.uba.fi.tesis.lib.model;

import java.io.IOException;
import java.io.OutputStream;

import ar.uba.fi.tesis.lib.Settings;
import javafx.application.Platform;
import javafx.scene.control.TextArea;

public class Console extends OutputStream {

    private TextArea output;

    public Console(TextArea ta)
    {
        this.output = ta;
    }

    @Override
    public void write(int i) throws IOException
    {
        Platform.runLater(new Runnable() {
            public void run() {
                output.appendText(String.valueOf((char) i));
            }
        });
    }

    public static void log(String message) {
        if(Settings.instance.DEBUG)
            System.out.println(message);
    }

}
