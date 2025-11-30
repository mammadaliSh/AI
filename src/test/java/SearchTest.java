import com.mammadali.Move;
import com.mammadali.Search;
import com.mammadali.State;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SearchTest {

    @Test
    public void testMinimaxEqualsAlphaBetaOnEmpty3x3() {
        State s = new State(3,3);
        Move m1 = Search.minimax(s);
        Move m2 = Search.minimaxAB(s);
        assertEquals(m1, m2, "Minimax and Alpha-Beta must choose the same move on 3x3");
    }

    @Test
    public void testAlphaBetaBlocksOpponentWin() {
        State s = new State(3,3);
        // X threatens to win
        s = s.applyMove(new Move(0,0)); // X
        s = s.applyMove(new Move(1,1)); // O
        s = s.applyMove(new Move(0,1)); // X
        // O now must block (0,2)

        Move best = Search.minimaxAB(s);
        assertEquals(new Move(0,2), best, "Alpha-Beta must block an immediate loss");
    }
}

