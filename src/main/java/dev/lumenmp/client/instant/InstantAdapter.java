package dev.lumenmp.client.instant;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.Instant;

public final class InstantAdapter extends TypeAdapter<Instant> {

    @Override
    public void write(final JsonWriter out, final Instant value) throws IOException {
        out.value(value.toString());
    }

    @Override
    public Instant read(final JsonReader in) throws IOException {
        return Instant.parse(in.nextString());
    }
}
