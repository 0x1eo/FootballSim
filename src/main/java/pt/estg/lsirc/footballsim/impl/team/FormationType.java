package pt.estg.lsirc.footballsim.impl.team;

import com.ppstudios.footballmanager.api.contracts.team.IFormation;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Lists the different types of tactical formations in football.
 * Each formation type defines a standard distribution of outfield players
 * (defenders, midfielders, forwards) and has a human-readable display name.
 * This enum represents a team's strategic setup.
 *
 * @see FormationImpl
 */
public enum FormationType {
    /**
     * Represents the 4-4-2 formation: 4 defenders, 4 midfielders, 2 forwards.
     */
    F442("4-4-2", new int[]{4, 4, 2}),    // Defenders, Midfielders, Forwards (Excludes Goalkeeper, which is assumed 1)
    /**
     * Represents the 4-3-3 formation: 4 defenders, 3 midfielders, 3 forwards.
     */
    F433("4-3-3", new int[]{4, 3, 3}),
    /**
     * Represents the 5-3-2 formation: 5 defenders, 3 midfielders, 2 forwards.
     */
    F532("5-3-2", new int[]{5, 3, 2}),
    /**
     * Represents the 3-5-2 formation: 3 defenders, 5 midfielders, 2 forwards.
     */
    F352("3-5-2", new int[]{3, 5, 2}),
    /**
     * Represents a custom or undefined formation. This is typically a placeholder.
     */
    CUSTOM("Custom", new int[]{0,0,0});

    /**
     * The readable name of the formation (ex., "4-4-2").
     */
    private final String displayName;
    /**
     * An array showing the number of players in each outfield line:
     * {@code [defenders, midfielders, forwards]}.
     * The goalkeeper is assumed to be 1 and is excluded from this distribution.
     */
    private final int[] playerDistribution;

    /**
     * Private constructor for the {@code FormationType} enum.
     *
     * @param displayName  The readable name of the formation.
     * @param distribution An array of integers representing [defenders, midfielders, forwards].
     */
    FormationType(String displayName, int[] distribution) {
        this.displayName = displayName;
        this.playerDistribution = distribution;
    }

    /**
     * Gets the display name of this formation type.
     *
     * @return The readable name (ex., "4-4-2").
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the number of defenders in this formation.
     *
     * @return The count of defenders, or 0 if the distribution array is invalid/incomplete.
     */
    public int getDefendersCount() {
        return playerDistribution.length > 0 ? playerDistribution[0] : 0;
    }

    /**
     * Returns the number of midfielders in this formation.
     *
     * @return The count of midfielders, or 0 if the distribution array is invalid/incomplete.
     */
    public int getMidfieldersCount() {
        return playerDistribution.length > 1 ? playerDistribution[1] : 0;
    }

    /**
     * Returns the number of forwards in this formation.
     *
     * @return The count of forwards, or 0 if the distribution array is invalid/incomplete.
     */
    public int getForwardsCount() {
        return playerDistribution.length > 2 ? playerDistribution[2] : 0;
    }

    /**
     * Converts a string to a {@code FormationType} enum constant.
     * This method performs a case-insensitive match against both the {@link #displayName}
     * and the enum's constant name (ex., "4-4-2" or "F442").
     * If no match is found, a warning is printed to {@code System.err}, and
     * {@link #F442} is returned as a fallback.
     *
     * @param text The string to convert (ex., "4-3-3", "F532").
     * @return The corresponding {@code FormationType}, or {@link #F442} if no match.
     */
    public static FormationType fromString(String text) {
        for (FormationType ft : FormationType.values()) {
            if (ft.displayName.equalsIgnoreCase(text) || ft.name().equalsIgnoreCase(text)) {
                return ft;
            }
        }
        System.err.println("Warning: Unknown formation string: " + text + ". Defaulting to F442.");
        return F442; // Or throw error, depending on desired strictness
    }

    /**
     * Returns the display name of this formation.
     * This method provides a more intuitive string representation for the enum constants,
     * directly returning their {@link #displayName}.
     *
     * @return The readable display name of the formation.
     */
    @Override
    public String toString() {
        return displayName;
    }
}