package pt.estg.lsirc.footballsim.impl.player;

import com.ppstudios.footballmanager.api.contracts.player.IPlayer;
import com.ppstudios.footballmanager.api.contracts.player.IPlayerPosition;
import com.ppstudios.footballmanager.api.contracts.player.PreferredFoot;
import pt.estg.lsirc.footballsim.impl.data.ExporterHelper; // Corrected package

import org.json.JSONObject;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.util.Random;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Implements {@link IPlayer}, representing a football player.
 * It stores biographical data and core attributes (ex., shooting, speed, defense, goalkeeping).
 * Attributes are randomly initialized based on the player's position, creating varied rosters.
 * Provides methods to access and set player data, calculate age, and convert player data to JSON.
 *
 * @see IPlayer
 * @see IPlayerPosition
 * @see PlayerPositionImpl
 * @see PreferredFoot
 */
public class PlayerImpl implements IPlayer {
    /**
     * The full name of the player.
     */
    private String name;
    /**
     * The player's date of birth. Used to calculate age.
     */
    private LocalDate birthDate;
    /**
     * The player's nationality.
     */
    private String nationality;
    /**
     * The player's primary playing position on the field.
     */
    private IPlayerPosition position;
    /**
     * A URL or path to the player's photo.
     */
    private String photoUrl;
    /**
     * The player's jersey number.
     */
    private int number;
    /**
     * The player's height in centimeters.
     */
    private float heightCm;
    /**
     * The player's weight in kilograms.
     */
    private float weightKg;
    /**
     * The player's preferred foot (ex., Left, Right, Both).
     */
    private PreferredFoot preferredFoot;

    // Core football attributes
    /**
     * Player's shooting ability (0-100).
     */
    private int shooting;
    /**
     * Player's passing ability (0-100).
     */
    private int passing;
    /**
     * Player's stamina/endurance (0-100).
     */
    private int stamina;
    /**
     * Player's speed (0-100).
     */
    private int speed;
    /**
     * Player's goalkeeping ability (0-100). Relevant for goalkeepers.
     */
    private int goalkeeping;
    /**
     * Player's defensive ability (0-100). Relevant for defenders.
     */
    private int defense;
    /**
     * Player's reflexes (0-100). Relevant for goalkeepers.
     */
    private int reflexes;

    /**
     * A static {@link Random} instance used for generating random player attributes.
     */
    private static final Random random = new Random();

    /**
     * Creates a new {@code PlayerImpl} with basic biographical information.
     * This constructor automatically generates random values for attributes
     * (shooting, passing, stamina, speed, goalkeeping, defense, reflexes, height, weight,
     * and preferred foot). Attribute ranges are influenced by the player's
     * assigned {@link IPlayerPosition} (ex., goalkeepers have higher goalkeeping stats).
     *
     * @param name        The full name of the player.
     * @param birthDate   The player's date of birth. Can be {@code null} if unknown.
     * @param nationality The player's nationality.
     * @param position    The player's primary playing position.
     * @param photoUrl    A URL or path to the player's photo.
     * @param number      The player's jersey number.
     */
    public PlayerImpl(String name, LocalDate birthDate, String nationality, IPlayerPosition position,
                      String photoUrl, int number) {
        this.name = name;
        this.birthDate = birthDate;
        this.nationality = nationality;
        this.position = position;
        this.photoUrl = photoUrl;
        this.number = number;

        // Initialize general attributes with random values
        this.shooting = 50 + random.nextInt(41); // 50-90
        this.passing = 50 + random.nextInt(41);  // 50-90
        this.stamina = 60 + random.nextInt(40);  // 60-99
        this.speed = 50 + random.nextInt(50);    // 50-99

        // Initialize position-specific attributes
        if (position instanceof PlayerPositionImpl &&
                ((PlayerPositionImpl) position).getPositionType() == PlayerPositionType.GOALKEEPER) {
            this.goalkeeping = 65 + random.nextInt(35); // 65-99
            this.reflexes = 65 + random.nextInt(35);    // 65-99
            this.defense = 30 + random.nextInt(31);     // 30-60 (lower for GKs)
        } else if (position instanceof PlayerPositionImpl &&
                ((PlayerPositionImpl) position).getPositionType() == PlayerPositionType.DEFENDER) {
            this.defense = 65 + random.nextInt(35);     // 65-99 (higher for defenders)
            this.goalkeeping = 10 + random.nextInt(21); // 10-30 (lower for field players)
            this.reflexes = 10 + random.nextInt(21);    // 10-30
        } else { // Midfielder, Attacker, or unknown
            this.goalkeeping = 10 + random.nextInt(21); // 10-30
            this.defense = 40 + random.nextInt(31);     // 40-70
            this.reflexes = 10 + random.nextInt(21);    // 10-30
        }

        // Initialize physical attributes and preferred foot
        this.heightCm = 170 + random.nextInt(30); // 170-199 cm
        this.weightKg = 65 + random.nextInt(25);   // 65-89 kg
        this.preferredFoot = PreferredFoot.values()[random.nextInt(PreferredFoot.values().length)];
    }

    /**
     * {@inheritDoc}
     */
    @Override public String getName() { return name; }
    /**
     * {@inheritDoc}
     */
    @Override public LocalDate getBirthDate() { return birthDate; }
    /**
     * {@inheritDoc}
     * Calculates the player's age based on their birth date and the current date.
     * Returns 0 if the birth date is {@code null}.
     */
    @Override public int getAge() { return (birthDate == null) ? 0 : Period.between(birthDate, LocalDate.now()).getYears(); }
    /**
     * {@inheritDoc}
     */
    @Override public String getNationality() { return nationality; }
    /**
     * {@inheritDoc}
     * @throws IllegalArgumentException If the provided position is {@code null}.
     */
    @Override public void setPosition(IPlayerPosition position) { if (position == null) throw new IllegalArgumentException("Position cannot be null."); this.position = position; }
    /**
     * {@inheritDoc}
     */
    @Override public IPlayerPosition getPosition() { return position; }
    /**
     * {@inheritDoc}
     */
    @Override public String getPhoto() { return photoUrl; }
    /**
     * {@inheritDoc}
     */
    @Override public int getNumber() { return number; }
    /**
     * {@inheritDoc}
     */
    @Override public int getShooting() { return shooting; }
    /**
     * {@inheritDoc}
     */
    @Override public int getPassing() { return passing; }
    /**
     * {@inheritDoc}
     */
    @Override public int getStamina() { return stamina; }
    /**
     * {@inheritDoc}
     */
    @Override public int getSpeed() { return speed; }
    /**
     * {@inheritDoc}
     */
    @Override public float getHeight() { return heightCm; }
    /**
     * {@inheritDoc}
     */
    @Override public float getWeight() { return weightKg; }
    /**
     * {@inheritDoc}
     */
    @Override public PreferredFoot getPreferredFoot() { return preferredFoot; }

    /**
     * Returns the player's goalkeeping attribute.
     * @return The player's goalkeeping ability (0-100).
     */
    public int getGoalkeeping() { return goalkeeping; }
    /**
     * Returns the player's defensive attribute.
     * @return The player's defensive ability (0-100).
     */
    public int getDefenseAttribute() { return defense; }
    /**
     * Returns the player's reflexes attribute.
     * @return The player's reflexes ability (0-100).
     */
    public int getReflexes() { return reflexes; }

    /**
     * Sets the player's shooting attribute.
     * @param shooting The new shooting value (0-100).
     */
    public void setShooting(int shooting) { this.shooting = shooting; }
    /**
     * Sets the player's passing attribute.
     * @param passing The new passing value (0-100).
     */
    public void setPassing(int passing) { this.passing = passing; }
    /**
     * Sets the player's stamina attribute.
     * @param stamina The new stamina value (0-100).
     */
    public void setStamina(int stamina) { this.stamina = stamina; }
    /**
     * Sets the player's speed attribute.
     * @param speed The new speed value (0-100).
     */
    public void setSpeed(int speed) { this.speed = speed; }
    /**
     * Sets the player's height in centimeters.
     * @param heightCm The new height value in centimeters.
     */
    public void setHeight(float heightCm) { this.heightCm = heightCm; }
    /**
     * Sets the player's weight in kilograms.
     * @param weightKg The new weight value in kilograms.
     */
    public void setWeight(float weightKg) { this.weightKg = weightKg; }
    /**
     * Sets the player's preferred foot.
     * @param preferredFoot The new {@link PreferredFoot} value.
     */
    public void setPreferredFoot(PreferredFoot preferredFoot) { this.preferredFoot = preferredFoot; }
    /**
     * Sets the player's goalkeeping attribute.
     * @param goalkeeping The new goalkeeping value (0-100).
     */
    public void setGoalkeeping(int goalkeeping) { this.goalkeeping = goalkeeping; }
    /**
     * Sets the player's defensive attribute.
     * @param defense The new defensive value (0-100).
     */
    public void setDefenseAttribute(int defense) { this.defense = defense; }
    /**
     * Sets the player's reflexes attribute.
     * @param reflexes The new reflexes value (0-100).
     */
    public void setReflexes(int reflexes) { this.reflexes = reflexes; }

    /**
     * {@inheritDoc}
     * Exports the player's data to a JSON file, named after the player (ex., {@code Cristiano_Ronaldo_player.json}).
     *
     * @throws IOException If an I/O error occurs during file writing.
     */
    @Override
    public void exportToJson() throws IOException {
        // Now calls the public toJsonObject() and uses ExporterHelper for file output
        ExporterHelper.exportToFile(this.toJsonObject(), name.replaceAll("\\s+", "_") + "_player.json");
        // System.out.println("Exported player: " + name); // Optional console feedback
    }

    /**
     * Converts this {@code PlayerImpl} object to a {@link JSONObject}.
     * The JSON includes all biographical data and core attributes. Birth date and preferred foot are
     * converted to string/enum name, and null values are handled.
     *
     * @return A {@link JSONObject} representing the player's data.
     */
    public JSONObject toJsonObject() {
        JSONObject json = new JSONObject();
        json.put("name", name);
        json.put("birthDate", birthDate != null ? birthDate.toString() : JSONObject.NULL);
        json.put("age", getAge());
        json.put("nationality", nationality);
        json.put("basePosition", position != null ? position.getDescription() : JSONObject.NULL);
        json.put("photo", photoUrl);
        json.put("number", number);
        json.put("heightCm", heightCm);
        json.put("weightKg", weightKg);
        json.put("preferredFoot", preferredFoot != null ? preferredFoot.getPreferredFoot() : JSONObject.NULL);
        json.put("shooting", shooting);
        json.put("passing", passing);
        json.put("stamina", stamina);
        json.put("speed", speed);
        json.put("goalkeeping", goalkeeping);
        json.put("defense", defense);
        json.put("reflexes", reflexes);
        return json;
    }

    /**
     * Returns a string representation of the player.
     * The format includes name, position, jersey number, and key skill attributes.
     * Skill attributes displayed vary for goalkeepers (GK/RF) versus other players (DF).
     * Example: {@code Cristiano Ronaldo (ATTACKER, #7, Skills: SH-95 PA-80 ST-90 SP-92 DF-50)}
     * Example: {@code Alisson Becker (GOALKEEPER, #1, Skills: SH-40 PA-70 ST-85 SP-60 GK-92 RF-90)}
     *
     * @return A formatted string describing the player.
     */
    @Override
    public String toString() {
        return name + " (" + (position != null ? position.getDescription() : "N/A") + ", #" + number +
                ", Skills: SH-" + shooting + " PA-" + passing + " ST-" + stamina + " SP-" + speed +
                ( (position instanceof PlayerPositionImpl && ((PlayerPositionImpl)position).getPositionType() == PlayerPositionType.GOALKEEPER) ?
                        " GK-" + goalkeeping + " RF-" + reflexes : " DF-" + defense ) +
                ")";
    }
}