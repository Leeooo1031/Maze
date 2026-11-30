

/* Data Structures, Assignment 3 
   CSCI-UA 9102 */

import java.util.Iterator;
import java.util.NoSuchElementException;

public class LinkedMeshgrid<E> implements Iterable<E>{

	/* A simple linked meshgrid class */


	/* the private node class */


	/* maintain an array with all the element*/

	int height = 0;
	int width = 0;

	private static class Node<E> implements Position<E>{

		private E element;
		private Node<E> above;
		private Node<E> below;
		private Node<E> left;
		private Node<E> right;

		/* main constructor*/
		public Node(E e, Node<E> a, Node<E> b, Node<E> l, Node<E> r){

			element = e;
			above = a;
			below = b;
			left = l;
			right = r;



		}


		/* accessors and mutators */

		public E getElement(){

			return element;

		} 

		public Node<E> getLeft(){return left;}
		public Node<E> getRight(){return right;}
		public Node<E> getAbove(){return above;}
		public Node<E> getBelow(){return below;}

		public void setElement(E e){element = e;}

		public void setAbove(Node<E> a){above =a;} 
		public void setBelow(Node<E> b){below =b;} 
		public void setLeft(Node<E> l){left =l;} 
		public void setRight(Node<E> r){right =r;} 



	}

	// private Node<E> header;
	// private Node<E> trailer;
	private Node<E> topLeft; // keep track of the top-left node


	/* Question 1: Main constructor for the LinkedMeshgrid class */
	public LinkedMeshgrid(int h, int w){

		height = h;
		width = w;

		if (h <= 0 || w <= 0){
			topLeft = null;
			return;
		}

		// use a 2D array to store nodes

		Node<E> [] [] nodes = new Node[h][w];

		for(int i = 0; i < h; i++){
			for (int j = 0; j < w; j++){
				nodes[i][j] = new Node(null,null, null, null, null);
			}
		}

		for (int i = 0; i < h; i++){
			for (int j = 0; j < w; j++){
				Node<E> current = nodes[i][j];

				if (i > 0){
					current.setAbove(nodes[i - 1][j]);
				}

				if (i < h - 1){
					current.setBelow(nodes[i + 1][j]);
				}

				if (j > 0){
					current.setLeft(nodes[i][j - 1]);
				}

				if (j < w - 1){
					current.setRight(nodes[i][j + 1]);
				}
			}


		}
		topLeft = nodes[0][0];

		/*To be done. Should initialize the Grid with height*width nodes */


	}


	public int grid_height(){return height;}
	public int grid_width(){return width;}

	/* validate the position and returns it as a node */
	
	private Node<E> validate(Position<E> p ) throws IllegalArgumentException{

		if(!(p instanceof Node)) throw new IllegalArgumentException("invalid p");
		Node<E> node = (Node<E>) p; // safe cast
		// if (node.getNext()==null)
		// 	throw new IllegalArgumentException("p is not longer in the list");
		// node has no getNext() method
		return node; 
	}

	public boolean isEmpty(){
		return ((height==0) && (width == 0));
	}


	/*returns given node as a position*/
	private Position<E> position(Node<E> node){

		if (node == null){return null;}
		return node;
	}


	/* return first position in the list */

	public Position<E> first(){
		return position(topLeft);
	} 

	public Position<E> last(){
		if (isEmpty()){
			return null;
		}
		Node<E> current = topLeft;

		while(current.getBelow() != null){
			current = current.getBelow();

		}

		while(current.getRight() != null){
			current = current.getRight();
		}

		return position(current);
	} 	


	/* returns the Position on the left of p*/
	public Position<E> leftPos(Position<E> p){
		
		// To be completed

		Node<E> node = validate(p);
		return position(node.getLeft());


	} 

	/* returns the Position on the right of p*/
	public Position<E> rightPos(Position<E> p){
		
		// To be completed 

		Node<E> node = validate(p);
		return position(node.getRight());


	} 


	/* returns the Position on top of p*/
	public Position<E> abovePos(Position<E> p){
		
		// To be completed 

		Node<E> node = validate(p);
		return position(node.getAbove());


	} 

	/* returns the Position below p*/
	public Position<E> belowPos(Position<E> p){
		
		// To be completed 
		Node<E> node = validate(p);
		return position(node.getBelow());


	} 




	/*replace the element stored at position p and return the value 
	previously stored at that position*/

	public E set(Position<E> p, E e)throws IllegalArgumentException{


		// to be completed. 

		Node<E> node = validate(p);

		E oldEle = node.getElement();

		node.setElement(e);
		return oldEle;

	}

	// Iterator over positions (row by row, from left to right)

	public Iterator<Position<E>> positionIterator(){
		return new PositionIterator();
	}

	// Iterator over elements (row by row, from left to right)

	public Iterator<E> elementIterator(){
		return new ElementIterator();
	}

	private class PositionIterator implements Iterator<Position<E>>{
		private Node<E> current;
		private int count;
		private final int TOTALNODES;

		public PositionIterator(){
			current = topLeft;
			count = 0;
			TOTALNODES = height * width;
		}

		public boolean hasNext(){
			return count < TOTALNODES;
		}

		public Position<E> next(){
			if (!hasNext()){
				throw new NoSuchElementException("No more positions!");
			}

			Position<E> result = position(current);
			count++;

			if (current.getRight() != null){
				current = current.getRight();
			}
			else{
				while (current.getLeft()!= null){
					current = current.getLeft();
					
				}
				current = current.getBelow();
			}
			return result;
		}

		public void remove(){
			throw new UnsupportedOperationException("No such method.");
		}
	}



	private class ElementIterator implements Iterator<E>{
		private java.util.Iterator<Position<E>> positionIter;

		public ElementIterator(){
			positionIter = positionIterator();
		}

		public boolean hasNext(){
			return positionIter.hasNext();

		}

		public E next(){
			if (!hasNext()){
				throw new NoSuchElementException("No more elements.");
			}

			Position<E> p = positionIter.next();
			return p.getElement();
		}

		public void remove(){
			throw new UnsupportedOperationException("No such method.");
		}
	}


	@Override
	public Iterator<E> iterator(){
		return elementIterator();
	}
	

		







}