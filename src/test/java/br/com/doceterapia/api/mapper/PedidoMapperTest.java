package br.com.doceterapia.api.mapper;

import br.com.doceterapia.api.dto.PedidoResponseDTO;
import br.com.doceterapia.api.entity.Cliente;
import br.com.doceterapia.api.entity.Pedido;
import br.com.doceterapia.api.repository.ClienteRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class PedidoMapperTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private PedidoMapper mapper;

    @Test
    @DisplayName("Deve mapear o telefone do cliente na resposta do pedido")
    void deveMapearTelefoneCliente() {
        Pedido pedido = pedidoComTelefone("+55 11 90000-0001");

        PedidoResponseDTO response = mapper.toPedidoResponse(pedido);

        assertThat(response.getTelefoneCliente()).isEqualTo("+55 11 90000-0001");
        assertThat(response.getNomeCliente()).isEqualTo("Cliente Teste");
        assertThat(response.getClienteId()).isEqualTo(1);
    }

    @Test
    @DisplayName("Deve retornar telefone nulo quando o cliente não tem telefone")
    void deveRetornarTelefoneNuloQuandoClienteSemTelefone() {
        Pedido pedido = pedidoComTelefone(null);

        PedidoResponseDTO response = mapper.toPedidoResponse(pedido);

        assertThat(response.getTelefoneCliente()).isNull();
    }

    private Pedido pedidoComTelefone(String telefone) {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(1);
        cliente.setNome("Cliente Teste");
        cliente.setTelefone(telefone);
        Pedido pedido = new Pedido();
        pedido.setIdPedido(10);
        pedido.setCliente(cliente);
        return pedido;
    }
}
