package ch.epfl.chacun;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A record representing a tile
 *
 * @author Jeanne
 * @author Guillaume
 * @param id the id of the tile
 * @param kind the kind of the tile
 * @param n the north side of the tile
 * @param e the east side of the tile
 * @param s the south side of the tile
 * @param w the west side of the tile
 */
public record Tile(int id, Kind kind, TileSide n, TileSide e, TileSide s, TileSide w) {

    // An enumeration of the kinds of tiles
    public enum Kind{
        START,
        NORMAL,
        MENHIR
    }

    /** Returns the sides of the tile
     *
     * @return the sides of the tile
     */
    public List<TileSide> sides(){
        return List.of(n, e, s, w);
    }

    /** Returns the zones of the tile that touch the edges of the tile
     * The lakes are not included in the returned set
     *
     * @return the zones of the sides of the tile
     */
    public Set<Zone> sideZones(){

        Set<Zone> zones = new java.util.HashSet<>(Set.of());

        for( TileSide tileSide : sides()){
            zones.addAll(tileSide.zones());
        }
        return zones;
    }

    /** Returns all the zones of the tile, lakes included
     *
     * @return the zones of the tile
     */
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
        return zones;
    }
}