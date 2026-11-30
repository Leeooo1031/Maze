public interface BinaryTreeInterface<E> {
    
    Position<E> root();
    
    Position<E> parent(Position<E> p);
    
    Position<E> left(Position<E> p);
    
    Position<E> right(Position<E> p);
    
    boolean isRoot(Position<E> p);
    
    Position<E> sibling(Position<E> p);
    
    int size();
    
    boolean isEmpty();
    
    Position<E> addRoot(E element);
    
    Position<E> addLeft(Position<E> p, E element);
    
    Position<E> addRight(Position<E> p, E element);
    
    void set(Position<E> p, E element);
}