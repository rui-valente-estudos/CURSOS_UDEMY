package pt.concessionario.messaging;

import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.common.serialization.StringDeserializer;

import pt.concessionario.service.FaturacaoService;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import javax.ejb.EJB;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.enterprise.concurrent.ManagedExecutorService;
import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

@Singleton
@Startup
public class KafkaEncomendaConsumer {

    @Resource
    private ManagedExecutorService executorService;

    @EJB
    private FaturacaoService faturacaoService;
    
    private volatile boolean running = true;

    @PostConstruct
    public void startConsumer() {
        executorService.submit(() -> {
            Properties props = new Properties();
            props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "192.168.0.8:9092");
            props.put(ConsumerConfig.GROUP_ID_CONFIG, "logistica-concessionario-group");
            props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
            props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

            try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
                consumer.subscribe(Collections.singletonList("vendas-carros"));
                while (running) {
                    ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
                    for (ConsumerRecord<String, String> record : records) {                    	
                    	
                        System.out.println("\n\n\n[KAFKA - Logística] Evento recebido: " + record.value()+"\n\n\n\n"); 
                        
                        System.out.printf("\n\n\n\n[KAFKA] Partição: %d | Offset: %d | Key: %s | Payload: %s%n",
                                record.partition(), record.offset(), record.key(), record.value()+"\n\n\n\n");

                        try {
                            Long encomendaId = Long.parseLong(record.key());                            
                            // Delega o processamento para o serviço externo de faturação
                            
                            faturacaoService.emitirFatura(encomendaId, record.value());
                            System.out.printf("[FATURA EMITIDA] Partição: %d | Offset: %d | Key: %s | Payload: %s%n",record.partition(), record.offset(), record.key(), record.value()+"\n\n\n\n");
                            // Confirma o offset no Kafka apenas se o processamento tiver sucesso
                            //consumer.commitSync();
                        } catch (Exception e) {
                            System.err.println("[ERRO] Falha ao processar mensagem key=" + record.key() + ": " + e.getMessage());
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("[KAFKA - Consumer] Erro na leitura de eventos: " + e.getMessage());
            }
        });
    }

    @PreDestroy
    public void stopConsumer() {
        running = false;
    }
}
