import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import java.util.ArrayList;


class UtilitySavvyshoppers {
  ArrayList<String> items;
  UtilitySavvyshoppers(){
    this.items = new ArrayList<String>(); 
    this.items.add("A");
    this.items.add("B");
    this.items.add("C");
    this.items.add("D");
    this.items.add("E");
    this.items.add("F");
  }
  UtilitySavvyshoppers(ArrayList<String> items){ this.items = items; }

  public int bestScore(ArrayList<Integer> scores, ArrayList<Integer> costs, int budget) {
    return bestScoreHelp(scores, costs, 0, budget, "buying");
  }

  public int bestScoreHelp(ArrayList<Integer> scores, ArrayList<Integer> costs, int curItemIndex, int remainingBudget, String mode) {

    if(curItemIndex < scores.size()){
      // System.out.println("We are " + mode + " " + this.items.get(curItemIndex));
      // System.out.println("With this money: " + remainingBudget);
      // System.out.println("For this points: " + scores.get(curItemIndex));
      // System.out.println("At this price " + costs.get(curItemIndex));
      // System.out.println("");
     }

    // Base case: no more items
    if (curItemIndex >= scores.size()) { return 0; }
    // If the budget is < than the price of the current item, then we cannot buy it.
    else if(remainingBudget < costs.get(curItemIndex)) { 
      // System.out.println("No money, Skipping...");
      return bestScoreHelp(scores, costs, curItemIndex + 1, remainingBudget, "skipping");
    }
    else {
      // Recursive case: take the better of...
      return Math.max(
        // Try buying this item
        scores.get(curItemIndex) +
        bestScoreHelp(scores, costs, curItemIndex + 1, remainingBudget - costs.get(curItemIndex), "buying"),
        // Skip buying this item
        bestScoreHelp(scores, costs, curItemIndex + 1, remainingBudget, "skipping")
        );
    }
  }

// NOTE: Memo implementation
public int bestScoreMemo(ArrayList<Integer> scores, ArrayList<Integer> costs, int budget) {
    ArrayList<ArrayList<Integer>> memos = new ArrayList<ArrayList<Integer>>();
    // It's a bit easier to pre-fill the array with placeholders,
    // than to try to dynamicalaly fill it during the algorithm itself.
    for (int idx = 0; idx < scores.size(); idx += 1) {
      ArrayList<Integer> vals = new ArrayList<Integer>();
      for (int b = 0; b < (budget + 1); b += 1) {
        vals.add(Integer.MAX_VALUE); // Placeholder value to mark invalid answers
      }
      memos.add(vals);
    }
    bestScoreMemoHelp(memos, scores, costs, 0, budget);
    return memos.get(0).get(budget);
  }

// NOTE: top-down recursive, memo implementation 
public int bestScoreMemoHelp(
    ArrayList<ArrayList<Integer>> memos,
    ArrayList<Integer> scores,
    ArrayList<Integer> costs,
    int curItemIndex,
    int remainingBudget
  ) {
   //Base case: no more items
   if (curItemIndex >= scores.size()) { return 0; }
  // Lookup memoized answer:
  if (memos.get(curItemIndex).get(remainingBudget) != Integer.MAX_VALUE) {
    return memos.get(curItemIndex).get(remainingBudget);
  }
  else {
    int ans = 0;
   // If the budget is < than the price of the current item, then we cannot buy it.
    if(remainingBudget < costs.get(curItemIndex)) { 
      ans =  bestScoreMemoHelp(memos, scores, costs, curItemIndex + 1, remainingBudget); 
    }else{
    // Recursive case: take the better of...
    ans = Math.max(
      // Try buying this item
      scores.get(curItemIndex) + bestScoreMemoHelp(memos, scores, costs,
                                              curItemIndex + 1,
                                              remainingBudget - costs.get(curItemIndex)),
      // Skip buying this item
      bestScoreMemoHelp(memos, scores, costs, curItemIndex + 1, remainingBudget)
      );
    }
    // Update memo table:
    memos.get(curItemIndex).set(remainingBudget, ans);
    return ans;
  }
}

// NOTE: memo implementation
public int bestScoreMemoITV(ArrayList<Integer> scores, ArrayList<Integer> costs, int budget) {
    ArrayList<ArrayList<Integer>> memos = new ArrayList<ArrayList<Integer>>();
    // it's a bit easier to pre-fill the array with placeholders,
    // than to try to dynamicalaly fill it during the algorithm itself.
    for (int idx = scores.size() - 1; idx >= 0; idx -= 1) {
      ArrayList<Integer> vals = new ArrayList<Integer>();
      for (int b = 0; b < (budget + 1); b += 1) {
        vals.add(0); // Placeholder value to mark invalid answers
      }
      memos.add(vals);
    }
    bestScoreMemoHelpITV(memos, scores, costs, budget);
    return memos.get(0).get(budget);
  }

  // NOTE: bottom-up iterative, memo implementation , 
  // EFFECT: fill up the memo table
  public void bestScoreMemoHelpITV(
      ArrayList<ArrayList<Integer>> memos,
      ArrayList<Integer> scores,
      ArrayList<Integer> costs,
      int remainingBudget
    ) {
      // - 2, because we want to skip the base cases (last row).
      //    - 1 for the index
      //    - 1 skipping the last row
      for(int i = scores.size() - 1; i >= 0; i -= 1){
        // get the cost of this item
        int cost = costs.get(i);
        // get the score of this item
        int score = scores.get(i);

        // fill all the the cols based on the budget 
        for (int b = 0; b <= remainingBudget; b += 1) {
          int skipVal = 0;
          // get the val to use if we don't buy this item, if it exist
          if(i + 1 < scores.size()){ skipVal = memos.get(i + 1).get(b); }
          int ans = 0;
          if (b < cost) { // If the budget is < than the price of the current item, then we cannot buy it.
            ans = skipVal;
          } else {
            int scoreSoFar = 0;
            // get the val to use if we don't buy this item, if it exist
            if(i + 1 < scores.size()){ scoreSoFar = memos.get(i + 1).get(b - cost); }
            // Buy the item, and add it to the "scoreSoFar" (whatever val we had before this one!)
            int buyVal = score + scoreSoFar;
            ans = Math.max(buyVal, skipVal);
          }
          // update the memo table:
          memos.get(i).set(b, ans);
        }
    }
  }

class UtilityTest{
  public ArrayList<ArrayList<Integer>> prefill(ArrayList<Integer> scores, int budget){
    ArrayList<ArrayList<Integer>> memos = new ArrayList<ArrayList<Integer>>();
    // it's a bit easier to pre-fill the array with placeholders,
    // than to try to dynamicalaly fill it during the algorithm itself.
    for (int idx = scores.size() - 1; idx >= 0; idx -= 1) {
      ArrayList<Integer> vals = new ArrayList<Integer>();
      for (int b = 0; b < (budget + 1); b += 1) {
        vals.add(0); // Placeholder value to mark invalid answers
      }
      memos.add(vals);
    }
    return memos;
  }
}
public class ExampleSavvyshoppers{
  UtilitySavvyshoppers  uSS;
  UtilityTest            uT;

  ArrayList<Integer> prices;
  ArrayList<Integer> scores;

  ArrayList<Integer> prices1;
  ArrayList<Integer> scores1;
  public ExampleSavvyshoppers(){};

  void initData(){
    this.uSS = new UtilitySavvyshoppers();
     this.uT = new          UtilityTest();
     
    this.prices = new ArrayList<Integer>();
    this.prices.add( 9);
    this.prices.add( 5);
    this.prices.add( 1);
    this.prices.add(10);
    this.prices.add( 3);
    this.prices.add( 7);

    this.scores = new ArrayList<Integer>();
    this.scores.add(10);
    this.scores.add( 3);
    this.scores.add( 6);
    this.scores.add(10);
    this.scores.add( 1);
    this.scores.add( 8);

    this.prices1 = new ArrayList<Integer>();
    this.prices1.add( 9);
    this.prices1.add( 5);
    this.prices1.add( 1);

    this.scores1 = new ArrayList<Integer>();
    this.scores1.add(10);
    this.scores1.add( 3);
    this.scores1.add( 6);
  }

  @Test
  public void testBestScore(){
    this.initData();
    // assertEquals(this.uSS.bestScore(this.scores, this.prices, 10), 16);
  }

  @Test
  public void testBestScoreMemo(){
    this.initData();
    assertEquals(this.uSS.bestScoreMemo(this.scores, this.prices, 10), 16);
    assertEquals(this.uSS.bestScoreMemoITV(this.scores, this.prices, 10), 16);
    assertEquals(this.uSS.bestScoreMemoITV(this.scores1, this.prices1, 1), 6);
    assertEquals(this.uSS.bestScoreMemo(this.scores1, this.prices1, 1), 6);
  }
}
