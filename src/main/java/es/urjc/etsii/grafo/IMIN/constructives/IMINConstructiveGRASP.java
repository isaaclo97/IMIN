package es.urjc.etsii.grafo.IMIN.constructives;

import es.urjc.etsii.grafo.IMIN.model.IMINInstance;
import es.urjc.etsii.grafo.IMIN.model.IMINSolution;
import es.urjc.etsii.grafo.create.Constructive;
import es.urjc.etsii.grafo.util.random.RandomManager;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * GRASP-based constructive heuristic for the Influence Minimization (IMIN) problem.
 *
 * Implements a multi-start GRASP approach that iteratively builds solutions by selecting
 * blocker nodes from a restricted candidate list. Supports two candidate selection modes:
 * degree-based and influence-aware (IA) for more strategic blocker placement.
 */
public class IMINConstructiveGRASP extends Constructive<IMINSolution, IMINInstance> {


    private Double alpha;
    private int blockers,totalIters,mode;
    public IMINConstructiveGRASP(double alpha, int blockers, int totalIters, int mode){
        this.alpha = alpha;
        this.blockers = blockers;
        this.totalIters = totalIters;
        this.mode = mode; //DEGREE or based on IA
    }

    class Candidate{
        private int node;
        private double value;
        Candidate(int node,double value){
            this.node = node;
            this.value = value;
        }
        public int getNode() {
            return node;
        }

    }
    Logger logger = Logger.getLogger(IMINConstructiveGRASP.class.getName());

    /**
     * Constructs an initial solution using multi-start GRASP.
     * Iteratively builds solutions with increasing blocker budgets (20, 40, 60, 80, 100).
     */
    public IMINSolution construct(IMINSolution solution) {
        List<Candidate> CL = new ArrayList<>();
        long start = System.currentTimeMillis();
        double realAlpha;

        IMINSolution IMINSolution = new IMINSolution(solution);
        IMINSolution bestSolution = new IMINSolution(solution);
        int iters = 0;
        double bestScore = Double.MAX_VALUE;
        logger.log(Level.INFO, "Starting GRASP construction with mode=" + (mode==0?"DEGREE":"IA") + ", totalIters=" + totalIters);
        while(iters!=100){
            iters+=20;
            logger.log(Level.INFO, "=== Starting phase with " + iters + " blockers ===");
            for(int times =0; times<totalIters;times++) {
                if (this.alpha == -1d) {
                    if(times==0) realAlpha=0;
                    else realAlpha = RandomManager.getRandom().nextDouble();
                } else{
                    realAlpha = alpha;
                }
                IMINSolution.copy(solution);
                if(mode==0) createCL(IMINSolution, CL);
                else createCL_IA(IMINSolution,CL);
                logger.log(Level.FINE, "Iteration " + (times+1) + "/" + totalIters + ": CL size=" + CL.size() + ", alpha=" + String.format("%.3f", realAlpha));
                for (int i = 0; i < 20; i++) {
                    double gmin = CL.get(CL.size() - 1).value;
                    double gmax = CL.get(0).value;
                    double umax = gmax - realAlpha * (gmax - gmin);
                    int limit = 0;
                    while (limit < CL.size() && CL.get(limit).value >= umax) {
                        limit++;
                    }
                    addNode(IMINSolution, CL, limit);
                }
                double curScore = IMINSolution.IndependentCascadeParalelo(IMINSolution.getSelectedNodes(),10000);
                if(Double.compare(bestScore,curScore)>0 || bestSolution.getSelectedNodes().size()!=iters){
                    logger.log(Level.INFO, "  New best solution found! Score: " + String.format("%.2f", curScore) + " (iteration " + (times+1) + ")");
                    bestScore = curScore;
                    IMINSolution.setMark(curScore);
                    IMINSolution.setEvaluate(false);
                    bestSolution.copy(IMINSolution);
                }
            }
            solution.copy(bestSolution);
            long phaseTime = System.currentTimeMillis() - start;
            logger.log(Level.INFO, "Phase " + iters + " completed. Best score: " + String.format("%.2f", bestScore) + ", Time: " + (phaseTime/1000.0) + "s");
            setOFValues(start, solution, iters);
        }

        solution.notifyUpdate();
        long totalTime = System.currentTimeMillis() - start;
        logger.log(Level.INFO, "GRASP construction completed. Total time: " + (totalTime/1000.0) + "s, Final score: " + String.format("%.2f", bestScore));
        return solution;
    }

    private void setOFValues(long start, IMINSolution bestSolution, int iters) {
        double res = bestSolution.recalculateScore();
        logger.log(Level.INFO, "Recalculated score for " + iters + " blockers: " + String.format("%.2f", res));
        long end = System.currentTimeMillis();
        double time  = (end - start) / 1000F;
        if(iters ==20) {
            bestSolution.setSet20(res);
            bestSolution.setSeedSet20(bestSolution.getSelectedNodes());
            bestSolution.setTime20(time);
        }
        else if(iters ==40) {
            bestSolution.setSet40(res);
            bestSolution.setSeedSet40(bestSolution.getSelectedNodes());
            bestSolution.setTime40(time);
        }
        else if(iters ==60) {
            bestSolution.setSet60(res);
            bestSolution.setSeedSet60(bestSolution.getSelectedNodes());
            bestSolution.setTime60(time);
        }
        else if(iters ==80) {
            bestSolution.setSet80(res);
            bestSolution.setSeedSet80(bestSolution.getSelectedNodes());
            bestSolution.setTime80(time);
        }
        else if(iters ==100) {
            bestSolution.setSet100(res);
            bestSolution.setSeedSet100(bestSolution.getSelectedNodes());
            bestSolution.setTime100(time);
        }
    }

    private void addNode(IMINSolution solution, List<Candidate> CL, int limit) {
        int randomIndex = RandomManager.getRandom().nextInt(limit);
        int selectedNode = CL.get(randomIndex).getNode();
        while (!solution.isFeasibleAddNode(selectedNode)) {
            CL.remove(randomIndex);
            randomIndex = RandomManager.getRandom().nextInt(CL.size());
            selectedNode = CL.get(randomIndex).getNode();
        }
        solution.addNode(selectedNode);
        CL.remove(randomIndex);

    }

    /**
     * Creates candidate list based on out-degree (breadth-first exploration from seeds).
     */
    private void createCL(IMINSolution solution, List<Candidate> CL) {
        LinkedList<Integer> q = new LinkedList<Integer>();
        CL.clear();
        boolean used[] = new boolean[solution.getNodes()];
        for(Integer s: solution.getInstance().getSeedNodes()) {
            q.push(s);
            used[s] = true;
        }
        while (!q.isEmpty()) {
            int v = q.pop();
            for (double doubleU : solution.getInstance().getGraph().get(v)) {
                int node = (int) doubleU;
                if (!used[node]) {
                    used[node] = true;
                    q.push(node);
                    double sum = solution.getInstance().getDegreeOut().get(node);
                    Candidate addCandidate = new Candidate(node, sum);
                    CL.add(addCandidate);
                }
            }
        }
        CL.sort((c1, c2) -> -Double.compare(c1.value, c2.value));
    }

    /**
     * Creates influence-aware candidate list by computing expected propagation probability.
     * Only includes nodes with propagation score above threshold (1.965).
     * If insufficient candidates, adds best nodes by degree as fallback.
     */
    private void createCL_IA(IMINSolution solution, List<Candidate> CL) {
        LinkedList<Integer> q = new LinkedList<Integer>();
        if(CL.size()==0){
            logger.log(Level.INFO, CL.size() + " / " + solution.getInstance().getNumNodes());
        }
        CL.clear();
        List<Candidate> fallbackCandidates = new ArrayList<>();
        boolean used[] = new boolean[solution.getNodes()];
        for(Integer s: solution.getInstance().getSeedNodes()) {
            q.push(s);
            used[s] = true;
        }
        while (!q.isEmpty()) {
            int v = q.pop();
            for (double doubleU : solution.getInstance().getGraph().get(v)) {
                int node = (int) doubleU;
                if(!solution.isFeasibleAddNode(node)){
                    used[node] = true;
                }
                if (!used[node]) {
                    used[node] = true;
                    q.push(node);
                    double propagationBlockers = 0;
                    for (int cnt = 0; cnt < solution.getInstance().totalNeighs(node); cnt += 1) {
                        double countProbability = solution.getInstance().getNeighboorsArray(node, cnt);
                        int count = (int) countProbability;
                        if (solution.getInstance().getEvaluationType() == 1) {
                            propagationBlockers += 1.0 / (double) solution.getInstance().getDegreeIn().get(count);//WCM p(u,v)=1/indeg(v)
                        }
                        else if (solution.getInstance().getEvaluationType() == 2) {
                            propagationBlockers += countProbability - count;
                        }
                     }
                    Candidate candidate = new Candidate(node, solution.getInstance().getDegreeIn().get(node));
                    if(propagationBlockers>=1.965) {
                        CL.add(candidate);
                    } else {
                        fallbackCandidates.add(candidate);
                    }
                }
            }
        }
        CL.sort((c1, c2) -> -Double.compare(c1.value, c2.value));

        // If CL doesn't have enough candidates (at least 20), add from fallback
        int minRequired = 20;
        if(CL.size() < minRequired && !fallbackCandidates.isEmpty()) {
            fallbackCandidates.sort((c1, c2) -> -Double.compare(c1.value, c2.value));
            int needed = minRequired - CL.size();
            for(int i = 0; i < Math.min(needed, fallbackCandidates.size()); i++) {
                CL.add(fallbackCandidates.get(i));
            }
            logger.log(Level.WARNING, "CL_IA had insufficient candidates, added " + Math.min(needed, fallbackCandidates.size()) + " fallback nodes");
        }
    }

    @Override
    public String toString() {
        return "MultAI{" +
                "alpha=" + alpha +
                ", blockers=" + blockers +
                ", totalIters=" + totalIters +
                ", mode=" + mode +
                '}';
    }
}
