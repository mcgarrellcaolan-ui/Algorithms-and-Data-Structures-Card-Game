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
    public static void main(String[] args) {
        System.out.println("=== Payload Pursuit (Variant " + RuleConfig.VARIANT + ") ===");
        System.out.println("Target: " + RuleConfig.INITIAL_TARGET
                + " | Rounds: " + RuleConfig.ROUNDS_PER_MATCH);

        // Quick check that Card works
        Card ace = new Card("A", '♠');
        Card king = new Card("K", '♥');
        Card seven = new Card("7", '♦');
        System.out.println(ace + " = " + ace.getValue());
        System.out.println(king + " = " + king.getValue());
        System.out.println(seven + " = " + seven.getValue());
    }
}