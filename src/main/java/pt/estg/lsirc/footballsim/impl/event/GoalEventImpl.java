package pt.estg.lsirc.footballsim.impl.event;

import com.ppstudios.footballmanager.api.contracts.event.IGoalEvent;
import com.ppstudios.footballmanager.api.contracts.player.IPlayer;
import com.ppstudios.footballmanager.api.contracts.team.ITeam;
import org.json.JSONObject;
import org.json.JSONException;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Represents a "Goal" event in a football match simulation.
 * This class extends {@link EventImpl} to add specific details about a goal,
 * such as the scoring player, assist provider, and the scoring team.
 * It implements the {@link IGoalEvent} interface.
 * It also generates default descriptions for goals and populates JSON objects with goal-specific data.
 *
 * @see EventImpl
 * @see IGoalEvent
 * @see IPlayer
 * @see ITeam
 */
public class GoalEventImpl extends EventImpl implements IGoalEvent {

    /**
     * The player who scored the goal. Cannot be null.
     */
    private IPlayer scorer;
    /**
     * The player who provided the assist for the goal. Can be null if no assist was made.
     */
    private IPlayer assistProvider;
    /**
     * The team that scored the goal. Cannot be null.
     */
    private ITeam scoringTeam;

    /**
     * Creates a new {@code GoalEventImpl} with complete details and an optional custom description.
     * If {@code customDescription} is {@code null} or empty, a default description is generated
     * from the scorer, assist provider, and scoring team. The event's type is automatically
     * set to {@link EventType#GOAL} and its success status to {@code true}.
     *
     * @param minute          The minute the goal was scored. Must be non-negative.
     * @param scorer          The {@link IPlayer} who scored. Cannot be {@code null}.
     * @param assistProvider  The {@link IPlayer} who provided the assist. Can be {@code null}.
     * @param scoringTeam     The {@link ITeam} that scored. Cannot be {@code null}.
     * @param customDescription An optional custom description. If {@code null} or empty, a default is used.
     * @throws IllegalArgumentException If {@code scorer} or {@code scoringTeam} is {@code null}.
     * @throws IllegalArgumentException (inherited) If {@code minute} is negative.
     */
    public GoalEventImpl(int minute, IPlayer scorer, IPlayer assistProvider, ITeam scoringTeam, String customDescription) {
        super(minute, EventType.GOAL,
                (customDescription != null && !customDescription.trim().isEmpty() ?
                        customDescription :
                        generateDefaultGoalDescription(scorer, assistProvider, scoringTeam)),
                true);
        if (scorer == null) throw new IllegalArgumentException("Marcador (scorer) não pode ser nulo para um GoalEvent.");
        if (scoringTeam == null) throw new IllegalArgumentException("Equipa marcadora (scoringTeam) não pode ser nula para um GoalEvent.");
        this.scorer = scorer;
        this.assistProvider = assistProvider;
        this.scoringTeam = scoringTeam;
    }

    /**
     * Creates a new {@code GoalEventImpl} with a default description and an assist provider.
     * This constructor calls the main constructor with {@code customDescription} set to {@code null}.
     * Ends up not being used.
     *
     * @param minute         The minute the goal was scored.
     * @param scorer         The {@link IPlayer} who scored.
     * @param assistProvider The {@link IPlayer} who provided the assist. Can be {@code null}.
     * @param scoringTeam    The {@link ITeam} that scored.
     * @throws IllegalArgumentException If {@code scorer} or {@code scoringTeam} is {@code null}.
     */
    public GoalEventImpl(int minute, IPlayer scorer, IPlayer assistProvider, ITeam scoringTeam) {
        this(minute, scorer, assistProvider, scoringTeam, null);
    }

    /**
     * Creates a new {@code GoalEventImpl} with a default description and no assist provider.
     * This constructor calls the main constructor with {@code assistProvider} and
     * {@code customDescription} both set to {@code null}.
     *
     * @param minute      The minute the goal was scored.
     * @param scorer      The {@link IPlayer} who scored.
     * @param scoringTeam The {@link ITeam} that scored.
     * @throws IllegalArgumentException If {@code scorer} or {@code scoringTeam} is {@code null}.
     */
    public GoalEventImpl(int minute, IPlayer scorer, ITeam scoringTeam) {
        this(minute, scorer, null, scoringTeam, null);
    }

    /**
     * Generates a default textual description for a goal event.
     * The description includes the scoring team's code, the scorer's name,
     * and optionally the assist provider's name.
     *
     * @param scorer         The player who scored.
     * @param assistProvider The player who assisted (can be null).
     * @param scoringTeam    The team that scored.
     * @return A formatted string describing the goal.
     */
    private static String generateDefaultGoalDescription(IPlayer scorer, IPlayer assistProvider, ITeam scoringTeam) {
        String teamCode = (scoringTeam != null && scoringTeam.getClub() != null) ? scoringTeam.getClub().getCode() : "???";
        String scorerName = (scorer != null) ? scorer.getName() : "Jogador Desconhecido";

        String desc = "GOLO para " + teamCode + "! Marcado por " + scorerName + ".";
        if (assistProvider != null) {
            desc += " Assistido por " + assistProvider.getName() + ".";
        }
        return desc;
    }

    /**
     * {@inheritDoc}
     * Returns the {@link IPlayer} who scored the goal for this goal event.
     *
     * @return The player who scored.
     */
    @Override
    public IPlayer getPlayer() { return this.scorer; }

    /**
     * Returns the player who scored this goal.
     * Ends up not being used.
     *
     * @return The {@link IPlayer} object representing the scorer.
     */
    public IPlayer getScorer() { return this.scorer; }

    /**
     * Returns the player who provided the assist for this goal.
     * Ends up not being used.
     *
     * @return The {@link IPlayer} object representing the assist provider, or {@code null} if there was no assist.
     */
    public IPlayer getAssistProvider() { return this.assistProvider; }

    /**
     * Returns the team that scored this goal.
     *
     * @return The {@link ITeam} object that scored.
     */
    public ITeam getScoringTeam() { return this.scoringTeam; }

    /**
     * Populates the provided {@link JSONObject} with details specific to this goal event.
     * This includes the scorer's name, the assist provider's name (if any),
     * and the scoring team's code. This method also includes common event properties from {@link EventImpl}.
     *
     * @param jsonGoalEvent The {@link JSONObject} to which goal-specific data will be added.
     * @throws JSONException If an error occurs during JSON object manipulation.
     */
    @Override
    protected void populateJson(JSONObject jsonGoalEvent) throws JSONException {
        super.populateJson(jsonGoalEvent); // Populate base EventImpl fields first

        if (this.scorer != null) {
            jsonGoalEvent.put("scorerName", this.scorer.getName());
        }
        if (this.assistProvider != null) {
            jsonGoalEvent.put("assistProviderName", this.assistProvider.getName());
        }
        if (this.scoringTeam != null && this.scoringTeam.getClub() != null) {
            jsonGoalEvent.put("scoringTeamCode", this.scoringTeam.getClub().getCode());
        }
    }
}