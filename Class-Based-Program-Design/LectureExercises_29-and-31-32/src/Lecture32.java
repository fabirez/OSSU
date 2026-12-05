/* Do Now!
 *	A ---30--- B ---50--- F
 *	 \      / |         /
 *	 50  35  40       50
 *	  \/     |       /
 *	  E -15- C -25- D
	* List the edges (e.g., AB,BF,EC etc) of three different spanning trees for this graph.
	* Find a minimum spanning tree for this graph.
	* How can you be confident that it’s actually minimal?
	* What strategy did you use to pick the edges?
*/

/*
three different spanning trees for this graph.
A spanning tree, 
	is a tree that satisfy the requirments "starting from one node, we can go to each one in the tree no matter what."

1.  A-B-F-D-C-E

2.  A-E-C-D-F-B

3.  A-E-B-F-D-C

A minimum spanning tree
	a tree where we prefer the path with less weight

	Let's tart from the most cheapest one and try to avoid the most expensive one!
	I choosed to do A-B since the only way we have to go in B afrer E-C it's the most expensive (50)
		instead A-B is cheaper (30), we can still use E-C (15) the most cheapest and go in E in the most 
		cheapest way B-E (35)

	A-B (30) B-E (35) E-C (15) C-D (25) D-F (50)

	I think we could also try a bruteforce and compare them.
*/

/* Do Now!
 * One possible minimum spanning tree for this graph are the edges AB,BE,BF,EC,CD. Let’s see how to compute that.
 * Suppose we want to construct a spanning tree; what edge should we start with? Why?
*/

// > If for spanning tree we mean a tree that has one possible way to go from one node to another and any node
// > can be reachable no matters where we start from, it's okay to start with a random one!

// > If we have in mind also the chepaest weight, then the most cheapest (E-C)

/*Do Now!
 * Which edge should we select next?
*/

// > C-D (25), The next cheapest edge.

/* Do Now!
 * Which edge comes next? Why?
*/

// > B-A (30), The next cheapest edge

/*Do Now! 
 * How many edges must there be in a spanning tree,
 *	in terms of the total number V of vertices and E of edges in the overall graph?
 * Why? 
 * Prove it.
*/

// >  We can have V - 1, edges in the the spanning tree.


/*Do Now!
 * What data structure do we have that’s really efficient at adding items and keeping track of the minimum (or maximum) item among them?
*/

// > Priority queue

/*Exercise
 * From the description above, try implementing Prim’s algorithm yourself.
*/

import java.util.HashMap;
import java.util.ArrayList;
import tester.*;

class Vertex1 {
  ArrayList<Edge1> outEdge1s;
	// Name of this vertex
	String name;
	Vertex1(ArrayList<Edge1> outEdge1s){ this.outEdge1s = outEdge1s; }
	Vertex1(){ this.outEdge1s = new ArrayList<Edge1>(); }
	// produce the edges of this vertex
	ArrayList<Edge1> getEdge1s() { return this.outEdge1s; }
}

class Edge1 {
  Vertex1 from, to;
  int weight;

	Edge1(Vertex1 from, Vertex1 to, int weight){
		this.from   = from;
		this.to     = to;
		this.weight = weight;
	}

	// produce the weight of this edge (from-to)
	int getWeight() { return this.weight; }
	// produce the to of this edge.
	Vertex1 getTo() { return this.to; }
	// produce the from of this edge.
	Vertex1 getFrom() { return this.from; }
}

class Graph1 { 
	ArrayList<Vertex1> vertices; 
	Graph1(ArrayList<Vertex1> vertices){ this.vertices = vertices; }
	// produce the vertices of this graph
	ArrayList<Vertex1> getVertices() { return this.vertices; }
}

// [M]inimum [S]panning [T]rees Utility
class MSTUtility{

	// produce the most cheapest edges from a given graph
	ArrayList<Edge1> minimumPrim(Graph1 g){
		// All the vertices as a key, and with a value:
		//	- false: unconneted
		//	- true: connected
		HashMap<Vertex1, Boolean> hashVertices = new HashMap<Vertex1, Boolean>();
		// All the existing vertices in the given graph
		ArrayList<Vertex1> vertices = g.getVertices();
		// All the existing edges in the given graph
		ArrayList<Edge1> edges = new ArrayList<Edge1>();
		// Setting the vertices with a value false that means unconneteed.
		// Getting all the edges in the given graph from each vertex
		for(Vertex1 v: vertices){ 
			hashVertices.put(v, false); 
			ArrayList<Edge1> allEdge1s = v.getEdge1s();
			// Setting all the available edge of this graph!
			for(Edge1 e: allEdge1s){ edges.add(e); }
		}

		// start with a random edge 
		Edge1 cheapestEdge1 = edges.get(0);
		// get most cheapest edge in the graph
		for(Edge1 e: edges){
			// get the so far cheapest weight edge
			int weightCE   = cheapestEdge1.getWeight();
			// get the current edge weight
			int weightCurr = e.getWeight();
			// If the curr edge has the weight < thant the cheapest so far, then replace it.
			if(weightCurr < weightCE){ cheapestEdge1 = e; }
		}

		// get the new edges from the "to" of the vertex.
		Vertex1 v = cheapestEdge1.getTo();

		// get the edges 
		ArrayList<Edge1> newCandidates  = v.getEdge1s();
		
		// best candindate (cheapest) from the existing Vertex1 in the graph.
		PriorityQueue<Edge1> frontier = new PriorityQueue<Edge1>(new CompWeightEdge());

		// final edges
		ArrayList<Edge1> res = new ArrayList<Edge1>();

		// 
		while(!frontier.isEmpty()){ 
			// get the most cheapest available edge
			Edge1 e   = frontier.remove();
			// get the verex TO 
			Vertex1 vTO = e.getTo();
			// Sign the curr vertex as connected 
			hashVertices.put(vTO, true);
			// get the new edges from the vertex
			ArrayList<Edge1> newEdge1s = vTO.getEdge1s();
			// Add this edge to the res
			res.add(e);

			for(Edge1 ne: newEdge1s){

				// Get the final vertex "destination" from this new edge
				Vertex1 currV = ne.getTo();

				if(hashVertices.get(currV)){
					// if those new edges go in the direction of a vertex that we already know, then do nothing!
				}else{
					// Otherwise add it to the frontier
					frontier.add(ne, ne.getWeight());
				}

			}

		}

		return res;

	}
}


class ExamplesGraph1{

	// Vertices
	Vertex1 a;
	Vertex1 b;
	Vertex1 c;
	Vertex1 d;
	Vertex1 e;
	Vertex1 f;
	Vertex1 g;

	// Edge1s 
	Edge1 a_b;
	Edge1 a_c;
	Edge1 a_d;

	Edge1 b_a;
	Edge1 b_c;
	Edge1 b_e;

	Edge1 c_a;
	Edge1 c_b;
	Edge1 c_e;
	Edge1 c_d;
	Edge1 c_f;

	Edge1 d_a;
	Edge1 d_c;
	Edge1 d_e;
	Edge1 d_f;
	Edge1 d_g;

	Edge1 e_b;
	Edge1 e_c;
	Edge1 e_d;

	Edge1 f_c;
	Edge1 f_d;
	Edge1 f_g;
	
	Edge1 g_d;
	Edge1 g_f;

	// Graph1
	Graph1 g1;

 // Utility
 MSTUtility uMTS;

	void initData(){
		this.a = new Vertex1();
		this.a.name = "A";
		this.b = new Vertex1();
		this.b.name = "B";
		this.c = new Vertex1();
		this.c.name = "C";
		this.d = new Vertex1();
		this.d.name = "D";
		this.e = new Vertex1();
		this.e.name = "E";
		this.f = new Vertex1();
		this.f.name = "F";
		this.g = new Vertex1();
		this.g.name = "G";

		this.a_b = new Edge1(this.a, this.b, 1);
		this.a_c = new Edge1(this.a, this.c, 2);
		this.a_d = new Edge1(this.a, this.d, 1);
		this.a.outEdge1s = new ArrayList<Edge1>();
		this.a.outEdge1s.add(this.a_b); this.a.outEdge1s.add(this.a_c); this.a.outEdge1s.add(this.a_d);

		this.b_a = new Edge1(this.b, this.a, 1);
		this.b_c = new Edge1(this.b, this.c, 3);
		this.b_e = new Edge1(this.b, this.e, 2);
		this.b.outEdge1s = new ArrayList<Edge1>();
		this.b.outEdge1s.add(this.b_a);
		this.b.outEdge1s.add(this.b_c);
		this.b.outEdge1s.add(this.b_e);

		this.c_a = new Edge1(this.c, this.a, 2);
		this.c_b = new Edge1(this.c, this.b, 3);
		this.c_e = new Edge1(this.c, this.e, 2);
		this.c_d = new Edge1(this.c, this.d, 4);
		this.c_f = new Edge1(this.c, this.f, 5);
		this.c.outEdge1s = new ArrayList<Edge1>();
		this.c.outEdge1s.add(this.c_a);
		this.c.outEdge1s.add(this.c_b);
		this.c.outEdge1s.add(this.c_e);
		this.c.outEdge1s.add(this.c_d);
		this.c.outEdge1s.add(this.c_f);

		this.d_a = new Edge1(this.d, this.a, 1);
		this.d_c = new Edge1(this.d, this.c, 4);
		this.d_e = new Edge1(this.d, this.e, 2);
		this.d_f = new Edge1(this.d, this.f, 2);
		this.d_g = new Edge1(this.d, this.g, 2);
		this.d.outEdge1s = new ArrayList<Edge1>();
		this.d.outEdge1s.add(this.d_a);
		this.d.outEdge1s.add(this.d_c);
		this.d.outEdge1s.add(this.d_e);
		this.d.outEdge1s.add(this.d_f);
		this.d.outEdge1s.add(this.d_g);

		this.e_b = new Edge1(this.e, this.b, 2);
		this.e_c = new Edge1(this.e, this.c, 2);
		this.e_d = new Edge1(this.e, this.d, 2);
		this.e.outEdge1s = new ArrayList<Edge1>();
		this.e.outEdge1s.add(this.e_b);
		this.e.outEdge1s.add(this.e_c);
		this.e.outEdge1s.add(this.e_d);

		this.f_c = new Edge1(this.f, this.c, 5);
		this.f_d = new Edge1(this.f, this.d, 2);
		this.f_g = new Edge1(this.f, this.g, 2);
		this.f.outEdge1s = new ArrayList<Edge1>();
		this.f.outEdge1s.add(this.f_c);
		this.f.outEdge1s.add(this.f_d);
		this.f.outEdge1s.add(this.f_g);

		this.g_d = new Edge1(this.g, this.d, 2);
		this.g_f = new Edge1(this.g, this.f, 2);
		this.g.outEdge1s = new ArrayList<Edge1>();
		this.g.outEdge1s.add(this.g_d);
		this.g.outEdge1s.add(this.g_f);

		ArrayList<Vertex1> allVertices = new ArrayList<Vertex1>();
		allVertices.add(this.a);
		allVertices.add(this.b);
		allVertices.add(this.c);
		allVertices.add(this.d);
		allVertices.add(this.e);
		allVertices.add(this.f);
		allVertices.add(this.g);
		
		/* Graph1
		* A --1-- D  
		* | \   / | \____2_____
		*	|  2 4	|            \
		*	1  C --	5 -- 2 -- F -- G  // NOTE: E -> D (5), C -> F (2) C has nothing to do with that 5.
		*	| 3 2 	|
		*	|/   \	|
		*	B---2---E
		*	*/
		this.g1 = new Graph1(allVertices);

		// Extra, for testing
		this.uMTS = new MSTUtility();
	}

	void testMinimumPrim(Tester t){
		this.initData();
		
		ArrayList<Edge1> exp = new ArrayList<Edge1>();
		t.checkExpect(this.uMTS.minimumPrim(this.g1), exp);
	}
	
}


