package dev.lumenmp.client.locale;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.Locale;

public final class LocaleAdapter extends TypeAdapter<Locale> {

    @Override
    public void write(final JsonWriter out, final Locale value) throws IOException {
        out.value(value.toLanguageTag());
    }

    @Override
    public Locale read(final JsonReader in) throws IOException {
        return Locale.forLanguageTag(in.nextString());
    }
}
