import java.util.Random;

/**
 * A standard 52-card deck stored as an array-based STACK.
 * - draw() pops the top card in O(1)
 * - shuffle() uses the Fisher-Yates algorithm in O(n)
 * No Java Collections are used - only a plain array.
 */
public class Deck {
    private static final String[] RANKS = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
    private static final char[] SUITS = {'♠', '♥', '♦', '♣'};

    private final Card[] cards = new Card[RuleConfig.DECK_SIZE];
    private int top;   // number of cards left; the next card drawn is cards[top - 1]
    private final Random random = new Random();

    public Deck() {
        restock();
    }

    /** Refill the deck with all 52 cards in order. Called at the start of every round. O(n) */
    public void restock() {
        int i = 0;
        for (char suit : SUITS) {
            for (String rank : RANKS) {
                cards[i] = new Card(rank, suit);
                i++;
            }
        }
        top = RuleConfig.DECK_SIZE;
    }

    /**
     * Fisher-Yates shuffle: walk backwards through the array, swapping each
     * card with a randomly chosen card at or below it. Every ordering is
     * equally likely. O(n)
     */
    public void shuffle() {
        for (int i = top - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);   // random index from 0 to i
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
    }

    /** Pop the top card off the stack. O(1) */
    public Card draw() {
        if (isEmpty()) {
            throw new IllegalStateException("Cannot draw from an empty deck");
        }
        top--;
        return cards[top];
    }

    public boolean isEmpty() {
        return top == 0;
    }

    public int size() {
        return top;
    }
}
