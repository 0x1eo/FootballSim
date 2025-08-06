package pt.estg.lsirc.footballsim.impl.team;

import com.ppstudios.footballmanager.api.contracts.player.IPlayer;
import com.ppstudios.footballmanager.api.contracts.player.IPlayerPosition;
import com.ppstudios.footballmanager.api.contracts.team.IClub;
import com.ppstudios.footballmanager.api.contracts.team.IFormation;
import com.ppstudios.footballmanager.api.contracts.team.ITeam;
import pt.estg.lsirc.footballsim.impl.data.ExporterHelper;
import pt.estg.lsirc.footballsim.impl.player.PlayerImpl;
import pt.estg.lsirc.footballsim.impl.player.PlayerPositionImpl;
import pt.estg.lsirc.footballsim.impl.player.PlayerPositionType;
import pt.estg.lsirc.footballsim.util.ArrayUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;
import java.io.IOException;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Implements the {@link ITeam} interface. This class represents a football team for a specific match,
 * including its {@link IClub}, tactical {@link IFormation}, and selected players (squad).
 * It manages the squad, sets the formation, and calculates the team's strength based on player attributes.
 * It also exports match-specific team data to JSON.
 *
 * @see ITeam
 * @see IClub
 * @see IFormation
 * @see IPlayer
 */
public class TeamImpl implements ITeam {

    /**
     * The club this team belongs to. This reference is immutable after construction.
     */
    private IClub club;
    /**
     * The tactical formation adopted for the match. Can be null initially.
     */
    private IFormation formation;
    /**
     * The array of players selected for this team's squad in a match (starters and substitutes).
     */
    private IPlayer[] squadPlayers;
    /**
     * The current number of players in the {@link #squadPlayers} array.
     */
    private int squadPlayerCount;
    /**
     * The default maximum capacity for a match-day squad.
     */
    private static final int DEFAULT_SQUAD_CAPACITY = 23;

    /**
     * Creates a new {@code TeamImpl} instance.
     * It associates the team with a club and an initial formation. The squad starts empty,
     * with a predefined maximum capacity.
     *
     * @param club      The {@link IClub} to which this team belongs. Cannot be {@code null}.
     * @param formation The initial {@link IFormation} for the team. Can be {@code null} if the formation is to be set later.
     * @throws IllegalArgumentException If the provided {@code club} is {@code null}.
     */
    public TeamImpl(IClub club, IFormation formation) {
        if (club == null) {
            throw new IllegalArgumentException("Clube não pode ser nulo para uma equipa.");
        }
        this.club = club;
        this.formation = formation; // Can be null initially
        this.squadPlayers = new IPlayer[DEFAULT_SQUAD_CAPACITY];
        this.squadPlayerCount = 0;
    }

    /**
     * {@inheritDoc}
     * @return The {@link IClub} associated with this team.
     */
    @Override
    public IClub getClub() {
        return this.club;
    }

    /**
     * {@inheritDoc}
     * @return The {@link IFormation} currently set for this team. Can be {@code null}.
     */
    @Override
    public IFormation getFormation() {
        return this.formation;
    }

    /**
     * {@inheritDoc}
     * Sets or updates the tactical formation for this team.
     * @param formation The new {@link IFormation} to set. Can be {@code null} to unset.
     */
    @Override
    public void setFormation(IFormation formation) {
        // API allows null, so no null check here for the parameter itself
        this.formation = formation;
    }

    /**
     * {@inheritDoc}
     * Returns a copy of the array containing all players currently in this specific match squad.
     * This prevents external modification.
     * @return An array of {@link IPlayer} objects in the squad. Returns an empty array if the squad is empty.
     */
    @Override
    public IPlayer[] getPlayers() {
        // Returns a copy of the array containing only the actual players added to this squad
        return ArrayUtils.copyOf(this.squadPlayers, this.squadPlayerCount);
    }

    /**
     * Gets the current number of players in this team's squad for a match.
     *
     * @return The number of players in the squad.
     */
    public int getSquadPlayerCount() {
        return this.squadPlayerCount;
    }

    /**
     * {@inheritDoc}
     * Adds a player to this team's squad for a match.
     * It verifies the player is not {@code null}, the squad has capacity (up to {@link #DEFAULT_SQUAD_CAPACITY}),
     * and the player is not a duplicate. If full or a duplicate, an {@link IllegalStateException} is thrown.
     *
     * @param player The {@link IPlayer} to add to the squad.
     * @throws IllegalArgumentException If the provided {@code player} is {@code null}.
     * @throws IllegalStateException If the squad is full or the player is already in the squad.
     */
    @Override
    public void addPlayer(IPlayer player) {
        if (player == null) {
            throw new IllegalArgumentException("Jogador a adicionar ao plantel não pode ser nulo.");
        }
        if (squadPlayerCount >= squadPlayers.length) {
            // For a fixed match-day squad size, exceeding capacity is an error.
            throw new IllegalStateException("Plantel da equipa para o jogo está cheio (Capacidade: " + squadPlayers.length +
                    "). Não é possível adicionar " + player.getName());
        }
        // Check for duplicates within this specific squad
        for (int i = 0; i < squadPlayerCount; i++) {
            if (squadPlayers[i] != null && squadPlayers[i].equals(player)) {
                throw new IllegalStateException("Jogador " + player.getName() + " já está neste plantel.");
            }
        }
        squadPlayers[squadPlayerCount++] = player; // Add player and increment count
    }

    /**
     * {@inheritDoc}
     * Counts the number of players in this squad assigned to a specific player position.
     * @param position The {@link IPlayerPosition} to count players for.
     * @return The number of players in the squad with the specified position.
     */
    @Override
    public int getPositionCount(IPlayerPosition position) {
        if (position == null) return 0;
        int count = 0;
        for (int i = 0; i < this.squadPlayerCount; i++) {
            if (this.squadPlayers[i] != null && this.squadPlayers[i].getPosition() != null &&
                    this.squadPlayers[i].getPosition().equals(position)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Counts players in this squad by their general base position type (ex., Goalkeeper, Defender).
     * Useful for validating against formation requirements.
     *
     * @param basePosition The {@link PlayerPositionType} to count players for.
     * @return The number of players in the squad matching that base position type.
     */
    public int getPlayerCountByBasePosition(PlayerPositionType basePosition) {
        if (basePosition == null) return 0;
        int count = 0;
        for (int i = 0; i < squadPlayerCount; i++) {
            IPlayer currentPlayer = squadPlayers[i];
            if (currentPlayer != null && currentPlayer.getPosition() instanceof PlayerPositionImpl) {
                PlayerPositionImpl pos = (PlayerPositionImpl) currentPlayer.getPosition();
                if (pos.getPositionType() == basePosition) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * {@inheritDoc}
     * Checks if adding another player of a specific position is valid for the team's current formation.
     * This assumes a specific formation (ex., {@link FormationImpl}) and player position
     * implementation (ex., {@link PlayerPositionImpl}) to determine available slots based on the formation's
     * player distribution.
     * Ends up not being used.
     *
     * @param position The {@link IPlayerPosition} of the player to check.
     * @return {@code true} if adding a player with this position is valid based on the formation's structure and current squad numbers, {@code false} otherwise.
     */
    @Override
    public boolean isValidPositionForFormation(IPlayerPosition position) {
        // Cannot validate if formation or position are not concrete implementations
        if (this.formation == null || !(this.formation instanceof FormationImpl) ||
                position == null || !(position instanceof PlayerPositionImpl)) {
            // System.err.println("isValidPositionForFormation: Formação ou posição inválida para verificação.");
            return false;
        }
        FormationImpl formImpl = (FormationImpl) this.formation;
        PlayerPositionImpl playerPosImpl = (PlayerPositionImpl) position;

        // Get the current count of players *already in this squad* for that general base position type
        int currentCountInSquadForBasePos = getPlayerCountByBasePosition(playerPosImpl.getPositionType());

        // Check if there's still room for this position type based on the formation's requirements
        switch (playerPosImpl.getPositionType()) {
            case GOALKEEPER:
                return currentCountInSquadForBasePos < 1; // Typically, only 1 GK in starting 11
            case DEFENDER:
                return currentCountInSquadForBasePos < formImpl.getType().getDefendersCount();
            case MIDFIELDER:
                return currentCountInSquadForBasePos < formImpl.getType().getMidfieldersCount();
            case FORWARD:
            case STRIKER: // Group FORWARD and STRIKER types when checking against formation's forward count
                int totalForwardsInSquad = getPlayerCountByBasePosition(PlayerPositionType.FORWARD) +
                        getPlayerCountByBasePosition(PlayerPositionType.STRIKER);
                return totalForwardsInSquad < formImpl.getType().getForwardsCount();
            default:
                return false; // Unknown position type
        }
    }

    /**
     * {@inheritDoc}
     * Calculates the team's overall strength based on combined player attributes in the current squad.
     * Player skills are weighted differently by position (ex., goalkeeping for GKs, defensive for defenders).
     *
     * @return An integer representing the calculated team strength. Returns 0 if the squad is empty.
     */
    @Override
    public int getTeamStrength() {
        if (squadPlayerCount == 0) return 0;
        long totalSkillSum = 0;
        int playersConsidered = 0;

        for (int i = 0; i < this.squadPlayerCount; i++) {
            IPlayer p = this.squadPlayers[i];
            if (p == null) continue; // Skip null players

            long playerStrength = (long)p.getShooting() + p.getPassing() + p.getStamina() + p.getSpeed();
            int skillDivisor = 4; // Base divisor for general outfield players

            if (p instanceof PlayerImpl) { // Check for specific implementation to access more attributes
                PlayerImpl pImpl = (PlayerImpl) p;
                if (p.getPosition() instanceof PlayerPositionImpl) {
                    PlayerPositionImpl pos = (PlayerPositionImpl) p.getPosition();
                    if (pos.getPositionType() == PlayerPositionType.GOALKEEPER) {
                        playerStrength += (long)pImpl.getGoalkeeping() * 2 + pImpl.getReflexes(); // Goalkeeping weighted more
                        skillDivisor += 3; // Increase divisor for GK-specific skills
                    } else if (pos.getPositionType() == PlayerPositionType.DEFENDER) {
                        playerStrength += (long)pImpl.getDefenseAttribute() * 1.5; // Defense weighted more
                        skillDivisor += 1; // Increase divisor for defensive skill
                    }
                }
            }
            totalSkillSum += (playerStrength / Math.max(1, skillDivisor)); // Average of relevant skills for each player
            playersConsidered++;
        }
        if (playersConsidered == 0) return 0; // Avoid division by zero
        return (int) (totalSkillSum / playersConsidered); // Average team strength
    }


    /**
     * {@inheritDoc}
     * Exports the team's match-specific data (club, formation, and squad details) to a JSON file.
     * The filename is generated from the club's code (ex., {@code SLB_match_squad.json}).
     *
     * @throws IOException If an I/O error occurs during the file writing process,
     *                     or if there's an issue converting the team data to a JSON object.
     */
    @Override
    public void exportToJson() throws IOException {
        try {
            ExporterHelper.exportToFile(this.toJsonObject(),
                    (club != null ? club.getCode() : "UNKNOWN_CLUB") + "_match_squad.json");
            System.out.println("Dados do plantel para jogo exportados para: " + (club != null ? club.getCode() : "UNKNOWN_CLUB") + "_match_squad.json");
        } catch (JSONException e) {
            throw new IOException("Erro ao criar JSON para TeamImpl: " + e.getMessage(), e);
        }
    }

    /**
     * Converts this {@code TeamImpl} object to a {@link JSONObject}.
     * The JSON includes the associated club's code and name, the formation's
     * display name (if set), a detailed list of players in the match squad,
     * the squad's player count, and the calculated team strength.
     *
     * @return A {@link JSONObject} representing the team's match-specific data.
     * @throws JSONException If an error occurs during the creation or population of the JSON object.
     */
    public JSONObject toJsonObject() throws JSONException {
        JSONObject json = new JSONObject();
        if (club != null) {
            json.put("club_code", club.getCode());
            json.put("club_name", club.getName());
        }
        json.put("formation_display_name", formation != null ? formation.getDisplayName() : JSONObject.NULL);

        JSONArray playersArrayJson = new JSONArray();
        for (int i = 0; i < squadPlayerCount; i++) {
            if (squadPlayers[i] instanceof PlayerImpl) {
                playersArrayJson.put(((PlayerImpl)squadPlayers[i]).toJsonObject()); // Call PlayerImpl's toJsonObject
            } else if (squadPlayers[i] != null) {
                // Fallback for generic IPlayer implementations
                JSONObject pJson = new JSONObject();
                pJson.put("name", squadPlayers[i].getName());
                pJson.put("number", squadPlayers[i].getNumber());
                if(squadPlayers[i].getPosition() != null) pJson.put("position", squadPlayers[i].getPosition().getDescription());
                playersArrayJson.put(pJson);
            }
        }
        json.put("squad_player_list_for_match", playersArrayJson);
        json.put("squad_player_count_for_match", squadPlayerCount);
        json.put("calculated_squad_strength", getTeamStrength());
        return json;
    }

    /**
     * Returns a string representation of the team.
     * The format includes the club's name, formation, calculated strength, and squad size.
     * Example: {@code Sport Lisboa e Benfica jogando 4-4-2 (Força: 85, Jogadores no plantel: 23)}
     * @return A formatted string describing the team.
     */
    @Override
    public String toString() {
        return (club != null ? club.getName() : "Equipa Desconhecida") +
                " jogando " + (formation != null ? formation.getDisplayName() : "Formação N/A") +
                " (Força: " + getTeamStrength() + ", Jogadores no plantel: " + squadPlayerCount + ")";
    }
}