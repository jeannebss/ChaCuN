package ch.epfl.chacun;

import java.util.*;

public record MessageBoard(TextMaker textMaker, List<Message> messages) {

    public record Message(String text, int points, Set<PlayerColor> scorers, Set<Integer> tileIds){
        public Message {
            Objects.requireNonNull(text);
            Preconditions.checkArgument(points>=0);
            scorers = Set.copyOf(scorers);
            tileIds = Set.copyOf(tileIds);
        }
    }

    public MessageBoard {
        messages = List.copyOf(messages);
    }

    public Map<PlayerColor, Integer> points(){
        Map<PlayerColor, Integer> pointRepartition = new HashMap<>();
        for(Message message : messages){
            for(PlayerColor player : message.scorers){
                if(pointRepartition.containsKey(player))
                    pointRepartition.replace(player, pointRepartition.get(player)+ message.points);
                else
                    pointRepartition.put(player, message.points);
            }
        }
        return pointRepartition;

    }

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
        return new MessageBoard(textMaker,messages);
    }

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
        return new MessageBoard(textMaker,messages); // regarder si on ne peut pas mettre this a la place.


    }

    public MessageBoard withScoredHuntingTrap(PlayerColor scorer, Area<Zone.Meadow> adjacentMeadow){

        Set<Animal> animals = Area.animals(adjacentMeadow, new HashSet<>());

        if(!animals.isEmpty()){

            Map<Animal.Kind, Integer> animalRepartition = animalsKindRepartition(animals);

            int points = gainedPoints(animalRepartition);
            List<Message> messageList = new ArrayList<>(messages);
            messageList.add(new Message(
                    textMaker.playerScoredHuntingTrap(scorer, points, animalRepartition),
                    points,
                    Set.of(scorer),
                    adjacentMeadow.tileIds()));
            return new MessageBoard(textMaker,messageList);
        }
        return new MessageBoard(textMaker,messages);
    }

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

        return new MessageBoard(textMaker, messages);

    }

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
        return new MessageBoard(textMaker,messages);
    }

    public MessageBoard withScoredPitTrap(Area<Zone.Meadow> adjacentMeadow, Set<Animal> cancelledAnimals){

        Set<Animal> animals = Area.animals(adjacentMeadow, cancelledAnimals);
        if(!animals.isEmpty()){

            Set<PlayerColor> scorers = adjacentMeadow.majorityOccupants();

            Map<Animal.Kind, Integer> animalRepartition = animalsKindRepartition(animals);


            int points = gainedPoints(animalRepartition);

            List<Message> messageList = new ArrayList<>(messages);
            messageList.add(new Message(
                    textMaker.playersScoredPitTrap(scorers, points, animalRepartition),
                    points,
                    scorers,
                    adjacentMeadow.tileIds()));
            return new MessageBoard(textMaker,messageList);
        }
        return new MessageBoard(textMaker,messages);

    }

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

        return new MessageBoard(textMaker,messages);
    }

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

    private Map<Animal.Kind, Integer> animalsKindRepartition(Set<Animal> animals) {
        Map<Animal.Kind, Integer> animalRepartition = new HashMap<>();
        for(Animal.Kind kind : Animal.Kind.values()){
            if(kind.equals(Animal.Kind.TIGER));
            else{
                int count = 0;
                for(Animal animal : animals){
                    if(animal.kind().equals(kind))
                        count++;
                }
                if(count > 0)
                    animalRepartition.put(kind, count);
            }
        }
        return animalRepartition;
    }

    private int gainedPoints(Map<Animal.Kind, Integer> animalRepartition){
        return Points.forMeadow(animalRepartition.getOrDefault(Animal.Kind.MAMMOTH, 0),
                animalRepartition.getOrDefault(Animal.Kind.AUROCHS, 0),
                animalRepartition.getOrDefault(Animal.Kind.DEER, 0));
    }
}
