package dev.lumenmp.client.server;

import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

interface ServerAPI {

    @PUT("/api/servers/{name}")
    Call<GameServer> heartbeat(final @Path("name") String name, final @Body GameServerHeartbeatRequest request);

    @DELETE("/api/servers/{name}")
    Call<Void> remove(final @Path("name") String name);

    @GET("/api/servers")
    Call<List<GameServer>> findAll();
}
