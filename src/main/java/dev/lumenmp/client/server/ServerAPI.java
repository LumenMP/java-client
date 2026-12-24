package dev.lumenmp.client.server;

import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

interface ServerAPI {

    @PUT("/api/servers/{name}")
    Call<GameServer> heartbeat(final @Path("name") String name, final @Body GameServerHeartbeatRequest request);

    @DELETE("/api/servers/{name}")
    Call<Void> remove(final @Path("name") String name);

    @GET("/api/servers")
    Call<List<GameServer>> findAll();

    @GET("/api/servers/players")
    Call<List<UUID>> findPlayersByType(final @Query("type") Set<String> types);

    @GET("/api/servers/players/{id}")
    Call<GameServer> findServerByPlayer(final @Path("id") UUID player);

    @GET("/api/servers/{name}/players")
    Call<List<UUID>> findPlayers(final @Path("name") String name);
}
