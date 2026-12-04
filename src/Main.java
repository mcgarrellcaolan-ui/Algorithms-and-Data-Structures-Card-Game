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

    public static void main(String[] args) {
        System.out.println("=== Payload Pursuit (Variant " + RuleConfig.VARIANT + ") ===");

        Player p1 = new Player(readName("Player 1 name: "));
        Player p2 = new Player(readName("Player 2 name: "));

        playMatch(p1, p2);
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