package pt.estg.lsirc.footballsim.impl.data;

import org.json.JSONObject;
import java.io.FileWriter;
import java.io.IOException;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * A utility class for exporting JSON data.
 * It provides static methods to convert a {@link JSONObject} to a formatted
 * string or write it directly to a specified file.
 */
public class ExporterHelper {

    /**
     * Converts a {@link JSONObject} into a human-readable, indented string (4 spaces).
     * If the input {@code jsonObject} is {@code null}, returns {@code "{}"}.
     *
     * @param jsonObject The {@link JSONObject} to convert.
     * @return A formatted string of the {@link JSONObject}, or {@code "{}"} if null.
     */
    public static String exportToString(JSONObject jsonObject) {
        if (jsonObject == null) {
            return "{}";
        }
        return jsonObject.toString(4); // Indent with 4 spaces for readability
    }

    /**
     * Exports a {@link JSONObject} to a specified file, formatted with 4 spaces indentation.
     * This method overwrites existing files.
     *
     * @param jsonObject The {@link JSONObject} to write.
     * @param filePath   The path to the file (ex., {@code "output.json"}).
     * @throws IOException If an I/O error occurs during the file writing process.
     * @throws IllegalArgumentException If {@code jsonObject} is {@code null}, or if
     *                                  {@code filePath} is {@code null} or empty.
     */
    public static void exportToFile(JSONObject jsonObject, String filePath) throws IOException {
        if (jsonObject == null) {
            throw new IllegalArgumentException("JSONObject cannot be null for file export.");
        }
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path cannot be null or empty.");
        }
        try (FileWriter file = new FileWriter(filePath)) {
            file.write(jsonObject.toString(4)); // Indent with 4 spaces
            file.flush(); // Ensure all buffered data is written to the file
        }
    }
}