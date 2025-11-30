package com.mammadali;

import java.util.Arrays;

/**
 * Game State: board + size + k + whose turn.
 * X is Max, O is Min.
 */
public class State {
    private final int m;
    private final int k;
    private final char[][] board;
    private final char playerToMove;

    // Empty m x m board, X starts.
    public State(int m, int k) {
        if (k < 1 || k > m) {
            throw new IllegalArgumentException("k must be between 1 and m");
        }
        this.m = m;
        this.k = k;
        this.board = new char[m][m];
        for (int i = 0; i < m; i++) {
            Arrays.fill(this.board[i], '.');
        }
        this.playerToMove = 'X';
    }

    // Full constructor (used internally when applying moves).
    public State(int m, int k, char[][] board, char playerToMove) {
        this.m = m;
        this.k = k;
        this.board = board;
        this.playerToMove = playerToMove;
    }

    public int getM() {
        return m;
    }

    public int getK() {
        return k;
    }

    public char[][] getBoard() {
        return board;
    }

    public char getPlayerToMove() {
        return playerToMove;
    }

    /**
     * Returns a new State with the given move applied.
     */
    public State applyMove(Move move) {
        int r = move.row;
        int c = move.col;
        if (r < 0 || r >= m || c < 0 || c >= m) {
            throw new IllegalArgumentException("Move out of bounds: " + move);
        }
        if (board[r][c] != '.') {
            throw new IllegalArgumentException("Cell is not empty: " + move);
        }

        char[][] nextBoard = new char[m][m];
        for (int i = 0; i < m; i++) {
            nextBoard[i] = Arrays.copyOf(board[i], m);
        }
        nextBoard[r][c] = playerToMove;

        char nextPlayer = (playerToMove == 'X') ? 'O' : 'X';
        return new State(m, k, nextBoard, nextPlayer);
    }
}

