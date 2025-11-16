package es.urjc.etsii.grafo.IMIN.model;

import es.urjc.etsii.grafo.io.Instance;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.*;

/**
 * Represents an instance of the Influence Minimization (IMIN) problem.
 *
 * Models a social network as a graph where influence propagates from seed nodes through edges.
 * The objective is to select blocker nodes that minimize the total expected influence spread.
 * Supports multiple propagation models including Weighted Cascade Model (WCM) and Trivalency.
 */
public class IMINInstance extends Instance {

    private HashMap<Integer, HashSet<Double>> graph;
    private HashMap<Integer, Integer> degreeOut,degreeIn;
    private int nodes,edges, evaluationType, blockers,seedSize;
    private boolean isDirected;
    private Set<Integer> s = new LinkedHashSet<>();
    private Map<Integer,Integer> changeNodeID = new HashMap<>();
    private Map<Integer,Integer> changeNodeIDReverse = new HashMap<>();
    private int seed[];
    private HashSet<Integer> seedNodes = new HashSet<>();
    private List<List<Double>> neig;
    private String name;

    public IMINInstance(String name, BufferedReader br){
        super(name);
        this.graph = new HashMap<>();
        this.degreeIn = new HashMap<>(); //Weighted Model
        this.degreeOut = new HashMap<>();
        this.name = name;
        readInstance(br);
    }

    /**
     * Parses instance data from file.
     * Format: evaluation type, blocker budget, seed size, directedness, seed nodes, and edges with probabilities.
     */
    public void readInstance(BufferedReader br) {
        int nodeCnt = 0;
        String line;
        try{
            line = br.readLine();
            String[] numbers = line.split(" ");
            this.evaluationType = Integer.parseInt(numbers[0]);
            this.blockers = Integer.parseInt(numbers[1]);
            this.seedSize = Integer.parseInt(numbers[2]);
            this.isDirected = Boolean.parseBoolean(numbers[3]);
            this.seed = new int[seedSize];
            line = br.readLine();
            String[] numbersSeed = line.split(" ");
            line = br.readLine();
            numbers = line.split(" ");
            this.nodes = Integer.parseInt(numbers[0]);
            this.edges = Integer.parseInt(numbers[1]);
            for(int i = 0; i<edges; i++) {
                line = br.readLine();
                numbers = line.split(" ");
                int from = Integer.parseInt(numbers[0]);
                int to = Integer.parseInt(numbers[1]);
                double probabilityTV = Double.parseDouble(numbers[2]);
                nodeCnt = modifyNodeID(nodeCnt, from);
                from = changeNodeID.get(from);
                nodeCnt = modifyNodeID(nodeCnt, to);
                to = changeNodeID.get(to);
                setDegreeOut(from);
                setDegreeIn(to);
                addToGraph(from, (double)to+probabilityTV);
                if(!isDirected){
                    addToGraph(to, (double)from+probabilityTV);
                    setDegreeOut(to);
                    setDegreeIn(from);
                }
                s.add(from);
                s.add(to);
            }
            for(int i=0; i<this.seedSize;i++){
                this.seed[i] = Integer.parseInt(numbersSeed[i]);
                seedNodes.add(this.seed[i]);
            }
        }
        catch (IOException e){
            e.printStackTrace();
        }
        neig = new ArrayList<List<Double>>(nodes);
        for(int i=0;i<nodes;i++){
            neig.add(new ArrayList<Double>(graph.get(i).size()));
        }
        for(Integer s: graph.keySet()){
            int cnt = 0;
            for(Double node: graph.get(s)){
                neig.get(s).add(node);
                cnt+=1;
            }
        }
    }

    private void setDegreeIn(int to) {
        if(degreeIn.get(to)==null){
            degreeIn.put(to,1);
        }
        else{
            int total = degreeIn.get(to);
            degreeIn.put(to,total+1);
        }
    }

    private void setDegreeOut(int to) {
        if(degreeOut.get(to)==null){
            degreeOut.put(to,1);
        }
        else{
            int total = degreeOut.get(to);
            degreeOut.put(to,total+1);
        }
    }

    /**
     * Normalizes node IDs to contiguous indices starting from 0 for efficient array-based storage.
     */
    private int modifyNodeID(int nodeCnt, int to) {
        if (changeNodeID.get(to) == null) {
            changeNodeID.put(to, nodeCnt);
            changeNodeIDReverse.put(nodeCnt, to);
            nodeCnt++;
        }
        return nodeCnt;
    }

    private void addToGraph(int from, double to) {
        if (graph.get(from) == null) {
            HashSet<Double> nl = new HashSet<>();
            nl.add(to);
            graph.put(from, nl);

        } else {
            graph.get(from).add(to);
        }
    }

    public int convertNodeToReal(int node){
        return changeNodeIDReverse.get(node);
    }
    public HashSet<Double> getNeighboors(int node) {
        return graph.get(node);
    }
    public double getNeighboorsArray(int node, int cnt) {
        return neig.get(node).get(cnt);
    }

    public int totalNeighs(int node){
        return neig.get(node).size();
    }
    public int getNumNodes() {
        return s.size();
    }

    public int getEdges() {
        return edges;
    }

    public Set<Integer> getNodes(){
        return s;
    }

    public HashMap<Integer,HashSet<Double>> getGraph(){
        return graph;
    }

    public int convertNodeToReverse(int node){
        return changeNodeID.get(node);
    }

    public int getEvaluationType() {
        return evaluationType;
    }

    public HashMap<Integer, Integer> getDegreeOut() {
        return degreeOut;
    }

    public HashMap<Integer, Integer> getDegreeIn() {
        return degreeIn;
    }

    public int getBlockers() {
        return blockers;
    }

    public int getSeedSize() {
        return seedSize;
    }

    public boolean isDirected() {
        return isDirected;
    }

    public int[] getSeed() {
        return seed;
    }

    public HashSet<Integer> getSeedNodes() {
        return seedNodes;
    }

    public String getName() {
        return name;
    }
}
