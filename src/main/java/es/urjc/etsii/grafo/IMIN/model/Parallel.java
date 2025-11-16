package es.urjc.etsii.grafo.IMIN.model;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages parallel execution for Monte Carlo simulations in the IMIN solver.
 * Provides a shared thread pool for efficient concurrent evaluation of influence spread.
 */
public class Parallel {

    public static ExecutorService executor;
    private static AtomicInteger counter = new AtomicInteger(1);

    public static synchronized void initialize(int nWorkers){
        if(executor != null) return;
        executor = Executors.newFixedThreadPool(nWorkers, r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            t.setName("MonteCarlo-" + counter.getAndIncrement());
            return t;
        });
    }

    static{
        initialize((int)(Runtime.getRuntime().availableProcessors()/1.5));
    }
}
