package ar.uba.fi.dtrinchero.tesis.services;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class ExportService {

    public void exportToCsv(String pathToFile) throws IOException {
        List<List<String>> rows = Arrays.asList(
            Arrays.asList("Jean", "author", "Java"),
            Arrays.asList("David", "editor", "Python"),
            Arrays.asList("Scott", "editor", "Node.js")
        );

        FileWriter csvWriter = new FileWriter(pathToFile);

        for (List<String> rowData : rows) {
            csvWriter.append(String.join(",", rowData));
            csvWriter.append("\n");
        }

        csvWriter.flush();
        csvWriter.close();
    }
}