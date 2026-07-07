package uz.urinov.ws.core.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DepositRequestedEvent {
    
    private String senderId;
    private String recepientId;
    private BigDecimal amount;

}