package pt.estg.lsirc.footballsim.game;

import com.ppstudios.footballmanager.api.contracts.league.ISchedule;
import com.ppstudios.footballmanager.api.contracts.league.ISeason;
import com.ppstudios.footballmanager.api.contracts.league.IStanding;
import com.ppstudios.footballmanager.api.contracts.match.IMatch;
import com.ppstudios.footballmanager.api.contracts.player.IPlayer;
import com.ppstudios.footballmanager.api.contracts.team.IClub;
import com.ppstudios.footballmanager.api.contracts.team.ITeam;
import pt.estg.lsirc.footballsim.impl.team.FormationType;

import java.sql.SQLOutput;
import java.util.Scanner;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Manages all text-based user interface interactions for the Football Manager Game.
 * This class displays menus, game messages, game data (like schedules, standings, player details),
 * and captures user input from the console. It bridges the game's logic with player interaction.
 */
public class UIManager {
    /**
     * The scanner object used to read input from the console (System.in).
     */
    private Scanner scanner;

    /**
     * Constructs a new {@code UIManager} instance.
     * Initializes the {@link Scanner} to read user input.
     */
    public UIManager() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Displays a general message to the user.
     *
     * @param message The string message to be displayed.
     */
    public void displayMessage(String message) {
        System.out.println(message);
    }

    /**
     * Displays an error message to the user, typically to {@code System.err}.
     *
     * @param errorMessage The string error message to be displayed.
     */
    public void displayError(String errorMessage) {
        System.err.println("ERRO: " + errorMessage);
    }

    /**
     * Displays a warning message to the user.
     *
     * @param warningMessage The string warning message to be displayed.
     */
    public void displayWarning(String warningMessage) {
        System.out.println("AVISO: " + warningMessage);
    }

    /**
     * Prompts the user for a numeric choice and reads their input.
     * If the input is not a valid number, it returns {@code -99}.
     *
     * @return The integer chosen by the user, or {@code -99} if the input was invalid.
     */
    public int getUserChoice() {
        System.out.print("Opção: ");
        String line = scanner.nextLine();
        try {
            return Integer.parseInt(line.trim());
        } catch (NumberFormatException e) {
            return -99; // Special value for invalid input
        }
    }

    /**
     * Prompts the user for a string input and returns the trimmed line.
     *
     * @param prompt The message to display to the user.
     * @return The trimmed string entered by the user.
     */
    public String getUserStringInput(String prompt) {
        System.out.print(prompt + " ");
        return scanner.nextLine().trim();
    }

    /**
     * Prompts the user for a yes/no confirmation.
     * It repeatedly asks for input until a valid 'S' (Sim/Yes) or 'N' (Não/No) is provided.
     *
     * @param prompt The question to ask the user (ex., "Deseja continuar?").
     * @return {@code true} if the user confirms 'S', {@code false} if they confirm 'N'.
     */
    public boolean getUserConfirmation(String prompt) {
        String input;
        while (true) {
            input = getUserStringInput(prompt + " (S/N):").toLowerCase();
            if ("s".equals(input) || "sim".equals(input)) return true;
            if ("n".equals(input) || "nao".equals(input) || "não".equals(input)) return false;
            displayError("Resposta inválida. Por favor, insira S ou N.");
        }
    }

    /**
     * Pauses the console output and waits for the user to press the ENTER key.
     */
    public void pressEnterToContinue() {
        System.out.println("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }

    /**
     * Closes the {@link Scanner} object to release system resources.
     */
    public void closeScanner() {
        if (scanner != null) {
            scanner.close();
        }
    }

    /**
     * Displays a welcome message at the start of the game.
     */
    public void displayWelcomeMessage() {
        System.out.println("=============================================");
        System.out.println(" Bem-vindo ao Football Simulator (LSIRC/ESTG)");
        System.out.println("=============================================");
    }

    /**
     * Displays a farewell message when the game ends.
     */
    public void displayGoodbyeMessage() {
        System.out.println("\nObrigado por jogar! Até à próxima.");
        System.out.println("=============================================");
    }

    /**
     * Displays the main menu options to the user.
     * This menu includes options for managing the squad, viewing the schedule,
     * preparing matches, simulating rounds, viewing statistics, and exiting.
     */
    public void displayMainMenu() {
        System.out.println("\n*** MENU PRINCIPAL ***");
        System.out.println("1. Gerir Plantel (Ver Jogadores)");
        System.out.println("2. Ver Calendário e Classificação");
        System.out.println("3. Preparar Próximo Jogo");
        System.out.println("4. Simular Próxima Jornada");
        System.out.println("5. Estatísticas (Melhores Marcadores)");
        System.out.println("6. Sair do Jogo");
        System.out.println("7. Simular Temporada Completa");
        System.out.println("8. Exportar Dados (JSON / HTML)");
        System.out.println("9. Exportar Dados do Próximo Jogo");
        System.out.println("10. Exportar Dados do Clube Gerido"); // not great
        System.out.println("11. Exportar Dados da Liga"); // also not great
    }

    /**
     * Informs the user that their last input was an invalid option.
     */
    public void displayInvalidOption() {
        displayError("Opção inválida. Tente novamente.");
    }

    /**
     * Displays the squad management menu for a specific club.
     * It lists all players and provides instructions for viewing details.
     *
     * @param club The {@link IClub} whose squad is to be displayed.
     */
    public void displaySquadManagementMenu(IClub club) {
        if (club == null) { displayError("Nenhum clube selecionado para gestão."); return; }
        System.out.println("\n--- Gestão de Plantel: " + club.getName() + " ---");
        displayPlayersList(club.getPlayers(), club.getName());
        System.out.println("------------------------------------------------------------------------------");
        System.out.println("Use a opção de Estatísticas (Menu Principal -> 5 -> 1) para ver detalhes de um jogador específico.");
        System.out.println("0. Voltar ao Menu Principal (ou qualquer tecla para continuar se não for um submenu)");
    }

    /**
     * Displays a formatted list of players, including their number, name, age, position, and key attributes.
     *
     * @param players  An array of {@link IPlayer} objects to display.
     * @param teamName The name of the team or club these players belong to, for context.
     */
    public void displayPlayersList(IPlayer[] players, String teamName) {
        if (players == null || players.length == 0) { displayMessage("Não há jogadores para mostrar para " + (teamName != null ? teamName : "a equipa") + "."); return; }
        System.out.println("\n--- Plantel de " + (teamName != null ? teamName : "Equipa") + " ("+players.length+" jogadores) ---");
        System.out.printf("%-4s %-25s %-5s %-20s %-5s %-5s %-5s%n", "Nr.", "Nome", "Idade", "Posição", "REM", "PAS", "VEL");
        System.out.println("------------------------------------------------------------------------------");
        for (IPlayer player : players) {
            if (player != null) {
                System.out.printf("%-4d %-25.25s %-5d %-20.20s %-5d %-5d %-5d%n",
                        player.getNumber(),
                        player.getName().length() > 25 ? player.getName().substring(0,22)+"..." : player.getName(),
                        player.getAge(),
                        player.getPosition() != null ? player.getPosition().getDescription() : "N/A",
                        player.getShooting(), player.getPassing(), player.getSpeed());
            }
        }
    }

    /**
     * Displays detailed information about a specific player, including personal details and core attributes.
     *
     * @param player The {@link IPlayer} whose details are to be displayed.
     */
    public void displayPlayerDetails(IPlayer player) {
        if (player == null) { displayError("Jogador não encontrado."); return; }
        System.out.println("\n--- Detalhes do Jogador: " + player.getName() + " (#" + player.getNumber() + ") ---");
        System.out.println("Posição: " + (player.getPosition() != null ? player.getPosition().getDescription() : "N/A"));
        System.out.println("Idade: " + player.getAge() + " (Nasc: " + (player.getBirthDate() != null ? player.getBirthDate().toString() : "N/A") + ")");
        System.out.println("Nacionalidade: " + player.getNationality());
        System.out.println("Pé Preferido: " + (player.getPreferredFoot() != null ? player.getPreferredFoot().getPreferredFoot() : "N/A"));
        System.out.println("Altura: " + String.format("%.0f", player.getHeight()) + "cm | Peso: " + String.format("%.1f", player.getWeight()) + "kg");
        System.out.println("--- Habilidades ---");
        System.out.println("Remate: " + player.getShooting() + " | Passe: " + player.getPassing());
        System.out.println("Velocidade: " + player.getSpeed() + " | Resistência: " + player.getStamina());
        System.out.println("---------------------------------------");
    }

    /**
     * Displays both the season's schedule and the league standings.
     * This method calls {@link #displaySchedule} and {@link #displayStandings}.
     *
     * @param season The {@link ISeason} containing the schedule and standings.
     */
    public void displayScheduleAndStandings(ISeason season) {
        if (season == null) { displayError("Nenhuma época ativa."); return; }
        System.out.println("\n--- Época: " + season.getName() + " " + season.getYear() + " ---");
        displaySchedule(season.getSchedule(), season.getCurrentRound(), season.getMaxRounds());
        displayStandings(season.getLeagueStandings());
    }

    /**
     * Displays a portion of the season's match schedule, focusing on the current and next few rounds.
     * It shows match-ups and results for played games.
     *
     * @param schedule    The {@link ISchedule} object containing all matches.
     * @param currentRound The current round number of the season.
     * @param maxRounds    The total number of rounds in the season.
     */
    public void displaySchedule(ISchedule schedule, int currentRound, int maxRounds) {
        if (schedule == null) { displayMessage("Calendário não disponível."); return; }
        System.out.println("\n=== CALENDÁRIO (Jornada Atual: " + currentRound + "/" + maxRounds + ") ===");
        int displayStartRound = Math.max(1, currentRound);
        int displayLimit = Math.min(displayStartRound + 2, maxRounds);
        if (currentRound == 0 && maxRounds > 0) displayLimit = Math.min(3, maxRounds);

        if (maxRounds == 0) {
            System.out.println("Nenhuma jornada no calendário (provavelmente devido a poucos clubes).");
            return;
        }

        for (int r = displayStartRound; r <= displayLimit; r++) {
            IMatch[] matchesInRound = schedule.getMatchesForRound(r);
            if (matchesInRound != null && matchesInRound.length > 0) {
                System.out.println("\n-- Jornada " + r + " --");
                for (IMatch match : matchesInRound) {
                    if (match != null && match.getHomeClub() != null && match.getAwayClub() != null) {
                        String home = match.getHomeClub().getCode();
                        String away = match.getAwayClub().getCode();
                        if (match.isPlayed() && match instanceof pt.estg.lsirc.footballsim.impl.match.MatchImpl) {
                            pt.estg.lsirc.footballsim.impl.match.MatchImpl mImpl = (pt.estg.lsirc.footballsim.impl.match.MatchImpl) match;
                            System.out.printf("  %-10s %1d - %-1d %-10s%n", home, mImpl.getHomeScore(), mImpl.getAwayScore(), away);
                        } else {
                            System.out.printf("  %-10s vs %-10s%n", home, away);
                        }
                    }
                }
            } else if (r <= maxRounds){
                System.out.println("\n-- Jornada " + r + " (Sem jogos agendados) --");
            }
        }
        if (displayLimit < maxRounds) System.out.println("... (mais jornadas no calendário completo - verifique opção de calendário total se implementada)");
    }

    /**
     * Displays the current league standings in a formatted table.
     * It includes position, team name, points, matches played, wins, draws, losses,
     * goals scored, goals conceded, and goal difference.
     *
     * @param standings An array of {@link IStanding} objects representing the league table.
     */
    public void displayStandings(IStanding[] standings) {
        if (standings == null || standings.length == 0) { displayMessage("Classificação indisponível."); return; }
        System.out.println("\n=== CLASSIFICAÇÃO ===");
        System.out.printf("%-4s %-20.20s %3s %3s %3s %3s %3s %3s %4s %4s%n", "Pos", "Equipa", "Pts", "J", "V", "E", "D", "GM", "GS", "DG");
        System.out.println("--------------------------------------------------------------------------");
        for (int i = 0; i < standings.length; i++) {
            IStanding s = standings[i];
            if (s != null && s.getTeam() != null && s.getTeam().getClub() != null) {
                String clubName = s.getTeam().getClub().getName();
                System.out.printf("%-4d %-20.20s %3d %3d %3d %3d %3d %3d %4d %4d%n",
                        (i + 1),
                        clubName.length() > 20 ? clubName.substring(0, 17) + "..." : clubName,
                        s.getPoints(), s.getTotalMatches(),
                        s.getWins(), s.getDraws(), s.getLosses(), s.getGoalScored(),
                        s.getGoalsConceded(), s.getGoalDifference());
            }
        }
        System.out.println("--------------------------------------------------------------------------");
    }

    /**
     * Displays the menu for preparing the player's team for an upcoming match.
     * It shows the current formation and players, offering options to change formation.
     *
     * @param playerTeam The {@link ITeam} object representing the player's team for the upcoming match.
     */
    public void displayMatchPreparationMenu(ITeam playerTeam) {
        if (playerTeam == null || playerTeam.getClub() == null) { displayError("Equipa do jogador não definida para preparação."); return; }
        System.out.println("\n--- Preparar Jogo: " + playerTeam.getClub().getName() + " ---");
        System.out.println("Formação Atual: " + (playerTeam.getFormation() != null ? playerTeam.getFormation().getDisplayName() : "N/A"));
        System.out.println("Plantel para o jogo (Titulares e Suplentes):");
        displayPlayersList(playerTeam.getPlayers(), playerTeam.getClub().getName());
        System.out.println("1. Alterar Formação");
        System.out.println("2. Gerir 11 Inicial / Substituições (Não implementado em detalhe)");
        System.out.println("0. Concluir Preparação / Voltar");
    }

    /**
     * Prompts the user to select a tactical formation from available options.
     *
     * @return The {@link FormationType} chosen by the user, or {@code null} if cancelled or invalid input.
     */
    public FormationType promptForFormation() {
        System.out.println("\nEscolha a Formação Tática:");
        int i = 1;
        FormationType[] availableFormations = FormationType.values();
        for (FormationType ft : availableFormations) {
            if (ft != FormationType.CUSTOM) { // CUSTOM is not selectable via menu
                System.out.println(i + ". " + ft.getDisplayName());
                i++;
            }
        }
        System.out.println("0. Manter Formação Atual / Cancelar");

        int choice = getUserChoice();
        if (choice == 0) return null;

        int currentOption = 1;
        for (FormationType ft : availableFormations) {
            if (ft != FormationType.CUSTOM) {
                if (currentOption == choice) {
                    return ft;
                }
                currentOption++;
            }
        }
        displayError("Escolha de formação inválida.");
        return null;
    }

    /**
     * Displays the results of the most recently simulated round, followed by the updated league standings.
     *
     * @param season The {@link ISeason} from which to retrieve round results and standings.
     */
    public void displayRoundResults(ISeason season) {
        if (season == null || season.getCurrentRound() == 0) { displayMessage("Nenhuma jornada simulada."); return; }
        int lastPlayedRound = season.getCurrentRound();
        System.out.println("\n*** RESULTADOS DA JORNADA " + lastPlayedRound + " ***");
        IMatch[] matches = season.getMatches(lastPlayedRound);
        if (matches != null && matches.length > 0) {
            for (IMatch match : matches) {
                if (match != null && match.isPlayed()) System.out.println("  " + season.displayMatchResult(match));
            }
        } else {
            displayMessage("Sem jogos para a jornada " + lastPlayedRound + ".");
        }
        displayStandings(season.getLeagueStandings());
    }

    /**
     * Displays the general statistics menu, offering options for various statistical views.
     */
    public void displayStatisticsMenu() {
        System.out.println("\n--- ESTATÍSTICAS ---");
        System.out.println("1. Melhores Marcadores");
        System.out.println("2. Estatísticas de Equipa (Não Implementado)");
        System.out.println("0. Voltar");
    }

    /**
     * Displays a message indicating the end of the season, congratulating the champion,
     * and showing the final league standings.
     *
     * @param season The {@link ISeason} that has just concluded.
     */
    public void displaySeasonEndMessage(ISeason season) {
        if (season == null) return;
        System.out.println("\n****** FIM DA ÉPOCA: " + season.getName() + " (" + season.getYear() + ") ******");
        IStanding[] finalStandings = season.getLeagueStandings();
        if (finalStandings != null && finalStandings.length > 0) {
            IStanding championStanding = finalStandings[0];
            if (championStanding != null && championStanding.getTeam() != null && championStanding.getTeam().getClub() != null) {
                System.out.println("CAMPEÃO: " + championStanding.getTeam().getClub().getName() + "!!!");
            } else { System.out.println("Não foi possível determinar o campeão (dados da equipa líder incompletos)."); }
        } else { System.out.println("Não foi possível determinar o campeão (classificação indisponível ou vazia)."); }
        displayStandings(finalStandings);
    }

    /**
     * Displays the final league standings of a season.
     *
     * @param season The {@link ISeason} from which to retrieve the final standings.
     */
    public void displayFinalStandings(ISeason season) {
        if (season != null) displayStandings(season.getLeagueStandings());
    }
}