package ch.epfl.chacun;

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
        PlacedTile placedTile = new PlacedTile(tileDecks.topTile(Tile.Kind.START),players.getFirst(),Rotation.NONE,Pos.ORIGIN);
        Board newBoard = board.withNewTile(placedTile);

        Tile tileTaken = tileDecks.topTile(Tile.Kind.NORMAL);

        TileDecks newTileDecks = tileDecks.withTopTileDrawn(Tile.Kind.START);

        return new GameState(players,newTileDecks,tileTaken,newBoard,Action.PLACE_TILE,messageBoard);

    }

    public GameState withPlacedTile(PlacedTile tile){
        Preconditions.checkArgument(nextAction==Action.PLACE_TILE || tile.occupant()!=null);

        Board newBoard = board.withNewTile(tile);

        TileDecks newTileDecks = tileDecks.withTopTileDrawn(Tile.Kind.NORMAL);

        if (tile.specialPowerZone().specialPower().equals(Zone.SpecialPower.SHAMAN) && board.occupantCount(players.getFirst(), Occupant.Kind.PAWN)>=1){
            return new GameState(players, newTileDecks,null,newBoard,Action.RETAKE_PAWN,messageBoard);
        }
        else if (!tile.potentialOccupants().isEmpty()
                && board.occupantCount(players.getFirst(), Occupant.Kind.PAWN)< 5
                && board.occupantCount(players.getFirst(), Occupant.Kind.HUT)<3){
            //refaire conditions
            return new GameState(players, newTileDecks,null,newBoard,Action.OCCUPY_TILE,messageBoard);
        }
        return new GameState(players, newTileDecks,null,newBoard,Action.END_GAME,messageBoard);
    }

    public GameState withOccupantRemoved(Occupant occupant){
        //a faire
        return null;
    }

    public GameState withNewOccupant(Occupant occupant){
        //a faire
        return null;
    }
}
