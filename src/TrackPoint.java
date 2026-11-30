/**
 * TrackPoint
 *
 * This file allows for the storage of a point of latitude and longitude, as well as elevation
 * within a single element. It also contains a helper method to output whether a point
 * has an elevation value (as the elevation value is technically not necessary)
 *
 * @author Nate Bergmann, CS 193
 *
 * @version November 29, 2026
 *
 */

public record TrackPoint(double latitude, double longitude, double elevation) {

    // This method checks whether a point has elevation. Because 0m is a valid elevation,
    // no elevation in the file would result in the elevation being parsed as a null NaN
    public boolean hasElevation() {
        return !Double.isNaN(elevation);
    }


}