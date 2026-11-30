public class MeshgridTest {
    public static void main(String[] args) {

        LinkedMeshgrid<Integer> grid = new LinkedMeshgrid<>(3, 4);
        

        Position<Integer> current = grid.first();
        int value = 0;
        

        for (int j = 0; j < 4; j++) {
            grid.set(current, value++);
            current = grid.rightPos(current);
        }
        

        current = grid.first();
        current = grid.belowPos(current);
        
        for (int j = 0; j < 4; j++) {
            grid.set(current, value++);
            current = grid.rightPos(current);
        }
        

        current = grid.first();
        current = grid.belowPos(current);
        current = grid.belowPos(current);
        
        for (int j = 0; j < 4; j++) {
            grid.set(current, value++);
            current = grid.rightPos(current);
        }
        
        Position<Integer> topLeft = grid.first();
        System.out.println("Top-left value: " + topLeft.getElement()); 
        
        Position<Integer> right = grid.rightPos(topLeft);
        System.out.println("Right of top-left: " + right.getElement()); 
        
        Position<Integer> below = grid.belowPos(topLeft);
        System.out.println("Below top-left: " + below.getElement()); 
        
        Position<Integer> above = grid.abovePos(topLeft);
        System.out.println("Above top-left: " + above); 
        
        Position<Integer> left = grid.leftPos(topLeft);
        System.out.println("Left of top-left: " + left); 
        

        System.out.println("\nGrid contents:");
        current = grid.first();
        for (int i = 0; i < 3; i++) {
            Position<Integer> rowStart = current;
            for (int j = 0; j < 4; j++) {
                System.out.print(current.getElement() + " ");
                current = grid.rightPos(current);
            }
            System.out.println();
            current = grid.belowPos(rowStart);
        }
    }
}