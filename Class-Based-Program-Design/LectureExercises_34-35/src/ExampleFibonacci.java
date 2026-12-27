import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import java.util.ArrayList;

class UtilityFibonacci{
  public int fibonacci(int n){ 
    if(n == 0){
      return 1;
    }else if(n == 1){
      return 1;
    }else{
      return fibonacci(n - 1) + fibonacci(n - 2);
    }
  }


public int fibMemo(int n) {
  ArrayList<Integer> answers = new ArrayList<Integer>();
  answers.add(1); // Base cases: fib(0) = 1
  answers.add(1); // fib(1) = 1
  fibAcc(n, answers);
  return answers.get(n);
}

// NOTE: recursive way
public int fibAcc(int n, ArrayList<Integer> answers) {
  // Check for redundant computation
  if (answers.size() > n) { 
        return answers.get(n); 
    }else {  // Compute the new things:
    int ans = fibAcc(n - 1, answers) + fibAcc(n - 2, answers);
    answers.add(ans);
    return ans;
  }
}

// NOTE: iterative way
/* From the lecture
public int fib(int n) {
  ArrayList<Integer> answers = new ArrayList<Integer>();
  answers.add(1);
  answers.add(1);
  for (int i = 2; i < n; i += 1) {
    answers.add(answers.get(i - 1) + answers.get(i - 2));
  }
  return answers.get(n);
}
*/
public int fibMemoIterative(int n) {
  ArrayList<Integer> answers = new ArrayList<Integer>();
  answers.add(1); // Base cases: fib(0) = 1
  answers.add(1); // fib(1) = 1
  fibAccIterative(n, answers);
  return answers.get(n);
}

public void fibAccIterative(int n, ArrayList<Integer> answers){
  for (int i = 2; i <= n; i = i + 1) { answers.add(answers.get(i - 1)  + answers.get(i - 2)); }
  }

// NOTE: From the lecture
// Using constant space complexity
public int fibFinal(int n) {
  if (n == 0)      { return 1; }
  else if (n == 1) { return 1; }
  else {
    int prev = 1;
    int cur = 2;
    for (int i = 2; i < n; i += 1) {
      int next = prev + cur;
      prev = cur;
      cur = next;
    }
    return cur;
  }
}

}

public class ExampleFibonacci{
  public ExampleFibonacci() {}

  // test the method fibonacci in the class UtilityFibonacci
  @Test
  public void testFibonacci(){
    UtilityFibonacci uF = new UtilityFibonacci();
    assertEquals(uF.fibonacci(0), 1);
    assertEquals(uF.fibonacci(1), 1);
    assertEquals(uF.fibonacci(2), 2);
    assertEquals(uF.fibonacci(6), 13);
    assertEquals(uF.fibonacci(7), 21);
    assertEquals(uF.fibonacci(8), 34);

    assertEquals(uF.fibMemoIterative(0), 1);
    assertEquals(uF.fibMemoIterative(1), 1);
    assertEquals(uF.fibMemoIterative(2), 2);
    assertEquals(uF.fibMemoIterative(6), 13);
    assertEquals(uF.fibMemoIterative(7), 21);
    assertEquals(uF.fibMemoIterative(8), 34);

    assertEquals(uF.fibFinal(0), 1);
    assertEquals(uF.fibFinal(1), 1);
    assertEquals(uF.fibFinal(2), 2);
    assertEquals(uF.fibFinal(6), 13);
    assertEquals(uF.fibFinal(7), 21);
    assertEquals(uF.fibFinal(8), 34);

    // NOTE:
    // Time 0.010 ~ 0.017 
    // assertEquals(uF.fibonacci(30), 1346269);
    // Same WITH memoization
    // Time 0.001 seconds  
    assertEquals(uF.fibMemo(30), 1346269);


    // NOTE:
    // Time 0.053 ~ 0.060 
    // assertEquals(uF.fibonacci(35), 14930352);
    // Same WITH memoization
    // Time 0.001 seconds ?
    assertEquals(uF.fibMemo(35), 14930352);

    // NOTE:
    // Time 0.483 ~ 0.519 
    // assertEquals(uF.fibonacci(40), 165580141);
    // Same WITH memoization
    // Time 0.001 seconds ?
    assertEquals(uF.fibMemo(40), 165580141);
  }
}
