package com.devsu.hackerearth.backend.account.service;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.account.exception.BusinessException;
import com.devsu.hackerearth.backend.account.exception.InsufficientBalanceException;
import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;

import com.devsu.hackerearth.backend.account.gateway.ClientGateway;

import com.devsu.hackerearth.backend.account.mapper.TransactionMapper;

import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;

import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;

@Service
public class TransactionServiceImpl implements TransactionService {

    private static final long ONE_DAY_MS = 24L * 60 * 60 * 1000;

	private final TransactionRepository transactionRepository;
    private AccountRepository accountRepository;
    private final ClientGateway clientGateway;

	public TransactionServiceImpl(TransactionRepository transactionRepository,
        AccountRepository accountRepository, ClientGateway clientGateway ) {

		this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.clientGateway = clientGateway;
	}

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDto> getAll() {
		return transactionRepository.findAll().stream().
        map(TransactionMapper::toDto).
        collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly =  true)
    public TransactionDto getById(Long id) {
        // Get transactions by id
		return transactionRepository.findById(id).map(TransactionMapper::toDto)
        .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id" + id));

    }

    @Override
    @Transactional
    public TransactionDto create(TransactionDto transactionDto) {
        // Create transaction
        if (transactionDto == null || transactionDto.getAccountId()== null || transactionDto.getAmount()== 0){
            throw new BusinessException("accountId and no zero amount are requered");
        }

        Account account = accountRepository.findByIdForUpdate(transactionDto.getAccountId())
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id " +
             transactionDto.getAccountId()));

        double currentBalance = transactionRepository.findTopByAccountIdOrderByIdDesc(account.getId())
            .map(Transaction::getBalance)
            .orElse(account.getInitialAmount());

        double newBalance = currentBalance + transactionDto.getAmount();
        if (newBalance < 0 ){
            throw new InsufficientBalanceException();
        }

		Transaction transaction = new Transaction();
        transaction.setAccountId(account.getId());
        transaction.setDate(transactionDto.getDate() != null ? transactionDto.getDate() : new Date());
        transaction.setType(resolveType(transactionDto));
        transaction.setAmount(transactionDto.getAmount());
        transaction.setBalance(newBalance);
        return TransactionMapper.toDto(transactionRepository.save(transaction));


    }

    @Override
    public List<BankStatementDto> getAllByAccountClientIdAndDateBetween(Long clientId, Date dateTransactionStart,
            Date dateTransactionEnd) {
        // Report
        if(dateTransactionStart == null || dateTransactionEnd == null || dateTransactionStart.after(dateTransactionEnd)){
            throw new BusinessException("Invalid data range");
        }

    //se solicita el nombre al microservicio client en paralelo, mienstras se consulta en db local

        CompletableFuture<String> clientNameFuture = clientGateway.getClientName(clientId);

        Date endOfDay = new Date(dateTransactionEnd.getTime() +  ONE_DAY_MS - 1);

        List<BankStatementDto> report = new ArrayList<>();

        for(Account account : accountRepository.findByClientId(clientId)){
            List<Transaction> transactions = transactionRepository.
                findByAccountIdAndDateBetweenOrderByDateAscIdAsc(account.getId(), dateTransactionStart, endOfDay);
            for(Transaction transaction : transactions){
                report.add(new BankStatementDto(
                        transaction.getDate(),
                    null, account.getNumber(),
                    account.getType(),
                    account.getInitialAmount(),
                    account.isActive(),
                    transaction.getType(),
                    transaction.getAmount(),
                    transaction.getBalance()

                ));
            }
        }

        String clientName = clientNameFuture.join();
        report.forEach(line -> line.setClient(clientName));
        return report;
    }

    @Override
    public TransactionDto getLastByAccountId(Long accountId) {
        // If you need it
		return transactionRepository.findTopByAccountIdOrderByIdDesc(accountId)
            .map(TransactionMapper::toDto)
            .orElseThrow(() -> new ResourceNotFoundException("No transactions for account id: " + accountId));
    }

    private String resolveType(TransactionDto transactionDto){
        if (transactionDto.getType() != null && !transactionDto.getType().trim().isEmpty()) {
            return transactionDto.getType();

        }

        return transactionDto.getAmount() > 0 ? "Deposito" : "Retiro" ;
    }

}
