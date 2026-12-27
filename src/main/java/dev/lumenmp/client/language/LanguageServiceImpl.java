package dev.lumenmp.client.language;

import dev.lumenmp.client.call.Calls;
import retrofit2.Retrofit;

import java.util.List;

public final class LanguageServiceImpl implements LanguageService {

    private final LanguageAPI api;

    public LanguageServiceImpl(final Retrofit retrofit) {
        this.api = retrofit.create(LanguageAPI.class);
    }

    @Override
    public Language createLanguage(final Language language) {
        return Calls.executeRequired(this.api.createLanguage(language));
    }

    @Override
    public List<Language> findLanguages() {
        return Calls.executeRequired(this.api.findLanguages());
    }
}
