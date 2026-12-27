/*Do Now!
	What is the runtime of fib, as a big-𝑂 function of n?
*/

// > O(2^n)

/*Do Now!
	Why do you think the memo table for fib was an ArrayList<Integer>?
	Is there anything about the signature for fib that would suggest so?
*/

// > Beacuse, fibonacci gets a primitive int, it's basically an n list of contigous integers (0,1,2...)

/*Do Now!
	Try this.
*/

/*
public int fibMemoIterative(int n) {
  ArrayList<Integer> answers = new ArrayList<Integer>();
  answers.add(1); // Base cases: fib(0) = 1
  answers.add(1); // fib(1) = 1
  fibAccIterative(n, answers);
  return answers.get(n);
}

// NOTE: iterative way
public void fibAccIterative(int n, ArrayList<Integer> answers){
    int i = 2;
    while(i <= n){
      int ans = answers.get(i - 1)  + answers.get(i - 2);
      answers.add(ans);
      i = i + 1;
    }
    return;
  }
}
*/

/*Exercise

Actually, for this particular problem, there exists a closed-form formula to compute the answer directly: 𝑓𝑖𝑏(𝑛)=(𝜙𝑛−(1−𝜙)−𝑛)/5−−√
. But this appears to take 𝑂(𝑛)
 multiplications, so it’s no faster than our iterative solution above... Can you implement a solution that computes the answer in 𝑂(𝑙𝑜𝑔𝑛)
 multiplications? Is that better or worse, in practice? (Hint: doubles...)
*/

// >

/*Do Now!
	How do you win?
*/

// > Get first all the item with less price


/*Exercise
	Add a memo-table to the solution above.
	What should its type be?
	How can you tell?
*/

// > ArrayList<ArrayList<Integer>> from the signature of the function, since only 2 parameters
// > changes.
/*TODO
	Why is the final answer found at memos.get(0).get(budget)?
	What in the original code tells you so?
*/

// Beacuse is where the final "max" (best) value goes on when the recursion bubbles up.

/*Exercise
 * How much time does this new solution take, as a big-𝑂 function?
 * What are the relevant arguments?
*/

// > O(n * m)
// > scores, costs, budget!

/*Exercise
 * How much time does the memoized version take? Is it the same, or smaller? Why?
*/

// > 0(n * m), because we still need to iterate to fill the whole table (rows and cols).

/*Exercise 
 * Can you “play the same trick” as we did for Fibonacci numbers, and eliminate some of the storage? Why or why not?
*/

// > I think so, we only need to keep track of the current row and the prev row, 
// > if we want to buy it curr + prev 
// > otherwise only prev.
// > At the end we get the best 

/*Do Now!
 * Will that be enough to read out the entire solution?
*/

// No.

/*Do Now!
 * Try to eliminate this extra decisions table.
 * Is there another way to deduce what the correct purchase decisions were?
*/

// > I don't think we need this table at all, but looking from this perspective
// > maybe we could check the values
// >		if it's equal to the last one, then we skippped
// >    otherwise we did buy.

/*Exercise
 * Once again, can you eliminate some of the storage requirements of this algorithm?
 * (If your answer has changed from above, why? If it’s the same, why?)
*/

// > No, if we need to reconstruct.


/*Exercise 
 * Open-ended: now that we’re looking at which items go into our solution,
 * we might also want to ask,
 * “how many solutions are there of maximum value?”
 * The memo table we’ve constructed should already have enough information for you.
 * Design a function countSolutions that takes the memo table (and the costs and scores lists)
 * and computes how many solutions there are.
 * What is the worst-case number of solutions,
 * and what example costs and scores could you set up to force that scenario?
*/

