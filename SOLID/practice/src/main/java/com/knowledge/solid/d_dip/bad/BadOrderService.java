package com.knowledge.solid.d_dip.bad;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * VÍ DỤ VI PHẠM DIP (Dependency Inversion Principle):
 * Module cấp cao (BadOrderService) tự khởi tạo trực tiếp các chi tiết cấp thấp
 * (MySqlOrderDatabase và SmtpEmailClient) bằng từ khóa new.
 */
public class BadOrderService {

    private final MySqlOrderDatabase database = new MySqlOrderDatabase();
    private final SmtpEmailClient emailClient = new SmtpEmailClient();

    public String placeOrder(String orderId, String customerEmail, double amount) {
        database.insertRow(orderId, amount);
        return emailClient.sendSmtpEmail(customerEmail, "Order " + orderId + " confirmed: " + amount);
    }

    public List<String> getSavedRows() {
        return database.getRows();
    }

    public static class MySqlOrderDatabase {
        private final List<String> rows = new ArrayList<>();

        public void insertRow(String orderId, double amount) {
            rows.add("MYSQL:" + orderId + "=" + amount);
        }

        public List<String> getRows() {
            return Collections.unmodifiableList(rows);
        }
    }

    public static class SmtpEmailClient {
        public String sendSmtpEmail(String email, String body) {
            return "SMTP_TO[" + email + "]: " + body;
        }
    }
}
