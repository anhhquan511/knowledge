package com.knowledge.solid.l_lsp.exercise;

/**
 * VI PHẠM LSP:
 * FixedTermAccount (tiền gửi tiết kiệm có kỳ hạn) kế thừa BankAccount,
 * nhưng không cho phép rút tiền trước hạn nên override withdraw() để ném UnsupportedOperationException!
 */
public class FixedTermAccount extends BankAccount {

    public FixedTermAccount(String accountNumber, double initialBalance) {
        super(accountNumber, initialBalance);
    }

    @Override
    public void withdraw(double amount) {
        throw new UnsupportedOperationException("Cannot withdraw from a fixed-term account before maturity");
    }
}
