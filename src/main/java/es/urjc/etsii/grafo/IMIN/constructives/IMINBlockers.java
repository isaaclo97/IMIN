package es.urjc.etsii.grafo.IMIN.constructives;

import es.urjc.etsii.grafo.IMIN.model.IMINInstance;
import es.urjc.etsii.grafo.IMIN.model.IMINSolution;
import es.urjc.etsii.grafo.create.Constructive;

/**
 * Baseline constructive for IMIN using predefined blocker sets.
 * Used for testing and comparing against state-of-the-art blocker placements
 * for Weighted Cascade Model (WCM) and Trivalency propagation models.
 *
 * NOTE: If you want to run these nodes on a specific instance,
 * the instances folder should contain only that instance.
 */
public class IMINBlockers extends Constructive<IMINSolution, IMINInstance> {

    @Override
    public IMINSolution construct(IMINSolution solution) {
        //Weighted Cascade Model (1)
        int blockersWCM[] = {5,13,21,62,64,82,87,96,114,115,128,129,160,166,183,211,283,420,424,533};

        //Tri Valency
        int blockersTV[] = {5,13,21,62,64,82,87,105,106,114,128,129,160,166,183,211,283,333,377,820};

        //20
        for(int i=0; i<20;i++){
            solution.addNode(blockersWCM[i]);
        }
        System.out.println(solution.getScore());
        solution.getSelectedNodes().clear();
        //40
        /*for(int i=0; i<40;i++){
            solution.addNode(blockersWCM[i]);
        }
        System.out.println(solution.getScore());
        solution.getSelectedNodes().clear();
        //60
        for(int i=0; i<60;i++){
            solution.addNode(blockersWCM[i]);
        }
        System.out.println(solution.getScore());
        solution.getSelectedNodes().clear();
        //80
        for(int i=0; i<80;i++){
            solution.addNode(blockersWCM[i]);
        }
        System.out.println(solution.getScore());
        solution.getSelectedNodes().clear();
        //100
        for(int i=0; i<100;i++){
            solution.addNode(blockersWCM[i]);
        }*/
        System.out.println(solution.getScore());
        solution.getSelectedNodes().clear();

        solution.notifyUpdate();
        return solution;
    }

    @Override
    public String toString() {
        return "MIDPSOTASeed{}";
    }
}
