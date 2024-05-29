package ch.epfl.chacun;
/*
 *	Author:      Jeanne, Guillaume
 *	Date:        08/05/2024
 */

import javax.xml.validation.SchemaFactoryLoader;
import java.util.Comparator;

/** Classe des actions du jeu encodées
 * @author Jeanne
 * @author Guillaume
 */
public final class ActionEncoder {

    private ActionEncoder(){}

    /**
     *
     * @param actualGameState le gamestate actuel
     * @param placedTile la dernière tuile placée
     * @return une instance de StateAction avec la valeur encodée de l'action effectuée sur la dernière
     *          tuile posée
     */
    public static StateAction withPlacedTile(GameState actualGameState, PlacedTile placedTile){
        int indexOfPos = actualGameState.board()
                .insertionPositions()
                .stream()
                .sorted(Comparator.comparing(Pos::x)
                        .thenComparing(Pos::y)).
                toList().
                indexOf(placedTile.pos());

        int indexOfRotation = placedTile.rotation().ordinal();
        return new StateAction(actualGameState.withPlacedTile(placedTile),
                Base32.encodeBits10(indexOfPos<<2|indexOfRotation));
    }

    /**
     *
     * @param actualGameState le gamestate actuel
     * @param occupant le dernier occupant placé
     * @return une instance de stateAction avec la valeur encodée de l'action effectuée sur le dernier
     *      occupant placé
     */
    public static StateAction withNewOccupant(GameState actualGameState, Occupant occupant){
        int code;
        if (occupant == null){
            code = 0b11111;
        } else {
            int indexOfOccupant = occupant.kind().ordinal();
            int occupiedZoneNumber = occupant.zoneId();
            code = indexOfOccupant<<4|Zone.localId(occupiedZoneNumber);
        }
        return new StateAction(actualGameState.withNewOccupant(occupant),
                Base32.encodeBits5(code));
    }

    /**
     *
     * @param actualGameState le gamestate actuel
     * @param occupant l'occupant à retirer du board
     * @return une instance de stateAction avec la valeur encodée de l'action effectuée sur l'occupant
     *          retiré
     */
    public static StateAction withOccupantRemoved(GameState actualGameState, Occupant occupant){
        int indexOfOccupant;
        if (occupant == null){
            indexOfOccupant = 0b11111;
        } else {
            indexOfOccupant = actualGameState.board()
                    .occupants()
                    .stream()
                    .filter((occupantKind -> occupantKind.kind() == Occupant.Kind.PAWN))
                    .sorted(Comparator.comparingInt(Occupant::zoneId))
                    .toList()
                    .indexOf(occupant);
        }

        return new StateAction(actualGameState.withOccupantRemoved(occupant),
                Base32.encodeBits5(indexOfOccupant));
    }

    /**
     *
     * @param gameState le gamestate actuel
     * @param encodedString l'action encodée en string
     * @return une instance de stateAction grâce à la méthode décode qui va décoder l'action encodée
     *          en string
     *
     * Une exception peut être lancée par la méthode decode
     */
    public static StateAction decodeAndApply(GameState gameState, String encodedString){
        try {
            return decode(gameState,encodedString);
        } catch (DecoderException e){
            return null;
        }
    }

    /**
     *
     * @param gameState la valeur du gamestate actuel
     * @param encodedString la valeur encodée de l'action, à décoder
     *
     * @return une instance de StateAction avec une valeur décodée du string associé à l'action encodée
     *
     *
     * @throws DecoderException dans le cas ou la prochaine action n'est ni placeTile, ni occupyTile ni retake Pawn
     *
     *
     */
    //TODO voir si tous les cas d'exceptions sont gérés.
    private static StateAction decode(GameState gameState, String encodedString) throws DecoderException{
        checkArgument(Base32.canBeDecoded(encodedString));
        int decodedNumber = Base32.decode(encodedString);

        switch (gameState.nextAction()) {
            case GameState.Action.PLACE_TILE: {
                checkArgument(encodedString.length() == 2);
                int rotationIndex = decodedNumber & ((1 << 2) -1);
                int positionIndex = decodedNumber >> 2;
                checkArgument(positionIndex< gameState.board().insertionPositions().size() && rotationIndex < Rotation.ALL.size());

                Pos posOfTheTileToPlace
                        = gameState.board()
                        .insertionPositions()
                        .stream()
                        .sorted(Comparator.comparing(Pos::x)
                                .thenComparing(Pos::y))
                        .toList()
                        .get(positionIndex);

                PlacedTile tileToPlace
                        = new PlacedTile(gameState.tileToPlace(),
                                            gameState.currentPlayer(),
                                            Rotation.ALL.get(rotationIndex),
                                            posOfTheTileToPlace);

                checkArgument(gameState.board().canAddTile(tileToPlace));
                return withPlacedTile(gameState, tileToPlace);
            }
            case GameState.Action.OCCUPY_TILE: {
                Occupant occupantToPlace;
                if (decodedNumber == 0b11111){
                    occupantToPlace = null;
                } else {
                    Occupant.Kind kindOfTheOccupantToPlace = (decodedNumber >> 4 == 0) ? Occupant.Kind.PAWN : Occupant.Kind.HUT;
                    int numberOfZoneOccupiedBy = decodedNumber & ((1 << 4) - 1);
                    int idOfZoneOccupiedBy = gameState.board().lastPlacedTile().id() * 10 + numberOfZoneOccupiedBy;
                    occupantToPlace = new Occupant(kindOfTheOccupantToPlace, idOfZoneOccupiedBy);
                }
                checkArgument(occupantToPlace == null || gameState.lastTilePotentialOccupants().contains(occupantToPlace));
                return withNewOccupant(gameState,occupantToPlace);
            }
            case RETAKE_PAWN : {
                Occupant occupantToRemove;
                if (decodedNumber == 0b11111) {
                    occupantToRemove = null;
                } else {
                    occupantToRemove = gameState.board()
                            .occupants()
                            .stream()
                            .filter((occupant -> occupant.kind() == Occupant.Kind.PAWN))
                            .sorted(Comparator.comparingInt(Occupant::zoneId))
                            .toList()
                            .get(decodedNumber);
                }
                checkArgument(occupantToRemove == null ||
                        gameState.board().tileWithId(Zone.tileId(occupantToRemove.zoneId())).placer() == gameState.currentPlayer());
                return withOccupantRemoved(gameState, occupantToRemove);
            }
            case null, default:
                throw new DecoderException();
        }
    }

    public record StateAction(GameState gameState, String base32){
    }

    private static class DecoderException extends Exception{
        private DecoderException(){};
    }

    private static void checkArgument(boolean shouldBeTrue) throws DecoderException {
        if (!shouldBeTrue) throw new DecoderException();
    }
}
