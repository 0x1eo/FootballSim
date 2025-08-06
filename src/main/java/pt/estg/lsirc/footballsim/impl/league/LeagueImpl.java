package pt.estg.lsirc.footballsim.impl.league;

import java.io.IOException;

import com.ppstudios.footballmanager.api.contracts.league.ILeague;
import com.ppstudios.footballmanager.api.contracts.league.ISeason;
import com.ppstudios.footballmanager.api.contracts.league.IStanding;
import com.ppstudios.footballmanager.api.contracts.match.IMatch;
import com.ppstudios.footballmanager.api.contracts.team.ITeam;

// Import org.json for JSON manipulation
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

// Import your ExporterHelper
import pt.estg.lsirc.footballsim.impl.data.ExporterHelper;
import pt.estg.lsirc.footballsim.impl.match.MatchImpl;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * An implementation of the {@link ILeague} interface.
 * This class represents a football league that can contain multiple seasons.
 * It manages a collection of {@link ISeason} objects, allowing for the creation,
 * retrieval, and removal of seasons.
 * The league has a fixed maximum capacity for seasons, defined by {@link #DEFAULT_MAX_SEASONS}.
 * It also supports exporting its data to a JSON file, which can then be used by
 * external tools like an HTML generator.
 *
 * @see ILeague
 * @see ISeason
 */
public class LeagueImpl implements ILeague {

    /**
     * The name of the football league.
     */
    private String name;
    /**
     * An array to store the {@link ISeason} objects belonging to this league.
     * It has a fixed maximum capacity.
     */
    private ISeason[] seasons;
    /**
     * The current number of seasons actively stored in the {@link #seasons} array.
     */
    private int seasonCount;
    /**
     * The default maximum number of seasons that this league can hold.
     * Currently set to 10.
     */
    private static final int DEFAULT_MAX_SEASONS = 10; // Capacidade máxima exemplo para épocas

    /**
     * Creates a new {@code LeagueImpl} with a specified name.
     * Initializes the league with an empty array of seasons, ready for up to {@value #DEFAULT_MAX_SEASONS} seasons.
     *
     * @param name The name of the league. Cannot be {@code null} or empty.
     * @throws IllegalArgumentException If the provided name is {@code null} or empty.
     */
    public LeagueImpl(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome da liga não pode ser nulo ou vazio.");
        }
        this.name = name;
        this.seasons = new ISeason[DEFAULT_MAX_SEASONS];
        this.seasonCount = 0;
    }

    /**
     * {@inheritDoc}
     * @return The name of the league.
     */
    @Override
    public String getName() {
        return this.name;
    }

    /**
     * Adds an existing season to this league.
     * Before adding, it checks if the {@code season} is not {@code null},
     * if the league has capacity (up to {@value #DEFAULT_MAX_SEASONS}),
     * and if a season for the same year already exists.
     * If any condition fails, an error is printed, and the season is not added.
     *
     * @param season The {@link ISeason} object to add.
     * @return {@code true} if the season was successfully added; {@code false} otherwise.
     */
    @Override
    public boolean createSeason(ISeason season) {
        if (season == null) {
            System.err.println("Erro: Não é possível adicionar uma época nula à liga '" + this.name + "'.");
            return false;
        }
        if (this.seasonCount >= this.seasons.length) {
            System.err.println("Erro: A liga '" + this.name + "' atingiu a sua capacidade máxima de épocas. Não é possível adicionar a época " + season.getYear() + ".");
            return false;
        }

        for (int i = 0; i < this.seasonCount; i++) {
            if (this.seasons[i] != null && this.seasons[i].getYear() == season.getYear()) {
                System.err.println("Erro: Já existe uma época para o ano " + season.getYear() + " na liga '" + this.name + "'.");
                return false;
            }
        }

        this.seasons[this.seasonCount++] = season;
        System.out.println("Época " + season.getYear() + " ('" + season.getName() + "') adicionada à liga '" + this.name + "'.");
        return true;
    }

    /**
     * Retrieves a specific season from the league by its year.
     *
     * @param year The year of the season to retrieve.
     * @return The {@link ISeason} for the given year, or {@code null} if not found.
     */
    @Override
    public ISeason getSeason(int year) {
        for (int i = 0; i < this.seasonCount; i++) {
            if (this.seasons[i] != null && this.seasons[i].getYear() == year) {
                return this.seasons[i];
            }
        }
        return null;
    }

    /**
     * Retrieves all seasons currently managed by this league.
     * This method returns a new array of season references
     * to prevent direct external modification of the internal array.
     *
     * @return An array of {@link ISeason} objects. Returns an empty array if no seasons are present.
     */
    @Override
    public ISeason[] getSeasons() {
        ISeason[] currentActiveSeasons = new ISeason[this.seasonCount];
        System.arraycopy(this.seasons, 0, currentActiveSeasons, 0, this.seasonCount);
        return currentActiveSeasons;
    }

    /**
     * Removes a season from the league by its year.
     * If found, the season is removed, and the internal array is compacted.
     * If not found, an error is printed, and {@code null} is returned.
     *
     * @param year The year of the season to remove.
     * @return The {@link ISeason} that was removed, or {@code null} if not found.
     */
    @Override
    public ISeason removeSeason(int year) {
        int foundIndex = -1;
        ISeason removedSeason = null;

        for (int i = 0; i < this.seasonCount; i++) {
            if (this.seasons[i] != null && this.seasons[i].getYear() == year) {
                removedSeason = this.seasons[i];
                foundIndex = i;
                break;
            }
        }

        if (foundIndex != -1) {
            for (int i = foundIndex; i < this.seasonCount - 1; i++) {
                this.seasons[i] = this.seasons[i + 1];
            }
            this.seasons[this.seasonCount - 1] = null;
            this.seasonCount--;
            System.out.println("Época " + year + " removida da liga '" + this.name + "'.");
            return removedSeason;
        } else {
            System.err.println("Erro: Época para o ano " + year + " não encontrada na liga '" + this.name + "'. Não é possível remover.");
            return null;
        }
    }

    /**
     * Converts this {@code LeagueImpl} and data from its primary/current season to a {@link JSONObject}.
     * The primary season for data extraction (matches, classification) is assumed to be the most recently added one..
     *
     * @return A {@link JSONObject} representing the league data.
     * @throws JSONException If an error occurs during JSON object creation.
     */
    public JSONObject toJsonObject() throws JSONException {
        JSONObject leagueJson = new JSONObject();
        leagueJson.put("name", this.name);

        ISeason currentReportingSeason = null;
        if (seasonCount > 0) {
            currentReportingSeason = seasons[seasonCount - 1]; // Get the last added season
        }

        JSONArray matchesArrayJson = new JSONArray();
        JSONArray classificationArrayJson = new JSONArray();

        if (currentReportingSeason != null) {
            // Populate matches from the current reporting season
            for (IMatch match : currentReportingSeason.getMatches()) {
                if (match == null) continue;
                JSONObject matchJson = new JSONObject();
                // Use club NAME for display in the HTML as per LeagueHtmlGenerator example
                matchJson.put("homeTeam", match.getHomeClub() != null ? match.getHomeClub().getName() : "N/A");
                matchJson.put("awayTeam", match.getAwayClub() != null ? match.getAwayClub().getName() : "N/A");

                ITeam homeMatchTeam = match.getHomeTeam(); // Get the ITeam for home
                ITeam awayMatchTeam = match.getAwayTeam(); // Get the ITeam for away

                matchJson.put("homeFormation", (homeMatchTeam != null && homeMatchTeam.getFormation() != null) ? homeMatchTeam.getFormation().getDisplayName() : "N/A");
                matchJson.put("awayFormation", (awayMatchTeam != null && awayMatchTeam.getFormation() != null) ? awayMatchTeam.getFormation().getDisplayName() : "N/A");
                matchJson.put("played", match.isPlayed());

                if (match.isPlayed() && match instanceof MatchImpl) {
                    MatchImpl mImpl = (MatchImpl) match;
                    matchJson.put("result", mImpl.getHomeScore() + " - " + mImpl.getAwayScore());
                }
                matchesArrayJson.put(matchJson);
            }

            // Populate classification from the current reporting season
            for (IStanding standing : currentReportingSeason.getLeagueStandings()) {
                if (standing == null || standing.getTeam() == null || standing.getTeam().getClub() == null) continue;
                JSONObject standingJson = new JSONObject();
                // Use club NAME for display
                standingJson.put("team", standing.getTeam().getClub().getName());
                standingJson.put("points", standing.getPoints());
                standingJson.put("wins", standing.getWins());
                standingJson.put("draws", standing.getDraws());
                standingJson.put("losses", standing.getLosses());
                standingJson.put("gf", standing.getGoalScored()); // Goals For
                standingJson.put("ga", standing.getGoalsConceded()); // Goals Against
                standingJson.put("gd", standing.getGoalDifference()); // Goal Difference
                classificationArrayJson.put(standingJson);
            }
        }

        leagueJson.put("matches", matchesArrayJson);
        leagueJson.put("classification", classificationArrayJson);

        return leagueJson;
    }


    /**
     * Exports the league's data to a specified JSON file.
     * The data primarily includes the league name and details (matches, standings)
     * from its most recently added season.
     *
     * @param filename The desired name for the JSON output file (ex., "my_league_data.json").
     * @throws IOException If an I/O error occurs during file writing.
     * @throws JSONException If there's an error creating the JSON object.
     * @throws IllegalArgumentException If the filename is null or empty.
     */
    public void exportToJsonFile(String filename) throws IOException, JSONException {
        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException("Filename for JSON export cannot be null or empty.");
        }
        JSONObject leagueJson = this.toJsonObject();
        ExporterHelper.exportToFile(leagueJson, filename);
        System.out.println("Dados da Liga '" + name + "' exportados para: " + filename);
    }

    /**
     * {@inheritDoc}
     * This implementation converts the league and its primary season's data to JSON
     * and saves it to a file named after the league (ex., "My_League_league_data.json").
     * This JSON file can then be used as input for {@code LeagueHtmlGenerator}.
     *
     * @throws IOException If an I/O error occurs during file writing or JSON generation.
     */
    @Override
    public void exportToJson() throws IOException {
        try {
            // Sanitize the league name to create a valid filename
            String sanitizedLeagueName = this.name.replaceAll("[^a-zA-Z0-9.-]", "_");
            String defaultFilename = sanitizedLeagueName + "_league_data.json";
            exportToJsonFile(defaultFilename);
        } catch (JSONException e) {
            System.err.println("Erro ao gerar JSON para a liga: " + e.getMessage());
            throw new IOException("Falha ao gerar JSON para a liga: " + e.getMessage(), e);
        }
    }
}