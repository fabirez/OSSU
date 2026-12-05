/*Do Now!
	Why?
	( Why we know there is no possible way for that node to reach our target ? )
*/

// > Beacause we check all of them. (greedy)
// > We don't have any measurement, to understand if one of the path we take is better or worst than something else.
// > So we don't have any choice other than, checking them all.


/*Do Now!
	“The” shortest path or merely “a” shortest path? Why?
*/

// > "A" shortest path, because bfs just return the path with less edge.
// > This doens't mean that is "The" shortest.


/*Do Now!
	Depth-first search was a general search technique that used a stack as its worklist.
	Breadth-first search was a general search technique that used a queue as its worklist.
	What data structure do you expect we ought to use for searching by best weight?
*/

// > Priority Queues

/* Do Now!
	Reimplement the priority queue data structure from Lecture 29,
	so that the minimum number is always at the top of the heap, rather than the maximum.
	This should be fairly straightforward... 
	Abstract your definitions of max-heaps and min-heaps to be a single implementation:
	how can you abstract over the heap-ordering to be used?
*/

// >  Just changed the IComparator function object.


/*Do Now!
	Why is F present in the queue twice?
*/

// > Because we can reach F in both paths.

/*Do Now!
	What should our priorities be instead?
*/

// > We should priorities the sum of the curr weight with the new / next edge.

/* Exercise
	Extend the code above so that instead of merely returning true,
	it returns a list of the vertices along the path from the source to the destination.
*/

// > TODO:

/*Exercise
	Revise your implementations of the code above to handle this optimization.
*/
// > TODO:

import tester.*;
import java.util.HashMap;


class Vertex {
  // ... any data about vertices, such as people's names, or place's GPS coordinates ...
	String name;
	Vertex parent;
	// NOTE: -1 is used as a placeholder:
	//	ASSUME: weights are only positive integers or 0
	int weight = -1;
  IList<Edge> outEdges; // edges from this node
	Vertex(IList<Edge> outEdges){ this.outEdges=outEdges; }
	Vertex(){ this.outEdges = new MtLo<Edge>(); }
	// TODO: remove after debug
	Vertex(String name){ this.outEdges = new MtLo<Edge>(); this.name = name;}

	// return this parent
	Vertex getParent(){ return this.parent; }
	// return the weight 
	int getWeight(){ return this.weight; }
	// EFFECT: mutate the parent property with the given parent
	void setParent(Vertex parent) { this.parent = parent; }
	// EFFECT: mutate the weight property with the given value
	void setWeight(int weight) { this.weight = weight; }

	IList<Edge> getAllEdge(){ return this.outEdges; }
	boolean hasEdgeOut(Vertex v){ return this.outEdges.some(new SameVertex(v)); }
	// Implementation by the lecture
	boolean hasPathTo(Vertex dest, IList<Vertex> saw) {
		for (Edge e : this.outEdges) {
			if( saw.some(new SameVertex1(e.to)) ) return false;
			if (   e.to == dest            // can get there in just one step
					|| e.to.hasPathTo(dest, saw.add(e.to))) { // can get there on a path through e.to
				return true;
			}
		}
		return false;
	}

	// TODO: test
	boolean isFork(){ return this.outEdges.length() > 1; }
	// TODO: test
	boolean isLeaf(){ return this.outEdges.length() <= 0; }
}

class Edge {
  Vertex from;
	Vertex to;
	int weight;
	Edge(Vertex from, Vertex to, int weight){
		this.from=from;
		this.to=to;
		this.weight=weight;
	}
	int getWeight(){ return this.weight; }
}

class Graph {
  IList<Vertex> allVertices;
	Graph(IList<Vertex> allVertices){ this.allVertices=allVertices; }
	// get all the edge in this graph.
	IList<Edge> getAllEdge(){
		return this.allVertices.map(new GetAllEdges()).foldr(new FirstConc(), new MtLo<Edge>());
	}

	// get all the edge with weight > 0 in this graph.
	IList<Edge> getHeavyEdge(){
		return this.allVertices.map(new GetAllEdges()).foldr(new FirstConc(), new MtLo<Edge>()).filter(new IsHeavy());
	}

	// Returns a list of all vertices in the graph that have an edge pointing to the given target vertex 
	IList<Vertex> inEdge(Vertex v){ return this.allVertices.filter(new HasEdgeOut(v)); }

	// Returns true if in the graph we have an edge pointing to the given vertex; otherwise false.
	boolean hasPath(Vertex v) { return this.allVertices.get(0).hasPathTo(v, new MtLo<Vertex>()); }

	IList<Vertex> searchHelp(Vertex from, Vertex to) {
		Deque<Vertex> alreadySeen = new Deque<Vertex>();
		// Children -> Children:Parent we get the idx from CPVertex.
		PriorityQueue<Vertex> worklist = new PriorityQueue<Vertex>(new CompWeightVertex());
		HashMap<Vertex, Vertex> tmp = new HashMap<Vertex,Vertex>();
		// All the HashMap<From, To>
		IList<Vertex> res = new MtLo<Vertex>();
		// initialize the worklist with the from vertex and weight = 0
		// EFFECT: mutate the parent property of the from (equal himself)
		from.setParent(from);
		// EFFECT: mutate the weight property of the weight (0)
		from.setWeight(0);
		worklist.add(from, 0);

    // Graph
    //     B --- C --- D
    //  /  |     |\    | \
    // A   |     I  \  |  E
    //  \  | /   |   \ | /
    //     H --- G --- F 


		// As long as the worklist isn't empty...
		while (!worklist.isEmpty()) {
			Vertex next = worklist.remove();
			Vertex parent = next.getParent();
			int currWeight = next.getWeight();

			if (next.equals(to)) {
			  tmp.put(next, parent);
				// Until the children is different from his parent
				// The only one that is equal is the from node 
				Vertex curr = next; 
				while(tmp.get(curr) != curr){
					// Children: Parent
					// Add himself
					res = res.add(curr);
					// get the parent  
					curr = tmp.get(curr);
				}
				// Add the initial node  
				res = res.add(curr);

				return res; // Success!
			}
			else if (alreadySeen.contains(next)) {
				// do nothing: we've already seen this one
			}
			else {
				// add all the neighbors of next to the worklist for further processing
				for (Edge e : next.outEdges) {
					int edgeToWeight = e.getWeight() + currWeight;

					// get the idx of this vertex in the worklist if exist, otherwise produce -1;
					int vIDX = worklist.getVertexIDX(e.to);

					if(alreadySeen.contains(e.to)) { 
					//	we already know the best way to got to that vertex then, it's usless to add it
					}else if(vIDX == -1){
						Vertex children = e.to;
						//	we don't have any way to get there still then we can add it without comparation
						children.setParent(next);
						children.setWeight(edgeToWeight);
						worklist.add(children, edgeToWeight); 
					}else{
					  Vertex children = e.to;
					  // here the vIDX (vertex exist in the worklist)
						int childrenWeight = e.to.getWeight();

						if(childrenWeight > edgeToWeight){
						  children.setParent(next);
							// Set the new weight for the current vertex
							children.setWeight(edgeToWeight);
							// Update the position of this vertex, via upheap (for satisfying the priority queue)
							worklist.upheap(children, vIDX);
						}

					}


				}
				// add next to alreadySeen, since we're done with it
				alreadySeen.addAtHead(next);
				tmp.put(next, parent);
			}
		}
		
		// We haven't found the to vertex, and there are no more to try
		return res;
	}

}

class ExamplesGraph{
	// Edges
	Edge e0_1;
	Edge e0_7;
	Edge e1_0;
	Edge e1_2;
	Edge e1_7;
	Edge e2_1;
	Edge e2_3;
	Edge e2_5;
	Edge e2_8;
	Edge e3_2;
	Edge e3_4;
	Edge e3_5;
	Edge e4_3;
	Edge e4_5;
	Edge e5_4;
	Edge e5_3;
	Edge e5_2;
	Edge e5_6;
	Edge e6_5;
	Edge e6_8;
	Edge e6_7;
	Edge e7_6;
	Edge e7_8;
	Edge e7_1;
	Edge e7_0;
	Edge e8_6;
	Edge e8_2;
	Edge e8_7;

	// Vertex
	Vertex v0;
	Vertex v1;
	Vertex v2;
	Vertex v3;
	Vertex v4;
	Vertex v5;
	Vertex v6;
	Vertex v7;
	Vertex v8;

	// Graph
	Graph g1;

	void initData(){
		// Vertex
		this.v0 = new Vertex();
		this.v0.name = "A";
		this.v1 = new Vertex();
		this.v1.name = "B";
		this.v2 = new Vertex();
		this.v2.name = "C";
		this.v3 = new Vertex();
		this.v3.name = "D";
		this.v4 = new Vertex();
		this.v4.name = "E";
		this.v5 = new Vertex();
		this.v5.name = "F";
		this.v6 = new Vertex();
		this.v6.name = "G";
		this.v7 = new Vertex();
		this.v7.name = "H";
		this.v8 = new Vertex();
		this.v8.name = "I";

		// Graph
		//		 B --- C --- D
		//  /  |     | \   | \
		// A	 |		 I	\	 |  E
		//	\  | /   |   \ | /
		//		 H --- G --- F 

		// Edges

		// Edges of vertex 0
		//     1
		//   / 
		// 0 
		//	\
		//    7
		this.e0_1 = new Edge(this.v0, this.v1, 4);
		this.e0_7 = new Edge(this.v0, this.v7, 8);
		this.v0.outEdges = new ConsLo<Edge>(this.e0_1,
												new ConsLo<Edge>(this.e0_7,
													new MtLo<Edge>()));

		// Edges of vertex 1
		//     1 -- 2
		//  /  |
		// 0   |
		//	   |
		//     7
		this.e1_2 = new Edge(this.v1, this.v2,  8);
		this.e1_7 = new Edge(this.v1, this.v7, 11);
		this.e1_0 = new Edge(this.v1, this.v0,  4);
		this.v1.outEdges = new ConsLo<Edge>(this.e1_2,
												new ConsLo<Edge>(this.e1_7,
													new ConsLo<Edge>(this.e1_0,
														new MtLo<Edge>())));

		// Edges of vertex 2
		//     2 --- 3
		//    |  \
		//    8   \
		//				 5
		this.e2_3 = new Edge(this.v2, this.v3,  7);
		this.e2_5 = new Edge(this.v2, this.v5,  4);
		this.e2_8 = new Edge(this.v2, this.v8,  2);
		this.e2_1 = new Edge(this.v2, this.v1,  8);
		this.v2.outEdges = new ConsLo<Edge>(this.e2_3,
												new ConsLo<Edge>(this.e2_8,
													new ConsLo<Edge>(this.e2_5,
														new ConsLo<Edge>(this.e2_1,
															new MtLo<Edge>()))));

		// Edges of vertex 3
		// 2-  3 
		//    |  \
		//		|   4
		//		5
		this.e3_2 = new Edge(this.v3, this.v2,  7);
		this.e3_4 = new Edge(this.v3, this.v4,  9);
		this.e3_5 = new Edge(this.v3, this.v5,  14);
		this.v3.outEdges = new ConsLo<Edge>(this.e3_4,
												new ConsLo<Edge>(this.e3_5,
													new ConsLo<Edge>(this.e3_2,
													new MtLo<Edge>())));

		// Edges of vertex 4 (leaf)
		//    3
		//     \ 
		//       4
		//		 /  
		//		5
		this.e4_3 = new Edge(this.v4, this.v3,  9);
		this.e4_5 = new Edge(this.v4, this.v5,  10);
		this.v4.outEdges = new ConsLo<Edge>(this.e4_3,
												new ConsLo<Edge>(this.e4_5,
													new MtLo<Edge>()));

		// Edges of vertex 5
		// 2    3 
		// \   |   4
		//	\	 |  / 
		// 6-  5 
		this.e5_4 = new Edge(this.v5, this.v4,  10);
		this.e5_3 = new Edge(this.v5, this.v3,  14);
		this.e5_2 = new Edge(this.v5, this.v2,   4);
		this.e5_6 = new Edge(this.v5, this.v6,   2);
		this.v5.outEdges = new ConsLo<Edge>(this.e5_4,
												new ConsLo<Edge>(this.e5_3,
													new ConsLo<Edge>(this.e5_2,
														new ConsLo<Edge>(this.e5_6,
														new MtLo<Edge>()))));


		// Edges of vertex 6
		//    8 
		//    |   
		// 7--6--5 
		this.e6_5 = new Edge(this.v6, this.v5,   2);
		this.e6_8 = new Edge(this.v6, this.v8,   6);
		this.e6_7 = new Edge(this.v6, this.v7,   1);
		this.v6.outEdges = new ConsLo<Edge>(this.e6_5,
												new ConsLo<Edge>(this.e6_8,
													new ConsLo<Edge>(this.e6_7,
														new MtLo<Edge>())));

		// Edges of vertex 7
		//		 1   
		// 0	 |  8   
		// 	\	 |/    
		// 		7---6
		this.e7_6 = new Edge(this.v7, this.v6,    1);
		this.e7_8 = new Edge(this.v7, this.v8,    7);
		this.e7_1 = new Edge(this.v7, this.v1,   11);
		this.e7_0 = new Edge(this.v7, this.v0,    8);
		this.v7.outEdges = new ConsLo<Edge>(this.e7_6,
												new ConsLo<Edge>(this.e7_8,
													new ConsLo<Edge>(this.e7_1,
														new ConsLo<Edge>(this.e7_0,
															new MtLo<Edge>()))));

		// Edges of vertex 8
		//		 2
		//		 |   
		// 	   8   
		// 	 /  |  
		// 	7---6
		this.e8_6 = new Edge(this.v8, this.v6,    6);
		this.e8_2 = new Edge(this.v8, this.v2,    2);
		this.e8_7 = new Edge(this.v8, this.v7,    7);
		this.v8.outEdges = new ConsLo<Edge>(this.e8_6,
												new ConsLo<Edge>(this.e8_2,
													new ConsLo<Edge>(this.e8_7,
															new MtLo<Edge>())));

		
		// Graph
		//		 1 --- 2 --- 3
		//  /  |     | \   | \
		// 0	 |		 8  \	 |  4
		//	\  | /   |   \ | /
		//		 7 --- 6 --- 5 
		IList<Vertex> allVertex = new ConsLo<Vertex>(this.v0,
			new ConsLo<Vertex>(this.v1,
				new ConsLo<Vertex>(this.v2,
					new ConsLo<Vertex>(this.v3,
						new ConsLo<Vertex>(this.v4,
							new ConsLo<Vertex>(this.v5,
								new ConsLo<Vertex>(this.v6,
									new ConsLo<Vertex>(this.v7,
										new ConsLo<Vertex>(this.v8,
											new MtLo<Vertex>())))))))));


		this.g1 = new Graph(allVertex);
	}



	void testSearchHelp(Tester t){
		this.initData();
		/* Graph g1:
				 1 --- 2 --- 3
		  /  |     | \   | \
		 0	 |		 8  \	 |  4
			\  | /   |   \ | /
				 7 --- 6 --- 5 
		*/

    /* Graph g1 (with vertex names):
         B --- C --- D
      /  |     |\    | \
     A   |     I  \  |  E
      \  | /   |   \ | /
         H --- G --- F 
		*/

		// NOTE: test used for boolean searchHelp(...),
		// t.checkExpect(this.g1.searchHelp(this.v0, this.v0), true);
		// t.checkExpect(this.g1.searchHelp(this.v0, this.v1), true);
		// t.checkExpect(this.g1.searchHelp(this.v0, this.v2), true);
		// t.checkExpect(this.g1.searchHelp(this.v0, this.v4), true);
		// t.checkExpect(this.g1.searchHelp(this.v0, this.v3), true);
		// t.checkExpect(this.g1.searchHelp(this.v0, this.v4), true);


		IList<Vertex> exp = new MtLo<Vertex>();
		exp = exp.insert(this.v0);
		exp = exp.insert(this.v7);
		exp = exp.insert(this.v6);
		exp = exp.insert(this.v5);
		exp = exp.insert(this.v4);
		t.checkExpect(this.g1.searchHelp(this.v0, this.v4), exp);

		IList<Vertex> exp1 = new MtLo<Vertex>();
		exp1 = exp1.insert(this.v0);
		t.checkExpect(this.g1.searchHelp(this.v0, this.v0), exp1);

		IList<Vertex> exp2 = new MtLo<Vertex>();
		exp2 = exp2.insert(this.v0);
		exp2 = exp2.insert(this.v1);
		t.checkExpect(this.g1.searchHelp(this.v0, this.v1), exp2);

		IList<Vertex> exp3 = new MtLo<Vertex>();
		exp3 = exp3.insert(this.v0);
		exp3 = exp3.insert(this.v1);
		exp3 = exp3.insert(this.v2);
		t.checkExpect(this.g1.searchHelp(this.v0, this.v2), exp3);

		IList<Vertex> exp4 = new MtLo<Vertex>();
		exp4 = exp4.insert(this.v0);
		exp4 = exp4.insert(this.v1);
		exp4 = exp4.insert(this.v2);
		exp4 = exp4.insert(this.v3);
		t.checkExpect(this.g1.searchHelp(this.v0, this.v3), exp4);
	}
}

