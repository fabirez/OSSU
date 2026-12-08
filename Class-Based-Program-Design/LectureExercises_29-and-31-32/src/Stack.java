class Stack<T> implements ICollection<T> {
  Deque<T> contents;
  Stack() {
    this.contents = new Deque<T>();
  }
  public boolean isEmpty() {
    return this.contents.isEmpty();
  }
  public T remove() {
    return this.contents.removeFromHead();
  }
  public void add(T item, int weight) {
    this.contents.addAtHead(item);
  }
}
