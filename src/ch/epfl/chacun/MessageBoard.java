package ch.epfl.chacun;

import java.util.*;

/**Record representing the message board of the game.
 *
 * @author Jeanne
 * @author Guillaume
 * @param textMaker the textMaker used to generate the messages
 * @param messages the list of messages
 */
public record MessageBoard(TextMaker textMaker, List<Message> messages) {

    /**Record representing a message on the message board.
     *
     * @param text the text of the message
     * @param points the points gained by the message
     * @param scorers the players who scored the message
     * @param tileIds the ids of the tiles concerned by the message
     */
    public record Message(String text, int points, Set<PlayerColor> scorers, Set<Integer> tileIds){

        /**Constructs a message with the given text, points, scorers and tileIds.
         * Makes immutable copies of scorers and tileIds.
         *
         * @throws NullPointerException if text is null
         * @throws IllegalArgumentException if points is negative
         */
        public Message {
            Objects.requireNonNull(text);
            Preconditions.checkArgument(points>=0);
            scorers = Set.copyOf(scorers);
            tileIds = Set.copyOf(tileIds);
        }
    }

    /**Constructs a message board with the given textMaker and messages.
     * Makes an immutable copy of messages.
     */
    public MessageBoard {
        messages = List.copyOf(messages);
    }

    /** Returns the points of each player.
     *
     * @return a map associating each player to their points
     */
    public Map<PlayerColor, Integer> points(){
        Map<PlayerColor, Integer> pointRepartition = new HashMap<>();

        for (Message message : messages) {
            for (PlayerColor player : message.scorers) {
                pointRepartition.merge(player, message.points, Integer::sum);
            }
        }
        return pointRepartition;
    }

    /** Returns a message board with a message added.
     * The message is about a player scoring a forest.
     *
     * @param forest the forest scored
     * @return the message board with the message added
     */
    public MessageBoard withScoredForest(Area<Zone.Forest> forest){
        if (forest.isOccupied()) {
            Set<PlayerColor> scorers = forest.majorityOccupants();
            int mushroomGroupCount = Area.mushroomGroupCount(forest);
            int tileCount = forest.tileIds().size();
            int gainedPoints = Points.forClosedForest(tileCount, mushroomGroupCount);
            List<Message> messageList = new ArrayList<>(messages);
            messageList.add(new Message(
                    textMaker.playersScoredForest(scorers, gainedPoints, mushroomGroupCount, tileCount),
                    gainedPoints,
                    scorers,
                    forest.tileIds()));
            return new MessageBoard(textMaker, messageList);
        }
        return this;
    }

    /** Returns a message board with a message added.
     * The message is about a player closing a forest with a menhir.
     *
     * @param player the player who closed the forest
     * @param forest the forest closed
     * @return the message board with the message added
     */
    public MessageBoard withClosedForestWithMenhir(PlayerColor player, Area<Zone.Forest> forest){

        List<Message> messageList = new ArrayList<>(messages);
        messageList.add(new Message(
                textMaker.playerClosedForestWithMenhir(player),
                0,
                new HashSet<>(),
                forest.tileIds())
        );
        return new MessageBoard(textMaker,messageList);
    }

    /** Returns a message board with a message added.
     * The message is about a player scoring a river.
     *
     * @param river the river scored
     * @return the message board with the message added
     */
    public MessageBoard withScoredRiver(Area<Zone.River> river){
        if (river.isOccupied()) {

            Set<PlayerColor> scorers = river.majorityOccupants();
            int fishCount = Area.riverFishCount(river);
            int tileCount = river.tileIds().size();
            int gainedPoints = Points.forClosedRiver(tileCount, fishCount);

            List<Message> messageList = new ArrayList<>(messages);
            messageList.add(new Message(
                    textMaker.playersScoredRiver(scorers, gainedPoints, fishCount, tileCount),
                    gainedPoints,
                    scorers,
                    river.tileIds()));
            return new MessageBoard(textMaker, messageList);
        }
        return this;
    }

    /** Returns a message board with a message added.
     * The message is about a player scoring a hunting trap.
     *
     * @param scorer the player who scored the hunting trap
     * @param adjacentMeadow the meadow adjacent to the hunting trap
     * @return the message board with the message added
     */
    public MessageBoard withScoredHuntingTrap(PlayerColor scorer, Area<Zone.Meadow> adjacentMeadow){

        Set<Animal> animals = Area.animals(adjacentMeadow, new HashSet<>());
        Map<Animal.Kind, Integer> animalRepartition = animalsKindRepartition(animals);

        int points = gainedPoints(animalRepartition);

        if (points > 0){
            List<Message> messageList = new ArrayList<>(messages);
            messageList.add(new Message(
                    textMaker.playerScoredHuntingTrap(scorer, points, animalRepartition),
                    points,
                    Set.of(scorer),
                    adjacentMeadow.tileIds()));
            return new MessageBoard(textMaker,messageList);
        }
        return this;
    }

    /** Returns a message board with a message added.
     * The message is about a player scoring a logboat.
     *
     * @param scorer the player who scored the logboat
     * @param riverSystem the river system where the logboat was scored
     * @return the message board with the message added
     */
    public MessageBoard withScoredLogboat(PlayerColor scorer, Area<Zone.Water> riverSystem){

            int lakeCount = Area.lakeCount(riverSystem);
            int gainedPoints = Points.forLogboat(lakeCount);

            List<Message> messageList = new ArrayList<>(messages);
            messageList.add(new Message(
                    textMaker.playerScoredLogboat(scorer, gainedPoints, lakeCount),
                    gainedPoints,
                    Set.of(scorer),
                    riverSystem.tileIds()));
            return new MessageBoard(textMaker, messageList);
    }

    /** Returns a message board with a message added.
     * The message is about a player scoring a meadow.
     *
     * @param meadow the meadow scored
     * @param cancelledAnimals the animals that were cancelled
     * @return the message board with the message added
     */
    public MessageBoard withScoredMeadow(Area<Zone.Meadow> meadow, Set<Animal> cancelledAnimals){

        Set<Animal> animals = Area.animals(meadow, cancelledAnimals);
        Map<Animal.Kind, Integer> animalRepartition = animalsKindRepartition(animals);

        int points = gainedPoints(animalRepartition);

        if(meadow.isOccupied() && points > 0) {
            List<Message> messageList = new ArrayList<>(messages);
            messageList.add(new Message(
                    textMaker.playersScoredMeadow(meadow.majorityOccupants(), points, animalRepartition),
                    points,
                    meadow.majorityOccupants(),
                    meadow.tileIds()));
            return new MessageBoard(textMaker, messageList);
        }
        return this;
    }

    /** Returns a message board with a message added.
     * The message is about a player scoring a river system.
     *
     * @param riverSystem the river system scored
     * @return the message board with the message added
     */
    public MessageBoard withScoredRiverSystem(Area<Zone.Water> riverSystem){

        int gainedPoints = Points.forRiverSystem(Area.riverSystemFishCount(riverSystem));

        if (riverSystem.isOccupied() && gainedPoints>0){
            List<Message> messageList = new ArrayList<>(messages);
            messageList.add(new Message(
                    textMaker.playersScoredRiverSystem(
                            riverSystem.majorityOccupants(),
                            gainedPoints,
                            Area.riverSystemFishCount(riverSystem)),
                    gainedPoints,
                    riverSystem.majorityOccupants(),
                    riverSystem.tileIds()
            ));
            return new MessageBoard(textMaker, messageList);
        }
        return this;
    }

    /** Returns a message board with a message added.
     * The message is about a player scoring a pit trap.
     *
     * @param adjacentMeadow the meadow adjacent to the pit trap
     * @param cancelledAnimals the animals that were cancelled
     * @return the message board with the message added
     */
    public MessageBoard withScoredPitTrap(Area<Zone.Meadow> adjacentMeadow, Set<Animal> cancelledAnimals){

        Set<Animal> animals = Area.animals(adjacentMeadow, cancelledAnimals);
        Map<Animal.Kind, Integer> animalRepartition = animalsKindRepartition(animals);

        int points = gainedPoints(animalRepartition);

        if(adjacentMeadow.isOccupied() && points > 0){

            Set<PlayerColor> scorers = adjacentMeadow.majorityOccupants();

            List<Message> messageList = new ArrayList<>(messages);
            messageList.add(new Message(
                    textMaker.playersScoredPitTrap(scorers, points, animalRepartition),
                    points,
                    scorers,
                    adjacentMeadow.tileIds()));
            return new MessageBoard(textMaker,messageList);
        }
        return this;
    }

    /** Returns a message board with a message added.
     * The message is about a player scoring a raft.
     *
     * @param riverSystem the river system where the raft was scored
     * @return the message board with the message added
     */
    public MessageBoard withScoredRaft(Area<Zone.Water> riverSystem) {

        if (riverSystem.isOccupied()){

            int gainedPoints = Points.forRaft(Area.lakeCount(riverSystem));

            List<Message> messageList = new ArrayList<>(messages);
            messageList.add(new Message(
                    textMaker.playersScoredRaft(
                            riverSystem.majorityOccupants(),
                            gainedPoints,
                            Area.lakeCount(riverSystem)),
                    gainedPoints,
                    riverSystem.majorityOccupants(),
                    riverSystem.tileIds())
            );
            return new MessageBoard(textMaker,messageList);
        }
        return this;
    }

    /** Returns a message board with a message added.
     * The message is about the winner(s) of the game.
     *
     * @param winners the winner(s) of the game
     * @return points the points of the winner(s)
     */
    public MessageBoard withWinners(Set<PlayerColor> winners, int points){
        List<Message> messageList = new ArrayList<>(messages);
        messageList.add(new Message(
                textMaker.playersWon(winners,points),
                0,
                new HashSet<>(),
                new HashSet<>()
        ));
        return new MessageBoard(textMaker,messageList);
    }

    /** Returns a Map associating each animal to its number of occurrences in the meadow.
     *
     * @param animals the animals in the meadow
     * @return a map associating each animal kind to the number of animals of this kind in the meadow
     */
    private Map<Animal.Kind, Integer> animalsKindRepartition(Set<Animal> animals) {
        Map<Animal.Kind, Integer> animalRepartition = new HashMap<>();
        for(Animal.Kind kind : Animal.Kind.values()){
            int count = animals.stream()
                    .filter(animal -> animal.kind() == kind)
                    .toList().size();
            if(count > 0)
                animalRepartition.put(kind, count);
        }
        return animalRepartition;
    }

    /** Returns the points gained by a player for a meadow.
     *
     * @param animalRepartition the repartition of the animals in the meadow
     * @return the points gained by the player
     */
    private int gainedPoints(Map<Animal.Kind, Integer> animalRepartition){
        return Points.forMeadow(animalRepartition.getOrDefault(Animal.Kind.MAMMOTH, 0),
                animalRepartition.getOrDefault(Animal.Kind.AUROCHS, 0),
                animalRepartition.getOrDefault(Animal.Kind.DEER, 0));
    }
}