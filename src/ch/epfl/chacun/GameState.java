package ch.epfl.chacun;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public record GameState(List<PlayerColor> players, TileDecks tileDecks, Tile tileToPlace, Board board, Action nextAction, MessageBoard messageBoard) {

    public enum Action{
        START_GAME,
        PLACE_TILE,
        RETAKE_PAWN,
        OCCUPY_TILE,
        END_GAME
    }

    public GameState {
        Preconditions.checkArgument(players.size() >=2);
        Preconditions.checkArgument(tileToPlace==null || nextAction==Action.PLACE_TILE);
        Preconditions.checkArgument(tileDecks!=null && board!=null && nextAction!=null && messageBoard!=null);
        players = List.copyOf(players);
    }

    public static GameState initial(List<PlayerColor> players, TileDecks tileDecks, TextMaker textMaker){
        return new GameState(players, tileDecks, null, Board.EMPTY, Action.START_GAME, new MessageBoard(textMaker, List.of()));
    }

    public PlayerColor currentPlayer(){
        if (nextAction == Action.START_GAME || nextAction == Action.END_GAME)
            return null;
        return players.get(0);
    }

    public int freeOccupantsCount(PlayerColor player, Occupant.Kind kind){
        return Occupant.occupantsCount(kind)- board().occupantCount(player,kind);
    }

    public Set<Occupant> lastTilePotentialOccupants(){
        Preconditions.checkArgument(board != Board.EMPTY);
        return board.lastPlacedTile().potentialOccupants();
    }

    public GameState withStartingTilePlaced(){
        Preconditions.checkArgument(nextAction==Action.START_GAME);
        PlacedTile placedTile = new PlacedTile(tileDecks.topTile(Tile.Kind.START),currentPlayer(),Rotation.NONE,Pos.ORIGIN);
        Board newBoard = board.withNewTile(placedTile);

        TileDecks newTileDecks = tileDecks.withTopTileDrawn(Tile.Kind.START);

        Tile tileTaken = newTileDecks.topTile(Tile.Kind.NORMAL);


        return new GameState(players,newTileDecks,tileTaken,newBoard,Action.PLACE_TILE,messageBoard);

    }

    //TODO faire les comptes des points selon la tuile posée
    public GameState withPlacedTile(PlacedTile tile){
        Preconditions.checkArgument(nextAction==Action.PLACE_TILE || tile.occupant()!=null);

        Board newBoard = board.withNewTile(tile);

        TileDecks newTileDecks = tileDecks.withTopTileDrawn(Tile.Kind.NORMAL);


        if (tile.specialPowerZone()!=null && tile.specialPowerZone().specialPower().equals(Zone.SpecialPower.SHAMAN) && board.occupantCount(players.getFirst(), Occupant.Kind.PAWN)>=1){
            return new GameState(players, newTileDecks,null,newBoard,Action.RETAKE_PAWN,messageBoard);
        }
        else if (tile.specialPowerZone()!=null && tile.specialPowerZone().specialPower().equals(Zone.SpecialPower.LOGBOAT)){
            MessageBoard newMessageBoard = messageBoard.withScoredLogboat(currentPlayer(),newBoard.riverSystemArea((Zone.Water) newBoard.lastPlacedTile().specialPowerZone()));
            return new GameState(players, newTileDecks,null,newBoard,Action.OCCUPY_TILE,newMessageBoard);
        }
        else if (tile.specialPowerZone()!=null && tile.specialPowerZone().specialPower().equals(Zone.SpecialPower.HUNTING_TRAP)){
            Area<Zone.Meadow> areaWithoutSmilodon = newBoard.adjacentMeadow(newBoard.lastPlacedTile().pos(), (Zone.Meadow) newBoard.lastPlacedTile().specialPowerZone());
            MessageBoard newMessageBoard = messageBoard.withScoredHuntingTrap(currentPlayer(),newBoard.adjacentMeadow(newBoard.lastPlacedTile().pos(), (Zone.Meadow) newBoard.lastPlacedTile().specialPowerZone()));
            //TODO enlever les points pour les smélodons.
            newBoard.withMoreCancelledAnimals(Area.animals(newBoard.adjacentMeadow(newBoard.lastPlacedTile().pos(), (Zone.Meadow) newBoard.lastPlacedTile().specialPowerZone()), newBoard.cancelledAnimals()));
            return new GameState(players, newTileDecks,null,newBoard,Action.OCCUPY_TILE,newMessageBoard);
        }
        else if (!lastTilePotentialOccupants().isEmpty()) {
            for (Occupant occupant : lastTilePotentialOccupants()) {
                if (occupant.kind() == Occupant.Kind.PAWN && freeOccupantsCount(currentPlayer(), Occupant.Kind.PAWN) >= 1
                        || occupant.kind() == Occupant.Kind.HUT && freeOccupantsCount(currentPlayer(), Occupant.Kind.HUT) >= 1) {
                    return new GameState(players, newTileDecks, null, newBoard, Action.OCCUPY_TILE, messageBoard);
                }
            }
        }
        else if (newBoard.lastPlacedTile().kind()==Tile.Kind.NORMAL){
            for (Area<Zone.Forest> area : newBoard.forestsClosedByLastTile()){
                for (Zone.Forest forest : area.zones()){
                    if (forest.kind()==Zone.Forest.Kind.WITH_MENHIR && newTileDecks.deckSize(Tile.Kind.MENHIR)!=0 && newBoard.couldPlaceTile(newTileDecks.topTile(Tile.Kind.MENHIR))){
                        MessageBoard newMessageBoard = messageBoard.withClosedForestWithMenhir(currentPlayer(),area);
                        Tile tileToPlace = newTileDecks.topTile(Tile.Kind.MENHIR);
                        return new GameState(players, newTileDecks, tileToPlace, newBoard, Action.PLACE_TILE, newMessageBoard);
                    }
                }
            }
        }
        else if (newBoard.couldPlaceTile(newTileDecks.topTile(Tile.Kind.NORMAL))){
            Tile tileToPlace = newTileDecks.topTile(Tile.Kind.NORMAL);
            return new GameState(changePlayer(), newTileDecks, tileToPlace, newBoard, Action.PLACE_TILE, messageBoard);
        }

        return new GameState(players, newTileDecks,null,newBoard,Action.END_GAME,messageBoard);
    }

    public GameState withOccupantRemoved(Occupant occupant){
        Preconditions.checkArgument(nextAction==Action.RETAKE_PAWN || occupant==null || occupant.kind()==Occupant.Kind.PAWN);
        if (occupant != null) {
            Board newBoard = board.withoutOccupant(occupant);
            return new GameState(players, tileDecks, null, newBoard, Action.OCCUPY_TILE, messageBoard);
        }
        return new GameState(players, tileDecks, null, board, Action.OCCUPY_TILE, messageBoard);
    }

    public GameState withNewOccupant(Occupant occupant){
        Preconditions.checkArgument(nextAction==Action.OCCUPY_TILE);
        Board newBoard = board;
        if (occupant!=null) {
            newBoard = board.withOccupant(occupant);
        }
        Tile tileToPlace = tileDecks.topTile(Tile.Kind.NORMAL);
        if (newBoard.lastPlacedTile().kind()==Tile.Kind.NORMAL){
            for (Area<Zone.Forest> area : newBoard.forestsClosedByLastTile()){
                for (Zone.Forest forest : area.zones()){
                    if (forest.kind()==Zone.Forest.Kind.WITH_MENHIR && tileDecks.deckSize(Tile.Kind.MENHIR)!=0 && newBoard.couldPlaceTile(tileDecks.topTile(Tile.Kind.MENHIR))){
                        tileToPlace = tileDecks.topTile(Tile.Kind.MENHIR);}
                }
            }
        }
        if (newBoard.couldPlaceTile(tileToPlace)) {
            return new GameState(changePlayer(), tileDecks, tileToPlace, newBoard, Action.PLACE_TILE, messageBoard);
        } else {
            return new GameState(changePlayer(), tileDecks, null, newBoard, Action.END_GAME, messageBoard);
        }
    }

    private List<PlayerColor> changePlayer(){
        List<PlayerColor> newPlayers = new ArrayList<>(players);
        newPlayers.add(newPlayers.remove(0));
        return newPlayers;
    }
}
