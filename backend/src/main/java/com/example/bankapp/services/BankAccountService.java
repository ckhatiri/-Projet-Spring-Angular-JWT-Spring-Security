package com.example.bankapp.services;

import com.example.bankapp.dtos.*;
import java.util.List;

public interface BankAccountService {

    // Gestion des clients
    CustomerDTO addNewCustomer(CustomerDTO customerDTO);
    CustomerDTO updateCustomer(Long id, CustomerDTO customerDTO);
    void deleteCustomer(Long id);
    CustomerDTO getCustomerById(Long id);
    List<CustomerDTO> getAllCustomers();
    List<CustomerDTO> searchCustomers(String keyword);

    // Gestion des comptes
    BankAccountDTO createBankAccount(CreateBankAccountRequest request);
    BankAccountDTO getBankAccount(String accountId);
    List<BankAccountDTO> getBankAccountsByCustomer(Long customerId);
    List<BankAccountDTO> getAllBankAccounts();
    void deleteBankAccount(String accountId);

    // Opérations bancaires
    AccountOperationDTO debit(AccountOperationRequest request);
    AccountOperationDTO credit(AccountOperationRequest request);
    TransferResponseDTO transfer(String fromAccountId, String toAccountId, double amount, String description);

    // Historique
    List<AccountOperationDTO> getAccountHistory(String accountId);
}
