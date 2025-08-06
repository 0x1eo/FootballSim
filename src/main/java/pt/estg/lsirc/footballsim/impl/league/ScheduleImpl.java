package pt.estg.lsirc.footballsim.impl.league; // Ensure this is the EXACT package

import com.ppstudios.footballmanager.api.contracts.league.ISchedule;
import com.ppstudios.footballmanager.api.contracts.match.IMatch;
import com.ppstudios.footballmanager.api.contracts.team.IClub;
import com.ppstudios.footballmanager.api.contracts.team.ITeam;
import org.json.JSONException;
import pt.estg.lsirc.footballsim.impl.data.ExporterHelper;
import pt.estg.lsirc.footballsim.impl.match.MatchImpl;
import pt.estg.lsirc.footballsim.util.ArrayUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Implements the {@link ISchedule} interface.
 * Manages the full schedule of matches for a football season.
 * It stores matches in an array, organized by rounds, and provides methods to get matches for specific rounds or teams.
 * The schedule can dynamically resize its capacity to accommodate more matches if needed.
 * It also supports exporting data to JSON.
 *
 * @see ISchedule
 * @see IMatch
 * @see MatchImpl
 */
public class ScheduleImpl implements ISchedule {
    /**
     * The internal array storing all matches.
     */
    private IMatch[] matches;
    /**
     * The current number of matches stored in the {@link #matches} array.
     */
    private int matchCount;
    /**
     * The total number of configured rounds for this schedule. Can be 0.
     */
    private int numberOfRounds;
    /**
     * An estimate for default capacity growth, about 10 matches per round.
     */
    private static final int DEFAULT_MATCH_CAPACITY_PER_ROUND_ESTIMATE = 10;
    /**
     * The minimum initial capacity for the internal matches array.
     */
    private static final int MINIMUM_CAPACITY = 20;

    /**
     * Creates a new {@code ScheduleImpl} with an initial number of rounds.
     * The internal match array is initialized with capacity based on this number of rounds.
     * If {@code numberOfRounds} is zero or negative, it defaults to a capacity defined by {@link #MINIMUM_CAPACITY}.
     *
     * @param numberOfRounds The total number of expected rounds.
     */
    public ScheduleImpl(int numberOfRounds) {
        // It's valid for numberOfRounds to be 0 initially,
        // which means the schedule is empty but ready to be populated.
        if (numberOfRounds < 0) {
            this.numberOfRounds = 0;
        } else {
            this.numberOfRounds = numberOfRounds;
        }
        // Ensure a reasonable base capacity even if numberOfRounds is 0 or small
        int initialCapacity = Math.max(this.numberOfRounds * DEFAULT_MATCH_CAPACITY_PER_ROUND_ESTIMATE, MINIMUM_CAPACITY);
        this.matches = new IMatch[initialCapacity];
        this.matchCount = 0;
    }

    /**
     * Creates a new {@code ScheduleImpl} with zero initial rounds.
     * This calls {@link #ScheduleImpl(int)} with 0 rounds, creating an empty schedule ready for population.
     */
    public ScheduleImpl() {
        this(0); // Calls the constructor with int, defaulting to 0 rounds initially
    }

    /**
     * Adds a match to the schedule.
     * If capacity is reached, the array dynamically resizes.
     * A warning is issued if a match is added for a round exceeding the configured total rounds.
     *
     * @param match The {@link IMatch} to add. Cannot be {@code null}.
     * @throws IllegalArgumentException If the provided {@code match} is {@code null}.
     */
    public void addMatch(IMatch match) {
        if (match == null) {
            throw new IllegalArgumentException("Match cannot be null.");
        }
        if (match.getRound() > this.numberOfRounds && this.numberOfRounds > 0) {
            System.err.println("Warning: Adding match for round " + match.getRound() +
                    " which exceeds schedule's max rounds " + this.numberOfRounds);
        }
        // Check if resize needed
        if (matchCount == matches.length) {
            // Grow the array by an amount that can accommodate several more rounds
            IMatch[] newArray = new IMatch[matches.length + DEFAULT_MATCH_CAPACITY_PER_ROUND_ESTIMATE * 5];
            System.arraycopy(matches, 0, newArray, 0, matches.length);
            matches = newArray;
        }
        matches[matchCount++] = match;
    }

    /**
     * Clears all matches from the schedule.
     * This resets the internal array to its initial capacity and sets {@code matchCount} to zero, emptying the schedule.
     */
    public void clearMatches() {
        int initialCapacity = (this.numberOfRounds > 0) ?
                Math.max(this.numberOfRounds * DEFAULT_MATCH_CAPACITY_PER_ROUND_ESTIMATE, MINIMUM_CAPACITY) :
                MINIMUM_CAPACITY;
        this.matches = new IMatch[initialCapacity];
        this.matchCount = 0;
    }

    /**
     * {@inheritDoc}
     * Retrieves all matches for a specific round.
     * If the round number is invalid or exceeds total configured rounds, an empty array is returned.
     *
     * @param round The round number.
     * @return An array of {@link IMatch} objects for the round. Returns an empty array if no matches are found or the round is invalid.
     */
    @Override
    public IMatch[] getMatchesForRound(int round) {
        if (round < 1 || (this.numberOfRounds > 0 && round > this.numberOfRounds)) {
            return new IMatch[0];
        }
        if (matchCount == 0) {
            return new IMatch[0];
        }
        IMatch[] roundMatchesTemp = new IMatch[matchCount]; // Temporary array, potentially larger than needed
        int count = 0;
        for (int i = 0; i < matchCount; i++) {
            if (matches[i] != null && matches[i].getRound() == round) {
                roundMatchesTemp[count++] = matches[i];
            }
        }
        // Use ArrayUtils to return a correctly sized copy
        return ArrayUtils.copyOfMatches(roundMatchesTemp, count);
    }

    /**
     * {@inheritDoc}
     * Retrieves all matches involving a specific team.
     *
     * @param team The {@link ITeam} to retrieve matches for. Cannot be {@code null}.
     * @return An array of {@link IMatch} objects for the team. Returns an empty array if no matches are found or the team is invalid.
     * @throws IllegalArgumentException If the provided {@code team} is {@code null}.
     */
    @Override
    public IMatch[] getMatchesForTeam(ITeam team) {
        if (team == null) throw new IllegalArgumentException("Team cannot be null.");
        if (matchCount == 0) return new IMatch[0];

        IClub targetClub = team.getClub();
        if (targetClub == null) return new IMatch[0]; // If the team has no associated club, it cannot be in matches

        IMatch[] teamMatchesTemp = new IMatch[matchCount]; // Temporary array
        int count = 0;
        for (int i = 0; i < matchCount; i++) {
            if (matches[i] != null &&
                    ((matches[i].getHomeClub() != null && matches[i].getHomeClub().equals(targetClub)) ||
                            (matches[i].getAwayClub() != null && matches[i].getAwayClub().equals(targetClub)))) {
                teamMatchesTemp[count++] = matches[i];
            }
        }
        return ArrayUtils.copyOfMatches(teamMatchesTemp, count);
    }

    /**
     * {@inheritDoc}
     * Returns the total number of configured rounds for this schedule.
     *
     * @return The number of rounds.
     */
    @Override
    public int getNumberOfRounds() {
        return numberOfRounds;
    }

    /**
     * {@inheritDoc}
     * Returns an array containing all matches in the schedule.
     * A new array is created to prevent external modification of the internal array.
     *
     * @return An array of all {@link IMatch} objects. Returns an empty array if the schedule is empty.
     */
    @Override
    public IMatch[] getAllMatches() {
        if (matchCount == 0) {
            return new IMatch[0];
        }
        return ArrayUtils.copyOfMatches(matches, matchCount);
    }

    /**
     * {@inheritDoc}
     * Sets the specific {@link ITeam} (with its formation and players) for a club in matches during a given round.
     * It iterates through all matches of the round and updates the relevant home or away team.
     *
     * @param team  The {@link ITeam} to set for the club. Cannot be {@code null}.
     * @param round The round number to apply this team setup.
     * @throws IllegalArgumentException If {@code team} is {@code null}.
     * @throws IllegalStateException If the round is invalid or no matches are found.
     */
    @Override
    public void setTeam(ITeam team, int round) {
        if (team == null) throw new IllegalArgumentException("Team cannot be null.");
        if (round < 1 || (this.numberOfRounds > 0 && round > this.numberOfRounds)) {
            System.err.println("ISchedule.setTeam: Invalid round " + round);
            return;
        }
        if (matchCount == 0) {
            System.err.println("ISchedule.setTeam: Schedule has no matches.");
            return;
        }
        if (team.getClub() == null) {
            System.err.println("ISchedule.setTeam: Provided ITeam has no associated IClub.");
            return;
        }
        boolean teamSetInMatch = false;
        for(int i = 0; i < matchCount; i++) {
            IMatch currentMatch = matches[i];
            if (currentMatch != null && currentMatch.getRound() == round) {
                // Check if the current match involves the club associated with the provided team
                if (currentMatch.getHomeClub() != null && currentMatch.getHomeClub().equals(team.getClub())) {
                    currentMatch.setTeam(team); // Set the provided team as the home team's setup for this match
                    teamSetInMatch = true;
                } else if (currentMatch.getAwayClub() != null && currentMatch.getAwayClub().equals(team.getClub())) {
                    currentMatch.setTeam(team); // Set the provided team as the away team's setup for this match
                    teamSetInMatch = true;
                }
            }
        }
        if (!teamSetInMatch) {
            System.err.println("ISchedule.setTeam: No match found for club " + team.getClub().getCode() + " in round " + round + " to set team/squad.");
        }
    }

    /**
     * {@inheritDoc}
     * Exports the entire schedule data (including all matches) to the {@code schedule_data.json} file.
     * Each match is converted to a JSON object; full details are provided for {@link MatchImpl} instances, otherwise a simplified version is used.
     *
     * @throws IOException If an I/O error occurs during file writing.
     * @throws IOException If there's an error during JSON object creation (wraps {@link JSONException}).
     */
    @Override
    public void exportToJson() throws IOException {
        try {
            ExporterHelper.exportToFile(toJsonObject(), "schedule_data.json");
            System.out.println("Dados do Calendário exportados para: schedule_data.json");
        } catch (JSONException e) {
            throw new IOException("Falha ao gerar JSON para o calendário: " + e.getMessage(), e);
        }
    }

    /**
     * Converts the entire schedule into a {@link JSONObject}.
     * The JSON includes the total configured rounds, the actual match count, and a JSON array of all matches.
     * Each match is a full {@link MatchImpl} JSON object if applicable, otherwise a simplified version.
     *
     * @return A {@link JSONObject} representing the schedule.
     * @throws JSONException If an error occurs during JSON object creation or population.
     */
    public JSONObject toJsonObject() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("numberOfRoundsConfigured", numberOfRounds);
        json.put("actualMatchCount", matchCount);
        JSONArray matchesArray = new JSONArray();
        IMatch[] currentMatches = getAllMatches(); // Gets the correctly sized copy
        for (IMatch match : currentMatches) {
            if (match instanceof MatchImpl) {
                matchesArray.put(((MatchImpl) match).toJsonObject());
            } else if (match != null) {
                // Provide a basic representation if it's not a full MatchImpl
                JSONObject lightMatch = new JSONObject();
                lightMatch.put("round", match.getRound());
                if(match.getHomeClub()!=null) lightMatch.put("home_club_code", match.getHomeClub().getCode());
                if(match.getAwayClub()!=null) lightMatch.put("away_club_code", match.getAwayClub().getCode());
                lightMatch.put("played", match.isPlayed());
                matchesArray.put(lightMatch);
            }
        }
        json.put("matches", matchesArray);
        return json;
    }
}