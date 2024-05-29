package ch.epfl.chacun;

import java.util.*;

/**
 * This class is used to create the text that will be displayed to the players in French.
 * It implements the TextMaker interface.
 *
 * @author Jeanne
 * @author Guillaume
 */
public final class TextMakerFr implements TextMaker {

    //The map that contains the player's color and their name
    private final Map<PlayerColor, String> playerNames;

    /**
     * The constructor of the class
     *
     * @param playerNames the map that contains the player's color and their name
     */
    public TextMakerFr(Map<PlayerColor, String> playerNames) {
        this.playerNames=playerNames;
    }

    private String scorers(Set<PlayerColor> scorers) {
        List<String> players = new ArrayList<>();
        for (PlayerColor playerColor : scorers) {
            players.add(playerNames.get(playerColor));
        }
        return delimited(players);
    }
    private String animals(Map<Animal.Kind, Integer> animals) {
        List<String> list = Arrays.stream(Animal.Kind.values())
                .map(k -> STR."\{animals.getOrDefault(k, 0)} \{k.toString().toLowerCase()}")
                .toList();
        return delimited(list);
    }

    @Override
    public String playerName(PlayerColor playerColor) {
        return playerNames.get(playerColor);
    }

    @Override
    public String points(int points) {
        return STR. "\{points} \{points == 0 || points == 1 ? "point" : "points"}";
    }

    @Override
    public String playerClosedForestWithMenhir(PlayerColor player) {
        return STR."\{playerName(player)} a fermé une forêt contenant un menhir et peut donc placer une tuile menhir.";
    }

    @Override
    public String playersScoredForest(Set<PlayerColor> scorers,
                                      int points,
                                      int mushroomGroupCount,
                                      int tileCount) {
        return scorersPlurielOrNotWithPoints(scorers,points) + scorersPlurielOrNotEnd(scorers, " d'une forêt ")
                + tilesNumber( tileCount) + isMuschrooms(mushroomGroupCount);
    }


    @Override
    public String playersScoredRiver(Set<PlayerColor> scorers,
                                     int points,
                                     int fishCount,
                                     int tileCount) {
        return scorersPlurielOrNotWithPoints(scorers,points) + scorersPlurielOrNotEnd(scorers, " d'une rivière ")
                + tilesNumber(tileCount) + isPoisson(fishCount);
    }

    @Override
    public String playerScoredHuntingTrap(PlayerColor scorer,
                                          int points,
                                          Map<Animal.Kind, Integer> animals) {
        return STR."\{scorersPlurielOrNotWithPoints(Set.of(scorer), points)} en plaçant la fosse à pieux dans un pré dans lequel elle est entourée de \{animals(animals)}";
    }

    @Override
    public String playerScoredLogboat(PlayerColor scorer, int points, int lakeCount) {
        return STR. "\{scorersPlurielOrNotWithPoints(Set.of(scorer), points)} en plaçant la pirogue dans un réseau hydrographique contenant \{lakeCount} \{lakeCount>1 ? "lacs":"lac"}.";
    }

    @Override
    public String playersScoredMeadow(Set<PlayerColor> scorers,
                                      int points,
                                      Map<Animal.Kind, Integer> animals) {
        return STR."\{mixMethods(scorers,points, " d'un pré contenant ")}\{animals(animals)}";
    }

    @Override
    public String playersScoredRiverSystem(Set<PlayerColor> scorers, int points, int fishCount) {
        return STR."\{mixMethods(scorers, points," d'un réseau hydrographique contenant ")} \{fishCount} \{fishCount>1 ? "poissons" : "poisson"}.";
    }

    @Override
    public String playersScoredPitTrap(Set<PlayerColor> scorers,
                                       int points,
                                       Map<Animal.Kind, Integer> animals) {
        return STR."\{mixMethods(scorers, points," d'un pré contenant la grande fosse à pieux entourée de ")} \{animals(animals)}.";

    }

    @Override
    public String playersScoredRaft(Set<PlayerColor> scorers, int points, int lakeCount) {
        return STR."\{mixMethods(scorers,points," d'un réseau hydrographique contenant le radeau et ")} \{lakeCount} \{lakeCount>1 ? "lacs" : "lac"}.";

    }

    private String mixMethods(Set<PlayerColor> scorers, int points, String specifixText){
        return STR."\{scorersPlurielOrNotWithPoints(scorers, points)} \{scorersPlurielOrNotEnd(scorers, specifixText)}";
    }

    @Override
    public String playersWon(Set<PlayerColor> winners, int points) {
        return STR. "\{scorersPlurielOrNot(winners)}la partie avec \{points} \{points>1 ? "points" : "point"}!";
    }

    @Override
    public String clickToOccupy() {
        return "Cliquez sur le pion ou la hutte que vous désirez placer, ou ici pour ne pas en placer.";
    }

    @Override
    public String clickToUnoccupy() {
        return "Cliquez sur le pion que vous désirez reprendre, ou ici pour ne pas en reprendre.";
    }

    //Private methods that construct the chaine
    private String delimited(List<String> list){
        return switch (list.size()) {
            case 0 -> "personne"; //TODO check if this is correct
            case 1 -> list.getFirst();
            case 2 -> String.join(" et ", list);
            default -> STR."\{String.join(", ", list.subList(0, list.size() - 1))} et \{list.getLast()}";
        };
    }

    private String scorersPlurielOrNotWithPoints(Set<PlayerColor> scorers, int points){
        return STR."\{scorersPlurielOrNot(scorers)} \{points(points)}";
    }

    private String scorersPlurielOrNot(Set<PlayerColor> scorers){
        return scorers.size()>1 ? STR. "\{scorers(scorers)} ont remporté"
                : STR. "\{scorers(scorers)} a remporté";
    }

    private String scorersPlurielOrNotEnd(Set<PlayerColor> scorers, String specificText){
        return scorers.size()>1 ? STR. " en tant qu'occupant·e·s majoritaires"
                : STR. " en tant qu'occupant·e majoritaire" + specificText;

    }

    private String tilesNumber(int tileCount){
        return STR."composée de \{tileCount} \{tileCount>1 ?STR. "tuiles " : STR. "tuile "}";
    }

    private String isPoisson(int fishCount){
        String temp = STR. "et contenant \{fishCount}";
        if (fishCount>=1) {
            return (fishCount > 1) ? STR."\{temp} poissons" : STR."\{temp}poisson.";
        }
        return ".";
    }

    private String isMuschrooms(int mushroomGroupCount) {
        String temp = STR. "et de\{mushroomGroupCount}";
        if (mushroomGroupCount >=1) {
            return (mushroomGroupCount > 1) ? STR."\{temp}groupes de champignons." : STR."\{temp}groupe de champignons.";
        }
        return ".";
    }
}