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

    // value under which the word doesn't require an 's' at the end
    private static final int NOT_PLURAL = 1;

    //The map that contains the player's color and their name
    private final Map<PlayerColor, String> playerNames;

    //The map that contains the animal's kind and their french name
    private final Map<Animal.Kind,String> animalKind = Map.of(
            Animal.Kind.MAMMOTH, "mammouth",
            Animal.Kind.AUROCHS, "auroch",
            Animal.Kind.DEER, "cerf"
    );

    /**
     * The constructor of the class
     *
     * @param playerNames the map that contains the player's color and their name
     */
    public TextMakerFr(Map<PlayerColor, String> playerNames) {
        this.playerNames=playerNames;
    }

    /** Delimits the scorers with their names
     *
     * @param scorers the players that scored
     * @return String the delimited scorers
     */
    private String scorers(Set<PlayerColor> scorers) {
        List<String> players = scorers.stream()
                .sorted(Comparator.comparing(PlayerColor::ordinal))
                .map(this::playerName).toList();
        return delimited(players);
    }

    /** Delimits the animals with their names
     * Filter the animals that are not tigers and are present in the map
     * Map them to their number and their name
     * Calls the withS method to compute the text
     *
     * @param animals the animals and their number
     * @return String the delimited animals
     */
    private String animals(Map<Animal.Kind, Integer> animals) {
        List<String> animalsText = Arrays.stream(Animal.Kind.values())
                .filter(kind -> animals.containsKey(kind) && kind != Animal.Kind.TIGER)
                .map(kind -> withS(animals.get(kind), animalKind.get(kind)))
                .toList();
        return STR."\{delimited(animalsText)}";
    }

    /** Get the player's name from their color
     *
     * @param playerColor the player's color
     * @return String the player's name
     */
    @Override
    public String playerName(PlayerColor playerColor) {
        return playerNames.get(playerColor);
    }

    /** Create the text for the points
     * Check if the number of points is bigger than 1 to change the text
     *
     * @param points the number of points
     * @return String the text for the points
     */
    @Override
    public String points(int points) {
        return withS(points, "point");
    }

    /** Create a specific text when a forest is closed with a menhir
     *
     * @param player the player that closed the forest
     * @return String the text for the closed forest
     */
    @Override
    public String playerClosedForestWithMenhir(PlayerColor player) {
        return STR."\{playerName(player)
                } a fermé une forêt contenant un menhir et peut donc placer une tuile menhir.";
    }

    /** Create a specific text when a forest is closed without a menhir
     * Calls the private method to compute the text
     *
     * @param scorers the players that scored
     * @param points the number of points
     * @param mushroomGroupCount the number of mushroom groups
     * @param tileCount the number of tiles
     * @return String the text for the closed forest
     */
    @Override
    public String playersScoredForest(Set<PlayerColor> scorers,
                                      int points,
                                      int mushroomGroupCount,
                                      int tileCount) {
        return STR. "\{scorersPlurielOrNotWithPoints(scorers,points)} \{
                scorersPlurielOrNotEnd(scorers, "d'une forêt")} \{
                tilesNumber(tileCount)}\{
                (mushroomGroupCount>= NOT_PLURAL ? STR. " et de \{withS(mushroomGroupCount, "groupe")
                        } de champignons." : ".")}";
    }

    /** Create a specific text when a river is closed
     * Calls the private method to compute the text
     *
     * @param scorers the players that scored
     * @param points the number of points
     * @param fishCount the number of fish
     * @param tileCount the number of tiles
     * @return String the text for the closed river
     */
    @Override
    public String playersScoredRiver(Set<PlayerColor> scorers,
                                     int points,
                                     int fishCount,
                                     int tileCount) {
        return STR. "\{scorersPlurielOrNotWithPoints(scorers,points)} \{
                scorersPlurielOrNotEnd(scorers, "d'une rivière")} \{
                tilesNumber(tileCount)}\{
                (fishCount>=NOT_PLURAL ? STR. " et contenant \{withS(fishCount, "poisson")}." : ".")}";
    }

    /** Create a specific text when the hunting trap is scored
     * Calls the private method to compute the text
     *
     * @param scorer the player that scored
     * @param points the number of points
     * @param animals the animals and their number
     * @return String the text for the scored hunting trap
     */
    @Override
    public String playerScoredHuntingTrap(PlayerColor scorer,
                                          int points,
                                          Map<Animal.Kind, Integer> animals) {
        return STR."\{scorersPlurielOrNotWithPoints(Set.of(scorer), points)
                } en plaçant la fosse à pieux dans un pré dans lequel elle est entourée de \{animals(animals)}.";
    }

    /** Create a specific text when the logboat is scored
     * Calls the private method to compute the text
     *
     * @param scorer the player that scored
     * @param points the number of points
     * @param lakeCount the number of lakes
     * @return String the text for the scored logboat
     */
    @Override
    public String playerScoredLogboat(PlayerColor scorer,
                                      int points,
                                      int lakeCount) {
        return STR. "\{scorersPlurielOrNotWithPoints(Set.of(scorer), points)
                } en plaçant la pirogue dans un réseau hydrographique contenant \{
                withS(lakeCount,"lac")}.";
    }

    /** Create a specific text when a meadow is closed
     * Calls the private method to compute the text
     *
     * @param scorers the players that scored
     * @param points the number of points
     * @param animals the animals and their number
     * @return String the text for the closed meadow
     */
    @Override
    public String playersScoredMeadow(Set<PlayerColor> scorers,
                                      int points,
                                      Map<Animal.Kind, Integer> animals) {
        return STR."\{mixMethods(scorers,points, "d'un pré contenant")} \{animals(animals)}.";
    }

    /** Create a specific text when a river system is scored
     * Calls the private method to compute the text
     *
     * @param scorers the players that scored
     * @param points the number of points
     * @param fishCount the number of fish
     * @return String the text for the scored river system
     */
    @Override
    public String playersScoredRiverSystem(Set<PlayerColor> scorers,
                                           int points,
                                           int fishCount) {
        return STR."\{mixMethods(scorers, points,"d'un réseau hydrographique contenant")} \{
                withS(fishCount,"poisson")}.";
    }

    /** Create a specific text when a pit trap is scored
     * Calls the private method to compute the text
     *
     * @param scorers the players that scored
     * @param points the number of points
     * @param animals the animals and their number
     * @return String the text for the scored pit trap
     */
    @Override
    public String playersScoredPitTrap(Set<PlayerColor> scorers,
                                       int points,
                                       Map<Animal.Kind, Integer> animals) {
        return STR."\{mixMethods(scorers, points,
                "d'un pré contenant la grande fosse à pieux entourée de")} \{animals(animals)}.";

    }

    /** Create a specific text when a raft is scored
     * Calls the private method to compute the text
     *
     * @param scorers the players that scored
     * @param points the number of points
     * @param lakeCount the number of lakes
     * @return String the text for the scored raft
     */
    @Override
    public String playersScoredRaft(Set<PlayerColor> scorers,
                                    int points,
                                    int lakeCount) {
        return STR."\{mixMethods(scorers,points,
                "d'un réseau hydrographique contenant le radeau et")} \{
                withS(lakeCount,"lac")}.";
    }

    /** Private method to mix the text for the scorers, their points and their specific text
     *
     * @param scorers the players that scored
     * @param points the number of points
     * @param specifixText the specific text
     * @return String the text to display
     */
    private String mixMethods(Set<PlayerColor> scorers,
                              int points,
                              String specifixText){
        return STR."\{scorersPlurielOrNotWithPoints(scorers, points)
                } \{scorersPlurielOrNotEnd(scorers, specifixText)}";
    }

    /** Create the text to display when the game is over
     *
     * @param winners the players that won
     * @param points the number of points
     * @return String the text to display
     */
    @Override
    public String playersWon(Set<PlayerColor> winners,
                             int points) {
        return STR. "\{scorersPlurielOrNot(winners)} la partie avec \{
                points(points)} !";
    }

    /** Create the text to display when they player might occupy a tile
     *
     * @return String the text to display
     */
    @Override
    public String clickToOccupy() {
        return "Cliquez sur le pion ou la hutte que vous désirez placer, ou ici pour ne pas en placer.";
    }

    /** Create the text to display when they player might unoccupy a tile
     *
     * @return String the text to display
     */
    @Override
    public String clickToUnoccupy() {
        return "Cliquez sur le pion que vous désirez reprendre, ou ici pour ne pas en reprendre.";
    }

    /** Delimits the list of strings
     * Check the size of the list to choose the delimiter
     *
     * @param list the list of strings
     * @return String the delimited list
     */
    private String delimited(List<String> list){
        Preconditions.checkArgument(!list.isEmpty());
        return switch (list.size()) {
            case 1 -> list.getFirst();
            case 2 -> String.join(" et ", list);
            default -> STR."\{String.join(", ", list.subList(0, list.size() - 1))} et \{list.getLast()}";
        };
    }

    /** Create the text for the scorers with the points
     * Calls 2 private methods to compute the text
     *
     * @param scorers the players that scored
     * @param points the number of points
     * @return String the text for the scorers
     */
    private String scorersPlurielOrNotWithPoints(Set<PlayerColor> scorers, int points){
        return STR."\{scorersPlurielOrNot(scorers)} \{points(points)}";
    }

    /** Create the text whether the scorers are plural or not
     *
     * @param scorers the players that scored
     * @return String the text for the scorers
     */
    private String scorersPlurielOrNot(Set<PlayerColor> scorers){
        return scorers.size()>NOT_PLURAL ? STR. "\{scorers(scorers)} ont remporté"
                : STR. "\{scorers(scorers)} a remporté";
    }

    /** Create the text for the scorers with the specific text
     * Check if the number of scorers is bigger than 1 to change the text
     *
     * @param scorers the players that scored
     * @return String the text for the scorers
     */
    private String scorersPlurielOrNotEnd(Set<PlayerColor> scorers, String specificText){
        return scorers.size()>NOT_PLURAL ? STR. "en tant qu'occupant·e·s majoritaires \{specificText}"
                : STR. "en tant qu'occupant·e majoritaire \{specificText}";
    }

    /** Create the text for the tiles
     * Check if the number of tiles is bigger than 1 to change the text
     *
     * @param tileCount the number of tiles
     * @return String the text for the tiles
     */
    private String tilesNumber(int tileCount){
        return STR."composée de \{withS(tileCount, "tuile")}";
    }

    /** Create the text for the number with a specific word
     * Check if the number is bigger than 1 to make the word plural
     *
     * @param number the number
     * @param word the word
     * @return String the text for the points
     */
    private String withS(int number, String word){
        return STR. "\{number} \{number>NOT_PLURAL ? STR."\{word}s" : word}";
    }
}