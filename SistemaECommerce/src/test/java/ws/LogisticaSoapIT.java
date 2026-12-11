package ws;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.xml.namespace.QName;
import javax.xml.ws.BindingProvider;
import javax.xml.ws.Service;
import java.net.URL;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LogisticaSoapIT {

    // Interface proxy alinhada com o contrato WSDL gerado pelo LogisticaSOAPService
    @WebService(targetNamespace = "http://ecommerce.pt")
    public interface LogisticaWSPort {
        @WebMethod
        String registarEntrega(
                @WebParam(name = "codigoRastreio") String codigoRastreio,
                @WebParam(name = "recebidoPor") String recebidoPor
        );
    }

    @BeforeAll
    static void configurarSslGlobal() throws Exception {
        // Permite ao cliente JAX-WS (HttpsURLConnection) ler o WSDL com certificado autoassinado
        SSLContext sc = SSLContext.getInstance("TLS");
        sc.init(null, new TrustManager[]{new X509TrustManager() {
            @Override
            public X509Certificate[] getAcceptedIssuers() { return null; }
            @Override
            public void checkClientTrusted(X509Certificate[] certs, String authType) {}
            @Override
            public void checkServerTrusted(X509Certificate[] certs, String authType) {}
        }}, new SecureRandom());

        HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
        HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
    }

    @Test
    void testRegistarEntregaViaSoap() throws Exception {
        URL wsdlUrl = new URL("https://localhost:8443/ecommerce/LogisticaWS?wsdl");
        QName serviceName = new QName("http://ecommerce.pt", "LogisticaWS");

        Service service = Service.create(wsdlUrl, serviceName);
        LogisticaWSPort port = service.getPort(LogisticaWSPort.class);

        // Injeta credenciais HTTP Basic Auth exigidas pelo Elytron
        Map<String, Object> reqContext = ((BindingProvider) port).getRequestContext();
        reqContext.put(BindingProvider.USERNAME_PROPERTY, "carlos.logistica@loja.pt");
        reqContext.put(BindingProvider.PASSWORD_PROPERTY, "123456");

        // Testa com um código de rastreio inexistente para validar a resposta controlada de negócio
        String resposta = port.registarEntrega("TRACK-INEXISTENTE-00", "Carlos Teste");

        assertNotNull(resposta);
        assertTrue(resposta.startsWith("ERRO:"), "Deve devolver mensagem de erro controlada pelo serviço SOAP");
    }
}
