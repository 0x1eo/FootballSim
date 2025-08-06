package pt.estg.lsirc.footballsim.game;

import com.ppstudios.footballmanager.api.contracts.league.ILeague;
import com.ppstudios.footballmanager.api.contracts.league.ISeason;
import com.ppstudios.footballmanager.api.contracts.team.IClub;
import com.ppstudios.footballmanager.api.contracts.team.ITeam;
import com.ppstudios.footballmanager.api.contracts.team.IFormation;
import com.ppstudios.footballmanager.api.contracts.match.IMatch;
import com.ppstudios.footballmanager.api.contracts.player.IPlayer;
import com.ppstudios.footballmanager.api.contracts.event.IEvent;
import com.ppstudios.footballmanager.api.contracts.event.IGoalEvent;

import com.ppstudios.footballmanager.api.contracts.data.htmlgenerators.SeasonHtmlGenerator;
import com.ppstudios.footballmanager.api.contracts.data.htmlgenerators.MatchHtmlGenerator;
import com.ppstudios.footballmanager.api.contracts.data.htmlgenerators.ClubHtmlGenerator;
import com.ppstudios.footballmanager.api.contracts.data.htmlgenerators.LeagueHtmlGenerator;

import org.json.JSONException;
import pt.estg.lsirc.footballsim.impl.data.JsonDataImporter;
import pt.estg.lsirc.footballsim.impl.league.LeagueImpl;
import pt.estg.lsirc.footballsim.impl.league.SeasonImpl;
import pt.estg.lsirc.footballsim.impl.simulation.DefaultMatchSimulatorStrategy;
import pt.estg.lsirc.footballsim.impl.team.FormationImpl;
import pt.estg.lsirc.footballsim.impl.team.FormationType;
import pt.estg.lsirc.footballsim.impl.team.TeamImpl;

import java.io.IOException;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * This is the main class for the Football Manager Game simulation.
 * It orchestrates the entire game, managing data loading, the game loop,
 * user interactions via {@link UIManager}, and game events such as season simulation,
 * match preparation, and statistics display. It connects the user interface with
 * the game's core logic and data models.
 */
public class FootballManagerGame {
    /**
     * Manages all interactions with the user, including displaying menus, messages,
     * and receiving input.
     */
    private UIManager uiManager;
    /**
     * Represents the main league in the game, which contains different seasons.
     */
    private ILeague league;
    /**
     * Represents the current season being played in the game. All matches,
     * standings, and statistics are tied to this season.
     */
    private ISeason currentSeason;
    /**
     * The specific club that the player is managing in the game.
     * User actions (like squad management or match preparation) are applied to this club.
     */
    private IClub playerManagedClub;

    /**
     * The base path for loading game resources, such as JSON data files
     * for clubs and players.
     */
    private static final String RESOURCES_BASE_PATH = "files/";

    /**
     * Constructs a new {@code FootballManagerGame} instance.
     * Initializes the {@link UIManager}, loads initial game data (clubs, players, season schedule),
     * and assigns the first valid club to be managed by the player.
     * Critical errors during data loading will cause the application to exit.
     */
    public FootballManagerGame() {
        this.uiManager = new UIManager();
        loadInitialData(); // Load all clubs, players, create league and season
        if (this.currentSeason != null && this.currentSeason.getNumberOfCurrentTeams() > 0) {
            IClub[] clubsInSeason = this.currentSeason.getCurrentClubs();
            if (clubsInSeason.length > 0 && clubsInSeason[0] != null) {
                // By default, the player manages the first club loaded into the season
                this.playerManagedClub = clubsInSeason[0];
                uiManager.displayMessage("\nEstá a gerir o clube: " + this.playerManagedClub.getName());
            } else {
                uiManager.displayError("Não foi possível atribuir um clube para gestão (lista de clubes da época vazia ou contém nulos).");
            }
        } else if (this.currentSeason != null) { // currentSeason exists but no teams
            uiManager.displayError("Nenhum clube na época para gerir.");
        } else { // currentSeason is null
            uiManager.displayError("A época não foi carregada. Não é possível atribuir clube para gestão.");
        }
    }

    /**
     * Loads all initial game data needed to start a new season.
     * This includes loading clubs from {@code clubs.json}, loading players for each club,
     * creating a new {@link LeagueImpl} and {@link SeasonImpl}, adding valid clubs
     * to the current season, and setting up the match simulator to generate the season schedule.
     * If critical data cannot be loaded, the application terminates. Warnings are displayed for non-critical issues.
     */
    private void loadInitialData() {
        uiManager.displayMessage("A carregar dados iniciais...");
        JsonDataImporter importer = new JsonDataImporter(RESOURCES_BASE_PATH);

        IClub[] allAvailableClubs = importer.loadClubs("clubs.json");
        if (allAvailableClubs == null || allAvailableClubs.length == 0) {
            uiManager.displayError("Falha crítica: Nenhum clube carregado de clubs.json. A encerrar.");
            System.exit(1); // Critical error
            return;
        }
        uiManager.displayMessage(allAvailableClubs.length + " clubes disponíveis carregados.");

        // Load players for each club
        for (IClub club : allAvailableClubs) {
            if (club != null) {
                String playerFileName = importer.getPlayerFileNameForClub(club);
                if (playerFileName != null) {
                    importer.loadPlayersForClub(club, playerFileName);
                } else {
                    uiManager.displayWarning("Não foi possível determinar o ficheiro de jogadores para " + club.getName() + " (código: " + club.getCode() + ").");
                }
            }
        }

        this.league = new LeagueImpl("Liga LSIRC FootballSim");
        // Count valid clubs to ensure enough teams for a season
        int validClubCountForSeason = 0;
        for(IClub club : allAvailableClubs) {
            if (club != null && club.isValid() && club.getPlayerCount() >= 11) {
                validClubCountForSeason++;
            }
        }

        if (validClubCountForSeason < 2) { // A league needs at least 2 teams
            uiManager.displayError("Falha crítica: Menos de 2 clubes válidos com jogadores suficientes para iniciar uma época. A encerrar.");
            System.exit(1);
            return;
        }

        // Initialize the current season
        // Parameters: name, year, max teams, points for win/draw/loss
        this.currentSeason = new SeasonImpl("Época 2024/2025", 2024, validClubCountForSeason, 3, 1, 0);
        int clubsAddedToSeason = 0;
        for (IClub club : allAvailableClubs) {
            if (clubsAddedToSeason >= validClubCountForSeason) break; // Don't add more than intended for season
            if (club != null && club.isValid() && club.getPlayerCount() >= 11) {
                if (this.currentSeason.addClub(club)) {
                    clubsAddedToSeason++;
                }
            } else if (club != null) {
                uiManager.displayWarning("Clube " + club.getName() + " inválido ou com jogadores insuficientes ("+ (club.getPlayers() != null ? club.getPlayerCount() : "N/A") +"), não adicionado à época.");
            }
        }

        if (this.currentSeason.getNumberOfCurrentTeams() < 2) {
            uiManager.displayError("Falha crítica: Não foi possível adicionar pelo menos 2 clubes válidos à época. A encerrar.");
            System.exit(1);
            return;
        }

        this.league.createSeason(this.currentSeason);
        this.currentSeason.setMatchSimulator(new DefaultMatchSimulatorStrategy());
        try {
            this.currentSeason.generateSchedule(); // Generate all matches for the season
            uiManager.displayMessage("Calendário da época gerado para " + this.currentSeason.getNumberOfCurrentTeams() + " equipas.");
        } catch (IllegalStateException e) {
            uiManager.displayError("Erro ao gerar calendário: " + e.getMessage() + ". A encerrar.");
            System.exit(1);
        }
        uiManager.displayMessage("Dados iniciais carregados.");
    }

    /**
     * Starts the main game loop, displaying the main menu and processing user choices.
     * The loop runs until the player exits or declines to start a new season after the current one ends.
     * It handles navigation to functionalities like squad management, schedule viewing,
     * match preparation, round simulation, and statistics display.
     */
    public void start() {
        if (this.currentSeason == null || this.playerManagedClub == null) {
            uiManager.displayError("O jogo não pode iniciar devido a um erro na configuração inicial. A encerrar.");
            return;
        }
        uiManager.displayWelcomeMessage();
        boolean running = true;
        while (running) {
            String managedClubInfo = (playerManagedClub != null) ? " | Clube: " + playerManagedClub.getName() : "";
            uiManager.displayMessage("\nÉpoca: " + currentSeason.getName() + managedClubInfo +
                    " | Jornada Atual: " + currentSeason.getCurrentRound() + "/" + currentSeason.getMaxRounds());

            uiManager.displayMainMenu();
            int choice = uiManager.getUserChoice();

            switch (choice) {
                case 1: handleManageSquad(); break;
                case 2: uiManager.displayScheduleAndStandings(currentSeason); break;
                case 3: handlePrepareNextMatch(); break;
                case 4:
                    if (!currentSeason.isSeasonComplete()) {
                        preparePlayerClubForNextMatchIfNotSet();
                        currentSeason.simulateRound();
                        uiManager.displayRoundResults(currentSeason);
                    } else {
                        uiManager.displayMessage("A época já terminou!");
                        uiManager.displayFinalStandings(currentSeason);
                    }
                    break;
                case 5: handleViewStatistics(); break;
                case 6: running = false; break; // Exit game
                case 7:
                    if (!currentSeason.isSeasonComplete()) {
                        currentSeason.simulateSeason();
                    } else {
                        uiManager.displayMessage("A época já terminou!");
                        uiManager.displayFinalStandings(currentSeason);
                    }
                    break;
                case 8:
                    handleExportSeasonData();
                    break;
                case 9:
                    handleExportNextMatchToHtml();
                    break;
                case 10:
                    handleExportManagedClubToHtml();
                    break;
                case 11:
                    handleExportLeagueToHtml();
                    break;
                default: uiManager.displayInvalidOption();
            }

            if (running && currentSeason.isSeasonComplete()) {
                uiManager.displaySeasonEndMessage(currentSeason);
                if (!uiManager.getUserConfirmation("Jogar nova época?")) {
                    running = false;
                } else {
                    uiManager.displayMessage("Funcionalidade de nova época ainda não implementada. A sair.");
                    // Save everything before exiting.
                    handleExportSeasonData();
                    handleExportManagedClubToHtml();
                    handleExportLeagueToHtml();
                    running = false;
                }
            }
            if (running && choice !=6 ) uiManager.pressEnterToContinue();
        }
        uiManager.displayGoodbyeMessage();
        uiManager.closeScanner();
    }

    private void handleExportSeasonData() {
        uiManager.displayMessage("Exportar Dados da Época:");
        uiManager.displayMessage("1. Exportar para JSON");
        uiManager.displayMessage("2. Exportar para HTML");
        uiManager.displayMessage("0. Voltar");
        int exportChoice = uiManager.getUserChoice();
        switch (exportChoice) {
            case 1:
                uiManager.displayMessage("A exportar dados da época para JSON...");
                try {
                    currentSeason.exportToJson(); // Original JSON export
                    uiManager.displayMessage("Dados JSON exportados (verifique a consola/diretório do projeto).");
                } catch (IOException | UnsupportedOperationException e) {
                    uiManager.displayError("Erro ao exportar para JSON: " + e.getMessage());
                }
                break;
            case 2:
                uiManager.displayMessage("A exportar dados da época para HTML...");
                String seasonHtmlFileName = uiManager.getUserStringInput("Insira o nome do ficheiro HTML de saída para a época (ex: epoca_report.html): ");
                if (seasonHtmlFileName != null && !seasonHtmlFileName.trim().isEmpty()) {
                    try {
                        SeasonHtmlGenerator.generate(currentSeason, seasonHtmlFileName);
                        uiManager.displayMessage("Relatório da época em HTML gerado: " + seasonHtmlFileName);
                    } catch (IOException e) {
                        uiManager.displayError("Erro ao gerar HTML da época: " + e.getMessage());
                    } catch (IllegalArgumentException e) { // Catch specific exception from generator
                        uiManager.displayError("Erro nos parâmetros para gerar HTML da época: " + e.getMessage());
                    }
                } else {
                    uiManager.displayMessage("Nome do ficheiro inválido. Exportação HTML cancelada.");
                }
                break;
            case 0: // Back
                break;
            default:
                uiManager.displayInvalidOption();
        }
    }

    /**
     * Ensures that both home and away teams are set up on a match object,
     * typically with default formations and squads if not already present.
     * This is useful for generating more complete reports for unplayed matches.
     * Relies on IMatch.setTeam(ITeam) being ableto correctly assign the team.
     */
    private void ensureTeamsAreSetupForMatch(IMatch match) {
        if (match == null) return;

        IClub homeClub = match.getHomeClub();
        ITeam homeTeam = match.getHomeTeam();

        if (homeTeam == null && homeClub != null) {
            TeamImpl newHomeTeam = new TeamImpl(homeClub, new FormationImpl(FormationType.F442)); // Default
            if (currentSeason instanceof SeasonImpl) {
                ((SeasonImpl) currentSeason).populateDefaultSquad(newHomeTeam, homeClub);
            }
            match.setTeam(newHomeTeam);
        }

        IClub awayClub = match.getAwayClub();
        ITeam awayTeam = match.getAwayTeam();

        if (awayTeam == null && awayClub != null) {
            TeamImpl newAwayTeam = new TeamImpl(awayClub, new FormationImpl(FormationType.F442)); // Default
            if (currentSeason instanceof SeasonImpl) {
                ((SeasonImpl) currentSeason).populateDefaultSquad(newAwayTeam, awayClub);
            }
            match.setTeam(newAwayTeam);
        }
    }

    /**
     * Handles exporting the next match involving the player-managed club to an HTML file.
     * It finds the next unplayed match, ensures team setups are complete (even if default),
     * and prompts the user for an output HTML filename.
     * The export is performed using {@link MatchHtmlGenerator#generate(IMatch, String)}.
     * Provides feedback on the export process and warnings if the match is unplayed.
     */
    private void handleExportNextMatchToHtml() {
        if (playerManagedClub == null) {
            uiManager.displayError("Nenhum clube está a ser gerido.");
            return;
        }
        IMatch nextMatch = findNextMatchForPlayerClub();
        if (nextMatch == null) {
            uiManager.displayMessage("Não há próximo jogo para o seu clube ou a época terminou. Nada para exportar.");
            return;
        }

        ensureTeamsAreSetupForMatch(nextMatch);

        if (!nextMatch.isPlayed()) {
            uiManager.displayMessage("O próximo jogo (" + nextMatch.getHomeClub().getName() + " vs " + nextMatch.getAwayClub().getName() + ") ainda não foi jogado.");
            uiManager.displayMessage("O relatório HTML será gerado com as informações disponíveis (formações e planteis podem ser os padrão).");
        }

        String matchHtmlFileName = uiManager.getUserStringInput("Insira o nome do ficheiro HTML de saída para o jogo (ex: jogo_report.html): ");
        if (matchHtmlFileName != null && !matchHtmlFileName.trim().isEmpty()) {
            try {
                MatchHtmlGenerator.generate(nextMatch, matchHtmlFileName);
                uiManager.displayMessage("Relatório do jogo em HTML gerado: " + matchHtmlFileName);
            } catch (IOException e) {
                uiManager.displayError("Erro ao gerar HTML do jogo: " + e.getMessage());
            } catch (IllegalArgumentException e) { // Catch specific exception from generator
                uiManager.displayError("Erro nos parâmetros para gerar HTML do jogo: " + e.getMessage());
            }
        } else {
            uiManager.displayMessage("Nome do ficheiro inválido. Exportação HTML cancelada.");
        }
    }

    /**
     * Handles exporting the player-managed club's details to an HTML file.
     * This includes the club's information and its roster.
     * The user is prompted for an output HTML filename.
     * The export is performed using {@link ClubHtmlGenerator#generate(IClub, String)}.
     * Provides feedback on the export process.
     */
    private void handleExportManagedClubToHtml() {
        if (playerManagedClub == null) {
            uiManager.displayError("Nenhum clube está a ser gerido. Nada para exportar.");
            return;
        }

        uiManager.displayMessage("A exportar dados do clube gerido (" + playerManagedClub.getName() + ") para HTML...");
        String clubHtmlFileName = uiManager.getUserStringInput("Insira o nome do ficheiro HTML de saída para o clube (ex: " + playerManagedClub.getCode().toLowerCase() + "_club.html): ");

        if (clubHtmlFileName != null && !clubHtmlFileName.trim().isEmpty()) {
            try {
                ClubHtmlGenerator.generate(playerManagedClub, clubHtmlFileName);
                uiManager.displayMessage("Relatório do clube em HTML gerado: " + clubHtmlFileName);
            } catch (IOException e) {
                uiManager.displayError("Erro ao gerar HTML do clube: " + e.getMessage());
            } catch (IllegalArgumentException e) { // Catch specific exception from generator
                uiManager.displayError("Erro nos parâmetros para gerar HTML do clube: " + e.getMessage());
            }
        } else {
            uiManager.displayMessage("Nome do ficheiro inválido. Exportação HTML cancelada.");
        }
    }

    /**
     * Handles exporting the current league's data to an HTML file.
     * This process involves:
     * 1. Exporting the league data to a temporary JSON file.
     * 2. Generating the final HTML report from that JSON file.
     * The user is prompted for the output HTML filename.
     * Provides feedback on each step or reports any errors encountered.
     *
     * @throws JSONException If there's an error during JSON object creation from league data.
     * @throws IllegalArgumentException If invalid parameters are used for HTML/JSON generation.
     */
    private void handleExportLeagueToHtml() {
        if (league == null) {
            uiManager.displayError("Nenhuma liga carregada. Nada para exportar.");
            return;
        }

        uiManager.displayMessage("A exportar dados da liga (" + league.getName() + ") para HTML...");

        // Define filenames
        String leagueJsonFileName = league.getName().replaceAll("[^a-zA-Z0-9.-]", "_") + "_league_temp_data.json";
        String leagueHtmlFileName = uiManager.getUserStringInput("Insira o nome do ficheiro HTML de saída para a liga (ex: " + league.getName().replaceAll("[^a-zA-Z0-9.-]", "_").toLowerCase() + "_league.html): ");

        if (leagueHtmlFileName == null || leagueHtmlFileName.trim().isEmpty()) {
            uiManager.displayMessage("Nome do ficheiro HTML inválido. Exportação cancelada.");
            return;
        }

        try {
            // Step 1: Export League data to a temporary JSON file
            // We need to cast to LeagueImpl to call the specific exportToJsonFile or toJsonObject
            if (league instanceof pt.estg.lsirc.footballsim.impl.league.LeagueImpl) {
                ((pt.estg.lsirc.footballsim.impl.league.LeagueImpl) league).exportToJsonFile(leagueJsonFileName);
                uiManager.displayMessage("Dados da liga exportados temporariamente para JSON: " + leagueJsonFileName);

                // Step 2: Generate HTML from the JSON file
                LeagueHtmlGenerator.generate(leagueJsonFileName, leagueHtmlFileName);
                uiManager.displayMessage("Relatório da liga em HTML gerado: " + leagueHtmlFileName);
            } else {
                uiManager.displayError("Não é possível exportar a liga para JSON (tipo de liga desconhecido).");
                return;
            }

        } catch (IOException e) {
            uiManager.displayError("Erro de I/O ao gerar HTML da liga: " + e.getMessage());
        } catch (JSONException e) { // Catch from LeagueImpl's JSON generation
            uiManager.displayError("Erro ao gerar JSON para a liga: " + e.getMessage());
        } catch (IllegalArgumentException e) { // Catch from generators or LeagueImpl
            uiManager.displayError("Erro nos parâmetros para gerar HTML/JSON da liga: " + e.getMessage());
        }
    }


    /**
     * Handles the "Manage Squad" menu option.
     * Displays the current squad of the player-managed club and allows the user
     * to view detailed information about a specific player by entering their jersey number.
     * -!- Currently, full squad management (transfers) is not implemented. -!-
     */
    private void handleManageSquad() {
        if (playerManagedClub == null) {
            uiManager.displayError("Nenhum clube está a ser gerido.");
            return;
        }
        uiManager.displaySquadManagementMenu(playerManagedClub);
        // Allow viewing player details
        String playerNumStr = uiManager.getUserStringInput("Insira o número do jogador para ver detalhes (ou 0 para voltar): ");
        try {
            int playerNum = Integer.parseInt(playerNumStr);
            if (playerNum == 0) return; // Back to main menu

            IPlayer foundPlayer = null;
            for (IPlayer p : playerManagedClub.getPlayers()) {
                if (p != null && p.getNumber() == playerNum) {
                    foundPlayer = p;
                    break;
                }
            }
            if (foundPlayer != null) {
                uiManager.displayPlayerDetails(foundPlayer);
            } else {
                uiManager.displayError("Jogador com o número " + playerNum + " não encontrado no seu plantel.");
            }
        } catch (NumberFormatException e) {
            if (!playerNumStr.isEmpty()) uiManager.displayError("Número inválido.");
        }
    }

    /**
     * Finds the next unplayed match involving the player-managed club.
     * It iterates through the schedule from the current round onwards to locate
     * the very next match where the {@link #playerManagedClub} is either the home
     * or away team, provided the match has not yet been played.
     * @return The next {@link IMatch} for the player's club, or {@code null} if no
     *         upcoming matches are found or the season is complete.
     */
    private IMatch findNextMatchForPlayerClub() {
        if (playerManagedClub == null || currentSeason.isSeasonComplete() || currentSeason.getSchedule() == null) return null;
        for (int r = currentSeason.getCurrentRound(); r <= currentSeason.getMaxRounds(); r++) { // Start from current round
            IMatch[] matchesInRound = currentSeason.getSchedule().getMatchesForRound(r);
            if (matchesInRound == null) continue; // Skip if no matches for this round
            for (IMatch match : matchesInRound) {
                if (match != null && !match.isPlayed() &&
                        (match.getHomeClub().equals(playerManagedClub) || match.getAwayClub().equals(playerManagedClub))) {
                    return match;
                }
            }
        }
        return null;
    }

    /**
     * Ensures that the player-managed club has a {@link ITeam} object set up for its
     * next match, even if the player hasn't explicitly prepared it.
     * This prevents errors during round simulation by guaranteeing that the player's
     * team in the upcoming match has a default formation and a populated squad.
     * If the team object for the match is missing or incomplete, it will be initialized
     * with a default 4-4-2 formation and a standard squad from the club's players.
     */
    private void preparePlayerClubForNextMatchIfNotSet() {
        IMatch nextMatch = findNextMatchForPlayerClub();
        if (nextMatch != null) {
            boolean isHomeTeam = nextMatch.getHomeClub().equals(playerManagedClub);
            ITeam playerTeamForMatch = isHomeTeam ? nextMatch.getHomeTeam() : nextMatch.getAwayTeam();

            // If the team for the match isn't set up yet or is incomplete
            if (playerTeamForMatch == null || !(playerTeamForMatch instanceof TeamImpl) || playerTeamForMatch.getPlayers() == null || playerTeamForMatch.getPlayers().length < 11) {
                uiManager.displayMessage("A aplicar formação e plantel padrão para o seu próximo jogo (se ainda não definido).");
                IFormation defaultFormation = new FormationImpl(FormationType.F442); // Default
                TeamImpl newTeam = new TeamImpl(playerManagedClub, defaultFormation);
                if (currentSeason instanceof SeasonImpl) {
                    // Populate with eligible players from the club
                    ((SeasonImpl) currentSeason).populateDefaultSquad(newTeam, playerManagedClub);
                }
                nextMatch.setTeam(newTeam);
            }
        }
    }

    /**
     * Handles the "Prepare Next Match" menu option.
     * Identifies the next match for the player's club and allows the user
     * to perform preparation tasks, such as choosing a formation. Currently,
     * detailed squad selection (ex., choosing starting XI) is a placeholder.
     * If the team for the match isn't initialized, it sets up a default one.
     */
    private void handlePrepareNextMatch() {
        if (playerManagedClub == null) {
            uiManager.displayError("Nenhum clube está a ser gerido."); return;
        }
        IMatch nextMatch = findNextMatchForPlayerClub();
        if (nextMatch == null) {
            uiManager.displayMessage("Não há próximos jogos agendados para " + playerManagedClub.getName() + " ou a época terminou.");
            return;
        }

        uiManager.displayMessage("\n--- Preparar Jogo: " + nextMatch.getHomeClub().getName() + " vs " + nextMatch.getAwayClub().getName() + " (Jornada " + nextMatch.getRound() + ") ---");

        boolean isHome = nextMatch.getHomeClub().equals(playerManagedClub);
        ITeam teamToPrepare = isHome ? nextMatch.getHomeTeam() : nextMatch.getAwayTeam();

        // If the team object for the match hasn't been properly initialized yet, do so now
        if (teamToPrepare == null || !(teamToPrepare instanceof TeamImpl) || teamToPrepare.getPlayers() == null || teamToPrepare.getPlayers().length < 11) {
            IFormation defaultFormation = new FormationImpl(FormationType.F442); // Default formation
            teamToPrepare = new TeamImpl(playerManagedClub, defaultFormation); // Create a new team instance
            if (currentSeason instanceof SeasonImpl) {
                // Populate the team with players from the managed club
                ((SeasonImpl) currentSeason).populateDefaultSquad((TeamImpl) teamToPrepare, playerManagedClub);
            }
            nextMatch.setTeam(teamToPrepare); // Assign this newly created/populated team to the match
        }

        uiManager.displayMatchPreparationMenu(teamToPrepare);

        FormationType chosenFormationType = uiManager.promptForFormation();
        if (chosenFormationType != null) {
            teamToPrepare.setFormation(new FormationImpl(chosenFormationType));
            uiManager.displayMessage("Formação atualizada para: " + chosenFormationType.getDisplayName());
        }

        // Placeholder for detailed squad selection
        uiManager.displayMessage("Seleção de 11 inicial e substitutos não implementada. Usando plantel padrão.");
        uiManager.displayPlayersList(teamToPrepare.getPlayers(), playerManagedClub.getName()); // Show current squad for match
    }

    /**
     * Handles the "View Statistics" menu option.
     * Presents a submenu for various statistics. Currently, it supports displaying
     * top scorers. Other team statistics are noted as not yet implemented.
     */
    private void handleViewStatistics() {
        uiManager.displayStatisticsMenu(); // Shows initial stat menu options

        int choice = uiManager.getUserChoice();
        switch(choice) {
            case 1: // Player Statistics (Top Scorers)
                displayTopScorers();
                break;
            case 2: // Team Statistics (Placeholder)
                uiManager.displayMessage("Estatísticas detalhadas de equipas ainda não implementadas.");
                // Could show W-D-L for each team (already visible in standings)
                break;
            case 0: // Back
                return;
            default:
                uiManager.displayInvalidOption();
        }
    }

    /**
     * Aggregates goal statistics for all players across all played matches in the current season.
     * It processes each played match, finding {@link IGoalEvent} instances to track goals scored by each unique player
     * using a {@code PlayerGoalStat} helper class.
     * @return An array of {@link PlayerGoalStat} objects, each containing a player and their total goals.
     *         The array might be empty if no goals have been scored or data is unavailable.
     */
    private PlayerGoalStat[] aggregateGoalStats() {
        if (currentSeason == null || currentSeason.getMatches() == null) return new PlayerGoalStat[0];

        // Step 1: Collect all unique players who have played.
        int maxPossiblePlayers = 0;
        for(IClub club : currentSeason.getCurrentClubs()){
            if(club != null) maxPossiblePlayers += club.getPlayerCount();
        }
        if(maxPossiblePlayers == 0) return new PlayerGoalStat[0];

        PlayerGoalStat[] allPlayerStats = new PlayerGoalStat[maxPossiblePlayers];
        int actualPlayerStatCount = 0;

        // Iterate through all matches and all goal events
        for (IMatch match : currentSeason.getMatches()) {
            if (match == null || !match.isPlayed()) continue;
            for (IEvent event : match.getEvents()) {
                if (event instanceof IGoalEvent) {
                    IGoalEvent goalEvent = (IGoalEvent) event;
                    IPlayer scorer = goalEvent.getPlayer();
                    // Requires casting to access specific implementation detail to get scoring team
                    ITeam scoringTeam = ((pt.estg.lsirc.footballsim.impl.event.GoalEventImpl)goalEvent).getScoringTeam();

                    if (scorer != null && scoringTeam != null && scoringTeam.getClub() != null) {
                        // Find or add player to our stats array
                        int playerStatIndex = -1;
                        for (int i = 0; i < actualPlayerStatCount; i++) {
                            // Using equals() for player comparison
                            if (allPlayerStats[i] != null && allPlayerStats[i].player.equals(scorer)) {
                                playerStatIndex = i;
                                break;
                            }
                        }
                        if (playerStatIndex == -1) { // New scorer
                            if (actualPlayerStatCount < allPlayerStats.length) {
                                allPlayerStats[actualPlayerStatCount] = new PlayerGoalStat(scorer, scoringTeam.getClub().getCode());
                                playerStatIndex = actualPlayerStatCount;
                                actualPlayerStatCount++;
                            } else {
                                System.err.println("Excedido o limite de jogadores para estatísticas de golos. Considerar aumentar o tamanho do array.");
                                continue; // Skip if array is full
                            }
                        }
                        allPlayerStats[playerStatIndex].incrementGoals();
                    }
                }
            }
        }

        // Trim the array to actual size
        PlayerGoalStat[] finalStats = new PlayerGoalStat[actualPlayerStatCount];
        System.arraycopy(allPlayerStats, 0, finalStats, 0, actualPlayerStatCount);
        return finalStats;
    }

    /**
     * Displays the top scorers in the current season.
     * It first aggregates all goal statistics using {@link #aggregateGoalStats()},
     * then sorts the resulting list of players by their goal count in descending order.
     * Finally, it displays up to the top 10 players who have scored at least one goal.
     */
    private void displayTopScorers() {
        PlayerGoalStat[] goalStats = aggregateGoalStats();
        if (goalStats.length == 0) {
            uiManager.displayMessage("Nenhum golo marcado ainda ou dados indisponíveis.");
            return;
        }

        // Sort by goals in descending order (simple bubble sort for demonstration)
        for (int i = 0; i < goalStats.length - 1; i++) {
            for (int j = 0; j < goalStats.length - i - 1; j++) {
                if (goalStats[j].goals < goalStats[j+1].goals) {
                    PlayerGoalStat temp = goalStats[j];
                    goalStats[j] = goalStats[j+1];
                    goalStats[j+1] = temp;
                }
            }
        }

        uiManager.displayMessage("\n--- MELHORES MARCADORES ---");
        int limit = Math.min(10, goalStats.length); // Show top 10, or fewer if less than 10 players
        for (int i = 0; i < limit; i++) {
            if (goalStats[i].goals > 0) { // Only show players who scored at least one goal
                uiManager.displayMessage((i+1) + ". " + goalStats[i].toString());
            }
        }
    }

    /**
     * A helper class to hold a player's goal statistics.
     */
    private static class PlayerGoalStat {
        public final IPlayer player;
        public final String clubCode;
        public int goals;

        public PlayerGoalStat(IPlayer player, String clubCode) {
            this.player = player;
            this.clubCode = clubCode;
            this.goals = 0;
        }

        public void incrementGoals() {
            this.goals++;
        }

        @Override
        public String toString() {
            return player.getName() + " (" + clubCode + "): " + goals + " golos";
        }
    }
}