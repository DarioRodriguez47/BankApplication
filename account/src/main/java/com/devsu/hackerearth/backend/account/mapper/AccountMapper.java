package com.devsu.hackerearth.backend.account.mapper;

import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;

public final class AccountMapper {

  private AccountMapper(){

  }

  public static AccountDto toDto(Account account){
    return new AccountDto(
      account.getId(),
      account.getNumber(),
      account.getType(),
      account.getInitialAmount(),
      account.isActive(),
      account.getClientId());
  }



  public static Account toEntity(AccountDto dto){
    Account account = new Account();
    updateEntity(account, dto);
    return account;
  }

  public static void updateEntity(Account account, AccountDto dto){
      account.setNumber(dto.getNumber());
      account.setType(dto.getType());
      account.setInitialAmount(dto.getInitialAmount());
      account.setActive(dto.isActive());
      account.setClientId(dto.getClientId());


  }

}
