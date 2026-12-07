import java.util.Random;

/**
 * How simulated (bot) players choose how many cards to draw.
 * The rules come from the assigned variant in RuleConfig (Variant D):
 *   - first player in a round: random guess from 3 to 7 cards
 *   - second player in a round: the first player's guess + 1
 * Kept in its own class so a smarter strategy can be added later
 * without changing the game code.
 */
public class BotStrategy {

    /** Random guess between SIM_FIRST_GUESS_MIN and SIM_FIRST_GUESS_MAX (inclusive). O(1) */
    public static int firstGuess(Random random) {
        int range = RuleConfig.SIM_FIRST_GUESS_MAX - RuleConfig.SIM_FIRST_GUESS_MIN + 1;
        return RuleConfig.SIM_FIRST_GUESS_MIN + random.nextInt(range);
    }

    /**
     * Second player always guesses the first player's count + the variant offset.
     * Capped at the number of cards left so the bot can never draw from an empty deck. O(1)
     */
    public static int secondGuess(int firstPlayersGuess, int cardsLeft) {
        int guess = firstPlayersGuess + RuleConfig.SIM_SECOND_PLAYER_OFFSET;
        return Math.min(guess, cardsLeft);
    }
}