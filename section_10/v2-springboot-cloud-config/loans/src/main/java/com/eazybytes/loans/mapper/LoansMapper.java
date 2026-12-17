package com.eazybytes.loans.mapper;

import com.eazybytes.loans.dto.LoansDTO;
import com.eazybytes.loans.entity.Loans;

public class LoansMapper {

    public static LoansDTO mapToLoansDTO(Loans loans, LoansDTO LoansDTO) {
        LoansDTO.setLoanNumber(loans.getLoanNumber());
        LoansDTO.setLoanType(loans.getLoanType());
        LoansDTO.setMobileNumber(loans.getMobileNumber());
        LoansDTO.setTotalLoan(loans.getTotalLoan());
        LoansDTO.setAmountPaid(loans.getAmountPaid());
        LoansDTO.setOutstandingAmount(loans.getOutstandingAmount());
        return LoansDTO;
    }

    public static Loans mapToLoans(LoansDTO LoansDTO, Loans loans) {
        loans.setLoanNumber(LoansDTO.getLoanNumber());
        loans.setLoanType(LoansDTO.getLoanType());
        loans.setMobileNumber(LoansDTO.getMobileNumber());
        loans.setTotalLoan(LoansDTO.getTotalLoan());
        loans.setAmountPaid(LoansDTO.getAmountPaid());
        loans.setOutstandingAmount(LoansDTO.getOutstandingAmount());
        return loans;
    }

}
