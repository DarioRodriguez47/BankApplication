package com.devsu.hackerearth.backend.account.mapper;

import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;


public final class TransactionMapper {

  private TransactionMapper(){

  }

  public static  TransactionDto toDto(Transaction transaction){
    return new TransactionDto(

      transaction.getId(),
      transaction.getDate(),
      transaction.getType(),
      transaction.getAmount(),
      transaction.getBalance(),
      transaction.getAccountId());

  }
}
