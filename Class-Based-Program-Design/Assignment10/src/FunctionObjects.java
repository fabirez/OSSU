//Represents a mutable collection of items
interface ICollection<T>{
	// Is this collection empty?
	boolean isEmpty();
	// EFFECT: adds the item to the collection
	void add(T item);
	// Returns the first item of the collection
	// EFFECT: removes that first item
	T remove();
}

interface IComparator<T> 
{
  // Returns a negative number if t1  < t2
  // Returns zero              if t1 == t2
  // Returns a positive number if t1  > t2
  int compare(T t1, T t2); 
}

class CompEdges implements IComparator<Edge>{
  public int compare(Edge e1, Edge e2){ return e2.getWeight() - e1.getWeight(); }
}

// class PriorityHeap<T> implements ICollection<T>{
// 	Heap<T> contents;
// 	PriorityHeap(IComparator<T> comparator){
// 		this.contents = new Heap<T>(comparator);
// 	}
// 	// produce true if the PriorityHeap is empty (content.size <= 0)
// 	// otherwise false.
// 	public boolean isEmpty(){ return this.contents.isEmpty(); }
// 	// EFFECT: adds the item to the priority heap
// 	public void add(T item){
// 		  this.contents.add(item); 
// 			return;
// 	}
// 	// Returns the first item of the collection
// 	// EFFECT: removes that first item
// 	public T remove(){
// 		  T el = this.contents.removeMax(); 
// 			return el;
// 	}
//
// }
