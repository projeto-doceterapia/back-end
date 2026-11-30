package br.com.doceterapia.api.config;

import br.com.doceterapia.api.enums.Perfil;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.BeanPropertyWriter;
import tools.jackson.databind.ser.ValueSerializerModifier;

import java.util.List;

/**
 * Leaves {@link SomenteDona} fields out of every response sent to a FUNCIONARIA, so the rule holds
 * on all routes that return those DTOs instead of being repeated in each controller. Requests with
 * no FUNCIONARIA authority (the owner, the orchestrator token, internal serialization) are untouched.
 */
@Component
public class OcultacaoPorPerfilModule extends SimpleModule {

    private static final String AUTORIDADE_FUNCIONARIA = "ROLE_" + Perfil.FUNCIONARIA.name();

    public OcultacaoPorPerfilModule() {
        super("ocultacao-por-perfil");
        setSerializerModifier(new ValueSerializerModifier() {
            @Override
            public List<BeanPropertyWriter> changeProperties(SerializationConfig config,
                                                             BeanDescription.Supplier beanDesc,
                                                             List<BeanPropertyWriter> propriedades) {
                return propriedades.stream()
                        .map(propriedade -> propriedade.getAnnotation(SomenteDona.class) == null
                                ? propriedade
                                : new CampoSomenteDona(propriedade))
                        .toList();
            }
        });
    }

    static boolean ehFuncionaria() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        return autenticacao != null && autenticacao.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(AUTORIDADE_FUNCIONARIA::equals);
    }

    private static final class CampoSomenteDona extends BeanPropertyWriter {

        private CampoSomenteDona(BeanPropertyWriter original) {
            super(original);
        }

        @Override
        public void serializeAsProperty(Object bean, JsonGenerator gen, SerializationContext ctxt) throws Exception {
            if (!ehFuncionaria()) {
                super.serializeAsProperty(bean, gen, ctxt);
            }
        }
    }
}
