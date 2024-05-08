package ch.epfl.chacun;

import java.util.Objects;

/** The class that represents an occupant
 *
 * @author Jeanne
 * @author Guillaume
 * @param kind the kind of the occupant
 * @param zoneId the id of the zone where the occupant is
 */
public record Occupant(Kind kind, int zoneId) {

    // The different kinds of occupants
    public enum Kind {
        // The pawn occupant
        PAWN,
        // The hut occupant
        HUT
    }

    /** The constructor of the class
     *
     * @param kind the kind of the occupant
     * @param zoneId the id of the zone where the occupant is
     * @throws NullPointerException if the kind is null
     * @throws IllegalArgumentException if the zoneId is negative
     */
    public Occupant {
        Objects.requireNonNull(kind);
        Preconditions.checkArgument(zoneId>=0);
    }

    /** The method that returns the number of occupants in a zone
     *
     * @param kind the kind of the occupant
     * @return the number of occupants for a kind
     */
    public static int occupantsCount(Kind kind){
        return switch (kind) {
            case PAWN -> 5;
            case HUT -> 3;
        };
    }
}