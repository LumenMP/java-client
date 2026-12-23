package dev.lumenmp.client;

import okhttp3.ResponseBody;
import retrofit2.Converter;
import retrofit2.Retrofit;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;

final class EmptyBodyConverterFactory extends Converter.Factory {

    @Override
    public Converter<ResponseBody, ?> responseBodyConverter(
            final Type type, final Annotation[] annotations, final Retrofit retrofit) {
        final Converter<ResponseBody, ?> next = retrofit.nextResponseBodyConverter(this, type, annotations);
        return body -> body.source().exhausted() ? null : next.convert(body);
    }
}
