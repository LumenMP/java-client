package dev.lumenmp.client.rank.type;

import dev.lumenmp.client.call.Calls;
import dev.lumenmp.common.cache.Cache;
import retrofit2.Retrofit;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

public final class RankTypeServiceImpl implements RankTypeService {

    private final RankTypeAPI api;
    private final Cache<String, RankType> cache;

    public RankTypeServiceImpl(final Retrofit retrofit, final Duration cacheDuration) {
        this.api = retrofit.create(RankTypeAPI.class);
        this.cache = new Cache<>(cacheDuration);
    }

    @Override
    public RankType createRankType(final RankType rankType) {
        return this.cached(Calls.executeRequired(this.api.createRankType(rankType)));
    }

    @Override
    public RankType saveRankType(final RankType rankType) {
        this.cache.remove(rankType.id());
        return this.cached(Calls.executeRequired(this.api.saveRankType(rankType)));
    }

    @Override
    public void deleteRankType(final String id) {
        try {
            Calls.execute(this.api.deleteRankType(id));
        } finally {
            this.cache.remove(id);
        }
    }

    @Override
    public List<RankType> findRankTypes() {
        final List<RankType> rankTypes = Calls.executeRequired(this.api.findRankTypes());
        rankTypes.forEach(this::cached);
        return rankTypes;
    }

    @Override
    public Optional<RankType> findRankTypeById(final String id) {
        final RankType cached = this.cache.find(id);
        if (cached != null) {
            return Optional.of(cached);
        }
        return Optional.ofNullable(Calls.execute(this.api.findRankTypeById(id))).map(this::cached);
    }

    private RankType cached(final RankType rankType) {
        this.cache.purge();
        this.cache.insert(rankType);
        return rankType;
    }
}
