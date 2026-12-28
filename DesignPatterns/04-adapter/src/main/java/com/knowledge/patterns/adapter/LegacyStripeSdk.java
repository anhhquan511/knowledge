package com.knowledge.patterns.adapter;

/**
 * Adaptee: giả lập SDK bên thứ 3 (không thể sửa mã nguồn).
 * Sử dụng đơn vị cents (long) và trả về chuỗi mã giao dịch thô hoặc ném exception.
 */
public class LegacyStripeSdk {

    public String makeCharge(long amountInCents, String currencyCode, String reference) {
        if (amountInCents <= 0) {
            throw new IllegalArgumentException("Stripe charge amount must be positive");
        }
        if (amountInCents > 1_000_000) {
            throw new IllegalStateException("Card limit exceeded on Stripe");
        }
        return "ch_" + currencyCode.toLowerCase() + "_" + reference + "_" + amountInCents;
    }
}
