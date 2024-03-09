package ch.epfl.chacun;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record ZonePartition<Z extends Zone>(Set<Area<Z>> areas) {

    public ZonePartition{
        areas = Set.copyOf(areas);
    }
    public ZonePartition(){
        this(new HashSet<>());
    }

    public Area<Z> areaContaining(Z zone){
        for (Area<Z> area : areas){
            if(area.zones().contains(zone))
                return area;
        }
        throw new IllegalArgumentException();
    }

    public static final class Builder<Z extends Zone>{

        private HashSet<Area<Z>> areaPartition;
        public Builder(ZonePartition<Z> zonePartition){
            areaPartition = new HashSet<>(Set.copyOf(zonePartition.areas));
        }

        public void addSingleton(Z zone, int openConnections){
            Set<Z> zones = new HashSet<>();
            zones.add(zone);
            areaPartition.add(new Area<>(zones,new ArrayList<>(),openConnections));
        }

        public void addInitialOccupant(Z zone, PlayerColor color){
            Area<Z> area = searchForArea(zone);
            Preconditions.checkArgument(!area.isOccupied());

            List<PlayerColor> addedOccupant = new ArrayList<>();
            addedOccupant.add(color);
            Area<Z> newArea = new Area<Z>(area.zones(),addedOccupant, area.openConnections());
            areaPartition.remove(area);
            areaPartition.add(newArea);








        }

        public void removeOccupant(Z zone, PlayerColor color){
            Area<Z> area = searchForArea(zone);
            Preconditions.checkArgument(area.occupants().contains(color));

            List<PlayerColor> removedOccupant = new ArrayList<>(List.copyOf(area.occupants()));
            removedOccupant.remove(color);
            Area<Z> newArea = new Area<Z>(area.zones(),removedOccupant, area.openConnections());
            areaPartition.remove(area);
            areaPartition.add(newArea);


        }

        public void removeAllOccupantsOf(Area<Z> area){
            for (Area<Z> areaOfAreas : areaPartition){
                if (areaOfAreas.equals(area)){
                    Area<Z> newArea = new Area<Z>(area.zones(),new ArrayList<>(), area.openConnections());
                    areaPartition.remove(area);
                    areaPartition.add(newArea);
                    return;
                }
            }
            throw new IllegalArgumentException();
        }

        public void union(Z zone1, Z zone2){
            Area<Z> area1 = searchForArea(zone1);
            Area<Z> area2 = searchForArea(zone2);
            Area<Z> mergedAreas = area1.connectTo(area2);
            areaPartition.remove(area1);
            areaPartition.remove(area2);
            areaPartition.add(mergedAreas);


        }
        private Area<Z> searchForArea(Z zone){
            for (Area<Z> area : areaPartition){
                if (area.zones().contains(zone)){
                    return area;
                }
            }
            throw new IllegalArgumentException();
        }

        public ZonePartition<Z> build(){
            return new ZonePartition<>(areaPartition);
        }
    }
}