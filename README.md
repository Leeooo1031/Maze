# Maze

Maze is a Java console program that generates a random maze and prints a route from its top-left entrance to its bottom-right exit. It uses a four-way linked grid, randomized Prim’s algorithm, and a binary tree that keeps every branch of the maze. The project grew out of a Summer 2025 data structures assignment.

## Run the program

Use JDK 17 or later. From the repository root, compile once and run the demo.

```sh
mkdir -p build
javac -encoding UTF-8 -d build src/*.java
java -cp build MazeSolverTest
```

`MazeSolverTest` generates a fresh 7 × 7 layout on every launch. For a 15 × 15 layout without the solution, run `java -cp build MazePrimsTest1`. To use a different size from Java, instantiate `new MazePrims(height, width)` with positive dimensions. The generator rounds each even dimension up to the next odd number.

## Read the output

The program prints the maze, the number of passable positions, the size of its search tree, and the solution as zero-based `(row,column)` coordinates. Rows increase downward and columns increase to the right.

| Symbol | Meaning | Can the solver enter it? |
| --- | --- | --- |
| `·` | Room | Yes |
| `░` | Open wall between two rooms | Yes |
| `█` | Closed wall | No |
| `■` | Pillar | No |

For example, the fixed demo in the regression test prints `Found 31 passable positions` and `Built tree with 31 nodes`. Its path begins at `(0,0)`, ends at `(6,6)`, and contains 13 coordinates. The console says `Total steps: 13` because it counts the starting position. Moving between those coordinates takes 12 moves.

## How it works

1. **Build the grid.** Each cell in `LinkedMeshgrid<E>` links to its neighbors above, below, left and right. Boundary links are null. Its iterators walk the grid row by row and return either positions or their values.
2. **Carve the passages.** `MazePrims` starts in the top-left room. It picks a candidate wall at random and opens it when exactly one of the two adjacent rooms is new. Each opening connects one new room, so the finished maze has one simple route between any two rooms.
3. **Represent every branch.** `MazeSolver` uses a queue to discover reachable cells, including open walls. In the binary tree, a left link points to the first child and successive right links connect its siblings. A junction can therefore have three onward routes even though each binary node has just two links.
4. **Find and print the route.** An in-order iterator visits the binary tree until it reaches the exit. Each cell stores the grid neighbor it was discovered from. Following those predecessors back to the entrance and reversing them gives a sequence of legal moves. Java callers can retrieve the same sequence with `getSolution()`.

## Reproduce the original failure and the fix

```sh
javac -encoding UTF-8 -cp build -d build tests/*.java
java -cp build Run4Fixture
java -cp build MazeRegressionTest
```

`Run4Fixture` recreates the exact maze on which the original solver dropped the exit branch. `MazeRegressionTest` checks all 13 coordinates on that layout, tests in-order traversal, and checks routes on one-cell, one-row, one-column, rectangular, and larger grids. It ends with `All regression checks passed.`

The [project report](docs/REPORT.md) compares actual console output before and after the repair and explains why the original tree lost a branch. A [PDF version](docs/Maze_Project_Report.pdf) is also available.

## Source and license

The [original Java submission](https://github.com/Leeooo1031/CS9102-Summer25/tree/fe6a365de6aab25974cc9666bf23dc866541f5ba/assignment3_handin) is preserved in the first commit. See [LICENSE](LICENSE) for the Apache License 2.0.
