import java.util.ArrayList;

class Heap<T>{
  ArrayList<T> items;
  IComparator<T> comparator;

  Heap(ArrayList<T> items, IComparator<T> comparator){
    this.comparator = comparator; 
    this.items = new ArrayList<T>();
    this.buildList(items);
  }
  // NOTE: Assuming the heap as items of type Integer.
  Heap(IComparator<T> comparator){ this.items = new ArrayList<T>(); this.comparator = comparator; }

  // return all the items in the heap
  ArrayList<T> getItems(){ return this.items; }

  // return the size
  int size(){ return this.items.size(); }

  // return true if the size <= 0; otherwise false.
  boolean isEmpty(){ return this.size() <= 0; }

  // Build the given list (items), using the method add, making the list to
  // satisfy the max-heap and fullness properties.
  void buildList(ArrayList<T> items){
    // Building the heap with upheap
    for(int i = 0; i < items.size(); i=i+1){
      T root = items.get(i);
      this.add(root);
    }

    return;
  }

  // Adding a new element in the heap, preserving the fullness property
  // EFFECT: Mutate the item property, swapping the given element in the right position.
  void add(T el){
    // Add the new el at the end of the heap
    this.items.add(el);
    // Find the right place, of the new el  
    this.rightPlace(el, this.size() - 1);
  }

  // Swap the given elements
  // (first arg) with the (second arg) and viceversa
  void swap(int elIDX, int parentIDX){
    if(parentIDX < 0 || elIDX < 0 || parentIDX >= this.size() || elIDX >= this.size()){
        throw new RuntimeException("The given index is greater or equal than the length or is less than zero.");
    }
    
    T temp = this.items.get(elIDX);
    this.items.set(elIDX, this.items.get(parentIDX));
    this.items.set(parentIDX, temp);
  }
  // Find the right position of the given element satisfying the max-heap property
  // EFFECT: mutate the items property swapping the new el at the right index.
  void rightPlace(T el, int elIDX){
    int parentIDX = (int) Math.floor((elIDX - 1) / 2);
    if(parentIDX < 0 || elIDX < 0 || parentIDX >= this.size() || elIDX >= this.size()){
        throw new RuntimeException("The given index is greater or equal than the length or is less than zero.");
    }

    if(elIDX == 0){ 
      // Then the new element is the root.
      return;
    }

    T parent = this.items.get(parentIDX);
    if( this.comparator.compare(parent, el) >= 0 ) return;
    this.swap(elIDX, parentIDX);
    this.rightPlace(el, parentIDX);
  }

  // return the index of the greatest children if exist; otherwise -1.
  int getGreatestChildren(int currIDX){
    int size = this.size();

    int lChildIDX = (2 * currIDX) + 1;
    int rChildIDX = (2 * currIDX) + 2;

    // If left is not valid, then right is not valid too. return null. 
    //  (if the size == 0, if we are at the last level, if we are the only element left (leaf);
    if ( (lChildIDX < 0 || lChildIDX >= size) ) return -1;

    // Here we are not the leaf.
    // It's useless to check if left is valid, 
    // if we are not the leaf and we are respecting the fullness property,
    // then the left must exist.
    // So, we just need to check if the right in this case exist.
    if(rChildIDX < 0 || rChildIDX >= size) {
    // If right doens't exit, return the left.
        return lChildIDX;
    }else{
    // If both are valid, then continue.
      T lChild = this.items.get(lChildIDX);
      T rChild = this.items.get(rChildIDX);
      // Get the greatest children
      int gChildIDX = -1;

      if(this.comparator.compare(lChild,rChild) <= 0){
        gChildIDX = rChildIDX;
      }else{
        gChildIDX = lChildIDX;
      }
      return gChildIDX;
    }

  }

  void rightPlaceFromTop(int currIDX){
    T curr = this.items.get(currIDX);

    int gChildIDX = this.getGreatestChildren(currIDX);
    if(gChildIDX <= 0) return;

    // Get the greatest child
    T gChild = this.items.get(gChildIDX);

    // if the new element is >= than the greatest child, then it's in the right place,
    // We are satisfying the max-heap property.
    if(this.comparator.compare(curr, gChild) >= 0) return;
    this.swap(currIDX, gChildIDX);
    // The new index of the element that need to find the place, is now the one
    // of the prev greatecstChildren
    this.rightPlaceFromTop(gChildIDX);
  }

  T removeMax(){
    if(this.size() <= 0) throw new RuntimeException("Cannot remove any item in an empty heap!");

    int lastIDX = this.size() - 1;
    int currIDX = 0;
    T root = this.items.get(currIDX);
    

    // NOTE: i keep this part of the code here instead of abastracting with rightPlaceFromTop,
    // beacuse it's the only time we need to **remove** an element from the array.

    // Swap the firt item (root), with the last item
    this.swap(currIDX, lastIDX);

    // Remove the root (most valuable element) from the Heap
    this.items.remove(lastIDX);
    // Check if heap had only one item, after the remove.
    if(this.size() <= 0) return root;

    // Find the right position for the new element that now is in the root position
    rightPlaceFromTop(currIDX);

    return root;
  }

}

class ArrayUtils{
  // To heapsort a list:
  //    Build a heap from all the items in the list.
  //    Remove all the items from the heap.

  // produce a new heap sorted based on this one
   <T> ArrayList<T> heapsort(ArrayList<T> alist, IComparator<T> compare){
    // The heap builded by the given list
    // this.items = new ArrayList<T>();
    // this.comparator = compare;
    Heap<T>  h = new Heap<T>(compare);

    // Building the heap with upheap
    for(int i = 0; i < alist.size(); i=i+1){
      T root = alist.get(i);
      h.add(root);
    }

    // Getting the sorted list with downheap
    for(int i = 0; i < alist.size(); i=i+1){ 
      T item = h.removeMax();
      alist.set(i, item);
    }

    return alist;
  }
}
