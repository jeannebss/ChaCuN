package ch.epfl.chacun;/*
 *	Author:      Jeanne
 *	Date:        08/05/2024
 */

import javafx.util.Pair;

import java.util.Comparator;

public class ActionEncoder {

    private ActionEncoder(){}

    public static StateAction withPlacedTile(GameState actualGameState, PlacedTile placedTile){
        int indexOfPos = actualGameState.board().insertionPositions().stream().sorted(Comparator.comparing(Pos::x).thenComparing(Pos::y)).toList().indexOf(placedTile.pos());
        int indexOfRotation = placedTile.rotation().ordinal();
        System.out.println( Base32.encodeBits10(indexOfPos<<2|indexOfRotation));
        return new StateAction(actualGameState.withPlacedTile(placedTile),
                Base32.encodeBits10(indexOfPos<<2|indexOfRotation));
    }
    public static StateAction withNewOccupant(GameState actualGameState, Occupant occupant){
        int indexOfOccupant = occupant.kind().ordinal();
        int occupiedZoneNumber = actualGameState.board().lastPlacedTile().idOfZoneOccupiedBy(occupant.kind());
        return new StateAction(actualGameState.withNewOccupant(occupant),
                Base32.encodeBits10(indexOfOccupant<<4|occupiedZoneNumber));
    }
    public static StateAction withOccupantRemoved(GameState actualGameState, Occupant occupant){
        int indexOfOccupant = actualGameState.board().occupants().stream().sorted(Comparator.comparingInt(Occupant::zoneId)).toList().indexOf(occupant);
        return new StateAction(actualGameState.withOccupantRemoved(occupant),
                Base32.encodeBits10(indexOfOccupant));
    }

    public static StateAction decodeAndApply(GameState gameState, String encodedString){
        try {
            return decode(gameState,encodedString);
        } catch (Exception e){
            return null;
        }
    }

    //TODO voir si tous les cas d'exceptions sont gérés.
    private static StateAction decode(GameState gameState, String encodedString) throws Exception{
        int decodedNumber = Base32.decode(encodedString);

        switch (gameState.nextAction()) {
            case GameState.Action.PLACE_TILE: {
                int rotationIndex = decodedNumber & ((1 << 2) -1);
                int positionIndex = decodedNumber >> 2;
                Pos posOfTheTileToPlace = gameState.board().insertionPositions().stream().sorted(Comparator.comparing(Pos::x).thenComparing(Pos::y)).toList().get(positionIndex);
                PlacedTile tileToPlace = new PlacedTile(gameState.tileToPlace(), gameState.currentPlayer(), Rotation.ALL.get(rotationIndex), posOfTheTileToPlace);
                return withPlacedTile(gameState,tileToPlace);
            }
            case GameState.Action.OCCUPY_TILE: {
                Occupant.Kind kindOfTheOccupantToPlace = (decodedNumber>>4==0) ? Occupant.Kind.PAWN : Occupant.Kind.HUT;
                int idOfZoneOccupiedBy = decodedNumber & ((1<<4)-1);
                Occupant occupantToPlace = new Occupant(kindOfTheOccupantToPlace,idOfZoneOccupiedBy);

                return withNewOccupant(gameState,occupantToPlace);
            }
            case RETAKE_PAWN : {
                Occupant occupantToRemove = gameState.board().occupants().stream().sorted(Comparator.comparingInt(Occupant::zoneId)).toList().get(decodedNumber);
                return withOccupantRemoved(gameState,occupantToRemove);
            }
            case null, default:
                throw new Exception();
        }
    }

    public record StateAction(GameState gameState, String base32){
    }
}
