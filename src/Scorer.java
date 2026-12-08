// Scoring, Ace optimisation and target changes. Values come from RuleConfig.
public class Scorer {

    // Under: target - total. Over: (total - target) x 3. Exact: perfect hit bonus.
    public static int scoreFor(int total, int target) {
        if (total < target) {
            return target - total;
        } else if (total > target) {
            return RuleConfig.OVERSHOOT_MULTIPLIER * (total - target);
        } else {
            return RuleConfig.PERFECT_HIT_BONUS;
        }
    }

    // Ace optimisation. Try dropping 0, 1, 2... Aces to 1 (each one takes off 10)
    // and keep the total with the lowest score.
    // I compare scores not distance, e.g. target 40: 45 and 35 are both 5 away
    // but 45 scores 15 and 35 scores 5. Same as the worked example in the spec.
    // O(a) where a = number of Aces
    public static int bestTotal(Hand hand, int target) {
        int bestTotal = hand.getRawTotal();          // start with all Aces as 11
        int bestScore = scoreFor(bestTotal, target);

        for (int reduced = 1; reduced <= hand.getAceCount(); reduced++) {
            int total = hand.getRawTotal() - (10 * reduced);
            int score = scoreFor(total, target);
            if (score < bestScore) {                 // only change if it's actually better
                bestScore = score;
                bestTotal = total;
            }
        }
        return bestTotal;
    }

    // Round score after Ace optimisation
    public static int scoreHand(Hand hand, int target) {
        return scoreFor(bestTotal(hand, target), target);
    }

    // Both under: +5. Both over: -5. Anything else (incl. an exact hit): no change. O(1)
    public static int nextTarget(int total1, int total2, int target) {
        if (total1 < target && total2 < target) {
            return target + RuleConfig.TARGET_SHIFT_BOTH_UNDER;
        } else if (total1 > target && total2 > target) {
            return target + RuleConfig.TARGET_SHIFT_BOTH_OVER;   // adding -5
        }
        return target;
    }
}