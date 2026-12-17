package com.devsu.hackerearth.backend.account.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.account.exception.BusinessException;
import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.mapper.AccountMapper;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;



@Service
public class AccountServiceImpl implements AccountService {

	private final AccountRepository accountRepository;


	public AccountServiceImpl(AccountRepository accountRepository) {
		this.accountRepository = accountRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<AccountDto> getAll() {
		return accountRepository.findAll().stream()
			.map(AccountMapper::toDto)
			.collect(Collectors.toList());
	}

	@Override
	@Transactional(readOnly = true)
	public AccountDto getById(Long id) {
		return AccountMapper.toDto(findAccount(id));
	}


	@Override
	@Transactional
	public AccountDto create(AccountDto accountDto) {
		validate(accountDto);
		Account account = AccountMapper.toEntity(accountDto);
		return AccountMapper.toDto(accountRepository.save(account));
	}

	@Override
	@Transactional
	public AccountDto update(AccountDto accountDto) {
		validate(accountDto);
		Account account = findAccount(accountDto.getId());
		AccountMapper.updateEntity(account, accountDto);
		return AccountMapper.toDto(accountRepository.save(account));
	}

	@Override
	@Transactional
   public AccountDto partialUpdate(Long id, PartialAccountDto partialAccountDto) {

			Account account = findAccount(id);
			account.setActive(partialAccountDto.isActive());
			return AccountMapper.toDto(accountRepository.save(account));
		}

	@Override
	@Transactional
	public void deleteById(Long id) {
		if (!accountRepository.existsById(id)){
			throw new ResourceNotFoundException("Account not found with id: " + id);
		}
		accountRepository.deleteById(id);
	}

	private Account findAccount(Long id){
		return accountRepository.findById(id).
			orElseThrow(() -> new ResourceNotFoundException("Account not found with id" + id));
	}

	private void validate(AccountDto accountDto){

		if (accountDto.getInitialAmount() < 0){
			throw new BusinessException("Initial amount cannot be negative");
		}
	}
}
