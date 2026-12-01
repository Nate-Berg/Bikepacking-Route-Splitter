import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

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

        String fileName;
        double targetKM;

        try {
            fileName = args[0];
            targetKM = Double.parseDouble(args[1]);
            if (targetKM <= 0){
                throw new Exception("Please enter a number greater than zero.");
            }
        } catch (IndexOutOfBoundsException e){
            throw new Exception("\nPlease enter two args with your command.\n" +
                    "Example: java main.java \"File_Name.gpx\" [Target daily KM]");
        } catch (NumberFormatException e){
            throw new Exception("Please enter a valid number of KMs per day as second input.\n" +
                    "Examples: 80, 110.5, 17");
        }

        IO.println();

        ArrayList<TrackPoint> points = parseFile(fileName);

        ArrayList<ArrayList<TrackPoint>> days = splitToDays(points, targetKM * 1000);

        IO.println("Total Days: " + days.size());

        IO.println();

        printTable(days);

    }

    /**
     * ParseFile Method
     *
     * Method used to parse the file inputted by the user into an arraylist of trackpoints
     *
     */

    private static ArrayList<TrackPoint> parseFile(String fileName) {

        IO.println("Loading File " + fileName + "\n");
        IO.println();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        Document doc;

        try {
            DocumentBuilder builder = factory.newDocumentBuilder();
            doc = builder.parse(new File("../data/" + fileName));;
        } catch (IOException | SAXException | ParserConfigurationException e) {
            throw new RuntimeException(e);
        }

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

        return points;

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

        double totalDistance = 0;

        for (int i = 0; i < points.size(); i++){
            if (i > 0){
                totalDistance += haversine(points.get(i-1), points.get(i));
            }
        }

        int days = Math.toIntExact(Math.round(totalDistance / target));

        double adjustedTarget = Math.max(1, totalDistance/days);

        ArrayList<ArrayList<TrackPoint>> outList = new ArrayList<>();
        ArrayList<TrackPoint> currentDayList = new ArrayList<>();
        double dayDistance = 0;

        for (int i = 0; i < points.size(); i++) {
            currentDayList.add(points.get(i));
            if (i > 0) {
                dayDistance += haversine(points.get(i - 1), points.get(i));
                if (dayDistance >= adjustedTarget && outList.size() < days - 1) {
                    outList.add(currentDayList);
                    currentDayList = new ArrayList<>();
                    currentDayList.add(points.get(i));
                    dayDistance = 0;
                }
            }
        }
        outList.add(currentDayList);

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

    private static double[] calculateElevation(ArrayList<TrackPoint> points){

        double gain = 0;
        double loss = 0;

        //How many points to the left and right of the current point should be averaged
        int pointBuffer = 10;

        double ref = Double.NaN;

        for (int i = 0; i < points.size(); i++){

            int lowBound = Math.max(0, i - pointBuffer);
            int highBound = Math.min(points.size() - 1, i + pointBuffer);

            double elevationSum = 0;
            int pointsCounted = 0;

            for (int j = lowBound; j < highBound; j++){
                if (!points.get(j).hasElevation()){
                    continue;
                }
                elevationSum += points.get(j).elevation();
                pointsCounted++;
            }

            double estimatedPointElevation = elevationSum / pointsCounted;

            if (Double.isNaN(ref)){
                ref = points.get(i).elevation();
            }

            double dif = points.get(i).elevation() - ref;

            if (dif > 0){
                gain += dif;
            } else {
                loss -= dif;
            }

            ref = points.get(i).elevation();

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
            double[] elev = calculateElevation(d);
            System.out.printf("| %3d | %11.3f  | %8.1f | %8.1f |%n", i+1, dayDistance/1000, elev[0], elev[1]);
        }
        IO.println();
    }
}