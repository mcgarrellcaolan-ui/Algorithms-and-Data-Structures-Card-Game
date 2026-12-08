// My tests for the game logic. Run this class on its own - each test prints PASS or FAIL.
// The worked example tests use the same cards as the spec but expect Variant D answers
// (the spec example is Variant A).
// Typing input (letters, numbers out of range, empty names) I tested by hand.
public class GameTests {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("===== Payload Pursuit - Game Tests (Variant " + RuleConfig.VARIANT + ") =====\n");

        testCardValues();
        testSpecWorkedExample();
        testAceEdgeCases();
        testScoring();
        testTargetAdjustment();
        testDeck();
        testPlayer();
        testPlayerList();
        testBotStrategy();
        testQueue();

        System.out.println("\n===== RESULTS: " + passed + " passed, " + failed + " failed =====");
    }

    private static void check(String description, int expected, int actual) {
        if (expected == actual) {
            passed++;
            System.out.println("PASS  " + description + " (got " + actual + ")");
        } else {
            failed++;
            System.out.println("FAIL  " + description + " (expected " + expected + ", got " + actual + ")");
        }
    }

    private static void check(String description, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + description);
        } else {
            failed++;
            System.out.println("FAIL  " + description);
        }
    }

    // e.g. hand("5", "10", "Q") - suit doesn't matter
    private static Hand hand(String... ranks) {
        Hand h = new Hand();
        for (String rank : ranks) {
            h.add(new Card(rank, 'S'));
        }
        return h;
    }

    private static void testCardValues() {
        System.out.println("-- Card values --");
        check("Number card 7 is worth 7", 7, new Card("7", 'S').getValue());
        check("10 is worth 10", 10, new Card("10", 'S').getValue());
        check("Jack is worth 10", 10, new Card("J", 'S').getValue());
        check("Queen is worth 10", 10, new Card("Q", 'S').getValue());
        check("King is worth 10", 10, new Card("K", 'S').getValue());
        check("Ace is worth 11 by default", 11, new Card("A", 'S').getValue());
    }

    private static void testSpecWorkedExample() {
        System.out.println("\n-- Spec worked example (same cards, Variant D values) --");

        // Round 1: Jo44 5 10 Q 3 A = 39 vs target 38. Ace to 1 gives 29 which is worse, so it stays 11
        Hand jo = hand("5", "10", "Q", "3", "A");
        check("Jo44 round 1: Ace stays 11, total 39", 39, Scorer.bestTotal(jo, 38));
        check("Jo44 round 1: overshoot by 1 x3 = 3", 3, Scorer.scoreHand(jo, 38));

        // Sam89 6 9 7 A 8 2 = 43. 43 scores 15, 33 scores 5, so the Ace drops
        Hand sam = hand("6", "9", "7", "A", "8", "2");
        check("Sam89 round 1: Ace drops to 1, 43 -> 33", 33, Scorer.bestTotal(sam, 38));
        check("Sam89 round 1: undershoot by 5 = 5", 5, Scorer.scoreHand(sam, 38));

        // Round 3: spec says 3 J 8 K A = 44, but 3+10+8+10+11 = 42.
        // Target 34: 42 scores 24, 32 scores 2, so the Ace drops to give 32
        Hand joRound3 = hand("3", "J", "8", "K", "A");
        check("Jo44 round 3: cards really total 42 (spec typo says 44)", 42, joRound3.getRawTotal());
        check("Jo44 round 3: Ace drops to 1, total 32", 32, Scorer.bestTotal(joRound3, 34));
        check("Jo44 round 3: undershoot by 2 = 2", 2, Scorer.scoreHand(joRound3, 34));

        // Round 4: 7 A K 2 K = 40, Ace drops to give 30 vs target 34
        Hand joRound4 = hand("7", "A", "K", "2", "K");
        check("Jo44 round 4: Ace drops to 1, 40 -> 30", 30, Scorer.bestTotal(joRound4, 34));
        check("Jo44 round 4: undershoot by 4 = 4", 4, Scorer.scoreHand(joRound4, 34));

        // Round 5: 9 3 7 9 K = 38 exactly, perfect hit
        Hand joRound5 = hand("9", "3", "7", "9", "K");
        check("Jo44 round 5: perfect hit = Variant D bonus " + RuleConfig.PERFECT_HIT_BONUS,
                RuleConfig.PERFECT_HIT_BONUS, Scorer.scoreHand(joRound5, 38));
    }

    private static void testAceEdgeCases() {
        System.out.println("\n-- Ace edge cases --");

        // A A K 9 J = 51. 51 scores 33, 41 scores 3, 31 scores 9, so only one Ace drops
        Hand twoAces = hand("A", "A", "K", "9", "J");
        check("Two Aces: only one drops (51 -> 41)", 41, Scorer.bestTotal(twoAces, 40));

        // A A K K = 42 vs 40. Over by 2 scores 6, dropping to 32 scores 8, so it stays over
        Hand staysOver = hand("A", "A", "K", "K");
        check("Two Aces: staying over (score 6) beats dropping under (score 8)",
                42, Scorer.bestTotal(staysOver, 40));

        check("Single Ace under target stays 11", 11, Scorer.bestTotal(hand("A"), 40));

        check("No Aces: total unchanged", 25, Scorer.bestTotal(hand("10", "10", "5"), 40));
    }

    private static void testScoring() {
        System.out.println("\n-- Scoring rules --");
        check("Undershoot: 40 - 32 = 8", 8, Scorer.scoreFor(32, 40));
        check("Overshoot: (45 - 40) x " + RuleConfig.OVERSHOOT_MULTIPLIER,
                5 * RuleConfig.OVERSHOOT_MULTIPLIER, Scorer.scoreFor(45, 40));
        check("Exact hit gives perfect bonus", RuleConfig.PERFECT_HIT_BONUS, Scorer.scoreFor(40, 40));
    }

    private static void testTargetAdjustment() {
        System.out.println("\n-- Target adjustment --");
        check("Both under 40 -> target rises by " + RuleConfig.TARGET_SHIFT_BOTH_UNDER,
                40 + RuleConfig.TARGET_SHIFT_BOTH_UNDER, Scorer.nextTarget(35, 30, 40));
        check("Both over 40 -> target drops by " + (-RuleConfig.TARGET_SHIFT_BOTH_OVER),
                40 + RuleConfig.TARGET_SHIFT_BOTH_OVER, Scorer.nextTarget(45, 50, 40));
        check("One over, one under -> target unchanged", 40, Scorer.nextTarget(45, 35, 40));
        check("One exact, one under -> target unchanged", 40, Scorer.nextTarget(40, 35, 40));
        check("Both exact -> target unchanged", 40, Scorer.nextTarget(40, 40, 40));
    }

    private static void testDeck() {
        System.out.println("\n-- Deck (array-based stack) --");
        Deck deck = new Deck();
        check("New deck has 52 cards", 52, deck.size());

        deck.shuffle();
        check("Shuffle keeps 52 cards", 52, deck.size());

        // draw all 52 and check there are no repeats
        String[] seen = new String[52];
        boolean duplicate = false;
        for (int i = 0; i < 52; i++) {
            String card = deck.draw().toString();
            for (int j = 0; j < i; j++) {
                if (seen[j].equals(card)) {
                    duplicate = true;
                }
            }
            seen[i] = card;
        }
        check("All 52 shuffled cards are different", !duplicate);
        check("Deck is empty after 52 draws", deck.isEmpty());

        boolean threw = false;
        try {
            deck.draw();
        } catch (IllegalStateException e) {
            threw = true;
        }
        check("Drawing from an empty deck is refused (exception)", threw);

        deck.restock();
        check("Restock refills to 52", 52, deck.size());
    }

    private static void testPlayer() {
        System.out.println("\n-- Player --");
        Player p = new Player("Tester");
        check("New player win % is 0 (no divide by zero)", 0, (int) p.getWinPercentage());

        p.addRoundScore(5);
        p.addRoundScore(-5);
        check("Round scores add up (5 + -5 = 0)", 0, p.getMatchScore());

        p.recordMatch(true);
        p.resetMatchScore();
        p.addRoundScore(20);
        p.recordMatch(false);
        check("Matches played = 2", 2, p.getMatchesPlayed());
        check("Wins = 1", 1, p.getWins());
        check("Win % = 50", 50, (int) p.getWinPercentage());
        check("History keeps 2nd match score", 20, p.getHistoryScore(1));
    }

    private static void testPlayerList() {
        System.out.println("\n-- PlayerList (array-based list) --");
        PlayerList list = new PlayerList();
        check("New list is empty", list.isEmpty());

        // 15 players so the array (starts at 10) has to grow
        for (int i = 1; i <= 15; i++) {
            list.add(new Player("P" + i));
        }
        check("List grows past 10 players", 15, list.size());

        check("Search finds a player (ignoring case)", list.findByName("p12") != null);
        check("Search returns null for a missing player", list.findByName("Nobody") == null);

        Player p3 = list.findByName("P3");
        Player p7 = list.findByName("P7");
        p3.recordMatch(true);
        p3.recordMatch(true);
        p7.recordMatch(true);
        Player[] sorted = list.sortedByWins();
        check("Leaderboard 1st place is P3 (2 wins)", sorted[0] == p3);
        check("Leaderboard 2nd place is P7 (1 win)", sorted[1] == p7);
        check("Ties keep original order (P1 before P2)",
                sorted[2].getName().equals("P1") && sorted[3].getName().equals("P2"));
    }

    private static void testBotStrategy() {
        System.out.println("\n-- Bot strategy (simulation rules) --");
        java.util.Random random = new java.util.Random();

        // 1000 random guesses should all be 3-7
        int lowest = 100;
        int highest = 0;
        for (int i = 0; i < 1000; i++) {
            int g = BotStrategy.firstGuess(random);
            lowest = Math.min(lowest, g);
            highest = Math.max(highest, g);
        }
        check("Bot first guess never below " + RuleConfig.SIM_FIRST_GUESS_MIN,
                lowest >= RuleConfig.SIM_FIRST_GUESS_MIN);
        check("Bot first guess never above " + RuleConfig.SIM_FIRST_GUESS_MAX,
                highest <= RuleConfig.SIM_FIRST_GUESS_MAX);
        check("Bot first guess reaches both ends of the range (3 and 7 seen)",
                lowest == RuleConfig.SIM_FIRST_GUESS_MIN && highest == RuleConfig.SIM_FIRST_GUESS_MAX);

        check("Second bot guesses first guess + " + RuleConfig.SIM_SECOND_PLAYER_OFFSET,
                5 + RuleConfig.SIM_SECOND_PLAYER_OFFSET, BotStrategy.secondGuess(5, 47));
        check("Second bot guess is capped at cards left", 3, BotStrategy.secondGuess(7, 3));

        Player bot = new Player("BotPlayer4", true);
        check("Bot player is marked as a bot", bot.isBot());
        check("Normal player is not a bot", !new Player("Caolan").isBot());
    }

    private static void testQueue() {
        System.out.println("\n-- Queue (linked chain, used by Tournament) --");
        Queue<Player> q = new Queue<>();
        check("New queue is empty", q.isEmpty());

        Player a = new Player("A");
        Player b = new Player("B");
        Player c = new Player("C");
        q.enqueue(a);
        q.enqueue(b);
        q.enqueue(c);
        check("Size is 3 after 3 enqueues", 3, q.size());
        check("getFront shows A without removing it", q.getFront() == a && q.size() == 3);
        check("First in is first out (A)", q.dequeue() == a);
        check("Then B", q.dequeue() == b);

        q.enqueue(a);   // like a winner going back in
        check("C comes out before A, who rejoined at the back", q.dequeue() == c);
        check("Then A", q.dequeue() == a);
        check("Queue is empty again", q.isEmpty());

        boolean threw = false;
        try {
            q.dequeue();
        } catch (IllegalStateException e) {
            threw = true;
        }
        check("Dequeue from an empty queue is refused (exception)", threw);

        q.enqueue(b);
        check("Queue still works after being emptied", q.dequeue() == b);

        q.enqueue(a);
        q.enqueue(b);
        q.clear();
        check("clear() empties the queue", q.isEmpty());
    }
}