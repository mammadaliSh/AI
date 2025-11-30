 Generalized Tic-Tac-Toe (m×m, k-in-a-row) — Adversarial Search Agent

This project implements an intelligent agent capable of playing generalized Tic-Tac-Toe on an arbitrary board size (m×m) with a configurable win condition k-in-a-row.

The agent uses:
✔ Minimax search
✔ Minimax with Alpha–Beta pruning
✔ Depth-limited Alpha–Beta search + heuristic evaluator
✔ Deterministic move ordering

The AI plays perfectly on 3×3, and strategically and competitively on larger boards such as 4×4 and 5×5 under depth constraints.

 1. Objectives
Requirement	Status
Optimal on 3×3 (cannot lose to optimal play)	✔
Alpha–Beta produces identical moves as plain Minimax on 3×3	✔
Depth-limited search + heuristic for larger boards	✔
Deterministic move ordering	✔
Scalable & interactive play speed	✔
 2. System Architecture
Module	Responsibility
State	Immutable representation of the board and active player
Move	Encapsulation of a move (row, col)
GameEngine	Rules: legal moves, result transitions, winner detection, terminal & utility tests
Heuristics	Evaluation function for non-terminal states during depth-limited search
Search	Minimax, Alpha–Beta, depth-limited Alpha–Beta with move ordering
Main	Console interface for human-vs-AI gameplay

All modules are cleanly separated and documented for readability and testing.

 3. Game Engine Design
3.1 State Representation

A state contains:

char[][] board

board size m

win condition k

playerToMove (X always Max, O always Min)

State transitions are immutable: every move produces a new state → preventing unintended mutation.

3.2 Legal Actions
actions(state)


returns all available (row, col) positions where the cell is empty.

3.3 Transition Model
result(state, move)


returns a new state with the move applied.

3.4 Winner Detection

The engine efficiently checks:

all rows

all columns

main diagonals

anti-diagonals

Works for any m and k, not only 3×3.

3.5 Terminal Tests

A state is terminal if:

X wins

O wins

the board is full (draw)

3.6 Utility
Result	Utility
X wins	+1
O wins	–1
Draw	0
Non-terminal	null
 4. Search Algorithms
4.1 Minimax

Explores the full game tree

Uses utilities for leaf evaluation

Lexicographic move ordering ensures deterministic results

Used as the correctness oracle for 3×3

4.2 Minimax with Alpha–Beta Pruning

Prunes branches that cannot affect the final decision

Reduces node count dramatically compared to plain Minimax

Guaranteed to return the same move as Minimax on 3×3

4.3 Depth-Limited Alpha–Beta (m > 3)

For large boards, full Minimax is too expensive.
When depth reaches 0:

return heuristic.evaluate(state)


This enables strong practical performance on 4×4 and 5×5 boards.

 5. Heuristic Evaluation Function

Heuristic evaluates the position from X’s perspective:

Pattern in a k-length segment	Score
k in a row (terminal)	handled via utility
k − 1 stones, open	+1000
k − 2 stones, open	+100
any other open line	+10

Final score = (X_score − O_score)

This guarantees prioritization of:

immediate winning opportunities

urgent blocking

long-term strategic building

⚡ 6. Move Ordering Strategy

Before Alpha–Beta search, moves are ordered by:

1️ immediate winning moves
2 moves closer to the board center
3️ lexicographic tie-breaking for determinism

This dramatically increases pruning rate and makes the agent fast enough for interactive gameplay.

 7. Performance Summary
7.1 Alpha–Beta vs Plain Minimax on 3×3
Search Type	Nodes Explored
Minimax	≈ 250,000+
Alpha–Beta	≈ 4,000 – 7,000

→ ≈ 35–60× speed-up while producing identical moves.

7.2 Depth-Limited Settings for Larger Boards
Board Size	k	Depth Limit	Result
3×3	3	unlimited	perfect play
4×4	3	5	blocks threats, recognizes wins
5×5	4	4	strategically strong
 8. Testing & Validation

The solution was verified through:

winner detection tests (rows/cols/diagonals)

legal move generation

utility & terminal correctness

Minimax correctness on 3×3 positions

Alpha–Beta = Minimax on 3×3

depth-limited search blocking forced wins

deterministic move ordering — repeated states produce identical moves

All validation tests passed successfully.

 9. How to Run
Run from IntelliJ
Open Project → Mark src as Sources Root → Open Main.java → Run

Run from terminal
javac *.java
java Main


The console prompts:

board size m

win condition k

player side (X or O)

 10. Notes & Limitations

6×6 and larger boards are computationally expensive; deeper depths may require iterative deepening

Heuristic can be further enhanced with mobility scoring and pattern caching

️ Conclusion

This project demonstrates:

correct implementation of adversarial search

strong Alpha–Beta pruning

scalable heuristic strategy for generalized Tic-Tac-Toe

deterministic and optimal AI behavior on 3×3

The agent plays at a high level on larger boards while remaining computationally efficient and fully deterministic.