class Queue<T> implements ICollection<T> {
  Deque<T> contents;
  Queue() { this.contents = new Deque<T>(); }
	// return true if the queue is empty, otherwise false.
  public boolean isEmpty() { return this.contents.isEmpty(); }
	// adds the item to the queue
  public void add(T item) { this.contents.addAtTail(item); }
	// removes and returns the item at the end of the queue;
  public T remove() { return this.contents.removeFromHead(); }

}
