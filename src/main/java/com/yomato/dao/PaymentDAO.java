package com.yomato.dao;

import java.sql.SQLException;
import com.yomato.model.Payment;

public interface PaymentDAO {

    boolean createPayment(Payment payment) throws SQLException;

    Payment getPaymentByOrderId(int orderId) throws SQLException;

    boolean updatePaymentStatus(
            int paymentId,
            String paymentStatus,
            String transactionId
    ) throws SQLException;
}