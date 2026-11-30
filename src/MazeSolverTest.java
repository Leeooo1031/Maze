public class MazeSolverTest {
    public static void main(String[] args) {
        MazePrims maze = new MazePrims(7, 7);
        maze.printMaze();

        MazeSolver solver = new MazeSolver(maze);


    }
}
