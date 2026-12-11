package topit.arcade.rhythm;

final class RhythmRound {
    private static final int COUNT_IN = 4;
    private static final int NOTES = 32;
    private static final int START_BPM = 100, END_BPM = 128;
    static final double WINDOW = 0.125;
    private static final int[] LANES = {0, 1, 2, 3, 2, 1, 0, 3, 1, 1, 2, 2, 0, 3, 2, 0};

    private final double[] beats = new double[COUNT_IN + NOTES];
    private int beat;
    private double elapsed;
    private int next;
    private int score, streak;
    private int judgedLane = -1;
    private boolean lastHit;
    private double judgedAt = Double.NEGATIVE_INFINITY;

    RhythmRound() {
        for (int i = 1; i < beats.length; i++) {
            double progress = Math.max(0, i - COUNT_IN - 1) / (double) (NOTES - 2);
            double bpm = START_BPM + progress * (END_BPM - START_BPM);
            beats[i] = beats[i - 1] + 60 / bpm;
        }
    }

    int beat() { return beat; }

    void advance(double seconds) {
        elapsed += seconds;
        while (beat + 1 < beats.length && elapsed >= beats[beat + 1]) beat++;
        while (!finished() && elapsed > noteTime(next) + WINDOW + 1e-9) judge(false);
    }

    void press(int lane) {
        if (finished() || elapsed < noteTime(next) - WINDOW - 1e-9) return;
        judge(lane == laneAt(next));
    }

    private void judge(boolean hit) {
        judgedLane = laneAt(next++);
        judgedAt = elapsed;
        lastHit = hit;
        if (hit) {
            streak++;
            score += 100 + 25 * Math.min(4, (streak - 1) / 5);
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
    int judgedLane() { return judgedLane; }
    boolean lastHit() { return lastHit; }
    double sinceJudgment() { return elapsed - judgedAt; }
    boolean finished() { return next == size(); }
}
