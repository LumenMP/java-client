package dev.lumenmp.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.lumenmp.client.duration.DurationAdapter;
import dev.lumenmp.client.instant.InstantAdapter;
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

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

public final class LumenClient {

    private static final Duration DEFAULT_PROFILE_CACHE_DURATION = Duration.ofMinutes(1);
    private static final Duration DEFAULT_RANK_TYPE_CACHE_DURATION = Duration.ofMinutes(30);

    private final ProfileService profileService;
    private final RankService rankService;
    private final RankTypeService rankTypeService;
    private final ServerService serverService;

    public LumenClient(final String url, final String apiKey) {
        this(url, apiKey, DEFAULT_PROFILE_CACHE_DURATION, DEFAULT_RANK_TYPE_CACHE_DURATION);
    }

    public LumenClient(
            final String url,
            final String apiKey,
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

        this.profileService = new ProfileServiceImpl(retrofit, profileCacheDuration);
        this.rankService = new RankServiceImpl(retrofit);
        this.rankTypeService = new RankTypeServiceImpl(retrofit, rankTypeCacheDuration);
        this.serverService = new ServerServiceImpl(retrofit);
    }

    public ProfileService profileService() {
        return this.profileService;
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
}
