package com.eazybytes.accounts.service.client;


import com.eazybytes.accounts.dto.LoansDTO;
import org.springframework.cloud.client.circuitbreaker.httpservice.HttpServiceFallback;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@HttpServiceFallback(value = LoansFallback.class,group = "loans")
public class LoansFallback {
    public ResponseEntity<LoansDTO> fetchLoanDetails(String correlationId, String mobileNumber){
        return null;
    }
}
