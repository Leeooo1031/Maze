import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class MazeRegressionTest {
    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void checkIterator() {
        mySimpleBinaryTree<String> tree = new mySimpleBinaryTree<>();
        require(!tree.inOrderIterator().hasNext(), "Empty tree has no elements");
        Position<String> root = tree.addRoot("A");
        Position<String> left = tree.addLeft(root, "B");
        tree.addRight(root, "C");
        tree.addRight(left, "D");
        Iterator<String> iterator = tree.inOrderIterator();
        List<String> order = new ArrayList<>();
        iterator.forEachRemaining(order::add);
        require(order.equals(List.of("B", "D", "A", "C")), "Incorrect in-order traversal");
        try {
            iterator.next();
            throw new AssertionError("An exhausted iterator must throw");
        } catch (NoSuchElementException expected) {
            // Required by the Iterator contract.
        }
    }

    private static void checkPath(MazePrims maze) {
        List<MazeSolver.Coordinate> path = new MazeSolver(maze).getSolution();
        require(!path.isEmpty(), "No route through a generated maze");
        require(path.get(0).equals(new MazeSolver.Coordinate(0, 0)), "Wrong entrance");
        require(path.get(path.size() - 1).equals(
                new MazeSolver.Coordinate(maze.getHeight() - 1, maze.getWidth() - 1)), "Wrong exit");
        for (int i = 0; i < path.size(); i++) {
            MazeSolver.Coordinate cell = path.get(i);
            require(maze.isPassable(maze.getPositionAt(cell.row(), cell.col())), "Route crosses a wall");
            if (i > 0) {
                MazeSolver.Coordinate previous = path.get(i - 1);
                int distance = Math.abs(cell.row() - previous.row()) + Math.abs(cell.col() - previous.col());
                require(distance == 1, "Route jumps between cells");
            }
        }
    }

    public static void main(String[] args) {
        checkIterator();
        List<MazeSolver.Coordinate> path = new MazeSolver(Run4Fixture.maze()).getSolution();
        int[][] expected = {
            {0,0}, {0,1}, {0,2}, {0,3}, {0,4}, {1,4}, {2,4},
            {3,4}, {4,4}, {4,5}, {4,6}, {5,6}, {6,6}
        };
        require(path.size() == expected.length, "Run 4 has the wrong path length");
        for (int i = 0; i < expected.length; i++) {
            require(path.get(i).equals(new MazeSolver.Coordinate(expected[i][0], expected[i][1])),
                    "Incorrect coordinate at index " + i);
        }
        for (int[] size : new int[][] {{1,1}, {1,9}, {9,1}, {6,8}, {15,15}}) {
            checkPath(new MazePrims(size[0], size[1]));
        }
        System.out.println("All regression checks passed.");
    }
}
