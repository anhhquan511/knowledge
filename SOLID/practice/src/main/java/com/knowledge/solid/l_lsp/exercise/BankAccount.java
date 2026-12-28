package com.knowledge.solid.l_lsp.exercise;

/**
 * BÀI TẬP THỰC HÀNH L — LISKOV SUBSTITUTION PRINCIPLE (LSP)
 *
 * Lớp cha BankAccount định nghĩa cả deposit() và withdraw().
 * Hãy xem FixedTermAccount.java và WithdrawalService.java để thấy chỗ vi phạm LSP!
 *
 * NHIỆM VỤ CỦA BẠN:
 * 1. Tách hợp đồng chung (ví dụ interface Account có deposit, getBalance, getAccountNumber)
 *    và hợp đồng rút tiền (ví dụ interface WithdrawableAccount extends Account có withdraw).
 * 2. Cho CheckingAccount (hoặc SavingsAccount rút được) implement WithdrawableAccount,
 *    còn FixedTermAccount chỉ implement Account (không hề bị ép có hàm withdraw() rồi ném lỗi!).
 * 3. Refactor WithdrawalService để chỉ nhận WithdrawableAccount -> trình biên dịch sẽ
 *    chặn ngay từ lúc compile nếu ai đó cố rút tiền từ FixedTermAccount!
 * 4. Cập nhật BankAccountLspTest cho xanh 100%.
 */
public class BankAccount {

    private final String accountNumber;
    protected double balance;

    public BankAccount(String accountNumber, double initialBalance) {
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        balance += amount;
    }

    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdraw amount must be positive");
        }
        if (amount > balance) {
            throw new IllegalStateException("Insufficient balance");
        }
        balance -= amount;
    }
}
