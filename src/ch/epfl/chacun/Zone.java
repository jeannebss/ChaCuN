package ch.epfl.chacun;

import java.util.List;

/** Sealed interface for the zones of the game
 *
 * The zones are divided into 4 types: forest, meadow, lake and river
 * Each type of zone has its own record class
 * @author Jeanne
 * @author Guillaume
 */
public sealed interface Zone {



    // List of special powers
    enum SpecialPower {
        //There is a shaman on the Zone
        SHAMAN,
        //There is a logBoat on the Zone
        LOGBOAT,
        //There is a hunting trap on the Zone
        HUNTING_TRAP,
        //There is a pit trap on the Zone
        PIT_TRAP,
        //There is a wildfire on the Zone
        WILD_FIRE,
        //There is a raft on the Zone
        RAFT
    }

    /**
     * The tile id of the zone
     *
     * @param zoneId the zone id
     * @return the tile id
     */
    static int tileId(int zoneId) {
        return zoneId / 10;
    }

    /**
     * The local id of the zone
     *
     * @param zoneId the zone id
     * @return the local id
     */
    static int localId(int zoneId) {
        return zoneId % 10;
    }

    // abstract methods for the id of the zone
    int id();

    /** default methods for the tile id of the zone
     *
     * @return the tile id
     */
    default int tileId() {
        return tileId(id());
    }

    /** default methods for the local id of the zone
     *
     * @return the local id
     */
    default int localId(){
        return localId(id());
    }

    /** default methods for the special power of the zone
     *
     * @return null by default
     */
    default SpecialPower specialPower(){
        return null;
    }

    // record classes for each type of zone

    /** record class for the forest zone
     *
     * @param id the id of the zone
     * @param kind the kind of forest
     */
    record Forest(int id, Kind kind) implements Zone {

        // enum for the kind of forest
        public enum Kind {
            //The forest is plain
            PLAIN,
            //There are menhirs in the forest
            WITH_MENHIR,
            //There are mushrooms in the forest
            WITH_MUSHROOMS
        }
    }

    /** record class for the meadow zone
     *
     * @param id the id of the zone
     * @param animals the list of animals in the meadow
     * @param specialPower the special power of the zone
     */
    record Meadow(int id, List<Animal> animals, SpecialPower specialPower) implements Zone {

        // Compact constructor that makes the list of animals unmodifiable
        public Meadow {
            animals = List.copyOf(animals);
        }
    }

    // sealed interface for the water zones
    sealed interface Water extends Zone {

        // abstract methods for the fish count
        int fishCount();
    }

    /** record class for the lake zone
     *
     * @param id the id of the zone
     * @param fishCount the number of fish in the lake
     * @param specialPower the special power of the zone
     */
    record Lake(int id, int fishCount, SpecialPower specialPower) implements Water {}

    /** record class for the river zone
     *
     * @param id the id of the zone
     * @param fishCount the number of fish in the river
     * @param lake the lake the river is connected to
     */
    record River(int id, int fishCount, Lake lake) implements Water {

        /** boolean method to know if the river is connected to a lake
         *
         * @return true if the river is connected to a lake, false otherwise
         */
        public boolean hasLake() {
            return lake != null;
        }
    }
}