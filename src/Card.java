// One playing card. The suit is just for display, only the value matters.
public class Card {
    private final String rank; // "2".."10", "J", "Q", "K", "A"
    private final char suit;   // '♠', '♥', '♦', '♣'

    public Card(String rank, char suit) {
        this.rank = rank;
        this.suit = suit;
    }

    // Number cards = face value, J/Q/K = 10, Ace = 11.
    // Ace dropping to 1 is done later in Scorer. O(1)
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