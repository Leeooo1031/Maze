import java.util.*;

public class MazePrims {
    public static final int PILLAR = 0;
    public static final int WALL_CLOSED = 1;
    public static final int WALL_OPEN = 2;
    public static final int ROOM = 3;

    private LinkedMeshgrid<Integer> maze;
    private Set<Position<Integer>> visitedRooms;
    private List<Position<Integer>> wallList;
    private Random random;
    private int height;
    private int width;

    public MazePrims(int h, int w){
        if (h % 2 == 0){
            h++;
        }
        if (w % 2 == 0){
            w++;
        }
        this.height = h;
        this.width = w;

        this.maze = new LinkedMeshgrid<>(height, width);
        this.visitedRooms = new HashSet<>();
        this.wallList = new ArrayList<>();
        this.random = new Random();

        initialize();

        generatemazeWithPrims();
    }

    private void initialize(){
        for (int i = 0; i < height; i++){
            for (int j = 0; j < width; j++){
                Position<Integer> pos = getPositionAt(i,j);

                if (i % 2 == 0 && j % 2 == 0){
                    maze.set(pos, ROOM);
                }
                else if (i % 2 == 1 && j % 2 == 1){
                    maze.set(pos, PILLAR);
                }
                else {
                    maze.set(pos, WALL_CLOSED);
                }

            }
        }
    }

    public Position<Integer> getPositionAt(int row, int col){
        if (row < 0 || row >= height || col < 0 || col >= width){
            return null;
        }

        Position<Integer> pos = maze.first();

        for (int i = 0; i < row; i++){
            pos = maze.belowPos(pos);
        }

        for (int i = 0; i < col; i++){
            pos = maze.rightPos(pos);
        }

        return pos;
    }

    // add walls adjacent to a room

    private void addAdjacentWallsToList(Position<Integer> room){
        List<Position<Integer>> neighbors = Arrays.asList(
            maze.abovePos(room),
            maze.belowPos(room),
            maze.leftPos(room),
            maze.rightPos(room)
        );

        for (Position<Integer> neighbor : neighbors){
            if (neighbor != null) {
                Integer element = neighbor.getElement();

                if ((element == WALL_CLOSED || element == WALL_OPEN) && !wallList.contains(neighbor)){
                    wallList.add(neighbor);

                }
            }
        }


    }

    private List<Position<Integer>> getAdjacentRooms(Position<Integer> wall){
        List<Position<Integer>> rooms = new ArrayList<>();

        List<Position<Integer>> neighbors = Arrays.asList(
            maze.abovePos(wall),
            maze.belowPos(wall),
            maze.leftPos(wall),
            maze.rightPos(wall)
        );

        for (Position<Integer> neighbor : neighbors){
            if (neighbor != null && neighbor.getElement() == ROOM){
                rooms.add(neighbor);
            }
        }
        return rooms;
    }


    // main part of Prim's algorithm

    private void generatemazeWithPrims(){
        Position<Integer> startRoom = getPositionAt(0, 0);
        visitedRooms.add(startRoom);

        addAdjacentWallsToList(startRoom);

        int count = 0;
        while(!wallList.isEmpty()){
            count++;

            int randomIndex = random.nextInt(wallList.size());
            Position<Integer> selectedWall = wallList.get(randomIndex);

            List<Position<Integer>> adjacentRooms = getAdjacentRooms(selectedWall);

            List<Position<Integer>> unvisitedRooms = new ArrayList<>();
            int visitedNumber = 0;

            for (Position<Integer> room : adjacentRooms){
                if (visitedRooms.contains(room)){
                    visitedNumber++;
                }
                else {
                    unvisitedRooms.add(room);
                }
            }

            if (adjacentRooms.size() == 2 && unvisitedRooms.size() == 1){
                Position<Integer> newRoom = unvisitedRooms.get(0);

                maze.set(selectedWall, WALL_OPEN);
                
                visitedRooms.add(newRoom);

                addAdjacentWallsToList(newRoom);
            }

            wallList.removeAll(Collections.singletonList(selectedWall));

        }


        
    }

    // use to debug
    public void printMaze() {
        System.out.println("\nMaze structure:");
        System.out.println("■ = Pillar, █ = Closed Wall, ░ = Open Wall, · = Room");
        
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                Position<Integer> pos = getPositionAt(i, j);
                int element = pos.getElement();
                
                switch (element) {
                    case PILLAR:
                        System.out.print("■ ");
                        break;
                    case WALL_CLOSED:
                        System.out.print("█ ");
                        break;
                    case WALL_OPEN:
                        System.out.print("░ ");
                        break;
                    case ROOM:
                        System.out.print("· ");
                        break;
                    default:
                        System.out.print("? ");
                }
            }
            System.out.println();
        }
    }

    // add for Part III

    public LinkedMeshgrid<Integer> getMaze(){
        return maze;
    }

    public Position<Integer> getEntrance(){
        return getPositionAt(0, 0);
    }

    public boolean isPassable(Position<Integer> pos){
        if (pos == null){
            return false;

        }
        int element = pos.getElement();
        return element == ROOM || element == WALL_OPEN;
    }

    public int getHeight(){
        return height;
    }

    public int getWidth(){
        return width;
    }

    public Position<Integer> getExit(){
        int row = (height % 2 == 0) ? height - 2 : height - 1;
        int col = (width % 2 == 0)? width - 2: width - 1;
        return getPositionAt(row, col);
    }

}
