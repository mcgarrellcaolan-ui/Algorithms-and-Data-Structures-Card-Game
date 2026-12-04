import java.util.Scanner;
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

        playTwoPlayerRound(p1, p2, RuleConfig.INITIAL_TARGET);
    }

    /**
     * Level 2: two players, one round.
     * Both players draw from the SAME shuffled deck, so the second player
     * can see the first player's result before guessing.
     */
    private static void playTwoPlayerRound(Player p1, Player p2, int target) {
        // Randomly choose who goes first (Level 2 requirement)
        boolean p1First = random.nextBoolean();
        Player first = p1First ? p1 : p2;
        Player second = p1First ? p2 : p1;

        System.out.println("\nTarget: " + target);
        System.out.println(first.getName() + " goes first.");

        // One deck per round: restocked (new Deck) and shuffled at the start
        Deck deck = new Deck();
        deck.shuffle();

        int firstScore = playTurn(first, deck, target);
        first.addRoundScore(firstScore);

        int secondScore = playTurn(second, deck, target);
        second.addRoundScore(secondScore);

        // Lowest score wins the round
        System.out.println("\n--- Round result ---");
        System.out.println(first.getName() + ": " + firstScore);
        System.out.println(second.getName() + ": " + secondScore);

        if (firstScore < secondScore) {
            System.out.println(first.getName() + " wins the round!");
        } else if (secondScore < firstScore) {
            System.out.println(second.getName() + " wins the round!");
        } else {
            System.out.println("It's a draw!");
        }
    }

    /**
     * One player's turn: guess how many cards, draw them, score the hand.
     * The max guess is deck.size() because the first player has already
     * taken cards from the same deck. Returns the round score.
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
        int score = Scorer.scoreFor(finalTotal, target);

        System.out.println("Cards drawn: " + hand);
        if (finalTotal != rawTotal) {
            System.out.println("Total " + rawTotal + " -> Ace optimised to " + finalTotal);
        } else {
            System.out.println("Total: " + finalTotal);
        }
        System.out.println("Score: " + score);
        return score;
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