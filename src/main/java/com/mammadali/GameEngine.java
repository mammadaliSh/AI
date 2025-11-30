package com.mammadali;

import java.util.ArrayList;
import java.util.List;

/**
 * Game rules + basic operations (as in assignment):
 *  - initial_state
 *  - player
 *  - actions
 *  - result
 *  - winner
 *  - terminal
 *  - utility
 */
public class GameEngine {

    public static State initialState(int m, int k) {
        return new State(m, k);
    }

    public static char player(State s) {
        return s.getPlayerToMove();
    }

    public static List<Move> actions(State s) {
        List<Move> moves = new ArrayList<>();
        char[][] b = s.getBoard();
        int m = s.getM();
        for (int r = 0; r < m; r++) {
            for (int c = 0; c < m; c++) {
                if (b[r][c] == '.') {
                    moves.add(new Move(r, c));
                }
            }
        }
        return moves;
    }

    public static State result(State s, Move a) {
        return s.applyMove(a);
    }

    /**
     * Winner detection for general m, k.
     *  - checks all rows, columns, and diagonals.
     *  - returns 'X', 'O', or null if no winner.
     */
    public static Character winner(State s) {
        int m = s.getM();
        int k = s.getK();
        char[][] b = s.getBoard();

        // check rows
        for (int r = 0; r < m; r++) {
            Character w = checkLine(b[r], k);
            if (w != null) return w;
        }

        // check columns
        for (int c = 0; c < m; c++) {
            char[] col = new char[m];
            for (int r = 0; r < m; r++) {
                col[r] = b[r][c];
            }
            Character w = checkLine(col, k);
            if (w != null) return w;
        }

        // main diagonals (dr = +1, dc = +1)
        for (int startCol = 0; startCol < m; startCol++) {
            int len = Math.min(m, m - startCol);
            char[] diag = new char[len];
            for (int i = 0; i < len; i++) {
                diag[i] = b[i][startCol + i];
            }
            Character w = checkLine(diag, k);
            if (w != null) return w;
        }
        for (int startRow = 1; startRow < m; startRow++) {
            int len = Math.min(m - startRow, m);
            char[] diag = new char[len];
            for (int i = 0; i < len; i++) {
                diag[i] = b[startRow + i][i];
            }
            Character w = checkLine(diag, k);
            if (w != null) return w;
        }

        // anti-diagonals (dr = +1, dc = -1)
        for (int startCol = 0; startCol < m; startCol++) {
            int len = Math.min(m, startCol + 1);
            char[] diag = new char[len];
            for (int i = 0; i < len; i++) {
                diag[i] = b[i][startCol - i];
            }
            Character w = checkLine(diag, k);
            if (w != null) return w;
        }
        for (int startRow = 1; startRow < m; startRow++) {
            int len = Math.min(m - startRow, m);
            char[] diag = new char[len];
            for (int i = 0; i < len; i++) {
                diag[i] = b[startRow + i][m - 1 - i];
            }
            Character w = checkLine(diag, k);
            if (w != null) return w;
        }

        return null;
    }

    /**
     * Checks a 1D line for k in a row.
     */
    private static Character checkLine(char[] line, int k) {
        int countX = 0;
        int countO = 0;
        for (char cell : line) {
            if (cell == 'X') {
                countX++;
                countO = 0;
            } else if (cell == 'O') {
                countO++;
                countX = 0;
            } else {
                countX = 0;
                countO = 0;
            }
            if (countX >= k) return 'X';
            if (countO >= k) return 'O';
        }
        return null;
    }

    public static boolean terminal(State s) {
        if (winner(s) != null) return true;
        char[][] b = s.getBoard();
        int m = s.getM();
        for (int r = 0; r < m; r++) {
            for (int c = 0; c < m; c++) {
                if (b[r][c] == '.') {
                    return false;
                }
            }
        }
        return true; // full board, no winner -> draw
    }

    /**
     * +1 if X wins, -1 if O wins, 0 if draw, null otherwise (non-terminal).
     */
    public static Integer utility(State s) {
        Character w = winner(s);
        if (w == null) {
            if (!terminal(s)) return null;
            return 0;
        }
        return (w == 'X') ? 1 : -1;
    }

    public static void printBoard(State s) {
        int m = s.getM();
        char[][] b = s.getBoard();
        System.out.print("   ");
        for (int c = 0; c < m; c++) {
            System.out.print(c + " ");
        }
        System.out.println();
        for (int r = 0; r < m; r++) {
            System.out.printf("%2d ", r);
            for (int c = 0; c < m; c++) {
                System.out.print(b[r][c] + " ");
            }
            System.out.println();
        }
    }
}

