package ch.epfl.chacun;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlacedTileTest {

    Tile tile = new Tile(0, Tile.Kind.START,
            new TileSide.Forest(new Zone.Forest(0, Zone.Forest.Kind.PLAIN)),
            new TileSide.Forest(new Zone.Forest(1, Zone.Forest.Kind.PLAIN)),
            new TileSide.Forest(new Zone.Forest(2, Zone.Forest.Kind.PLAIN)),
            new TileSide.Forest(new Zone.Forest(3, Zone.Forest.Kind.PLAIN)));

    @Test
    void placedTileConstructorThrowsOnNullTileRotationOrPos() {

        assertThrows(NullPointerException.class, () -> new PlacedTile(
                null, PlayerColor.BLUE, Rotation.LEFT, Pos.ORIGIN, new Occupant(Occupant.Kind.PAWN, 0)));

        assertThrows(NullPointerException.class, () -> new PlacedTile(
                tile, PlayerColor.BLUE, null, Pos.ORIGIN, new Occupant(Occupant.Kind.PAWN, 0)));

        assertThrows(NullPointerException.class, () -> new PlacedTile(
                tile, PlayerColor.BLUE, Rotation.LEFT, null, new Occupant(Occupant.Kind.PAWN,0)));
    }

    @Test
    void placedTileConstructorCallsSuperConstructor() {

        assertEquals(new PlacedTile(tile, PlayerColor.BLUE, Rotation.LEFT, Pos.ORIGIN, null),
                new PlacedTile(tile,PlayerColor.BLUE, Rotation.LEFT, Pos.ORIGIN));
    }
    @Test
    void id() {
        PlacedTile placedTile = new PlacedTile(
                tile, PlayerColor.BLUE, Rotation.LEFT, Pos.ORIGIN,new Occupant(Occupant.Kind.PAWN,0));
        assertEquals(placedTile.tile().id(),placedTile.id());
    }

    @Test
    void kind() {
        PlacedTile placedTile = new PlacedTile(
                tile, PlayerColor.BLUE, Rotation.LEFT, Pos.ORIGIN, new Occupant(Occupant.Kind.PAWN,0));
        assertEquals(placedTile.tile().kind(),placedTile.kind());
    }

    @Test
    void side() {
        PlacedTile placedTile = new PlacedTile(
                tile, PlayerColor.BLUE, Rotation.LEFT, Pos.ORIGIN, new Occupant(Occupant.Kind.PAWN,0));
        assertEquals(placedTile.tile().w(), placedTile.side(Direction.N));
        assertEquals(placedTile.tile().n(), placedTile.side(Direction.E));
        assertEquals(placedTile.tile().e(), placedTile.side(Direction.S));
        assertEquals(placedTile.tile().s(), placedTile.side(Direction.W));
    }

    @Test
    void zoneWithId() {
        PlacedTile placedTile = new PlacedTile(
                tile, PlayerColor.BLUE, Rotation.LEFT, Pos.ORIGIN, new Occupant(Occupant.Kind.PAWN,50));
        assertThrows(IllegalArgumentException.class, () -> placedTile.zoneWithId(0));
    }

    @Test
    void specialPowerZone() {
        PlacedTile placedTile = new PlacedTile(
                tile, PlayerColor.BLUE, Rotation.LEFT, Pos.ORIGIN, new Occupant(Occupant.Kind.PAWN,50));

        //assertThrows()

    }

    @Test
    void forestZones() {
    }

    @Test
    void meadowZones() {
    }

    @Test
    void riverZones() {
    }

    @Test
    void potentialOccupants() {
    }

    @Test
    void withOccupant() {
    }

    @Test
    void withNoOccupant() {
    }

    @Test
    void idOfZoneOccupiedBy() {
    }

    @Test
    void tile() {
    }

    @Test
    void placer() {
    }

    @Test
    void rotation() {
    }

    @Test
    void pos() {
    }

    @Test
    void occupant() {
    }
}