package kafka;


import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.clients.producer.*;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

import service.MotorPagamentoService;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.enterprise.concurrent.ManagedExecutorService;
import javax.inject.Inject;
import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;

@Singleton
@Startup
public class KafkaConsumerWorker {

    @Resource
    private ManagedExecutorService executorService;

    @Inject
    private MotorPagamentoService motorService;

    private final AtomicBoolean ativo = new AtomicBoolean(true);
    private KafkaConsumer<String, String> consumer;
    private KafkaProducer<String, String> dlqProducer;

    @PostConstruct
    public void start() {
        Properties cProps = new Properties();
        cProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "192.168.0.8:9092");
        cProps.put(ConsumerConfig.GROUP_ID_CONFIG, "grupo-motor-pagamentos");
        cProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        cProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        cProps.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        cProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumer = new KafkaConsumer<>(cProps);
        consumer.subscribe(Collections.singletonList("topico-pagamentos"));

        Properties pProps = new Properties();
        pProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "192.168.0.8:9092");
        pProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        pProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        dlqProducer = new KafkaProducer<>(pProps);

        executorService.submit(() -> {
            try {
                while (ativo.get()) {
                    ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
                    for (ConsumerRecord<String, String> record : records) {
                        try {
                            motorService.processarPagamento(record.value());
                        } catch (Exception e) {
                            String msgErro = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                            dlqProducer.send(new ProducerRecord<>("topico-pagamentos-dlq", record.key(), record.value()));
                            motorService.registarFalhaDlq(record.topic(), record.key(), record.value(), msgErro);
                        }
                    }
                    if (!records.isEmpty()) {
                        consumer.commitSync();
                    }
                }
            } finally {
                consumer.close();
                dlqProducer.close();
            }
        });
    }

    @PreDestroy
    public void stop() {
        ativo.set(false);
        if (consumer != null) consumer.wakeup();
    }
}
