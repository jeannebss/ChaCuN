package ch.epfl.chacun;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A record representing a partition of the zones of a tile
 *
 * @param <Z> the type of the zones
 * @param areas the areas of the partition
 */
public record ZonePartition<Z extends Zone>(Set<Area<Z>> areas) {

    /**
     * Constructs a zone partition with the given areas
     * Makes the areas immutable
     *
     * @param areas the areas of the partition
     */
    public ZonePartition{
        areas = Set.copyOf(areas);
    }

    /**
     * Constructs a zone partition with an empty set of areas
     */
    public ZonePartition(){
        this(new HashSet<>());
    }

    /**
     * Returns the area containing the given zone
     *
     * @param zone the zone to search for
     * @return the area containing the zone
     * @throws IllegalArgumentException if the zone is not in any area
     */
    public Area<Z> areaContaining(Z zone){
        for (Area<Z> area : areas){
            if(area.zones().contains(zone))
                return area;
        }
        throw new IllegalArgumentException();
    }

    /**
     * A builder for a zone partition
     *
     * @param <Z> the type of the zones
     */
    public static final class Builder<Z extends Zone>{

        private final HashSet<Area<Z>> areaPartition;

        /**
         * Constructs a builder with the given zone partition
         *"
         * @param zonePartition the zone partition to build on
         */
        public Builder(ZonePartition<Z> zonePartition){
            areaPartition = new HashSet<>(zonePartition.areas);
        }

        /** Adds a singleton area to the partition
         *
         * @param zone the zone of the area to add
         * @param openConnections the number of open connections of the area
         */
        public void addSingleton(Z zone, int openConnections){
            areaPartition.add(new Area<>(Set.of(zone),new ArrayList<>(),openConnections));
        }

        /** Add an initial occupant to the area containing the given zone
         * The occupant is of the given color
         *
         * @param zone the zone to add the occupant to
         * @param color the color of the occupant
         * @throws IllegalArgumentException if the area is already occupied
         */
        public void addInitialOccupant(Z zone, PlayerColor color){
            Area<Z> area = searchForArea(zone);
            Preconditions.checkArgument(!area.isOccupied());

            Area<Z> newArea = new Area<>(area.zones(),List.of(color), area.openConnections());
            areaPartition.remove(area);
            areaPartition.add(newArea);
        }

        /** Removes an occupant from the area containing the given zone
         * The occupant is of the given color
         *
         * @param zone the zone to remove the occupant from
         * @param color the color of the occupant
         * @throws IllegalArgumentException if the area does not contain the occupant
         */
        public void removeOccupant(Z zone, PlayerColor color){
            Area<Z> area = searchForArea(zone);
            Preconditions.checkArgument(area.occupants().contains(color));

            List<PlayerColor> removedOccupant = new ArrayList<>(List.copyOf(area.occupants()));
            removedOccupant.remove(color);
            Area<Z> newArea = new Area<>(area.zones(),removedOccupant, area.openConnections());
            areaPartition.remove(area);
            areaPartition.add(newArea);
        }

        /** Removes all occupants from the area given
         *
         * @param area the area to remove all occupants from
         * @throws IllegalArgumentException if the area does not exist
         */
        public void removeAllOccupantsOf(Area<Z> area){
            Preconditions.checkArgument(areaPartition.contains(area));

            areaPartition.removeIf(areaOfAreas -> areaOfAreas.equals(area));
            Area<Z> newArea = new Area<>(area.zones(), new ArrayList<>(), area.openConnections());
            areaPartition.add(newArea);
        }

        /** Unions the areas containing the given zones
         *
         * @param zone1 the first zone
         * @param zone2 the second zone
         */
        public void union(Z zone1, Z zone2){
            Area<Z> area1 = searchForArea(zone1);
            Area<Z> area2 = searchForArea(zone2);
            Area<Z> mergedAreas = area1.connectTo(area2);
            areaPartition.remove(area1);
            areaPartition.remove(area2);
            areaPartition.add(mergedAreas);
        }

        /** Returns the area containing the given zone
         *
         * @param zone the zone to search for
         * @return the area containing the zone
         * @throws IllegalArgumentException if the zone is not in any area
         */
        private Area<Z> searchForArea(Z zone){
            for (Area<Z> area : areaPartition){
                if (area.zones().contains(zone)){
                    return area;
                }
            }
            throw new IllegalArgumentException();
        }

        /** Builds the zone partition
         *
         * @return the zone partition
         */
        public ZonePartition<Z> build(){
            return new ZonePartition<>(areaPartition);
        }
    }
}