class PriorityQueue<T> implements ICollection<T> {
  DjiHeap<T> contents;
  PriorityQueue(IComparator<T> comparator) { 
    this.contents = new DjiHeap<T>(comparator); 
  }
  public boolean isEmpty() {
    return this.contents.isEmpty();
  }
  public T remove() {
    return this.contents.removeMax();
  }
  public void add(T item, int weight) {
    this.contents.add(item); 
  }

	// Find the right position of the given element satisfying the max-heap property
	// EFFECT: mutate the items property swapping the new el at the right index.
  public void upheap(T el, int elIDX){ this.contents.rightPlace(el, elIDX); }

  // produce the index of the given element in the heap
  public int getVertexIDX(T el){ return this.contents.getIDX(el); }
}
