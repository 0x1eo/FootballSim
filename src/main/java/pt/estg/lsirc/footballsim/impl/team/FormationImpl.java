package pt.estg.lsirc.footballsim.impl.team;

import com.ppstudios.footballmanager.api.contracts.team.IFormation;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Implements the {@link IFormation} interface, representing a team's tactical setup.
 * This class defines a football formation based on a {@link FormationType} (ex., 4-4-2, 4-3-3).
 * It provides the formation's display name, its type, and calculates tactical advantage
 * against another formation.
 *
 * @see IFormation
 * @see FormationType
 */
public class FormationImpl implements IFormation {
    /**
     * The specific type of this formation, defining its structure (ex., 4-4-2).
     * This is mandatory and cannot be null.
     */
    private FormationType type;

    /**
     * Creates a new {@code FormationImpl} with the specified formation type.
     *
     * @param type The {@link FormationType} to assign. Cannot be {@code null}.
     * @throws IllegalArgumentException If {@code type} is {@code null}.
     */
    public FormationImpl(FormationType type) {
        if (type == null) {
            throw new IllegalArgumentException("FormationType cannot be null.");
        }
        this.type = type;
    }

    /**
     * {@inheritDoc}
     * Returns the human-readable display name (ex., "4-4-2 (Balanced)").
     * @return The display name of the formation.
     */
    @Override
    public String getDisplayName() {
        return type.getDisplayName();
    }

    /**
     * Returns the underlying {@link FormationType} enum constant for this formation.
     *
     * @return The {@link FormationType} of the formation.
     */
    public FormationType getType() {
        return type;
    }

    /**
     * {@inheritDoc}
     * Calculates the tactical advantage or disadvantage against another formation.
     * Advantage is based on comparing midfielders and forwards of this formation against
     * midfielders and defenders of {@code otherFormation}. Specific matchups can also
     * grant predefined bonuses/penalties. The result is capped between -10 and 10.
     *
     * @param otherFormation The {@link IFormation} to compare against. Must be a {@code FormationImpl}
     *                       for detailed comparison; otherwise, no advantage is assumed.
     * @return An integer representing the tactical advantage (positive for advantage, negative for disadvantage, zero for neutrality).
     *         The value is capped between -10 (significant disadvantage) and 10 (significant advantage).
     */
    @Override
    public int getTacticalAdvantage(IFormation otherFormation) {
        // Only compare against known FormationImpl types
        if (!(otherFormation instanceof FormationImpl)) {
            return 0; // No advantage against an unknown formation type
        }
        FormationImpl other = (FormationImpl) otherFormation;

        int advantage = 0;

        // Advantage based on midfield dominance
        if (this.type.getMidfieldersCount() > other.type.getMidfieldersCount()) {
            advantage += 5; // More midfielders, slight advantage
        } else if (this.type.getMidfieldersCount() < other.type.getMidfieldersCount()) {
            advantage -= 5; // Fewer midfielders, slight disadvantage
        }

        // Advantage based on attacking vs. defending numbers
        // More forwards than opponent's defenders might create an advantage
        if (this.type.getForwardsCount() > other.type.getDefendersCount()) {
            advantage += 3;
        }
        // Fewer defenders than opponent's forwards might create a disadvantage
        if (this.type.getDefendersCount() < other.type.getForwardsCount()) {
            advantage -=3;
        }

        // Example of specific formation matchups for tactical nuance
        // A 4-3-3 is generally more offensive, so it might have an advantage over a more defensive 5-3-2
        if (this.type == FormationType.F433 && other.type == FormationType.F532) advantage += 2;
        // Conversely, 5-3-2 against 4-3-3 implies a disadvantage for the 5-3-2 in attacking terms
        if (this.type == FormationType.F532 && other.type == FormationType.F433) advantage -= 2;

        // I actually don't know, that's what Google told me.
        // I have no clue what this means, I don't understand anything about soccer.
        // :(


        // Cap the total advantage/disadvantage to keep it within, what I assume, is a reasonable range
        return Math.max(-10, Math.min(10, advantage));
    }

    /**
     * Returns the formation's display name.
     * @return The same string as {@link #getDisplayName()}.
     */
    @Override
    public String toString() {
        return getDisplayName();
    }
}