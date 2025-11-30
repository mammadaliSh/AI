import com.mammadali.GameEngine;
import com.mammadali.Move;
import com.mammadali.State;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameEngineTest {

    @Test
    public void testWinnerRow() {
        State s = new State(3,3);
        s = s.applyMove(new Move(0,0)); // X
        s = s.applyMove(new Move(1,0)); // O
        s = s.applyMove(new Move(0,1)); // X
        s = s.applyMove(new Move(1,1)); // O
        s = s.applyMove(new Move(0,2)); // X wins

        assertEquals(Character.valueOf('X'), GameEngine.winner(s));
    }

    @Test
    public void testWinnerColumn() {
        State s = new State(3,3);
        s = s.applyMove(new Move(0,0)); // X
        s = s.applyMove(new Move(0,1)); // O
        s = s.applyMove(new Move(1,0)); // X
        s = s.applyMove(new Move(1,1)); // O
        s = s.applyMove(new Move(2,0)); // X wins

        assertEquals(Character.valueOf('X'), GameEngine.winner(s));
    }

    @Test
    public void testDrawUtility() {
        State s = new State(3,3);
        s = s.applyMove(new Move(0,0)); // X
        s = s.applyMove(new Move(0,1)); // O
        s = s.applyMove(new Move(0,2)); // X
        s = s.applyMove(new Move(1,1)); // O
        s = s.applyMove(new Move(1,0)); // X
        s = s.applyMove(new Move(1,2)); // O
        s = s.applyMove(new Move(2,1)); // X
        s = s.applyMove(new Move(2,0)); // O
        s = s.applyMove(new Move(2,2)); // X

        assertTrue(GameEngine.terminal(s));
        assertEquals(0, GameEngine.utility(s));
    }
}

