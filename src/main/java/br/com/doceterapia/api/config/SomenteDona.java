package br.com.doceterapia.api.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a response field with costs, margins or pricing that the FUNCIONARIA profile must not
 * receive. The field is left out of the JSON for that profile by {@link OcultacaoPorPerfilModule}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface SomenteDona {
}
