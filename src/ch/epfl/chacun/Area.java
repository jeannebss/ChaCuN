package ch.epfl.chacun;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * A record representing an area of a tile
 *
 * @author Jeanne
 * @author Guillaume
 * @param <Z> the type of the zone
 * @param zones the zones of the area
 * @param occupants the occupants of the area
 * @param openConnections the open connections of the area
 */
public record Area<Z extends Zone>(Set<Z> zones, List<PlayerColor> occupants, int openConnections) {

    /**
     * Constructs an area with the given zones, occupants and open connections
     * Sorts the occupants by their ordinal value
     * makes the zones and occupants immutable
     *
     * @param zones the zones of the area
     * @param occupants the occupants of the area
     * @param openConnections the open connections of the area
     * @throws IllegalArgumentException if the number of open connections is negative
     */
    public Area {
        Preconditions.checkArgument(openConnections >= 0);
        zones = Set.copyOf(zones);
        List<PlayerColor> sortedOccupants = new ArrayList<>(occupants);
        occupants = List.copyOf(sortedOccupants.stream().sorted().toList());
    }

    /**
     * Returns whether the forest contains a menhir or not
     *
     * @param forest the forest to check
     * @return true if the forest contains a menhir, false otherwise
     */
    public static boolean hasMenhir(Area<Zone.Forest> forest) {
        for (Zone.Forest zone : forest.zones()) {
            if (zone.kind() == Zone.Forest.Kind.WITH_MENHIR)
                return true;

        }
        return false;

    }

    /**
     * Counts the number of mushrooms groups in the forest
     *
     * @param forest the forest to check
     * @return the number of mushroom groups in the fores
     */
    public static int mushroomGroupCount(Area<Zone.Forest> forest) {
        int count = 0;
        for (Zone.Forest zone : forest.zones()) {
            if (zone.kind() == Zone.Forest.Kind.WITH_MUSHROOMS) {
                count += 1;
            }
        }
        return count;
    }

    /**
     * Get the set of animals that are in the meadow and not cancelled
     * Use of flatMap in order to get a complete stream of every animal in different sets
     *
     * @param meadow the meadow to check
     * @param cancelledAnimals the animals to cancel
     *
     * @return the set of animals in the meadow that are not in the cancelledAnimals set
     */
    public static Set<Animal> animals(Area<Zone.Meadow> meadow, Set<Animal> cancelledAnimals) {
        return meadow.zones().stream()
                .flatMap(zone -> zone.animals().stream())
                .filter(animal -> !cancelledAnimals.contains(animal))
                .collect(Collectors.toSet());
    }

    /**
     * Counts the number of fish in the river
     *
     * @param river the river to check
     * @return the number of fish in the river
     */
    public static int riverFishCount(Area<Zone.River> river) {
        Set<Zone.Lake> lakes = new HashSet<>();
        int count = 0;
        for (Zone.River zone : river.zones()) {
            if (zone.hasLake() && lakes.add(zone.lake())) {
                count += zone.lake().fishCount();
            }
            count += zone.fishCount();
        }
        return count;
    }

    /**
     * Counts the number of fish in the river system
     *
     * @param riverSystem the river system to check
     * @return the number of fish in the river system
     */
    public static int riverSystemFishCount(Area<Zone.Water> riverSystem) {
        int count = 0;
        for (Zone.Water zone : riverSystem.zones) {
            count += zone.fishCount();
        }
        return count;

    }


    /**
     * Counts the number of lakes in the river system
     *
     * @param riverSystem the river system to check
     * @return the number of lakes in the river system
     */
    public static int lakeCount(Area<Zone.Water> riverSystem) {
        int count = 0;
        for (Zone.Water zone : riverSystem.zones()) {
            if (zone instanceof Zone.Lake) {
                count++;
            }
        }
        return count;

    }

    /**
     * Checks if the area is closed
     *
     * @return true if the area has no openConnections, false otherwise
     */
    public boolean isClosed() {
        return openConnections == 0;
    }

    /**
     * Checks if the area is occupied
     *
     * @return true if the area list of occupants is not empty, false otherwise
     */
    public boolean isOccupied() {
        return !occupants.isEmpty();
    }

    /**
     * Checks if the area is majority occupied and if so, returns the set concerned
     *
     * @return the set of player colors that are the majority occupants of the area, null if there is no majority
     */
    public Set<PlayerColor> majorityOccupants() {
        int[] table = new int[PlayerColor.ALL.size()];
        for (PlayerColor playerColor : occupants) table[playerColor.ordinal()]++;

        int max = Arrays.stream(table).max().orElse(0);

         Set<PlayerColor> playerColors = IntStream.range(0, table.length)
                .filter(i -> table[i] == max)
                .mapToObj(PlayerColor.ALL::get)
                .filter(occupants::contains)
                .collect(Collectors.toSet());

        return playerColors.isEmpty() ? new HashSet<>() : playerColors;
    }

    /**
     * Connects the area to another area
     *
     * @param that the area to connect to
     * @return a new area that is the union of the two areas
     */
    public Area<Z> connectTo(Area<Z> that){
        if (this.equals(that)){
            return new Area<>(zones,occupants,openConnections-2);
        } else {
            Set<Z> allZones = new HashSet<>(List.copyOf(zones));
            allZones.addAll(List.copyOf(that.zones));
            List<PlayerColor> allOccupants = new ArrayList<>(List.copyOf(occupants));
            allOccupants.addAll(List.copyOf(that.occupants));
            return new Area<>(allZones,allOccupants,openConnections + that.openConnections -2);
        }
    }

    /**
     * Creates an area with the given occupant
     *
     * @param occupant the occupant to add
     * @return a new area with the given occupant
     */
    public Area<Z> withInitialOccupant(PlayerColor occupant){
        Preconditions.checkArgument(!isOccupied());
        List<PlayerColor> occupantsWithTheNewOne = new ArrayList<>(List.copyOf(occupants));
        occupantsWithTheNewOne.add(occupant);
        return new Area<>(zones,occupantsWithTheNewOne,openConnections);
    }


    /**
     * Creates an area without the given occupant
     *
     * @param occupant the occupant to remove
     * @return a new area without the given occupant
     */
    public Area<Z> withoutOccupant(PlayerColor occupant){
        Preconditions.checkArgument(occupants.contains(occupant));
        List<PlayerColor> occupantsWithoutOne = new ArrayList<>(List.copyOf(occupants));
        occupantsWithoutOne.remove(occupant);
        return new Area<>(zones, occupantsWithoutOne, openConnections);
    }

    /**
     * Creates an area without any occupants
     *
     * @return a new area without any occupants
     */
    public Area<Z> withoutOccupants(){
        return new Area<>(zones,new ArrayList<>(),openConnections);
    }

    /**
     * Get the tiles' ids of the area
     *
     * @return a set of the ids of the tiles forming the area
     */
    public Set<Integer> tileIds(){
        Set<Integer> set = new HashSet<>();
        for (Zone zone : zones){
            set.add(Zone.tileId(zone.id()));
        }
        return set;


    }

    /**
     * Get the zone with the given special power
     *
     * @param specialPower the special power to look for
     * @return the zone with the given special power, null if there is none
     */
    public Zone zoneWithSpecialPower(Zone.SpecialPower specialPower){
        for (Zone zone : zones){
            if (zone.specialPower() != null && zone.specialPower().equals(specialPower)){
                return zone;
            }
        }
        return null;
    }
}