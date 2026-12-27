package dev.lumenmp.client.language;

import java.util.List;

public interface LanguageService {

    Language createLanguage(final Language language);

    List<Language> findLanguages();
}
