package com.mammadali;

import java.util.Scanner;

/**
 * Simple console interface to play against the AI.
 */
public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Board size m (e.g., 3, 4, 5): ");
        int m = sc.nextInt();
        System.out.print("Win condition k (e.g., 3 or 4): ");
        int k = sc.nextInt();

        State state = GameEngine.initialState(m, k);
        Heuristics.EvaluationFunction heuristic = new Heuristics.DefaultHeuristic();

        System.out.print("Do you want to play as X (first)? (y/n): ");
        boolean humanIsX = sc.next().trim().toLowerCase().startsWith("y");

        int depthLimit;
        if (m == 3 && k == 3) {
            depthLimit = 9; // full search
        } else if (m == 4) {
            depthLimit = 5;
        } else if (m == 5) {
            depthLimit = 4;
        } else {
            depthLimit = 4; // default, can be tuned
        }

        while (true) {
            GameEngine.printBoard(state);

            if (GameEngine.terminal(state)) {
                Integer u = GameEngine.utility(state);
                if (u == null) {
                    System.out.println("Game over.");
                } else if (u > 0) {
                    System.out.println("X wins!");
                } else if (u < 0) {
                    System.out.println("O wins!");
                } else {
                    System.out.println("Draw!");
                }
                break;
            }

            char currentPlayer = GameEngine.player(state);
            System.out.println("Current player: " + currentPlayer);

            boolean humanTurn = (currentPlayer == 'X' && humanIsX)
                    || (currentPlayer == 'O' && !humanIsX);

            if (humanTurn) {
                System.out.print("Enter your move as 'row col': ");
                int r = sc.nextInt();
                int c = sc.nextInt();

                char[][] b = state.getBoard();
                if (r < 0 || r >= m || c < 0 || c >= m || b[r][c] != '.') {
                    System.out.println("Invalid move, try again.");
                    continue;
                }
                state = GameEngine.result(state, new Move(r, c));
            } else {
                Move aiMove;
                if (m == 3 && k == 3) {
                    // exact alpha-beta for 3x3, optimal play
                    aiMove = Search.minimaxAB(state);
                } else {
                    // depth-limited alpha-beta with heuristic
                    aiMove = Search.search(state, depthLimit, heuristic);
                }
                System.out.println("AI plays: " + aiMove);
                state = GameEngine.result(state, aiMove);
            }
        }

        sc.close();
    }
}
