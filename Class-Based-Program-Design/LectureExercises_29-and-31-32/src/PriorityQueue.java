import java.util.HashMap;

class PriorityQueue<T> implements ICollection<T> {
  Heap<T> contents;
  PriorityQueue(IComparator<T> comparator) { 
    this.contents = new Heap<T>(comparator); 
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
}
