/*
 * - [ ] Part 1:  
 *   - [ ] Construct and display random mazes graphically using Kruskal’s algorithm and Union/Find (below). 
 *   - [ ] When running the program the output should look similar to the first picture above.
*/

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import tester.*;
import javalib.impworld.*;
import java.awt.Color;
import javalib.worldimages.*;


// The nodes presents in the path
// - It is networked to edges (that goes to other cells)
//		- it can have max 4 edges
class Cell{
	// pos x in the board of this cell
  int x;
	// pos y in the board of this cell
  int y;
	// width of this cell
  int w;
	// height of this cell
  int h;
	// The name of the current node
	String name;
	// All the edges out from this node.
	ArrayList<Edge> outEdges;
	// Color of the current cell
	Color color = Color.GRAY;

	Cell(int x, int y, int w, int h, ArrayList<Edge> outEdges){ 
		if(outEdges.size() > 4){ throw new IllegalArgumentException("Cell cannot have more than 4 edges."); }
		this.x = x;
		this.y = y;
		this.w = w;
		this.h = h;
		this.outEdges=outEdges; 
	}
	Cell(int x, int y, int w, int h, ArrayList<Edge> outEdges, String name){ 
		if(outEdges.size() > 4){ throw new IllegalArgumentException("Cell cannot have more than 4 edges."); }
		this.x = x;
		this.y = y;
		this.w = w;
		this.h = h;
		this.outEdges=outEdges; 
		this.name=name; 
	}
	Cell(){ this.outEdges=new ArrayList<Edge>(); }


	// produce all the edges out from this node.
	ArrayList<Edge> getOutEdges(){ return this.outEdges; }

  public WorldImage draw(){ return new RectangleImage(this.w, this.h, OutlineMode.SOLID, this.color); }

  // draws this Cell on the background at x, y and
  // draws the edges (Wall) from this Cell on the background
  void drawAt(int col, int row, WorldScene s) 
	{

		s.placeImageXY(this.draw(), col + this.w / 2, row + this.h / 2);
		// flag for walls
		//	true if the wall exist
		//	false if the wall doesn't exist
		boolean flagBottm = true;
		boolean flagRight = true;
		// e.getTo().y == (this.y + this.h)
		// Draw the walls
		for(Edge e: this.outEdges){ 
			//	bottom
			if(e.getTo().y == (this.y + this.h)){ flagBottm = false; }
			//	right
			if(e.getTo().x == (this.x + this.w)){ flagRight = false; }
		}
		
		// Draw the walls
		if(flagBottm){ new UtilityMaze().drawWallBot(this.w, this.h, col, row, s); }
		if(flagRight){ new UtilityMaze().drawWallRight(this.w, this.h, col, row, s); }
	}
}

// it's what network two cells together
class Edge{
	// from which cell this edge comes from
	Cell from;
	// where this edge is going to
	Cell to;
	// how much this cost
	int weight;

	Edge(Cell from, Cell to, int weight){
		this.from = from;
		this.to = to;
		this.weight = weight;
	}

	// produce the cell this edge comes from
	Cell   getFrom(){ return   this.from; }
	// produce the cell this edge going to
	Cell     getTo(){ return     this.to; }
	// produce the weight of this edge
	 int getWeight(){ return this.weight; }
}



class UtilityMaze{
	static Color COLOR_WALL = Color.BLACK;

	// To find a representative:
	// if a node name maps to itself, then it is the representative; 
	// return the rapresentive of the given vertex name 
	// ASSUME: the vertex name can be used as identifier.
	<T> T find(HashMap<T, T> representatives, T vertexName){
		// if a node name maps to itself, then it is the representative; 
		if(representatives.get(vertexName).equals(vertexName)){
			return vertexName;
		}else{
			// otherwise, “follow the links” 
			return this.find(representatives, representatives.get(vertexName));
		}
	}

	// EFFECT: set the representatives of the fiven from, to the given to.
	<T> void union(HashMap<T, T> representatives, T from, T to){
		// This cell (island) from now on will be linked to this to
		representatives.put(from, to);
		return;
	}

  // Draws the Wall right on the given cell
	void drawWallRight(int w, int h, int col, int row, WorldScene s){
		int centerY = h / 2;
		s.placeImageXY(
			// Draw the line that represent the wall between the Cells
			// Vertical Line |
			// new LineImage(new Posn(0, h), COLOR_WALL),
			new RectangleImage(1, h, OutlineMode.SOLID, COLOR_WALL),
			// new LineImage(new Posn(100, 100), COLOR_WALL),
			// Chooose where on x draw it
			col + w,  // Right (with vertical line)
			// 100,
			// Chooose where on y draw it
			row + centerY
			// 100
		);
	}

  // Draws the Wall bottom on the given cell
	void drawWallBot(int w, int h, int col, int row, WorldScene s){
		int centerX = w / 2;
		s.placeImageXY(
			// Draw the entire line
			// Horizontal Line -
			// new LineImage(new Posn(w, 0), COLOR_WALL),
			new RectangleImage(w, 1, OutlineMode.SOLID, COLOR_WALL),
			// Choose where on x draw it
			col + centerX,
			// Choose where on y draw it
			row + h // Bottom (with horizontal line)
		);
	}

}


class MazeDimension{
	// width of the maze
	int  mazeWidth = 16;
	// height of the maze
	int mazeHeight = 16;
	// size of the maze
	int   mazeSize = 16*16;

	
	MazeDimension(){}
	MazeDimension(int mazeWidth, int mazeHeight){
		this.mazeWidth = mazeWidth;
		this.mazeHeight = mazeHeight;
		this.mazeSize = mazeWidth * mazeHeight;
	}

	int getWidth(){ return this.mazeWidth; }
	int getHeight(){ return this.mazeHeight; }
	int getSize(){ return this.mazeSize; }
}


class MazeWorld extends World {
	// Size of the rendered board
	static int BOARD_SIZE = 400;
	// contains all the info about the size, width and height.
	// MazeDimension mazeDimension = new MazeDimension();
	MazeDimension mazeDimension;

  // The whole maze
  ArrayList<ArrayList<Cell>> board;
	MazeWorld(MazeDimension mazeDimension){ 
		this.mazeDimension = mazeDimension; 
		this.board = this.generateBoard();
	}
	// Uses the default value, declared above.
	MazeWorld(){ }

  // draws the game
  public WorldScene makeScene() { 
		// int w = this.mazeDimension.getWidth();
		// int h = this.mazeDimension.getHeight();
		WorldScene scene = new WorldScene(BOARD_SIZE, BOARD_SIZE);
		for(ArrayList<Cell> r: this.board)
		{
			for(Cell c: r)
			{
				c.drawAt(c.x, c.y, scene);
			}
		}
		return scene;
  }


	ArrayList<ArrayList<Cell>> generateBoard(){
		ArrayList<ArrayList<Cell>> board = new ArrayList<ArrayList<Cell>>();
		ArrayList<Cell> row = new ArrayList<Cell>();
		int w = this.mazeDimension.getWidth();
		int h = this.mazeDimension.getHeight();
		// dimesion of the board (col * row)
		int s = this.mazeDimension.getSize();
		//dimension of the row
		int r = this.mazeDimension.getWidth(); 
		//dimension of the col
		int c = this.mazeDimension.getHeight();

		// String: String
		HashMap<String, String> representatives = new HashMap<String, String>();
		// All the edges in the curr maze sorted by the weight
		ArrayList<Edge> worklist = new ArrayList<Edge>();
		// All the edges that network a cell to another cell
		ArrayList<Edge> aloes = new ArrayList<Edge>();
		// the Minimum Spanning Trees from this graph
		ArrayList<Edge> edgesInTree  = new ArrayList<Edge>();
		// initial char
		char currChar = 'A';
		int countChar = 0;
		// initialize the curr row counter to zero
		int currRowIDX = 0;

		for(int i = 0;
				    i < s;
				    i = i + 1
			){

				// The position x of the cell based on the row of the baord
				int x = (i % r) * r;
				// The position y of the cell based on the col of the baard
				int y = (int) Math.floor(i / c) * c;
				String nameCell = ("" + currChar) + countChar;
				Cell cell = new Cell(x, y, w, h, new ArrayList<Edge>(), nameCell);			
				// increment the count char.
				countChar = countChar + 1;
				// If we are at the end of the alphabet, then restart from 'A'!
				// Otherwise just increment and get the next char 
				if(currChar == 'Z'){
				  currChar = 'A'; 
				}else {
					// (from 'A' -> 'B').
				  currChar ++;
				 }
				row.add(cell);
				// Initialize the rapresentative with the current cell (node) 
				// that point to himself (it's not in any group!)
				representatives.put(nameCell, nameCell);
				// If it's greater than 0, we have a prevCell.
				if( i > 0 ){
						//  this cell is the initial cell in this new row
						if(i % w == 0){
							// Increment it by one when we go in a new row!
							 currRowIDX = currRowIDX + 1; 
							// We don't want to network the last cell in prev row, 
							// with the initial cell of the next row.
							// example: (3*3)
							// [0][1][2]
							// [3]
							// we don't want to network 3 -> 4.
							// So we just ask, is this index the initial of a new row ? 
							// If yes, do nothing.
						}else{
							//  number from (1, 20), +1 beacuse we don't want to have 0 as weight
							int weightRight  = new Random().nextInt(20) + 1;
							// Get the cell before the curr
							Cell prevCellLeft = row.get((i % w) - 1);
							// We are using the prevCell as from because
							// at the initial cell, we don't have any more cell
							// to network with.
							// So for avoiding having a cell without networking 
							// that shouldn't be possible, we jsut start from that and
							// await for the new ones (curr cell) to be created
							// and finally be networked with the prev.
							// [0] ---> [1]
							Edge e = new Edge(prevCellLeft, cell, weightRight);
							aloes.add(e);
						}

						// If this is true, we are in a new row, and we need to network 
						// the cell above to the curr cell
						// [0]
						//  |
						//  v
						// [3]
						if(currRowIDX > 0){
							//  number from (1, 20), +1 beacuse we don't want to have 0 as weight
							int weightBottom  = new Random().nextInt(20) + 1;
							// If we are here a new row started,
							// we can network the bottom edges.
							ArrayList<Cell> prevRow  = board.get(currRowIDX - 1); 
							// The cell above the curr one
							Cell prevCellAbove = prevRow.get(i % w); 
							Edge e = new Edge(prevCellAbove, cell, weightBottom);
							aloes.add(e);
						}
					
					}
        // When we fill fully a row in case is 14 * 14, then i +1 (because of the index) % 14 (size) it will be equal 0.
        if((i + 1) % w == 0){
          board.add(row);
          row = new ArrayList<Cell>();
        }
		}

		// Adding and sorting via heap all the edges in the worklist.
		worklist = new ArrayUtils().heapsort(aloes, new CompEdges());

		// until there's more than one tree
		while(!worklist.isEmpty()){
			// get the next cheapest edge of the graph: suppose it connects X and Y.
			Edge   cheapestEdge = worklist.remove(0);

			Cell fromCell = cheapestEdge.getFrom();
			Cell   toCell = cheapestEdge.getTo();

			String fromCellName = cheapestEdge.getFrom().name;
			String   toCellName = cheapestEdge.getTo().name;

			UtilityMaze uM = new UtilityMaze();
			if(uM.find(representatives, fromCellName).equals(uM.find(representatives, toCellName))){
				// There are already in the same group, or they will be and create a cycle.
			}else{
			// Record this edge in edgesInTree
			edgesInTree.add(cheapestEdge);
			// Add this edge to the cell 
			fromCell.getOutEdges().add(cheapestEdge);
			toCell.getOutEdges().add(new Edge(toCell, fromCell, cheapestEdge.getWeight()));
			// union them
			uM.union(representatives,
			      uM.find(representatives, fromCellName),
			      uM.find(representatives, toCellName));
			}
		}

		return board;
	}
}


// Testing Cell (vertex), Edges and the PriorityHeap
class ExamplesCellAndEdge{

	// Cells
	Cell c1;
	Cell c2;
	Cell c3;
	Cell c4;
	Cell c5;

	// Edges
	Edge c2_c1;

	Edge c3_c1;
	Edge c3_c2;

	Edge c4_c1;
	Edge c4_c2;
	Edge c4_c3;

	Edge c5_c1;
	Edge c5_c2;
	Edge c5_c3;
	Edge c5_c4;

	void initData(){
		//  C1
		this.c1 = new Cell();
		//   C1
		//   ^
		//	|
		// C2
		this.c2 = new Cell();

		//   C1
		//   ^
		//	|
		// C3 --->  C2
		this.c3 = new Cell();

		// C1
		// ^
		// |
		// C4 --->  C2
		// |
		// v
		// C3
		//
		this.c4 = new Cell();

		//         C1
		//         ^
		//         |
		// C4 <---C5 --->  C2
		//        |
		//        v
		//       C3
		this.c5 = new Cell();

		this.c2_c1 = new Edge(this.c2, this.c1, 1);
		ArrayList<Edge> c2_outEdges = new ArrayList<Edge>();
		c2_outEdges.add(this.c2_c1);
		this.c2.outEdges = c2_outEdges;

		this.c3_c1 = new Edge(this.c3, this.c1, 1);
		this.c3_c2 = new Edge(this.c3, this.c2, 2);
		ArrayList<Edge> c3_outEdges = new ArrayList<Edge>();
		c3_outEdges.add(this.c3_c1);
		c3_outEdges.add(this.c3_c2);
		this.c3.outEdges = c3_outEdges;


		this.c4_c1 = new Edge(this.c4, this.c1, 8);
		this.c4_c2 = new Edge(this.c4, this.c2, 1);
		this.c4_c3 = new Edge(this.c4, this.c3, 9);
		ArrayList<Edge> c4_outEdges = new ArrayList<Edge>();
		c4_outEdges.add(this.c4_c1);
		c4_outEdges.add(this.c4_c2);
		c4_outEdges.add(this.c4_c3);
		this.c4.outEdges = c4_outEdges;


		this.c5_c1 = new Edge(this.c5, this.c1,  5);
		this.c5_c2 = new Edge(this.c5, this.c2,  7);
		this.c5_c3 = new Edge(this.c5, this.c3,  3);
		this.c5_c4 = new Edge(this.c5, this.c4, 12);
		ArrayList<Edge> c5_outEdges = new ArrayList<Edge>();
		c5_outEdges.add(this.c5_c1);
		c5_outEdges.add(this.c5_c2);
		c5_outEdges.add(this.c5_c3);
		c5_outEdges.add(this.c5_c4);
		this.c5.outEdges = c5_outEdges;

	}


	void testGetOutEdges(Tester t){
		this.initData();
		t.checkExpect(this.c1.getOutEdges(), new ArrayList<Edge>());

		ArrayList<Edge> exp =  new ArrayList<Edge>();
		exp.add(this.c2_c1);
		t.checkExpect(this.c2.getOutEdges(), exp);

		ArrayList<Edge> exp1 =  new ArrayList<Edge>();
		exp1.add(this.c3_c1);
		exp1.add(this.c3_c2);
		t.checkExpect(this.c3.getOutEdges(), exp1);

		ArrayList<Edge> exp2 = new ArrayList<Edge>();
		exp2.add(this.c4_c1);
		exp2.add(this.c4_c2);
		exp2.add(this.c4_c3);
		t.checkExpect(this.c4.getOutEdges(), exp2);

		ArrayList<Edge> exp3 = new ArrayList<Edge>();
		exp3.add(this.c5_c1);
		exp3.add(this.c5_c2);
		exp3.add(this.c5_c3);
		exp3.add(this.c5_c4);
		t.checkExpect(this.c5.getOutEdges(), exp3);
	}

	void testGetFrom(Tester t){
		this.initData();
		t.checkExpect(this.c2_c1.getFrom(), this.c2);
		t.checkExpect(this.c3_c1.getFrom(), this.c3);
		t.checkExpect(this.c4_c1.getFrom(), this.c4);
	}

	void testGetTo(Tester t){
		this.initData();
		t.checkExpect(this.c2_c1.getTo(), this.c1);
		t.checkExpect(this.c3_c1.getTo(), this.c1);
		t.checkExpect(this.c4_c1.getTo(), this.c1);
		t.checkExpect(this.c3_c2.getTo(), this.c2);
		t.checkExpect(this.c4_c3.getTo(), this.c3);
	}

	void testGetWeight(Tester t){
		this.initData();
		t.checkExpect(this.c2_c1.getWeight(), 1);
		t.checkExpect(this.c3_c1.getWeight(), 1);
		t.checkExpect(this.c4_c1.getWeight(), 8);
		t.checkExpect(this.c3_c2.getWeight(), 2);
		t.checkExpect(this.c4_c3.getWeight(), 9);
	}

	void testHeapSort(Tester t){
		this.initData();
		IComparator<Edge> cE = new CompEdges();
		ArrayUtils aU = new ArrayUtils();
		// Empty list
		ArrayList<Edge> aloe = new ArrayList<Edge>();
		ArrayList<Edge> exp = new ArrayList<Edge>();
		t.checkExpect(aU.heapsort(aloe, cE), exp);

		ArrayList<Edge> aloe1 = new ArrayList<Edge>();
		aloe1.add(this.c3_c2); // Weight: 2
		aloe1.add(this.c2_c1); // Weight: 1
		ArrayList<Edge> exp1 = new ArrayList<Edge>();
		exp1.add(this.c2_c1);
		exp1.add(this.c3_c2);
		t.checkExpect(aU.heapsort(aloe1, cE), exp1);

		ArrayList<Edge> aloe2 = new ArrayList<Edge>();
		aloe2.add(this.c5_c1); // Weight:  5
		aloe2.add(this.c5_c2); // Weight:  7
		aloe2.add(this.c5_c3); // Weight:  3
		aloe2.add(this.c5_c4); // Weight: 12
		ArrayList<Edge> exp2 = new ArrayList<Edge>();
		exp2.add(this.c5_c3); // Weight:  3
		exp2.add(this.c5_c1); // Weight:  5
		exp2.add(this.c5_c2); // Weight:  7
		exp2.add(this.c5_c4); // Weight: 12
		t.checkExpect(aU.heapsort(aloe2, cE), exp2);

		ArrayList<Edge> aloe3 = new ArrayList<Edge>();
		aloe3.add(this.c4_c1); // Weight:  8
		aloe3.add(this.c4_c2); // Weight:  1
		aloe3.add(this.c4_c3); // Weight:  9
		ArrayList<Edge> exp3 = new ArrayList<Edge>();
		exp3.add(this.c4_c2); // Weight:  1
		exp3.add(this.c4_c1); // Weight:  8
		exp3.add(this.c4_c3); // Weight:  9
		t.checkExpect(aU.heapsort(aloe3, cE), exp3);
	}

	// Union/Find tests
	// testing the find method
	void testFind(Tester t){
		initData();
		UtilityMaze uM = new UtilityMaze();
		HashMap<String, String> reps = new HashMap<String, String>();
		// Intializate all the reps, pointing to themself because they are not connected to any other 
		reps.put("A", "A");
		reps.put("B", "B");
		reps.put("C", "C");
		reps.put("D", "D");
		reps.put("E", "E");
		reps.put("F", "F");

		t.checkExpect(uM.find(reps, "A"), "A");
		t.checkExpect(uM.find(reps, "B"), "B");
		t.checkExpect(uM.find(reps, "C"), "C");
		t.checkExpect(uM.find(reps, "D"), "D");
		t.checkExpect(uM.find(reps, "E"), "E");
		t.checkExpect(uM.find(reps, "F"), "F");

		HashMap<String, String> reps1 = new HashMap<String, String>();
		// Intializate all the reps1, pointing to themself because they are not connected to any other 
		reps1.put("A", "A");
		// Linking B -> A
		reps1.put("B", "A");
		// Linking C -> E
		reps1.put("C", "E");
		// Linking D -> E
		reps1.put("D", "E");
		reps1.put("E", "E");
		reps1.put("F", "F");

		t.checkExpect(uM.find(reps1, "A"), "A");
		t.checkExpect(uM.find(reps1, "B"), "A");
		t.checkExpect(uM.find(reps1, "C"), "E");
		t.checkExpect(uM.find(reps1, "D"), "E");
		t.checkExpect(uM.find(reps1, "E"), "E");
		t.checkExpect(uM.find(reps1, "F"), "F");

		HashMap<String, String> reps2 = new HashMap<String, String>();
		// Intializate all the reps2, pointing to themself because they are not connected to any other 

		reps2.put("A", "E");  // Linking A -> E
		reps2.put("B", "A");
		reps2.put("C", "E");
		reps2.put("D", "E");
		reps2.put("E", "E");
		reps2.put("F", "E"); // Linking F -> D that points -> E

		t.checkExpect(uM.find(reps2, "A"), "E");
		t.checkExpect(uM.find(reps2, "B"), "E");
		t.checkExpect(uM.find(reps2, "C"), "E");
		t.checkExpect(uM.find(reps2, "D"), "E");
		t.checkExpect(uM.find(reps2, "E"), "E");
		t.checkExpect(uM.find(reps2, "F"), "E");
	}

	// Test Union
	void testUnion(Tester t){
		HashMap<String, String> reps = new HashMap<String, String>();
		UtilityMaze uM = new UtilityMaze();
		// INtializate all the reps, pointing to themself because they are not connected to any other 
		reps.put("A", "A");
		reps.put("B", "B");
		reps.put("C", "C");
		reps.put("D", "D");
		reps.put("E", "E");
		reps.put("F", "F");

		uM.union(reps, "C", "E");
		t.checkExpect(reps.get("C"), "E");

		uM.union(reps, "D", "E");
		t.checkExpect(reps.get("D"), "E");

		uM.union(reps, "B", "A");
		t.checkExpect(reps.get("B"), "A");

		uM.union(reps, "B", "E");
		t.checkExpect(reps.get("B"), "E");		

		uM.union(reps, "F", "D");
		t.checkExpect(reps.get("F"), "D");
	
	}

	// Test Union/Find together
	void testUnionAndFind(Tester t){
		HashMap<String, String> reps = new HashMap<String, String>();
		UtilityMaze uM = new UtilityMaze();
		// INtializate all the reps, pointing to themself because they are not connected to any other 
		reps.put("A", "A");
		reps.put("B", "B");
		reps.put("C", "C");
		reps.put("D", "D");
		reps.put("E", "E");
		reps.put("F", "F");

		// Union beetween C linking -> E
	  // A     B     D     E     F
	  //                   ^
	  //                   |
	  //                   C
		uM.union(reps, 
			uM.find(reps, "C"), 
			uM.find(reps, "E"));
		t.checkExpect(uM.find(reps, "C"), "E");
		t.checkExpect(uM.find(reps, "E"), "E");
		// Union beetween (D linking -> C)
		// C is linking to E then, D should link to E too.
		// Union beetween C linking -> E
	  // A     B     E     F
	  //             ^
	  //            / \
	  //           C   D
		uM.union(reps,
			uM.find(reps, "D"),
			uM.find(reps, "E"));
		t.checkExpect(uM.find(reps, "D"), "E");
		t.checkExpect(uM.find(reps, "C"), "E");
		t.checkExpect(uM.find(reps, "E"), "E");
		// Union beetween (B linking -> A)
		/*
		A     E     F
		^     ^
		|    / \
		B   C   D

		*/
		uM.union(reps,
			uM.find(reps, "B"),
			uM.find(reps, "A"));
		t.checkExpect(uM.find(reps, "B"), "A");
		t.checkExpect(uM.find(reps, "A"), "A");

		/*
			 E     F
			 ^
			/|\
		 A C D
		 ^
		 |
		 B
		*/
		// Union beetween (B linking -> E)
		// B is pointing to A
		// Then A will be linked to E
		uM.union(reps,
			uM.find(reps, "B"),
			uM.find(reps, "E"));
		t.checkExpect(uM.find(reps, "A"), "E");
		t.checkExpect(uM.find(reps, "B"), "E");		
		t.checkExpect(uM.find(reps, "C"), "E");		
		t.checkExpect(uM.find(reps, "D"), "E");		
		t.checkExpect(uM.find(reps, "F"), "F");		
		/*
			 E
			 ^
			/|\
		 A C D
		 ^   ^
		 |   |
		 B   F
		*/
		// Union beetween (F linking -> D)
		// B is pointing to E
		// Then F will be linked to E
		uM.union(reps,
			uM.find(reps, "F"),
			uM.find(reps, "D"));
		t.checkExpect(uM.find(reps, "F"), "E");
	}

}


class ExamplesMazeDimension{
	MazeDimension mazeDs1;
	MazeDimension mazeDs2;
	MazeDimension mazeDs3;

	void initData(){
		// Using default values (16, 16, 256)
		this.mazeDs1 = new MazeDimension();
		// Using custom values 
		this.mazeDs2 = new MazeDimension(0, 0);
		this.mazeDs3 = new MazeDimension(240, 240);
	}

	void testGetWidth(Tester t){
		this.initData();
		t.checkExpect( this.mazeDs1.getWidth(),  16);
		t.checkExpect( this.mazeDs2.getWidth(), 0);
		t.checkExpect( this.mazeDs3.getWidth(), 240);
	}

	void testGetHeight(Tester t){
		this.initData();
		t.checkExpect(this.mazeDs1.getHeight(),  16);
		t.checkExpect(this.mazeDs2.getHeight(), 0);
		t.checkExpect(this.mazeDs3.getHeight(), 240);
	}

	void testGetSize(Tester t){
		this.initData();
		t.checkExpect(  this.mazeDs1.getSize(), 256);
		t.checkExpect(  this.mazeDs2.getSize(), 0);
		t.checkExpect(  this.mazeDs3.getSize(), 57600);
	}
}

class ExamplesMazeWorld{
  void testMazeWorld(Tester t){
		MazeDimension mazeDs = new MazeDimension(16, 16);
    MazeWorld g = new MazeWorld(mazeDs);
    g.bigBang(MazeWorld.BOARD_SIZE, MazeWorld.BOARD_SIZE);
  }
}
