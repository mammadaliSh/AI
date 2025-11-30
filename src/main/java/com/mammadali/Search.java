package com.mammadali;

import java.util.Comparator;
import java.util.List;

/**
 * Minimax + Alpha-Beta search (with depth-limited version).
 */
public class Search {

    /* ========== Helper: lexicographic ordering ========== */

    private static void sortLex(List<Move> moves) {
        moves.sort(Comparator
                .comparingInt((Move mv) -> mv.row)
                .thenComparingInt(mv -> mv.col));
    }

    private static List<Move> lexMoves(State s) {
        List<Move> moves = GameEngine.actions(s);
        sortLex(moves);
        return moves;
    }

    /* ========== Plain Minimax (oracle for 3x3) ========== */

    public static Move minimax(State s) {
        if (GameEngine.terminal(s)) {
            throw new IllegalArgumentException("minimax called on terminal state");
        }
        char player = GameEngine.player(s);
        List<Move> moves = lexMoves(s); // deterministic

        int bestValue = (player == 'X') ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        Move bestMove = moves.get(0);

        for (Move mv : moves) {
            State ns = GameEngine.result(s, mv);
            int v = minimaxValue(ns);
            if (player == 'X') {
                if (v > bestValue) {
                    bestValue = v;
                    bestMove = mv;
                }
            } else {
                if (v < bestValue) {
                    bestValue = v;
                    bestMove = mv;
                }
            }
        }
        return bestMove;
    }

    private static int minimaxValue(State s) {
        Integer u = GameEngine.utility(s);
        if (u != null) {
            return u;
        }

        char player = GameEngine.player(s);
        List<Move> moves = lexMoves(s);

        if (player == 'X') {
            int value = Integer.MIN_VALUE;
            for (Move mv : moves) {
                value = Math.max(value, minimaxValue(GameEngine.result(s, mv)));
            }
            return value;
        } else {
            int value = Integer.MAX_VALUE;
            for (Move mv : moves) {
                value = Math.min(value, minimaxValue(GameEngine.result(s, mv)));
            }
            return value;
        }
    }

    /* ========== Alpha-Beta (full search, no depth limit) ========== */

    public static Move minimaxAB(State s) {
        if (GameEngine.terminal(s)) {
            throw new IllegalArgumentException("minimaxAB called on terminal state");
        }

        boolean exact3x3 = (s.getM() == 3 && s.getK() == 3);
        char player = GameEngine.player(s);

        List<Move> moves = exact3x3 ? lexMoves(s) : orderedMovesForAB(s);

        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;
        int bestValue = (player == 'X') ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        Move bestMove = moves.get(0);

        for (Move mv : moves) {
            State ns = GameEngine.result(s, mv);
            int v = abValue(ns, alpha, beta, exact3x3);
            if (player == 'X') {
                if (v > bestValue) {
                    bestValue = v;
                    bestMove = mv;
                }
                alpha = Math.max(alpha, bestValue);
            } else {
                if (v < bestValue) {
                    bestValue = v;
                    bestMove = mv;
                }
                beta = Math.min(beta, bestValue);
            }
            if (beta <= alpha) break; // prune
        }
        return bestMove;
    }

    private static int abValue(State s, int alpha, int beta, boolean exact3x3) {
        Integer u = GameEngine.utility(s);
        if (u != null) {
            return u;
        }

        char player = GameEngine.player(s);
        List<Move> moves = exact3x3 ? lexMoves(s) : orderedMovesForAB(s);

        if (player == 'X') {
            int value = Integer.MIN_VALUE;
            for (Move mv : moves) {
                value = Math.max(value, abValue(GameEngine.result(s, mv), alpha, beta, exact3x3));
                alpha = Math.max(alpha, value);
                if (beta <= alpha) break;
            }
            return value;
        } else {
            int value = Integer.MAX_VALUE;
            for (Move mv : moves) {
                value = Math.min(value, abValue(GameEngine.result(s, mv), alpha, beta, exact3x3));
                beta = Math.min(beta, value);
                if (beta <= alpha) break;
            }
            return value;
        }
    }

    /* ========== Depth-limited Alpha-Beta ========== */

    public static Move search(State s, int depthLimit, Heuristics.EvaluationFunction evalFn) {
        if (GameEngine.terminal(s)) {
            throw new IllegalArgumentException("search called on terminal state");
        }

        char player = GameEngine.player(s);
        List<Move> moves = orderedMovesForAB(s);

        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;
        int bestValue = (player == 'X') ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        Move bestMove = moves.get(0);

        for (Move mv : moves) {
            State ns = GameEngine.result(s, mv);
            int v = abDLValue(ns, depthLimit - 1, alpha, beta, evalFn);
            if (player == 'X') {
                if (v > bestValue) {
                    bestValue = v;
                    bestMove = mv;
                }
                alpha = Math.max(alpha, bestValue);
            } else {
                if (v < bestValue) {
                    bestValue = v;
                    bestMove = mv;
                }
                beta = Math.min(beta, bestValue);
            }
            if (beta <= alpha) break;
        }
        return bestMove;
    }

    private static int abDLValue(State s, int depth, int alpha, int beta,
                                 Heuristics.EvaluationFunction evalFn) {
        if (depth == 0 || GameEngine.terminal(s)) {
            return evalFn.evaluate(s);
        }

        char player = GameEngine.player(s);
        List<Move> moves = orderedMovesForAB(s);
        if (moves.isEmpty()) {
            return evalFn.evaluate(s);
        }

        if (player == 'X') {
            int value = Integer.MIN_VALUE;
            for (Move mv : moves) {
                value = Math.max(value,
                        abDLValue(GameEngine.result(s, mv), depth - 1, alpha, beta, evalFn));
                alpha = Math.max(alpha, value);
                if (beta <= alpha) break;
            }
            return value;
        } else {
            int value = Integer.MAX_VALUE;
            for (Move mv : moves) {
                value = Math.min(value,
                        abDLValue(GameEngine.result(s, mv), depth - 1, alpha, beta, evalFn));
                beta = Math.min(beta, value);
                if (beta <= alpha) break;
            }
            return value;
        }
    }

    /* ========== Move ordering for Alpha-Beta ========== */

    /**
     * Move ordering:
     *  - prefer immediate winning moves
     *  - then moves closer to center
     *  - break ties lexicographically (deterministic)
     */
    private static List<Move> orderedMovesForAB(State s) {
        List<Move> moves = GameEngine.actions(s);
        final double center = (s.getM() - 1) / 2.0;
        final char current = GameEngine.player(s);

        moves.sort((a, b) -> {
            int pa = movePriority(s, a, current, center);
            int pb = movePriority(s, b, current, center);
            if (pa != pb) {
                return Integer.compare(pb, pa); // higher first
            }
            // tie-breaker: lexicographic
            if (a.row != b.row) return Integer.compare(a.row, b.row);
            return Integer.compare(a.col, b.col);
        });

        return moves;
    }

    private static int movePriority(State s, Move mv, char current, double center) {
        State ns = GameEngine.result(s, mv);
        Character w = GameEngine.winner(ns);
        if (w != null && w == current) {
            return 10_000; // winning moves first
        }
        double dr = mv.row - center;
        double dc = mv.col - center;
        double dist2 = dr * dr + dc * dc;
        // closer to center => bigger score
        return (int) (1_000 - dist2 * 10);
    }
}

