package com.mammadali;

public class Move {
    public final int row;
    public final int col;

    public Move(int row, int col) {
        this.row = row;
        this.col = col;
    }

    @Override
    public String toString() {
        return "(" + row + ", " + col + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Move)) return false;
        Move other = (Move) o;
        return this.row == other.row && this.col == other.col;
    }

    @Override
    public int hashCode() {
        int h = 17;
        h = 31 * h + row;
        h = 31 * h + col;
        return h;
    }
}

