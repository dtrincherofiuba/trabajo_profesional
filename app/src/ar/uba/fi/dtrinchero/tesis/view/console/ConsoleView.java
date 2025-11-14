package ar.uba.fi.dtrinchero.tesis.view.console;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;

import ar.uba.fi.tesis.lib.model.Console;
import ar.uba.fi.tesis.lib.view.View;
import de.jensd.fx.glyphs.GlyphsDude;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;

public class ConsoleView extends View {
    
    @FXML
    private TextArea txtConsole;
    
    @FXML
    private Button btnClear;

    private Console console;
    
    public ConsoleView() {
        btnClear.setGraphic(GlyphsDude.createIcon(FontAwesomeIcon.TRASH));
        console = new Console(txtConsole);

        btnClear.setOnAction(new EventHandler<ActionEvent>() {

            @Override
            public void handle(ActionEvent event) {
                ConsoleView.this.txtConsole.clear();
            }
        });
    }

    public void enableConsole() {
        this.getRoot().setVisible(true);
		System.setOut(new PrintStream(console,true));
    }

    public void disableConsole() {
        this.getRoot().setVisible(false);
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out)));
    }

}
