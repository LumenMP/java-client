package dev.lumenmp.client.call;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import dev.lumenmp.client.exception.LumenAPIException;
import dev.lumenmp.client.exception.LumenException;
import okhttp3.Request;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;

public final class Calls {

    private static final Gson GSON = new Gson();

    private Calls() {}

    public static <T> T executeRequired(final Call<T> call) {
        final T body = execute(call);
        if (body == null) {
            throw new LumenException("%s returned an empty response".formatted(describe(call)));
        }
        return body;
    }

    public static <T> T execute(final Call<T> call) {
        try {
            final Response<T> response = call.execute();
            if (!response.isSuccessful()) {
                throw apiException(call, response);
            }
            return response.body();
        } catch (final IOException e) {
            throw new LumenException("%s failed: %s".formatted(describe(call), e.getMessage()), e);
        } catch (final JsonParseException e) {
            throw new LumenException("%s returned an unreadable response".formatted(describe(call)), e);
        }
    }

    private static LumenAPIException apiException(final Call<?> call, final Response<?> response) throws IOException {
        final APIError error = readError(response);
        String detail = error == null ? null : error.message();
        if (detail == null) {
            detail = response.headers().get("WWW-Authenticate");
        }
        final String message = "%s failed with HTTP %d".formatted(describe(call), response.code());
        return new LumenAPIException(
                detail == null ? message : message + ": " + detail,
                response.code(),
                error == null ? null : error.code());
    }

    private static APIError readError(final Response<?> response) throws IOException {
        try (final ResponseBody body = response.errorBody()) {
            return body == null ? null : GSON.fromJson(body.string(), APIError.class);
        } catch (final JsonParseException _) {
            return null;
        }
    }

    private static String describe(final Call<?> call) {
        final Request request = call.request();
        return request.method() + " " + request.url().encodedPath();
    }

    private record APIError(String code, String message) {}
}
