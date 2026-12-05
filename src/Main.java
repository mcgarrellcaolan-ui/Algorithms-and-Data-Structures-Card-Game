import java.util.Random;
import java.util.Scanner;

/*
 * Payload Pursuit – COM498 Algorithms and Data Structures, Coursework 2
 * Author: Caolan
 *
 * ASSIGNED VARIANT: D (student ID last digit 8–9)
 *   Rounds 5 | Initial target 40 | Overshoot penalty x3 | Perfect hit -5
 *   Target shift +5 (both under) / -5 (both over)
 *   Simulation: first player guesses 3–7 cards, second player +1 card
 * All variant values are held centrally in RuleConfig.
 */
public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static final Random random = new Random();

    // Every player seen while the program is running (in-memory only)
    private static final PlayerList allPlayers = new PlayerList();

    public static void main(String[] args) {
        System.out.println("=== Payload Pursuit (Variant " + RuleConfig.VARIANT + ") ===");
        addPlaceholderPlayers();

        boolean running = true;
        while (running) {
            System.out.println("\n=========== MENU ===========");
            // Numbering matches the menu in the CW2 spec
            System.out.println("1. Play Match");
            System.out.println("2. View Leaderboard");
            System.out.println("3. Run a Simulation (coming soon)");
            System.out.println("4. Compare Two Players");
            System.out.println("5. Search Player History");
            System.out.println("6. List Players with > X Match Wins");
            System.out.println("7. Exit");
            int choice = readInt("Choose an option (1-7): ", 1, 7);

            switch (choice) {
                case 1:
                    startMatch();
                    break;
                case 2:
                    showLeaderboard();
                    break;
                case 3:
                    System.out.println("Simulation is not available yet.");
                    break;
                case 4:
                    comparePlayers();
                    break;
                case 5:
                    searchPlayerHistory();
                    break;
                case 6:
                    listPlayersAboveWins();
                    break;
                case 7:
                    running = false;
                    System.out.println("Thanks for playing!");
                    break;
            }
        }
    }

    /**
     * Level 4 note from the spec: without Simulation (Level 6), include
     * placeholder players so the leaderboard has something to show.
     */
    private static void addPlaceholderPlayers() {
        addPlaceholder("Jo44", new int[]{12, 30, 8, 25}, new boolean[]{true, false, true, true});
        addPlaceholder("Sam89", new int[]{20, 15, 33}, new boolean[]{false, true, false});
        addPlaceholder("Alex07", new int[]{18, 22}, new boolean[]{true, true});
    }

    private static void addPlaceholder(String name, int[] scores, boolean[] wins) {
        Player p = new Player(name);
        for (int i = 0; i < scores.length; i++) {
            p.resetMatchScore();
            p.addRoundScore(scores[i]);
            p.recordMatch(wins[i]);
        }
        p.resetMatchScore();
        allPlayers.add(p);
    }

    /** Menu option 1: get two different names, then play a full match. */
    private static void startMatch() {
        Player p1 = allPlayers.findOrCreate(readName("Player 1 name: "));
        Player p2;
        while (true) {
            p2 = allPlayers.findOrCreate(readName("Player 2 name: "));
            if (p2 != p1) {
                break;
            }
            System.out.println("Player 2 must have a different name.");
        }
        playMatch(p1, p2);
    }

    /** Menu option 2: everyone ordered by most wins. */
    private static void showLeaderboard() {
        if (allPlayers.isEmpty()) {
            System.out.println("No players yet.");
            return;
        }
        Player[] sorted = allPlayers.sortedByWins();
        System.out.println("\n======== LEADERBOARD ========");
        System.out.printf("%-4s %-12s %5s %7s%n", "Pos", "Player", "Wins", "Played");
        for (int i = 0; i < sorted.length; i++) {
            System.out.printf("%-4d %-12s %5d %7d%n", i + 1, sorted[i].getName(),
                    sorted[i].getWins(), sorted[i].getMatchesPlayed());
        }
    }

    /** Menu option 5: look up one player and show their record. */
    private static void searchPlayerHistory() {
        String name = readName("Enter player name to search: ");
        Player p = allPlayers.findByName(name);
        if (p == null) {
            System.out.println("No player called \"" + name + "\" found.");
            return;
        }
        System.out.println("\n--- " + p.getName() + " ---");
        System.out.println("Matches played: " + p.getMatchesPlayed());
        System.out.println("Wins: " + p.getWins());
        System.out.printf("Win percentage: %.1f%%%n", p.getWinPercentage());
        if (p.getMatchesPlayed() > 0) {
            System.out.print("Final scores by match: ");
            for (int i = 0; i < p.getMatchesPlayed(); i++) {
                System.out.print(p.getHistoryScore(i) + " ");
            }
            System.out.println();
        }
    }

    /**
     * Menu option 4 (Level 5): head-to-head stats for two players side by side.
     * Each name is found with a linear search through PlayerList. O(n)
     */
    private static void comparePlayers() {
        Player a = findExistingPlayer("First player to compare: ");
        if (a == null) {
            return;
        }
        Player b = findExistingPlayer("Second player to compare: ");
        if (b == null) {
            return;
        }
        if (a == b) {
            System.out.println("Please choose two different players.");
            return;
        }

        System.out.println("\n========== COMPARE PLAYERS ==========");
        System.out.printf("%-16s %12s %12s%n", "", a.getName(), b.getName());
        System.out.printf("%-16s %12d %12d%n", "Matches played", a.getMatchesPlayed(), b.getMatchesPlayed());
        System.out.printf("%-16s %12d %12d%n", "Wins", a.getWins(), b.getWins());
        System.out.printf("%-16s %11.1f%% %11.1f%%%n", "Win percentage", a.getWinPercentage(), b.getWinPercentage());

        if (a.getWinPercentage() > b.getWinPercentage()) {
            System.out.println(a.getName() + " has the better win rate.");
        } else if (b.getWinPercentage() > a.getWinPercentage()) {
            System.out.println(b.getName() + " has the better win rate.");
        } else {
            System.out.println("Both players have the same win rate.");
        }
    }

    /**
     * Menu option 6 (Level 5): filter - only players with MORE than X wins.
     * Uses the sorted leaderboard so the results come out in order of wins,
     * and stops early once wins drop to X or below (the rest can't qualify).
     */
    private static void listPlayersAboveWins() {
        int x = readInt("Show players with more than how many wins? (0-1000): ", 0, 1000);
        Player[] sorted = allPlayers.sortedByWins();

        System.out.println("\n--- Players with more than " + x + " wins ---");
        int shown = 0;
        for (int i = 0; i < sorted.length; i++) {
            if (sorted[i].getWins() <= x) {
                break;   // list is sorted, so nobody after this can have more than x
            }
            System.out.println(sorted[i].getName() + " - " + sorted[i].getWins() + " wins");
            shown++;
        }
        if (shown == 0) {
            System.out.println("No players have more than " + x + " wins.");
        }
    }

    /** Asks for a name and returns that player, or null (with a message) if not found. */
    private static Player findExistingPlayer(String prompt) {
        String name = readName(prompt);
        Player p = allPlayers.findByName(name);
        if (p == null) {
            System.out.println("No player called \"" + name + "\" found.");
        }
        return p;
    }

    /**
     * Level 3: a full match.
     * - Number of rounds comes from RuleConfig (Variant D = 5)
     * - First player is random in Round 1, then alternates every round
     * - Target starts at RuleConfig.INITIAL_TARGET and changes after each round
     * - Lowest cumulative score wins the match
     */
    private static void playMatch(Player p1, Player p2) {
        p1.resetMatchScore();
        p2.resetMatchScore();

        int target = RuleConfig.INITIAL_TARGET;

        // Random first player for Round 1 only
        boolean p1First = random.nextBoolean();
        Player first = p1First ? p1 : p2;
        Player second = p1First ? p2 : p1;

        for (int round = 1; round <= RuleConfig.ROUNDS_PER_MATCH; round++) {
            System.out.println("\n========== ROUND " + round + " of " + RuleConfig.ROUNDS_PER_MATCH
                    + " | Target: " + target + " ==========");
            System.out.println(first.getName() + " goes first.");

            target = playRound(first, second, target);

            System.out.println("Running totals: " + p1.getName() + " " + p1.getMatchScore()
                    + " | " + p2.getName() + " " + p2.getMatchScore());

            // Swap who goes first for the next round
            Player temp = first;
            first = second;
            second = temp;
        }

        declareMatchWinner(p1, p2);
    }

    /**
     * Plays one round and returns the target for the NEXT round.
     * Both players draw from the same freshly shuffled deck.
     */
    private static int playRound(Player first, Player second, int target) {
        Deck deck = new Deck();   // restocked at the start of every round
        deck.shuffle();

        int firstTotal = playTurn(first, deck, target);
        int secondTotal = playTurn(second, deck, target);

        int firstScore = Scorer.scoreFor(firstTotal, target);
        int secondScore = Scorer.scoreFor(secondTotal, target);
        first.addRoundScore(firstScore);
        second.addRoundScore(secondScore);

        System.out.println("\n--- Round result ---");
        System.out.println(first.getName() + ": " + firstScore + "   " + second.getName() + ": " + secondScore);
        if (firstScore < secondScore) {
            System.out.println(first.getName() + " wins the round!");
        } else if (secondScore < firstScore) {
            System.out.println(second.getName() + " wins the round!");
        } else {
            System.out.println("Round drawn!");
        }

        int newTarget = Scorer.nextTarget(firstTotal, secondTotal, target);
        if (newTarget > target) {
            System.out.println("Both players undershot -> target rises to " + newTarget);
        } else if (newTarget < target) {
            System.out.println("Both players overshot -> target drops to " + newTarget);
        } else {
            System.out.println("Target stays at " + target);
        }
        return newTarget;
    }

    /**
     * One player's turn: guess how many cards, draw them, apply Ace optimisation.
     * Returns the player's FINAL total (after Ace optimisation) so the round
     * can work out both the score and whether they were over or under.
     */
    private static int playTurn(Player player, Deck deck, int target) {
        System.out.println("\n" + player.getName() + "'s turn (" + deck.size() + " cards left)");

        int guess = readInt("How many cards do you want to draw? (1-" + deck.size() + "): ",
                1, deck.size());

        Hand hand = new Hand();
        for (int i = 0; i < guess; i++) {
            hand.add(deck.draw());
        }

        int rawTotal = hand.getRawTotal();
        int finalTotal = Scorer.bestTotal(hand, target);

        System.out.println("Cards drawn: " + hand);
        if (finalTotal != rawTotal) {
            System.out.println("Total " + rawTotal + " -> Ace optimised to " + finalTotal);
        } else {
            System.out.println("Total: " + finalTotal);
        }
        System.out.println("Score: " + Scorer.scoreFor(finalTotal, target));
        return finalTotal;
    }

    /** Lowest cumulative score wins. Updates each player's history for the leaderboard. */
    private static void declareMatchWinner(Player p1, Player p2) {
        System.out.println("\n========== FINAL SCORES ==========");
        System.out.println(p1.getName() + ": " + p1.getMatchScore());
        System.out.println(p2.getName() + ": " + p2.getMatchScore());

        if (p1.getMatchScore() < p2.getMatchScore()) {
            System.out.println(p1.getName() + " wins the match!");
            p1.recordMatch(true);
            p2.recordMatch(false);
        } else if (p2.getMatchScore() < p1.getMatchScore()) {
            System.out.println(p2.getName() + " wins the match!");
            p2.recordMatch(true);
            p1.recordMatch(false);
        } else {
            System.out.println("The match is a draw!");
            p1.recordMatch(false);
            p2.recordMatch(false);
        }
    }

    /** Keep asking until the user types a non-empty name. */
    private static String readName(String prompt) {
        while (true) {
            System.out.print(prompt);
            String name = input.nextLine().trim();
            if (!name.isEmpty()) {
                return name;
            }
            System.out.println("Name can't be empty - try again.");
        }
    }

    /** Keep asking until the user types a whole number between min and max. */
    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("That's not a number - try again.");
            }
        }
    }
}