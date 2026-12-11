package ws;

import org.junit.jupiter.api.*;
import pt.ecommerce.model.Categoria;
import pt.ecommerce.model.Produto;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.ClientRequestFilter;
import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProdutoRestIT {

    private static final String BASE_URL = "https://localhost:8443/ecommerce/api/produtos";
    private static Client client;
    private static Long produtoCriadoId;

    @BeforeAll
    static void setup() throws Exception {
        // 1. Configura SSLContext para aceitar o certificado autoassinado do WildFly em desenvolvimento
        SSLContext sc = SSLContext.getInstance("TLS");
        sc.init(null, new TrustManager[]{new X509TrustManager() {
            @Override
            public X509Certificate[] getAcceptedIssuers() { return null; }
            @Override
            public void checkClientTrusted(X509Certificate[] certs, String authType) {}
            @Override
            public void checkServerTrusted(X509Certificate[] certs, String authType) {}
        }}, new SecureRandom());

        // 2. Prepara cabeçalho HTTP Basic Auth (admin@loja.pt / 123456)
        String credenciais = Base64.getEncoder()
                .encodeToString("admin@loja.pt:123456".getBytes(StandardCharsets.UTF_8));

        client = ClientBuilder.newBuilder()
                .sslContext(sc)
                .hostnameVerifier((hostname, session) -> true)
                .build();

        client.register((ClientRequestFilter) requestContext ->
                requestContext.getHeaders().add("Authorization", "Basic " + credenciais));
    }

    @AfterAll
    static void tearDown() {
        if (client != null) {
            client.close();
        }
    }

    @Test
    @Order(1)
    void testCriarProduto() {
        Categoria cat = new Categoria();
        cat.setId(1L); // Categoria "Informática" do script SQL inicial

        Produto novo = new Produto();
        novo.setSku("TEST-REST-999");
        novo.setNome("Teclado Mecânico RGB");
        novo.setDescricao("Switches Cherry MX Red");
        novo.setPreco(new BigDecimal("129.90"));
        novo.setCategoria(cat);

        Response response = client.target(BASE_URL)
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(novo, MediaType.APPLICATION_JSON));

        assertEquals(201, response.getStatus(), "Deve retornar HTTP 201 Created");
        Produto criado = response.readEntity(Produto.class);
        assertNotNull(criado.getId(), "O ID gerado não deve ser nulo");
        produtoCriadoId = criado.getId();
    }

    @Test
    @Order(2)
    void testBuscarProdutoPorId() {
        assertNotNull(produtoCriadoId, "O teste de criação deve ter corrido antes");

        Response response = client.target(BASE_URL)
                .path(String.valueOf(produtoCriadoId))
                .request(MediaType.APPLICATION_JSON)
                .get();

        assertEquals(200, response.getStatus(), "Deve retornar HTTP 200 OK");
        Produto encontrado = response.readEntity(Produto.class);
        assertEquals("TEST-REST-999", encontrado.getSku());
    }

    @Test
    @Order(3)
    void testAtualizarProduto() {
        assertNotNull(produtoCriadoId, "O teste de criação deve ter corrido antes");

        Produto atualizacao = new Produto();
        atualizacao.setSku("TEST-REST-999");
        atualizacao.setNome("Teclado Mecânico RGB Pro (Atualizado)");
        atualizacao.setDescricao("Switches Cherry MX Red Silenciosos");
        atualizacao.setPreco(new BigDecimal("149.90"));

        Response response = client.target(BASE_URL)
                .path(String.valueOf(produtoCriadoId))
                .request(MediaType.APPLICATION_JSON)
                .put(Entity.entity(atualizacao, MediaType.APPLICATION_JSON));

        assertEquals(200, response.getStatus(), "Deve retornar HTTP 200 OK");
        Produto atualizado = response.readEntity(Produto.class);
        assertEquals(0, new BigDecimal("149.90").compareTo(atualizado.getPreco()));
    }

    @Test
    @Order(4)
    void testRemoverProduto() {
        assertNotNull(produtoCriadoId, "O teste de criação deve ter corrido antes");

        Response response = client.target(BASE_URL)
                .path(String.valueOf(produtoCriadoId))
                .request()
                .delete();

        assertEquals(204, response.getStatus(), "Deve retornar HTTP 204 No Content");

        // Confirma que já não aparece nas consultas ativas (soft-delete)
        Response getResponse = client.target(BASE_URL)
                .path(String.valueOf(produtoCriadoId))
                .request(MediaType.APPLICATION_JSON)
                .get();

        assertEquals(404, getResponse.getStatus(), "Produto removido deve retornar HTTP 404");
    }
}
