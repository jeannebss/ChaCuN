package ch.epfl.chacun;

import java.util.*;

public class Board {
    //faut creer une méthode qui calcule l'indexe à partir de la postition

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
            if (placedTiles[index].occupant() != null)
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
            Occupant occupant = placedTiles[index].occupant();
            if (occupant != null && occupant.kind().equals(occupantKind)
                    && placedTiles[index].placer().equals(player)) {
                count++;
            }

        }
        return count;
    }

    public Set<Pos> insertionPositions() {
        Set<Pos> insertion = new HashSet<>();
        for(int index : tilesIndex){
            for(Direction direction : Direction.ALL){
                if(placedTiles[index].pos().neighbor(direction).x()>=-12
                        && placedTiles[index].pos().neighbor(direction).x()<=12
                        && placedTiles[index].pos().neighbor(direction).y()>=-12
                        && placedTiles[index].pos().neighbor(direction).y()<=12)
                    insertion.add(placedTiles[index].pos().neighbor(direction));
            }
        }

        for(int index : tilesIndex){
            insertion.remove(placedTiles[index].pos());
        }

        return insertion;
    }

    public PlacedTile lastPlacedTile() {
        if (tilesIndex.length == 0) {
            return null;
        }
        return placedTiles[tilesIndex[tilesIndex.length-1]];
    }

    public Set<Area<Zone.Forest>> forestsClosedByLastTile() {
        Set<Area<Zone.Forest>> closedForest = new HashSet<>();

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
        boolean couldPlaceIt = false;
        for (Pos insertion : insertionPositions()) {
            for (Rotation rotation : Rotation.values()) {
                couldPlaceIt = canAddTile(new PlacedTile(tile, null, rotation, insertion));
                if(couldPlaceIt)
                    return true;
            }
        }
        return couldPlaceIt;
    }


    public Board withNewTile(PlacedTile tile) {
        // utiliser le builder de zone partitions


        //if(tileAt(tile.pos()) != null && !canAddTile(tile)) throw new IllegalArgumentException();
        //plus beau que this.equals(EMPTY)
        Preconditions.checkArgument(tilesIndex.length==0 || canAddTile(tile));

        int index = (REACH - tile.pos().y()) * 25 + (REACH - tile.pos().x());
        ZonePartitions.Builder builder = new ZonePartitions.Builder(boardZones);
        builder.addTile(tile.tile());

        for(Direction direction : Direction.ALL) {
            if (tileAt(tile.pos().neighbor(direction)) != null) {
                System.out.println(tile.side(direction));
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
        int index = (REACH - tileOfOccupant.pos().y()) * 25 + (REACH - tileOfOccupant.pos().x());
        newPlacedTile[index] = unOccupiedTile;

        ZonePartitions.Builder builder = new ZonePartitions.Builder(boardZones);
        builder.removePawn(tileOfOccupant.placer(), tileOfOccupant.zoneWithId(occupant.zoneId()));

        return new Board(newPlacedTile, tilesIndex, builder.build(), canceledAnimals);

    }

    /*public Board withoutOccupant(Occupant occupant) {

        PlacedTile[] newPlacedTile = placedTiles.clone();

        int[] tilesIndexModified = tilesIndex.clone();


        for (int index : tilesIndexModified) {
            if (newPlacedTile[index].occupant() == occupant)
                newPlacedTile[index]= newPlacedTile[index].withNoOccupant();
        }

        ZonePartitions.Builder newBoardZone = new ZonePartitions.Builder(boardZones);
        newBoardZone.removePawn(placedTiles[Zone.tileId(occupant.zoneId())].placer(), placedTiles[Zone.tileId(occupant.zoneId())].zoneWithId(occupant.zoneId()));

        return new Board(newPlacedTile, tilesIndexModified, newBoardZone.build(), canceledAnimals);
    }*/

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
}

