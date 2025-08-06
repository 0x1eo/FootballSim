package pt.estg.lsirc.footballsim.impl.simulation;

import com.ppstudios.footballmanager.api.contracts.match.IMatch;
import com.ppstudios.footballmanager.api.contracts.player.IPlayer;
import com.ppstudios.footballmanager.api.contracts.simulation.MatchSimulatorStrategy;
import com.ppstudios.footballmanager.api.contracts.team.ITeam;
import pt.estg.lsirc.footballsim.impl.event.EventImpl;
import pt.estg.lsirc.footballsim.impl.event.EventType;
import pt.estg.lsirc.footballsim.impl.event.GoalEventImpl;
import pt.estg.lsirc.footballsim.impl.match.MatchImpl;
import pt.estg.lsirc.footballsim.impl.player.PlayerImpl;
import pt.estg.lsirc.footballsim.impl.player.PlayerPositionImpl;
import pt.estg.lsirc.footballsim.impl.player.PlayerPositionType;

import java.util.Random;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Implements the {@link MatchSimulatorStrategy} interface, providing a simplified
 * football match simulation.
 * This strategy simulates a match minute by minute, generating events like shots, goals,
 * passes, and fouls based on probabilities influenced by team strengths and player attributes.
 * It determines match outcomes and records events within the {@link IMatch} object.
 * It uses a probabilistic approach for game dynamics.
 *
 * @see MatchSimulatorStrategy
 * @see IMatch
 * @see ITeam
 * @see IPlayer
 * @see EventImpl
 * @see GoalEventImpl
 */
public class DefaultMatchSimulatorStrategy implements MatchSimulatorStrategy {

    /**
     * A {@link Random} instance used for all probabilistic decisions in the simulation.
     */
    private Random random = new Random();
    /**
     * The total duration of a match in minutes, typically 90.
     */
    private static final int MATCH_DURATION_MINUTES = 90;
    /**
     * The base probability (per minute) that any event will occur. This probability
     * is adjusted by overall team strength.
     */
    private static final double BASE_EVENT_PROBABILITY_PER_MINUTE = 0.15;
    /**
     * The base probability that a shot on goal will result in a goal. This is adjusted
     * by player and goalkeeper skills.
     */
    private static final double BASE_GOAL_PROBABILITY_GIVEN_SHOT = 0.20;

    /**
     * {@inheritDoc}
     * Simulates a single football match minute by minute.
     * It validates the match and teams, calculates event probabilities based on team strengths,
     * generates various match events (shots, goals, fouls, etc.) for each minute,
     * records scores, and marks the match as played upon completion.
     *
     * @param match The {@link IMatch} object to be simulated. It must be valid and not yet played.
     */
    @Override
    public void simulate(IMatch match) {
        if (match == null) {
            System.err.println("MatchSimulator: Tentativa de simular um jogo nulo.");
            return;
        }
        if (match.isPlayed()) {
            System.err.println("MatchSimulator: O jogo " + match + " já foi jogado.");
            return;
        }
        // Validate match setup before proceeding
        if (!match.isValid()) {
            System.err.println("MatchSimulator: Configuração do jogo inválida para simulação: " + match.getHomeClub().getCode() + " vs " + match.getAwayClub().getCode() + ". Requisitos: clubes e equipas válidas com >=11 jogadores.");
            // Reset state and mark as played so it's not tried again, ex., in a full season simulation
            if (match instanceof MatchImpl) { // Cast to access concrete reset method
                ((MatchImpl)match).resetMatchState();
            }
            match.setPlayed(); // Mark as played even if not fully simulated due to invalidity
            return;
        }

        ITeam homeTeam = match.getHomeTeam();
        ITeam awayTeam = match.getAwayTeam();

        // Additional check for player count if isValid() didn't cover it or if team changed post-validation
        if (homeTeam.getPlayers().length < 11 || awayTeam.getPlayers().length < 11) {
            System.err.println("MatchSimulator: Equipas não têm jogadores suficientes no plantel para o jogo " + match.getHomeClub().getCode() + " vs " + match.getAwayClub().getCode() + ". Requer 11 jogadores por equipa.");
            if (match instanceof MatchImpl) {
                ((MatchImpl)match).resetMatchState();
            }
            match.setPlayed();
            return;
        }

        // Calculate initial team strengths, factoring in tactical advantage
        int homeStrength = homeTeam.getTeamStrength();
        int awayStrength = awayTeam.getTeamStrength();

        int tacticalAdvantageHome = 0;
        if (homeTeam.getFormation() != null && awayTeam.getFormation() != null) {
            // Get tactical advantage based on formation matchup
            tacticalAdvantageHome = homeTeam.getFormation().getTacticalAdvantage(awayTeam.getFormation());
        }
        // Adjust strengths based on tactical advantage
        homeStrength += tacticalAdvantageHome;
        awayStrength -= tacticalAdvantageHome;

        // Ensure strengths remain positive
        homeStrength = Math.max(1, homeStrength);
        awayStrength = Math.max(1, awayStrength);

        // Add initial event for the match kick-off
        match.addEvent(new EventImpl(0, EventType.KICK_OFF, "Início do jogo..."));

        // Loop through each minute of the match
        for (int minute = 1; minute <= MATCH_DURATION_MINUTES; minute++) {
            // Determine if an event occurs in this minute based on probability and overall strength
            double totalStrengthFactor = ( (double)(homeStrength + awayStrength) / 150.0); // Normalize strength for factor
            if (random.nextDouble() < BASE_EVENT_PROBABILITY_PER_MINUTE * totalStrengthFactor ) {
                ITeam currentAttackingTeam;
                ITeam currentDefendingTeam;

                // Determine which team is currently attacking based on their relative strengths
                double homeEventProb = (double) homeStrength / (homeStrength + awayStrength);
                if (random.nextDouble() < homeEventProb) {
                    currentAttackingTeam = homeTeam;
                    currentDefendingTeam = awayTeam;
                } else {
                    currentAttackingTeam = awayTeam;
                    currentDefendingTeam = homeTeam;
                }
                // Generate a specific random event
                generateRandomEventForTeam(match, minute, currentAttackingTeam, currentDefendingTeam);
            }

            // Add half-time event
            if (minute == 45) {
                if(match instanceof MatchImpl){ // Check type before casting to get scores
                    match.addEvent(new EventImpl(minute, EventType.HALF_TIME, "Intervalo. Resultado: " +
                            ((MatchImpl)match).getHomeScore() + " - " + ((MatchImpl)match).getAwayScore() ));
                } else {
                    match.addEvent(new EventImpl(minute, EventType.HALF_TIME, "Intervalo."));
                }
            }
        }
        // Add full-time event at the end of the match duration
        if(match instanceof MatchImpl){
            match.addEvent(new EventImpl(MATCH_DURATION_MINUTES, EventType.FULL_TIME, "Fim do Jogo! Resultado Final: " +
                    ((MatchImpl)match).getHomeScore() + " - " + ((MatchImpl)match).getAwayScore() ));
        } else {
            match.addEvent(new EventImpl(MATCH_DURATION_MINUTES, EventType.FULL_TIME, "Fim do Jogo!"));
        }
        match.setPlayed(); // Mark the match as completed
    }

    /**
     * Generates a specific type of random event (goal, shot, pass, foul, penalty)
     * for a given minute during a match, involving an attacking and defending team.
     * The event type is determined probabilistically, and player attributes (shooting, reflexes)
     * are factored into the success chance for shots/goals.
     *
     * @param iMatch          The {@link IMatch} object where the event will be added. Expected to be a {@link MatchImpl} instance.
     * @param minute          The minute in the match when the event occurs.
     * @param attackingTeam   The {@link ITeam} that is in possession or initiating the event.
     * @param defendingTeam   The {@link ITeam} that is defending against the event.
     */
    private void generateRandomEventForTeam(IMatch iMatch, int minute, ITeam attackingTeam, ITeam defendingTeam) {
        // Cast to MatchImpl to access concrete score recording methods
        MatchImpl matchImplInstance = (iMatch instanceof MatchImpl) ? (MatchImpl) iMatch : null;

        double eventTypeRoll = random.nextDouble();
        // Select a random attacking player, preferring forwards or midfielders for offensive actions
        IPlayer eventPlayer = getRandomPlayerFromSquad(attackingTeam, PlayerPositionType.FORWARD, PlayerPositionType.MIDFIELDER);

        if (eventPlayer == null) {
            // If no suitable player found, just log a generic possession event
            iMatch.addEvent(new EventImpl(minute, EventType.GENERIC_EVENT, "Posse de bola para " + attackingTeam.getClub().getCode() + ", sem progresso."));
            return;
        }

        // Logic for different event types based on probability roll
        if (eventTypeRoll < 0.02 && matchImplInstance != null) { // Small chance for a penalty
            iMatch.addEvent(new EventImpl(minute, EventType.PENALTY_AWARDED, "Penalti para " + attackingTeam.getClub().getCode() + "!"));
            if (random.nextDouble() < 0.75) { // 75% chance to score a penalty
                // Add a GoalEvent, recording the scorer and the attacking team
                iMatch.addEvent(new GoalEventImpl(minute, eventPlayer, attackingTeam));
                // Update match score using concrete MatchImpl methods
                if(attackingTeam.getClub().equals(matchImplInstance.getHomeClub())) {
                    matchImplInstance.recordGoalForHomeTeam(eventPlayer);
                } else {
                    matchImplInstance.recordGoalForAwayTeam(eventPlayer);
                }
                iMatch.addEvent(new EventImpl(minute, EventType.PENALTY_SCORED, "GOLO de Penalti! Marcado por " + eventPlayer.getName()));
            } else {
                iMatch.addEvent(new EventImpl(minute, EventType.PENALTY_MISSED, "Penalti falhado por " + eventPlayer.getName() + "!"));
            }
        } else if (eventTypeRoll < 0.50 && matchImplInstance != null) { // Higher chance for a regular shot
            PlayerImpl shooter = (eventPlayer instanceof PlayerImpl) ? (PlayerImpl) eventPlayer : null;
            if (shooter == null) { // Fallback if player somehow isn't PlayerImpl
                iMatch.addEvent(new EventImpl(minute, EventType.SHOT, "Tentativa de remate (" + attackingTeam.getClub().getCode() + ").", false));
                return;
            }

            IPlayer defenderGk = getGoalkeeper(defendingTeam);
            PlayerImpl gk = (defenderGk instanceof PlayerImpl) ? (PlayerImpl) defenderGk : null;

            int shooterSkill = shooter.getShooting();
            // Default GK reflexes if none found or not PlayerImpl
            int gkReflexes = (gk != null) ? gk.getReflexes() : 30; // Use a base value if GK not found/valid

            // Calculate shot success probability: influenced by shooter skill, GK reflexes, and stamina
            double shotSuccessProb = BASE_GOAL_PROBABILITY_GIVEN_SHOT +
                    (shooterSkill - gkReflexes) * 0.006 + // Skill difference impact
                    (shooter.getStamina() / 2000.0); // Stamina provides a small bonus

            // Clamp probability within reasonable bounds
            shotSuccessProb = Math.max(0.05, Math.min(0.85, shotSuccessProb));

            if (random.nextDouble() < shotSuccessProb) {
                // Goal scored
                iMatch.addEvent(new GoalEventImpl(minute, shooter, attackingTeam)); // Record GoalEvent
                // Update match score
                if(attackingTeam.getClub().equals(matchImplInstance.getHomeClub())) {
                    matchImplInstance.recordGoalForHomeTeam(shooter);
                } else {
                    matchImplInstance.recordGoalForAwayTeam(shooter);
                }
            } else {
                // Shot missed or saved
                iMatch.addEvent(new EventImpl(minute, EventType.SHOT, "Remate de " + shooter.getName() + " (" + attackingTeam.getClub().getCode() + ") defendido ou ao lado.", false));
            }
        } else if (eventTypeRoll < 0.80) { // Chance for a pass/interception
            // Select a receiver for the pass, excluding the passer
            IPlayer receiver = getRandomPlayerFromSquad(attackingTeam, PlayerPositionType.FORWARD, PlayerPositionType.MIDFIELDER, eventPlayer);
            PlayerImpl passer = (eventPlayer instanceof PlayerImpl) ? (PlayerImpl) eventPlayer : null;

            // Pass success probability: based on passer's passing skill
            if (receiver != null && passer != null && random.nextDouble() < ( (double)passer.getPassing()/100.0 ) * 0.8 + 0.1) {
                iMatch.addEvent(new EventImpl(minute, EventType.PASS, "Passe de " + eventPlayer.getName() + " para " + receiver.getName() + " (" + attackingTeam.getClub().getCode() + ")."));
            } else {
                iMatch.addEvent(new EventImpl(minute, EventType.INTERCEPTION, "Passe de " + eventPlayer.getName() + " (" + attackingTeam.getClub().getCode() + ") interceptado."));
            }
        } else { // Remaining probability for a foul
            iMatch.addEvent(new EventImpl(minute, EventType.FOUL, "Falta cometida por " + eventPlayer.getName() + " (" + attackingTeam.getClub().getCode() + ")."));
        }
    }

    /**
     * Selects a random player from a team's squad, prioritizing specific positions.
     * This overloaded method calls {@link #getRandomPlayerFromSquad(ITeam, PlayerPositionType, PlayerPositionType, IPlayer)}
     * without excluding any player.
     *
     * @param team      The {@link ITeam} from which to select a player.
     * @param prefPos1  The first preferred player position type.
     * @param prefPos2  The second preferred player position type.
     * @return A randomly selected {@link IPlayer} from the team's squad, or {@code null} if no suitable player is found.
     */
    private IPlayer getRandomPlayerFromSquad(ITeam team, PlayerPositionType prefPos1, PlayerPositionType prefPos2) {
        return getRandomPlayerFromSquad(team, prefPos1, prefPos2, null);
    }

    /**
     * Selects a random player from a team's squad.
     * It first attempts to find players matching {@code prefPos1} or {@code prefPos2}.
     * If found, one is randomly chosen. Otherwise, it falls back to selecting any random player.
     * An {@code excludePlayer} can be specified to prevent selecting that player.
     *
     * @param team         The {@link ITeam} from which to select a player.
     * @param prefPos1     The first preferred player position type.
     * @param prefPos2     The second preferred player position type.
     * @param excludePlayer An {@link IPlayer} to exclude from selection. Can be {@code null}.
     * @return A randomly selected {@link IPlayer} from the team's squad, or {@code null} if the squad is empty
     *         or no suitable player (considering exclusions) can be found.
     */
    private IPlayer getRandomPlayerFromSquad(ITeam team, PlayerPositionType prefPos1, PlayerPositionType prefPos2, IPlayer excludePlayer) {
        if (team == null || team.getPlayers() == null || team.getPlayers().length == 0) return null;

        IPlayer[] players = team.getPlayers();
        if (players.length == 0) return null; // Defensive check for empty array after null check

        IPlayer[] candidates = new IPlayer[players.length]; // Temporary array for preferred candidates
        int candidateCount = 0;

        // First, try to find players in preferred positions, excluding the specified player
        for (IPlayer p : players) {
            if (p == null || p.equals(excludePlayer)) continue; // Skip null players or the excluded player

            if (p.getPosition() instanceof PlayerPositionImpl) {
                PlayerPositionType actualPosType = ((PlayerPositionImpl) p.getPosition()).getPositionType();
                if (actualPosType == prefPos1 || actualPosType == prefPos2) {
                    candidates[candidateCount++] = p;
                }
            }
        }
        // If preferred candidates found, return a random one from them
        if (candidateCount > 0) return candidates[random.nextInt(candidateCount)];

        // Fallback: If no preferred position players were found, select any random player
        // (as long as they are not the excluded player)

        // Handle cases where only excluded player remains or squad is too small
        if (excludePlayer != null && players.length == 1 && players[0].equals(excludePlayer)) return null;
        if (players.length == 0 || (players.length == 1 && excludePlayer != null && players[0].equals(excludePlayer))) return null;

        IPlayer randomPlayer;
        int attempts = 0;
        // Loop to ensure a non-excluded player is picked, or to prevent infinite loops if only excluded player exists
        do {
            randomPlayer = players[random.nextInt(players.length)];
            attempts++;
            if (randomPlayer == null) continue; // Skip if a null player was in the array
            // If only one player left and it's the excluded one, no other option
            if (excludePlayer != null && randomPlayer.equals(excludePlayer) && players.length == 1) return null;
        } while (excludePlayer != null && randomPlayer.equals(excludePlayer) && attempts < players.length * 2 + 5); // Limit attempts

        // If after attempts, we still have the excluded player, or no valid player was found
        return (excludePlayer != null && randomPlayer.equals(excludePlayer)) ? null : randomPlayer;
    }

    /**
     * Finds and returns the goalkeeper from a given team's squad.
     * It identifies the player with the {@link PlayerPositionType#GOALKEEPER} role.
     * If no specific goalkeeper is found, it falls back to returning the first player in the squad (if any).
     *
     * @param team The {@link ITeam} to find the goalkeeper from.
     * @return The {@link IPlayer} identified as the goalkeeper, or the first player in the squad
     *         as a fallback, or {@code null} if the team has no players.
     */
    private IPlayer getGoalkeeper(ITeam team) {
        if(team == null || team.getPlayers() == null || team.getPlayers().length == 0) return null;
        for (IPlayer p : team.getPlayers()) {
            if (p != null && p.getPosition() instanceof PlayerPositionImpl &&
                    ((PlayerPositionImpl) p.getPosition()).getPositionType() == PlayerPositionType.GOALKEEPER) {
                return p;
            }
        }
        // Fallback: if no explicit GK, return the first player in the squad
        return (team.getPlayers().length > 0 && team.getPlayers()[0] != null) ? team.getPlayers()[0] : null;
    }

}