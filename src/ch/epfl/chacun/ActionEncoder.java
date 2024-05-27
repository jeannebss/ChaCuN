package ch.epfl.chacun;/*
 *	Author:      Jeanne
 *	Date:        08/05/2024
 */

import java.util.Comparator;

public class ActionEncoder {

    private ActionEncoder(){}

    public static StateAction withPlacedTile(GameState actualGameState, PlacedTile placedTile){
        int indexOfPos = actualGameState.board().insertionPositions().stream().sorted(Comparator.comparing(Pos::x).thenComparing(Pos::y)).toList().indexOf(placedTile.pos());
        int indexOfRotation = placedTile.rotation().ordinal();
        return new StateAction(actualGameState.withPlacedTile(placedTile),
                Base32.encodeBits10(indexOfPos<<2|indexOfRotation));
    }
    public static StateAction withNewOccupant(GameState actualGameState, Occupant occupant){
        int code;
        if (occupant==null){
            code = 0b11111;
        } else {
            int indexOfOccupant = occupant.kind().ordinal();
            int occupiedZoneNumber = occupant.zoneId();
            code = indexOfOccupant<<4|Zone.localId(occupiedZoneNumber);
        }
        return new StateAction(actualGameState.withNewOccupant(occupant),
                Base32.encodeBits5(code));
    }
    public static StateAction withOccupantRemoved(GameState actualGameState, Occupant occupant){
        int indexOfOccupant;
        if (occupant==null){
            indexOfOccupant = 0b11111;
        } else {
            indexOfOccupant = actualGameState.board().occupants().stream().filter((occupantKind -> occupantKind.kind()== Occupant.Kind.PAWN)).sorted(Comparator.comparingInt(Occupant::zoneId)).toList().indexOf(occupant);
        }

        return new StateAction(actualGameState.withOccupantRemoved(occupant),
                Base32.encodeBits5(indexOfOccupant));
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
                if (encodedString.length()!=2){
                    throw new IllegalArgumentException();
                }
                int rotationIndex = decodedNumber & ((1 << 2) -1);
                int positionIndex = decodedNumber >> 2;
                Pos posOfTheTileToPlace = gameState.board().insertionPositions().stream().sorted(Comparator.comparing(Pos::x).thenComparing(Pos::y)).toList().get(positionIndex);
                PlacedTile tileToPlace = new PlacedTile(gameState.tileToPlace(), gameState.currentPlayer(), Rotation.ALL.get(rotationIndex), posOfTheTileToPlace);
                return withPlacedTile(gameState, tileToPlace);
            }
            case GameState.Action.OCCUPY_TILE: {
                Occupant occupantToPlace;
                if (decodedNumber==0b11111){
                    occupantToPlace=null;
                } else {
                    Occupant.Kind kindOfTheOccupantToPlace = (decodedNumber >> 4 == 0) ? Occupant.Kind.PAWN : Occupant.Kind.HUT;
                    int numberOfZoneOccupiedBy = decodedNumber & ((1 << 4) - 1);
                    int idOfZoneOccupiedBy = gameState.board().lastPlacedTile().id() * 10 + numberOfZoneOccupiedBy;
                    occupantToPlace = new Occupant(kindOfTheOccupantToPlace, idOfZoneOccupiedBy);
                }
                if (occupantToPlace !=null && !gameState.lastTilePotentialOccupants().contains(occupantToPlace)) {
                    throw new IllegalArgumentException();
                }
                return withNewOccupant(gameState,occupantToPlace);
            }
            case RETAKE_PAWN : {
                Occupant occupantToRemove;
                if (decodedNumber == 0b11111) {
                    occupantToRemove = null;
                } else {
                    occupantToRemove = gameState.board().occupants().stream().filter((occupant -> occupant.kind() == Occupant.Kind.PAWN)).sorted(Comparator.comparingInt(Occupant::zoneId)).toList().get(decodedNumber);
                }
                if (occupantToRemove!=null && !(occupantToRemove.kind()== Occupant.Kind.PAWN && gameState.board().tileWithId(Zone.tileId(occupantToRemove.zoneId())).placer() == gameState.currentPlayer())) {
                    throw new IllegalArgumentException();
                }
                return withOccupantRemoved(gameState, occupantToRemove);
            }
            case null, default:
                throw new Exception();
        }
    }

    public record StateAction(GameState gameState, String base32){
    }
}
