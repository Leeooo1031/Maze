/** The complete 7-by-7 layout printed by the fourth run of the original solver. */
public class Run4Fixture {
    public static MazePrims maze() {
        String[] rows = {
            "·░·░·░·",
            "█■█■░■█",
            "·░·░·░·",
            "░■█■░■█",
            "·█·░·░·",
            "░■█■░■░",
            "·█·░·█·"
        };
        MazePrims maze = new MazePrims(7, 7);
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                int type = switch (rows[row].charAt(col)) {
                    case '·' -> MazePrims.ROOM;
                    case '░' -> MazePrims.WALL_OPEN;
                    case '█' -> MazePrims.WALL_CLOSED;
                    case '■' -> MazePrims.PILLAR;
                    default -> throw new IllegalArgumentException("Unknown maze symbol");
                };
                maze.getMaze().set(maze.getPositionAt(row, col), type);
            }
        }
        return maze;
    }

    public static void main(String[] args) {
        MazePrims maze = maze();
        maze.printMaze();
        new MazeSolver(maze);
    }
}
