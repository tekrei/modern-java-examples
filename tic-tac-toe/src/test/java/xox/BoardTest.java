package xox;

import org.junit.jupiter.api.Test;
import xox.game.Board;
import xox.game.Move;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardTest {
    @Test
    void acceptsMoveAndDetectsWinner() {
        Board board = new Board();
        assertTrue(board.doMove(new Move(0, 0, Board.HUMAN)));
        assertTrue(board.doMove(new Move(1, 0, Board.HUMAN)));
        assertTrue(board.doMove(new Move(2, 0, Board.HUMAN)));

        assertTrue(board.isWinner(Board.HUMAN));
        assertFalse(board.isWinner(Board.COMPUTER));
    }
}
