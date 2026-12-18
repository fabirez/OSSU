import tester.*;
import java.util.ArrayList;

class Examples {
  Examples(){}
  void testArray(Tester t) {
   ArrayList<Integer> alist = new ArrayList<Integer>();
  alist.add(0,1); alist.add(0,0);
   ArrayList<Integer> exp_2 = new ArrayList<Integer>();
   exp_2.add(0,0); exp_2.add(1, 1);
   t.checkExpect(alist.get(0), 0);
   t.checkExpect(alist.get(1), 1);
   t.checkExpect(alist, exp_2);
  }
}

