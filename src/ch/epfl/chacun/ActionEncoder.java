package ch.epfl.chacun;

import java.util.Comparator;

/** Final class that encodes and decodes actions
 *
 * @author Jeanne
 * @author Guillaume
 */
public final class ActionEncoder {



    // Private constructor to prevent instantiation
    private ActionEncoder(){}

    //Constant for the case of a null occupant
    private static final int NULL_OCCUPANT = 0b11111;

    // Constants for the shift operations
    private static final int SCHIFT_BY_2 = 2;
    private static final int SCHIFT_BY_4 = 4;

    // Constant to compute the zoneId
    private static final int TO_CONVERT_TO_ZONE_ID = 10;


    /** Realizes the action of placing a tile
     * Calls the method withPlacedTile
     * Calculates the index of the position and the index of the rotation
     *
     * @param actualGameState the current gamestate
     * @param placedTile the last placed tile
     * @return a StateAction instance with the encoded value of the action performed on the last placed tile
     */
    public static StateAction withPlacedTile(GameState actualGameState, 
                                             PlacedTile placedTile){

        /**Iterates on the insertion positions of the board and sorts them by x and y
         * Get the index of the position of the tile to place
         */
        int indexOfPos = actualGameState.board()
                .insertionPositions()
                .stream()
                .sorted(Comparator.comparing(Pos::x)
                        .thenComparing(Pos::y))
                .toList()
                .indexOf(placedTile.pos());

        //Get the ordinal of the rotation of the tile to place and compute the code
        int indexOfRotation = placedTile.rotation().ordinal();
        int code = indexOfPos << SCHIFT_BY_2 | indexOfRotation;
        
        return new StateAction(actualGameState.withPlacedTile(placedTile),
                Base32.encodeBits10(code));
    }

    /** Realizes the action of placing an occupant
     * Calls the method withNewOccupant
     * Calculates the index of the occupant and the index of the zone occupied
     *
     * @param actualGameState the current gamestate
     * @param occupant the last placed occupant
     * @return a StateAction instance with the encoded value of the action performed on the last placed occupant
     */
    public static StateAction withNewOccupant(GameState actualGameState,
                                              Occupant occupant){

        int code;

        if (occupant == null){
            code = NULL_OCCUPANT;
        } else {
            int indexOfOccupant = occupant.kind().ordinal();
            int occupiedZoneNumber = Zone.localId(occupant.zoneId());
            code = indexOfOccupant << SCHIFT_BY_4 | occupiedZoneNumber;
        }
        return new StateAction(actualGameState.withNewOccupant(occupant),
                Base32.encodeBits5(code));
    }

    /** Realizes the action of removing an occupant from the board
     * Calls the method withOccupantRemoved
     * Calculates the index of the occupant to remove
     *
     * @param actualGameState the current gamestate
     * @param occupant the occupant to remove
     * @return a StateAction instance with the encoded value of the action performed on the occupant to remove
     */
    public static StateAction withOccupantRemoved(GameState actualGameState,
                                                  Occupant occupant){

        int indexOfOccupant;

        if (occupant == null){
            indexOfOccupant = NULL_OCCUPANT;
        } else {
            /** Filter the occupants of the board to get the pawns and sort them by zoneId
             * Get the index of the occupant to remove
             */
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

    /** Decodes the action encoded in a string and applies it to the gamestate
     *
     * @param gameState the current gamestate
     * @param encodedString the encoded value of the action to decode
     * @return an instance of StateAction with the decoded value of the string given.
     * Returns null if it catches a DecoderException.
     */
    public static StateAction decodeAndApply(GameState gameState,
                                             String encodedString){
        try {
            return decode(gameState,encodedString);
        } catch (DecoderException e){
            return null;
        }
    }

    /** Decodes the action encoded in a string and applies it to the gamestate
     *
     * @param gameState the current gamestate
     * @param encodedString the encoded string
     * @return the corresponding StateAction
     * @throws DecoderException if a condition is not respected
     */
    private static StateAction decode(GameState gameState,
                                      String encodedString) throws DecoderException{

        //check if the string can be decoded by calling the static method
        checkArgument(Base32.canBeDecoded(encodedString));
        int decodedNumber = Base32.decode(encodedString);

        switch (gameState.nextAction()) {
            case GameState.Action.PLACE_TILE: {

                //check if the length of the string is conformed to the encoding
                checkArgument(encodedString.length() == Base32.CODE_LENGTH_CASE_PLACE_TILE);

                // Compute the indexes of the position and the rotation
                int rotationIndex = decodedNumber & ((1 << SCHIFT_BY_2) - 1);
                int positionIndex = decodedNumber >> SCHIFT_BY_2;

                //check if the indexes are in the bounds of the board
                checkArgument(positionIndex < gameState.board().insertionPositions().size()
                        && rotationIndex < Rotation.ALL.size());

                //Get the position of the tile to place
                Pos posOfTheTileToPlace
                        = gameState.board()
                        .insertionPositions()
                        .stream()
                        .sorted(Comparator.comparing(Pos::x)
                                .thenComparing(Pos::y))
                        .toList()
                        .get(positionIndex);

                //Create the tile to place
                PlacedTile tileToPlace
                        = new PlacedTile(gameState.tileToPlace(),
                                            gameState.currentPlayer(),
                                            Rotation.ALL.get(rotationIndex),
                                            posOfTheTileToPlace);

                //check if the tile can be placed
                checkArgument(gameState.board().canAddTile(tileToPlace));
                return withPlacedTile(gameState, tileToPlace);
            }
            case GameState.Action.OCCUPY_TILE: {

                checkArgument(encodedString.length() == Base32.CODE_LENGTH_CASE_OCCUPYTILE_OR_UNOCCUPY);

                Occupant occupantToPlace;

                //check if the decoded number is specific
                if (decodedNumber == NULL_OCCUPANT){
                    occupantToPlace = null;
                } else {
                    Occupant.Kind kindOfTheOccupantToPlace = (decodedNumber >> SCHIFT_BY_4 == 0)
                            ? Occupant.Kind.PAWN : Occupant.Kind.HUT;
                    int numberOfZoneOccupiedBy = decodedNumber & ((1 << SCHIFT_BY_4) - 1);
                    int idOfZoneOccupiedBy = gameState.board().lastPlacedTile().id() * TO_CONVERT_TO_ZONE_ID
                            + numberOfZoneOccupiedBy;
                    occupantToPlace = new Occupant(kindOfTheOccupantToPlace, idOfZoneOccupiedBy);
                }

                //check if the occupant can be placed
                checkArgument(occupantToPlace == null
                        || gameState.lastTilePotentialOccupants().contains(occupantToPlace));
                return withNewOccupant(gameState,occupantToPlace);
            }
            case RETAKE_PAWN : {

                checkArgument(encodedString.length() == Base32.CODE_LENGTH_CASE_OCCUPYTILE_OR_UNOCCUPY);


                Occupant occupantToRemove;
                //check if the decoded number is specific
                if (decodedNumber == NULL_OCCUPANT) {
                    occupantToRemove = null;
                } else {
                    //Get the occupant to remove
                    occupantToRemove = gameState.board()
                            .occupants()
                            .stream()
                            .filter((occupant -> occupant.kind() == Occupant.Kind.PAWN))
                            .sorted(Comparator.comparingInt(Occupant::zoneId))
                            .toList()
                            .get(decodedNumber);
                }
                //check if the occupant can be removed
                checkArgument(occupantToRemove == null ||
                        gameState.board().tileWithId(Zone.tileId(occupantToRemove.zoneId()))
                                .placer() == gameState.currentPlayer());
                return withOccupantRemoved(gameState, occupantToRemove);
            }
            case null, default:
                throw new DecoderException();
        }
    }

    /** Represents a state action
     *
     * @param gameState the current gamestate
     * @param base32 the encoded string
     */
    public record StateAction(GameState gameState, String base32){
    }

    /** Private and personalized exception class
     */
    private static class DecoderException extends Exception{

        //Private constructor to prevent instantiation
        private DecoderException(){};
    }

    /** Checks if a condition is respected
     *
     * @param shouldBeTrue the condition to check
     * @throws DecoderException if the condition is not respected
     */
    private static void checkArgument(boolean shouldBeTrue) throws DecoderException {
        if (!shouldBeTrue) throw new DecoderException();
    }
}