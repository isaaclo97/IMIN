package es.urjc.etsii.grafo.IMIN;

import es.urjc.etsii.grafo.algorithms.FMode;
import es.urjc.etsii.grafo.solver.Mork;

/**
 * Main entry point for the Influence Minimization (IMIN) solver.
 *
 * This application solves the social influence minimization problem by strategically
 * placing blocker nodes to minimize the spread of influence from seed nodes in a network.
 */
public class Main {
    public static void main(String[] args) {
        Mork.start(args, FMode.MINIMIZE);
    }
}
