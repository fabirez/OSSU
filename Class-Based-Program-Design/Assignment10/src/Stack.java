class Stack<T> implements ICollection<T> {
  Deque<T> contents;
	Stack(Deque<T> contents){this.contents = contents;}
	Stack(){this.contents = new Deque<T>();}
	// return true if the stack is empty, otherwise false.
  public boolean isEmpty() { return this.contents.isEmpty(); }
	// adds the item on top of the stack
  public void add(T item) { this.contents.addAtHead(item); }
	// removes and returns the item on top of the stack
  public T remove(){ return this.contents.removeFromHead(); }
}
