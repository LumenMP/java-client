package dev.lumenmp.client.rank.type;

import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

interface RankTypeAPI {

    @POST("/api/rank-types")
    Call<RankType> createRankType(final @Body RankType rankType);

    @PUT("/api/rank-types")
    Call<RankType> saveRankType(final @Body RankType rankType);

    @DELETE("/api/rank-types/{id}")
    Call<Void> deleteRankType(final @Path("id") String id);

    @GET("/api/rank-types")
    Call<List<RankType>> findRankTypes();

    @GET("/api/rank-types/{id}")
    Call<RankType> findRankTypeById(final @Path("id") String id);
}
