/*Do Now!
	Would using an ArrayList<Integer> instead of a Deque<Integer> or IList<Integer> be any more efficient?
*/

// > No, we will have the same problem of the Deque.


/* Do Now!
	Is there another data structure we have seen where accessing one particular value is extremely efficient (i.e., constant time), and accessing any item is still more efficient than 𝑂(𝑛) ?
*/

// > Hashmap ?



/*Do Now!
	Confirm that this tree is full and that it obeys the heap-ordering property.

           80
       /       \
      60        50
    /    \    /    \
   30    50  40    20
  /  \   /
10  20  15

*/

// > Is full beacuse every level is *complete* (every subtree has 2 childrens)
// > Only the last level, is not complete but must be filled from left to right.
// > Heap-ordering property, in this case the max heap satisfy the parent >= children

/*Do Now!
	If we add 70 next to the 15, what should we do to restore the heap-ordering property?
*/

// > Swap it with the smalles value from the above level

/*Do Now!
	Insert 90 into the final heap above.
*/

/*
           90
       /        \
     70          80
    /  \        /  \
  30   60     50   20
 / \   / \    /
10 20 15 50  40

*/

/* Do Now!
	Remove the next maximum value from the heap above.
*/

/*
          70
       /     \
      60      50
    /  \     /  \
  30   50  40   20
 / \   / 
10 20 15
*/
/*Do Now!
	What’s accumulating in the tail of the ArrayList, after each removal?
*/

// > The maximum values of the heap, in another perspective a sorted ArrayList of integers.

/*Exercise

```
To heapsort a list:
   Build a heap from all the items in the list.
   Remove all the items from the heap.

To build a heap from an ArrayList:
   For each i from 1 to the size of the ArrayList,
       upheap(i)

To upheap at index idx:
   Let parentIdx = floor((idx - 1) / 2)
   If the item at index idx is greater than the item at index parentIdx:
       Swap items at indices idx and parentIdx
       upheap(parentIdx)

To remove the maximum item:
   Swap the item at index 0 with the item at the index of the last heap item
   downheap(0)

To downheap at index idx:
   Let leftIdx = 2 * idx + 1
   Let rightIdx = 2 * idx + 2
   If the item at index idx is less than either of the items at leftIdx or rightIdx:
      Let biggestIdx = index of the largest of the items at leftIdx or rightIdx
      Swap items at indices idx and biggestIdx
      downheap(biggestIdx)
```

- [x] Implement all the algorithms sketched above in Java.
- [x] Try working through both versions of buildHeap, using the data [1, 2, 3, 4, 5, 6, 7, 8, 9]. Do you wind up with the same heaps? If not, do you nevertheless wind up with two valid heaps?
- [x] Try finishing the heapsort algorithm on the two heaps you just obtained.
- [x] Try working through heapsort on the data [9, 8, 7, 6, 5, 4, 3, 2, 1]. (Hint: buildHeap should be particularly easy!)

All of the code is in the file `Heap.java`
*/
