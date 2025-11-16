package es.urjc.etsii.grafo.IMIN.model;

import es.urjc.etsii.grafo.solution.Solution;
import es.urjc.etsii.grafo.util.ConcurrencyUtil;
import org.apache.commons.math3.random.MersenneTwister;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/**
 * Represents a solution for the Influence Minimization (IMIN) problem.
 *
 * A solution consists of a set of selected blocker nodes that prevent influence propagation.
 * The solution quality is evaluated using Monte Carlo simulation of the Independent Cascade model,
 * measuring the expected number of activated nodes when blockers are placed strategically.
 */
public class IMINSolution extends Solution<IMINSolution, IMINInstance> {

    private int nodes,edges,mc,activeNodes,evaluationType;
    private boolean evaluate;
    private double p,spread;
    private IMINInstance instance;
    private Double mark;
    private HashSet<Integer> selectedNodes;
    private MersenneTwister rand;
    int cntAddedNodes,cntRemovedNodes,cntAddedNodesCandidates,cntRemovedNodesCandidates;
    boolean A[],A_stored[];
    int new_active[];
    int new_ones[];
    HashSet<Integer> seedSet20 = new HashSet<Integer>();
    HashSet<Integer> seedSet40 = new HashSet<Integer>();
    HashSet<Integer> seedSet60 = new HashSet<Integer>();
    HashSet<Integer> seedSet80 = new HashSet<Integer>();
    HashSet<Integer> seedSet100 = new HashSet<Integer>();
    double set20=Double.MAX_VALUE, set40=Double.MAX_VALUE,set60=Double.MAX_VALUE,set80=Double.MAX_VALUE,set100=Double.MAX_VALUE;
    double time20,time40,time60,time80,time100;
    private ExecutorService executor = Parallel.executor;
    private HashSet<Integer> selected_nodes;

    public IMINSolution(IMINInstance ins) {
        super(ins);
        evaluationType = ins.getEvaluationType();
        cntAddedNodes = 0;
        cntRemovedNodes = 0;
        cntAddedNodesCandidates = 0;
        cntRemovedNodesCandidates = 0;
        this.instance = ins;
        this.nodes = instance.getNumNodes();
        A = new boolean[nodes];
        A_stored = new boolean[nodes];
        new_active = new int[nodes];
        new_ones = new int[nodes];
        this.edges = instance.getEdges();
        this.evaluate = true;
        this.mark = null;
        this.mc = 10000;
        this.activeNodes = 0;
        this.selectedNodes = new HashSet<>();
        this.selected_nodes = new HashSet<>();
        rand = new MersenneTwister();
    }

    @Override
    public IMINSolution cloneSolution() {
        return new IMINSolution(this);
    }

    @Override
    protected boolean _isBetterThan(IMINSolution other) {
        return this.getScore() > other.getScore();
    }

    /**
     * Clone constructor
     * @param sol Solution to clone
     */
    public IMINSolution(IMINSolution sol) {
        super(sol);
        this.evaluationType = sol.evaluationType;
        this.instance = sol.instance;
        this.nodes = instance.getNumNodes();
        this.edges = instance.getEdges();
        this.evaluate = sol.isEvaluate();
        this.mark = sol.mark;
        this.selectedNodes = new HashSet<>(sol.getSelectedNodes());
        this.mc = sol.mc;
        this.p = sol.p;
        this.A = Arrays.copyOf(sol.A,nodes);
        this.A_stored = Arrays.copyOf(sol.A_stored,nodes);
        this.new_ones = Arrays.copyOf(sol.new_ones,nodes);
        this.new_active = Arrays.copyOf(sol.new_active,nodes);
        cntAddedNodes = sol.cntAddedNodes;
        cntRemovedNodes = sol.cntRemovedNodes;
        cntAddedNodesCandidates = sol.cntAddedNodesCandidates;
        cntRemovedNodesCandidates = sol.cntRemovedNodesCandidates;
        this.activeNodes = sol.activeNodes;
        this.spread = sol.spread ;
        this.rand = sol.rand;
        if(!this.evaluate){
            this.mark = sol.getScore();
        }
        this.selected_nodes = new HashSet<>(sol.selected_nodes);
    }

    public void copy(IMINSolution sol){
        this.evaluationType = sol.evaluationType;
        this.instance = sol.instance;
        this.nodes = instance.getNumNodes();
        this.edges = instance.getEdges();
        this.evaluate = sol.isEvaluate();
        this.mark = sol.mark;
        this.selectedNodes = new HashSet<>(sol.getSelectedNodes());
        this.mc = sol.mc;
        this.p = sol.p;
        this.A = Arrays.copyOf(sol.A,nodes);
        this.A_stored = Arrays.copyOf(sol.A_stored,nodes);
        this.new_ones = Arrays.copyOf(sol.new_ones,nodes);
        this.new_active = Arrays.copyOf(sol.new_active,nodes);
        cntAddedNodes = sol.cntAddedNodes;
        cntRemovedNodes = sol.cntRemovedNodes;
        cntAddedNodesCandidates = sol.cntAddedNodesCandidates;
        cntRemovedNodesCandidates = sol.cntRemovedNodesCandidates;
        this.activeNodes = sol.activeNodes;
        this.spread = sol.spread ;
        this.rand = sol.rand;
        if(!this.evaluate){
            this.mark = sol.getScore();
        }
        this.selected_nodes = new HashSet<>(sol.selected_nodes);
    }

    public HashSet<Integer> getSelectedNodes() {
        return selectedNodes;
    }

    /**
     * Get the current solution score.
     * The difference between this method and recalculateScore is that
     * this result can be a property of the solution, or cached,
     * it does not have to be calculated each time this method is called
     * @return current solution score as double
     */
    @Override
    public double getScore() {
        if(evaluate) {
            evaluate = false;
            return this.mark = recalculateScore();
        }
        return this.mark;
    }

    /**
     * Recalculate solution score and validate current solution state
     * You must check that no constraints are broken, and that all costs are valid
     * The difference between this method and getScore is that we must recalculate the score from scratch,
     * without using any cache/shortcuts.
     * DO NOT UPDATE CACHES / MAKE SURE THIS METHOD DOES NOT HAVE SIDE EFFECTS
     * @return current solution score as double
     */
    @Override
    public double recalculateScore() {
        return this.mark = IndependentCascadeParalelo(this.getSelectedNodes(),mc);
    }

    @Override
    public String toString() {
        return "MIDPSolution{" +
                "nodes=" + nodes +
                ", edges=" + edges +
                ", mc=" + mc +
                ", activeNodes=" + activeNodes +
                ", evaluationType=" + evaluationType +
                ", evaluate=" + evaluate +
                ", p=" + p +
                ", spread=" + spread +
                ", instance=" + instance +
                ", mark=" + mark +
                ", selectedNodes=" + selectedNodes +
                ", rand=" + rand +
                ", cntAddedNodes=" + cntAddedNodes +
                ", cntRemovedNodes=" + cntRemovedNodes +
                ", cntAddedNodesCandidates=" + cntAddedNodesCandidates +
                ", cntRemovedNodesCandidates=" + cntRemovedNodesCandidates +
                ", A=" + Arrays.toString(A) +
                ", A_stored=" + Arrays.toString(A_stored) +
                ", new_active=" + Arrays.toString(new_active) +
                ", new_ones=" + Arrays.toString(new_ones) +
                '}';
    }

    /**
     * Evaluates solution quality using parallelized Monte Carlo simulation of Independent Cascade model.
     * Returns the average number of influenced nodes across all simulations.
     */
    public Double IndependentCascadeParalelo(HashSet<Integer> S,  int mc){
        this.selectedNodes = new HashSet<>(S);
        selected_nodes.clear();
        var list = new ArrayList<Future<Integer>>();
        for (int i = 0; i < mc; i++) {
            MersenneTwister rnd = new MersenneTwister();
            rnd.setSeed(i);
            var cnt = i;
            list.add(executor.submit(() -> montecarlo_single(this.instance.getSeedNodes(),rnd, cnt)));
        }
        var results = ConcurrencyUtil.awaitAll(list);
        int suma = 0;
        for(int i = 0; i<results.size();i++) {
            suma += results.get(i);
        }
        double res = (double)suma/(double)mc;
        return res;
    }

    /**
     * Performs a single Monte Carlo simulation of influence propagation.
     * Simulates the Independent Cascade process where nodes activate neighbors probabilistically,
     * respecting blocker nodes that prevent further propagation.
     */
    public int montecarlo_single(HashSet<Integer> S, MersenneTwister rnd, int i){
        boolean[] A_paralelo = new boolean[nodes];
        boolean[] A_stored_paralelo = new boolean[nodes];
        int[] new_active_paralelo = new int[nodes];
        int[] new_ones_paralelo = new int[nodes];
        int cnt_new_active = 0;
        int countAddsA = 0;
        rnd.setSeed(i);
        for (Integer node : S) {
            A_paralelo[node] = true;
            A_stored_paralelo[node] = true;
            new_active_paralelo[cnt_new_active] = node;
            cnt_new_active += 1;
            countAddsA += 1;
        }
        while (cnt_new_active != 0) {
            int cnt_new_ones = 0;
            for (int m = 0; m < cnt_new_active; m++) {
                int node = new_active_paralelo[m];
                for (int cnt = 0; cnt < instance.totalNeighs(node); cnt += 1) {
                    double countProbability = instance.getNeighboorsArray(node,cnt);
                    int count = (int) countProbability;
                    //BLOCKED
                    if(this.getSelectedNodes().contains(count))
                        continue;
                    //BLOCKED
                    double v = rnd.nextDouble();
                    if(evaluationType==3){
                        this.p = 0.1;
                    }else if(evaluationType==1){
                        this.p = 1.0/(double)instance.getDegreeIn().get(count);//WCM p(u,v)=1/indeg(v)
                    }else if(evaluationType==2){
                        this.p = countProbability-count;
                    }else{
                        System.out.println("Does not exist this evaluation type (1,2,3): " + evaluationType);
                    }
                    if (v <= p) {
                        if (!A_paralelo[count]) {
                            A_paralelo[count] = true;
                            A_stored_paralelo[count] = true;
                            new_ones_paralelo[cnt_new_ones] = count;
                            cnt_new_ones += 1;
                            countAddsA += 1;
                        }
                    }
                }
            }
            cnt_new_active = cnt_new_ones;
            for (int j = 0; j < cnt_new_ones; j++) {
                new_active_paralelo[j] = new_ones_paralelo[j];
            }
        }
        return countAddsA - this.instance.getSeedNodes().size();
    }

    public void addNode(int node){
        selectedNodes.add(node);
        evaluate = true;
    }

    public boolean isFeasibleAddNode(int node){
        return !selectedNodes.contains(node) && !this.instance.getSeedNodes().contains(node);
    }

    public void dropNode(int node){
        selectedNodes.remove(node);
        evaluate = true;
    }

    public int getNodes() {
        return nodes;
    }

    public IMINInstance getInstance() {
        return instance;
    }

    public boolean isEvaluate() {
        return evaluate;
    }

    public void setMc(int mc) {
        if(this.mc!=mc) {
            this.mc = mc;
            evaluate = true;
        }
    }

    public void printSolutions(){
        ArrayList<Integer> ordered = new ArrayList<>();
        for(int s:selectedNodes)
            ordered.add(s);
        Collections.sort(ordered);
        for(int s:ordered)
            System.out.print(instance.convertNodeToReal(s) + " ");
        System.out.println();
    }

    public HashSet<Integer> getSeedSet20() {
        return seedSet20;
    }

    public void setSeedSet20(HashSet<Integer> seedSet20) {
        this.seedSet20 = new HashSet<>(seedSet20);;
    }

    public HashSet<Integer> getSeedSet40() {
        return seedSet40;
    }

    public void setSeedSet40(HashSet<Integer> seedSet40) {
        this.seedSet40 = new HashSet<>(seedSet40);;
    }

    public HashSet<Integer> getSeedSet60() {
        return seedSet60;
    }

    public void setSeedSet60(HashSet<Integer> seedSet60) {
        this.seedSet60 = new HashSet<>(seedSet60);;
    }

    public HashSet<Integer> getSeedSet80() {
        return seedSet80;
    }

    public void setSeedSet80(HashSet<Integer> seedSet80) {
        this.seedSet80 = new HashSet<>(seedSet80);
    }

    public HashSet<Integer> getSeedSet100() {
        return seedSet100;
    }

    public void setSeedSet100(HashSet<Integer> seedSet100) {
        this.seedSet100 = new HashSet<>(seedSet100);
    }

    public double getSet20() {
        return set20;
    }

    public void setSet20(double set20) {
        this.set20 = set20;
    }

    public double getSet40() {
        return set40;
    }

    public void setSet40(double set40) {
        this.set40 = set40;
    }

    public double getSet60() {
        return set60;
    }

    public void setSet60(double set60) {
        this.set60 = set60;
    }

    public double getSet80() {
        return set80;
    }

    public void setSet80(double set80) {
        this.set80 = set80;
    }

    public double getSet100() {
        return set100;
    }

    public void setSet100(double set100) {
        this.set100 = set100;
    }

    public double getTime20() {
        return time20;
    }

    public void setTime20(double time20) {
        this.time20 = time20;
    }

    public double getTime40() {
        return time40;
    }

    public void setTime40(double time40) {
        this.time40 = time40;
    }

    public double getTime60() {
        return time60;
    }

    public void setTime60(double time60) {
        this.time60 = time60;
    }

    public double getTime80() {
        return time80;
    }

    public void setTime80(double time80) {
        this.time80 = time80;
    }

    public double getTime100() {
        return time100;
    }

    public void setTime100(double time100) {
        this.time100 = time100;
    }

    public void setEvaluate(boolean evaluate) {
        this.evaluate = evaluate;
    }

    public void setMark(Double mark) {
        this.mark = mark;
    }

    public void setEvaluationType(int evaluationType) {
        this.evaluationType = evaluationType;
    }
}
