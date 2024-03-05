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
            for (Zone z : area.zones()){
                if (z.equals(zone)){
                    return area;
                }
            }
        }
        throw new IllegalArgumentException();
    }

    public static final class Builder<Z extends Zone>{

        private HashSet<Area<Z>> areaPartition;
        public Builder(ZonePartition<Z> zonePartition){
            areaPartition = new HashSet<>(Set.copyOf(zonePartition.areas()));
        }

        public void addSingleton(Z zone, int openConnections){
            Set<Z> zones = new HashSet<>();
            zones.add(zone);
            areaPartition.add(new Area<>(zones,new ArrayList<>(),openConnections));
        }

        public void addInitialOccupant(Z zone, PlayerColor color){

            for (Area<Z> area : areaPartition){
                Preconditions.checkArgument(!area.isOccupied());
                if (area.zones().contains(zone)){
                    Preconditions.checkArgument(!area.isOccupied());
                    List<PlayerColor> addedOccupant = new ArrayList<>();
                    addedOccupant.add(color);
                    Area<Z> newArea = new Area<Z>(area.zones(),addedOccupant, area.openConnections());
                    areaPartition.remove(area);
                    areaPartition.add(newArea);
                    return;
                }
            }
            throw new IllegalArgumentException();

        }

        public void removeOccupant(Z zone, PlayerColor color){
            for (Area<Z> area : areaPartition){
                Preconditions.checkArgument(area.occupants().contains(color));
                if (area.zones().contains(zone)){
                    List<PlayerColor> removedOccupant = area.occupants();
                    removedOccupant.remove(color);
                    Area<Z> newArea = new Area<Z>(area.zones(),removedOccupant, area.openConnections());
                    areaPartition.remove(area);
                    areaPartition.add(newArea);
                    return;
                }
            }
            throw new IllegalArgumentException();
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
            Area<Z> area1 = null;
            Area<Z> area2 = null;
            for (Area<Z> area : areaPartition){
                if (area.zones().contains(zone1)){
                    area1 = area;
                }
                if (area.zones().contains(zone2)){
                    area2 = area;
                }
                if (area1!=null && area2!= null){
                    area1.connectTo(area2);
                    return;
                }
            }
            throw new IllegalArgumentException();
        }

        public ZonePartition<Z> build(){
            return new ZonePartition<>(areaPartition);
        }
    }
}