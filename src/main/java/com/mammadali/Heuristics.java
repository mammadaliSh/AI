package com.mammadali;

import java.util.ArrayList;
import java.util.List;

/**
 * Heuristic evaluation for depth-limited search.
 * Returns score from X's perspective (higher is better for X).
 */
public class Heuristics {

    public interface EvaluationFunction {
        int evaluate(State s);
    }

    /**
     * Default heuristic:
     *  - terminal states: huge +/- values (so they dominate).
     *  - for non-terminal: sum over all k-length segments,
     *    rewarding lines with only one player.
     */
    public static class DefaultHeuristic implements EvaluationFunction {

        @Override
        public int evaluate(State s) {
            Integer u = GameEngine.utility(s);
            if (u != null) {
                // terminal state: blow up the signal
                return u * 1_000_000;
            }

            // non-terminal: evaluate patterns
            int scoreX = scorePlayer(s, 'X');
            int scoreO = scorePlayer(s, 'O');
            return scoreX - scoreO;
        }

        private int scorePlayer(State s, char player) {
            char[][] b = s.getBoard();
            int m = s.getM();
            int k = s.getK();
            char opp = (player == 'X') ? 'O' : 'X';

            int total = 0;

            for (char[] line : collectLines(b, m)) {
                // slide window of length k over this line
                if (line.length < k) continue;
                for (int start = 0; start <= line.length - k; start++) {
                    int countP = 0;
                    int countO = 0;
                    for (int i = 0; i < k; i++) {
                        char c = line[start + i];
                        if (c == player) countP++;
                        else if (c == opp) countO++;
                    }
                    if (countO > 0 && countP > 0) {
                        // blocked by both players
                        continue;
                    }
                    if (countP == 0 && countO == 0) {
                        // empty segment: tiny potential
                        total += 1;
                    } else if (countP > 0 && countO == 0) {
                        total += patternWeight(countP);
                    } else if (countO > 0 && countP == 0) {
                        total -= patternWeight(countO);
                    }
                }
            }
            return total;
        }

        /**
         * Simple exponential-like weighting: more stones = much bigger score.
         */
        private int patternWeight(int stones) {
            // e.g. 1 -> 10, 2 -> 100, 3 -> 1000, ...
            int w = 1;
            for (int i = 0; i < stones; i++) {
                w *= 10;
            }
            return w;
        }

        /**
         * Collects all 1D lines (rows, cols, diags) from the board.
         */
        private List<char[]> collectLines(char[][] b, int m) {
            List<char[]> lines = new ArrayList<>();

            // rows
            for (int r = 0; r < m; r++) {
                lines.add(b[r]);
            }

            // columns
            for (int c = 0; c < m; c++) {
                char[] col = new char[m];
                for (int r = 0; r < m; r++) {
                    col[r] = b[r][c];
                }
                lines.add(col);
            }

            // main diagonals
            for (int startCol = 0; startCol < m; startCol++) {
                int len = Math.min(m, m - startCol);
                char[] diag = new char[len];
                for (int i = 0; i < len; i++) {
                    diag[i] = b[i][startCol + i];
                }
                lines.add(diag);
            }
            for (int startRow = 1; startRow < m; startRow++) {
                int len = Math.min(m - startRow, m);
                char[] diag = new char[len];
                for (int i = 0; i < len; i++) {
                    diag[i] = b[startRow + i][i];
                }
                lines.add(diag);
            }

            // anti-diagonals
            for (int startCol = 0; startCol < m; startCol++) {
                int len = Math.min(m, startCol + 1);
                char[] diag = new char[len];
                for (int i = 0; i < len; i++) {
                    diag[i] = b[i][startCol - i];
                }
                lines.add(diag);
            }
            for (int startRow = 1; startRow < m; startRow++) {
                int len = Math.min(m - startRow, m);
                char[] diag = new char[len];
                for (int i = 0; i < len; i++) {
                    diag[i] = b[startRow + i][m - 1 - i];
                }
                lines.add(diag);
            }

            return lines;
        }
    }
}

