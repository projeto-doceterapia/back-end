package br.com.doceterapia.api.config;

import br.com.doceterapia.api.dto.InsumoResponseDTO;
import br.com.doceterapia.api.dto.ItemPedidoResponseDTO;
import br.com.doceterapia.api.dto.MovimentacaoEstoqueResponseDTO;
import br.com.doceterapia.api.dto.ProdutoResponseDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OcultacaoPorPerfilModuleTest {

    private final JsonMapper mapper = JsonMapper.builder().addModule(new OcultacaoPorPerfilModule()).build();

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void ocultaCustosEMargensDoProdutoParaFuncionaria() {
        // Arrange
        autenticarComo("ROLE_FUNCIONARIA");

        // Act
        JsonNode json = mapper.valueToTree(produto());

        // Assert
        assertThat(json.has("custoEstimado")).isFalse();
        assertThat(json.has("precoSugerido")).isFalse();
        assertThat(json.has("margemLucro")).isFalse();
        assertThat(json.has("precoAbaixoDoSugerido")).isFalse();
        assertThat(json.get("precoAtual").decimalValue()).isEqualByComparingTo("40.00");
        assertThat(json.get("nome").asString()).isEqualTo("Bolo de cenoura");
    }

    @Test
    void ocultaCustosDeItemInsumoEMovimentoParaFuncionaria() {
        // Arrange
        autenticarComo("ROLE_FUNCIONARIA");
        ItemPedidoResponseDTO item = new ItemPedidoResponseDTO();
        item.setValorTotal(new BigDecimal("80.00"));
        item.setCustoEstimadoItem(new BigDecimal("30.00"));
        item.setMargemLucroItem(new BigDecimal("50.00"));
        InsumoResponseDTO insumo = new InsumoResponseDTO();
        insumo.setCustoUnitario(new BigDecimal("12.00"));
        MovimentacaoEstoqueResponseDTO movimento = new MovimentacaoEstoqueResponseDTO();
        movimento.setCustoUnitario(new BigDecimal("12.00"));

        // Act
        JsonNode jsonItem = mapper.valueToTree(item);
        JsonNode jsonInsumo = mapper.valueToTree(insumo);
        JsonNode jsonMovimento = mapper.valueToTree(movimento);

        // Assert
        assertThat(jsonItem.has("custoEstimadoItem")).isFalse();
        assertThat(jsonItem.has("margemLucroItem")).isFalse();
        assertThat(jsonItem.get("valorTotal").decimalValue()).isEqualByComparingTo("80.00");
        assertThat(jsonInsumo.has("custoUnitario")).isFalse();
        assertThat(jsonMovimento.has("custoUnitario")).isFalse();
    }

    @Test
    void mantemCustosParaDona() {
        // Arrange
        autenticarComo("ROLE_DONA");

        // Act
        JsonNode json = mapper.valueToTree(produto());

        // Assert
        assertThat(json.get("custoEstimado").decimalValue()).isEqualByComparingTo("25.50");
        assertThat(json.get("precoSugerido").decimalValue()).isEqualByComparingTo("41.00");
        assertThat(json.get("margemLucro").decimalValue()).isEqualByComparingTo("60.00");
        assertThat(json.has("precoAbaixoDoSugerido")).isTrue();
    }

    @Test
    void mantemCustosSemUsuarioAutenticado() {
        // Act
        JsonNode json = mapper.valueToTree(produto());

        // Assert
        assertThat(json.has("custoEstimado")).isTrue();
    }

    private static void autenticarComo(String autoridade) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "usuario", null, List.of(new SimpleGrantedAuthority(autoridade))));
    }

    private static ProdutoResponseDTO produto() {
        ProdutoResponseDTO produto = new ProdutoResponseDTO();
        produto.setNome("Bolo de cenoura");
        produto.setPrecoAtual(new BigDecimal("40.00"));
        produto.setCustoEstimado(new BigDecimal("25.50"));
        produto.setPrecoSugerido(new BigDecimal("41.00"));
        produto.setMargemLucro(new BigDecimal("60.00"));
        produto.setPrecoAbaixoDoSugerido(true);
        return produto;
    }
}
