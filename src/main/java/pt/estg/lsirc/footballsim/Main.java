package pt.estg.lsirc.footballsim;

import pt.estg.lsirc.footballsim.game.FootballManagerGame;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Main entry point for the Football Simulator application.
 * Creates and starts a {@link FootballManagerGame} instance.
 */
public class Main {
    /**
     * The main method executed when the application starts.
     *
     * @param args Command line arguments (currently unused).
     */
    public static void main(String[] args) {
        // Create an instance of the main game controller class
        FootballManagerGame game = new FootballManagerGame();

        // Start the game execution
        game.start();
    }
}