package com.knowledge.solid.l_lsp.exercise;

/**
 * Service tin tưởng mọi BankAccount đều rút tiền được — nhưng sẽ bị crash
 * bằng UnsupportedOperationException nếu truyền vào FixedTermAccount!
 */
public class WithdrawalService {

    public void processWithdrawal(BankAccount account, double amount) {
        account.withdraw(amount);
    }
}
