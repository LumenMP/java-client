package dev.lumenmp.client.profile;

import retrofit2.Call;
import retrofit2.http.*;

import java.util.UUID;

interface ProfileAPI {

    @POST("/api/profiles")
    Call<Profile> createProfile(final @Body ProfileCreationRequest request);

    @PUT("/api/profiles")
    Call<Profile> saveProfile(final @Body Profile profile);

    @PUT("/api/profiles/{id}/locale")
    Call<Profile> updateLocale(final @Path("id") UUID id, final @Body LocaleUpdateRequest request);

    @POST("/api/profiles/{id}/logins")
    Call<Profile> recordLogin(final @Path("id") UUID id);

    @GET("/api/profiles/{id}")
    Call<Profile> findProfileById(final @Path("id") UUID id);

    @GET("/api/profiles/name/{name}")
    Call<Profile> findProfileByName(final @Path("name") String name);

    @GET("/api/profiles/discord/{discordId}")
    Call<Profile> findProfileByDiscordId(final @Path("discordId") String discordId);
}
