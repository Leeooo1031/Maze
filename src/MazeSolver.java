import java.util.*;
public class MazeSolver {
    
    private static class RoomPosition {
        Position<Integer> mazePos;
        int row, col;
        
        public RoomPosition(Position<Integer> pos, int r, int c) {
            mazePos = pos;
            row = r;
            col = c;
        }
        

        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            RoomPosition that = (RoomPosition) obj;
            return row == that.row && col == that.col;
        }
        

        public int hashCode() {
            return Objects.hash(row, col);
        }
        

        public String toString() {
            return "(" + row + "," + col + ")";
        }
    }
    
    private MazePrims maze;
    private mySimpleBinaryTree<RoomPosition> mazeTree;
    private List<RoomPosition> allRooms;
    private Map<RoomPosition, Position<RoomPosition>> roomToTreeNode;
    
    public MazeSolver(MazePrims maze) {
        this.maze = maze;
        this.mazeTree = new mySimpleBinaryTree<>();
        this.allRooms = new ArrayList<>();
        this.roomToTreeNode = new HashMap<>();
        
        findAllRooms();
        
        buildMazeTree();
        
        solveMaze();
    }
    
    // find passable positions
    private void findAllRooms() {
        for (int i = 0; i < maze.getHeight(); i++) {
            for (int j = 0; j < maze.getWidth(); j++) {
                Position<Integer> pos = maze.getPositionAt(i, j);
                if (maze.isPassable(pos)) {
                    allRooms.add(new RoomPosition(pos, i, j));
                }
            }
        }
        System.out.println("Found " + allRooms.size() + " passable positions");
    }
    

    private void buildMazeTree() {
        if (allRooms.isEmpty()) return;
        
        // Find entrance room
        RoomPosition entrance = null;
        for (RoomPosition room : allRooms) {
            if (room.row == 0 && room.col == 0) {
                entrance = room;
                break;
            }
        }
        
        if (entrance == null) {
            System.out.println("No entrance found!");
            return;
        }
        

        Position<RoomPosition> root = mazeTree.addRoot(entrance);
        roomToTreeNode.put(entrance, root);
        

        Queue<RoomPosition> queue = new LinkedList<>();
        Set<RoomPosition> visited = new HashSet<>();
        Map<RoomPosition, RoomPosition> parentMap = new HashMap<>();
        
        queue.offer(entrance);
        visited.add(entrance);
        
        while (!queue.isEmpty()) {
            RoomPosition current = queue.poll();
            Position<RoomPosition> currentTreeNode = roomToTreeNode.get(current);
            
            if (currentTreeNode == null) {
                continue;
            }
            
            List<RoomPosition> neighbors = getAdjacentRooms(current);
            

            int childCount = 0;
            for (RoomPosition neighbor : neighbors) {
                if (!visited.contains(neighbor) && childCount < 2) {
                    visited.add(neighbor);
                    queue.offer(neighbor);
                    parentMap.put(neighbor, current);
                    
                    // Add as left or right child
                    Position<RoomPosition> childNode;
                    if (childCount == 0) {
                        childNode = mazeTree.addLeft(currentTreeNode, neighbor);
                    } else {
                        childNode = mazeTree.addRight(currentTreeNode, neighbor);
                    }
                    
                    roomToTreeNode.put(neighbor, childNode);
                    childCount++;
                } else if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.offer(neighbor);
                    parentMap.put(neighbor, current);
                }
            }
        }
        
        System.out.println("Built tree with " + mazeTree.size() + " nodes");
        System.out.println("Note: Some maze connections may be lost due to binary tree limitations");
    }
    

    private List<RoomPosition> getAdjacentRooms(RoomPosition current) {
        List<RoomPosition> adjacent = new ArrayList<>();
        
        int[][] directions = {{-1,0}, {1,0}, {0,-1}, {0,1}};
        
        for (int[] dir : directions) {
            int newRow = current.row + dir[0];
            int newCol = current.col + dir[1];
            
            Position<Integer> pos = maze.getPositionAt(newRow, newCol);
            if (pos != null && maze.isPassable(pos)) {
                adjacent.add(new RoomPosition(pos, newRow, newCol));
            }
        }
        
        return adjacent;
    }
    
    private void solveMaze() {
        System.out.println("\nSolving maze using DFS tree traversal");
        
        RoomPosition exit = null;
        for (RoomPosition room : allRooms) {
            Position<Integer> exitPos = maze.getExit();
            if (exitPos != null) {
                // Find coordinates of exit
                for (int i = 0; i < maze.getHeight(); i++) {
                    for (int j = 0; j < maze.getWidth(); j++) {
                        if (maze.getPositionAt(i, j).equals(exitPos)) {
                            if (room.row == i && room.col == j) {
                                exit = room;
                                break;
                            }
                        }
                    }
                    if (exit != null) break;
                }
            }
            if (exit != null) break;
        }
        
        if (exit == null) {
            System.out.println("Exit not found in passable rooms!");
            return;
        }
        
        System.out.println("Exit found at: " + exit);
        

        List<RoomPosition> path = new ArrayList<>();
        boolean found = findPathToExit(mazeTree.root(), exit, path);
        
        if (found) {
            System.out.println("Solution found!");
            printSolution(path);
        } else {
            System.out.println("No solution found");
        }
    }
    

    private boolean findPathToExit(Position<RoomPosition> node, RoomPosition target, List<RoomPosition> path) {
        if (node == null) return false;
        
        RoomPosition current = mazeTree.returnNodeValue(node);
        path.add(current);
        

        if (current.equals(target)) {
            return true;
        }
        

        if (findPathToExit(mazeTree.left(node), target, path)) {
            return true;
        }
        

        if (findPathToExit(mazeTree.right(node), target, path)) {
            return true;
        }
        

        path.remove(path.size() - 1);
        return false;
    }
    

    private void printSolution(List<RoomPosition> path) {
        System.out.println("\n--- SOLUTION PATH ---");
        for (int i = 0; i < path.size(); i++) {
            System.out.println("Step " + (i + 1) + ": " + path.get(i));
        }
        System.out.println("Total steps: " + path.size());
    }
    
}