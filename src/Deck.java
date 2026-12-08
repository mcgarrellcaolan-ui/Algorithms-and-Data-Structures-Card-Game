import java.util.Random;

// 52 card deck stored as an array-based stack (Week 3).
// draw() is pop - takes the top card in O(1).
// shuffle() is Fisher-Yates in O(n).
public class Deck {
    private static final String[] RANKS = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
    private static final char[] SUITS = {'♠', '♥', '♦', '♣'};

    private final Card[] cards = new Card[RuleConfig.DECK_SIZE];
    private int top;   // cards left, top card is cards[top - 1]
    private final Random random = new Random();

    public Deck() {
        restock();
    }

    // Fill the deck back up with all 52 cards. O(n)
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

    // Fisher-Yates: go backwards and swap each card with a random card at or below it.
    // Every order is equally likely. O(n)
    public void shuffle() {
        for (int i = top - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);   // 0 to i
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
    }

    // Pop the top card. O(1)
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