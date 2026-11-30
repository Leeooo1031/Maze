import java.util.Iterator;


public class IteratorTest {
    public static void main(String[] args) {
        LinkedMeshgrid<String> g1 = new LinkedMeshgrid<>(3, 4);

        System.out.println("-------filling the grid--------");
        Position<String> current = g1.first();
        for (int i = 0; i < 3; i++){
            Position<String> rowS = current;

            for (int j = 0; j< 4; j++){
                String value = "R" + i + "C" + j;
                g1.set(current, value);
                System.out.print(value + " ");
                current = g1.rightPos(current);

            }
            System.out.println();
            if (i < 2){
                current = rowS;
                current = g1.belowPos(current);
            }
        }

        System.out.println("\n===Testing Position Iterator ===");

        Iterator<Position<String>> posIter = g1.positionIterator();
        int count = 0;
        while (posIter.hasNext()){
            Position<String> pos = posIter.next();
            System.out.println("Position " + count + ": " + pos.getElement());
            count++;
        }

        System.out.println("New Test!");

        LinkedMeshgrid<Integer> g2 = new LinkedMeshgrid<>(2, 2);

        System.out.println("Filling the grid!");

        Position<Integer> current2 = g2.first();

        int fillValue = 0;

        for (int row = 0; row < 2; row++){
            Position<Integer> rowStart = current2;

            for (int col = 0; col < 2; col++){
                g2.set(current2, fillValue);
                System.out.print(fillValue + " ");
                fillValue++;
                current2 = g2.rightPos(current2);

            }
            System.out.println();

            current2 = rowStart;
            current2 = g2.belowPos(current2);
            
        }

        System.out.println("Testing the element iterator");

        Iterator<Integer> eleItor = g2.elementIterator();
        int count2 = 0;

        while(eleItor.hasNext()){
            int element = eleItor.next();
            System.out.println("Position: " + count2 + ": " +  element);
            count2++;

        }

        for (Integer item : g2){
            System.out.println(item);
        }

    }
}
