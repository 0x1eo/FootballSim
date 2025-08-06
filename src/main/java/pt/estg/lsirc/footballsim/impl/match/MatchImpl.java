package pt.estg.lsirc.footballsim.impl.match;

import com.ppstudios.footballmanager.api.contracts.event.IEvent;
import com.ppstudios.footballmanager.api.contracts.event.IEventManager;
import com.ppstudios.footballmanager.api.contracts.match.IMatch;
import com.ppstudios.footballmanager.api.contracts.team.IClub;
import com.ppstudios.footballmanager.api.contracts.team.ITeam;
import com.ppstudios.footballmanager.api.contracts.player.IPlayer;

import org.json.JSONException;
import pt.estg.lsirc.footballsim.impl.data.ExporterHelper;
import pt.estg.lsirc.footballsim.impl.event.EventImpl;
import pt.estg.lsirc.footballsim.impl.event.EventManagerImpl;
import pt.estg.lsirc.footballsim.impl.event.GoalEventImpl;
import pt.estg.lsirc.footballsim.impl.team.TeamImpl;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Represents a football match in the simulation, implementing {@link IMatch}.
 * This class holds all match details, such as participating clubs, team setups (squads, formations),
 * score, played status, and a log of all events. It also determines the winner and exports match data to JSON.
 *
 * @see IMatch
 * @see IClub
 * @see ITeam
 * @see IEvent
 * @see GoalEventImpl
 * @see EventManagerImpl
 */
public class MatchImpl implements IMatch {
    /**
     * The home club participating in this match.
     */
    private IClub homeClub;
    /**
     * The away club participating in this match.
     */
    private IClub awayClub;
    /**
     * The specific team setup (squad and formation) for the home club for this match.
     * This might be set up dynamically before simulation.
     */
    private ITeam homeTeam;
    /**
     * The specific team setup (squad and formation) for the away club for this match.
     * This might be set up dynamically before simulation.
     */
    private ITeam awayTeam;
    /**
     * A boolean flag indicating whether this match has been played or simulated.
     * {@code true} if played, {@code false} otherwise.
     */
    private boolean played;
    /**
     * The round number in the season to which this match belongs.
     */
    private int round;
    /**
     * The final score for the home team.
     */
    private int homeScore;
    /**
     * The final score for the away team.
     */
    private int awayScore;
    /**
     * The winning team of the match. {@code null} if the match was a draw or has not been played yet.
     */
    private ITeam winner;
    /**
     * An internal event manager responsible for recording and retrieving all events
     * that occur during this specific match.
     */
    private IEventManager eventManagerInternal;

    /**
     * Creates a new {@code MatchImpl} instance with participating clubs and round number.
     * The match is initially unplayed, scores are zero, no winner is set, and a new event manager is created.
     * Home and away teams must be set via {@link #setTeam(ITeam)} before simulation.
     *
     * @param homeClub The {@link IClub} playing at home. Cannot be {@code null}.
     * @param awayClub The {@link IClub} playing away. Cannot be {@code null} and must be different from {@code homeClub}.
     * @param round    The round number of the season this match belongs to.
     * @throws IllegalArgumentException If either club is {@code null} or if both clubs are the same.
     */
    public MatchImpl(IClub homeClub, IClub awayClub, int round) {
        if (homeClub == null || awayClub == null) {
            throw new IllegalArgumentException("Home and Away clubs cannot be null.");
        }
        if (homeClub.equals(awayClub)) {
            throw new IllegalArgumentException("Home and Away clubs cannot be the same.");
        }
        this.homeClub = homeClub;
        this.awayClub = awayClub;
        this.round = round;
        this.played = false;
        this.homeScore = 0;
        this.awayScore = 0;
        this.winner = null;
        this.eventManagerInternal = new EventManagerImpl(); // Each match gets its own event manager
    }

    /**
     * {@inheritDoc}
     * @return The home club of the match.
     */
    @Override public IClub getHomeClub() { return homeClub; }
    /**
     * {@inheritDoc}
     * @return The away club of the match.
     */
    @Override public IClub getAwayClub() { return awayClub; }
    /**
     * {@inheritDoc}
     * @return The home team setup (squad and formation) for this match. Can be {@code null} if not yet set.
     */
    @Override public ITeam getHomeTeam() { return homeTeam; }
    /**
     * {@inheritDoc}
     * @return The away team setup (squad and formation) for this match. Can be {@code null} if not yet set.
     */
    @Override public ITeam getAwayTeam() { return awayTeam; }
    /**
     * {@inheritDoc}
     * @return {@code true} if the match has been played, {@code false} otherwise.
     */
    @Override public boolean isPlayed() { return played; }
    /**
     * {@inheritDoc}
     * Sets the match status to played. Once set, a match cannot be unplayed without a reset.
     */
    @Override public void setPlayed() { this.played = true; }
    /**
     * {@inheritDoc}
     * @return The round number of the match.
     */
    @Override public int getRound() { return round; }

    /**
     * {@inheritDoc}
     * Assigns a specific {@link ITeam} (including its squad and formation) to either the home or away club for this match.
     * It determines the assignment by comparing the team's club with the match's home or away club.
     *
     * @param team The {@link ITeam} object to be assigned. Its associated club must match either the home or away club of this match.
     * @throws IllegalArgumentException If the provided {@code team} or its associated {@code club} is {@code null}.
     * @throws IllegalStateException    If the match has already been played.
     * @throws IllegalStateException    If the team's club does not match either the home or away club of this match.
     */
    @Override
    public void setTeam(ITeam team) {
        if (team == null || team.getClub() == null) throw new IllegalArgumentException("Team and its club cannot be null.");
        if (played) throw new IllegalStateException("Cannot set team for a played match.");
        if (homeClub.equals(team.getClub())) this.homeTeam = team;
        else if (awayClub.equals(team.getClub())) this.awayTeam = team;
        else throw new IllegalStateException("Team's club does not match home or away club for this match.");
    }

    /**
     * {@inheritDoc}
     * Determines if the match is ready for simulation. A match is valid if both home and away clubs are set and distinct,
     * both home and away teams (with squads and formations) are set and linked to their clubs,
     * and both teams have at least 11 players.
     *
     * @return {@code true} if the match is valid and ready for simulation, {@code false} otherwise.
     */
    @Override
    public boolean isValid() {
        return homeClub != null && awayClub != null && !homeClub.equals(awayClub) &&
                homeTeam != null && homeTeam.getClub() != null && homeTeam.getClub().equals(homeClub) &&
                awayTeam != null && awayTeam.getClub() != null && awayTeam.getClub().equals(awayClub) &&
                (homeTeam.getPlayers() != null && homeTeam.getPlayers().length >= 11) &&
                (awayTeam.getPlayers() != null && awayTeam.getPlayers().length >= 11) ;
    }

    /**
     * {@inheritDoc}
     * Determines the winning team based on the final scores.
     * Returns {@code null} if the match results in a draw or has not been played yet.
     * @return The {@link ITeam} object that won the match, or {@code null} for a draw or if the match is not played.
     */
    @Override
    public ITeam getWinner() {
        if (!this.played) { this.winner = null; return null; } // If not played, no winner yet
        if (this.homeScore > this.awayScore) this.winner = this.homeTeam;
        else if (this.awayScore > this.homeScore) this.winner = this.awayTeam;
        else this.winner = null; // It's a draw
        return this.winner;
    }

    /**
     * {@inheritDoc}
     * Adds an event to this match's event log. The event is managed by the internal {@link EventManagerImpl}.
     * @param event The {@link IEvent} to be added.
     */
    @Override public void addEvent(IEvent event) { eventManagerInternal.addEvent(event); }
    /**
     * {@inheritDoc}
     * Retrieves all events that have occurred in this match.
     * @return An array of {@link IEvent} objects.
     */
    @Override public IEvent[] getEvents() { return eventManagerInternal.getEvents(); }
    /**
     * {@inheritDoc}
     * @return The total number of events recorded for this match.
     */
    @Override public int getEventCount() { return eventManagerInternal.getEventCount(); }

    /**
     * {@inheritDoc}
     * Calculates the total count of a specific event type for a given club in this match.
     * For {@code GoalEventImpl}, it directly returns the score for efficiency.
     * For other event types, it iterates through recorded events.
     *
     * @param eventClass  The class of the event type to count (ex., {@code GoalEventImpl.class}).
     * @param clubContext The {@link IClub} for which the events should be counted.
     * @return The total number of events of the specified type for the given club.
     */
    @Override
    public int getTotalByEvent(Class eventClass, IClub clubContext) {
        if (eventClass == null || clubContext == null) return 0;

        // Optimization: For goals, directly return the score without iterating events.
        if (eventClass.isAssignableFrom(GoalEventImpl.class)) {
            if (clubContext.equals(homeClub)) return homeScore;
            if (clubContext.equals(awayClub)) return awayScore;
        }

        // For other event types, or if the above goal optimization is not desired/applicable,
        // iterate through events:
        int count = 0;
        for (IEvent event : eventManagerInternal.getEvents()) {
            if (eventClass.isInstance(event)) {
                // This block needs specific getters in the EventImpl/subclass to link event to a club.
                // For a GoalEventImpl, it would typically check `goal.getScoringTeam().getClub().equals(clubContext)`.
                // The current implementation of `getTotalByEvent` in the contract might be too generic
                // to handle all event types with club context without more specific event contracts
                // or casting to concrete implementations.
                if (event instanceof GoalEventImpl) {
                    GoalEventImpl goal = (GoalEventImpl) event;
                    if (goal.getScoringTeam() != null && goal.getScoringTeam().getClub().equals(clubContext)) {
                        count++;
                    }
                }
                // Add more specific handling for other event types here if needed, ex.:
                // if (event instanceof FoulEventImpl) {
                //     FoulEventImpl foul = (FoulEventImpl) event;
                //     if (foul.getFoulingTeam().getClub().equals(clubContext)) {
                //         count++;
                //     }
                // }
            }
        }
        return count;
    }

    /**
     * {@inheritDoc}
     * Exports the detailed match data to a JSON file.
     * The filename is dynamically generated from the round number and participating clubs (ex., {@code "Match_R1_SLB_vs_FCP.json"}).
     *
     * @throws IOException If an I/O error occurs during the file writing process,
     *                     or if there's an issue converting the match data to a JSON object.
     */
    @Override
    public void exportToJson() throws IOException {
        try {
            ExporterHelper.exportToFile(this.toJsonObject(), // Call the public toJsonObject method
                    "Match_R" + round + "_" +
                            (homeClub != null ? homeClub.getCode() : "HOME") + "_vs_" +
                            (awayClub != null ? awayClub.getCode() : "AWAY") + ".json");
            System.out.println("Dados do Jogo exportados para: " + "Match_R" + round + "_" +
                    (homeClub != null ? homeClub.getCode() : "HOME") + "_vs_" +
                    (awayClub != null ? awayClub.getCode() : "AWAY") + ".json");
        } catch (JSONException e) {
            // Re-throw JSONException as IOException, as per contract
            throw new IOException("Failed to generate JSON for match: " + e.getMessage(), e);
        }
    }

    /**
     * Converts this {@code MatchImpl} to a {@link JSONObject}.
     * The JSON includes basic match info (round, played status, club codes), scores,
     * detailed JSON for home/away teams (if {@link TeamImpl}), and a JSON array of all recorded events.
     * The winner's club code is included if the match is played.
     *
     * @return A {@link JSONObject} representing the entire match data.
     * @throws JSONException If an error occurs during the creation or population of the JSON object.
     */
    public JSONObject toJsonObject() {
        JSONObject json = new JSONObject();
        json.put("round", round);
        json.put("played", played);
        if(homeClub!=null) json.put("home_club_code", homeClub.getCode());
        if(awayClub!=null) json.put("away_club_code", awayClub.getCode());

        // Include full team details if they are concrete TeamImpl objects
        if (homeTeam instanceof TeamImpl) {
            json.put("home_team_details", ((TeamImpl)homeTeam).toJsonObject());
        } else if (homeTeam != null && homeTeam.getFormation() != null) {
            // Fallback: just include formation if it's not a TeamImpl
            json.put("home_team_formation", homeTeam.getFormation().getDisplayName());
        } else if (homeTeam != null) { // Fallback: just include club code
            json.put("home_team_club", homeTeam.getClub().getCode());
        }

        if (awayTeam instanceof TeamImpl) {
            json.put("away_team_details", ((TeamImpl)awayTeam).toJsonObject());
        } else if (awayTeam != null && awayTeam.getFormation() != null) {
            json.put("away_team_formation", awayTeam.getFormation().getDisplayName());
        } else if (awayTeam != null) {
            json.put("away_team_club", awayTeam.getClub().getCode());
        }

        json.put("home_score", homeScore);
        json.put("away_score", awayScore);

        JSONArray eventsJson = new JSONArray();
        for (IEvent event : eventManagerInternal.getEvents()) {
            if (event instanceof EventImpl) { // Check if it's our concrete EventImpl to call its specific toJsonObject
                eventsJson.put(((EventImpl) event).toJsonObject());
            } else if (event != null) { // Fallback for other IEvent implementations
                JSONObject je = new JSONObject();
                je.put("minute", event.getMinute());
                je.put("description", event.getDescription());
                // Cannot get EventType or success status without casting to EventImpl or adding to IEvent contract
                eventsJson.put(je);
            }
        }
        json.put("events", eventsJson);

        // Include winner information
        ITeam currentWinner = getWinner(); // Call getWinner to ensure it's calculated
        if (played) {
            json.put("winner_team_code", (currentWinner != null && currentWinner.getClub() != null) ? currentWinner.getClub().getCode() : "DRAW");
        } else {
            json.put("winner_team_code", JSONObject.NULL); // Null for matches not yet played
        }
        return json;
    }

    /**
     * Records a goal for the home team by incrementing its score.
     * This method is typically called by the match simulator.
     *
     * @param scorer The {@link IPlayer} who scored the goal.
     */
    public void recordGoalForHomeTeam(IPlayer scorer) {
        this.homeScore++;
    }

    /**
     * Records a goal for the away team by incrementing its score.
     * This method is typically called by the match simulator.
     *
     * @param scorer The {@link IPlayer} who scored the goal.
     */
    public void recordGoalForAwayTeam(IPlayer scorer) {
        this.awayScore++;
    }

    /**
     * Retrieves the current score of the home team.
     * @return The integer score of the home team.
     */
    public int getHomeScore() { return homeScore; }

    /**
     * Retrieves the current score of the away team.
     * @return The integer score of the away team.
     */
    public int getAwayScore() { return awayScore; }

    /**
     * Resets the match to its initial, unplayed state.
     * This sets the {@code played} flag to {@code false}, resets scores to zero,
     * clears the winner, and clears all recorded events.
     * Useful for re-simulating a season or individual matches.
     */
    public void resetMatchState() {
        this.played = false;
        this.homeScore = 0;
        this.awayScore = 0;
        this.winner = null;
        // Clear events using the concrete EventManagerImpl if it is an instance of it
        if (this.eventManagerInternal instanceof EventManagerImpl) {
            ((EventManagerImpl) this.eventManagerInternal).clearEvents();
        }
    }
}