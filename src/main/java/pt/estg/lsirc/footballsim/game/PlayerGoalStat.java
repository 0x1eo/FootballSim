package pt.estg.lsirc.footballsim.game;

import com.ppstudios.footballmanager.api.contracts.player.IPlayer;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Tracks a player's goal statistics. It stores the player, their goal count, and their club's code.
 * This class is mainly used to aggregate and display statistics like top scorers.
 */
public class PlayerGoalStat {
    /**
     * The {@link IPlayer} whose goal statistics are tracked.
     */
    public IPlayer player;
    /**
     * The total goals scored by this player.
     */
    public int goals;
    /**
     * The unique code of the player's club, used for display.
     */
    public String clubCode; // For display

    /**
     * Creates a new {@code PlayerGoalStat} for a player and their club code.
     * The goal count is initialized to zero.
     *
     * @param player   The {@link IPlayer} to track.
     * @param clubCode The unique code of the player's club (ex., "SLB", "FCP").
     */
    public PlayerGoalStat(IPlayer player, String clubCode) {
        this.player = player;
        this.goals = 0;
        this.clubCode = clubCode;
    }

    /**
     * Increments the player's goal count by one. Call this when the player scores.
     */
    public void incrementGoals() {
        this.goals++;
    }

    /**
     * Returns a formatted string of the player's goal statistics for display.
     * Example: "Cristiano Ronaldo       (RMA) - 25 golos"
     *
     * @return A formatted string showing the player's name, club code, and total goals.
     */
    @Override
    public String toString() {
        return String.format("%-25s (%s) - %d golos", player.getName(), clubCode, goals);
    }
}