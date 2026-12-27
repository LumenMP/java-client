package dev.lumenmp.client.language;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

import java.util.List;

interface LanguageAPI {

    @POST("/api/languages")
    Call<Language> createLanguage(final @Body Language language);

    @GET("/api/languages")
    Call<List<Language>> findLanguages();
}
