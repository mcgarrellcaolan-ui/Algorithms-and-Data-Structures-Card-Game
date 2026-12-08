// The cards a player draws in one round.
// Array-based Bag (Week 2) - order doesn't matter, we just add cards and total them up.
public class Hand {
    private final Card[] cards = new Card[RuleConfig.DECK_SIZE];
    private int count = 0;

    // O(1)
    public void add(Card card) {
        if (count == cards.length) {
            throw new IllegalStateException("Hand is full");
        }
        cards[count] = card;
        count++;
    }

    // Total with every Ace as 11. O(n)
    public int getRawTotal() {
        int total = 0;
        for (int i = 0; i < count; i++) {
            total += cards[i].getValue();
        }
        return total;
    }

    // O(n)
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