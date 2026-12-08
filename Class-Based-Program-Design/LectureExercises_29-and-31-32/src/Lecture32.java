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

/*Exercise 
 * Work through the code above, for the running example graph, and determine what the resulting tree would be.
*/

// A-B A-D B-E E-C D-F F-G

/*Do Now!
 * Why do we add BA to the frontier?
 * Why do we add EA, when AE is already in the frontier? Why add EB?
*/

// > This doens't looks good, and we are only adding the source (from) not the to in the HashMap connected.

/*Do Now!
 * At several points, we added edges to the frontier that had duplicate edge weights.
 * Does it matter which of those edges we take to use in our spanning tree (assuming they don’t create any cycles)?
*/

// > No.

/*Exercise
 * Prove that this algorithm actually works.
 * Use a variant of the reasoning above (about why the globally minimum edge should be used)
 * to argue that whenever we connect a new vertex to the growing tree,
 * we could not possibly have produced a better path to get there, and therefore the tree is indeed minimal so far.
*/

/*Exercise
 * Produce a big-O worst-case runtime analysis for Prim’s algorithm.
*/


/*Do Now!
 * Brainstorm some ideas for how to keep track of this information. 
 * How can we tell apart two distinct trees?
*/

// >  We need to have a key, for sure, that acts as a id.
// >  An HashMap can works here!

/*Do Now!
 * Careful!
 * Why must we union the representatives of two nodes, and not the nodes themselves?
*/

// > Beacuse, it's what make the group, "island".
// > If we have a spanning tree that looks like this:
// > A < - B
// > ^
// > |
// > C
// > And if we need to merge the "island" that A has, we can easily connect that with the new 
// > reapresentive of another node
// > Z
// > ^
// > |
// > A < - B
// > ^
// > |
// > C
// > Now everythin "in" A and A itself are rapresent by Z.


/*Do Now! 
 * Again, why must we only ever union two representatives, and not two arbitrary nodes?
*/

// > It's the same as above

import java.util.HashMap;
import java.util.ArrayList;
import tester.*;

class Vertex1 {
  ArrayList<Edge1> outEdges;
	// Name of this vertex
	String name;
	Vertex1(ArrayList<Edge1> outEdges){ this.outEdges = outEdges; }
	Vertex1(){ this.outEdges = new ArrayList<Edge1>(); }
	// produce the edges of this vertex
	ArrayList<Edge1> getEdges() { return this.outEdges; }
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

	// produce the cheapest edge from the given edges
	// ASSUME: the given edges length >= 1
	Edge1 getCheapestEdge(ArrayList<Edge1> edges){
		// start with a random edge 
		Edge1 cheapestEdge = edges.get(0);
		// get most cheapest edge in the graph
		for(Edge1 e: edges){
			// get the so far cheapest weight edge
			int weightCE   = cheapestEdge.getWeight();
			// get the current edge weight
			int weightCurr = e.getWeight();
			// If the curr edge has the weight < thant the cheapest so far, then replace it.
			if(weightCurr < weightCE){ cheapestEdge = e; }
		}
		return cheapestEdge;
	}

	// produce the total weight of the given list of edges
	int getTotalWeight(ArrayList<Edge1> edges){
		int totalWeight = 0;
		for(Edge1 edge: edges){ totalWeight = totalWeight + edge.getWeight(); }
		return totalWeight;
	}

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
			ArrayList<Edge1> allEdges = v.getEdges();
			// Setting all the available edge of this graph!
			for(Edge1 e: allEdges){ edges.add(e); }
		}

		Edge1 cheapestEdge = getCheapestEdge(edges);
		// get the new edges from the "to" of the vertex.
		Vertex1 vF = cheapestEdge.getFrom();
		// get the new edges from the "to" of the vertex.
		Vertex1 vT = cheapestEdge.getTo();

		// get the edges 
		ArrayList<Edge1> newCandidatesFrom = vF.getEdges();
		ArrayList<Edge1> newCandidatesTo   = vT.getEdges();
		
		// best candindate (cheapest) from the existing Vertex1 in the graph.
		PriorityQueue<Edge1> frontier = new PriorityQueue<Edge1>(new CompWeightEdge());

		for(Edge1 nc: newCandidatesFrom){ frontier.add(nc, nc.getWeight()); }
		for(Edge1 nc:   newCandidatesTo){ frontier.add(nc, nc.getWeight()); }

		// final edges
		ArrayList<Edge1> res = new ArrayList<Edge1>();

		// Add the initial vertex "from" by the most cheapest edge 
		hashVertices.put(vF, true);
		// Add the initial vertex "to" by the most cheapest edge 
		hashVertices.put(vT, true);
		// Add cheapest edge to the final list
		res.add(cheapestEdge);

		// create the list of all the cheapest edge in the edges
		while(!frontier.isEmpty()){ 
			// get the most cheapest available edge
			Edge1 e     = frontier.remove();
			// get the vertex TO 
      Vertex1 vTO = e.getTo();
      
      if(hashVertices.get(vTO)) {
      // If where we are going, 
      // Is a vertex that is providing other paths, 
      // then we already have a way to go there (cycle)
      }else {
      // get the new edges from the vertex
      ArrayList<Edge1> newEdges = vTO.getEdges();
			
			// get the vertex FROM 
			Vertex1 vFROM = e.getFrom();
			// Sign the vertex where this edges come FROM as connected 
			hashVertices.put(vFROM, true);
			// Sign the vertex where this edges goes TO as connected 
			hashVertices.put(vTO, true);
			// Add this edge to the res
			res.add(e);

			for(Edge1 ne: newEdges){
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

	// Edges 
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
		this.a.outEdges = new ArrayList<Edge1>();
		this.a.outEdges.add(this.a_b); this.a.outEdges.add(this.a_c); this.a.outEdges.add(this.a_d);

		this.b_a = new Edge1(this.b, this.a, 1);
		this.b_c = new Edge1(this.b, this.c, 3);
		this.b_e = new Edge1(this.b, this.e, 2);
		this.b.outEdges = new ArrayList<Edge1>();
		this.b.outEdges.add(this.b_a);
		this.b.outEdges.add(this.b_c);
		this.b.outEdges.add(this.b_e);

		this.c_a = new Edge1(this.c, this.a, 2);
		this.c_b = new Edge1(this.c, this.b, 3);
		this.c_e = new Edge1(this.c, this.e, 2);
		this.c_d = new Edge1(this.c, this.d, 4);
		this.c_f = new Edge1(this.c, this.f, 5);
		this.c.outEdges = new ArrayList<Edge1>();
		this.c.outEdges.add(this.c_a);
		this.c.outEdges.add(this.c_b);
		this.c.outEdges.add(this.c_e);
		this.c.outEdges.add(this.c_d);
		this.c.outEdges.add(this.c_f);

		this.d_a = new Edge1(this.d, this.a, 1);
		this.d_c = new Edge1(this.d, this.c, 4);
		this.d_e = new Edge1(this.d, this.e, 2);
		this.d_f = new Edge1(this.d, this.f, 2);
		this.d_g = new Edge1(this.d, this.g, 2);
		this.d.outEdges = new ArrayList<Edge1>();
		this.d.outEdges.add(this.d_a);
		this.d.outEdges.add(this.d_c);
		this.d.outEdges.add(this.d_e);
		this.d.outEdges.add(this.d_f);
		this.d.outEdges.add(this.d_g);

		this.e_b = new Edge1(this.e, this.b, 2);
		this.e_c = new Edge1(this.e, this.c, 2);
		this.e_d = new Edge1(this.e, this.d, 2);
		this.e.outEdges = new ArrayList<Edge1>();
		this.e.outEdges.add(this.e_b);
		this.e.outEdges.add(this.e_c);
		this.e.outEdges.add(this.e_d);

		this.f_c = new Edge1(this.f, this.c, 5);
		this.f_d = new Edge1(this.f, this.d, 2);
		this.f_g = new Edge1(this.f, this.g, 2);
		this.f.outEdges = new ArrayList<Edge1>();
		this.f.outEdges.add(this.f_c);
		this.f.outEdges.add(this.f_d);
		this.f.outEdges.add(this.f_g);

		this.g_d = new Edge1(this.g, this.d, 2);
		this.g_f = new Edge1(this.g, this.f, 2);
		this.g.outEdges = new ArrayList<Edge1>();
		this.g.outEdges.add(this.g_d);
		this.g.outEdges.add(this.g_f);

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
		* | \   / | \____2_______
		*	|  2 4	|        2\    \
		*	1  C --	5 -- 2 -- F -2- G  // NOTE: E -> D (5), C -> F (2) C has nothing to do with that 5.
		*	| 3 2 	|
		*	|/   \	|
		*	B---2---E
		*	*/
		this.g1 = new Graph1(allVertices);

		// Extra, for testing
		this.uMTS = new MSTUtility();
	}


	void testTotalWeight(Tester t){
		this.initData();
		
		ArrayList<Edge1> aloe = new ArrayList<Edge1>();
		aloe.add(this.a_b); // 1
		aloe.add(this.a_d); // 1
		aloe.add(this.b_e); // 2
		aloe.add(this.d_f); // 2
		aloe.add(this.e_c); // 2
		aloe.add(this.f_g); // 2
		t.checkExpect(this.uMTS.getTotalWeight(aloe), 10); 


		ArrayList<Edge1> aloe1 = new ArrayList<Edge1>();
		aloe1.add(this.a_b); // 1
		t.checkExpect(this.uMTS.getTotalWeight(aloe1), 1); 

		ArrayList<Edge1> aloe2 = new ArrayList<Edge1>();
		aloe2.add(this.a_b); // 1
		aloe2.add(this.a_d); // 1
		t.checkExpect(this.uMTS.getTotalWeight(aloe2), 2); 

		ArrayList<Edge1> aloe3 = new ArrayList<Edge1>();
		aloe3.add(this.b_e); // 2
		aloe3.add(this.d_f); // 2
		aloe3.add(this.e_c); // 2
		aloe3.add(this.f_g); // 2
		t.checkExpect(this.uMTS.getTotalWeight(aloe3), 8); 

		ArrayList<Edge1> aloe4 = new ArrayList<Edge1>();
		t.checkExpect(this.uMTS.getTotalWeight(aloe4), 0); 
	}

	void testMinimumPrim(Tester t){
		this.initData();
		
		ArrayList<Edge1> exp = new ArrayList<Edge1>();
		exp.add(this.a_b);
		exp.add(this.a_d);
		exp.add(this.b_e);
		exp.add(this.d_f);
		exp.add(this.e_c);
		exp.add(this.f_g);
		int expWeight = this.uMTS.getTotalWeight(exp);

		ArrayList<Edge1> res = this.uMTS.minimumPrim(this.g1);
		int resWeight = this.uMTS.getTotalWeight(res);
		t.checkExpect(expWeight, resWeight);
		// The final size of the edges must be 
		// the size of the vertices in the graph - 1 (|V| - 1)
		// this guarantees that there are no cycles.
		t.checkExpect(this.g1.getVertices().size() - 1, res.size());
	}
	

	void testCheapestEdge(Tester t){
		this.initData();

		ArrayList<Edge1> aloe = new ArrayList<Edge1>();
		aloe.add(this.b_a); // Weight 1
		aloe.add(this.b_c); // Weight 3
		aloe.add(this.b_e); // Weight 2
		t.checkExpect(this.uMTS.getCheapestEdge(aloe), this.b_a);

		ArrayList<Edge1> aloe1 = new ArrayList<Edge1>();
		aloe1.add(this.b_a); // Weight 1
		t.checkExpect(this.uMTS.getCheapestEdge(aloe1), this.b_a);

		ArrayList<Edge1> aloe2 = new ArrayList<Edge1>();
		aloe2.add(this.b_a); // Weight 1
		aloe2.add(this.a_d); // Weight 1
		t.checkExpect(this.uMTS.getCheapestEdge(aloe2), this.b_a);

		ArrayList<Edge1> aloe3 = new ArrayList<Edge1>();
		aloe3.add(this.a_d); // Weight 1
		aloe3.add(this.b_a); // Weight 1
		t.checkExpect(this.uMTS.getCheapestEdge(aloe3), this.a_d);

		ArrayList<Edge1> aloe4 = new ArrayList<Edge1>();
		aloe4.add(this.c_a); // Weight 2
		aloe4.add(this.c_b); // Weight 3 
		aloe4.add(this.c_e); // Weight 2
		aloe4.add(this.c_d); // Weight 4
		aloe4.add(this.c_f); // Weight 5
		t.checkExpect(this.uMTS.getCheapestEdge(aloe4), this.c_a);
	}
}


