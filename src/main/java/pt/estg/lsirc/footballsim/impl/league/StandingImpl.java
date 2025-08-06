package pt.estg.lsirc.footballsim.impl.league;

import com.ppstudios.footballmanager.api.contracts.league.IStanding;
import com.ppstudios.footballmanager.api.contracts.team.IClub;
import com.ppstudios.footballmanager.api.contracts.team.ITeam;

import org.json.JSONObject;
import org.json.JSONException;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Implements the {@link IStanding} interface.
 * This class represents a team's current standing in a football league.
 * It tracks statistics like points, wins, draws, losses, goals scored/conceded, and total matches played.
 * These statistics update as matches are simulated.
 * It also allows resetting statistics and converting standing data to a JSON object.
 *
 * @see IStanding
 * @see ITeam
 * @see IClub
 */
public class StandingImpl implements IStanding {

    /**
     * The team associated with this standing record. This field is final and set during construction.
     */
    private final ITeam team;
    /**
     * Total points accumulated by the team.
     */
    private int points;
    /**
     * Total wins recorded for the team.
     */
    private int wins;
    /**
     * Total draws recorded for the team.
     */
    private int draws;
    /**
     * Total losses recorded for the team.
     */
    private int losses;
    /**
     * Total goals scored by the team.
     */
    private int goalsScored;
    /**
     * Total goals conceded by the team.
     */
    private int goalsConceded;
    /**
     * Total matches played by the team.
     */
    private int matchesPlayed;

    /**
     * Creates a new {@code StandingImpl} for a given team.
     * Initializes all statistics (points, wins, draws, losses, goals, matches played) to zero.
     *
     * @param team The {@link ITeam} for which this record is maintained. Must not be {@code null}.
     * @throws IllegalArgumentException If {@code team} is {@code null}.
     */
    public StandingImpl(ITeam team) {
        if (team == null) {
            throw new IllegalArgumentException("Team cannot be null for a standing record.");
        }
        this.team = team;
        reset(); // Initialize all stats to zero
    }

    /**
     * Resets all statistical values for this standing record to zero.
     * Useful for preparing for a new season or restarting progress.
     */
    public void reset() {
        this.points = 0;
        this.wins = 0;
        this.draws = 0;
        this.losses = 0;
        this.goalsScored = 0;
        this.goalsConceded = 0;
        this.matchesPlayed = 0;
    }

    /**
     * {@inheritDoc}
     * Returns the team for this standing record.
     * @return The {@link ITeam} object.
     * @throws IllegalStateException If the team is not initialized.
     */
    @Override
    public ITeam getTeam() {
        if (this.team == null) throw new IllegalStateException("Team is not initialized for this standing.");
        return team;
    }

    /**
     * Retrieves the club associated with the team for this standing.
     * This is a convenience method to access club details directly.
     *
     * @return The {@link IClub} object, or {@code null} if the team or club is not properly associated.
     */
    public IClub getClub() {
        if (this.team == null || this.team.getClub() == null) {
            // This case should ideally not happen if team is always valid
            System.err.println("Warning: Standing is missing a valid team or club association.");
            return null;
        }
        return this.team.getClub();
    }

    /**
     * {@inheritDoc}
     * @return The current points.
     */
    @Override
    public int getPoints() {
        return points;
    }

    /**
     * {@inheritDoc}
     * Adds a specified number of points to the team's total.
     * This allows direct point adjustments, though points are typically added via {@link #addWin(int)} or {@link #addDraw(int)}.
     * @param points The number of points to add. Negative values are logged as warnings and added.
     */
    @Override
    public void addPoints(int points) {
        // This method allows direct addition of points, separate from win/draw/loss.
        // It might be used for administrative adjustments, though typically points come from match results.
        if (points < 0) {
            System.err.println("Warning: Attempting to add a negative value (" + points + ") directly to points for team " + team.getClub().getName() + ". Points adjusted.");
        }
        this.points += points;
    }

    /**
     * {@inheritDoc}
     * Records a win and adds the specified points.
     * The total matches played is incremented separately by {@link #incrementMatchesPlayed()}.
     * @param pointsPerWin The points awarded for a win in the current season. Cannot be negative.
     * @throws IllegalArgumentException If {@code pointsPerWin} is negative.
     */
    @Override
    public void addWin(int pointsPerWin) {
        if (pointsPerWin < 0) throw new IllegalArgumentException("Points per win cannot be negative.");
        this.wins++;
        addPoints(pointsPerWin); // Add points for the win
    }

    /**
     * {@inheritDoc}
     * Records a draw and adds the specified points.
     * The total matches played is incremented separately by {@link #incrementMatchesPlayed()}.
     * @param pointsPerDraw The points awarded for a draw. Cannot be negative.
     * @throws IllegalArgumentException If {@code pointsPerDraw} is negative.
     */
    @Override
    public void addDraw(int pointsPerDraw) {
        if (pointsPerDraw < 0) throw new IllegalArgumentException("Points per draw cannot be negative.");
        this.draws++;
        addPoints(pointsPerDraw); // Add points for the draw
    }

    /**
     * {@inheritDoc}
     * Records a loss and adds the specified points.
     * The total matches played is incremented separately by {@link #incrementMatchesPlayed()}.
     * Typically, points for a loss are 0.
     * @param pointsPerLoss The points awarded for a loss. Cannot be negative.
     * @throws IllegalArgumentException If {@code pointsPerLoss} is negative.
     */
    @Override
    public void addLoss(int pointsPerLoss) {
        if (pointsPerLoss < 0) throw new IllegalArgumentException("Points per loss cannot be negative.");
        this.losses++;
        addPoints(pointsPerLoss); // Usually 0 for a loss
    }

    /**
     * {@inheritDoc}
     * @return The count of wins.
     */
    @Override
    public int getWins() { return wins; }
    /**
     * {@inheritDoc}
     * @return The count of draws.
     */
    @Override
    public int getDraws() { return draws; }
    /**
     * {@inheritDoc}
     * @return The count of losses.
     */
    @Override
    public int getLosses() { return losses; }

    /**
     * {@inheritDoc}
     * Returns the total matches played by the team.
     * This count is incremented via {@link #incrementMatchesPlayed()} after each match.
     * @return The total count of matches played.
     */
    @Override
    public int getTotalMatches() {
        return matchesPlayed;
    }

    /**
     * Increments the total matches played by one.
     * Call this once after each match involving this team.
     */
    public void incrementMatchesPlayed() {
        this.matchesPlayed++;
    }

    /**
     * {@inheritDoc}
     * @return The total goals scored.
     */
    @Override
    public int getGoalScored() { return goalsScored; }

    /**
     * Adds goals to the team's total goals scored.
     * This method is package-private, intended to be called by {@link SeasonImpl}
     * when processing match results.
     * @param goals The number of goals to add. Negative values are ignored.
     */
    public void addGoalsScored(int goals) {
        if (goals < 0) {
            System.err.println("Warning: Attempted to add negative goals scored. Ignoring.");
            return;
        }
        this.goalsScored += goals;
    }

    /**
     * {@inheritDoc}
     * @return The total goals conceded.
     */
    @Override
    public int getGoalsConceded() {
        return goalsConceded;
    }

    /**
     * Adds goals to the team's total goals conceded.
     * This method is package-private, intended to be called by {@link SeasonImpl}
     * when processing match results.
     * @param goals The number of goals to add. Negative values are ignored.
     */
    public void addGoalsConceded(int goals) {
        if (goals < 0) {
            System.err.println("Warning: Attempted to add negative goals conceded. Ignoring.");
            return;
        }
        this.goalsConceded += goals;
    }

    /**
     * {@inheritDoc}
     * @return The goal difference.
     */
    @Override
    public int getGoalDifference() {
        return goalsScored - goalsConceded;
    }

    /**
     * Converts this {@code StandingImpl} into a {@link JSONObject}.
     * The JSON object contains all key statistics for the team's standing:
     * team name, matches played, points, wins, draws, losses, goals scored, goals conceded,
     * and goal difference. Primarily for data export.
     * @return A {@link JSONObject} representing this standing record.
     * @throws JSONException If an error occurs during JSON object creation or population.
     */
    public JSONObject toJSONObject() throws JSONException {
        JSONObject standingJson = new JSONObject();
        standingJson.put("teamName", this.team.getClub().getName());
        standingJson.put("matchesPlayed", getTotalMatches());
        standingJson.put("points", this.points);
        standingJson.put("wins", this.wins);
        standingJson.put("draws", this.draws);
        standingJson.put("losses", this.losses);
        standingJson.put("goalsScored", this.goalsScored);
        standingJson.put("goalsConceded", this.goalsConceded);
        standingJson.put("goalDifference", getGoalDifference());
        return standingJson;
    }

    /**
     * Returns a string representation of the team's standing.
     * The format includes the team's name (or club name), total points, wins, draws,
     * losses, goals scored (GF), goals conceded (GA), goal difference (GD), and matches played (MP).
     * Example: {@code "Standing for FC Porto: Pts=45, W=14, D=3, L=2, GF=40, GA=15, GD=25, MP=19"}
     * @return A formatted string displaying the team's league statistics.
     */
    @Override
    public String toString() {
        return "Standing for " + team.getClub().getName() +
                ": Pts=" + points +
                ", W=" + wins +
                ", D=" + draws +
                ", L=" + losses +
                ", GF=" + goalsScored +
                ", GA=" + goalsConceded +
                ", GD=" + getGoalDifference() +
                ", MP=" + getTotalMatches();
    }
}