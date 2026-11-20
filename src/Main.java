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

    public static void main(String[] args) {
        System.out.println("=== Payload Pursuit (Variant " + RuleConfig.VARIANT + ") ===");
        playSingleRound();
    }

    /** Level 1: one player, one round. */
    private static void playSingleRound() {
        int target = RuleConfig.INITIAL_TARGET;
        System.out.println("Target: " + target);

        Deck deck = new Deck();
        deck.shuffle();

        int guess = readInt("How many cards do you want to draw? (1-" + RuleConfig.DECK_SIZE + "): ",
                1, RuleConfig.DECK_SIZE);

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