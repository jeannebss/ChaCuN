package ch.epfl.chacun;/*
 *	Author:      Jeanne
 *	Date:        08/05/2024
 */

import javafx.util.Pair;

import java.util.Comparator;

public class ActionEncoder {

    private ActionEncoder(){}

    public StateAction withPlacedTile(GameState actualGameState, PlacedTile placedTile){
        int indexOfPos = actualGameState.board().insertionPositions().stream().toList().indexOf(placedTile.pos());
        int indexOfRotation = placedTile.rotation().ordinal();
        return new StateAction(actualGameState.withPlacedTile(placedTile),
                Base32.encodeBits10(indexOfPos<<2|indexOfRotation));
    }
    public StateAction withNewOccupant(GameState actualGameState, Occupant occupant){
        int indexOfOccupant = occupant.kind().ordinal();
        int occupiedZoneNumber = actualGameState.board().lastPlacedTile().idOfZoneOccupiedBy(occupant.kind());
        return new StateAction(actualGameState.withNewOccupant(occupant),
                Base32.encodeBits10(indexOfOccupant<<4|occupiedZoneNumber));
    }
    public StateAction withOccupantRemoved(GameState actualGameState, Occupant occupant){
        int indexOfOccupant = actualGameState.board().occupants().stream().sorted(Comparator.comparingInt(Occupant::zoneId)).toList().indexOf(occupant);
        return new StateAction(actualGameState.withOccupantRemoved(occupant),
                Base32.encodeBits10(indexOfOccupant));
    }

    public StateAction decodeAndApply(GameState gameState, String encodedString){
        try {
            return decode(gameState,encodedString);
        } catch (Exception e){
            return null;
        }
    }

    //TODO voir si tous les cas d'exceptions sont gérés.
    private StateAction decode(GameState gameState, String encodedString) throws Exception{
        GameState newGameState = gameState;
        int decodedNumber = Base32.decode(encodedString);

        switch (gameState.nextAction()) {
            case GameState.Action.PLACE_TILE: {
                int rotationIndex = decodedNumber & ~(1 << 2);
                int positionIndex = decodedNumber >> 2;
                Pos posOfTheTileToPlace = gameState.board().insertionPositions().stream().toList().get(positionIndex);
                PlacedTile tileToPlace = new PlacedTile(gameState.tileToPlace(), gameState.currentPlayer(), Rotation.ALL.get(rotationIndex), posOfTheTileToPlace, null);

                newGameState = newGameState.withPlacedTile(tileToPlace);
            }
            case GameState.Action.OCCUPY_TILE: {
                Occupant.Kind kindOfTheOccupantToPlace = (decodedNumber>>4==0) ? Occupant.Kind.PAWN : Occupant.Kind.HUT;
                int idOfZoneOccupiedBy = decodedNumber & ~(1<<4);
                Occupant occupantToPlace = new Occupant(kindOfTheOccupantToPlace,idOfZoneOccupiedBy);

                newGameState = newGameState.withNewOccupant(occupantToPlace);
            }
            case RETAKE_PAWN : {
                Occupant occupantToRemove = gameState.board().occupants().stream().sorted(Comparator.comparingInt(Occupant::zoneId)).toList().get(decodedNumber);
                newGameState = newGameState.withOccupantRemoved(occupantToRemove);
            }
        }
        return new StateAction(newGameState,encodedString);
    }

    private record StateAction(GameState gameState, String base32){
    }
}
