package ch.epfl.chacun;/*
 *	Author:      Jeanne
 *	Date:        14/03/2024
 */

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class MessageBoardTest {

    @Test
    void MessageTest() {
        int points = 0;
        Set<PlayerColor> scorers = null;
        Set<Integer> tileIds = null;
        assertThrows(NullPointerException.class, () -> new MessageBoard.Message(null, points, scorers, tileIds));
        assertThrows(IllegalArgumentException.class, () -> new MessageBoard.Message("text", -1, scorers, tileIds));
    }

    // Création d'un TextMaker fictif pour éviter NullPointerException
    TextMaker textMaker = new TextMaker() {
        @Override
        public String playerName(PlayerColor playerColor) {
            return playerColor.toString();
        }

        @Override
        public String points(int points) {
            return points + " points";
        }

        @Override
        public String playerClosedForestWithMenhir(PlayerColor player) {
            return player + "has closed a forest with a menhir.";
        }

        @Override
        public String playersScoredForest(Set<PlayerColor> scorers, int points, int mushroomGroupCount, int tileCount) {
            return scorers + "have scored " + points + " points for closing a forest with " + mushroomGroupCount + " mushroom groups and " + tileCount + " tiles.";
        }

        @Override
        public String playersScoredRiver(Set<PlayerColor> scorers, int points, int fishCount, int tileCount) {
            return scorers + "have scored " + points + " points for closing a river with " + fishCount + " fish and " + tileCount + " tiles.";
        }

        @Override
        public String playerScoredHuntingTrap(PlayerColor scorer, int points, Map<Animal.Kind, Integer> animals) {
            return scorer + "has scored " + points + " points for closing a hunting trap with " + animals + " animals.";
        }

        @Override
        public String playerScoredLogboat(PlayerColor scorer, int points, int lakeCount) {
            return scorer + "has scored " + points + " points for closing a logboat with " + lakeCount + " lakes.";
        }

        @Override
        public String playersScoredMeadow(Set<PlayerColor> scorers, int points, Map<Animal.Kind, Integer> animals) {
            return scorers + "have scored " + points + " points for closing a meadow with " + animals + " animals.";
        }

        @Override
        public String playersScoredRiverSystem(Set<PlayerColor> scorers, int points, int fishCount) {
            return scorers + "have scored " + points + " points for closing a river system with " + fishCount + " fish.";
        }

        @Override
        public String playersScoredPitTrap(Set<PlayerColor> scorers, int points, Map<Animal.Kind, Integer> animals) {
            return scorers + "have scored " + points + " points for closing a pit trap with " + animals + " animals.";
        }

        @Override
        public String playersScoredRaft(Set<PlayerColor> scorers, int points, int lakeCount) {
            return scorers + "have scored " + points + " points for closing a raft with " + lakeCount + " lakes.";
        }

        @Override
        public String playersWon(Set<PlayerColor> winners, int points) {
            return winners + "have won the game with " + points + " points.";
        }

        @Override
        public String clickToOccupy() {
            return null;
        }

        @Override
        public String clickToUnoccupy() {
            return null;
        }
    };

    @Test
    void PointsTest() {
        MessageBoard.Message message1 = new MessageBoard.Message("Message 1", 5, Set.of(PlayerColor.RED), Set.of(2, 3));
        MessageBoard.Message message2 = new MessageBoard.Message("Message 2", 10, Set.of(PlayerColor.BLUE, PlayerColor.GREEN), Set.of(4, 5, 6));
        MessageBoard.Message message3 = new MessageBoard.Message("Message 3", 15, Set.of(PlayerColor.RED, PlayerColor.YELLOW), Set.of(7, 8));

        // Création d'une liste de messages
        List<MessageBoard.Message> messages = List.of(message1, message2, message3);

        // Création d'un MessageBoard avec les messages
        MessageBoard messageBoard = new MessageBoard(textMaker, messages);

        // Appel de la méthode points() pour obtenir la répartition des points par joueur
        Map<PlayerColor, Integer> points = messageBoard.points();

        // Vérification que les points sont correctement répartis
        assertEquals(20, points.get(PlayerColor.RED).intValue()); // RED: 5 (message 1) + 15 (message 3)
        assertEquals(10, points.get(PlayerColor.BLUE).intValue()); // BLUE: 10 (message 2)
        assertEquals(10, points.get(PlayerColor.GREEN).intValue()); // GREEN: 10 (message 2)
        assertEquals(15, points.get(PlayerColor.YELLOW).intValue()); // YELLOW: 15 (message 3)

        // Vérification qu'un joueur n'ayant pas marqué de points n'est pas dans la répartition
        assertFalse(points.containsKey(PlayerColor.PURPLE));
    }

    @Test
    void testWithScoredForest() {
        // Création d'une forêt occupée avec quelques occupants
        Set<PlayerColor> scorers = Set.of(PlayerColor.RED, PlayerColor.BLUE);
        Set<Integer> tileIds = Set.of(510, 511);
        Area<Zone.Forest> forest = new Area<>(Set.of(new Zone.Forest(5100, Zone.Forest.Kind.PLAIN), new Zone.Forest(5110, Zone.Forest.Kind.WITH_MUSHROOMS)), new ArrayList<>(scorers), 2);


        // Création d'un MessageBoard vide
        MessageBoard messageBoard = new MessageBoard(textMaker, new ArrayList<>());

        // Appel de la méthode withScoredForest() avec la forêt occupée
        MessageBoard updatedMessageBoard = messageBoard.withScoredForest(forest);

        // Vérification que le message a été correctement ajouté au tableau d'affichage
        List<MessageBoard.Message> messages = updatedMessageBoard.messages();
        assertEquals(1, messages.size()); // Un seul message devrait être ajouté

        MessageBoard.Message addedMessage = messages.get(0);
        assertEquals("[BLUE, RED]have scored 7 points for closing a forest with 1 mushroom groups and 2 tiles.", addedMessage.text());
        assertEquals(7, addedMessage.points()); // Points for closed forest
        assertEquals(scorers, addedMessage.scorers());
        assertEquals(tileIds, addedMessage.tileIds());

        // Vérification que le tableau d'affichage original n'a pas été modifié
        assertEquals(0, messageBoard.messages().size());

        //Verification dans le cas ou la foret n'est pas occupée
        Area<Zone.Forest> forest2 = new Area<>(Set.of(new Zone.Forest(5100, Zone.Forest.Kind.PLAIN), new Zone.Forest(5110, Zone.Forest.Kind.PLAIN)), new ArrayList<>(), 2);
        MessageBoard updatedMessageBoard2 = messageBoard.withScoredForest(forest2);
        assertEquals(0, updatedMessageBoard2.messages().size());
    }

    @Test
    void withClosedForestwithMenhirTest() {
        // Création d'une forêt occupée avec quelques occupants
        Set<PlayerColor> scorers = Set.of(PlayerColor.RED, PlayerColor.BLUE);
        Set<Integer> tileIds = Set.of(510, 511);
        Area<Zone.Forest> forest = new Area<>(Set.of(new Zone.Forest(5100, Zone.Forest.Kind.WITH_MENHIR), new Zone.Forest(5110, Zone.Forest.Kind.PLAIN)), new ArrayList<>(scorers), 2);

        // Création d'un MessageBoard vide
        MessageBoard messageBoard = new MessageBoard(textMaker, new ArrayList<>());

        // Appel de la méthode withClosedForestWithMenhir() avec la forêt occupée
        MessageBoard updatedMessageBoard = messageBoard.withClosedForestWithMenhir(PlayerColor.RED, forest);

        // Vérification que le message a été correctement ajouté au tableau d'affichage
        List<MessageBoard.Message> messages = updatedMessageBoard.messages();
        assertEquals(1, messages.size()); // Un seul message devrait être ajouté

        MessageBoard.Message addedMessage = messages.get(0);
        assertEquals("REDhas closed a forest with a menhir.", addedMessage.text());
        assertEquals(4, addedMessage.points()); // Points for closed forest
        assertEquals(scorers, addedMessage.scorers());
        assertEquals(tileIds, addedMessage.tileIds());

        // Vérification que le tableau d'affichage original n'a pas été modifié
        assertEquals(0, messageBoard.messages().size());
    }

    @Test
    void withScoredRiverTest() {
        // Création d'une rivière occupée avec quelques occupants
        Set<PlayerColor> scorers = Set.of(PlayerColor.RED, PlayerColor.BLUE);
        Set<Integer> tileIds = Set.of(510, 511);
        Area<Zone.River> river = new Area<>(Set.of(new Zone.River(5100, 2, null), new Zone.River(5110, 1, null)), new ArrayList<>(scorers), 2);

        // Création d'un MessageBoard vide
        MessageBoard messageBoard = new MessageBoard(textMaker, new ArrayList<>());

        // Appel de la méthode withScoredRiver() avec la rivière occupée
        MessageBoard updatedMessageBoard = messageBoard.withScoredRiver(river);

        // Vérification que le message a été correctement ajouté au tableau d'affichage
        List<MessageBoard.Message> messages = updatedMessageBoard.messages();
        assertEquals(1, messages.size()); // Un seul message devrait être ajouté

        MessageBoard.Message addedMessage = messages.get(0);
        assertEquals("[RED, BLUE]have scored 5 points for closing a river with 3 fish and 2 tiles.", addedMessage.text());
        assertEquals(5, addedMessage.points()); // Points for closed river
        assertEquals(scorers, addedMessage.scorers());
        assertEquals(tileIds, addedMessage.tileIds());

        // Vérification que le tableau d'affichage original n'a pas été modifié
        assertEquals(0, messageBoard.messages().size());

        //Verification dans le cas ou la rivière n'est pas occupée
        Area<Zone.River> river2 = new Area<>(Set.of(new Zone.River(5100, 2, null), new Zone.River(5110, 1, null)), new ArrayList<>(), 2);
        MessageBoard updatedMessageBoard2 = messageBoard.withScoredRiver(river2);
        assertEquals(0, updatedMessageBoard2.messages().size());
    }

    @Test
    void withScoredHuntingTrapTest() {
        //a faire
    }

    @Test
    void withScoredLogboatTest(){
        //Création d'un réseau hydrographique avec quelques occupants
        Set<PlayerColor> scorers = Set.of(PlayerColor.RED);
        Set<Integer> tileIds = Set.of(510, 511);
        Area<Zone.Water> riverSystem = new Area<>(Set.of(new Zone.River(5100, 2, new Zone.Lake(5110,3,null)), new Zone.Lake(5110, 3, null)), new ArrayList<>(scorers), 2);

        //Création d'un MessageBoard vide
        MessageBoard messageBoard = new MessageBoard(textMaker, new ArrayList<>());

        //Appel de la méthode withScoredLogboat() avec le réseau hydrographique
        MessageBoard updatedMessageBoard = messageBoard.withScoredLogboat(PlayerColor.RED, riverSystem);

        //Vérification que le message a été correctement ajouté au tableau d'affichage
        List<MessageBoard.Message> messages = updatedMessageBoard.messages();
        assertEquals(1, messages.size()); // Un seul message devrait être ajouté

        MessageBoard.Message addedMessage = messages.get(0);
        assertEquals("REDhas scored 2 points for closing a logboat with 1 lakes.", addedMessage.text());
        assertEquals(2, addedMessage.points()); // Points for closed logboat
        assertEquals(scorers, addedMessage.scorers());
        assertEquals(tileIds, addedMessage.tileIds());

        //Vérification que le tableau d'affichage original n'a pas été modifié
        assertEquals(0, messageBoard.messages().size());
    }
    @Test
    void withScoredMeadow(){
        //a faire
    }
    @Test
    void withScoredRiverSystem(){
        //Création d'un réseau hydrographique avec quelques occupants
        Set<PlayerColor> scorers = Set.of(PlayerColor.RED);
        Set<Integer> tileIds = Set.of(510, 511);
        Area<Zone.Water> riverSystem = new Area<>(Set.of(new Zone.River(5100, 2, new Zone.Lake(5110,3,null)), new Zone.Lake(5110, 3, null)), new ArrayList<>(scorers), 2);

        //Création d'un MessageBoard vide
        MessageBoard messageBoard = new MessageBoard(textMaker, new ArrayList<>());

        //Appel de la méthode withScoredRiverSystem() avec le réseau hydrographique
        MessageBoard updatedMessageBoard = messageBoard.withScoredRiverSystem(riverSystem);

        //Vérification que le message a été correctement ajouté au tableau d'affichage
        List<MessageBoard.Message> messages = updatedMessageBoard.messages();
        assertEquals(1, messages.size()); // Un seul message devrait être ajouté

        MessageBoard.Message addedMessage = messages.get(0);
        assertEquals("[RED]have scored 5 points for closing a river system with 5 fish.", addedMessage.text());
        assertEquals(5, addedMessage.points()); // Points for closed river system
        assertEquals(scorers, addedMessage.scorers());
        assertEquals(tileIds, addedMessage.tileIds());

        //Vérification que le tableau d'affichage original n'a pas été modifié
        assertEquals(0, messageBoard.messages().size());

        //Verification dans le cas ou le réseau hydrographique n'est pas occupé
        Area<Zone.Water> riverSystem2 = new Area<>(Set.of(new Zone.River(5100, 2, new Zone.Lake(5110,3,null)), new Zone.Lake(5110, 3, null)), new ArrayList<>(), 2);
        MessageBoard updatedMessageBoard2 = messageBoard.withScoredRiverSystem(riverSystem2);
        assertEquals(0, updatedMessageBoard2.messages().size());

        //Verification dans le cas ou le nombre de poissons est nul
        Area<Zone.Water> riverSystem3 = new Area<>(Set.of(new Zone.River(5100, 0, new Zone.Lake(5110,0,null)), new Zone.Lake(5110, 0, null)), new ArrayList<>(scorers), 2);
        MessageBoard updatedMessageBoard3 = messageBoard.withScoredRiverSystem(riverSystem3);
        assertEquals(0, updatedMessageBoard3.messages().size());
    }

    @Test
    void withScoredPitTrapTest(){
        //a faire
    }

    @Test
    void withScoredRaftTest() {
        //Création d'un réseau hydrographique avec quelques occupants
        Set<PlayerColor> scorers = Set.of(PlayerColor.RED);
        Set<Integer> tileIds = Set.of(510, 511);
        Area<Zone.Water> riverSystem = new Area<>(Set.of(new Zone.River(5100, 2, new Zone.Lake(5110, 3, null)), new Zone.Lake(5110, 3, null)), new ArrayList<>(scorers), 2);

        //Création d'un MessageBoard vide
        MessageBoard messageBoard = new MessageBoard(textMaker, new ArrayList<>());

        //Appel de la méthode withScoredRaft() avec le réseau hydrographique
        MessageBoard updatedMessageBoard = messageBoard.withScoredRaft(riverSystem);

        //Vérification que le message a été correctement ajouté au tableau d'affichage
        List<MessageBoard.Message> messages = updatedMessageBoard.messages();
        assertEquals(1, messages.size()); // Un seul message devrait être ajouté

        MessageBoard.Message addedMessage = messages.get(0);
        assertEquals("[RED]have scored 1 points for closing a raft with 1 lakes.", addedMessage.text());
        assertEquals(1, addedMessage.points()); // Points for closed raft
        assertEquals(scorers, addedMessage.scorers());
        assertEquals(tileIds, addedMessage.tileIds());

        //Vérification que le tableau d'affichage original n'a pas été modifié
        assertEquals(0, messageBoard.messages().size());

        //Verification dans le cas ou le réseau hydrographique n'est pas occupé
        Area<Zone.Water> riverSystem2 = new Area<>(Set.of(new Zone.River(5100, 2, new Zone.Lake(5110, 3, null)), new Zone.Lake(5110, 3, null)), new ArrayList<>(), 2);
        MessageBoard updatedMessageBoard2 = messageBoard.withScoredRaft(riverSystem2);
        assertEquals(0, updatedMessageBoard2.messages().size());

    }

    @Test
    void withWinners(){
        //Création d'un ensemble de joueurs gagnants
        Set<PlayerColor> winners = Set.of(PlayerColor.RED, PlayerColor.BLUE, PlayerColor.GREEN);

        //Création d'un MessageBoard vide
        MessageBoard messageBoard = new MessageBoard(textMaker, new ArrayList<>());

        //Appel de la méthode withWinners() avec l'ensemble de joueurs gagnants
        MessageBoard updatedMessageBoard = messageBoard.withWinners(winners, 50);

        //Vérification que le message a été correctement ajouté au tableau d'affichage
        List<MessageBoard.Message> messages = updatedMessageBoard.messages();
        assertEquals(1, messages.size()); // Un seul message devrait être ajouté

        MessageBoard.Message addedMessage = messages.get(0);
        assertEquals("[GREEN, RED, BLUE]have won the game with 50 points.", addedMessage.text());
        assertEquals(50, addedMessage.points()); // Points for winning the game
        assertEquals(winners, addedMessage.scorers());
        assertEquals(Set.of(), addedMessage.tileIds());

        //Vérification que le tableau d'affichage original n'a pas été modifié
        assertEquals(0, messageBoard.messages().size());
    }
}



