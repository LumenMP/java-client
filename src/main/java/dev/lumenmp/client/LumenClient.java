package dev.lumenmp.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.lumenmp.client.duration.DurationAdapter;
import dev.lumenmp.client.event.EventSubscriber;
import dev.lumenmp.client.event.ServiceUpdater;
import dev.lumenmp.client.instant.InstantAdapter;
import dev.lumenmp.client.language.LanguageService;
import dev.lumenmp.client.language.LanguageServiceImpl;
import dev.lumenmp.client.link.DiscordLinkService;
import dev.lumenmp.client.link.DiscordLinkServiceImpl;
import dev.lumenmp.client.locale.LocaleAdapter;
import dev.lumenmp.client.profile.ProfileService;
import dev.lumenmp.client.profile.ProfileServiceImpl;
import dev.lumenmp.client.rank.RankService;
import dev.lumenmp.client.rank.RankServiceImpl;
import dev.lumenmp.client.rank.type.RankTypeService;
import dev.lumenmp.client.rank.type.RankTypeServiceImpl;
import dev.lumenmp.client.server.ServerService;
import dev.lumenmp.client.server.ServerServiceImpl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

public final class LumenClient implements AutoCloseable {

    private static final Duration DEFAULT_PROFILE_CACHE_DURATION = Duration.ofMinutes(1);
    private static final Duration DEFAULT_RANK_TYPE_CACHE_DURATION = Duration.ofMinutes(1);

    private static final Duration RANK_CACHE_DURATION = Duration.ofMinutes(1);
    private static final Duration SERVER_PLAYERS_CACHE_DURATION = Duration.ofSeconds(5);

    private final ProfileService profileService;
    private final DiscordLinkService discordLinkService;
    private final LanguageService languageService;
    private final RankService rankService;
    private final RankTypeService rankTypeService;
    private final ServerService serverService;
    private final EventSubscriber eventSubscriber;

    public LumenClient(final String url, final String apiKey) {
        this(url, apiKey, null);
    }

    public LumenClient(final String url, final String apiKey, final String redisUrl) {
        this(url, apiKey, redisUrl, DEFAULT_PROFILE_CACHE_DURATION, DEFAULT_RANK_TYPE_CACHE_DURATION);
    }

    public LumenClient(
            final String url,
            final String apiKey,
            final Duration profileCacheDuration,
            final Duration rankTypeCacheDuration) {
        this(url, apiKey, null, profileCacheDuration, rankTypeCacheDuration);
    }

    public LumenClient(
            final String url,
            final String apiKey,
            final String redisUrl,
            final Duration profileCacheDuration,
            final Duration rankTypeCacheDuration) {
        if (!profileCacheDuration.isPositive()) {
            throw new IllegalArgumentException("Profile cache duration must be positive");
        }

        if (!rankTypeCacheDuration.isPositive()) {
            throw new IllegalArgumentException("Rank type cache duration must be positive");
        }

        final OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    final Request request = chain.request()
                            .newBuilder()
                            .addHeader("Authorization", "Bearer %s".formatted(apiKey))
                            .build();
                    return chain.proceed(request);
                })
                .build();

        final Gson gson = new GsonBuilder()
                .registerTypeAdapter(Instant.class, new InstantAdapter().nullSafe())
                .registerTypeAdapter(Duration.class, new DurationAdapter().nullSafe())
                .registerTypeAdapter(Locale.class, new LocaleAdapter().nullSafe())
                .create();

        final Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(url)
                .client(client)
                .addConverterFactory(new EmptyBodyConverterFactory())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        final var profiles = new ProfileServiceImpl(retrofit, profileCacheDuration);
        final var ranks = new RankServiceImpl(retrofit, RANK_CACHE_DURATION);
        final var rankTypes = new RankTypeServiceImpl(retrofit, rankTypeCacheDuration);
        final var servers = new ServerServiceImpl(retrofit, SERVER_PLAYERS_CACHE_DURATION);
        this.profileService = profiles;
        this.discordLinkService = new DiscordLinkServiceImpl(retrofit, profiles);
        this.languageService = new LanguageServiceImpl(retrofit);
        this.rankService = ranks;
        this.rankTypeService = rankTypes;
        this.serverService = servers;

        if (redisUrl == null || redisUrl.isBlank()) {
            this.eventSubscriber = null;
            return;
        }

        this.eventSubscriber =
                new EventSubscriber(URI.create(redisUrl), new ServiceUpdater(profiles, ranks, rankTypes, servers));
        this.eventSubscriber.start();
    }

    public ProfileService profileService() {
        return this.profileService;
    }

    public DiscordLinkService discordLinkService() {
        return this.discordLinkService;
    }

    public LanguageService languageService() {
        return this.languageService;
    }

    public RankService rankService() {
        return this.rankService;
    }

    public RankTypeService rankTypeService() {
        return this.rankTypeService;
    }

    public ServerService serverService() {
        return this.serverService;
    }

    @Override
    public void close() {
        if (this.eventSubscriber != null) {
            this.eventSubscriber.close();
        }
    }
}
