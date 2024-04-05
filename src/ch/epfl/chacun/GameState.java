package ch.epfl.chacun;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
        Preconditions.checkArgument(tileToPlace==null ^ nextAction==Action.PLACE_TILE);
        Objects.requireNonNull(tileDecks);
        Objects.requireNonNull(board);
        Objects.requireNonNull(nextAction);
        Objects.requireNonNull(messageBoard);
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
        Set<Occupant> potentialOccupants = new HashSet<>();
        for (Occupant occupant : board.lastPlacedTile().potentialOccupants()) {
            //System.out.println(board.lastPlacedTile().zoneWithId(occupant.zoneId()));
            switch (board.lastPlacedTile().zoneWithId(occupant.zoneId())) {
                case Zone.Meadow meadow when !board.meadowArea(meadow).isOccupied() -> potentialOccupants.add(occupant);
                case Zone.Forest forest when !board.forestArea(forest).isOccupied() -> potentialOccupants.add(occupant);
                case Zone.River river when !board.riverArea(river).isOccupied() && occupant.kind()==Occupant.Kind.PAWN -> potentialOccupants.add(occupant);
                case Zone.Water water when !board.riverSystemArea(water).isOccupied() && occupant.kind()==Occupant.Kind.HUT -> potentialOccupants.add(occupant);

                default -> {}
            }
        }
        return potentialOccupants;
    }

    public GameState withStartingTilePlaced(){
        Preconditions.checkArgument(nextAction == Action.START_GAME);
        PlacedTile placedTile = new PlacedTile(tileDecks.topTile(Tile.Kind.START),currentPlayer(),Rotation.NONE,Pos.ORIGIN);
        Board newBoard = board.withNewTile(placedTile);

        TileDecks newTileDecks = tileDecks.withTopTileDrawn(Tile.Kind.START);
        Tile tileTaken = newTileDecks.topTile(Tile.Kind.NORMAL);
        newTileDecks = newTileDecks.withTopTileDrawn(Tile.Kind.NORMAL);

        return new GameState(players,newTileDecks,tileTaken,newBoard,Action.PLACE_TILE,messageBoard);

    }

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
                //newMessageBoard = messageBoard.withScoredLogboat(currentPlayer(), newBoard.riverSystemArea((Zone.Water) newBoard.lastPlacedTile().specialPowerZone()));
                newMessageBoard = newMessageBoard.withScoredLogboat(currentPlayer(), newBoard.riverSystemArea((Zone.Water) newBoard.lastPlacedTile().specialPowerZone()));
            }
            case Zone.Meadow meadow when meadow.specialPower() == Zone.SpecialPower.HUNTING_TRAP -> {
                Area<Zone.Meadow> adjacentMeadow = newBoard.adjacentMeadow(newBoard.lastPlacedTile().pos(), (Zone.Meadow) newBoard.lastPlacedTile().specialPowerZone());

                Set<Animal> animals = Area.animals(adjacentMeadow, newBoard.cancelledAnimals());
                Set<Animal> animalToCancel = cancelAnimals(animals);

                //TODO voir pour utiliser des stream? cf #1057 sur ED : au final deja fait dans la methode pv je crois
                //animals.stream().skip(1)

                //animalsToCancel sera ici passé en paramètres
                //messageBoard.withScoredHuntingTrap(currentPlayer(),adjacentMeadow);

                newMessageBoard = newMessageBoard.withScoredHuntingTrap(currentPlayer(),adjacentMeadow);

                //on annule les animaux du pré adjacent une fois les points décomptés
                // #1071 pas très logique comme reponse du prof
                newBoard = newBoard.withMoreCancelledAnimals(animals);
            }
            // Est ce plus beau de mettre ici OCCUPY_TILE ou d'instancier la variable directement et seulement la modifier avec le Shaman
            case null, default -> { }

        }


        /*if (lastTilePotentialOccupants().isEmpty() || hasNotTheNecessaryOccupantInHand()){
            return withTurnFinishedIfOccupationImpossible();
        }
        return new GameState(players, tileDecks,null,newBoard,action,newMessageBoard);*/
        System.out.println(newMessageBoard);
        GameState gameState = new GameState(players, tileDecks,null,newBoard,action,newMessageBoard);
        return gameState.withTurnFinishedIfOccupationImpossible();
    }

    public GameState withOccupantRemoved(Occupant occupant){
        Preconditions.checkArgument(nextAction==Action.RETAKE_PAWN || occupant==null || occupant.kind()==Occupant.Kind.PAWN);

        Board newBoard = board;// est que ca en fait bien une copie?
        if (occupant != null) { // ca teste si le pion est bien placé dans les méthodes sousja
            newBoard = board.withoutOccupant(occupant);
        }

        System.out.println(messageBoard);

        GameState gameState = new GameState(players, tileDecks, null, newBoard, Action.OCCUPY_TILE, messageBoard);
        return gameState.withTurnFinishedIfOccupationImpossible();
    }

    public GameState withNewOccupant(Occupant occupant){

        Preconditions.checkArgument(nextAction==Action.OCCUPY_TILE);
        Board newBoard = board;
        if (occupant!=null) {
            newBoard = board.withOccupant(occupant);
        }
        System.out.println(messageBoard);

        GameState gameState = new GameState(players, tileDecks, null, newBoard, Action.OCCUPY_TILE, messageBoard);
        return gameState.withTurnFinished();
    }

    private List<PlayerColor> changePlayer(){
        List<PlayerColor> newPlayers = new ArrayList<>(List.copyOf(players));
        Collections.rotate(newPlayers, -1);
        return newPlayers;
    }


    private GameState withTurnFinishedIfOccupationImpossible(){
        //faire les test
        //voir si pour le point 3, il faut créer une méthode qui passe à l'action suivante ou juste saute le if de withPlacedTile

        if (lastTilePotentialOccupants().isEmpty() || hasNotTheNecessaryOccupantInHand()){
            return withTurnFinished();
        } else {
            return this;
        }
    }

    //Normalement finie, à relire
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
        boolean riverIsClosed = false;
        for (Area<Zone.Forest> area : newBoard.forestsClosedByLastTile()) {
            newMessageBoard=newMessageBoard.withScoredForest(area);
            for (Zone.Forest forest : area.zones()) {
                if (forest.kind() == Zone.Forest.Kind.WITH_MENHIR) {
                    newMessageBoard = newMessageBoard.withClosedForestWithMenhir(currentPlayer(), area);
                    if (newBoard.lastPlacedTile().kind() == Tile.Kind.NORMAL) {
                        secondTurn = true;
                    }
                }
            }
        }
        for (Area<Zone.River> area : newBoard.riversClosedByLastTile()) {
            newMessageBoard = newMessageBoard.withScoredRiver(area);
            riverIsClosed = true;
        }
        newBoard = newBoard.withoutGatherersOrFishersIn(newBoard.forestsClosedByLastTile(), newBoard.riversClosedByLastTile());
    //TODO c bizarre et je pense qu'il y a moyen de faire plus propre.
        /*if(riverIsClosed && newTileDecks.normalTiles().isEmpty()) {
            GameState closedRiverGameState = new GameState(players, newTileDecks, null, newBoard, Action.OCCUPY_TILE, newMessageBoard);
            return closedRiverGameState.withFinalPointsCounted();
        }*/

        if (secondTurn && !(newTileDecks.menhirTiles().isEmpty())) {
                newTileDecks = newTileDecks.withTopTileDrawnUntil(Tile.Kind.MENHIR, newBoard::couldPlaceTile);
                Tile tileToPlace = newTileDecks.topTile(Tile.Kind.MENHIR);
                if (tileToPlace != null) {
                    newTileDecks = newTileDecks.withTopTileDrawn(tileToPlace.kind());
                    return new GameState(players, newTileDecks, tileToPlace, newBoard, Action.PLACE_TILE, newMessageBoard);
                }
        }
        if (!(newTileDecks.normalTiles().isEmpty())) {
            newTileDecks = newTileDecks.withTopTileDrawnUntil(Tile.Kind.NORMAL, newBoard::couldPlaceTile);
            Tile tileToPlace = newTileDecks.topTile(Tile.Kind.NORMAL);

            if (tileToPlace != null) {
                newTileDecks = newTileDecks.withTopTileDrawn(tileToPlace.kind());
                return new GameState(changePlayer(), newTileDecks, tileToPlace, newBoard, Action.PLACE_TILE, newMessageBoard);
            }
        }
        GameState gameState = new GameState(players, newTileDecks, null, newBoard, Action.END_GAME, newMessageBoard);
        return gameState.withFinalPointsCounted();
    }

    private boolean hasNotTheNecessaryOccupantInHand() {
        for (Occupant occupant : lastTilePotentialOccupants()) {
            if (occupant.kind() == Occupant.Kind.PAWN && freeOccupantsCount(currentPlayer(), Occupant.Kind.PAWN) >0
                    || occupant.kind() == Occupant.Kind.HUT && freeOccupantsCount(currentPlayer(), Occupant.Kind.HUT) >0) {
                return false;
            }
        }
        return true;
    }

    //a relire normalement bon
    private GameState withFinalPointsCounted(){
        Board newBoard = board;
        MessageBoard newMessageBoard = messageBoard;
        //System.out.println(messageBoard);
        TileDecks newTileDecks = new TileDecks(List.of(),List.of(),List.of());

        for (Area<Zone.Meadow> area : board.meadowAreas()) {

            Set<Animal> animals = Area.animals(area, newBoard.cancelledAnimals());
            if (area.zoneWithSpecialPower(Zone.SpecialPower.WILD_FIRE)==null){
                newBoard = newBoard.withMoreCancelledAnimals(cancelAnimals(animals));
            }
            newMessageBoard = newMessageBoard.withScoredMeadow(area,newBoard.cancelledAnimals());
            if (area.zoneWithSpecialPower(Zone.SpecialPower.PIT_TRAP)!=null){
                int idOfTheTileWithSpecialPower = area.zoneWithSpecialPower(Zone.SpecialPower.PIT_TRAP).tileId();
                Area<Zone.Meadow> adjacentMeadow = newBoard.adjacentMeadow
                        (board.tileWithId(idOfTheTileWithSpecialPower).pos(),
                                (Zone.Meadow) area.zoneWithSpecialPower(Zone.SpecialPower.PIT_TRAP));

                Set<Animal> loin = animals;
                loin.removeAll(Area.animals(adjacentMeadow, newBoard.cancelledAnimals()));
                long tigerCount = animals.stream().
                        filter(animal -> animal.kind() == Animal.Kind.TIGER).count();

                //voir ed #1214 pour les stream
                Stream canceledAnimals = Stream.concat(loin.stream(), animals.stream()
                        .filter(animal -> animal.kind() == Animal.Kind.DEER))
                        .distinct()
                        .limit(tigerCount);
                newBoard = newBoard.withMoreCancelledAnimals((Set<Animal>) canceledAnimals.collect(Collectors.toSet()));

                newMessageBoard = newMessageBoard.withScoredPitTrap(adjacentMeadow,newBoard.cancelledAnimals());
            }
            //newMessageBoard = newMessageBoard.withScoredMeadow(area,newBoard.cancelledAnimals());
        }
        for (Area<Zone.Water> area : board().riverSystemAreas()){
            if (area.zoneWithSpecialPower(Zone.SpecialPower.RAFT)!=null) {
                newMessageBoard = newMessageBoard.withScoredRaft(area);
            }
            newMessageBoard = newMessageBoard.withScoredRiverSystem(area);
        }
        System.out.println(newMessageBoard);
        Set<PlayerColor> winners = new HashSet<>();
        //int maxPoint = newMessageBoard.points().values().stream().max(Comparator.naturalOrder()).get();
        // alternative
        //System.out.println(newMessageBoard.points());
        int maxPoints = 0;
        for(PlayerColor player : newMessageBoard.points().keySet()) // j'ai juste fais une boucle pour trouver le max
            if(newMessageBoard.points().get(player) > maxPoints)  // des points. et j'ai dit que 0 c'est défault.
                maxPoints = newMessageBoard.points().get(player);
        //int maxPoint2 = Collections.max(newMessageBoard.points().values());
        for (PlayerColor player : newMessageBoard.points().keySet()){
            if (newMessageBoard.points().get(player)==maxPoints){
                winners.add(player);
            }
        }
        newMessageBoard = newMessageBoard.withWinners(winners,maxPoints);

        return new GameState(players, newTileDecks, null, newBoard, Action.END_GAME, newMessageBoard);
    }
    private Set<Animal> cancelAnimals(Set<Animal> animals){
        Set<Animal> animalsToCancel = new HashSet<>();

        long tigerCount = animals.stream().filter(animal -> animal.kind() == Animal.Kind.TIGER).count();
        long deerCount = animals.stream().filter(animal -> animal.kind() == Animal.Kind.DEER).count();

        if (tigerCount>=deerCount){
            animalsToCancel.addAll(animals.stream().filter(animal -> animal.kind() == Animal.Kind.DEER)
                    .collect(Collectors.toSet()));

        } else {
            animalsToCancel.addAll(animals.stream().filter(animal -> animal.kind() == Animal.Kind.DEER)
                    .limit(tigerCount).collect(Collectors.toSet()));
        }
        return animalsToCancel;
    }
}
