package pt.estg.lsirc.footballsim.impl.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.ppstudios.footballmanager.api.contracts.player.IPlayer;
import com.ppstudios.footballmanager.api.contracts.player.IPlayerPosition;
import com.ppstudios.footballmanager.api.contracts.player.PreferredFoot;
import com.ppstudios.footballmanager.api.contracts.team.IClub;
import pt.estg.lsirc.footballsim.impl.player.PlayerImpl;
import pt.estg.lsirc.footballsim.impl.player.PlayerPositionImpl;
import pt.estg.lsirc.footballsim.impl.player.PlayerPositionType;
import pt.estg.lsirc.footballsim.impl.team.ClubImpl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Random;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Handles loading game data, like clubs and players, from JSON files.
 * This importer reads structured data from the application's resources directory,
 * converting JSON objects into game model instances such as {@link IClub} and {@link IPlayer}.
 * It also maps club codes to specific player file names.
 */
public class JsonDataImporter {

    /**
     * The base path within the resources directory where game data files are located.
     */
    private String resourcesBasePath;
    /**
     * A {@link DateTimeFormatter} used for parsing date strings (ex., player birth dates)
     * in {@code YYYY-MM-DD} format.
     */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    /**
     * A {@link Random} instance, not currently used but available for generating random data.
     */
    private static final Random random = new Random();

    /**
     * Creates a new {@code JsonDataImporter} using the specified base path for resources.
     * This path should point to the directory within the {@code resources} folder where
     * JSON data files (ex., {@code clubs.json} or {@code players/team.json}) are stored.
     * The constructor ensures the path ends with a slash for consistent file access.
     *
     * @param resourcesRootPath The root directory path within the application's resources
     *                          (ex, "files/", "data/").
     */
    public JsonDataImporter(String resourcesRootPath) {
        this.resourcesBasePath = resourcesRootPath.endsWith("/") ? resourcesRootPath : resourcesRootPath + "/";
    }

    /**
     * Reads the content of a specified file from the application's resources and returns it as a string.
     * This method is essential for accessing JSON files bundled with the application.
     *
     * @param relativeFilePath The path to the file relative to {@code resourcesBasePath}
     *                         (ex., {@code clubs.json}, {@code players/Benfica.json}).
     * @return The entire content of the file as a {@link String}.
     * @throws IOException If the file cannot be found, accessed, or read.
     */
    private String readFileFromResourcesAsString(String relativeFilePath) throws IOException {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcesBasePath + relativeFilePath)) {
            if (is == null) {
                throw new IOException("Recurso não encontrado: " + resourcesBasePath + relativeFilePath +
                        ". Verifique se o caminho está correto e se o ficheiro existe na pasta resources/" + resourcesBasePath);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Loads club data from a specified JSON file.
     * This method reads the JSON array of clubs, parses information, and creates {@link ClubImpl} objects.
     * It handles {@link IOException} for file reading errors and {@link JSONException} for invalid JSON.
     *
     * @param clubsFileName The name of the JSON file containing club data (ex., {@code clubs.json}).
     *                      This file should be in the configured {@code resourcesBasePath}.
     * @return An array of {@link IClub} objects representing the loaded clubs,
     *         or an empty array if an error occurs or no clubs are found.
     */
    public IClub[] loadClubs(String clubsFileName) {
        try {
            String jsonText = readFileFromResourcesAsString(clubsFileName);
            JSONArray clubsJsonArray = new JSONArray(jsonText);
            IClub[] clubsArray = new IClub[clubsJsonArray.length()];

            for (int i = 0; i < clubsJsonArray.length(); i++) {
                JSONObject clubJson = clubsJsonArray.getJSONObject(i);
                String name = clubJson.getString("name");
                String code = clubJson.getString("code");
                String country = clubJson.getString("country");
                int founded = clubJson.getInt("founded");
                String stadium = clubJson.getString("stadium");
                String logo = clubJson.getString("logo");

                clubsArray[i] = new ClubImpl(name, code, country, founded, stadium, logo);
            }
            return clubsArray;

        } catch (IOException e) {
            System.err.println("Erro ao ler o ficheiro de clubes: " + clubsBasePath() + clubsFileName + " - " + e.getMessage());
        } catch (JSONException e) {
            System.err.println("Erro ao fazer parse do JSON de clubes (" + clubsFileName + "): " + e.getMessage());
        }
        return new IClub[0];
    }

    /**
     * Returns the configured base path for resources. This helper method is used internally for consistent path concatenation.
     *
     * @return The base path string for resources.
     */
    private String clubsBasePath() {
        return resourcesBasePath;
    }

    /**
     * Loads player data from a specified JSON file and adds them to a given club.
     * This method expects player data under a {@code "squad"} or {@code "plantel"} key.
     * It parses player attributes, creates {@link PlayerImpl} objects, and adds them to the {@link IClub}.
     * It handles parsing errors like invalid birth dates or preferred foot values by logging warnings or using defaults.
     *
     * @param club           The {@link IClub} to which the loaded players will be added.
     * @param playerFileName The name of the JSON file containing players for this club.
     *                       This file should be in the configured {@code resourcesBasePath}.
     */
    public void loadPlayersForClub(IClub club, String playerFileName) {
        if (club == null) {
            System.err.println("Clube é nulo. Não é possível carregar jogadores.");
            return;
        }
        if (playerFileName == null || playerFileName.trim().isEmpty()){
            System.err.println("Nome do ficheiro de jogadores inválido para o clube: " + club.getName());
            return;
        }
        try {
            String jsonText = readFileFromResourcesAsString(playerFileName);
            JSONObject rootJson = new JSONObject(jsonText);
            JSONArray playersJsonArray;

            // Check for both 'squad' and 'plantel' keys for player arrays
            if (rootJson.has("squad")) {
                playersJsonArray = rootJson.getJSONArray("squad");
            } else if (rootJson.has("plantel")) {
                playersJsonArray = rootJson.getJSONArray("plantel");
            } else {
                System.err.println("Chave 'squad' ou 'plantel' não encontrada em " + playerFileName);
                return;
            }

            for (int i = 0; i < playersJsonArray.length(); i++) {
                JSONObject playerJson = playersJsonArray.getJSONObject(i);
                String name = playerJson.getString("name");
                LocalDate birthDate = null;
                if (playerJson.has("birthDate") && !playerJson.isNull("birthDate")) {
                    try {
                        birthDate = LocalDate.parse(playerJson.getString("birthDate"), DATE_FORMATTER);
                    } catch (DateTimeParseException e) {
                        System.err.println("Data de nascimento inválida para " + name + ": " + playerJson.getString("birthDate") + ". Definindo como nulo.");
                    }
                }
                String nationality = playerJson.getString("nationality");
                String basePositionStr = playerJson.getString("basePosition");

                PlayerPositionType positionType = PlayerPositionType.fromString(basePositionStr);
                IPlayerPosition position = new PlayerPositionImpl(positionType);

                String photo = playerJson.optString("photo", "default_photo.png"); // Optional field with default
                int number = playerJson.getInt("number");

                PlayerImpl player = new PlayerImpl(name, birthDate, nationality, position, photo, number);

                // Set optional attributes if present in JSON
                if (playerJson.has("height")) player.setHeight((float)playerJson.optDouble("height", player.getHeight()));
                if (playerJson.has("weight")) player.setWeight((float)playerJson.optDouble("weight", player.getWeight()));
                if (playerJson.has("preferredFoot")) {
                    try {
                        player.setPreferredFoot(PreferredFoot.fromString(playerJson.getString("preferredFoot")));
                    } catch (IllegalArgumentException e) {
                        System.err.println("Pé preferido inválido para " + name + ": " + playerJson.getString("preferredFoot") + ". Usando default.");
                    }
                }
                club.addPlayer(player);
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler ficheiro de jogadores '" + playerFileName + "' para o clube " + club.getName() + ": " + e.getMessage());
        } catch (JSONException e) {
            System.err.println("Erro ao fazer parse do JSON de jogadores para " + club.getName() + " (ficheiro: " + playerFileName + "): " + e.getMessage());
        }
    }

    /**
     * Determines the relative path to the JSON file containing player data for a given club.
     * It uses the club's code to map to a specific player data file,
     * providing a simple mapping for known clubs and a generic fallback.
     *
     * @param club The {@link IClub} to find the player data file for.
     * @return The relative file path (ex., {@code players/Benfica.json}), or {@code null}
     *         if the club object or its code is invalid.
     */
    public String getPlayerFileNameForClub(IClub club) {
        if (club == null || club.getCode() == null || club.getCode().trim().isEmpty()) {
            return null;
        }
        String code = club.getCode().toUpperCase();
        switch (code) {
            case "SLB":
                return "players/Benfica.json";
            case "FCP":
                return "players/Porto.json";
            // Add more player files here as needed
            // case "SCP":
            //     return "players/Sporting.json";
            default:
                // Fallback for unknown club codes, assuming a file named "CODE.json" exists
                System.err.println("Aviso: Mapeamento de ficheiro de jogadores não encontrado para o código de clube: " + code +
                        ". Tentando nome de ficheiro genérico: players/" + code + ".json");
                return "players/" + code + ".json";
        }
    }

    /**
     * Main method for testing the {@code JsonDataImporter}.
     * It demonstrates how to load clubs and their player data,
     * printing the loaded information to the console as a basic integrity check.
     *
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        JsonDataImporter importer = new JsonDataImporter("files/");

        System.out.println("A tentar carregar clubes...");
        IClub[] clubs = importer.loadClubs("clubs.json");

        if (clubs != null && clubs.length > 0) {
            System.out.println("Carregados " + clubs.length + " clubes.");
            for (IClub club : clubs) {
                if (club != null) {
                    System.out.println("\nClube: " + club.getName() + " (" + club.getCode() + ")");
                    String playerFileName = importer.getPlayerFileNameForClub(club);
                    if (playerFileName != null) {
                        System.out.println("  A carregar jogadores de: " + playerFileName);
                        importer.loadPlayersForClub(club, playerFileName);
                        System.out.println("  Plantel (" + club.getPlayerCount() + " jogadores):");
                        for (IPlayer p : club.getPlayers()) {
                            if (p != null) System.out.println("    - " + p);
                        }
                    } else {
                        System.out.println("  Não foi possível determinar o ficheiro de jogadores para " + club.getName());
                    }
                }
            }
        } else {
            System.out.println("Nenhum clube carregado. Verifique o caminho e o conteúdo de clubs.json.");
        }
    }
}