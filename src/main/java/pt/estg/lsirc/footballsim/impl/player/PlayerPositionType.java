package pt.estg.lsirc.footballsim.impl.player;

import com.ppstudios.footballmanager.api.contracts.player.IPlayerPosition;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Lists the general types of player positions on a football field.
 * Each position type has a human-readable description for display.
 * This enum broadly categorizes players by their primary role.
 *
 * @see PlayerPositionImpl
 */
public enum PlayerPositionType {
    /**
     * A goalkeeper, primarily preventing goals.
     */
    GOALKEEPER("Goalkeeper"),
    /**
     * A defender, typically playing in the back line.
     */
    DEFENDER("Defender"),
    /**
     * A midfielder, operating centrally, linking defense and attack.
     */
    MIDFIELDER("Midfielder"),
    /**
     * A forward player, typically in attacking positions.
     */
    FORWARD("Forward"),
    /**
     * A striker, focused on scoring goals from an advanced attacking position.
     */
    STRIKER("Striker");

    /**
     * The human-readable description for each player position.
     */
    private final String description;

    /**
     * Private constructor for the {@code PlayerPositionType} enum.
     *
     * @param description The descriptive string for the position.
     */
    PlayerPositionType(String description) {
        this.description = description;
    }

    /**
     * Gets the human-readable description of this player position.
     *
     * @return The descriptive string of the position.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Converts a string to a {@code PlayerPositionType} enum constant.
     * This method matches the string (case-insensitive) against the {@link #description}
     * of each enum constant. If a match is found, the corresponding enum constant is returned.
     * If no match is found, a warning is printed to {@code System.err}, and
     * {@link #MIDFIELDER} is returned as a fallback.
     *
     * @param text The string to convert (ex., "Goalkeeper", "Defender").
     * @return The matching {@code PlayerPositionType}, or {@link #MIDFIELDER} if no match.
     */
    public static PlayerPositionType fromString(String text) {
        for (PlayerPositionType b : PlayerPositionType.values()) {
            if (b.description.equalsIgnoreCase(text)) {
                return b;
            }
        }
        System.err.println("Warning: Unknown player position string: " + text + ". Defaulting to MIDFIELDER.");
        return MIDFIELDER; // Or throw error
    }

    /**
     * Returns the human-readable description of this player position.
     *
     * @return The descriptive string of the position.
     */
    @Override
    public String toString() {
        return description;
    }
}