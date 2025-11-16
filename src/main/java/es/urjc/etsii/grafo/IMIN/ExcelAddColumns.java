package es.urjc.etsii.grafo.IMIN;

import es.urjc.etsii.grafo.IMIN.model.IMINInstance;
import es.urjc.etsii.grafo.IMIN.model.IMINSolution;
import es.urjc.etsii.grafo.events.AbstractEventStorage;
import es.urjc.etsii.grafo.events.types.SolutionGeneratedEvent;
import es.urjc.etsii.grafo.io.Instance;
import es.urjc.etsii.grafo.io.serializers.excel.ExcelCustomizer;
import es.urjc.etsii.grafo.solution.Solution;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Custom Excel exporter for IMIN experimental results.
 *
 * Generates detailed spreadsheets with solution quality and blocker sets for different
 * budget levels (20, 40, 60, 80, 100), including execution times and selected blocker nodes.
 */
public class ExcelAddColumns<S extends Solution<S,I>, I extends Instance> extends ExcelCustomizer {

    private final AbstractEventStorage<S,I> eventStorage;

    public ExcelAddColumns(AbstractEventStorage<S,I> eventStorage) {
        this.eventStorage = eventStorage;
    }

    public String getStringFromSeedSet(HashSet<Integer> selectedNodes, IMINInstance instance){
        ArrayList<Integer> ordered = new ArrayList<>();
        for(int s:selectedNodes)
            ordered.add(s);
        Collections.sort(ordered);
        String res = "";
        for(int s:ordered)
            res+=instance.convertNodeToReal(s) + " ";
        res+="\n";
        return res;
    }
    /**
     * Customizes Excel workbook by adding a sheet with detailed IMIN results.
     * Exports solution quality, execution time, and blocker sets for multiple budget levels.
     */
    @Override
    public void customize(XSSFWorkbook excelBook) {
        XSSFSheet sheet = excelBook.createSheet("Datos");
            List<SolutionGeneratedEvent> events = eventStorage.getEventsByType(SolutionGeneratedEvent.class).collect(Collectors.toList());
            HashMap<String, SolutionGeneratedEvent> results = new HashMap<>();

            int currentRow = 0;
            Row newRow = sheet.createRow(currentRow);
            newRow.createCell(0, CellType.STRING).setCellValue("Algorithm");
            newRow.createCell(1, CellType.NUMERIC).setCellValue("ID");
            newRow.createCell(2, CellType.STRING).setCellValue("Instance");
            newRow.createCell(3, CellType.NUMERIC).setCellValue("B = 20");
            newRow.createCell(4, CellType.NUMERIC).setCellValue("Time 20");
            newRow.createCell(5, CellType.NUMERIC).setCellValue("B = 40");
            newRow.createCell(6, CellType.NUMERIC).setCellValue("Time 40");
            newRow.createCell(7, CellType.NUMERIC).setCellValue("B = 60");
            newRow.createCell(8, CellType.NUMERIC).setCellValue("Time 60");
            newRow.createCell(9, CellType.NUMERIC).setCellValue("B = 80");
            newRow.createCell(10, CellType.NUMERIC).setCellValue("Time 80");
            newRow.createCell(11, CellType.NUMERIC).setCellValue("B = 100");
            newRow.createCell(12, CellType.NUMERIC).setCellValue("Time 100");
            newRow.createCell(13, CellType.STRING).setCellValue("Seed nodes 20");
            newRow.createCell(14, CellType.STRING).setCellValue("Seed nodes 40");
            newRow.createCell(15, CellType.STRING).setCellValue("Seed nodes 60");
            newRow.createCell(16, CellType.STRING).setCellValue("Seed nodes 80");
            newRow.createCell(17, CellType.STRING).setCellValue("Seed nodes 100");
            currentRow++;

            for (var event : events) {
                String experimentName = event.getAlgorithmName();
                String instanceName = event.getInstanceName();
                String realName = experimentName + '_' + instanceName;
                var solution = (IMINSolution) event.getSolution().orElseThrow();
                if (true){
                    results.put(realName, event);
                    continue;
                }
            }

            for (String r : results.keySet()) {
                var solution = (IMINSolution) results.get(r).getSolution().orElseThrow();
                String nameInstance = results.get(r).getInstanceName();
                String experimentName = results.get(r).getAlgorithmName();
                int id = getId(nameInstance);
                newRow = sheet.createRow(currentRow);
                newRow.createCell(0, CellType.STRING).setCellValue(experimentName);
                newRow.createCell(1, CellType.NUMERIC).setCellValue(id);
                newRow.createCell(2, CellType.STRING).setCellValue(nameInstance);
                newRow.createCell(3, CellType.NUMERIC).setCellValue(solution.getSet20());
                newRow.createCell(4, CellType.NUMERIC).setCellValue(solution.getTime20());
                newRow.createCell(5, CellType.NUMERIC).setCellValue(solution.getSet40());
                newRow.createCell(6, CellType.NUMERIC).setCellValue(solution.getTime40());
                newRow.createCell(7, CellType.NUMERIC).setCellValue(solution.getSet60());
                newRow.createCell(8, CellType.NUMERIC).setCellValue(solution.getTime60());
                newRow.createCell(9, CellType.NUMERIC).setCellValue(solution.getSet80());
                newRow.createCell(10, CellType.NUMERIC).setCellValue(solution.getTime80());
                newRow.createCell(11, CellType.NUMERIC).setCellValue(solution.getSet100());
                newRow.createCell(12, CellType.NUMERIC).setCellValue(solution.getTime100());
                newRow.createCell(13, CellType.STRING).setCellValue(getStringFromSeedSet(solution.getSeedSet20(),solution.getInstance()));
                newRow.createCell(14, CellType.STRING).setCellValue(getStringFromSeedSet(solution.getSeedSet40(),solution.getInstance()));
                newRow.createCell(15, CellType.STRING).setCellValue(getStringFromSeedSet(solution.getSeedSet60(),solution.getInstance()));
                newRow.createCell(16, CellType.STRING).setCellValue(getStringFromSeedSet(solution.getSeedSet80(),solution.getInstance()));
                newRow.createCell(17, CellType.STRING).setCellValue(getStringFromSeedSet(solution.getSeedSet100(),solution.getInstance()));
                currentRow++;
            }
    }

    /**
     * Maps instance names to numeric IDs for organized result presentation.
     */
    private int getId(String nameInstance) {
        int id = 0;
        if(nameInstance.contains("email-Eu-core_1_100_10_SNIMP")){
            id = 1;
        }
        else if(nameInstance.contains("com-youtube.ungraph_1_100_10_SNIMP")){
            id = 2;
        }
        else if(nameInstance.contains("facebook_combined_1_100_10_SNIMP")){
            id = 3;
        }
        else if(nameInstance.contains("Email-EuAll_1_100_10_SNIMP")){
            id = 4;
        }
        else if(nameInstance.contains("twitter_combined_1_100_10_SNIMP")){
            id = 5;
        }
        else if(nameInstance.contains("com-dblp.ungraph_1_100_10_SNIMP")){
            id = 6;
        }
        else if(nameInstance.contains("Wiki-Vote_1_100_10_SNIMP")){
            id = 7;
        }
        else if(nameInstance.contains("web-Stanford_1_100_10_SNIMP")){
            id = 8;
        }
        else if(nameInstance.contains("email-Eu-core_2_100_10_SNIMP")){
            id = 9;
        }
        else if(nameInstance.contains("com-youtube.ungraph_2_100_10_SNIMP")){
            id = 10;
        }
        else if(nameInstance.contains("facebook_combined_2_100_10_SNIMP")){
            id = 11;
        }
        else if(nameInstance.contains("Email-EuAll_2_100_10_SNIMP")){
            id = 12;
        }
        else if(nameInstance.contains("twitter_combined_2_100_10_SNIMP")){
            id = 13;
        }
        else if(nameInstance.contains("com-dblp.ungraph_2_100_10_SNIMP")){
            id = 14;
        }
        else if(nameInstance.contains("Wiki-Vote_2_100_10_SNIMP")){
            id = 15;
        }
        else if(nameInstance.contains("web-Stanford_2_100_10_SNIMP")){
            id = 16;
        }
        return id;
    }
}
