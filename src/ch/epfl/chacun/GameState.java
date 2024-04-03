package ch.epfl.chacun;

import java.util.*;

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
        return Occupant.occupantsCount(kind) - board().occupantCount(player,kind);
    }

    public Set<Occupant> lastTilePotentialOccupants(){
        Preconditions.checkArgument(board != Board.EMPTY);
        return board.lastPlacedTile().potentialOccupants();
    }

    public GameState withStartingTilePlaced(){
        Preconditions.checkArgument(nextAction == Action.START_GAME);
        PlacedTile placedTile = new PlacedTile(tileDecks.topTile(Tile.Kind.START),currentPlayer(),Rotation.NONE,Pos.ORIGIN);
        Board newBoard = board.withNewTile(placedTile);

        TileDecks newTileDecks = tileDecks.withTopTileDrawn(Tile.Kind.START);
        Tile tileTaken = newTileDecks.topTile(Tile.Kind.NORMAL);

        return new GameState(players,newTileDecks,tileTaken,newBoard,Action.PLACE_TILE,messageBoard);

    }

    public GameState withPlacedTile(PlacedTile tile){
        Preconditions.checkArgument(nextAction==Action.PLACE_TILE || tile.occupant()!=null);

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
                newMessageBoard = messageBoard.withScoredLogboat(currentPlayer(), newBoard.riverSystemArea((Zone.Water) newBoard.lastPlacedTile().specialPowerZone()));
            }
            case Zone.Meadow meadow when meadow.specialPower() == Zone.SpecialPower.HUNTING_TRAP -> {
                Area<Zone.Meadow> meadowArea = newBoard.adjacentMeadow(newBoard.lastPlacedTile().pos(), (Zone.Meadow) newBoard.lastPlacedTile().specialPowerZone());
                Set<Animal> animals = Area.animals(meadowArea, newBoard.cancelledAnimals());
                Set<Animal> animalsToCancel = new HashSet<>();

                //TODO degeu a faire une hashMap ou methode privée.

                int tigerCount = 0;
                int deerCount = 0;
                for (Animal animal : animals){
                    if (animal.kind()==Animal.Kind.TIGER){
                        tigerCount+=1;
                    } else if (animal.kind()==Animal.Kind.DEER){
                        deerCount+=1;
                    }
                }
                if (tigerCount>=deerCount){
                    for (Animal animal : animals){
                        if (animal.kind()==Animal.Kind.DEER){
                            animalsToCancel.add(animal);
                        }
                    }
                } else {
                    for (Animal animal : animals){
                        if (animal.kind()==Animal.Kind.DEER && deerCount>0){
                            animalsToCancel.add(animal);
                            deerCount-=1;
                        }
                    }
                }

                //animalsToCancel sera ici passé en paramètres
                newMessageBoard = messageBoard.withScoredHuntingTrap(currentPlayer(),meadowArea);

                //on annule les animaux du pré adjacent une fois les points décomptés
                newBoard.withMoreCancelledAnimals(animals);
            }
            // Est ce plus beau de mettre ici OCCUPY_TILE ou d'instancier la variable directement et seulement la modifier avec le Shaman
            case null, default -> { }

        }


        /*if (lastTilePotentialOccupants().isEmpty() || hasNotTheNecessaryOccupantInHand()){
            return withTurnFinishedIfOccupationImpossible();
        }
        return new GameState(players, tileDecks,null,newBoard,action,newMessageBoard);*/
        GameState gameState = new GameState(players, tileDecks,null,newBoard,action,newMessageBoard);
        return gameState.withTurnFinishedIfOccupationImpossible();
    }

    public GameState withOccupantRemoved(Occupant occupant){
        Preconditions.checkArgument(nextAction==Action.RETAKE_PAWN || occupant==null || occupant.kind()==Occupant.Kind.PAWN);

        Board newBoard = board;
        if (occupant != null) {
            newBoard = board.withoutOccupant(occupant);
        }
        if (board.tileWithId(Zone.tileId(occupant.zoneId())).occupant() != null && !lastTilePotentialOccupants().isEmpty()){
            return withTurnFinishedIfOccupationImpossible();
        }
        return new GameState(players, tileDecks, null, newBoard, Action.OCCUPY_TILE, messageBoard);
    }

    public GameState withNewOccupant(Occupant occupant){

        //TODO : il faut appeler withTurnFinished d'après ED
        Preconditions.checkArgument(nextAction==Action.OCCUPY_TILE);
        Action action = Action.PLACE_TILE;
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
        if (!(newBoard.couldPlaceTile(tileToPlace))) {
            tileToPlace=null;
            action = Action.END_GAME;
        }
        return new GameState(changePlayer(), tileDecks, tileToPlace, newBoard, action, messageBoard);
    }

    private List<PlayerColor> changePlayer(){
        Collections.rotate(players,1);
        return players;
    }


    private GameState withTurnFinishedIfOccupationImpossible(){
        //faire les test
        //TODO voir si pour le point 3, il faut créer une méthode qui passe à l'action suivante ou juste saute le if de withPlacedTile
        if (lastTilePotentialOccupants().isEmpty() || hasNotTheNecessaryOccupantInHand()){
            return withTurnFinished();
        } else {
            return this;
        }
    }

    //TODO a faire
    private GameState withTurnFinished(){
        // A implémenter ici : lorsque les aires sont fermées, les player recoivent leurs occupants à nouveau.
        // Si pré ou river system : redonnent pas pions, sinon utiliser withoutGatherersOrFishersIn pour rivieres et forets;
        //Il faut effectivement retirer les occupants des aires fermées à chaque tour !
        //Ici il faut passer la main : utiliser changePlayers() et reprendre une tuile du tas/la supprimer.
        // Toujours renvoyer les tas de tuiles modifiés
        Board newBoard = board;
        TileDecks newTileDecks = tileDecks;
        MessageBoard newMessageBoard = messageBoard;

        boolean secondTurn = false;
        for (Area<Zone.Forest> area : newBoard.forestsClosedByLastTile()) {
            newMessageBoard.withScoredForest(area);
            for (Zone.Forest forest : area.zones()) {
                if (forest.kind() == Zone.Forest.Kind.WITH_MENHIR
                        && newTileDecks.deckSize(Tile.Kind.MENHIR) != 0
                        && newBoard.couldPlaceTile(newTileDecks.topTile(Tile.Kind.MENHIR))) {
                    newMessageBoard.withClosedForestWithMenhir(currentPlayer(), area);
                    if (newBoard.lastPlacedTile().kind() == Tile.Kind.NORMAL) {
                        secondTurn = true;
                    }
                }
            }
        }
        for (Area<Zone.River> area : newBoard.riversClosedByLastTile()) {
            newMessageBoard.withScoredRiver(area);
        }
        newBoard.withoutGatherersOrFishersIn(newBoard.forestsClosedByLastTile(), newBoard.riversClosedByLastTile());

        if (secondTurn) {
            newTileDecks = newTileDecks.withTopTileDrawnUntil(Tile.Kind.MENHIR, newBoard::couldPlaceTile);
            Tile tileToPlace = newTileDecks.topTile(Tile.Kind.MENHIR);
            if (tileToPlace != null) {
                newTileDecks.withTopTileDrawn(tileToPlace.kind());
                return new GameState(players, newTileDecks, tileToPlace, newBoard, Action.PLACE_TILE, newMessageBoard);
            }
        }
        newTileDecks = newTileDecks.withTopTileDrawnUntil(Tile.Kind.NORMAL, newBoard::couldPlaceTile);
        Tile tileToPlace = newTileDecks.topTile(Tile.Kind.NORMAL);
        if (tileToPlace != null) {
            newTileDecks.withTopTileDrawn(tileToPlace.kind());
            return new GameState(changePlayer(), newTileDecks, tileToPlace, newBoard, Action.PLACE_TILE, newMessageBoard);
        } else {
            return new GameState(players, newTileDecks, null, newBoard, Action.END_GAME, newMessageBoard);
        }
    }

    private boolean hasNotTheNecessaryOccupantInHand() {
        if (!lastTilePotentialOccupants().isEmpty()) {
            for (Occupant occupant : lastTilePotentialOccupants()) {
                if (occupant.kind() == Occupant.Kind.PAWN && freeOccupantsCount(currentPlayer(), Occupant.Kind.PAWN) >= 1
                        || occupant.kind() == Occupant.Kind.HUT && freeOccupantsCount(currentPlayer(), Occupant.Kind.HUT) >= 1) {
                    return false;
                }
            }
        }
        return true;
    }

    //TODO a faire
    private int withFinalPointsCounted(){
        return 0;
    }
}
