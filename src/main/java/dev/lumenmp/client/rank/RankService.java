package dev.lumenmp.client.rank;

import dev.lumenmp.client.rank.type.RankType;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RankService {

    Rank grantRank(final UUID source, final UUID owner, final String rankType, final Duration duration);

    void revokeRank(final UUID id);

    Optional<Rank> findRankById(final UUID id);

    List<Rank> findRanksByOwner(final UUID owner);

    List<Rank> findActiveRanksByOwner(final UUID owner);

    RankType findPrimaryRankTypeByOwner(final UUID owner);
}
