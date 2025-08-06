package pt.estg.lsirc.footballsim.impl.player;

import com.ppstudios.footballmanager.api.contracts.player.IPlayerPosition;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Represents a player's primary role on the field, implementing the {@link IPlayerPosition} interface.
 * This class defines a player's position using a general {@link PlayerPositionType}
 * (ex., {@code GOALKEEPER}, {@code DEFENDER}) and can optionally include a more specific role
 * (ex., "Center Back", "Left Winger"). A valid position type is always set upon creation.
 *
 * @see IPlayerPosition
 * @see PlayerPositionType
 */
public class PlayerPositionImpl implements IPlayerPosition {
    /**
     * The general type of the player's position (ex., {@code GOALKEEPER}, {@code DEFENDER}).
     * This is mandatory.
     */
    private PlayerPositionType positionType;
    /**
     * A more specific description of the player's role (ex., "Center Back", "Left Winger").
     * Defaults to the general position type's description if not provided.
     */
    private String specificRole; // ex., "Center Back", "Left Winger" - for future expansion

    /**
     * Creates a new {@code PlayerPositionImpl} with a specified general position type.
     * The {@code specificRole} defaults to the description from the {@code positionType} enum.
     * @param positionType The general {@link PlayerPositionType} for this position. Cannot be {@code null}.
     * @throws IllegalArgumentException If {@code positionType} is {@code null}.
     */
    public PlayerPositionImpl(PlayerPositionType positionType) {
        if (positionType == null) {
            throw new IllegalArgumentException("PositionType cannot be null.");
        }
        this.positionType = positionType;
        this.specificRole = positionType.getDescription(); // Default specific role to general type
    }

    /**
     * Creates a new {@code PlayerPositionImpl} with a specified general position type and a more specific role.
     * If {@code specificRole} is {@code null} or empty, it defaults to the description
     * from the {@code positionType} enum.
     * @param positionType The general {@link PlayerPositionType} for this position. Cannot be {@code null}.
     * @param specificRole A more detailed description of the player's role (ex., "Center Back").
     *                     If {@code null} or empty, the default description from {@code positionType} is used.
     * @throws IllegalArgumentException If {@code positionType} is {@code null}.
     */
    public PlayerPositionImpl(PlayerPositionType positionType, String specificRole) {
        this(positionType); // Call the primary constructor to handle positionType validation and default
        this.specificRole = (specificRole != null && !specificRole.trim().isEmpty()) ? specificRole : positionType.getDescription();
    }

    /**
     * {@inheritDoc}
     * Returns the specific role description of the player's position.
     * @return The specific role string (ex., "Center Back", "Goalkeeper").
     */
    @Override
    public String getDescription() {
        return specificRole; // Return the specific role, if set, otherwise the default from enum
    }

    /**
     * Returns the general type of the player's position.
     * @return The {@link PlayerPositionType} enum constant (ex., {@code GOALKEEPER}, {@code DEFENDER}).
     */
    public PlayerPositionType getPositionType() {
        return positionType;
    }

    /**
     * Returns the specific role description of the player's position.
     * @return The specific role string.
     */
    @Override
    public String toString() {
        return getDescription();
    }
}