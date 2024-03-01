package ch.epfl.chacun;

import java.util.*;

public record PlacedTile(Tile tile, PlayerColor placer, Rotation rotation, Pos pos, Occupant occupant) {
    public PlacedTile {
        Objects.requireNonNull(tile);
        Objects.requireNonNull(rotation);
        Objects.requireNonNull(pos);
    }

    public PlacedTile(Tile tile, PlayerColor placer, Rotation rotation, Pos pos) {
        this(tile, placer, rotation, pos, null);
    }

    public int id() {
        return tile.id();
    }

    public Tile.Kind kind() {
        return tile.kind();
    }

    public TileSide side(Direction direction) {
        return switch (direction.rotated(rotation)) {
            case N -> tile.sides().get(0);
            case E -> tile.sides().get(1);
            case S -> tile.sides().get(2);
            case W -> tile.sides().get(3);
        };
    }

    public Zone zoneWithId(int id) {
        for (Zone zone : tile.zones()) {
            if (zone.tileId() == id) {
                return zone;
            }
        }
        throw new IllegalArgumentException();
    }

    public Zone specialPowerZone() {
        for (Zone zone : tile.zones()) {
            if (zone.specialPower() != null) {
                return zone;
            }
        }
        return null;
    }

    public Set<Zone.Forest> forestZones() {
        Set<Zone.Forest> forestSet = new HashSet<>();
        for (Zone zone : tile.zones()) {
            if (zone instanceof Zone.Forest) {
                forestSet.add((Zone.Forest) zone);
            }
        }
        return forestSet;
    }

    public Set<Zone.Meadow> meadowZones() {
        Set<Zone.Meadow> meadowSet = new HashSet<>();
        for (Zone zone : tile.zones()) {
            if (zone instanceof Zone.Meadow) {
                meadowSet.add((Zone.Meadow) zone);
            }
        }
        return meadowSet;
    }

    public Set<Zone.River> riverZones() {
        Set<Zone.River> riverSet = new HashSet<>();
        for (Zone zone : tile.zones()) {
            if (zone instanceof Zone.River) {
                riverSet.add((Zone.River) zone);
            }
        }
        return riverSet;
    }

    public Set<Occupant> potentialOccupants() {

        if (placer == null) {
            return new HashSet<>();
        }

        Set<Occupant> occupantSet = new HashSet<>();

        for (Zone zone : tile.zones()) {
            if (zone instanceof Zone.Forest || zone instanceof Zone.Meadow || zone instanceof Zone.River) {
                occupantSet.add(new Occupant(Occupant.Kind.PAWN, zone.id()));
            }
            if (zone instanceof Zone.River || zone instanceof Zone.Lake) {
                occupantSet.add(new Occupant(Occupant.Kind.HUT, zone.id()));
            }
        }
        return occupantSet;
    }

    public PlacedTile withOccupant(Occupant occupant){
        Preconditions.checkArgument(this.occupant != null);
        return new PlacedTile(this.tile, this.placer, this.rotation, this.pos, occupant);
    }

    public PlacedTile withNoOccupant(){
        return new PlacedTile(this.tile, this.placer, this.rotation, this.pos);
    }

    public int idOfZoneOccupiedBy(Occupant.Kind occupantKind){
        if (occupant.kind() != occupantKind || occupantKind==null){
            return -1;
        } else {
            return occupant.zoneId();
        }
    }
}