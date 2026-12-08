import java.util.Random;

// How bots pick how many cards to draw (Variant D):
// going first - random 3 to 7, going second - first player's guess + 1.
// In its own class so a smarter bot can be added later.
public class BotStrategy {

    // Random 3 to 7
    public static int firstGuess(Random random) {
        int range = RuleConfig.SIM_FIRST_GUESS_MAX - RuleConfig.SIM_FIRST_GUESS_MIN + 1;
        return RuleConfig.SIM_FIRST_GUESS_MIN + random.nextInt(range);
    }

    // First guess + 1, but never more than the cards left
    public static int secondGuess(int firstPlayersGuess, int cardsLeft) {
        int guess = firstPlayersGuess + RuleConfig.SIM_SECOND_PLAYER_OFFSET;
        return Math.min(guess, cardsLeft);
    }
}