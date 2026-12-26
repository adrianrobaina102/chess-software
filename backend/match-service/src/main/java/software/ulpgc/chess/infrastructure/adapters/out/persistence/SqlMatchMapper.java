package software.ulpgc.chess.infrastructure.adapters.out.persistence;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchClock;
import software.ulpgc.chess.architecture.model.MatchStatus;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;

final class SqlMatchMapper {
    static void bindMatch(PreparedStatement ps, Match match) throws SQLException {
        ps.setString(1, match.idMatch());
        ps.setString(2, match.code());
        ps.setString(3, match.idGame());
        ps.setString(4, match.whitePlayerId());
        ps.setString(5, match.blackPlayerId());
        ps.setString(6, String.valueOf(match.status()));
        bindClock(ps, match.clock());
        ps.setString(10, match.drawOfferedBy());
    }

    private static void bindClock(PreparedStatement ps, MatchClock clock) throws SQLException {
        if (clock == null) {
            ps.setNull(7, Types.INTEGER);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.VARCHAR);
            return;
        }
        ps.setLong(7, clock.whiteRemainingMs());
        ps.setLong(8, clock.blackRemainingMs());
        ps.setString(9, clock.lastTurnStartedAt() != null ? clock.lastTurnStartedAt().toString() : null);
    }

    static Match toMatch(ResultSet rs) throws SQLException {
        return new Match(
                rs.getString("idMatch"), rs.getString("code"), rs.getString("idGame"),
                rs.getString("whitePlayerId"), rs.getString("blackPlayerId"),
                MatchStatus.valueOf(rs.getString("status")),
                readClock(rs), rs.getString("drawOfferedBy")
        );
    }

    private static MatchClock readClock(ResultSet rs) throws SQLException {
        long whiteMs = rs.getLong("whiteRemainingMs");
        if (rs.wasNull()) return null;
        String startedAt = rs.getString("lastTurnStartedAt");
        return new MatchClock(whiteMs, rs.getLong("blackRemainingMs"), startedAt != null ? Instant.parse(startedAt) : null);
    }
}
