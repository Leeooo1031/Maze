# Maze Generator and Solver

**Project report · Leo Liu · Java**

A generated maze can have an open route to the exit even when a solver reports `No solution found`. In this project, the route was lost when the solver copied the grid into its binary tree. Changing how the tree stores siblings recovered the missing branches. The repaired solver found the exit on all 30 original test layouts.

## Generation and search

The generator starts at the upper-left room of a four-way linked grid. Randomized Prim’s algorithm opens a wall only when the opening adds a new room to the connected maze. In a 7 × 7 grid, 16 rooms and 15 opened walls give 31 passable positions. The other 18 positions are closed walls or pillars. Each generated maze has a unique simple route between its entrance and exit.

The original solver scanned the grid, built a tree from the entrance using a queue, then searched that tree recursively. Even when the exit coordinate appeared in the grid scan, the subsequent search could only reach positions that had made it into the tree.

## A reproducible failure

The following grid was printed by the original 7 × 7 demo on run 4. Rows and columns are zero-based. A dot is a room, light shading is an open wall, a solid block is a closed wall, and a small square is a pillar.

```text
· ░ · ░ · ░ ·
█ ■ █ ■ ░ ■ █
· ░ · ░ · ░ ·
░ ■ █ ■ ░ ■ █
· █ · ░ · ░ ·
░ ■ █ ■ ░ ■ ░
· █ · ░ · █ ·
```

The original solver printed these lines during that run.

```text
Found 31 passable positions
Built tree with 25 nodes
Note: Some maze connections may be lost due to binary tree limitations
```

```text
Exit found at: (6,6)
No solution found
```

At `(4,4)`, the search arrived from above. Three onward cells were open. The old loop checked down, left and right in that order after considering the already visited cell above. It stored the first two available neighbors as children. It also marked the third neighbor, `(4,5)`, as visited and queued it, but never gave it a tree node. When it came off the queue, the solver skipped it. The only route to the exit went through that cell.

## The repair

**Keep every branch.** The updated builder encodes a cell’s first child in its left link and chains further children through right-sibling links. At `(4,4)`, the first child is `(5,4)`, whose next sibling is `(4,3)`, whose next sibling is `(4,5)`. All three records now retain `(4,4)` as their actual predecessor in the maze. Every newly discovered position receives a tree node before it enters the queue.

**Separate traversal order from walking order.** The original recursive search checked a node before its left and right children. The repair adds an explicit in-order iterator to the binary tree. It visits the left subtree, then the node, then the right subtree, using a stack. When the iterator reaches the exit, the solver follows physical predecessors back to the entrance. Following a sibling pointer as a physical step would create jumps such as `(5,4) → (4,3)`.

On the **same layout**, the repaired program printed these selected lines.

```text
Found 31 passable positions
Built tree with 31 nodes
```

```text
Exit found at: (6,6)
Solution found!
```

The complete path, in printed order, was

```text
(0,0) (0,1) (0,2) (0,3) (0,4) (1,4) (2,4)
(3,4) (4,4) (4,5) (4,6) (5,6) (6,6)
```

The program reported `Total steps: 13`. That counts the entrance and exit, so the route takes 12 one-cell moves.

## Verification

The comparison used 30 captured layouts from the original demo. Each printed grid was replayed through the repaired solver, keeping every wall in the same place. A separate breadth-first search on the four-direction grid established the reference route for each layout.

| Result on the same 30 grids | Original | Repaired |
| --- | ---: | ---: |
| Exit reachable in the reference grid search | 30 | 30 |
| Solver printed a path matching the reference route | 27 | 30 |
| Solver printed `No solution found` | 3 | 0 |
| Search tree contained all 31 passable positions | 24 | 30 |

Three original runs still reached the exit despite losing other branches. Counting tree nodes caught those omissions even when the printed solution was correct. These figures describe the captured batch; future random layouts will differ.

## Reproduce the comparison on run 4

From the repository root, use JDK 17 or later.

```sh
mkdir -p build
javac -encoding UTF-8 -d build src/*.java tests/*.java
java -cp build Run4Fixture
java -cp build MazeRegressionTest
```

To run the *original* solver on the **same fixture**, the following commands compile a temporary copy of the first commit’s sources alongside the current fixture. They leave the working tree on its current branch.

```sh
original_dir=$(mktemp -d)
original_commit=$(git rev-list --max-parents=0 HEAD)
git archive "$original_commit" src | tar -x -C "$original_dir"
mkdir -p "$original_dir/build"
javac -encoding UTF-8 -d "$original_dir/build" "$original_dir"/src/*.java tests/Run4Fixture.java
java -cp "$original_dir/build" Run4Fixture
```

[Program guide](../README.md) · [Solver](../src/MazeSolver.java) · [In-order iterator](../src/mySimpleBinaryTree.java) · [Regression fixture](../tests/Run4Fixture.java)
