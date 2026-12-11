package gateway;


import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;

import javax.annotation.PostConstruct;
import javax.ejb.Singleton;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.function.Supplier;

@Singleton
public class GatewayBancarioClient {

    private CircuitBreaker circuitBreaker;
    private Retry retry;

    @PostConstruct
    public void init() {
        CircuitBreakerConfig cbConfig = CircuitBreakerConfig.custom()
                .failureRateThreshold(50)
                .slidingWindowSize(4)
                .waitDurationInOpenState(Duration.ofSeconds(10))
                .build();
        this.circuitBreaker = CircuitBreaker.of("gatewayBancario", cbConfig);

        RetryConfig retryConfig = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofSeconds(1))
                .build();
        this.retry = Retry.of("gatewayBancarioRetry", retryConfig);
    }

    public ResultadoGateway autorizarNoBanco(String idempotencyKey, BigDecimal valor) {
        Supplier<ResultadoGateway> chamadaResiliente = CircuitBreaker.decorateSupplier(
                circuitBreaker,
                Retry.decorateSupplier(retry, () -> {
                    if (valor.compareTo(new BigDecimal("5000")) > 0) {
                        throw new RuntimeException("Timeout na rede interbancária!");
                    }
                    return new ResultadoGateway("APROVADO", "Autorizado com sucesso pelo banco.");
                })
        );

        try {
            return chamadaResiliente.get();
        } catch (Exception ex) {
            return new ResultadoGateway("FALLBACK_ANALISE",
                    "Fallback ativado (" + circuitBreaker.getState() + "): " + ex.getMessage());
        }
    }

    public static class ResultadoGateway {
        public final String status;
        public final String mensagem;
        public ResultadoGateway(String status, String mensagem) {
            this.status = status;
            this.mensagem = mensagem;
        }
    }
}
