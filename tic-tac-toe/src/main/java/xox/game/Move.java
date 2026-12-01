package xox.game;

/**
 * Simple data structure to store move information
 */
public record Move(int row, int column, byte player) {
    byte getPlayer() {
        return player;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

}
