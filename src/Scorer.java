/**
 * Scoring rules for Payload Pursuit, including Ace optimisation.
 * All rule values come from RuleConfig (Variant D).
 */
public class Scorer {

    /**
     * Score for a final total against the target:
     *   under the target  -> target - total
     *   over the target   -> multiplier x (total - target)
     *   exactly on target -> perfect hit bonus
     */
    public static int scoreFor(int total, int target) {
        if (total < target) {
            return target - total;
        } else if (total > target) {
            return RuleConfig.OVERSHOOT_MULTIPLIER * (total - target);
        } else {
            return RuleConfig.PERFECT_HIT_BONUS;
        }
    }

    /**
     * Ace optimisation: each Ace can count as 11 or 1. Try every option
     * (0 Aces reduced, 1 Ace reduced, ... all Aces reduced) and return the
     * total that gives the LOWEST score. Reducing an Ace takes 10 off the total.
     * Comparing scores (not just distance) matters: e.g. 45 vs 35 against 40
     * are both 5 away, but 35 scores 5 while 45 scores 15.
     * O(a) where a = number of Aces.
     */
    public static int bestTotal(Hand hand, int target) {
        int bestTotal = hand.getRawTotal();          // all Aces = 11
        int bestScore = scoreFor(bestTotal, target);

        for (int reduced = 1; reduced <= hand.getAceCount(); reduced++) {
            int total = hand.getRawTotal() - (10 * reduced);
            int score = scoreFor(total, target);
            if (score < bestScore) {                 // only switch if it actually improves
                bestScore = score;
                bestTotal = total;
            }
        }
        return bestTotal;
    }

    /** The final round score for a hand, after Ace optimisation. */
    public static int scoreHand(Hand hand, int target) {
        return scoreFor(bestTotal(hand, target), target);
    }

    /**
     * Target adjustment after a round (Variant D values from RuleConfig):
     *   both players under the target -> target + 5
     *   both players over the target  -> target - 5
     *   otherwise (split, or anyone hit it exactly) -> unchanged
     * O(1)
     */
    public static int nextTarget(int total1, int total2, int target) {
        if (total1 < target && total2 < target) {
            return target + RuleConfig.TARGET_SHIFT_BOTH_UNDER;
        } else if (total1 > target && total2 > target) {
            return target + RuleConfig.TARGET_SHIFT_BOTH_OVER;   // shift is -5, so this lowers it
        }
        return target;
    }
}