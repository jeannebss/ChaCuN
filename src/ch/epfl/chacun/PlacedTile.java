package ch.epfl.chacun;

import java.util.*;

/** A record representing a tile placed on the board
 *
 * @author Jeanne
 * @author Guillaume
 * @param tile the tile placed
 * @param placer the player who placed the tile
 * @param rotation the rotation of the tile
 * @param pos the position of the tile
 * @param occupant the occupant of the tile
 */
public record PlacedTile(Tile tile, PlayerColor placer, Rotation rotation, Pos pos, Occupant occupant) {

    /** Compact constructor of the class PlacedTile
     *
     * @throws NullPointerException if tile, rotation or pos is null
     */
    public PlacedTile {
        Objects.requireNonNull(tile);
        Objects.requireNonNull(rotation);
        Objects.requireNonNull(pos);
    }

    /** Constructor of the class PlacedTile without occupant
     *
     * @param tile the tile placed
     * @param placer the player who placed the tile
     * @param rotation the rotation of the tile
     * @param pos the position of the tile
     */
    public PlacedTile(Tile tile, PlayerColor placer, Rotation rotation, Pos pos) {
        this(tile, placer, rotation, pos, null);
    }

    /** Getter for the id of the tile
     *
     * @return the id of the tile
     */
    public int id() {
        return tile.id();
    }

    /** Getter for the kind of the tile
     *
     * @return the kind of the tile
     */
    public Tile.Kind kind() {
        return tile.kind();
    }

    /** Getter for the side of the tile
     *
     * @param direction the direction of the side
     * @return the side of the tile
     */
    public TileSide side(Direction direction) {
        int ordinal = direction.rotated(rotation.negated()).ordinal();
        return tile.sides().get(ordinal);
    }

    /** Getter for the zone with the id
     *
     * @param id the id of the zone
     * @throws IllegalArgumentException if the zone with the id does not exist
     * @return the zone with the id
     */
    public Zone zoneWithId(int id) {
        for (Zone zone : tile.zones()) {
            if (zone.id() == id) {
                return zone;
            }
        }
        throw new IllegalArgumentException();
    }

    /** Getter for the zone with a special power
     *
     * @return the zone with a special power, or null if there is no zone with a special power
     */
    public Zone specialPowerZone() {
        for (Zone zone : tile.zones()) {
            if (zone.specialPower() != null) {
                return zone;
            }
        }
        return null;
    }

    /** Getter for the Forest zones
     *
     * @return a set containing all the forest zones
     */
    public Set<Zone.Forest> forestZones() {
        Set<Zone.Forest> forestSet = new HashSet<>();
        for (Zone zone : tile.zones()) {
            if (zone instanceof Zone.Forest) {
                forestSet.add((Zone.Forest) zone);
            }
        }
        return forestSet;
    }

    /** Getter for the Meadow zones
     *
     * @return a set containing all the meadow zones
     */
    public Set<Zone.Meadow> meadowZones() {
        Set<Zone.Meadow> meadowSet = new HashSet<>();
        for (Zone zone : tile.zones()) {
            if (zone instanceof Zone.Meadow) {
                meadowSet.add((Zone.Meadow) zone);
            }
        }
        return meadowSet;
    }

    /** Getter for the River zones
     *
     * @return a set containing all the river zones
     */
    public Set<Zone.River> riverZones() {
        Set<Zone.River> riverSet = new HashSet<>();
        for (Zone zone : tile.zones()) {
            if (zone instanceof Zone.River) {
                riverSet.add((Zone.River) zone);
            }
        }
        return riverSet;
    }

    /** Getter for the potential occupants of the tile
     *
     * @return a set containing all the potential occupants of the tile, or an empty set if the placer is null
     */
    public Set<Occupant> potentialOccupants() {
        Set<Occupant> occupantSet = new HashSet<>();

        if (placer != null) {
            for (Zone zone : tile.zones()) {
                if (zone instanceof Zone.Forest || zone instanceof Zone.Meadow || zone instanceof Zone.River) {
                    occupantSet.add(new Occupant(Occupant.Kind.PAWN, zone.id()));
                }
                if (zone instanceof Zone.River river && !river.hasLake() || zone instanceof Zone.Lake) {
                    occupantSet.add(new Occupant(Occupant.Kind.HUT, zone.id()));
                }
            }
        }
        return occupantSet;
    }

    /** Adds an occupant to the tile
     *
     * @param occupant the occupant to add
     * @throws IllegalArgumentException if the tile already has an occupant
     * @return a new PlacedTile with the occupant added
     */
    public PlacedTile withOccupant(Occupant occupant){
        Preconditions.checkArgument(this.occupant == null);
        return new PlacedTile(this.tile, this.placer, this.rotation, this.pos, occupant);
    }

    public PlacedTile withNoOccupant(){
        return new PlacedTile(this.tile, this.placer, this.rotation, this.pos);
    }

    public int idOfZoneOccupiedBy(Occupant.Kind occupantKind){
        if ( occupant!=null && occupant.kind() == occupantKind ){
            return occupant.zoneId();
        } else {
            return -1;
        }
    }
}