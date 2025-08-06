package pt.estg.lsirc.footballsim.impl.event;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Lists the types of events that can happen during a football match simulation.
 * Each type has a default human-readable description for use when no specific description is given.
 * TODO explain every type
 */
public enum EventType {
    /**
     * Represents a general or unspecified event.
     */
    GENERIC_EVENT("Evento Genérico"),
    /**
     * Represents the start of a match or half.
     */
    KICK_OFF("Pontapé de Saída"),
    /**
     * Represents an attempt to score a goal.
     */
    SHOT("Remate à Baliza"),
    /**
     * Represents a successful scoring event.
     */
    GOAL("Golo Marcado"),
    /**
     * Represents a goalkeeper's successful save of a shot.
     */
    SAVE("Defesa do Guarda-Redes"),
    /**
     * Represents a shot that did not result in a goal (ex., went wide, hit the post).
     */
    MISS("Remate Falhado/Ao Lado"),
    /**
     * Represents an infraction committed by a player.
     */
    FOUL("Falta Cometida"),
    /**
     * Represents a yellow card disciplinary action.
     */
    YELLOW_CARD("Cartão Amarelo"),
    /**
     * Represents a red card disciplinary action.
     */
    RED_CARD("Cartão Vermelho"),
    /**
     * Represents a player passing the ball to a teammate.
     */
    PASS("Passe Efetuado"),
    /**
     * Represents a defensive action where a player blocks or wins the ball.
     */
    INTERCEPTION("Interceção"),
    /**
     * Represents a corner kick awarded to a team.
     */
    CORNER_KICK("Pontapé de Canto"),
    /**
     * Represents a goal kick awarded to the defending team.
     */
    GOAL_KICK("Pontapé de Baliza"),
    /**
     * Represents a throw-in awarded due to the ball going out of bounds.
     */
    THROW_IN("Lançamento Lateral"),
    /**
     * Represents an offside infraction.
     */
    OFFSIDE("Fora de Jogo"),
    /**
     * Represents a player substitution during the match.
     */
    SUBSTITUTION("Substituição"),
    /**
     * Represents the end of the first half.
     */
    HALF_TIME("Apito para o Intervalo"),
    /**
     * Represents the final whistle, signifying the end of the match.
     */
    FULL_TIME("Apito Final do Jogo"),
    /**
     * Represents a player sustaining an injury.
     */
    INJURY("Lesão"),
    /**
     * Represents a penalty kick being awarded.
     */
    PENALTY_AWARDED("Grande Penalidade Assinalada"),
    /**
     * Represents a successful conversion of a penalty kick.
     * (This can be considered a specialized form of {@link #GOAL}).
     */
    PENALTY_SCORED("Grande Penalidade Convertida"),
    /**
     * Represents a penalty kick that was missed or saved.
     */
    PENALTY_MISSED("Grande Penalidade Falhada/Defendida");

    /**
     * The default descriptive string for this event type.
     */
    private final String defaultDescription;

    /**
     * Private constructor for the {@code EventType} enum.
     *
     * @param defaultDescription The default description for this event type.
     */
    EventType(String defaultDescription) {
        this.defaultDescription = defaultDescription;
    }

    /**
     * Gets the default description for this event type.
     *
     * @return The default descriptive string.
     */
    public String getDefaultDescription() {
        return defaultDescription;
    }

    /**
     * Converts a string to an {@code EventType} enum constant.
     * This method matches the string (case-insensitive) against the enum constant name or its default description.
     * If no match is found, a warning is printed to {@code System.err}, and {@link #GENERIC_EVENT} is returned.
     *
     * @param text The string to convert.
     * @return The matching {@code EventType}, or {@link #GENERIC_EVENT} if no match.
     */
    public static EventType fromString(String text) {
        for (EventType et : EventType.values()) {
            if (et.name().equalsIgnoreCase(text) || et.getDefaultDescription().equalsIgnoreCase(text)) {
                return et;
            }
        }
        System.err.println("Aviso: Tipo de evento desconhecido '" + text + "'. Usando GENERIC_EVENT.");
        return GENERIC_EVENT; // Fallback
    }
}