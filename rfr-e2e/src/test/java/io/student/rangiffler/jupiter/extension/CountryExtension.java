package io.student.rangiffler.jupiter.extension;

import io.student.rangiffler.data.fixture.CountryFixture;
import io.student.rangiffler.jupiter.annotation.TemporaryCountry;

import java.lang.reflect.Parameter;
import java.util.UUID;

import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

public final class CountryExtension implements BeforeEachCallback, ParameterResolver {
    public static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(CountryExtension.class);

    @Override
    public void beforeEach(ExtensionContext context) {
        Parameter[] parameters = context.getRequiredTestMethod().getParameters();
        for (int index = 0; index < parameters.length; index++) {
            if (parameters[index].getAnnotation(TemporaryCountry.class) == null) {
                continue;
            }
            if (parameters[index].getType() != String.class) {
                throw new ParameterResolutionException(
                        "@TemporaryCountry requires String, got " + parameters[index].getType().getName()
                                + " at parameter " + index + " of " + context.getRequiredTestMethod());
            }
            String id = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
            CountryFixture fixture = new CountryFixture("t" + id, "Temp-" + id);
            context.getStore(NAMESPACE).put(key(index), fixture);
            fixture.create();
        }
    }

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType() == String.class
                && parameter.isAnnotated(TemporaryCountry.class)
                && context.getTestMethod().filter(parameter.getDeclaringExecutable()::equals).isPresent();
    }

    @Override
    public String resolveParameter(ParameterContext parameter, ExtensionContext context) {
        CountryFixture fixture = context.getStore(NAMESPACE).get(key(parameter.getIndex()), CountryFixture.class);
        if (fixture == null) {
            throw new ParameterResolutionException(
                    "No country was created for parameter " + parameter.getIndex()
                            + " of " + context.getRequiredTestMethod());
        }
        return fixture.name();
    }

    private static String key(int index) {
        return "country-" + index;
    }
}
