package ch.epfl.chacun;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Represents the board of the game
 * Immutable class
 *
 * @author Jeanne
 * @author Guillaume
 **/

public final class Board {

    private final PlacedTile[] placedTiles;
    private final int[] tilesIndex;
    private final ZonePartitions boardZones;
    private final Set<Animal> canceledAnimals;

    // The reach of the board
    public static final int REACH = 12;
    public static final int SIZE = 625;
    public static final int SIDE_SIZE = 25;

    // An empty board
    public static final Board EMPTY = new Board(
            new PlacedTile[SIZE],
            new int[0],
            ZonePartitions.EMPTY,
            new HashSet<>());

    /** The constructor of the class
     *
     * @param placedTiles the list of placed tiles
     * @param tilesIndex the list of indexes of the placed tiles
     * @param boardZones the partition of the placed tiles' zones
     * @param canceledAnimals the set of canceled animals
     */
    private Board(PlacedTile[] placedTiles, int[] tilesIndex,
                  ZonePartitions boardZones, Set<Animal> canceledAnimals) {
        this.placedTiles = placedTiles;
        this.tilesIndex = tilesIndex;
        this.boardZones = boardZones;
        this.canceledAnimals = canceledAnimals;
    }

    /** Getter for the placed tile at a specific position
     *
     * @param pos the position of the tile
     * @return the placed tile at the position
     */
    public PlacedTile tileAt(Pos pos) {
        int index = indexFromPos(pos);
        return (isInBoard(pos)) ? placedTiles[index] : null;
    }

    /** Getter for the placed tile from its id
     *
     * @param tileId the id of the tile
     * @throws IllegalArgumentException when no placed tile has the given id
     * @return the Placed Tile with the given id
     */
    public PlacedTile tileWithId(int tileId) {
        for (int index : tilesIndex) {
            if (placedTiles[index].id() == tileId)
                return placedTiles[index];
        }
        throw new IllegalArgumentException();

    }

    /** Getter for the canceled animals of the board
     *
     * @return a copy of the set of canceled animals
     **/

    public Set<Animal> cancelledAnimals() {
        return canceledAnimals;
    }

    /** Getter for the occupants of the board
     *
     * @return the set of occupants
     **/
    public Set<Occupant> occupants() {
        Set<Occupant> occupants = new HashSet<>();
        for (int index : tilesIndex) {
            if (placedTiles[index].occupant() != null)
                occupants.add(placedTiles[index].occupant());
        }
        return occupants;
    }

    /** Get the area containing the given forest
     *
     * @param forest the forest
     * @throws IllegalArgumentException when the forest is not on the board
     * @return the area containing the forest
     */
    public Area<Zone.Forest> forestArea(Zone.Forest forest) {
        return boardZones.forests().areaContaining(forest);
    }

    /** Get the area containing the given meadow
     *
     * @param meadow the meadow
     * @throws IllegalArgumentException when the meadow is not on the board
     * @return the area containing the meadow
     */
    public Area<Zone.Meadow> meadowArea(Zone.Meadow meadow) {
        return boardZones.meadows().areaContaining(meadow);
    }

    /** Get the area containing the given river
     *
     * @param riverZone the river
     * @throws IllegalArgumentException when the river is not on the board
     * @return the area containing the river
     */
    public Area<Zone.River> riverArea(Zone.River riverZone) {
        return boardZones.rivers().areaContaining(riverZone);
    }

    /** Get the area containing the given water
     *
     * @param water the water
     * @throws IllegalArgumentException when the water is not on the board
     * @return the area containing the water
     */
    public Area<Zone.Water> riverSystemArea(Zone.Water water) {
        return boardZones.riverSystems().areaContaining(water);
    }

    /** Get the set the meadows' areas on the board
     *
     * @return the set of meadow areas
     */
    public Set<Area<Zone.Meadow>> meadowAreas() {
        return boardZones.meadows().areas();
    }

    /** Get the Set of the Water areas on the board
     *
     * @return the set of water areas
     */
    public Set<Area<Zone.Water>> riverSystemAreas() {
        return boardZones.riverSystems().areas();
    }

    /** Get the area forming the adjacent Meadow of a zone
     *
     * @param pos the position of the tile
     * @param meadowZone the meadow zone considered
     * @return the area of the adjacent meadow
     */
    public Area<Zone.Meadow> adjacentMeadow(Pos pos, Zone.Meadow meadowZone) {
        Set<Zone.Meadow> zones = new HashSet<>();
        Area<Zone.Meadow> areaOfTrap = meadowArea(meadowZone);

        for (int i = -1; i < 2; ++i) {
            for (int j = -1; j < 2; ++j) {
                Pos adjacentPos = pos.translated(i, j);

                if (tileAt(adjacentPos) != null) {
                    for (Zone.Meadow zone : tileAt(adjacentPos).meadowZones())
                        if (meadowArea(zone).equals(areaOfTrap)) {
                            zones.add(zone);
                        }
                }
            }
        }
        return new Area<>(zones, areaOfTrap.occupants(), 0);
    }

    /** Get the number of occupants of a specific kind for a specific player
     * that are on the board
     *
     * @param player the player considered
     * @param occupantKind the kind of the occupant
     * @return the number of occupants of the given kind on the board
     */
    public int occupantCount(PlayerColor player, Occupant.Kind occupantKind) {
        int count = 0;
        for (int index : tilesIndex) {
            Occupant occupant = placedTiles[index].occupant();
            if (occupant != null && occupant.kind()==occupantKind
                    && placedTiles[index].placer()==player) {
                count++;
            }
        }
        return count;
    }

    /** Get the Set of the insertion positions on the board
     *
     * @return the set of insertion positions
     */
    public Set<Pos> insertionPositions() {
        Set<Pos> insertion = new HashSet<>();

        for(int index : tilesIndex){
            for(Direction direction : Direction.ALL){
                Pos pos = placedTiles[index].pos().neighbor(direction);
                if(isInBoard(pos))
                    insertion.add(pos);
            }
        }

        for(int index : tilesIndex){
            insertion.remove(placedTiles[index].pos());
        }

        return insertion;
    }

    /** Get the last placed tile on the board
     *
     * @return the last placed tile or null if the board is empty
     */
    public PlacedTile lastPlacedTile() {
        return (tilesIndex.length == 0) ? null : placedTiles[tilesIndex[tilesIndex.length-1]];
    }

    /** Get the set of the forests closed by the last placed tile
     *
     * @return the set of forests closed by the last placed tile, or an empty set if there is none
     */
    public Set<Area<Zone.Forest>> forestsClosedByLastTile() {
        PlacedTile lastOne = lastPlacedTile();
        Set<Area<Zone.Forest>> forestRecentlyClosed = new HashSet<>();

        for (Zone.Forest forest : lastOne.forestZones()){
            Area<Zone.Forest> forestArea = forestArea(forest);
            if (forestArea.isClosed())
                forestRecentlyClosed.add(forestArea);
        }
        return forestRecentlyClosed;

        //TODO quel est le mieux ?
        /**return lastPlacedTile().forestZones().stream()
                .map(this::forestArea)
                .filter(Area::isClosed)
                .collect(Collectors.toSet());**/
    }

    /** Get the set of the rivers closed by the last placed tile
     *
     * @return the set of rivers closed by the last placed tile, or an empty set if there is none
     */
    public Set<Area<Zone.River>> riversClosedByLastTile() {
        PlacedTile lastOne = lastPlacedTile();
        Set<Area<Zone.River>> riverRecentlyClosed = new HashSet<>();

        for (Zone.River river : lastOne.riverZones()){
            Area<Zone.River> riverArea = riverArea(river);
            if (riverArea.isClosed())
                riverRecentlyClosed.add(riverArea);
        }
        return riverRecentlyClosed;

        //TODO quel est le mieux ?
        /**return lastPlacedTile().riverZones().stream()
         .map(this::riverArea)
         .filter(Area::isClosed)
         .collect(Collectors.toSet());**/
    }

    /** Returns whether a tile can be added on the board
     * meaning its position is an insertion position and its sides match the neighbors
     *
     * @param tile the tile to place
     * @return true if the tile can be added on the board, false otherwise
     */
    public boolean canAddTile(PlacedTile tile) {
        if (!insertionPositions().contains(tile.pos())) {
            return false;
        }

        for (Direction direction : Direction.ALL) {
            PlacedTile neighborTile = tileAt(tile.pos().neighbor(direction));
            if (neighborTile != null
                    && !tile.side(direction).isSameKindAs(neighborTile.side(direction.opposite()))) {
                return false;
            }
        }

        return true;
    }


    /** Returns whether a tile could be placed on one of the insertion positions
     * eventually with a rotation
     *
     * @param tile the tile to place
     * @return true if the tile can be placed, false otherwise
     */
    public boolean couldPlaceTile(Tile tile) {
        return insertionPositions().stream()
                .anyMatch(insertion -> Arrays.stream(Rotation.values())
                        .anyMatch(rotation -> canAddTile(new PlacedTile(tile,null, rotation,insertion))));
    }

    /** Returns a board with the given tile placed on it
     *
     * @param tile the tile to place
     * @throws IllegalArgumentException if the tile cannot be placed on the board, and the board is not empty
     * @return the board with the tile placed
     */
    public Board withNewTile(PlacedTile tile) {
        Preconditions.checkArgument(tilesIndex.length==0 || canAddTile(tile));

        int index = indexFromPos(tile.pos());
        ZonePartitions.Builder builder = new ZonePartitions.Builder(boardZones);
        builder.addTile(tile.tile());

        for(Direction direction : Direction.ALL) {
            PlacedTile neighborTile = tileAt(tile.pos().neighbor(direction));
            if (neighborTile != null) {
                builder.connectSides(tile.side(direction), neighborTile.side(direction.opposite()));
            }
        }

        ZonePartitions newPartition = builder.build();

        PlacedTile[] newPlacedTile = placedTiles.clone();
        newPlacedTile[index] = tile;

        int[] newTileIndex = Arrays.copyOf(tilesIndex, tilesIndex.length + 1);
        newTileIndex[tilesIndex.length] = index;

        Set<Animal> newCanceledAnimals = cancelledAnimals();

        return new Board(newPlacedTile, newTileIndex, newPartition, newCanceledAnimals);
    }


    /**Returns a board with the given occupant placed on it
     *
     * @param occupant the occupant to place
     * @throws IllegalArgumentException if the tile where the occupant should be is already occupied
     * @return the board with the occupant placed
     */
    public Board withOccupant(Occupant occupant) {

        PlacedTile occupiedTile = tileWithId(Zone.tileId(occupant.zoneId()));

        int index = indexFromPos(occupiedTile.pos());

        ZonePartitions.Builder builder = new ZonePartitions.Builder(boardZones);
        builder.addInitialOccupant(occupiedTile.placer(),
                occupant.kind(), occupiedTile.zoneWithId(occupant.zoneId()));

        PlacedTile[] newPlacedTiles= placedTiles.clone();
        newPlacedTiles[index] = occupiedTile.withOccupant(occupant);

        return new Board(newPlacedTiles, tilesIndex, builder.build(), canceledAnimals);
    }


    /** Returns a board with the given occupant removed from it
     *
     * @param occupant the occupant to remove
     * @return the board with the occupant removed
     */
    public Board withoutOccupant(Occupant occupant) {

        PlacedTile tileOfOccupant = tileWithId(Zone.tileId(occupant.zoneId()));
        PlacedTile[] newPlacedTile = placedTiles.clone();

        int index = indexFromPos(tileOfOccupant.pos());
        newPlacedTile[index] = tileOfOccupant.withNoOccupant();

        ZonePartitions.Builder builder = new ZonePartitions.Builder(boardZones);
        builder.removePawn(tileOfOccupant.placer(), tileOfOccupant.zoneWithId(occupant.zoneId()));

        return new Board(newPlacedTile, tilesIndex, builder.build(), canceledAnimals);
    }

    /** Returns a board without occupants in the given forests and rivers
     *
     * @param forests the set of forests' areas
     * @param rivers the set of rivers' areas
     * @return the board without the occupants in the given forests or rivers
     */
    public Board withoutGatherersOrFishersIn(Set<Area<Zone.Forest>> forests, Set<Area<Zone.River>> rivers) {
        ZonePartitions.Builder builder = new ZonePartitions.Builder(boardZones);
        PlacedTile[] placedTilesModified = placedTiles.clone();
        int[] tilesIndexModified = tilesIndex;

        for (Area<Zone.Forest> forest : forests) {
            builder.clearGatherers(forest);
            for (Zone.Forest zone : forest.zones()) {
                removePawn(tilesIndexModified, placedTilesModified, zone);
            }
        }
        for (Area<Zone.River> river : rivers) {
            builder.clearFishers(river);
            for (Zone.River zone : river.zones()) {
                removePawn(tilesIndexModified, placedTilesModified, zone);
            }
        }
        return new Board(placedTilesModified, tilesIndexModified, builder.build(), canceledAnimals);
    }

    /** Returns a board with more cancelled animals
     *
     * @param newlyCancelledAnimals the set of the animals to add to the cancel ones
     * @return the board with the new canceled animals
     */
    public Board withMoreCancelledAnimals(Set<Animal> newlyCancelledAnimals) {
        Set<Animal> newSetOfCanceledAnimals = new HashSet<>(canceledAnimals);
        newSetOfCanceledAnimals.addAll(newlyCancelledAnimals);

        return new Board(placedTiles, tilesIndex, boardZones, newSetOfCanceledAnimals);
    }

    /** Redefines the equals method
     * Compare all their attributes
     *
     * @param that the object to compare
     * @return true if the two objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object that) {
        if (!(that instanceof Board))
            return false;
        Board board = (Board) that;
        return Arrays.equals(this.placedTiles, board.placedTiles)
                && Arrays.equals(this.tilesIndex, board.tilesIndex)
                && this.boardZones.equals(board.boardZones)
                && this.canceledAnimals.equals(board.canceledAnimals);
    }

    /** Redefines the hashCode method
     *
     * @return the hash code of the object
     */
    @Override
    public int hashCode() {
        return Objects.hash(Arrays.hashCode(placedTiles), Arrays.hashCode(tilesIndex), boardZones, canceledAnimals);
    }

    /** Returns the index of a tile from its position
     *
     * @param pos the position of the tile
     * @return the index of the tile
     */
    private int indexFromPos(Pos pos){
        return (REACH - pos.y()) * SIDE_SIZE + (REACH - pos.x());
    }

    /** Removes the pawn from the given zone
     * Go through the indexes of the tiles to find the ones with the zone
     *
     * @param tilesIndexModified the indexes of the tiles
     * @param placedTilesModified the placed tiles
     * @param zone the zone to remove the pawn from
     */
    private void removePawn(int[] tilesIndexModified, PlacedTile[] placedTilesModified, Zone zone){
        for (int index : tilesIndexModified){
            if (placedTilesModified[index].idOfZoneOccupiedBy(Occupant.Kind.PAWN) == zone.id()) {
                placedTilesModified[index]= placedTilesModified[index].withNoOccupant();
            }
        }
    }

    private boolean isInBoard(Pos pos){
        return Math.abs(pos.x())<=REACH && Math.abs(pos.y())<=REACH;
    }
}