// All the Variant D rule values in one place.
// Nothing else hard-codes these numbers, so changing variant only means editing this file.
public final class RuleConfig {

    public static final String VARIANT = "D";

    public static final int ROUNDS_PER_MATCH = 5;
    public static final int INITIAL_TARGET = 40;

    public static final int OVERSHOOT_MULTIPLIER = 3;
    public static final int PERFECT_HIT_BONUS = -5;

    public static final int TARGET_SHIFT_BOTH_UNDER = 5;   // both players under
    public static final int TARGET_SHIFT_BOTH_OVER = -5;   // both players over

    public static final int SIM_FIRST_GUESS_MIN = 3;       // bot going first guesses 3-7
    public static final int SIM_FIRST_GUESS_MAX = 7;
    public static final int SIM_SECOND_PLAYER_OFFSET = 1;  // bot going second guesses first + 1

    public static final int PLAYERS_PER_MATCH = 2;
    public static final int DECK_SIZE = 52;

    // private so no RuleConfig objects can be made, it only holds constants
    private RuleConfig() { }
}