package uz.urinov.ws.emailnotification.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import uz.urinov.ws.core.events.ProductCreatedEvent;
import uz.urinov.ws.emailnotification.error.NotRetryableException;
import uz.urinov.ws.emailnotification.error.RetryableException;
import uz.urinov.ws.emailnotification.io.ProcessedEventEntity;
import uz.urinov.ws.emailnotification.io.ProcessedEventRepository;

@Transactional
@Slf4j
@Component
@KafkaListener(topics = "product-created-events-topic")
@RequiredArgsConstructor
public class ProductCreatedEventHandler {

    private final RestTemplate restTemplate;
    private final ProcessedEventRepository processedEventRepository;



    @KafkaHandler
    public void handle(@Payload ProductCreatedEvent event,
                       @Header("messageId") String messageId,
                       @Header(KafkaHeaders.RECEIVED_KEY) String messageKey) {
        log.info("Yangi event title:{}, Yangi event productId:{}", event.getTitle(),  event.getProductId());

        // 1. MUDOFAA CHIZIG'I: Avval bazadan qidiramiz
        ProcessedEventEntity existingRecord = processedEventRepository.findByMessageId(messageId);

        // 2. Agar bazada bunday ID oldin yozilgan bo'lsa (existingRecord null bo'lmasa)
        if (existingRecord != null) {
            log.warn("⚠️ Dublikat xabar aniqlandi! Message ID: {}. Bu xabar oldin qayta ishlangan. Shunchaki o'tkazib yuboriladi (Skip).", messageId);
            return; // 🛑 METOD SHU YERDA TO'XTAYDI! Pastdagi kodlar (email/biznes mantiq) ishlamaydi.
        }

        String requestUrl = "http://localhost:8082/response/200";

        try {
            ResponseEntity<String> response = restTemplate.exchange(requestUrl, HttpMethod.GET, null, String.class);

            if (response.getStatusCode().value() == HttpStatus.OK.value()) {
                log.info("Received response from a remote service: {}", response.getBody());
            }

        }catch (ResourceAccessException ex){
            log.error(ex.getMessage());
            throw new RetryableException(ex);
        }catch (HttpServerErrorException ex){
            log.error(ex.getMessage());
            throw new NotRetryableException(ex);
        } catch (Exception ex){
            log.error(ex.getMessage());
            throw new NotRetryableException(ex);
        }

        try {
            processedEventRepository.save(new ProcessedEventEntity(messageId, event.getProductId()));
        }catch (DataIntegrityViolationException ex){
            throw  new NotRetryableException(ex);

        }

    }

}