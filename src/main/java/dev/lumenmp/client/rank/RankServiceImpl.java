package dev.lumenmp.client.rank;

import dev.lumenmp.client.cache.InvalidatingCache;
import dev.lumenmp.client.call.Calls;
import dev.lumenmp.client.rank.type.RankType;
import dev.lumenmp.common.identifier.Identifiable;
import retrofit2.Retrofit;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class RankServiceImpl implements RankService {

    private static final Duration UNSYNCED_CACHE_DURATION = Duration.ofSeconds(5);

    private final RankAPI api;
    private final InvalidatingCache<UUID, OwnerRanks> cache;

    private volatile boolean synced;

    public RankServiceImpl(final Retrofit retrofit, final Duration cacheDuration) {
        this.api = retrofit.create(RankAPI.class);
        this.cache = new InvalidatingCache<>(cacheDuration);
    }

    @Override
    public Rank grantRank(final UUID source, final UUID owner, final String rankType, final Duration duration) {
        try {
            return Calls.executeRequired(this.api.grantRank(new RankGrantRequest(source, owner, rankType, duration)));
        } finally {
            this.cache.invalidate(owner);
        }
    }

    @Override
    public void revokeRank(final UUID id) {
        try {
            Calls.execute(this.api.revokeRank(id));
        } finally {
            this.cache.clear();
        }
    }

    @Override
    public Optional<Rank> findRankById(final UUID id) {
        return Optional.ofNullable(Calls.execute(this.api.findRankById(id)));
    }

    @Override
    public List<Rank> findRanksByOwner(final UUID owner) {
        return Calls.executeRequired(this.api.findRanksByOwner(owner));
    }

    @Override
    public List<Rank> findActiveRanksByOwner(final UUID owner) {
        final OwnerRanks cached = this.cache.find(owner);
        if (cached != null && (this.synced || cached.age().compareTo(UNSYNCED_CACHE_DURATION) < 0)) {
            return cached.active(Instant.now());
        }

        final long version = this.cache.version();
        final List<Rank> ranks = Calls.executeRequired(this.api.findActiveRanksByOwner(owner));
        this.cache.insert(new OwnerRanks(owner, List.copyOf(ranks), System.nanoTime()), version);
        return ranks;
    }

    @Override
    public RankType findPrimaryRankTypeByOwner(final UUID owner) {
        return Calls.executeRequired(this.api.findPrimaryRankTypeByOwner(owner));
    }

    public void synced(final boolean synced) {
        this.synced = false;
        this.cache.clear();
        this.synced = synced;
    }

    public void invalidate(final UUID owner) {
        this.cache.invalidate(owner);
    }

    public void invalidateAll() {
        this.cache.clear();
    }

    private record OwnerRanks(UUID id, List<Rank> ranks, long fetchedAt) implements Identifiable<UUID> {

        Duration age() {
            return Duration.ofNanos(System.nanoTime() - this.fetchedAt);
        }

        List<Rank> active(final Instant now) {
            return this.ranks.stream().filter(rank -> !rank.expired(now)).toList();
        }
    }
}
