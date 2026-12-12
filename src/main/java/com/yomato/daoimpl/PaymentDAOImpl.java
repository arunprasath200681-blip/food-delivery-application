
package com.yomato.daoimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.yomato.dao.PaymentDAO;
import com.yomato.model.Payment;
import com.yomato.util.DBConnection;

public class PaymentDAOImpl implements PaymentDAO {

    @Override
    public boolean createPayment(Payment payment) throws SQLException {

        String sql = "INSERT INTO payments "
                + "(order_id, payment_method, transaction_id, amount, payment_status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, payment.getOrderId());
            ps.setString(2, payment.getPaymentMethod());
            ps.setString(3, payment.getTransactionId());
            ps.setBigDecimal(4, payment.getAmount());
            ps.setString(5, payment.getPaymentStatus());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Payment getPaymentByOrderId(int orderId) throws SQLException {

        String sql = "SELECT * FROM payments WHERE order_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {

                    Payment payment = new Payment();

                    payment.setPaymentId(rs.getInt("payment_id"));
                    payment.setOrderId(rs.getInt("order_id"));
                    payment.setPaymentMethod(rs.getString("payment_method"));
                    payment.setTransactionId(rs.getString("transaction_id"));
                    payment.setAmount(rs.getBigDecimal("amount"));
                    payment.setPaymentStatus(rs.getString("payment_status"));
                    payment.setPaymentDate(rs.getTimestamp("payment_date"));

                    return payment;
                }
            }
        }

        return null;
    }

    @Override
    public boolean updatePaymentStatus(
            int paymentId,
            String paymentStatus,
            String transactionId) throws SQLException {

        String sql = "UPDATE payments SET payment_status = ?, "
                + "transaction_id = ? WHERE payment_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, paymentStatus);
            ps.setString(2, transactionId);
            ps.setInt(3, paymentId);

            return ps.executeUpdate() > 0;
        }
    }
}
