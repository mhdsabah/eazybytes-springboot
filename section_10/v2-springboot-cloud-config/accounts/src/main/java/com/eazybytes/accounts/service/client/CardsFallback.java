package com.eazybytes.accounts.service.client;


import com.eazybytes.accounts.dto.CardsDTO;
import org.apache.coyote.Response;
import org.springframework.cloud.client.circuitbreaker.httpservice.HttpServiceFallback;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@HttpServiceFallback(value = CardsFallback.class,group = "cards")
public class CardsFallback {
    public ResponseEntity<CardsDTO> fetchCardDetails(String correlationId, String mobileNumber){
        return null;
    }
}
