package server;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameBoardTest {

    @Test
    void emptyBoardHasNoWinnerAndIsNotFull() {
        GameBoard board = new GameBoard();

        assertEquals(' ', board.checkWinner());
        assertFalse(board.isFull());
        assertEquals("_|_|_|_|_|_|_|_|_", board.getBoardData());
    }

    @Test
    void validMoveIsAccepted() {
        GameBoard board = new GameBoard();

        assertTrue(board.makeMove(1, 1, 'X'));
        assertEquals("_|_|_|_|X|_|_|_|_", board.getBoardData());
    }

    @Test
    void occupiedCellIsRejected() {
        GameBoard board = new GameBoard();

        assertTrue(board.makeMove(0, 0, 'X'));
        assertFalse(board.makeMove(0, 0, 'O'));
    }

    @Test
    void outOfBoundsMovesAreRejected() {
        GameBoard board = new GameBoard();

        assertFalse(board.makeMove(-1, 0, 'X'));
        assertFalse(board.makeMove(0, 3, 'X'));
        assertFalse(board.makeMove(3, 0, 'X'));
    }

    @Test
    void rowWinIsDetected() {
        GameBoard board = new GameBoard();

        board.makeMove(0, 0, 'X');
        board.makeMove(0, 1, 'X');
        board.makeMove(0, 2, 'X');

        assertEquals('X', board.checkWinner());
    }

    @Test
    void columnWinIsDetected() {
        GameBoard board = new GameBoard();

        board.makeMove(0, 1, 'O');
        board.makeMove(1, 1, 'O');
        board.makeMove(2, 1, 'O');

        assertEquals('O', board.checkWinner());
    }

    @Test
    void mainDiagonalWinIsDetected() {
        GameBoard board = new GameBoard();

        board.makeMove(0, 0, 'X');
        board.makeMove(1, 1, 'X');
        board.makeMove(2, 2, 'X');

        assertEquals('X', board.checkWinner());
    }

    @Test
    void antiDiagonalWinIsDetected() {
        GameBoard board = new GameBoard();

        board.makeMove(0, 2, 'O');
        board.makeMove(1, 1, 'O');
        board.makeMove(2, 0, 'O');

        assertEquals('O', board.checkWinner());
    }

    @Test
    void fullBoardWithoutWinnerIsDraw() {
        GameBoard board = new GameBoard();

        board.makeMove(0, 0, 'X');
        board.makeMove(0, 1, 'O');
        board.makeMove(0, 2, 'X');
        board.makeMove(1, 1, 'O');
        board.makeMove(1, 0, 'X');
        board.makeMove(1, 2, 'O');
        board.makeMove(2, 1, 'X');
        board.makeMove(2, 0, 'O');
        board.makeMove(2, 2, 'X');

        assertTrue(board.isFull());
        assertEquals(' ', board.checkWinner());
    }
}