package ch.epfl.chacun;

import java.util.*;

public class Board {

    private final PlacedTile[] placedTiles;
    private final int[] tilesIndex;
    private final ZonePartitions boardZones;
    private final Set<Animal> canceledAnimals;
    public static final int REACH = 12;

    public static final Board EMPTY = new Board(new PlacedTile[625], new int[0], new ZonePartitions(new ZonePartition<>(), new ZonePartition<>(), new ZonePartition<>(), new ZonePartition<>()), new HashSet<>());

    private Board(PlacedTile[] placedTiles, int[] tilesIndex, ZonePartitions boardZones, Set<Animal> canceledAnimals) {
        this.placedTiles = placedTiles;
        this.tilesIndex = tilesIndex;
        this.boardZones = boardZones;
        this.canceledAnimals = canceledAnimals;
    }

    public PlacedTile tileAt(Pos pos) {
        int index = (REACH - pos.y()) * 25 + (REACH - pos.x());
        if (pos.y() > REACH || pos.x() > REACH || pos.y() < -REACH || pos.x() < -REACH)
            return null;
        return placedTiles[index];

    }

    public PlacedTile tileWithId(int tileId) {
        for (int index : tilesIndex) {
            if (placedTiles[index].id() == tileId)
                return placedTiles[index];
        }
        throw new IllegalArgumentException();
    }

    public Set<Animal> cancelledAnimals() {
        return Set.copyOf(canceledAnimals);
    }

    public Set<Occupant> occupants() {
        Set<Occupant> occupants = new HashSet<>();
        for (int index : tilesIndex) {
            if (!(placedTiles[index].occupant() == null))
                occupants.add(placedTiles[index].occupant());
        }
        return occupants;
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

    public int occupantCount(PlayerColor player, Occupant.Kind occupantKind) {
        int count = 0;
        for (int index : tilesIndex) {
            if (placedTiles[index].occupant().kind().equals(occupantKind)
                    && placedTiles[index].placer().equals(player)) {
                count++;
            }


        }
        return count;
    }

    public Set<Pos> insertionPositions() {
        Set<Pos> insertion = new HashSet<>();
        for (PlacedTile tile : placedTiles) {
            if (tile != null) {
                Pos tilePos = tile.pos();
                for (Direction direction : Direction.values()) {
                    if (tilePos.neighbor(direction) == null) {
                        Pos nextTile = new Pos(tilePos.neighbor(direction).x(), tilePos.neighbor(direction).y());
                        insertion.add(nextTile);
                    }
                }
            }
        }

        return insertion;
    }

    public PlacedTile lastPlacedTile() {
        if (tilesIndex.length == 0) {
            return null;
        }
        return placedTiles[tilesIndex.length];
    }

    public Set<Area<Zone.Forest>> forestsClosedByLastTile() {
        Set<Area<Zone.Forest>> closedForest = new HashSet<>();
        if (tilesIndex.length == 0) {
            return null;
        }
        PlacedTile lastOne = lastPlacedTile();

        for (Area<Zone.Forest> forestArea : boardZones.forests().areas()) {
            for (Zone.Forest forest : lastOne.forestZones()) {
                if (forestArea.isClosed() && forestArea.zones().contains(forest))
                    closedForest.add(forestArea);
            }
        }
        return closedForest;
    }

    public Set<Area<Zone.River>> riversClosedByLastTile() {
        Set<Area<Zone.River>> closedRiver = new HashSet<>();
        if (tilesIndex.length == 0) {
            return null;
        }
        PlacedTile lastOne = lastPlacedTile();

        for (Area<Zone.River> riverArea : boardZones.rivers().areas()) {
            for (Zone.River river : lastOne.riverZones()) {
                if (riverArea.isClosed() && riverArea.zones().contains(river))
                    closedRiver.add(riverArea);
            }
        }
        return closedRiver;
    }

    public boolean canAddTile(PlacedTile tile) {
        boolean canFitIn;
        if (insertionPositions().contains(tile.pos())) {
            for (Direction direction : Direction.values()) {
                canFitIn = (tileAt(tile.pos().neighbor(direction)) == null
                        || tile.side(direction).zones().equals(tileAt(tile.pos().neighbor(direction)).side(direction.opposite()).zones()));
                if (!canFitIn)
                    return false;
            }
        }
        return true;
    }


    public boolean couldPlaceTile(Tile tile) {
        boolean couldPlaceIt;
        for (Pos insertion : insertionPositions()) {
            for (Rotation rotation : Rotation.values()) {
                couldPlaceIt = canAddTile(new PlacedTile(tile, null, rotation, insertion));
                if (!couldPlaceIt)
                    return false;
            }
        }
        return true;
    }

    public Board withNewTile(PlacedTile tile) {
        // utiliser le builder de zone partitions


        if (tilesIndex.length != 0 && !canAddTile(tile))
            throw new IllegalArgumentException();

        int index = (REACH - tile.pos().y()) * 25 + (REACH - tile.pos().x());
        ZonePartitions.Builder builder = new ZonePartitions.Builder(boardZones);
        builder.addTile(tile.tile());


        /*PlacedTile[] newPlacedTile = new PlacedTile[625];
        for(int id : tilesIndex)
            newPlacedTile[tilesIndex[id]] = placedTiles[id];*/
        PlacedTile[] newPlacedTile = placedTiles.clone();
        newPlacedTile[index] = tile;
        int[] newTileIndex = new int[tilesIndex.length+1];
        for(int i = 0; i < tilesIndex.length; i++)
            newTileIndex[i] = tilesIndex[i];
        newTileIndex[tilesIndex.length] = index;
        Set<Animal> newCanceledAnimals = Set.copyOf(cancelledAnimals());

        return new Board(newPlacedTile, newTileIndex, builder.build(), newCanceledAnimals);

    }

    public Board withOccupant(Occupant occupant) {

        ZonePartitions.Builder builder = new ZonePartitions.Builder(boardZones);
        Zone zone = null;
        PlacedTile tileWithZone = null;
        int tileID = Zone.tileId(occupant.zoneId());
        for (int index : tilesIndex) {
            if (placedTiles[index].id() == tileID)
                tileWithZone = placedTiles[index];
        }

        if (tileWithZone.occupant().equals(null)) {
            throw new IllegalArgumentException();
        }

        PlayerColor placer = tileWithZone.placer();
        builder.addInitialOccupant(placer, occupant.kind(), zone);

        return new Board(placedTiles, tilesIndex, builder.build(), canceledAnimals);



    }

    public Board withoutOccupant(Occupant occupant) {

        PlacedTile[] newPlacedTile = placedTiles.clone();
        for (int index : tilesIndex) {
            if (newPlacedTile[index].occupant() == occupant)
                newPlacedTile[index].withNoOccupant();
        }
        return new Board(newPlacedTile, tilesIndex, boardZones, canceledAnimals);
    }

    public Board withoutGatherersOrFishersIn(Set<Area<Zone.Forest>> forests, Set<Area<Zone.River>> rivers) {
        ZonePartitions newBoardZone = new ZonePartitions.Builder(boardZones).build();
        for (Area<Zone.Forest> forest : newBoardZone.forests().areas()) {
            if (forests.contains(forest))
                forest.withoutOccupants();

        }
        for (Area<Zone.River> river : newBoardZone.rivers().areas()) {
            if (rivers.contains(river))
                river.withoutOccupants();
        }
        return new Board(placedTiles, tilesIndex, newBoardZone, canceledAnimals);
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
}