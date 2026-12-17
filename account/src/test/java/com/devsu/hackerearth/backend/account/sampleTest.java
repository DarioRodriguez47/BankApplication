package com.devsu.hackerearth.backend.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;

import com.devsu.hackerearth.backend.account.controller.AccountController;
import com.devsu.hackerearth.backend.account.exception.InsufficientBalanceException;
import com.devsu.hackerearth.backend.account.gateway.ClientGateway;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;
import com.devsu.hackerearth.backend.account.service.AccountService;
import com.devsu.hackerearth.backend.account.service.TransactionService;
import com.devsu.hackerearth.backend.account.service.TransactionServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
public class sampleTest {

	private AccountService accountService = mock(AccountService.class);
	private AccountController accountController = new AccountController(accountService);

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void createAccountTest() {
		// Arrange
		AccountDto newAccount = new AccountDto(1L, "number", "savings", 0.0, true, 1L);
		AccountDto createdAccount = new AccountDto(1L, "number", "savings", 0.0, true, 1L);
		when(accountService.create(newAccount)).thenReturn(createdAccount);

		// Act
		ResponseEntity<AccountDto> response = accountController.create(newAccount);

		// Assert
		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals(createdAccount, response.getBody());
	}

	//F3 Pruba unitaria del serv. "saldo disponible"
	@Test
	void insufficientBalanceTest() {

		TransactionRepository transactionRepository = mock(TransactionRepository.class);
		AccountRepository accountRepository = mock(AccountRepository.class);
		ClientGateway clientGateway = mock(ClientGateway.class);


		TransactionService transactionService = new TransactionServiceImpl(transactionRepository, accountRepository, clientGateway);

		//Arrange
			Account account = new Account();
			account.setId(1L);
			account.setInitialAmount(100.0);
			account.setActive(true);

			when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));
			when(transactionRepository.findTopByAccountIdOrderByIdDesc(1L)).thenReturn(Optional.empty());

			TransactionDto withdrawal = new TransactionDto(
				null,
				new Date(),
				"Retiro",
				-150.0,
				0.0,
				 1L
			);

			//Act + Assert
			InsufficientBalanceException ex = assertThrows(
				InsufficientBalanceException.class,
				() -> transactionService.create(withdrawal));
				assertEquals("Saldo no disponible", ex.getMessage()
			);

	}

	//F2 + F3  Prueba de integracion: Cuenta, deposito y retiro sin saldo
	@Test
	void transactionFlowIntegrationTest() throws Exception{
		//Arrage crear la cuenta, saldo 100 disponibles
		AccountDto newAccount = new AccountDto(
			null,
			"454545",
			"Ahorros",
			100.0,
			true,
			1L
		);

		String accountJson = mockMvc.perform(post("/api/accounts")
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(newAccount)))
			.andExpect(status().isCreated())
			.andReturn().getResponse().getContentAsString();

		Long accountId = objectMapper.readValue(accountJson, AccountDto.class).getId();

		//Act + Assert: deposito de 50, saldo debe de ser 150
		TransactionDto deposit = new TransactionDto(
			null,
			null,
			null,
			50.0,
			0.1,
			accountId
		);

		mockMvc.perform(post("/api/transactions")
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(deposit)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.balance").value(150.0))
			.andExpect(jsonPath("$.type").value("Deposito")
		);

		//Act + Assert: retiro de 200, no deberia de poderse, saldo insuficiente
		TransactionDto withdrawal = new TransactionDto(
				null,
				null,
				null,
				-200.0,
				0.0,
				accountId
		);


		mockMvc.perform(post("/api/transactions")
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(withdrawal)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value("Saldo no disponible")
		);


	}

}

