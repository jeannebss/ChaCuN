package ch.epfl.chacun;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record Tile(int id, Kind kind, TileSide n, TileSide e, TileSide s, TileSide w) {
    public enum Kind{
        START,
        NORMAL,
        MENHIR
    }

    public List<TileSide> sides(){
        return List.of(n, e, s, w);
    }

    public Set<Zone> sideZones(){

        Set<Zone> zones = new java.util.HashSet<>(Set.of());

        for( TileSide tileSide : sides()){
            zones.addAll(tileSide.zones());
        }
        return zones;
    }

    public Set<Zone> zones(){

        Set<Zone> zones = new HashSet<>();

        for( Zone zone : sideZones()){
            zones.add(zone);
            if (zone instanceof Zone.River river){
                if(river.hasLake()){
                    zones.add(river.lake());
                }
            }
        }
        return sideZones();
    }
}
