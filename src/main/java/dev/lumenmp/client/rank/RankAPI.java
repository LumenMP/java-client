package dev.lumenmp.client.rank;

import dev.lumenmp.client.rank.type.RankType;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;
import java.util.UUID;

interface RankAPI {

    @POST("/api/ranks")
    Call<Rank> grantRank(final @Body RankGrantRequest request);

    @DELETE("/api/ranks/{id}")
    Call<Void> revokeRank(final @Path("id") UUID id);

    @GET("/api/ranks/{id}")
    Call<Rank> findRankById(final @Path("id") UUID id);

    @GET("/api/ranks/owner/{owner}")
    Call<List<Rank>> findRanksByOwner(final @Path("owner") UUID owner);

    @GET("/api/ranks/owner/{owner}/active")
    Call<List<Rank>> findActiveRanksByOwner(final @Path("owner") UUID owner);

    @GET("/api/ranks/owner/{owner}/primary")
    Call<RankType> findPrimaryRankTypeByOwner(final @Path("owner") UUID owner);
}
