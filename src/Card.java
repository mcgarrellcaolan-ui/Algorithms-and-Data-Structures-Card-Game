/**
 * Represents a single playing card in Payload Pursuit.
 * Suit is only used for display; the value is what counts in the game.
 */
public class Card {
    private final String rank; // "2".."10", "J", "Q", "K", "A"
    private final char suit;   // '♠', '♥', '♦', '♣'

    public Card(String rank, char suit) {
        this.rank = rank;
        this.suit = suit;
    }

    /**
     * Returns the card's points value. O(1)
     * Number cards = face value, J/Q/K = 10, Ace = 11 by default
     * (Ace optimisation to 1 is handled later when scoring a hand).
     */
    public int getValue() {
        switch (rank) {
            case "A":
                return 11;
            case "J":
            case "Q":
            case "K":
                return 10;
            default:
                return Integer.parseInt(rank);
        }
    }

    public boolean isAce() {
        return rank.equals("A");
    }

    public String getRank() {
        return rank;
    }

    public char getSuit() {
        return suit;
    }

    @Override
    public String toString() {
        return rank + suit;
    }
}