package software.ulpgc.chess.architecture.model;


import java.time.Duration;
import java.time.Instant;

public record MatchClock(long whiteRemainingMs, long blackRemainingMs, Instant lastTurnStartedAt) {
    public MatchClock tick(PlayerColor activeSide, Instant now)
    {
        if (lastTurnStartedAt == null) return new MatchClock(whiteRemainingMs, blackRemainingMs, now);
       return (PlayerColor.BLACK == activeSide) ?
               new MatchClock(whiteRemainingMs, remaining(now, blackRemainingMs), now) :
               new MatchClock(remaining(now, whiteRemainingMs), blackRemainingMs, now);
    }
    private long remaining(Instant now, long remaining) {
        return Math.max(0, remaining - Duration.between(lastTurnStartedAt, now).toMillis());
    }
    public boolean isFlagFallen(PlayerColor side)
    {
        return (side == PlayerColor.WHITE ? whiteRemainingMs : blackRemainingMs ) <= 0;
    }
    public static MatchClock initial(TimeControl control) {
        long ms = control.seconds() * 1000L;
        return new MatchClock(ms, ms, null);
    }
}
