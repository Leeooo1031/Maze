import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class MazeSolver {
    public record Coordinate(int row, int col) {
        @Override
        public String toString() {
            return "(" + row + "," + col + ")";
        }
    }

    private record Visit(Position<Integer> cell, Coordinate at, Visit from) {}

    private final List<Coordinate> solution;

    public MazeSolver(MazePrims maze) {
        mySimpleBinaryTree<Visit> tree = buildTree(maze);
        System.out.println("Built tree with " + tree.size() + " nodes");
        System.out.println("\nSolving maze using DFS tree traversal (in-order)");
        solution = findPath(tree, maze.getExit());
        printSolution();
    }

    public List<Coordinate> getSolution() {
        return solution;
    }

    private static mySimpleBinaryTree<Visit> buildTree(MazePrims maze) {
        LinkedMeshgrid<Integer> grid = maze.getMaze();
        mySimpleBinaryTree<Visit> tree = new mySimpleBinaryTree<>();
        Set<Position<Integer>> seen = new HashSet<>();
        Deque<Position<Visit>> queue = new ArrayDeque<>();
        Visit entrance = new Visit(maze.getEntrance(), new Coordinate(0, 0), null);
        queue.add(tree.addRoot(entrance));
        seen.add(entrance.cell());

        int passable = 0;
        Iterator<Position<Integer>> positions = grid.positionIterator();
        while (positions.hasNext()) {
            if (maze.isPassable(positions.next())) {
                passable++;
            }
        }
        System.out.println("Found " + passable + " passable positions");

        while (!queue.isEmpty()) {
            Position<Visit> node = queue.remove();
            Visit current = node.getElement();
            Position<Integer> cell = current.cell();
            int row = current.at().row();
            int col = current.at().col();
            Visit[] neighbors = {
                new Visit(grid.abovePos(cell), new Coordinate(row - 1, col), current),
                new Visit(grid.belowPos(cell), new Coordinate(row + 1, col), current),
                new Visit(grid.leftPos(cell), new Coordinate(row, col - 1), current),
                new Visit(grid.rightPos(cell), new Coordinate(row, col + 1), current)
            };

            // The left link reaches the first child. Its right links reach all siblings.
            Position<Visit> lastChild = null;
            for (Visit neighbor : neighbors) {
                if (maze.isPassable(neighbor.cell()) && seen.add(neighbor.cell())) {
                    lastChild = lastChild == null
                        ? tree.addLeft(node, neighbor)
                        : tree.addRight(lastChild, neighbor);
                    queue.add(lastChild);
                }
            }
        }
        return tree;
    }

    private static List<Coordinate> findPath(mySimpleBinaryTree<Visit> tree, Position<Integer> exit) {
        Iterator<Visit> visits = tree.inOrderIterator();
        while (visits.hasNext()) {
            Visit current = visits.next();
            if (current.cell() == exit) {
                List<Coordinate> path = new ArrayList<>();
                // A sibling link in the encoding is not a move in the maze.
                for (Visit step = current; step != null; step = step.from()) {
                    path.add(step.at());
                }
                Collections.reverse(path);
                return List.copyOf(path);
            }
        }
        return List.of();
    }

    private void printSolution() {
        if (solution.isEmpty()) {
            System.out.println("No solution found");
            return;
        }
        System.out.println("Exit found at: " + solution.get(solution.size() - 1));
        System.out.println("Solution found!\n\n--- SOLUTION PATH ---");
        for (int i = 0; i < solution.size(); i++) {
            System.out.println("Step " + (i + 1) + ": " + solution.get(i));
        }
        System.out.println("Total steps: " + solution.size());
    }
}
