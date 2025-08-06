package pt.estg.lsirc.footballsim.impl.league;

import com.ppstudios.footballmanager.api.contracts.league.ISeason;
import com.ppstudios.footballmanager.api.contracts.league.ISchedule;
import com.ppstudios.footballmanager.api.contracts.league.IStanding;
import com.ppstudios.footballmanager.api.contracts.match.IMatch;
import com.ppstudios.footballmanager.api.contracts.simulation.MatchSimulatorStrategy;
import com.ppstudios.footballmanager.api.contracts.team.IClub;
import com.ppstudios.footballmanager.api.contracts.team.IFormation;
import com.ppstudios.footballmanager.api.contracts.team.ITeam;
import com.ppstudios.footballmanager.api.contracts.player.IPlayer;

import org.json.JSONException;
import pt.estg.lsirc.footballsim.impl.data.ExporterHelper;
import pt.estg.lsirc.footballsim.impl.match.MatchImpl;
import pt.estg.lsirc.footballsim.impl.simulation.DefaultMatchSimulatorStrategy;
import pt.estg.lsirc.footballsim.impl.team.ClubImpl;
import pt.estg.lsirc.footballsim.impl.team.FormationImpl;
import pt.estg.lsirc.footballsim.impl.team.FormationType;
import pt.estg.lsirc.footballsim.impl.team.TeamImpl;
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
 * Implements the {@link ISeason} interface, representing a single football league season.
 * This class manages clubs, generates schedules, tracks standings, simulates matches/rounds/seasons,
 * provides access to season data, and exports it to JSON. It uses a configurable points system
 * and relies on a {@link MatchSimulatorStrategy} for match outcomes.
 *
 * @see ISeason
 * @see ScheduleImpl
 * @see StandingImpl
 * @see MatchSimulatorStrategy
 */
public class SeasonImpl implements ISeason {
    /**
     * The human-readable name of the season (ex., "Época 2024/2025").
     */
    private String name;
    /**
     * The calendar year in which the season takes place.
     */
    private int year;
    /**
     * An array holding all the clubs participating in this season.
     */
    private IClub[] clubs;
    /**
     * The current count of clubs registered in the season.
     */
    private int clubCount;
    /**
     * The schedule for all matches. Stored as a {@link ScheduleImpl} to use methods like {@code clearMatches()}.
     */
    private ScheduleImpl schedule;
    /**
     * An array holding league standings for all teams. Stored as a {@link StandingImpl} to use methods like {@code recordMatchResult()} or {@code reset()}.
     */
    private StandingImpl[] standings;
    /**
     * The current count of standing entries in the season.
     */
    private int standingCount;
    /**
     * The strategy used to simulate individual matches. Defaults to {@link DefaultMatchSimulatorStrategy}.
     */
    private MatchSimulatorStrategy matchSimulator;
    /**
     * The current round number being played or just completed in the season.
     */
    private int currentRound;

    /**
     * The maximum number of teams allowed to participate in this season.
     */
    private int maxTeams;
    /**
     * The total number of rounds that will be played in this season.
     * Calculated based on the number of participating clubs.
     */
    private int maxRounds;

    /**
     * Points awarded for a win.
     */
    private int pointsPerWin;
    /**
     * Points awarded for a draw.
     */
    private int pointsPerDraw;
    /**
     * Points awarded for a loss.
     */
    private int pointsPerLoss;

    /**
     * Fallback for max teams if an invalid number is given.
     */
    private static final int DEFAULT_MAX_TEAMS_FALLBACK = 18;
    /**
     * Default initial capacity for internal arrays like clubs and standings.
     */
    private static final int DEFAULT_ARRAY_CAPACITY = 20;


    /**
     * Creates a new {@code SeasonImpl} with given details and points system.
     * It initializes the season's name, year, max teams, points system,
     * and sets up internal arrays for clubs, standings, schedule, and match simulator.
     * {@code maxRounds} is calculated when the schedule is generated.
     *
     * @param name        The name of the season (ex., "Primeira Liga 2024/2025"). Cannot be null or empty.
     * @param year        The year of the season (ex., 2024).
     * @param maxTeams    The maximum number of clubs allowed. If 0 or less, {@link #DEFAULT_MAX_TEAMS_FALLBACK} is used.
     * @param pointsPerWin    The points awarded for a match win.
     * @param pointsPerDraw   The points awarded for a match draw.
     * @param pointsPerLoss   The points awarded for a match loss.
     * @throws IllegalArgumentException If the provided {@code name} is {@code null} or empty.
     */
    public SeasonImpl(String name, int year, int maxTeams, int pointsPerWin, int pointsPerDraw, int pointsPerLoss) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome da época não pode ser nulo ou vazio.");
        }
        if (maxTeams <= 0) {
            this.maxTeams = DEFAULT_MAX_TEAMS_FALLBACK;
            System.err.println("Número máximo de equipas inválido ("+maxTeams+"). A usar default: " + DEFAULT_MAX_TEAMS_FALLBACK);
        } else {
            this.maxTeams = maxTeams;
        }
        this.name = name;
        this.year = year;

        // Initialize arrays with a capacity that's at least maxTeams, or a reasonable default
        this.clubs = new IClub[Math.max(this.maxTeams, DEFAULT_ARRAY_CAPACITY)];
        this.clubCount = 0;
        this.standings = new StandingImpl[Math.max(this.maxTeams, DEFAULT_ARRAY_CAPACITY)];
        this.standingCount = 0;

        this.maxRounds = 0;
        this.schedule = new ScheduleImpl();

        this.matchSimulator = new DefaultMatchSimulatorStrategy();
        this.currentRound = 0;
        this.pointsPerWin = pointsPerWin;
        this.pointsPerDraw = pointsPerDraw;
        this.pointsPerLoss = pointsPerLoss;
    }

    /**
     * Creates a new {@code SeasonImpl} using default points: 3 for a win, 1 for a draw, and 0 for a loss.
     * This calls the main constructor with these default values.
     * Ends up not being used
     *
     * @param name     The name of the season. Cannot be null or empty.
     * @param year     The year of the season.
     * @param maxTeams The maximum number of clubs allowed in this season.
     * @throws IllegalArgumentException If the provided {@code name} is {@code null} or empty.
     */
    public SeasonImpl(String name, int year, int maxTeams) {
        this(name, year, maxTeams, 3, 1, 0); // Default points: 3 for win, 1 for draw, 0 for loss
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getYear() { return year; }
    /**
     * {@inheritDoc}
     */
    @Override
    public String getName() { return name; }
    /**
     * {@inheritDoc}
     */
    @Override
    public int getMaxTeams() { return maxTeams; }
    /**
     * {@inheritDoc}
     */
    @Override
    public int getMaxRounds() { return maxRounds; }
    /**
     * {@inheritDoc}
     */
    @Override
    public int getNumberOfCurrentTeams() { return clubCount; }
    /**
     * {@inheritDoc}
     * Returns a copy of the array of clubs currently in the season.
     */
    @Override
    public IClub[] getCurrentClubs() { return ArrayUtils.copyOfClubs(clubs, clubCount); }
    /**
     * {@inheritDoc}
     */
    @Override
    public int getPointsPerWin() { return pointsPerWin; }
    /**
     * {@inheritDoc}
     */
    @Override
    public int getPointsPerDraw() { return pointsPerDraw; }
    /**
     * {@inheritDoc}
     */
    @Override
    public int getPointsPerLoss() { return pointsPerLoss; }
    /**
     * {@inheritDoc}
     * Returns the schedule object. While the method returns {@link ISchedule},
     * the internal object is a {@link ScheduleImpl}, allowing access to its
     * specific methods like {@code clearMatches()}.
     */
    @Override
    public ISchedule getSchedule() { return schedule; }
    /**
     * {@inheritDoc}
     * Calculates and returns the number of matches for the *next* round.
     * Returns 0 if the season is complete or the schedule isn't set.
     */
    @Override
    public int getCurrentMatches() {
        if (this.schedule == null || currentRound >= maxRounds) {
            return 0;
        }
        IMatch[] nextRoundMatches = schedule.getMatchesForRound(currentRound + 1);
        return nextRoundMatches != null ? nextRoundMatches.length : 0;
    }

    /**
     * {@inheritDoc}
     * Adds a club to the season. It checks if the club is not null, if there's capacity
     * (up to {@link #maxTeams}), and if the club is not already in the season.
     * If successful, it also initializes a new {@link StandingImpl} for the club and
     * may mark the schedule for regeneration.
     *
     * @param club The {@link IClub} to add to the season.
     * @return {@code true} if the club was successfully added, {@code false} otherwise.
     * @throws IllegalArgumentException If the provided {@code club} is {@code null}.
     */
    @Override
    public boolean addClub(IClub club) {
        if (club == null) throw new IllegalArgumentException("Clube não pode ser nulo.");
        if (clubCount >= maxTeams) {
            System.err.println("Época ("+name+") está cheia. Máximo: " + maxTeams + ". Não é possível adicionar " + club.getName());
            return false;
        }
        for (int i = 0; i < clubCount; i++) {
            if (clubs[i].equals(club)) {
                System.err.println("Clube " + club.getName() + " já existe na época.");
                return false; // Already exists
            }
        }
        this.clubs[this.clubCount++] = club;

        // Create a default team for the club to be used in standings
        IFormation defaultFormation = new FormationImpl(FormationType.F442);
        ITeam teamForClub = new TeamImpl(club, defaultFormation);

        StandingImpl newStanding = new StandingImpl(teamForClub);
        this.standings[this.standingCount++] = newStanding;

        // If schedule was already generated and the season hasn't started, it needs to be reset
        if (this.schedule.getAllMatches().length > 0 && currentRound == 0) {
            System.out.println("Clube adicionado à época '"+name+"'. O calendário terá de ser (re)gerado.");
            this.schedule.clearMatches(); // Clear existing matches to force regeneration
        }
        return true;
    }

    /**
     * {@inheritDoc}
     * Removes a club from the season's participating clubs and standings.
     * Internal arrays are compacted. If removed before the season starts, the schedule is marked for regeneration.
     *
     * @param club The {@link IClub} to remove from the season.
     * @return {@code true} if the club was successfully removed, {@code false} otherwise (ex., club not found).
     */
    @Override
    public boolean removeClub(IClub club) {
        if (club == null) return false;
        int clubIndex = -1;
        for (int i = 0; i < clubCount; i++) {
            if (clubs[i].equals(club)) {
                clubIndex = i;
                break;
            }
        }
        if (clubIndex == -1) {
            System.err.println("Clube " + club.getName() + " não encontrado na época para remover.");
            return false;
        }

        // Shift clubs array to remove the element
        for (int i = clubIndex; i < clubCount - 1; i++) {
            clubs[i] = clubs[i + 1];
        }
        clubs[--clubCount] = null; // Decrement count and "cut" last element

        // Also remove from standings
        int standingIndex = -1;
        for (int i = 0; i < standingCount; i++) {
            if (standings[i].getTeam().getClub().equals(club)) {
                standingIndex = i;
                break;
            }
        }
        if (standingIndex != -1) {
            for (int i = standingIndex; i < standingCount - 1; i++) {
                standings[i] = standings[i + 1];
            }
            standings[--standingCount] = null;
        }
        // If schedule exists and season hasn't started, it needs regeneration
        if (this.schedule.getAllMatches().length > 0 && currentRound == 0) {
            System.out.println("Clube removido. O calendário terá de ser (re)gerado.");
            this.schedule.clearMatches();
        }
        return true;
    }

    /**
     * {@inheritDoc}
     * Generates a round-robin schedule for all participating clubs. This method
     * should only be called before the season starts (when {@code currentRound} is 0).
     * It calculates the total rounds and populates the internal {@link #schedule} with matches.
     *
     * @throws IllegalStateException If there are fewer than 2 clubs to generate a schedule for,
     *                               or if the schedule is attempted to be regenerated after the season has started.
     */
    @Override
    public void generateSchedule() {
        if (clubCount < 2) {
            throw new IllegalStateException("Época necessita de pelo menos 2 clubes para gerar calendário.");
        }
        if (currentRound > 0) {
            throw new IllegalStateException("Não é possível regenerar o calendário após o início da época.");
        }

        // Calculate maxRounds for a double round-robin (home and away)
        this.maxRounds = (clubCount % 2 == 0) ? (clubCount - 1) * 2 : clubCount * 2;
        if (clubCount == 1) this.maxRounds = 0;
        if (this.maxRounds <= 0 && clubCount > 1) this.maxRounds = (clubCount-1)*2;
        if (this.maxRounds < 0) this.maxRounds = 0;

        // Initialize or re-initialize the schedule with the correct number of rounds
        this.schedule = new ScheduleImpl(this.maxRounds > 0 ? this.maxRounds : 1);
        this.schedule.clearMatches(); // Makes sure any previous matches are cleared

        IClub[] scheduleClubsCopy = ArrayUtils.copyOfClubs(this.clubs, this.clubCount); // Work on a copy to avoid modifying original array
        int n = this.clubCount;

        // Round-robin scheduling algorithm (kind of)
        // https://www.geeksforgeeks.org/program-for-round-robin-scheduling-for-the-same-arrival-time/
        // https://gist.github.com/Kurukshetran/5cf2e2b1e870bd7951d281df35496605
        // This creates two sets of matches (home and away) for each pairing
        for (int r = 0; r < (n - 1); r++) { // Iterate for (n-1) single-leg rounds
            for (int i = 0; i < n / 2; i++) {
                IClub home1 = scheduleClubsCopy[i];
                IClub away1 = scheduleClubsCopy[n - 1 - i];
                if (home1 != null && away1 != null && !home1.equals(away1)) { // Ensure valid clubs and no self-pairing
                    // First leg (ex., home for club i)
                    this.schedule.addMatch(new MatchImpl(home1, away1, r + 1));
                    // Second leg (return match, home for club n-1-i), in a later round
                    this.schedule.addMatch(new MatchImpl(away1, home1, r + 1 + (n-1)));
                }
            }
            // Rotate clubs for the next round, keeping the first club fixed
            if (n > 1) { // Only rotate if there's more than one club
                IClub temp = scheduleClubsCopy[n - 1];
                for (int k = n - 1; k > 1; k--) {
                    scheduleClubsCopy[k] = scheduleClubsCopy[k - 1];
                }
                scheduleClubsCopy[1] = temp;
            }
        }
        System.out.println("Calendário gerado com " + this.schedule.getAllMatches().length + " jogos em " + this.maxRounds + " jornadas para " + this.clubCount + " clubes.");
    }


    /**
     * {@inheritDoc}
     * Retrieves all matches across all rounds in the season's schedule.
     * @return An array of all {@link IMatch} objects.
     */
    @Override
    public IMatch[] getMatches() { return schedule.getAllMatches(); }
    /**
     * {@inheritDoc}
     * Retrieves all matches for a specific round from the season's schedule.
     * @param round The round number.
     * @return An array of {@link IMatch} objects for the specified round.
     */
    @Override
    public IMatch[] getMatches(int round) { return schedule.getMatchesForRound(round); }
    /**
     * {@inheritDoc}
     */
    @Override
    public int getCurrentRound() { return currentRound; }
    /**
     * {@inheritDoc}
     * A season is complete if the current round is greater than or equal to {@link #maxRounds} and there is at least one round in total.
     */
    @Override
    public boolean isSeasonComplete() { return maxRounds > 0 && currentRound >= maxRounds; }

    /**
     * {@inheritDoc}
     * Simulates the next round. It increments {@link #currentRound}, retrieves matches for that round,
     * sets up default squads if needed, simulates each match using the configured {@link MatchSimulatorStrategy},
     * and updates league standings.
     *
     * @throws IllegalStateException If the schedule cannot be generated or simulated due to insufficient clubs.
     */
    @Override
    public void simulateRound() {
        if (isSeasonComplete()) {
            System.out.println("A época '" + this.name + "' já terminou.");
            return;
        }
        if (schedule.getAllMatches().length == 0 && clubCount >=2) {
            System.out.println("Calendário não gerado para a época '"+name+"'. A tentar gerar...");
            generateSchedule();
            if(schedule.getAllMatches().length == 0) { // Check again after attempting generation
                throw new IllegalStateException("Falha ao gerar calendário. Não é possível simular jornada.");
            }
        } else if (clubCount < 2 && schedule.getAllMatches().length == 0) {
            System.err.println("Não há clubes suficientes para simular uma jornada.");
            return;
        }

        currentRound++; // Advance to the next round
        System.out.println("\n--- A Simular Jornada " + currentRound + "/" + maxRounds + " da Época '" + this.name + "' ---");
        IMatch[] roundMatches = schedule.getMatchesForRound(currentRound);

        if (roundMatches.length == 0 && currentRound <= maxRounds) {
            System.out.println("Nenhum jogo agendado para a jornada " + currentRound + ".");
        }

        for (IMatch match : roundMatches) {
            if (match == null) continue;

            boolean setupNeeded = false;
            // Check if home or away team for the match needs a default squad setup
            if (match.getHomeTeam() == null || match.getHomeTeam().getPlayers() == null || match.getHomeTeam().getPlayers().length < 11) {
                setupNeeded = true;
            }
            if (match.getAwayTeam() == null || match.getAwayTeam().getPlayers() == null || match.getAwayTeam().getPlayers().length < 11) {
                setupNeeded = true;
            }

            if (setupNeeded) {
                // System.out.println("A configurar planteis padrão para: " + match.getHomeClub().getName() + " vs " + match.getAwayClub().getName());
                setupDefaultSquadsForMatch(match); // This will create new TeamImpl and populate them
            }

            if (!match.isPlayed()) {
                if (match.isValid()) {
                    matchSimulator.simulate(match);
                    System.out.println("  " + displayMatchResult(match));
                    updateStandings(match);
                } else {
                    // If a match is invalid (ex., missing clubs or teams), it is marked as played
                    // and treated as a 0-0 draw in terms of standings, often a forfeit.
                    System.err.println("  Jogo inválido e não simulado: " + match.getHomeClub().getCode() + " vs " + match.getAwayClub().getCode() + ". Registado como 0-0.");
                    match.setPlayed(); // Mark as played to prevent re-simulation
                    updateStandingsWithForfeitOrDraw(match); // Update standings as a draw (or forfeit logic)
                }
            }
        }
        System.out.println("--- Simulação da Jornada " + currentRound + " Concluída ---");
        if (isSeasonComplete()) {
            System.out.println("\n****** ÉPOCA " + name + " CONCLUÍDA! ******");
            displayLeagueStandings(); // Show final standings at season end
        }
    }

    /**
     * Updates league standings for matches not fully simulated (ex., invalid matches).
     * It records the match as played and assigns draw points to both teams.
     *
     * @param match The {@link IMatch} that was not fully simulated.
     */
    private void updateStandingsWithForfeitOrDraw(IMatch match) {
        StandingImpl homeStanding = (StandingImpl) findStandingForClub(match.getHomeClub());
        StandingImpl awayStanding = (StandingImpl) findStandingForClub(match.getAwayClub());

        if (homeStanding != null && awayStanding != null) {
            homeStanding.incrementMatchesPlayed();
            awayStanding.incrementMatchesPlayed();

            // Assuming 0-0 for invalid matches if no specific forfeit score is defined
            homeStanding.addGoalsScored(0); homeStanding.addGoalsConceded(0);
            awayStanding.addGoalsScored(0); awayStanding.addGoalsConceded(0);

            homeStanding.addDraw(pointsPerDraw);
            awayStanding.addDraw(pointsPerDraw);
            System.out.println("Jogo " + match.getHomeClub().getCode() + " vs " + match.getAwayClub().getCode() + " registado como empate 0-0 (não simulado).");
        }
    }

    /**
     * Ensures both home and away teams in a match have a default squad and formation if not already set.
     * This helps {@link #simulateRound()} prevent issues with unconfigured teams.
     *
     * @param match The {@link IMatch} for which to set up default squads.
     */
    private void setupDefaultSquadsForMatch(IMatch match) {
        IClub homeClub = match.getHomeClub();
        // Create a default formation for the home team
        IFormation homeFormation = new FormationImpl(FormationType.F442);
        // Create a new TeamImpl instance for the home club and assign default formation
        TeamImpl homeTeamSquad = new TeamImpl(homeClub, homeFormation);
        populateDefaultSquad(homeTeamSquad, homeClub); // Populate this new instance with players
        match.setTeam(homeTeamSquad); // Assign this fully populated squad to the match

        IClub awayClub = match.getAwayClub();
        // Create a different default formation for variety
        IFormation awayFormation = new FormationImpl(FormationType.F433);
        TeamImpl awayTeamSquad = new TeamImpl(awayClub, awayFormation);
        populateDefaultSquad(awayTeamSquad, awayClub);
        match.setTeam(awayTeamSquad);
    }

    /**
     * Populates a {@link TeamImpl} with a default starting lineup from a club's roster.
     * It selects 11 players, prioritizing a goalkeeper, then filling with other available players,
     * avoiding duplicates. This ensures teams have a basic valid squad for simulation.
     *
     * @param teamSquad The {@link TeamImpl} instance for a specific match. Players are added directly here.
     * @param club      The {@link IClub} from which to draw players.
     */
    public void populateDefaultSquad(TeamImpl teamSquad, IClub club) {
        if (teamSquad == null || club == null) {
            System.err.println("Cannot populate squad: teamSquad or club is null.");
            return;
        }

        IPlayer[] clubPlayers = club.getPlayers();
        if (clubPlayers == null || clubPlayers.length < 11) { // Need at least 11 players to form a full squad
            System.err.println("Cannot populate squad: Club " + club.getName() + " has " + (clubPlayers != null ? clubPlayers.length : 0) + " players. Requires at least 11.");
            return;
        }

        int playersToSelect = 11;
        // Get current count by checking the actual number of players in the teamSquad
        int selectedCount = teamSquad.getPlayers().length;

        // Try to add a GK first if not already present or if squad is empty
        boolean hasGkInSquad = false;
        for(IPlayer p : teamSquad.getPlayers()) { // Iterate over players already in the squad
            if (p != null && p.getPosition() instanceof PlayerPositionImpl &&
                    ((PlayerPositionImpl)p.getPosition()).getPositionType() == PlayerPositionType.GOALKEEPER) {
                hasGkInSquad = true;
                break;
            }
        }

        if (!hasGkInSquad && selectedCount < playersToSelect) {
            for (IPlayer p : clubPlayers) { // Iterate over players from club roster
                if (p == null) continue;
                if (p.getPosition() instanceof PlayerPositionImpl &&
                        ((PlayerPositionImpl)p.getPosition()).getPositionType() == PlayerPositionType.GOALKEEPER) {
                    // Check if player is already in this specific teamSquad instance
                    boolean alreadyInThisSquad = false;
                    for(IPlayer squadP : teamSquad.getPlayers()) {
                        if(squadP != null && squadP.equals(p)) {
                            alreadyInThisSquad = true;
                            break;
                        }
                    }
                    if (!alreadyInThisSquad) {
                        try {
                            teamSquad.addPlayer(p);
                            selectedCount = teamSquad.getPlayers().length; // Update count
                            break; // Found and added a GK, move on
                        } catch (IllegalStateException e) { }  // just in case
                    }
                }
            }
        }
        // If no GK added, and still need players, add any first available player if squad is empty.
        if (selectedCount < playersToSelect && selectedCount == 0 && clubPlayers.length > 0) {
            for (IPlayer p : clubPlayers) {
                if (p == null) continue;
                try {
                    teamSquad.addPlayer(p);
                    selectedCount = teamSquad.getPlayers().length; // Update count
                    break;
                } catch (IllegalStateException e) {}
            }
        }

        // Fill remaining spots with any available players, avoiding duplicates that might already be in teamSquad
        for (IPlayer p : clubPlayers) {
            if (selectedCount >= playersToSelect) break; // Stop if 11 players are selected
            if (p == null) continue;

            boolean alreadyInCurrentSquad = false;
            for(IPlayer squadPlayer : teamSquad.getPlayers()){
                if(squadPlayer != null && squadPlayer.equals(p)){
                    alreadyInCurrentSquad=true;
                    break;
                }
            }
            if(!alreadyInCurrentSquad) {
                try {
                    teamSquad.addPlayer(p);
                    selectedCount = teamSquad.getPlayers().length; // Update count
                } catch (IllegalStateException e) { } // squad full or other specific addPlayer issue, continue to next player
            }
        }

        if (selectedCount < playersToSelect) {
            System.err.println("Aviso: Não foi possível popular o 11 inicial completo para " + club.getName() +
                    ". Selecionados: " + selectedCount + " de " + club.getPlayerCount() + " disponíveis no clube.");
        }
    }

    /**
     * Updates league standings based on the result of a simulated match.
     * This method calculates points, goals scored/conceded, and updates matches played,
     * wins, draws, and losses for both home and away teams in the match.
     * It relies on the match being already played and having valid scores.
     *
     * @param match The {@link IMatch} object whose result is used to update standings.
     */
    private void updateStandings(IMatch match) {
        // Only update if the match has been played and is a concrete MatchImpl
        if (!match.isPlayed() || !(match instanceof MatchImpl)) return;
        MatchImpl mImpl = (MatchImpl) match; // Cast to access concrete scores

        StandingImpl homeStanding = (StandingImpl) findStandingForClub(match.getHomeClub());
        StandingImpl awayStanding = (StandingImpl) findStandingForClub(match.getAwayClub());

        if (homeStanding == null || awayStanding == null) {
            System.err.println("Erro: Impossível encontrar classificação para clubes no jogo: " + match.getHomeClub().getCode() + " vs " + match.getAwayClub().getCode());
            return;
        }
        int homeScore = mImpl.getHomeScore();
        int awayScore = mImpl.getAwayScore();

        // Update goals and matches played for both teams
        homeStanding.addGoalsScored(homeScore);
        homeStanding.addGoalsConceded(awayScore);
        awayStanding.addGoalsScored(awayScore);
        awayStanding.addGoalsConceded(homeScore);
        homeStanding.incrementMatchesPlayed();
        awayStanding.incrementMatchesPlayed();

        // Update wins, draws, or losses based on the result
        if (homeScore > awayScore) {
            homeStanding.addWin(pointsPerWin);
            awayStanding.addLoss(pointsPerLoss);
        } else if (awayScore > homeScore) {
            awayStanding.addWin(pointsPerWin);
            homeStanding.addLoss(pointsPerLoss);
        } else { // It's a draw
            homeStanding.addDraw(pointsPerDraw);
            awayStanding.addDraw(pointsPerDraw);
        }
    }

    /**
     * Searches for and returns the {@link IStanding} entry corresponding to a given club.
     *
     * @param club The {@link IClub} for which to find the standing.
     * @return The {@link IStanding} object for the club, or {@code null} if not found.
     */
    private IStanding findStandingForClub(IClub club) {
        for (int i = 0; i < standingCount; i++) {
            if (standings[i] != null && standings[i].getTeam() != null && standings[i].getTeam().getClub().equals(club)) {
                return standings[i];
            }
        }
        System.err.println("Aviso: Não foi encontrada entrada na classificação para o clube: " + club.getName());
        return null;
    }

    /**
     * {@inheritDoc}
     * Simulates the rest of the season, round by round, until completion.
     * If no schedule exists, it attempts to generate a default one.
     *
     * @throws IllegalStateException If the schedule cannot be generated or simulated due to insufficient clubs.
     */
    @Override
    public void simulateSeason() {
        // Generate schedule if not already present and enough clubs exist
        if (schedule.getAllMatches().length == 0 && clubCount >=2) {
            System.out.println("Nenhum calendário gerado para '"+name+"'. A gerar calendário padrão...");
            generateSchedule();
            if (schedule.getAllMatches().length == 0) {
                throw new IllegalStateException("Falha ao gerar calendário. Não é possível simular época.");
            }
        } else if (clubCount < 2) {
            System.err.println("Não há clubes suficientes ("+clubCount+") na época '"+name+"' para gerar um calendário ou simular.");
            return;
        }
        // If restarting simulation from the beginning of the season, reset internal state
        if (currentRound == 0) {
            resetSeasonInternals();
        }
        System.out.println("A simular o resto da época '" + this.name + "'...");
        while (!isSeasonComplete()) {
            simulateRound(); // Simulate one round at a time
        }
    }

    /**
     * Resets the season's internal state to initial conditions, as if no matches were played.
     * This includes resetting the current round, clearing standings, and resetting match states.
     * Used for fresh season starts or full restarts.
     */
    private void resetSeasonInternals() {
        currentRound = 0;
        for (int i = 0; i < standingCount; i++) {
            if (standings[i] != null) {
                ((StandingImpl)standings[i]).reset(); // Reset individual standing entries
            }
        }
        // Reset all matches to unplayed state
        IMatch[] allMatches = schedule.getAllMatches();
        for(IMatch m : allMatches) {
            if (m instanceof MatchImpl) {
                ((MatchImpl) m).resetMatchState();
            }
        }
    }

    /**
     * {@inheritDoc}
     * Resets the season to its initial state, allowing it to be simulated again.
     * This clears all match results and resets team standings.
     *
     */
    @Override
    public void resetSeason() {
        resetSeasonInternals();
        System.out.println("Época '" + name + "' foi reiniciada para a jornada 0.");
    }

    /**
     * {@inheritDoc}
     * Generates a formatted string for a match result.
     * If the match is not played or is not a {@link MatchImpl} instance, it indicates "Não Jogado".
     *
     * @param match The {@link IMatch} object to display the result for.
     * @return A formatted string showing the match result (ex., "J1: SLB 2 - 1 FCP").
     */
    @Override
    public String displayMatchResult(IMatch match) {
        if (match == null) return "ERRO: Jogo Nulo";
        // Check if the match is played and if it's our concrete MatchImpl type to get scores
        if (!match.isPlayed() || !(match instanceof MatchImpl)) {
            return String.format("J%d: %s vs %s (Não Jogado)", match.getRound(),
                    match.getHomeClub() != null ? match.getHomeClub().getCode() : "CASA",
                    match.getAwayClub() != null ? match.getAwayClub().getCode() : "FORA");
        }
        MatchImpl mImpl = (MatchImpl) match;
        return String.format("J%d: %s %d - %d %s",
                match.getRound(),
                match.getHomeClub().getCode(), mImpl.getHomeScore(),
                mImpl.getAwayScore(), match.getAwayClub().getCode());
    }

    /**
     * Displays the current league standings in a formatted table, sorted by points, goal difference, etc.
     */
    public void displayLeagueStandings() {
        System.out.println("\n--- Classificação: " + this.name + " (Fim da Jornada " + currentRound + ") ---");
        IStanding[] sortedStandings = getLeagueStandings(); // Get the sorted standings array

        System.out.printf("%-4s %-20.20s %3s %3s %3s %3s %3s %3s %4s %4s%n", "Pos", "Equipa", "Pts", "J", "V", "E", "D", "GM", "GS", "DG");
        System.out.println("--------------------------------------------------------------------------");
        for (int i = 0; i < sortedStandings.length; i++) {
            IStanding s = sortedStandings[i];
            if (s != null && s.getTeam() != null && s.getTeam().getClub() != null) {
                System.out.printf("%-4d %-20.20s %3d %3d %3d %3d %3d %3d %4d %4d%n",
                        (i + 1), // Position
                        s.getTeam().getClub().getName(),
                        s.getPoints(),
                        s.getTotalMatches(),
                        s.getWins(),
                        s.getDraws(),
                        s.getLosses(),
                        s.getGoalScored(),
                        s.getGoalsConceded(),
                        s.getGoalDifference());
            }
        }
        System.out.println("--------------------------------------------------------------------------");
    }

    /**
     * {@inheritDoc}
     * Sets the strategy for simulating matches in this season.
     *
     * @param simulator The {@link MatchSimulatorStrategy} to use. Cannot be {@code null}.
     * @throws IllegalArgumentException If the provided simulator is {@code null}.
     */
    @Override
    public void setMatchSimulator(MatchSimulatorStrategy simulator) {
        if (simulator == null) throw new IllegalArgumentException("Simulador de jogo não pode ser nulo.");
        this.matchSimulator = simulator;
    }

    /**
     * {@inheritDoc}
     * Retrieves the current league standings, sorted by:
     * 1. Points (descending)
     * 2. Goal Difference (descending)
     * 3. Goals Scored (descending)
     * 4. Alphabetical by team name (ascending).
     * A new sorted array is returned.
     *
     * @return An array of {@link IStanding} objects, sorted from top to bottom.
     */
    @Override
    public IStanding[] getLeagueStandings() {
        // Create a copy to sort, so the internal standings array remains unsorted if needed
        IStanding[] currentStandingsActive = ArrayUtils.copyOfStandings(this.standings, this.standingCount);

        // Simple bubble sort for demonstration purposes (can be replaced with Arrays.sort with a Comparator for better performance)
        for (int i = 0; i < standingCount - 1; i++) {
            for (int j = 0; j < standingCount - i - 1; j++) {
                // Handle nulls if they somehow exist in the copy before sorting
                if (currentStandingsActive[j+1] == null && currentStandingsActive[j] == null) continue;
                if (currentStandingsActive[j+1] == null) continue;
                // Compare standings using the custom comparison logic
                if (currentStandingsActive[j] == null || compareStandings(currentStandingsActive[j], currentStandingsActive[j+1]) < 0) {
                    IStanding temp = currentStandingsActive[j];
                    currentStandingsActive[j] = currentStandingsActive[j+1];
                    currentStandingsActive[j+1] = temp;
                }
            }
        }
        return currentStandingsActive;
    }

    /**
     * Compares two {@link IStanding} objects for league table order:
     * 1. Points (descending)
     * 2. Goal Difference (descending)
     * 3. Goals Scored (descending)
     * 4. Alphabetical club name (ascending).
     *
     * @param s1 The first {@link IStanding} to compare.
     * @param s2 The second {@link IStanding} to compare.
     * @return A negative integer, zero, or a positive integer as the first argument is less than, equal to, or greater than the second.
     */
    private int compareStandings(IStanding s1, IStanding s2) {
        // 1. Compare by points (descending)
        if (s1.getPoints() != s2.getPoints()) {
            return Integer.compare(s1.getPoints(), s2.getPoints()); // s1 - s2 for ascending, s2 - s1 for descending
        }
        // 2. Compare by goal difference (descending)
        if (s1.getGoalDifference() != s2.getGoalDifference()) {
            return Integer.compare(s1.getGoalDifference(), s2.getGoalDifference());
        }
        // 3. Compare by goals scored (descending)
        if (s1.getGoalScored() != s2.getGoalScored()) {
            return Integer.compare(s1.getGoalScored(), s2.getGoalScored());
        }
        // 4. Compare by club name alphabetically (ascending) for tie-breaking
        return s2.getTeam().getClub().getName().compareTo(s1.getTeam().getClub().getName());
    }

    /**
     * {@inheritDoc}
     * Exports all season data, including properties, clubs, schedule, and standings, to a JSON file.
     * The filename is based on the season's name and year.
     *
     * @throws IOException If an I/O error occurs during file writing, or if there's an error during JSON object creation.
     */
    @Override
    public void exportToJson() throws IOException {
        try {
            JSONObject seasonJson = this.toJsonObject(); // Convert the season object to JSON
            // Create a filename, replacing invalid characters with underscores for safety
            String filename = name.replaceAll("[^a-zA-Z0-9.-]", "_") + "_Y" + year + "_season_data.json";
            ExporterHelper.exportToFile(seasonJson, filename);
            System.out.println("Dados da Época '" + name + "' exportados para: " + filename);
        } catch (JSONException e) {
            // Catch JSONException if toJsonObject or its callees throw it, and re-throw as IOException
            System.err.println("Erro ao construir o objeto JSON para a época: " + e.getMessage());
            throw new IOException("Falha ao gerar JSON para a época devido a JSONException: " + e.getMessage(), e);
        }
    }

    /**
     * Converts this {@code SeasonImpl} to a {@link JSONObject}.
     * The JSON includes all key season attributes: name, year, current round,
     * max rounds, max teams, club count, points system, clubs, schedule, and standings.
     *
     * @return A {@link JSONObject} representing the entire season data.
     * @throws JSONException If an error occurs during the creation or population of the JSON object.
     */
    public JSONObject toJsonObject() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("season_name", name);
        json.put("year", year);
        json.put("current_round", currentRound);
        json.put("max_rounds", maxRounds);
        json.put("max_teams", maxTeams);
        json.put("actual_club_count", clubCount);
        json.put("pointsPerWin", pointsPerWin);
        json.put("pointsPerDraw", pointsPerDraw);
        json.put("pointsPerLoss", pointsPerLoss);

        JSONArray clubsArrayJson = new JSONArray();
        for(int i=0; i < clubCount; i++) {
            // Check if club is an instance of ClubImpl to call its specific toJsonObject
            if(clubs[i] instanceof ClubImpl) {
                clubsArrayJson.put(((ClubImpl)clubs[i]).toJsonObject());
            } else if (clubs[i] != null) {
                // If not ClubImpl, create a basic placeholder
                JSONObject clubPlaceholder = new JSONObject();
                clubPlaceholder.put("name", clubs[i].getName());
                clubPlaceholder.put("code", clubs[i].getCode());
                clubsArrayJson.put(clubPlaceholder);
            }
        }
        json.put("clubs_in_season", clubsArrayJson);

        if (schedule != null) {
            json.put("schedule_details", schedule.toJsonObject()); // ScheduleImpl has toJsonObject()
        }

        JSONArray standingsArrayJson = new JSONArray();
        IStanding[] currentStandingsToExport = getLeagueStandings(); // Get the sorted standings
        for(IStanding s : currentStandingsToExport) {
            if (s == null) continue;
            JSONObject standingJson = new JSONObject();
            // Safely access club details from the standing's team
            IClub clubForStanding = (s.getTeam() != null) ? s.getTeam().getClub() : null;
            standingJson.put("club_code", clubForStanding != null ? clubForStanding.getCode() : "N/A");
            standingJson.put("club_name", clubForStanding != null ? clubForStanding.getName() : "N/A");
            standingJson.put("played", s.getTotalMatches());
            standingJson.put("wins", s.getWins());
            standingJson.put("draws", s.getDraws());
            standingJson.put("losses", s.getLosses());
            standingJson.put("goals_scored", s.getGoalScored());
            standingJson.put("goals_conceded", s.getGoalsConceded());
            standingJson.put("goal_difference", s.getGoalDifference());
            standingJson.put("points", s.getPoints());
            standingsArrayJson.put(standingJson);
        }
        json.put("league_standings", standingsArrayJson);

        return json;
    }
}