/*
 * - [x] Part 1:  
 *   - [x] Construct and display random mazes graphically using Kruskal’s algorithm and Union/Find (below). 
 *   - [x] When running the program the output should look similar to the first picture above.
 * - [x] Part 2:
 *   - [x] Display the maze graphically and animate the search for the path.
 *   - [x] Allow the user to choose one of two algorithms for finding the path:
 *				Breadth-First Search or Depth-First Search.
 *					If the user presses the ’B’ key, the maze will be solved via BFS,
 *					if the user presses the ’D’ key, the maze will be solved via DFS.
 *   - [x] Display the solution path connecting the start and end, once it’s found
*/

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import tester.*;
import javalib.impworld.*;
import java.awt.Color;
import javalib.worldimages.*;


class Graph{
	ArrayList<Cell> outCell;
	Graph(ArrayList<Cell> outCell){ this.outCell = outCell; }
	ArrayList<Cell> getAllCell(){ return this.outCell; }
}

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
	Color color = MazeWorld.CELL_CLR;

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

	Cell(int x, int y, int w, int h, ArrayList<Edge> outEdges, String name, Color color){ 
		if(outEdges.size() > 4){ throw new IllegalArgumentException("Cell cannot have more than 4 edges."); }
		this.x = x;
		this.y = y;
		this.w = w;
		this.h = h;
		this.outEdges=outEdges; 
		this.name=name; 
		this.color = color;
	}

	Cell(){ this.outEdges=new ArrayList<Edge>(); }

	// produce all the edges out from this node.
	ArrayList<Edge> getOutEdges(){ return this.outEdges; }

	// return a rectangle image that represent this cell
  public WorldImage draw(){ return new RectangleImage(this.w, this.h, OutlineMode.SOLID, this.color); }

  // draws this Cell on the background at x, y and
  void drawAt(int col, int row, WorldScene s) { s.placeImageXY(this.draw(), col + this.w / 2, row + this.h / 2); }

  // draws the edges (Wall) from this Cell on the background
  public void drawEdges(WorldScene s){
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
			//	top
			if(this.y == 0){ new UtilityMaze().drawWallTop(this.w, this.h, this.x, this.y, s); }
			//	left
			if(this.x == 0){ new UtilityMaze().drawWallLeft(this.w, this.h, this.x, this.y, s); }
		
		// Draw the walls
		if(flagBottm){ new UtilityMaze().drawWallBot(this.w, this.h, this.x, this.y, s); }
		if(flagRight){ new UtilityMaze().drawWallRight(this.w, this.h, this.x, this.y, s); }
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


// Utility maze contains:
//	- the Union/Find methods 
//	- how to draw the walls
class UtilityMaze{
	static Color COLOR_WALL = Color.BLACK;

	// To find a representative:
	// if a node name maps to itself, then it is the representative; 
	// return the rapresentive of the given vertex name 
	// ASSUME: the vertex name can be used as identifier.
	<T> T find(HashMap<T, T> representatives, T vertexName){
		/* Recursive Way
		* if a node name maps to itself, then it is the representative; 
		* if(representatives.get(vertexName).equals(vertexName)){
		* 	return vertexName;
		* }else{
		* 	// otherwise, “follow the links” 
		* 	return this.find(representatives, representatives.get(vertexName));
		* }
		*/

		while(!representatives.get(vertexName).equals(vertexName)){
			vertexName = representatives.get(vertexName);
		}
		return vertexName;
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
			new RectangleImage(1, h, OutlineMode.SOLID, COLOR_WALL),
			// Chooose where on x draw it
			col + w,  // Right (with vertical line)
			// Chooose where on y draw it
			row + centerY
		);
	}

  // Draws the Wall left on the given cell
	void drawWallLeft(int w, int h, int col, int row, WorldScene s){
		int centerY = h / 2;
		s.placeImageXY(
			// Draw the line that represent the wall between the Cells
			// Vertical Line |
			new RectangleImage(1, h, OutlineMode.SOLID, COLOR_WALL),
			// Chooose where on x draw it
			col + 0,  // Right (with vertical line)
			// Chooose where on y draw it
			row + centerY
		);
	}


  // Draws the Wall bottom on the given cell
	void drawWallBot(int w, int h, int col, int row, WorldScene s){
		int centerX = w / 2;
		s.placeImageXY(
			// Draw the entire line
			// Horizontal Line -
			new RectangleImage(w, 1, OutlineMode.SOLID, COLOR_WALL),
			// Choose where on x draw it
			col + centerX,
			// Choose where on y draw it
			row + h // Bottom (with horizontal line)
		);
	}

  // Draws the Wall top on the given cell
	void drawWallTop(int w, int h, int col, int row, WorldScene s){
		int centerX = w / 2;
		s.placeImageXY(
			// Draw the entire line
			// Horizontal Line -
			new RectangleImage(w, 1, OutlineMode.SOLID, COLOR_WALL),
			// Choose where on x draw it
			col + centerX,
			// Choose where on y draw it
			row + 0 // Bottom (with horizontal line)
		);
	}

}


class MazeDimension{
	// default width
	static int MAZE_WIDTH = 16;
	// default height
	static int MAZE_HEIGHT = 16;
	// default size
	static int MAZE_SIZE = MazeDimension.MAZE_WIDTH * MazeDimension.MAZE_HEIGHT;
	// width of the maze
	int  mazeWidth = MazeDimension.MAZE_WIDTH;
	// height of the maze
	int mazeHeight = MazeDimension.MAZE_HEIGHT;
	// size of the maze
	int   mazeSize = MAZE_SIZE;

	
	MazeDimension(){}
	MazeDimension(int mazeWidth, int mazeHeight){
		if(mazeWidth <= 0 || mazeHeight <= 0) {
			new MazeDimension();
			return;
		}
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
	static int BOARD_SIZE = 900;
	// Default color of the cells
	static Color CELL_CLR = Color.GRAY;
	// Default color of the initial cell (top-left)
	static Color INIT_CLR = Color.GREEN;
	// Default color of the last cell  (btm-right)
	static Color END_CLR = Color.MAGENTA;
	// Utilities for maze 
	static UtilityMaze UM = new UtilityMaze();
	// contains all the info about the size, width and height.
	MazeDimension mazeDimension; 
	// collection used for the worklist inside the search (bfs, dfs)
	ICollection<Cell> worklist;
	// All the cells that we already saw, find the cheapest path
	HashMap<Cell, Boolean> alreadySeen;
	// Record where this edges come from, for backtracking later
	HashMap<String, Edge> cameFromEdge;
	// State of the maze "idle", "running"
	String mazeState = "idle";
	

  // The whole maze
  ArrayList<ArrayList<Cell>> board;
	MazeWorld(MazeDimension mazeDimension){ 
		this.mazeDimension = mazeDimension; 
		this.board = this.generateBoard();
	}
	// Uses the default value
	MazeWorld(){ 
		this.mazeDimension = new MazeDimension(); 
		this.board = this.generateBoard();
	}

  // draws the game
  public WorldScene makeScene() { 
		//d imension of the row
		int rows = this.mazeDimension.getWidth(); 
		//dimension of the col
		int cols = this.mazeDimension.getHeight();
		int csz = Math.max(1, Math.min(BOARD_SIZE / cols, BOARD_SIZE / rows));
		int  sceneWidth = rows * csz;
		int sceneHeight = cols * csz;
		WorldScene scene = new WorldScene(sceneWidth, sceneHeight);
		for(ArrayList<Cell> r: this.board)
		{
			for(Cell c: r)
			{
				c.drawAt(c.x, c.y, scene);
			}
		}

		this.drawWalls(scene);
		return scene;
  }

	// reset baord to the inital state
	// EFFECT: change the color of all the cells in the current maze to the initial one
	public void repaint(){
		for(int i = 0; i < this.board.size(); i = i + 1){
			for(int j = 0; j < this.board.get(i).size(); j++){
				Cell c = this.board.get(i).get(j);
				if(i == 0 && j == 0){ 
					// Then it's the first cell
					c.color = MazeWorld.INIT_CLR; 
				}else if(i == this.board.size() - 1 && j == this.board.get(i).size() - 1) { 
					// Then it's the last cell
					c.color = MazeWorld.END_CLR; 
				}else{
					// Then it's something between the first and last cell
					c.color = MazeWorld.CELL_CLR;
				}
			}
		}
	}

	public void onTick(){
		if(this.mazeState.equals("running")){ 
			this.search(); 
		}else{
			// Idle.	
		}
	}

	// Start the searching using bfs
	public void search(){ 
		int lastColIDX = this.mazeDimension.getHeight() - 1;
		int lastRowIDX = this.mazeDimension.getWidth() - 1;
		Cell cellBottomRight = this.board.get(lastColIDX).get(lastRowIDX);
		this.searchHelp(cellBottomRight); 
	}	

	// backtrack the whole path, that we used for finding the target
	// produce the list of vertex that we visited for finding the target.
	public ArrayList<Cell> reconstruct(Cell to){
		// Get the initial cell ( top - left )
		Cell startingCell = this.board.get(0).get(0);
		// final path, list of cells
		ArrayList<Cell> res = new ArrayList<Cell>();
		// Add the final cell
		res.add(to);
		// intialize next with from 
		Cell next = to;

		while(!next.name.equals(startingCell.name)){ 
			Edge e = this.cameFromEdge.get(next.name);
			// From where this cell comes from
			next = e.getFrom();
			// Add it to the res
			res.add(next);
		}
		return res;
	}

	public void searchHelp(Cell to){
			// Get the next cell
			Cell next = this.worklist.remove();
			if(next.equals(to)){ // Success!!!
				ArrayList<Cell> res = this.reconstruct(next);
				for(Cell c: res){ c.color = Color.BLUE; }
				this.mazeState = "idle";
				return;
			}else if(this.alreadySeen.containsKey(next)){ // Then do nothing
			}else{
				for(Edge e: next.getOutEdges()){
					if(!this.alreadySeen.containsKey(e.getTo())){ 
						// Add this new edge in the worklist
						this.worklist.add(e.to);
						// Record it
						this.cameFromEdge.put(e.getTo().name, e); 
					}
				}
				// Add this cell to alreadySeen
				this.alreadySeen.put(next, true);
				// EFFECT: Update the current cell color
				next.color = Color.CYAN;
			}
	}


	// handle key event
	// EFFECT: if the user presses 
	//	the ’B’ key, the maze will be solved via BFS,
	//	the ’D’ key, the maze will be solved via DFS.
	public void onKeyEvent(String key){
		if(key.equals("B")){ 
				this.repaint();
				this.worklist = new Queue<Cell>();
				// All the cells that we already saw, find the cheapest path
				this.alreadySeen = new HashMap<Cell, Boolean>();
				// Record where this edges come from, for backtracking later
				this.cameFromEdge = new HashMap<String, Edge>();
				Cell cellTopLeft = this.board.get(0).get(0);
				this.worklist.add(cellTopLeft);
				this.mazeState = "running";
				this.search(); 
		}
		if(key.equals("D")){ 
			this.repaint();
			this.worklist = new Stack<Cell>();
			// All the cells that we already saw, find the cheapest path
			this.alreadySeen = new HashMap<Cell, Boolean>();
			// Record where this edges come from, for backtracking later
			this.cameFromEdge = new HashMap<String, Edge>();
			Cell cellTopLeft = this.board.get(0).get(0);
			this.worklist.add(cellTopLeft);
			this.mazeState = "running";
			this.search(); 
		}
	}


	// draw the walls 
	public void drawWalls(WorldScene s){
		for(ArrayList<Cell> row: this.board){
			for(Cell c: row){ c.drawEdges(s); }
		}
	}

	
	// generate the board (maze) 
	ArrayList<ArrayList<Cell>> generateBoard(){
		ArrayList<ArrayList<Cell>> board = new ArrayList<ArrayList<Cell>>();
		ArrayList<Cell> row = new ArrayList<Cell>();
		// dimesion of the board (col * row)
		int s = this.mazeDimension.getSize();
		//d imension of the row
		int r = this.mazeDimension.getWidth(); 
		//dimension of the col
		int c = this.mazeDimension.getHeight();
		// size of the cell
		int csz = Math.max(1, Math.min(BOARD_SIZE / c, BOARD_SIZE / r));

		// String: String
		HashMap<String, String> representatives = new HashMap<String, String>();
		// All the edges in the curr maze sorted by the weight
		ArrayList<Edge> aloesSorted = new ArrayList<Edge>();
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
				int x = (i % r) * csz;
				// The position y of the cell based on the col of the baard
				int y = (int) Math.floor(i / r) * csz;
				String nameCell = ("" + currChar) + countChar;
				// the color of the cell 
				Color cellColor = MazeWorld.CELL_CLR;
				// if it's the first, then change it 
				if(i == 0){ cellColor = MazeWorld.INIT_CLR; 
			  }else if(i == s - 1){ cellColor = MazeWorld.END_CLR; }
				Cell cell = new Cell(x, y, csz, csz, new ArrayList<Edge>(), nameCell, cellColor);			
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
						if(i % r == 0){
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
							Cell prevCellLeft = row.get((i % r) - 1);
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
							Cell prevCellAbove = prevRow.get(i % r); 
							Edge e = new Edge(prevCellAbove, cell, weightBottom);
							aloes.add(e);
						}
					
					}
        // When we fill fully a row in case is 14 * 14, then i +1 (because of the index) % 14 (size) it will be equal 0.
        if((i + 1) % r == 0){
          board.add(row);
          row = new ArrayList<Cell>();
        }
		}

		// Adding and sorting via heap all the edges in the aloesSorted.
		aloesSorted = new ArrayUtils().heapsort(aloes, new CompEdges());

		// until there's more than one tree
		for(int i = 0; i < aloesSorted.size(); i = i + 1){
			Edge   cheapestEdge = aloesSorted.get(i);

			Cell fromCell = cheapestEdge.getFrom();
			Cell   toCell = cheapestEdge.getTo();

			String fromCellName = cheapestEdge.getFrom().name;
			String   toCellName = cheapestEdge.getTo().name;


			if(UM.find(representatives, fromCellName).equals(UM.find(representatives, toCellName))){
				// There are already in the same group, or they will be and create a cycle.
			}else{
			// Record this edge in edgesInTree
			edgesInTree.add(cheapestEdge);
			// Add this edge to the cell 
			fromCell.getOutEdges().add(cheapestEdge);
			toCell.getOutEdges().add(new Edge(toCell, fromCell, cheapestEdge.getWeight()));
			// union them
			UM.union(representatives,
			      UM.find(representatives, fromCellName),
			      UM.find(representatives, toCellName));
			}
		}

		return board;
	}
}

class ExampleUtilityGraph{
	// Cells
	Cell A0;
	Cell B1;
	Cell C2;
	Cell D3;
	Cell E4;
	Cell F5;
	Cell G6;
	Cell H7;
	Cell I8;

	// Edges
	Edge eA0_B1;
	Edge eA0_D3;

	Edge eB1_C2;
	Edge eB1_E4;
	Edge eB1_A0;

	Edge eC2_F5;
	Edge eC2_B1;

	Edge eD3_G6;
	Edge eD3_E4;
	Edge eD3_A0;

	Edge eE4_F5;
	Edge eE4_H7;
	Edge eE4_D3;
	Edge eE4_B1;

	Edge eF5_I8;
	Edge eF5_E4;

	Edge eG6_H7;
	Edge eG6_D3;

	Edge eH7_I8;
	Edge eH7_E4;

	Edge eI8_F5;
	Edge eI8_H7;

	// Graph
	Graph g1;

	void initData(){
		this.A0 = new Cell();
		this.A0.name = "A0";

		this.B1 = new Cell();
		this.B1.name = "B1";

		this.C2 = new Cell();
		this.C2.name = "C2";

		this.D3 = new Cell();
		this.D3.name = "D3";

		this.E4 = new Cell();
		this.E4.name = "E4";

		this.F5 = new Cell();
		this.F5.name = "F5";

		this.G6 = new Cell();
		this.G6.name = "G6";

		this.H7 = new Cell();
		this.H7.name = "H7";

		this.I8 = new Cell();
		this.I8.name = "I8";

		this.eA0_B1 = new Edge(this.A0, this.B1, 0);
		this.eA0_D3 = new Edge(this.A0, this.D3, 0);

		this.eB1_C2 = new Edge(this.B1, this.C2, 0);
		this.eB1_E4 = new Edge(this.B1, this.E4, 0);
		// this.eB1_A0 = new Edge(this.B1, this.A0, 0);

		this.eC2_F5 = new Edge(this.C2, this.F5, 0);
		this.eC2_B1 = new Edge(this.C2, this.B1, 0);

		this.eD3_G6 = new Edge(this.D3, this.G6, 0);
		this.eD3_E4 = new Edge(this.D3, this.E4, 0);
		this.eD3_A0 = new Edge(this.D3, this.A0, 0);

		this.eE4_F5 = new Edge(this.E4, this.F5, 0);
		this.eE4_H7 = new Edge(this.E4, this.H7, 0);
		this.eE4_D3 = new Edge(this.E4, this.D3, 0);
		this.eE4_B1 = new Edge(this.E4, this.B1, 0);

		this.eF5_I8 = new Edge(this.F5, this.I8, 0);
		this.eF5_E4 = new Edge(this.F5, this.E4, 0);

		this.eG6_H7 = new Edge(this.G6, this.H7, 0);
		this.eG6_D3 = new Edge(this.G6, this.D3, 0);

		this.eH7_I8 = new Edge(this.H7, this.I8, 0);
		this.eH7_E4 = new Edge(this.H7, this.E4, 0);

		this.eI8_F5 = new Edge(this.I8, this.F5, 0);
		this.eI8_H7 = new Edge(this.I8, this.H7, 0);

		ArrayList<Cell> aloc = new ArrayList<Cell>();
		aloc.add(this.A0);
		aloc.add(this.B1);
		aloc.add(this.C2);
		aloc.add(this.D3);
		aloc.add(this.E4);
		aloc.add(this.F5);
		aloc.add(this.G6);
		aloc.add(this.H7);
		aloc.add(this.I8);
		this.g1 = new Graph(aloc);
	}


	void testReconstruct(Tester t){
		this.initData();
		Cell target = this.I8;
		MazeWorld g = new MazeWorld();
		HashMap<String, Edge> cameFromEdge = new HashMap<String, Edge>();
		cameFromEdge.put("I8", this.eF5_I8);
		cameFromEdge.put("F5", this.eE4_F5);
		cameFromEdge.put("E4", this.eB1_E4);
		cameFromEdge.put("B1", this.eA0_B1);
		g.cameFromEdge = cameFromEdge;
		ArrayList<Cell> exp = new ArrayList<Cell>();
		exp.add(this.I8);
		exp.add(this.F5);
		exp.add(this.E4);
		exp.add(this.B1);
		exp.add(this.A0);
		t.checkExpect(g.reconstruct(target), exp);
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
		t.checkExpect( this.mazeDs2.getWidth(),  16);
		t.checkExpect( this.mazeDs3.getWidth(), 240);
	}

	void testGetHeight(Tester t){
		this.initData();
		t.checkExpect(this.mazeDs1.getHeight(),  16);
		t.checkExpect(this.mazeDs2.getHeight(),  16);
		t.checkExpect(this.mazeDs3.getHeight(), 240);
	}

	void testGetSize(Tester t){
		this.initData();
		t.checkExpect(  this.mazeDs1.getSize(), 256);
		t.checkExpect(  this.mazeDs2.getSize(), 256);
		t.checkExpect(  this.mazeDs3.getSize(), 57600);
	}
}

class ExamplesMazeWorld{
  void testMazeWorld(Tester t){

		MazeDimension mazeDs = new MazeDimension(30, 30);
		MazeWorld g = new MazeWorld(mazeDs);

		int rows =  mazeDs.getWidth();
		int cols =  mazeDs.getHeight();

		int csz = Math.max(1, Math.min(MazeWorld.BOARD_SIZE / cols, MazeWorld.BOARD_SIZE / rows));

		int  sceneWidth = rows * csz;
		int sceneHeight = cols * csz;

		g.bigBang(sceneWidth, sceneHeight, 0.001);
  }
}
