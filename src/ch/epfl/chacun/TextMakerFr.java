package ch.epfl.chacun;

import java.util.*;
import java.util.stream.Collectors;

public final class TextMakerFr implements TextMaker {

    private final Map<PlayerColor, String> playerNames;

    public TextMakerFr(Map<PlayerColor, String> playerNames) {
        this.playerNames=playerNames;
    }


        private String scorers(Set<PlayerColor> scorers) {
            List<String> players = new ArrayList<>();
            for (PlayerColor playerColor : scorers) {
                players.add(playerNames.get(playerColor));
            }
            return switch (players.size()) {
                case 0 -> "personne"; //TODO check if this is correct
                case 1 -> players.getFirst();
                case 2 -> String.join(" et ", players);
                default -> STR."\{String.join(", ", players.subList(0, players.size() - 1))} et \{players.getLast()}";
            };
        }

        private static String animals(Map<Animal.Kind, Integer> animals) {
            return Arrays.stream(Animal.Kind.values())
                    .map(k -> animals.getOrDefault(k, 0) + "×" + k)
                    .collect(Collectors.joining("/"));
        }

        @Override
        public String playerName(PlayerColor playerColor) {
            return playerNames.get(playerColor);
        }

        @Override
        public String points(int points) {
            return String.valueOf(points);
        }

        @Override
        public String playerClosedForestWithMenhir(PlayerColor player) {
            System.out.println(STR."\{playerName(player)}a fermé une forêt contenant un menhir et peut donc placer une tuile menhir.");
            return STR."\{playerName(player)}a fermé une forêt contenant un menhir et peut donc placer une tuile menhir.";
        }

        @Override
        public String playersScoredForest(Set<PlayerColor> scorers,
                                          int points,
                                          int mushroomGroupCount,
                                          int tileCount) {
            String display = "";
            if (scorers(scorers).length() == 1) {
                 display = STR."\{scorers(scorers)}a remporté \{points} points en tant qu'occupant·e majoritaire d'une forêt composée de \{tileCount} tuiles.";
            } else {
                display = STR."\{scorers(scorers)}ont remporté \{points} points en tant qu'occupant·e·s majoritaires d'une forêt composée de \{tileCount} tuiles.";
            }

            if (mushroomGroupCount == 0) {
                display += STR."et de \{mushroomGroupCount} groupe de champignons.";
            } else if (mushroomGroupCount != 0){
                display += STR."et de \{mushroomGroupCount} groupes de champignons.";
            }
            return STR. "\{scorers(scorers)} \{scorers(scorers).length() == 1 ? "a" : "ont"} remporté "+
                   STR. "\{points} \{points > 1 ? "points" : "point"} en tant qu'occupant·e \{scorers(scorers).length() == 1 ? "  majoritaire" : "·s  majoritaires"}" +
                    STR." d'une forêt composée de  \{tileCount} tuile \{tileCount > 1 ? "s" : ""} ." +
                   STR. " \{mushroomGroupCount == 1 ? "et de " + mushroomGroupCount + " groupe de champignons." :
                           STR."et de \{mushroomGroupCount} groupes de champignons."}";
        }

        @Override
        public String playersScoredRiver(Set<PlayerColor> scorers,
                                         int points,
                                         int fishCount,
                                         int tileCount) {
            return String.join("|",
                    scorers(scorers),
                    points(points),
                    String.valueOf(fishCount),
                    String.valueOf(tileCount));
        }

        @Override
        public String playerScoredHuntingTrap(PlayerColor scorer,
                                              int points,
                                              Map<Animal.Kind, Integer> animals) {
            return String.join("|",
                    playerName(scorer),
                    String.valueOf(points),
                    animals(animals));
        }

        @Override
        public String playerScoredLogboat(PlayerColor scorer, int points, int lakeCount) {
            return String.join("|",
                    playerName(scorer),
                    points(points),
                    String.valueOf(lakeCount));
        }

        @Override
        public String playersScoredMeadow(Set<PlayerColor> scorers,
                                          int points,
                                          Map<Animal.Kind, Integer> animals) {
            return String.join(
                    "|",
                    scorers(scorers),
                    points(points),
                    animals(animals));
        }

        @Override
        public String playersScoredRiverSystem(Set<PlayerColor> scorers, int points, int fishCount) {
            return String.join(
                    "|",
                    scorers(scorers),
                    points(points),
                    String.valueOf(fishCount));
        }

        @Override
        public String playersScoredPitTrap(Set<PlayerColor> scorers,
                                           int points,
                                           Map<Animal.Kind, Integer> animals) {
            return String.join("|",
                    scorers(scorers),
                    String.valueOf(points),
                    animals(animals));
        }

        @Override
        public String playersScoredRaft(Set<PlayerColor> scorers, int points, int lakeCount) {
            return String.join("|",
                    scorers(scorers),
                    String.valueOf(points),
                    String.valueOf(lakeCount));
        }

        @Override
        public String playersWon(Set<PlayerColor> winners, int points) {
            return String.join("|",
                    scorers(winners),
                    points(points));
        }

        @Override
        public String clickToOccupy() {
            return "clickToOccupy";
        }

        @Override
        public String clickToUnoccupy() {
            return "clickToUnoccupy";
        }
    }