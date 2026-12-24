package dev.lumenmp.client.rank.type;

import dev.lumenmp.client.cache.InvalidatingCache;
import dev.lumenmp.client.call.Calls;
import retrofit2.Retrofit;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

public final class RankTypeServiceImpl implements RankTypeService {

    private final RankTypeAPI api;
    private final InvalidatingCache<String, RankType> cache;

    public RankTypeServiceImpl(final Retrofit retrofit, final Duration cacheDuration) {
        this.api = retrofit.create(RankTypeAPI.class);
        this.cache = new InvalidatingCache<>(cacheDuration);
    }

    @Override
    public RankType createRankType(final RankType rankType) {
        try {
            return Calls.executeRequired(this.api.createRankType(rankType));
        } finally {
            this.cache.invalidate(rankType.id());
        }
    }

    @Override
    public RankType saveRankType(final RankType rankType) {
        try {
            return Calls.executeRequired(this.api.saveRankType(rankType));
        } finally {
            this.cache.invalidate(rankType.id());
        }
    }

    @Override
    public void deleteRankType(final String id) {
        try {
            Calls.execute(this.api.deleteRankType(id));
        } finally {
            this.cache.invalidate(id);
        }
    }

    @Override
    public List<RankType> findRankTypes() {
        final long version = this.cache.version();
        final List<RankType> rankTypes = Calls.executeRequired(this.api.findRankTypes());
        rankTypes.forEach(rankType -> this.cache.insert(rankType, version));
        return rankTypes;
    }

    @Override
    public Optional<RankType> findRankTypeById(final String id) {
        final RankType cached = this.cache.find(id);
        if (cached != null) {
            return Optional.of(cached);
        }

        final long version = this.cache.version();
        final Optional<RankType> found = Optional.ofNullable(Calls.execute(this.api.findRankTypeById(id)));
        found.ifPresent(rankType -> this.cache.insert(rankType, version));
        return found;
    }

    public void invalidate(final String id) {
        this.cache.invalidate(id);
    }

    public void invalidateAll() {
        this.cache.clear();
    }
}
