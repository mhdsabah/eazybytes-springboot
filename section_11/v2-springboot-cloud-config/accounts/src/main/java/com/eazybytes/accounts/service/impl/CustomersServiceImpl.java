package com.eazybytes.accounts.service.impl;


import com.eazybytes.accounts.dto.AccountsDTO;
import com.eazybytes.accounts.dto.CardsDTO;
import com.eazybytes.accounts.dto.CustomerDetailsDTO;
import com.eazybytes.accounts.dto.LoansDTO;
import com.eazybytes.accounts.entity.Accounts;
import com.eazybytes.accounts.entity.Customer;
import com.eazybytes.accounts.exception.ResourceNotFoundException;
import com.eazybytes.accounts.mapper.AccountsMapper;
import com.eazybytes.accounts.mapper.CustomerMapper;
import com.eazybytes.accounts.repository.AccountsRepository;
import com.eazybytes.accounts.repository.CustomerRepository;
import com.eazybytes.accounts.service.ICustomersService;
import com.eazybytes.accounts.service.client.CardsClient;
import com.eazybytes.accounts.service.client.LoansClient;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CustomersServiceImpl implements ICustomersService {

    private AccountsRepository accountsRepository;
    private CustomerRepository customerRepository;
    private CardsClient cardsClient;
    private LoansClient loansClient;
    private static final Logger logger = LoggerFactory.getLogger(CustomersServiceImpl.class);

    @Override
    public CustomerDetailsDTO fetchCustomerDetails(String mobileNumber, String correlationId) {

        logger.debug("Looking up customer details for the mobileNumber:{}",mobileNumber);
        Customer customer = customerRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber)
        );
        Accounts accounts = accountsRepository.findByCustomerId(customer.getCustomerId()).orElseThrow(
                () -> new ResourceNotFoundException("Account", "customerId", customer.getCustomerId().toString())
        );

        CustomerDetailsDTO CustomerDetailsDTO = CustomerMapper.mapToCustomerDetailsDTO(customer, new CustomerDetailsDTO());
        CustomerDetailsDTO.setAccountsDTO(AccountsMapper.maptoAccountsDTO(accounts, new AccountsDTO()));
        logger.debug("Calling loans service for the mobileNumber:{}",mobileNumber);
        ResponseEntity<LoansDTO> LoansDTOResponseEntity = loansClient.fetchLoanDetails(correlationId,mobileNumber);
        if (LoansDTOResponseEntity != null){
            CustomerDetailsDTO.setLoansDTO(LoansDTOResponseEntity.getBody());
        }
        else{
            logger.warn("Loans service call failed or fell back for mobileNumber:{}",mobileNumber);
        }

        logger.debug("Calling cards service for the mobileNumber:{}",mobileNumber);
        ResponseEntity<CardsDTO> CardsDTOResponseEntity = cardsClient.fetchCardDetails(correlationId,mobileNumber);
        if (CardsDTOResponseEntity != null){
            CustomerDetailsDTO.setCardsDTO(CardsDTOResponseEntity.getBody());
        }
        else{
            logger.warn("Cards service call failed or fell back for mobileNumber:{}",mobileNumber);
        }


        return CustomerDetailsDTO;

    }
}
