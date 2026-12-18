import java.util.ArrayList;

class Stack<T> implements ICollection<T>{
  ArrayList<T> content;
  Stack(ArrayList<T> content){ this.content = content; }
  Stack(){this.content = new ArrayList<T>();}
  // Is this collection empty?
  public boolean isEmpty(){ return this.content.size() <= 0; }
  // EFFECT: adds the item to the collection
  public void add(T item){
    this.content.add(0, item);
    return;
  }
  // Returns the first item of the collection
  // EFFECT: removes that first item
  public T remove(){ 
    if(this.isEmpty()){ throw new RuntimeException("Cannot remove items from an empty stack."); }
    return this.content.remove(0); 
    }
}
