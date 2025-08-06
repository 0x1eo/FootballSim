package pt.estg.lsirc.footballsim.impl.team; // Ensure this is the EXACT package

import com.ppstudios.footballmanager.api.contracts.player.IPlayer;
import com.ppstudios.footballmanager.api.contracts.player.IPlayerPosition;
import com.ppstudios.footballmanager.api.contracts.team.IClub;
import com.ppstudios.footballmanager.api.contracts.team.IPlayerSelector;
import org.json.JSONException;
import pt.estg.lsirc.footballsim.impl.data.ExporterHelper;
import pt.estg.lsirc.footballsim.impl.player.PlayerImpl;
import pt.estg.lsirc.footballsim.impl.player.PlayerPositionImpl;
import pt.estg.lsirc.footballsim.impl.player.PlayerPositionType;
import pt.estg.lsirc.footballsim.util.ArrayUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Implements the {@link IClub} interface, representing a football club in the simulation.
 * This class manages a club's basic information (name, code, country, founded year, stadium, logo)
 * and its player roster, allowing adding, removing, and retrieving players.
 * It validates if the club meets competition requirements (ex., enough players, a goalkeeper).
 * It also supports exporting club data, including the roster, to JSON.
 *
 * @see IClub
 * @see IPlayer
 * @see PlayerImpl
 * @see ExporterHelper
 */
public class ClubImpl implements IClub {
    /**
     * The full name of the football club (ex., "Sport Lisboa e Benfica").
     */
    private String name;
    /**
     * The short code or abbreviation for the club (ex., "SLB", "FCP").
     */
    private String code;
    /**
     * The country where the club is based.
     */
    private String country;
    /**
     * The year the club was founded.
     */
    private int foundedYear;
    /**
     * The name of the club's home stadium.
     */
    private String stadiumName;
    /**
     * A URL or path to the club's logo image.
     */
    private String logoUrl;

    /**
     * The internal array holding all the {@link IPlayer} objects in the club's roster.
     */
    private IPlayer[] players;
    /**
     * The current number of players in the club's roster.
     */
    private int playerCount;
    /**
     * The initial default capacity for the club's player roster array.
     */
    private static final int INITIAL_ROSTER_CAPACITY = 30;
    /**
     * The maximum number of players allowed in the club's roster.
     */
    private static final int MAX_ROSTER_CAPACITY = 50;

    /**
     * Creates a new {@code ClubImpl} with comprehensive details.
     * Initializes the club's data and sets up an empty player roster with an initial capacity of {@value #INITIAL_ROSTER_CAPACITY}.
     *
     * @param name        The full name of the club.
     * @param code        The short code of the club.
     * @param country     The country of the club.
     * @param foundedYear The year the club was founded.
     * @param stadiumName The name of the club's stadium.
     * @param logoUrl     The URL or path to the club's logo.
     */
    public ClubImpl(String name, String code, String country, int foundedYear, String stadiumName, String logoUrl) {
        this.name = name;
        this.code = code;
        this.country = country;
        this.foundedYear = foundedYear;
        this.stadiumName = stadiumName;
        this.logoUrl = logoUrl;
        this.players = new IPlayer[INITIAL_ROSTER_CAPACITY];
        this.playerCount = 0;
    }

    /**
     * {@inheritDoc}
     * @return The name of the club.
     */
    @Override public String getName() { return name; }
    /**
     * {@inheritDoc}
     * @return The short code of the club.
     */
    @Override public String getCode() { return code; }
    /**
     * {@inheritDoc}
     * @return The country of the club.
     */
    @Override public String getCountry() { return country; }
    /**
     * {@inheritDoc}
     * @return The year the club was founded.
     */
    @Override public int getFoundedYear() { return foundedYear; }
    /**
     * {@inheritDoc}
     * @return The name of the club's stadium.
     */
    @Override public String getStadiumName() { return stadiumName; }
    /**
     * {@inheritDoc}
     * @return The URL or path to the club's logo.
     */
    @Override public String getLogo() { return logoUrl; }
    /**
     * {@inheritDoc}
     * @return The current number of players in the club's roster.
     */
    @Override public int getPlayerCount() { return playerCount; }

    /**
     * {@inheritDoc}
     * Returns a defensive copy of the array containing all players currently in the club's roster.
     * @return An array of {@link IPlayer} objects. Returns an empty array if the roster is empty.
     */
    @Override
    public IPlayer[] getPlayers() {
        return ArrayUtils.copyOf(players, playerCount);
    }

    /**
     * {@inheritDoc}
     * Adds a new player to the club's roster.
     * Before adding, it checks that the player is not {@code null}, the roster has not reached its {@link #MAX_ROSTER_CAPACITY},
     * and the player is not already present.
     * If the roster is full, the underlying array is dynamically resized.
     *
     * @param player The {@link IPlayer} to add to the roster.
     * @throws IllegalArgumentException If the provided {@code player} is {@code null}.
     */
    @Override
    public void addPlayer(IPlayer player) {
        if (player == null) throw new IllegalArgumentException("Player cannot be null.");
        if (playerCount >= MAX_ROSTER_CAPACITY) {
            System.err.println("Club roster for " + name + " is full (Max: " + MAX_ROSTER_CAPACITY + "). Cannot add " + player.getName());
            return; // Roster is at max capacity
        }
        for (int i = 0; i < playerCount; i++) { // Check for duplicates
            if (players[i] != null && players[i].equals(player)) { // Ensure not null before equals
                // System.err.println("Player " + player.getName() + " is already in club " + this.name);
                return; // Don't add duplicates
            }
        }
        // If current array is full, resize it
        if (playerCount == players.length) {
            IPlayer[] newPlayers = new IPlayer[players.length + 15]; // Grow by 15 slots
            System.arraycopy(players, 0, newPlayers, 0, players.length);
            players = newPlayers;
        }
        players[playerCount++] = player; // Add player and increment count
    }

    /**
     * {@inheritDoc}
     * Checks if a specific player is currently part of this club's roster.
     * @param player The {@link IPlayer} to check for.
     * @return {@code true} if the player is in the roster, {@code false} otherwise (or if {@code player} is {@code null}).
     */
    @Override
    public boolean isPlayer(IPlayer player) {
        if (player == null) return false;
        // Uses a utility method to check for presence in an array
        return ArrayUtils.contains(this.players, player, this.playerCount);
    }

    /**
     * {@inheritDoc}
     * Removes a player from the club's roster.
     * If found, the player is removed, and the internal array is compacted.
     * @param player The {@link IPlayer} to remove.
     * @throws IllegalArgumentException If the provided {@code player} is {@code null} or if the player is not found.
     */
    @Override
    public void removePlayer(IPlayer player) {
        if (player == null) throw new IllegalArgumentException("Player to remove cannot be null.");
        int indexToRemove = -1;
        for (int i = 0; i < playerCount; i++) {
            if (players[i] != null && players[i].equals(player)) { // Ensure not null before equals
                indexToRemove = i;
                break;
            }
        }
        if (indexToRemove != -1) {
            // Shift elements to the left to fill the gap created by removal
            for (int i = indexToRemove; i < playerCount - 1; i++) {
                players[i] = players[i + 1];
            }
            players[--playerCount] = null; // Decrement count and nullify the last element
        } else {
            throw new IllegalArgumentException("Player " + player.getName() + " not found in club " + this.name);
        }
    }

    /**
     * {@inheritDoc}
     * Delegates player selection based on position to the provided {@link IPlayerSelector}.
     * This allows for flexible player selection strategies.
     *
     * @param selector The {@link IPlayerSelector} strategy to use.
     * @param position The {@link IPlayerPosition} for which a player is to be selected.
     * @return The selected {@link IPlayer}.
     * @throws IllegalArgumentException If {@code selector} or {@code position} is {@code null}.
     * @throws IllegalStateException    If the club's roster is empty.
     */
    @Override
    public IPlayer selectPlayer(IPlayerSelector selector, IPlayerPosition position) {
        if (selector == null) throw new IllegalArgumentException("Player selector cannot be null.");
        if (position == null) throw new IllegalArgumentException("Position cannot be null.");
        if (playerCount == 0) throw new IllegalStateException("Club " + name + " has no players.");
        return selector.selectPlayer(this, position); // Delegate selection logic
    }

    /**
     * {@inheritDoc}
     * Determines if the club is valid for competitions.
     * A club is valid if it has at least 11 players, including at least one {@link PlayerPositionType#GOALKEEPER}.
     * Warnings are printed to {@code System.err} if these conditions are not met.
     *
     * @return {@code true} if the club is valid, {@code false} otherwise.
     */
    @Override
    public boolean isValid() {
        if (playerCount < 11) { // A basic requirement for a football team
            System.err.println("Validation Warning: Club " + name + " has fewer than 11 players (" + playerCount + ")");
            return false;
        }
        // Check for at least one goalkeeper
        boolean hasGoalkeeper = false;
        for (int i = 0; i < playerCount; i++) {
            if (players[i] != null && players[i].getPosition() instanceof PlayerPositionImpl) {
                PlayerPositionImpl pos = (PlayerPositionImpl) players[i].getPosition();
                if (pos.getPositionType() == PlayerPositionType.GOALKEEPER) {
                    hasGoalkeeper = true;
                    break;
                }
            }
        }
        if (!hasGoalkeeper) {
            System.err.println("Validation Warning: Club " + name + " does not have a goalkeeper in its roster.");
            return false;
        }
        return true;
    }

    /**
     * {@inheritDoc}
     * Exports the club's data, including its details and full player roster, to a JSON file.
     * The filename is generated using the club's unique code (ex., {@code "SLB_club_data.json"}).
     *
     * @throws IOException If an I/O error occurs during file writing, or if there's an error during JSON object creation.
     */
    @Override
    public void exportToJson() throws IOException {
        try {
            ExporterHelper.exportToFile(toJsonObject(), code + "_club_data.json");
            // System.out.println("Exported club: " + name + " to " + code + "_club_data.json"); // Optional console feedback
        } catch (JSONException e) {
            // Re-throw JSONException as IOException, as per contract
            throw new IOException("Failed to generate JSON for club " + name + ": " + e.getMessage(), e);
        }
    }

    /**
     * Converts this {@code ClubImpl} to a {@link JSONObject}.
     * The JSON includes all key attributes: name, code, country, founded year, stadium, logo URL,
     * and a JSON array with detailed data of all players in its roster, plus the total player count.
     *
     * @return A {@link JSONObject} representing the entire club data.
     * @throws JSONException If an error occurs during JSON object creation or population.
     */
    public JSONObject toJsonObject() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("name", name);
        json.put("code", code);
        json.put("country", country);
        json.put("founded", foundedYear);
        json.put("stadium", stadiumName);
        json.put("logo", logoUrl);

        JSONArray playersArrayJson = new JSONArray();
        IPlayer[] currentPlayers = getPlayers(); // Get a correctly sized copy of active players
        for (IPlayer player : currentPlayers) {
            if (player instanceof PlayerImpl) {
                playersArrayJson.put(((PlayerImpl) player).toJsonObject()); // Call PlayerImpl's specific toJsonObject
            } else if (player != null) {
                // Fallback for generic IPlayer implementations, just add basic info
                JSONObject pJson = new JSONObject();
                pJson.put("name", player.getName());
                pJson.put("number", player.getNumber());
                playersArrayJson.put(pJson);
            }
        }
        json.put("players_roster", playersArrayJson);
        json.put("player_count", this.playerCount); // Include the actual player count
        return json;
    }

    /**
     * Returns a concise string representation of the club, showing its name and code.
     * Example: {@code "Sport Lisboa e Benfica (SLB)"}
     * @return A formatted string representing the club.
     */
    @Override
    public String toString() { return name + " (" + code + ")"; }
}