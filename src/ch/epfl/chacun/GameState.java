package ch.epfl.chacun;

import java.util.*;
import java.util.stream.Stream;

/** Record representing the state of a game of ChaCuN.
 *
 * @author Jeanne
 * @author Guillaume
 * @param players the list of players
 * @param tileDecks the tile decks
 * @param tileToPlace the tile to place
 * @param board the board of the game
 * @param nextAction the next action to perform
 * @param messageBoard the message board
 */

public record GameState(List<PlayerColor> players, TileDecks tileDecks, Tile tileToPlace, Board board, Action nextAction, MessageBoard messageBoard) {

    // Enum representing the possible actions in a game of ChaCuN
    public enum Action{
        START_GAME,
        PLACE_TILE,
        RETAKE_PAWN,
        OCCUPY_TILE,
        END_GAME
    }

    /** Constructs a new game state with the given parameters.
     *
     * @throws IllegalArgumentException if there are less than two players,
     * or either the tile to place is not null, or the next action is not PLACE_TILE
     * @throws NullPointerException if the tile decks, the board, the next action or the message board are null
     */
    public GameState {
        Preconditions.checkArgument(players.size() >=2);
        Preconditions.checkArgument(tileToPlace==null ^ nextAction==Action.PLACE_TILE);
        Objects.requireNonNull(tileDecks);
        Objects.requireNonNull(board);
        Objects.requireNonNull(nextAction);
        Objects.requireNonNull(messageBoard);
        players = List.copyOf(players);
    }

    /** Returns the initial game state with the given parameters.
     *
     * @param players the list of players
     * @param tileDecks the tile decks
     * @param textMaker the text maker
     * @return the initial game state
     */
    public static GameState initial(List<PlayerColor> players, TileDecks tileDecks, TextMaker textMaker){
        return new GameState(players, tileDecks, null, Board.EMPTY, Action.START_GAME, new MessageBoard(textMaker, List.of()));
    }

    /** Returns the current player.
     *
     * @return the current player, or null if the next action is START_GAME or END_GAME
     */
    public PlayerColor currentPlayer(){
        return (nextAction == Action.START_GAME || nextAction == Action.END_GAME) ? null : players.getFirst();
    }

    /** Returns the number of free occupants of the given kind for the given player.
     *
     * @param player the player
     * @param kind the kind of occupant
     * @return the number of free occupants of the given kind for the given player
     */
    public int freeOccupantsCount(PlayerColor player, Occupant.Kind kind){
        return Occupant.occupantsCount(kind) - board().occupantCount(player,kind);
    }

    /** Returns the set of potential occupants for the last placed tile.
     * meaning the player has the necessary occupants in hand to place them,
     * and the area of the zone is not already occupied.
     *
     * @throws IllegalArgumentException if the board is empty
     * @return the set of potential occupants for the last placed tile
     */
    public Set<Occupant> lastTilePotentialOccupants(){
        Preconditions.checkArgument(board != Board.EMPTY);
        Set<Occupant> potentialOccupants = new HashSet<>();
        for (Occupant occupant : board.lastPlacedTile().potentialOccupants()) {

            if ((occupant.kind() == Occupant.Kind.PAWN && freeOccupantsCount(currentPlayer(), Occupant.Kind.PAWN) >0)
                    || (occupant.kind() == Occupant.Kind.HUT && freeOccupantsCount(currentPlayer(), Occupant.Kind.HUT) >0)){
                potentialOccupants.add(occupant);
            }

            switch (board.lastPlacedTile().zoneWithId(occupant.zoneId())) {
                case Zone.Meadow meadow when board.meadowArea(meadow).isOccupied()-> potentialOccupants.remove(occupant);
                case Zone.Forest forest when board.forestArea(forest).isOccupied() -> potentialOccupants.remove(occupant);
                case Zone.River river when board.riverArea(river).isOccupied() && occupant.kind()==Occupant.Kind.PAWN -> potentialOccupants.remove(occupant);
                case Zone.Water water when board.riverSystemArea(water).isOccupied() && occupant.kind()==Occupant.Kind.HUT -> potentialOccupants.remove(occupant);

                default -> {}
            }
        }
        return potentialOccupants;
    }

    /** Place the starting tile on the board.
     * Draw the first normal tile and return a new game state with the starting tile placed.
     *
     * @throws IllegalArgumentException if the next action is not START_GAME
     * @return a Game State with the starting tile placed
     */
    public GameState withStartingTilePlaced(){
        Preconditions.checkArgument(nextAction == Action.START_GAME);

        PlacedTile placedTile = new PlacedTile(tileDecks.topTile(Tile.Kind.START),currentPlayer(),Rotation.NONE,Pos.ORIGIN);
        Board newBoard = board.withNewTile(placedTile);

        TileDecks newTileDecks = tileDecks.withTopTileDrawn(Tile.Kind.START);

        Tile tileTaken = newTileDecks.topTile(Tile.Kind.NORMAL);
        newTileDecks = newTileDecks.withTopTileDrawn(Tile.Kind.NORMAL);

        return new GameState(players,newTileDecks,tileTaken,newBoard,Action.PLACE_TILE,messageBoard);
    }

    /** Place the given tile on the board.
     * Attributes the eventual points won and determine the next action.
     *
     * @param tile the tile to place
     * @throws IllegalArgumentException if the next action is not PLACE_TILE or the tile is not null
     * @return a new game state with the given tile placed
     */
    public GameState withPlacedTile(PlacedTile tile){
        Preconditions.checkArgument(nextAction==Action.PLACE_TILE && tile.occupant()==null);

        Board newBoard = board.withNewTile(tile);
        Action action = Action.OCCUPY_TILE;
        MessageBoard newMessageBoard = messageBoard;

        switch (tile.specialPowerZone()){
            case Zone.Meadow meadow when meadow.specialPower() == Zone.SpecialPower.SHAMAN ->{
                    if (board.occupantCount(currentPlayer(), Occupant.Kind.PAWN)>=1){
                        action = Action.RETAKE_PAWN;
                    }
            }
            case Zone.Lake lake when lake.specialPower() == Zone.SpecialPower.LOGBOAT -> {
                newMessageBoard = newMessageBoard.withScoredLogboat(currentPlayer(), newBoard.riverSystemArea((Zone.Water) tile.specialPowerZone()));
            }
            case Zone.Meadow meadow when meadow.specialPower() == Zone.SpecialPower.HUNTING_TRAP -> {
                Area<Zone.Meadow> adjacentMeadow = newBoard.adjacentMeadow(tile.pos(), (Zone.Meadow) tile.specialPowerZone());

                Set<Animal> animals = Area.animals(adjacentMeadow, newBoard.cancelledAnimals());
                Set<Animal> animalToCancel = cancelAnimals(animals);

                newMessageBoard = newMessageBoard.withScoredHuntingTrap(currentPlayer(),adjacentMeadow, animalToCancel);

                newBoard = newBoard.withMoreCancelledAnimals(animals);

            }
            case null, default -> {}
        }
        GameState gameState = new GameState(players, tileDecks,null,newBoard,action,newMessageBoard);
        return gameState.withTurnFinishedIfOccupationImpossible();
    }

    /** Remove the given occupant from the board, if it is not null.
     * Determine the next action.
     *
     * @param occupant the occupant to remove
     * @throws IllegalArgumentException if the next action is not RETAKE_PAWN and the occupant is not null and not a pawn
     * @return a new game state with the given occupant removed
     */
    public GameState withOccupantRemoved(Occupant occupant){
        Preconditions.checkArgument(nextAction==Action.RETAKE_PAWN || occupant==null || occupant.kind()==Occupant.Kind.PAWN);

        Board newBoard = (occupant != null) ? board.withoutOccupant(occupant) : board;

        GameState gameState = new GameState(players, tileDecks, null, newBoard, Action.OCCUPY_TILE, messageBoard);
        return gameState.withTurnFinishedIfOccupationImpossible();
    }

    /** Occupy the given tile with the given occupant, if it is not null.
     * Determine the next action.
     *
     * @param occupant the occupant to place
     * @throws IllegalArgumentException if the next action is not OCCUPY_TILE
     * @return a new game state with the given tile occupied
     */
    public GameState withNewOccupant(Occupant occupant){

        Preconditions.checkArgument(nextAction==Action.OCCUPY_TILE);

        Board newBoard = (occupant != null) ? board.withOccupant(occupant) : board;

        GameState gameState = new GameState(players, tileDecks, null, newBoard, Action.OCCUPY_TILE, messageBoard);
        return gameState.withTurnFinished();
    }

    /** Change the current player.
     *
     * @return a new list of players with the current player moved to the end
     */
    private List<PlayerColor> changePlayer(){
        List<PlayerColor> newPlayers = new ArrayList<>(List.copyOf(players));
        Collections.rotate(newPlayers, -1);
        return newPlayers;
    }

    /** Return a new game state with the current turn finished if the occupation is impossible.
     *
     * @return a new game state with the current turn finished if the occupation is impossible
     */
    private GameState withTurnFinishedIfOccupationImpossible(){
        return (lastTilePotentialOccupants().isEmpty() ? withTurnFinished() : this);
    }

    /** Returns a new game state with the current turn finished.
     * Closes the forests and attributes the points won.
     * Determines if a second turn is necessary.
     * Closes the rivers and attributes the points won.
     * Draws the next tile to place.
     * If it's not null, returns a new game state with the next tile to place.
     *
     * @return a new game state with the current turn finished
     */
    private GameState withTurnFinished(){

        Board newBoard = board;
        TileDecks newTileDecks = tileDecks;
        MessageBoard newMessageBoard = messageBoard;
        Tile tileToPlace = null;

        boolean secondTurn = false;
        for (Area<Zone.Forest> area : newBoard.forestsClosedByLastTile()) {
            newMessageBoard=newMessageBoard.withScoredForest(area);
            if (area.zones().stream().map(Zone.Forest::kind).anyMatch(kind -> kind== Zone.Forest.Kind.WITH_MENHIR)
                    && newBoard.lastPlacedTile().kind().equals(Tile.Kind.NORMAL) && newTileDecks.deckSize(Tile.Kind.MENHIR)>0) {
                newMessageBoard = newMessageBoard.withClosedForestWithMenhir(currentPlayer(), area);
                secondTurn = true;
            }
        }
        for (Area<Zone.River> area : newBoard.riversClosedByLastTile()) {
            newMessageBoard = newMessageBoard.withScoredRiver(area);
        }
        newBoard = newBoard.withoutGatherersOrFishersIn(newBoard.forestsClosedByLastTile(), newBoard.riversClosedByLastTile());

        if (secondTurn && newTileDecks.menhirTiles()!=null && !newTileDecks.menhirTiles().isEmpty()) {
            newTileDecks = newTileDecks.withTopTileDrawnUntil(Tile.Kind.MENHIR, newBoard::couldPlaceTile);
            tileToPlace = newTileDecks.topTile(Tile.Kind.MENHIR);
            //TODO a enlever
            //newTileDecks = newTileDecks.withTopTileDrawn(Tile.Kind.MENHIR);
        } else if (newTileDecks.normalTiles()!=null && !(newTileDecks.normalTiles().isEmpty())) {
            newTileDecks = newTileDecks.withTopTileDrawnUntil(Tile.Kind.NORMAL, newBoard::couldPlaceTile);
            tileToPlace = newTileDecks.topTile(Tile.Kind.NORMAL);
            //TODO a enlever
            //newTileDecks = newTileDecks.withTopTileDrawn(Tile.Kind.NORMAL);
        }
        if (tileToPlace != null) {
            newTileDecks = newTileDecks.withTopTileDrawn(tileToPlace.kind());
            //TODO condition pas necessaire
            return new GameState(tileToPlace.kind()==Tile.Kind.NORMAL && !secondTurn ? changePlayer() : players, newTileDecks, tileToPlace, newBoard, Action.PLACE_TILE, newMessageBoard);
        }
        GameState gameState = new GameState(players, newTileDecks, null, newBoard, Action.END_GAME, newMessageBoard);
        return gameState.withFinalPointsCounted();
    }

    /** Returns a new game state with the final points counted.
     * If there is a pit trap, cancel the deer furthest from the pit first.
     * else cancel normally the deer, if there is no wildfire.
     * Counts the points of the meadows and the river systems.
     * Determines the winners and the final points.
     *
     * @return a new game state with the final points counted
     */
    private GameState withFinalPointsCounted(){
        Board newBoard = board;
        MessageBoard newMessageBoard = messageBoard;

        for (Area<Zone.Meadow> area : newBoard.meadowAreas()) {

            Set<Animal> animals = Area.animals(area, newBoard.cancelledAnimals());
            boolean wildFirePresent = area.zoneWithSpecialPower(Zone.SpecialPower.WILD_FIRE)!=null;

            if (area.zoneWithSpecialPower(Zone.SpecialPower.PIT_TRAP)!=null){
                int idOfTheTileWithSpecialPower = area.zoneWithSpecialPower(Zone.SpecialPower.PIT_TRAP).tileId();

                Area<Zone.Meadow> adjacentMeadow = newBoard.adjacentMeadow
                        (board.tileWithId(idOfTheTileWithSpecialPower).pos(),
                                (Zone.Meadow) area.zoneWithSpecialPower(Zone.SpecialPower.PIT_TRAP));

                long tigerCount = wildFirePresent ? 0 : animals.stream().
                        filter(animal -> animal.kind().equals(Animal.Kind.TIGER)).count();

                Set<Animal> adjacentAnimals = Area.animals(adjacentMeadow, newBoard.cancelledAnimals());
                Set<Animal> loin = new HashSet<>(animals);
                loin.removeIf(animal -> animal.kind()!=Animal.Kind.TIGER && adjacentAnimals.contains(animal));

                List<Animal> canceledAnimals = Stream.concat(loin.stream(), animals.stream())
                        .filter(animal -> animal.kind()==Animal.Kind.DEER)
                        .distinct()
                        .limit(tigerCount)
                        .toList();

                newBoard = newBoard.withMoreCancelledAnimals(new HashSet<>(canceledAnimals));

                newMessageBoard = newMessageBoard.withScoredPitTrap(adjacentMeadow,newBoard.cancelledAnimals());

            } else if (!wildFirePresent){
                newBoard = newBoard.withMoreCancelledAnimals(cancelAnimals(animals));
            }
            newMessageBoard = newMessageBoard.withScoredMeadow(area,newBoard.cancelledAnimals());
        }

        for (Area<Zone.Water> area : board().riverSystemAreas()){
            if (area.zoneWithSpecialPower(Zone.SpecialPower.RAFT)!=null) {
                newMessageBoard = newMessageBoard.withScoredRaft(area);
            }
            newMessageBoard = newMessageBoard.withScoredRiverSystem(area);
        }

        Set<PlayerColor> winners = new HashSet<>();
        int maxPoints = Collections.max(newMessageBoard.points().values());
        newMessageBoard.points().forEach((player, points) -> {
            if (points == maxPoints) {
                winners.add(player);
            }
        });
        newMessageBoard = newMessageBoard.withWinners(winners,maxPoints);

        return new GameState(players, new TileDecks(List.of(),List.of(),List.of()), null, newBoard, Action.END_GAME, newMessageBoard);
    }

    /** Cancel the animals in the given set of animals
     * by counting the number of tigers and canceling the deer.
     *
     * @param animals the set of animals
     * @return the set of animals to cancel
     */
    private Set<Animal> cancelAnimals(Set<Animal> animals){
        Set<Animal> animalsToCancel = new HashSet<>();

        long tigerCount = animals.stream().filter(animal -> animal.kind()==Animal.Kind.TIGER).count();

        animals.stream()
                .filter(animal -> animal.kind()==Animal.Kind.DEER)
                .limit(tigerCount)
                .forEach(animalsToCancel::add);

        return animalsToCancel;
    }
}