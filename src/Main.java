import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Main
 *
 * This main method allows the program to take a currently hardcoded gpx file, and parse the
 * file into a manageable ArrayList of TrackPoints, giving way for the ability for future
 * manipulation of the GPX data.
 *
 * @author Nate Bergmann, CS 193
 *
 * @version November 29, 2026
 *
 */

public class Main {
    public static void main(String[] args) throws Exception {

        String[] exampleFile = {"data/Tour Divide 2026.gpx",
                "data/GAWR-Steel.gpx",
                "data/Michigan Expedition.gpx"};

        int testFile;
        try {
            testFile = Integer.parseInt(IO.readln(
                    "\nEnter file you wish to test (1-3):\n\n"));
        } catch (NumberFormatException e){
            testFile = 2;
        }

        IO.println();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc;

        String fileName;

        try {
            doc = builder.parse(new File(
                    exampleFile[testFile - 1]));
            fileName = exampleFile[testFile - 1];
        } catch (FileNotFoundException | ArrayIndexOutOfBoundsException e)
        {
            doc = builder.parse(new File(
                    exampleFile[2]));
            fileName = exampleFile[2];
        }

        IO.println("Loading File " + fileName + "\n");

        NodeList nodes = doc.getElementsByTagName("trkpt");

        ArrayList<TrackPoint> points = new ArrayList<>();

        for (int i = 0; i < nodes.getLength(); i++){

            Element p  = (Element) nodes.item(i);

            double elevation = Double.NaN;
            NodeList altitude = p.getElementsByTagName("ele");
            if (altitude.getLength() > 0){
                elevation = Double.parseDouble(altitude.item(0).getTextContent());
            }

            points.add(new TrackPoint(Double.parseDouble(p.getAttribute("lat")),
                    Double.parseDouble(p.getAttribute("lon")),
                    elevation));
        }

        ArrayList<ArrayList<TrackPoint>> days = splitToDays(points, 80000);

        IO.println("Total Days: " + days.size());

        IO.println();

        printTable(days);

    }

    /**
     * Haversine Method
     *
     * Calculates the distance in meters between two TrackPoints, and outputs the distance
     * as a double
     *
     */

    private static double haversine(TrackPoint p1, TrackPoint p2){

        final double EARTH_RAD = 6371000;

        double lat1 = Math.toRadians(p1.latitude());
        double lat2 = Math.toRadians(p2.latitude());
        double dLat = Math.toRadians(p2.latitude() - p1.latitude());

        double dLon = Math.toRadians(p2.longitude() - p1.longitude());

        double a = Math.pow(Math.sin(dLat / 2), 2) +
                Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(dLon / 2), 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return c * EARTH_RAD;
    }

    /**
     * splitToDays Method
     *
     * This method accepts an arraylist of TrackPoints, and a target distance (Double meters).
     * Using these, it splits the total route points into individual day arraylists. The program
     * then returns a full route arraylist of these day arraylists of trackpoints.
     *
     */

    private static ArrayList<ArrayList<TrackPoint>> splitToDays(
            ArrayList<TrackPoint> points, double target){
        ArrayList<ArrayList<TrackPoint>> outList = new ArrayList<>();
        ArrayList<TrackPoint> currentDayList = new ArrayList<>();
        double dayDistance = 0;
        double totalDistance = 0;

        for (int i = 0; i < points.size(); i++){
            currentDayList.add(points.get(i));
            if (i > 0){
                dayDistance += haversine(points.get(i-1), points.get(i));
                totalDistance += haversine(points.get(i-1), points.get(i));
                if (dayDistance >= target){
                    dayDistance = 0;
                    outList.add(currentDayList);
                    currentDayList = new ArrayList<>();
                }
            }
        }

        if (!currentDayList.isEmpty()){
            outList.add(currentDayList);
        }

        return outList;

    }

    /**
     * CalculateElevation Method
     *
     * Calculates the elevation over the course of a day (ArrayList of trackpoints). It adds
     * all the changes in elevation up and down, while removing from a threshold to ensure
     * random noise doesn't ruin the data, and were getting mostly real elevation data.
     *
     */

    private static double[] calculateElevation(ArrayList<TrackPoint> points, double threshold){
        double gain = 0;
        double loss = 0;
        double ref = Double.NaN;

        for (int i = 0; i < points.size(); i++){

            if (!points.get(i).hasElevation()){
                continue;
            }
            if (Double.isNaN(ref)){
                ref = points.get(i).elevation();
            }

            double dif = points.get(i).elevation() - ref;

            if (Math.abs(dif) > threshold){
                if (dif > 0){
                    gain += dif;
                } else {
                    loss -= dif;
                }
                ref = points.get(i).elevation();
            }
        }

        return new double[]{gain, loss};
    }

    /**
     * PrintTable Method
     *
     * Outputs the data for a set of days in a nice stylized chart
     *
     */

    private static void printTable(ArrayList<ArrayList<TrackPoint>> days){
        System.out.printf("| %-3s | %13s | %8s | %8s |%n",
                "Day", "Distance (km)", "Gain (m)", "Loss (m)");
        for (int i = 0; i < days.size(); i++){
            ArrayList<TrackPoint> d = days.get(i);
            double dayDistance = 0;
            for (int j = 0; j < d.size(); j++){
                if (j > 0){
                    dayDistance += haversine(d.get(j-1), d.get(j));
                }
            }
            double[] elev = calculateElevation(d, 3);
            System.out.printf("| %3d | %11.3f  | %8.1f | %8.1f |%n", i+1, dayDistance/1000, elev[0], elev[1]);
        }
        IO.println();
    }
}