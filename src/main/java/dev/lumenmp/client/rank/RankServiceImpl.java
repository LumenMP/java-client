package dev.lumenmp.client.rank;

import dev.lumenmp.client.call.Calls;
import dev.lumenmp.client.rank.type.RankType;
import retrofit2.Retrofit;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class RankServiceImpl implements RankService {

    private final RankAPI api;

    public RankServiceImpl(final Retrofit retrofit) {
        this.api = retrofit.create(RankAPI.class);
    }

    @Override
    public Rank grantRank(final UUID source, final UUID owner, final String rankType, final Duration duration) {
        return Calls.executeRequired(this.api.grantRank(new RankGrantRequest(source, owner, rankType, duration)));
    }

    @Override
    public void revokeRank(final UUID id) {
        Calls.execute(this.api.revokeRank(id));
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
        return Calls.executeRequired(this.api.findActiveRanksByOwner(owner));
    }

    @Override
    public RankType findPrimaryRankTypeByOwner(final UUID owner) {
        return Calls.executeRequired(this.api.findPrimaryRankTypeByOwner(owner));
    }
}
