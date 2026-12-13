package com.aof.buddies.mind;

import java.util.*;

/**
 * Picks what to do: the most urgent tier with any candidate wins, then the best utility inside it. The running
 * behaviour gets a commitment bonus and a minimum run time so the creature doesn't flicker between choices. When a
 * more urgent tier interrupts a task or need, that behaviour is remembered (two deep) and gets a bonus to resume
 * once the interruption is over: a sorting Leafy hides from a zombie, then goes back to the chest.
 */
public final class Arbiter {
    public static final double COMMIT = 0.15, RESUME = 0.25;
    public record Candidate(String id, Tier tier, double score) {}
    public record Trace(long time, List<Candidate> candidates, String chosen, String reason) {
        public String describe() {
            StringBuilder b = new StringBuilder(chosen + " (" + reason + ")");
            for (Candidate c : candidates) b.append(String.format(java.util.Locale.ROOT, " | %s %s %.2f", c.tier, c.id, c.score));
            return b.toString();
        }
    }

    private final List<Behavior> behaviors;
    private Behavior current;
    private long started;
    private final Deque<Behavior> resume = new ArrayDeque<>();
    private Trace trace = new Trace(0, List.of(), "none", "not started");

    public Arbiter(List<Behavior> behaviors) { this.behaviors = List.copyOf(behaviors); }

    public Behavior current() { return current; }
    public Trace trace() { return trace; }
    public List<Behavior> behaviors() { return behaviors; }
    public List<String> resumeStack() { List<String> l = new ArrayList<>(); for (Behavior b : resume) l.add(b.id()); return l; }

    public Behavior decide(Mind m, long now) {
        List<Candidate> cands = new ArrayList<>();
        Map<Behavior, Double> score = new IdentityHashMap<>();
        for (Behavior b : behaviors) {
            double s = b.score(m);
            if (!(s > 0)) continue;
            if (b.tier() == Tier.IDLE) s += m.habitBonus(b.id());   // habits: its favourite pastime pulls a little harder
            if (b == current) s += COMMIT;
            if (resume.contains(b)) s += RESUME;
            score.put(b, s);
            cands.add(new Candidate(b.id(), b.tier(), s));
        }
        resume.removeIf(b -> !score.containsKey(b));
        cands.sort(Comparator.comparing(Candidate::tier).thenComparing(c -> -c.score()));

        if (score.isEmpty()) {
            String r = current == null ? "nothing to do" : current.id() + " no longer wanted";
            current = null;
            trace = new Trace(now, cands, "none", r);
            return null;
        }
        Tier top = cands.get(0).tier();
        Behavior winner = null; double best = -1;
        for (var e : score.entrySet())
            if (e.getKey().tier() == top && e.getValue() > best) { best = e.getValue(); winner = e.getKey(); }

        String reason;
        if (winner == current) reason = "still best";
        else if (current != null && score.containsKey(current) && current.tier() == top && now - started < current.minTicks()) {
            trace = new Trace(now, cands, current.id(), "committed to it for " + (current.minTicks() - (now - started)) + " more ticks");
            return current;
        } else {
            if (current != null && score.containsKey(current) && top.ordinal() < current.tier().ordinal()
                    && (current.tier() == Tier.TASK || current.tier() == Tier.NEED)) {
                resume.remove(current);
                resume.push(current);
                while (resume.size() > 2) resume.removeLast();
                reason = "interrupted " + current.id();
            } else if (resume.contains(winner)) reason = "resumed";
            else reason = current == null ? "started" : "replaced " + current.id();
            resume.remove(winner);
            current = winner;
            started = now;
        }
        trace = new Trace(now, cands, current.id(), reason);
        return current;
    }
}
