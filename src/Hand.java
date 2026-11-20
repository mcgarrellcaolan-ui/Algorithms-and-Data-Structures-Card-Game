/**
 * The cards a player has drawn in one round.
 * Implemented as an array-based Bag (week 2): an unordered collection
 * where we only add items and look at what is inside.
 */
public class Hand {
    private final Card[] cards = new Card[RuleConfig.DECK_SIZE];
    private int count = 0;

    /** Add a card to the hand. O(1) */
    public void add(Card card) {
        if (count == cards.length) {
            throw new IllegalStateException("Hand is full");
        }
        cards[count] = card;
        count++;
    }

    /** Total with every Ace counted as 11. O(n) */
    public int getRawTotal() {
        int total = 0;
        for (int i = 0; i < count; i++) {
            total += cards[i].getValue();
        }
        return total;
    }

    /** How many Aces are in the hand. O(n) */
    public int getAceCount() {
        int aces = 0;
        for (int i = 0; i < count; i++) {
            if (cards[i].isAce()) {
                aces++;
            }
        }
        return aces;
    }

    public int size() {
        return count;
    }

    @Override
    public String toString() {
        String result = "";
        for (int i = 0; i < count; i++) {
            result += cards[i] + " ";
        }
        return result.trim();
    }
}