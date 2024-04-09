package ch.epfl.chacun;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Represents the board of the game
 *
 * @author Jeanne
 * @author Guillaume
 */
public class Board {

    private final PlacedTile[] placedTiles;
    private final int[] tilesIndex;
    private final ZonePartitions boardZones;
    private final Set<Animal> canceledAnimals;

    // The reach of the board
    public static final int REACH = 12;

    // An empty board
    public static final Board EMPTY = new Board(new PlacedTile[625], new int[0], new ZonePartitions(new ZonePartition<>(), new ZonePartition<>(), new ZonePartition<>(), new ZonePartition<>()), new HashSet<>());

    /** The constructor of the class
     *
     * @param placedTiles the list of placed tiles
     * @param tilesIndex the list of indexes of the placed tiles
     * @param boardZones the partition of the placed tiles' zones
     * @param canceledAnimals the set of canceled animals
     */
    private Board(PlacedTile[] placedTiles, int[] tilesIndex, ZonePartitions boardZones, Set<Animal> canceledAnimals) {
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
        return (Math.abs(pos.y()) > REACH || Math.abs(pos.x()) > REACH ) ? null : placedTiles[index];
    }

    public PlacedTile tileWithId(int tileId) {
        return Arrays.stream(tilesIndex)
                .mapToObj(index -> placedTiles[index])
                .filter(tile -> tile.id() == tileId)
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }

    public Set<Animal> cancelledAnimals() {
        return Set.copyOf(canceledAnimals);
    }

    public Set<Occupant> occupants() {
        return Arrays.stream(tilesIndex)
                .mapToObj(index -> placedTiles[index])
                .map(PlacedTile::occupant)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public Area<Zone.Forest> forestArea(Zone.Forest forest) {
        return boardZones.forests().areaContaining(forest);

    }

    public Area<Zone.Meadow> meadowArea(Zone.Meadow meadow) {
        return boardZones.meadows().areaContaining(meadow);
    }

    public Area<Zone.River> riverArea(Zone.River riverZone) {
        return boardZones.rivers().areaContaining(riverZone);
    }

    public Area<Zone.Water> riverSystemArea(Zone.Water water) {
        return boardZones.riverSystems().areaContaining(water);
    }

    public Set<Area<Zone.Meadow>> meadowAreas() {
        return boardZones.meadows().areas();
    }

    public Set<Area<Zone.Water>> riverSystemAreas() {
        return boardZones.riverSystems().areas();
    }

    public Area<Zone.Meadow> adjacentMeadow(Pos pos, Zone.Meadow meadowZone) {
        Area<Zone.Meadow> areaOfTrap = meadowArea(meadowZone);

        Set<Zone.Meadow> zones = IntStream.rangeClosed(-1, 1)
                .mapToObj(i -> IntStream.rangeClosed(-1, 1)
                        .mapToObj(j -> pos.translated(i, j))
                        .filter(adjacentPos -> tileAt(adjacentPos) != null)
                        .flatMap(adjacentPos -> tileAt(adjacentPos).meadowZones().stream())
                        .filter(zone -> meadowArea(zone).equals(areaOfTrap))
                        .collect(Collectors.toSet()))
                .flatMap(Set::stream)
                .collect(Collectors.toSet());

        return new Area<>(zones, areaOfTrap.occupants(), 0);
    }

    public int occupantCount(PlayerColor player, Occupant.Kind occupantKind) {
        return (int) Arrays.stream(tilesIndex)
                .mapToObj(index -> placedTiles[index])
                .filter(tile -> {
                    Occupant occupant = tile.occupant();
                    return occupant != null && occupant.kind().equals(occupantKind) && tile.placer().equals(player);
                })
                .count();
    }

    public Set<Pos> insertionPositions() {
        Set<Pos> insertion = new HashSet<>();

        for(int index : tilesIndex){
            for(Direction direction : Direction.ALL){
                Pos pos = placedTiles[index].pos().neighbor(direction);
                if(Math.abs(pos.x())<=REACH && Math.abs(pos.y())<=REACH)
                    insertion.add(placedTiles[index].pos().neighbor(direction));
            }
        }

        for(int index : tilesIndex){
            insertion.remove(placedTiles[index].pos());
        }

        return insertion;
    }

    public PlacedTile lastPlacedTile() {
        return (tilesIndex.length == 0) ? null : placedTiles[tilesIndex[tilesIndex.length-1]];
    }

    public Set<Area<Zone.Forest>> forestsClosedByLastTile() {
        PlacedTile lastOne = lastPlacedTile();

        return boardZones.forests().areas().stream()
                .filter(forestArea -> forestArea.isClosed() && lastOne.forestZones().stream()
                        .anyMatch(forestArea.zones()::contains))
                .collect(Collectors.toSet());
    }

    public Set<Area<Zone.River>> riversClosedByLastTile() {
        PlacedTile lastOne = lastPlacedTile();

        return boardZones.rivers().areas().stream()
                .filter(riverArea -> riverArea.isClosed() && lastOne.riverZones().stream()
                        .anyMatch(riverArea.zones()::contains))
                .collect(Collectors.toSet());
    }

    public boolean canAddTile(PlacedTile tile) {
        boolean canFitIn = false;
        if (insertionPositions().contains(tile.pos())) {
            for (Direction direction : Direction.ALL) {
                if(tileAt(tile.pos().neighbor(direction)) != null){
                    canFitIn = tile.side(direction).isSameKindAs(tileAt(tile.pos().neighbor(direction)).side(direction.opposite()));

                    if(!canFitIn)
                        return false;
                }
                else
                    canFitIn = true;
            }
        }
        return canFitIn;
    }


    public boolean couldPlaceTile(Tile tile) {
        return insertionPositions().stream()
                .anyMatch(insertion -> Arrays.stream(Rotation.values())
                        .anyMatch(rotation -> canAddTile(new PlacedTile(tile,null,rotation,insertion))));
    }

    public Board withNewTile(PlacedTile tile) {
        // utiliser le builder de zone partitions


        //if(tileAt(tile.pos()) != null && !canAddTile(tile)) throw new IllegalArgumentException();
        //plus beau que this.equals(EMPTY)
        Preconditions.checkArgument(tilesIndex.length==0 || canAddTile(tile));

        int index = indexFromPos(tile.pos());
        ZonePartitions.Builder builder = new ZonePartitions.Builder(boardZones);
        builder.addTile(tile.tile());

        for(Direction direction : Direction.ALL) {
            if (tileAt(tile.pos().neighbor(direction)) != null) {
                builder.connectSides(tile.side(direction), tileAt(tile.pos().neighbor(direction)).side(direction.opposite()));
            }
        }

        ZonePartitions newPartition = builder.build();

        PlacedTile[] newPlacedTile = placedTiles.clone();
        newPlacedTile[index] = tile;
        int[] newTileIndex = new int[tilesIndex.length+1];
        for(int i = 0; i < tilesIndex.length; i++)
            newTileIndex[i] = tilesIndex[i];
        newTileIndex[tilesIndex.length] = index;
        Set<Animal> newCanceledAnimals = Set.copyOf(cancelledAnimals());

        return new Board(newPlacedTile, newTileIndex, newPartition, newCanceledAnimals);

    }


    public Board withOccupant(Occupant occupant) {

        PlacedTile occupiedTile = tileWithId(Zone.tileId(occupant.zoneId()));
        int index = (REACH - occupiedTile.pos().y()) * 25 + (REACH - occupiedTile.pos().x());
        Preconditions.checkArgument(occupiedTile.occupant() == null);

        ZonePartitions.Builder builder = new ZonePartitions.Builder(boardZones);
        builder.addInitialOccupant(occupiedTile.placer(),
                occupant.kind(), occupiedTile.zoneWithId(occupant.zoneId()));
        ZonePartitions finalPartition = builder.build();

        PlacedTile[] newPlacedTiles= placedTiles.clone();

        PlacedTile newOccupiedTile = occupiedTile.withOccupant(occupant);
        newPlacedTiles[index] = newOccupiedTile;


        return new Board(newPlacedTiles, tilesIndex, finalPartition, canceledAnimals);



    }
    public Board withoutOccupant(Occupant occupant) {

        PlacedTile tileOfOccupant = tileWithId(Zone.tileId(occupant.zoneId()));
        PlacedTile[] newPlacedTile = placedTiles.clone();
        PlacedTile unOccupiedTile = tileOfOccupant.withNoOccupant();
        int index = indexFromPos(tileOfOccupant.pos());
        newPlacedTile[index] = unOccupiedTile;

        ZonePartitions.Builder builder = new ZonePartitions.Builder(boardZones);
        builder.removePawn(tileOfOccupant.placer(), tileOfOccupant.zoneWithId(occupant.zoneId()));

        return new Board(newPlacedTile, tilesIndex, builder.build(), canceledAnimals);

    }

    public Board withoutGatherersOrFishersIn(Set<Area<Zone.Forest>> forests, Set<Area<Zone.River>> rivers) {
        ZonePartitions.Builder newBoardZone = new ZonePartitions.Builder(boardZones);

        PlacedTile[] placedTilesModified = placedTiles.clone();

        int[] tilesIndexModified = tilesIndex.clone();

        for (Area<Zone.Forest> forest : forests) {
            newBoardZone.clearGatherers(forest);
            for (Zone.Forest zone : forest.zones()) {
                for (int index : tilesIndexModified){
                    if (placedTilesModified[index].idOfZoneOccupiedBy(Occupant.Kind.PAWN) == zone.id()) {
                        placedTilesModified[index]= placedTilesModified[index].withNoOccupant();
                    }
                }

            }
        }
        for (Area<Zone.River> river : rivers) {
            newBoardZone.clearFishers(river);
            for (Zone.River zone : river.zones()) {
                for (int index : tilesIndexModified){
                    if (placedTilesModified[index].idOfZoneOccupiedBy(Occupant.Kind.PAWN) == zone.id()) {
                        placedTilesModified[index]= placedTilesModified[index].withNoOccupant();
                    }
                }
            }
        }

        return new Board(placedTilesModified, tilesIndexModified, newBoardZone.build(), canceledAnimals);
    }



    public Board withMoreCancelledAnimals(Set<Animal> newlyCancelledAnimals) {
        Set<Animal> newSetOfCanceledAnimals = new HashSet<>(Set.copyOf(canceledAnimals));
        newSetOfCanceledAnimals.addAll(newlyCancelledAnimals);

        return new Board(placedTiles, tilesIndex, boardZones, newSetOfCanceledAnimals);
    }

    @Override
    public boolean equals(Object that) {
        if (this.getClass() != that.getClass())
            return false;
        Board board = (Board) that;
        return Arrays.equals(this.placedTiles, board.placedTiles)
                && Arrays.equals(this.tilesIndex, board.tilesIndex)
                && this.boardZones.equals(board.boardZones)
                && this.canceledAnimals.equals(board.canceledAnimals);
    }

    @Override
    public int hashCode() {
        return Objects.hash(Arrays.hashCode(placedTiles), Arrays.hashCode(tilesIndex), boardZones, canceledAnimals);
    }

    private int indexFromPos(Pos pos){
        return (REACH - pos.y()) * 25 + (REACH - pos.x());
    }
}

