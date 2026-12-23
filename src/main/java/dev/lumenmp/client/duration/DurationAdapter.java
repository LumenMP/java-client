package dev.lumenmp.client.duration;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.Duration;

public final class DurationAdapter extends TypeAdapter<Duration> {

    @Override
    public void write(final JsonWriter out, final Duration value) throws IOException {
        out.value(value.toString());
    }

    @Override
    public Duration read(final JsonReader in) throws IOException {
        return Duration.parse(in.nextString());
    }
}
