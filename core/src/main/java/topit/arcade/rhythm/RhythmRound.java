package topit.arcade.rhythm;

final class RhythmRound {
    enum Judgment { NONE, PERFECT, GOOD, MISS }

    static final double WINDOW = 0.125;
    static final double PERFECT_WINDOW = 0.05;
    private static final int COUNT_IN = 4;
    private static final int NOTES = 32;
    private static final int START_BPM = 100;
    private static final int END_BPM = 128;
    private static final double SECONDS_PER_MINUTE = 60.0;
    private static final double TIME_EPSILON = 1e-9;
    private static final int BASE_HIT_SCORE = 100;
    private static final int STREAK_BONUS_STEP = 25;
    private static final int MAX_STREAK_BONUS_TIERS = 4;
    private static final int STREAK_TIER_SIZE = 5;
    private static final int PERCENT_SCALE = 100;
    private static final int[] LANES = {0, 1, 2, 3, 2, 1, 0, 3, 1, 1, 2, 2, 0, 3, 2, 0};

    private final double[] beats = new double[COUNT_IN + NOTES];
    private int beat;
    private double elapsed;
    private int next;
    private int score, streak, bestStreak, hits, perfectHits;
    private int judgedLane = -1;
    private Judgment lastJudgment = Judgment.NONE;
    private double judgedAt = Double.NEGATIVE_INFINITY;

    RhythmRound() {
        for (int i = 1; i < beats.length; i++) {
            double progress = Math.max(0, i - COUNT_IN - 1) / (double) (NOTES - 2);
            double bpm = START_BPM + progress * (END_BPM - START_BPM);
            beats[i] = beats[i - 1] + SECONDS_PER_MINUTE / bpm;
        }
    }

    int beat() { return beat; }

    void advance(double seconds) {
        elapsed += seconds;
        while (beat + 1 < beats.length && elapsed >= beats[beat + 1]) beat++;
        while (!finished() && elapsed > noteTime(next) + WINDOW + TIME_EPSILON) judge(Judgment.MISS);
    }

    void press(int lane) {
        if (finished() || elapsed < noteTime(next) - WINDOW - TIME_EPSILON) return;
        if (lane != laneAt(next)) {
            judge(Judgment.MISS);
            return;
        }
        double offset = Math.abs(elapsed - noteTime(next));
        judge(offset <= PERFECT_WINDOW + TIME_EPSILON ? Judgment.PERFECT : Judgment.GOOD);
    }

    private void judge(Judgment judgment) {
        judgedLane = laneAt(next++);
        judgedAt = elapsed;
        lastJudgment = judgment;
        if (judgment != Judgment.MISS) {
            hits++;
            if (judgment == Judgment.PERFECT) perfectHits++;
            streak++;
            bestStreak = Math.max(bestStreak, streak);
            int bonusTier = Math.min(MAX_STREAK_BONUS_TIERS, (streak - 1) / STREAK_TIER_SIZE);
            score += BASE_HIT_SCORE + STREAK_BONUS_STEP * bonusTier;
        } else {
            streak = 0;
        }
    }

    double noteTime(int index) { return beats[COUNT_IN + index]; }
    int laneAt(int index) { return LANES[index % LANES.length]; }
    int size() { return NOTES; }
    double elapsed() { return elapsed; }
    int next() { return next; }
    int score() { return score; }
    int streak() { return streak; }
    int bestStreak() { return bestStreak; }
    int hits() { return hits; }
    int perfectHits() { return perfectHits; }
    int accuracyPercent() { return next == 0 ? 0 : Math.round(PERCENT_SCALE * hits / (float) next); }
    int judgedLane() { return judgedLane; }
    boolean lastHit() { return lastJudgment == Judgment.PERFECT || lastJudgment == Judgment.GOOD; }
    Judgment lastJudgment() { return lastJudgment; }
    double sinceJudgment() { return elapsed - judgedAt; }
    boolean finished() { return next == size(); }
}
