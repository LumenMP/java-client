package dev.lumenmp.client.profile;

import com.google.gson.*;

import java.lang.reflect.Type;

final class ProfileAdapter implements JsonSerializer<Profile>, JsonDeserializer<Profile> {

    @Override
    public JsonElement serialize(final Profile profile, final Type type, final JsonSerializationContext context) {
        return context.serialize(profile, profile.getClass());
    }

    @Override
    public Profile deserialize(final JsonElement json, final Type type, final JsonDeserializationContext context) {
        return context.deserialize(json, ProfileImpl.class);
    }
}
