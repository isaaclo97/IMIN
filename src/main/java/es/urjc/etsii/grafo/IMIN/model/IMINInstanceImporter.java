package es.urjc.etsii.grafo.IMIN.model;

import es.urjc.etsii.grafo.io.InstanceImporter;

import java.io.BufferedReader;
import java.io.IOException;

/**
 * Handles importing IMIN problem instances from files.
 * Delegates parsing to IMINInstance constructor for immutable instance creation.
 */
public class IMINInstanceImporter extends InstanceImporter<IMINInstance> {

    @Override
    public IMINInstance importInstance(BufferedReader reader, String filename) throws IOException {
        var instance = new IMINInstance(filename, reader);
        return instance;
    }
}
