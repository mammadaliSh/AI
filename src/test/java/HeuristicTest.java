import com.mammadali.Heuristics;
import com.mammadali.Move;
import com.mammadali.State;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HeuristicTest {

    @Test
    public void testHeuristicRecognizesWinningAdvantage() {
        Heuristics.EvaluationFunction h = new Heuristics.DefaultHeuristic();
        State s = new State(3,3);

        s = s.applyMove(new Move(0,0)); // X
        s = s.applyMove(new Move(1,1)); // O
        s = s.applyMove(new Move(0,1)); // X

        int score = h.evaluate(s);
        assertTrue(score > 0, "Heuristic must favor X's stronger board position");
    }

    @Test
    public void testHeuristicSignIsCorrect() {
        Heuristics.EvaluationFunction h = new Heuristics.DefaultHeuristic();

        State s = new State(3,3);
        s = s.applyMove(new Move(0,0)); // X
        s = s.applyMove(new Move(1,1)); // O
        s = s.applyMove(new Move(0,1)); // X gives X an advantage

        int score = h.evaluate(s);

        assertTrue(score > 0, "Heuristic must assign a positive score when X is ahead");
    }

}
