import java.io.File;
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

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new File(
                "data/Tour Divide 2026 Bikepacking Route Example GPX.gpx"));

        NodeList nodes = doc.getElementsByTagName("trkpt");
        System.out.println("Found " + nodes.getLength() + " points");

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
    }
}