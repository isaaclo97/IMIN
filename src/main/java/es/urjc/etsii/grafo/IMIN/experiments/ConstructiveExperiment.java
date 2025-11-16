package es.urjc.etsii.grafo.IMIN.experiments;

import es.urjc.etsii.grafo.IMIN.constructives.*;
import es.urjc.etsii.grafo.IMIN.model.IMINInstance;
import es.urjc.etsii.grafo.IMIN.model.IMINSolution;
import es.urjc.etsii.grafo.algorithms.Algorithm;
import es.urjc.etsii.grafo.algorithms.SimpleAlgorithm;
import es.urjc.etsii.grafo.experiment.AbstractExperiment;

import java.util.ArrayList;
import java.util.List;

/**
 * Experimental configuration for IMIN constructive algorithms.
 * Defines which constructive heuristics to test on the problem instances.
 */
public class ConstructiveExperiment extends AbstractExperiment<IMINSolution, IMINInstance> {

    @Override
    public List<Algorithm<IMINSolution, IMINInstance>> getAlgorithms() {
        var algorithms = new ArrayList<Algorithm<IMINSolution, IMINInstance>>();
        algorithms.add(new SimpleAlgorithm<>("g_in", new IMINConstructiveGRASP(0,100,1,1)));
        algorithms.add(new SimpleAlgorithm<>("MultAI", new IMINConstructiveGRASP(-1,100,20,1)));
        //algorithms.add(new SimpleAlgorithm<>("Evaluate", new IMINBlockers()));
        return algorithms;
    }
}
