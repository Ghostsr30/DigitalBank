package dev.luan.digitalbank.repositories;

import dev.luan.digitalbank.domain.AccountStatus;
import dev.luan.digitalbank.domain.TransactionType;
import dev.luan.digitalbank.entities.Account;
import dev.luan.digitalbank.entities.Transaction;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;

@DataJpaTest
public class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository repository;

    private Account contaA;

    private Account contaB;

    private Account contaC;

    @BeforeEach
    void setUp(){
        contaA = new Account();
        contaA.setBalance(new BigDecimal("100.00"));
        contaA.setStatus(AccountStatus.ACTIVE);
        contaA = repository.save(contaA);

        contaB = new Account();
        contaB.setBalance(new BigDecimal("50.00"));
        contaB.setStatus(AccountStatus.ACTIVE);
        contaB = repository.save(contaB);

        contaC = new Account();
        contaC.setBalance(new BigDecimal("50.00"));
        contaC.setStatus(AccountStatus.ACTIVE);
        contaC = repository.save(contaC);
    }

    @Test
    void findBySourceAccountIdAndTargetAccountIdOrderByCreatedAtDesc() throws InterruptedException {

        Transaction deposit = Transaction.deposit(new BigDecimal("100.00"), contaA, null);
        transactionRepository.save(deposit);

        Thread.sleep(10);

        Transaction transferAB =  Transaction.transfer(new BigDecimal("30.00"), contaA, contaC);
        transactionRepository.save(transferAB);

        Transaction transferBC =  Transaction.transfer(new BigDecimal("10.00"), contaB, contaC);
        transactionRepository.save(transferBC);

        List<Transaction> result = transactionRepository
                .findBySourceAccountIdOrTargetAccountIdOrderByCreatedAtDesc(contaA.getId(), contaA.getId());

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals(TransactionType.TRANSFER, result.get(0).getType());
        Assertions.assertEquals(TransactionType.DEPOSIT, result.get(1).getType());

    }
}
