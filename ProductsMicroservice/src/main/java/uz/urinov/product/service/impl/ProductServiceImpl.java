package uz.urinov.product.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import uz.urinov.product.dto.ProductCreateDto;
import uz.urinov.product.service.ProductService;
import uz.urinov.ws.core.events.ProductCreatedEvent;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final KafkaTemplate<String, ProductCreatedEvent> kafkaTemplate;


    @Override // Bu kafka da Asinxron message yuborish
    public String createProductAsynchronous(ProductCreateDto productCreateDto) {
        String productId = UUID.randomUUID().toString();
        // TODO: Persist database

        ProductCreatedEvent productCreatedEvent = ProductCreatedEvent.builder()
                .productId(productId)
                .title(productCreateDto.getTitle())
                .price(productCreateDto.getPrice())
                .quantity(productCreateDto.getQuantity())
                .build();
        CompletableFuture<SendResult<String, ProductCreatedEvent>> future =
                kafkaTemplate.send("product-created-events-topic", productId, productCreatedEvent);

        future.whenComplete((result, exception) -> {
            if (exception != null) {
                log.error("****** Failed to send message:" + exception.getMessage());
            } else {
                log.info("****** Successfully send message:" + result.getRecordMetadata());
            }
        });

//        result.join(); // bu kafka dan response kelishini kutib turadi Siz join() orqali dasturga: "To Kafka'dan javob kelmaguncha bir qadam ham siljima!" dedingiz.


        log.info("****** Returning product id:" + productId);
        return productId;
    }


    @Override
    // Bu kafka da Sinxron message yuborish yani  Siz join() orqali dasturga: "To Kafka'dan javob kelmaguncha bir qadam ham siljima!" dedingiz.
    public String createProductSynchronous(ProductCreateDto productCreateDto) throws Exception {
        String productId = UUID.randomUUID().toString();
        // TODO: Persist database

        ProductCreatedEvent productCreatedEvent = ProductCreatedEvent.builder()
                .productId(productId)
                .title(productCreateDto.getTitle())
                .price(productCreateDto.getPrice())
                .quantity(productCreateDto.getQuantity())
                .build();

        log.info("****** Before publishing ProductCreatedEvent:");

        ProducerRecord<String, ProductCreatedEvent> record = new ProducerRecord<>(
                "product-created-events-topic",
                productId,
                productCreatedEvent);
        record.headers().add("messageId", UUID.randomUUID().toString().getBytes());

        SendResult<String, ProductCreatedEvent> result =
                kafkaTemplate.send(record).get();

        log.info("****** Partition:" +result.getRecordMetadata().partition());
        log.info("****** Topic:" +result.getRecordMetadata().topic());
        log.info("****** Offset:" +result.getRecordMetadata().offset());

        log.info("****** Returning product id:" + productId);
        return productId;
    }

//    Oldingi safar men sizga .join() haqida gapirgan edim. .get() va .join() — bular ikkalasi egizak! Ikkalasi ham bitta ishni bajaradi: Dasturni shu qatorda "qotirib" (Thread Blocking) qo'yadi va to Kafka'dan kafolat xati (Metadata) kelmaguncha bitta ham pastki qatorga o'tkazmaydi.

}
