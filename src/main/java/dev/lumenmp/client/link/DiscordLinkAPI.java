package dev.lumenmp.client.link;

import dev.lumenmp.client.profile.Profile;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.POST;
import retrofit2.http.Path;

import java.util.UUID;

interface DiscordLinkAPI {

    @POST("/api/profiles/{id}/discord-link-codes")
    Call<DiscordLinkCode> createLinkCode(final @Path("id") UUID profileId);

    @POST("/api/profiles/discord/link")
    Call<Profile> link(final @Body DiscordLinkRequest request);

    @DELETE("/api/profiles/{id}/discord")
    Call<Profile> unlink(final @Path("id") UUID profileId);
}
