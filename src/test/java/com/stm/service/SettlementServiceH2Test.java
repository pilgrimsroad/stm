package com.stm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.stm.dao.SettlementDao;
import com.stm.dto.AdjustmentCommand;
import com.stm.dto.SettlementSearchRequest;
import com.stm.model.SettlementType;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SettlementServiceH2Test {

    private Connection connection;
    private SettlementService settlementService;

    @BeforeEach
    void setUp() throws Exception {
        connection = DriverManager.getConnection("jdbc:h2:mem:stmtest;MODE=MYSQL;DB_CLOSE_DELAY=-1", "sa", "");
        executeSql("schema-h2.sql");
        executeSql("data-h2.sql");
        settlementService = new SettlementServiceImpl(new H2SettlementDao(connection));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (connection != null) {
            connection.close();
        }
    }

    @Test
    void searchStats_returnsRealtime_whenNotClosed() throws Exception {
        SettlementSearchRequest request = new SettlementSearchRequest();
        request.setYymm("202412");
        request.setType(SettlementType.CUSTOMER);
        request.setFromDate("2024-12-01");
        request.setToDate("2024-12-31");

        List<Map<String, Object>> result = settlementService.searchSettlementStats(request);
        assertEquals(2, result.size());
    }

    @Test
    void searchStats_returnsClosed_whenClosedExists() throws Exception {
        SettlementSearchRequest request = new SettlementSearchRequest();
        request.setYymm("202411");
        request.setType(SettlementType.CUSTOMER);
        request.setFromDate("2024-11-01");
        request.setToDate("2024-11-30");

        List<Map<String, Object>> result = settlementService.searchSettlementStats(request);
        assertEquals(1, result.size());
    }

    @Test
    void closeSettlement_insertsSnapshotAndCutoff() throws Exception {
        SettlementSearchRequest request = new SettlementSearchRequest();
        request.setYymm("202412");
        request.setType(SettlementType.CUSTOMER);
        request.setFromDate("2024-12-01");
        request.setToDate("2024-12-31");

        settlementService.closeSettlement(request, "tester");

        assertEquals(1, count("SELECT COUNT(1) FROM settlement_monthly_snapshot WHERE yymm='202412' AND type='CUSTOMER'"));
        assertEquals(1, count("SELECT COUNT(1) FROM settlement_cutoff_history WHERE yymm='202412' AND type='CUSTOMER'"));
    }

    @Test
    void createAndDeleteAdjustment_updatesStatus() throws Exception {
        AdjustmentCommand command = new AdjustmentCommand();
        command.setYymm("202412");
        command.setType(SettlementType.CUSTOMER);
        command.setCustomerId("C003");
        command.setAdjustQty(3);
        command.setAdjustAmount(30000);
        command.setAdjustDelivery(22500);
        command.setOperatorId("tester");

        settlementService.createAdjustment(command);
        int created = settlementService.getAdjustmentStatusByCustomer("202412", SettlementType.CUSTOMER, "C003");
        assertTrue(created > 0);

        settlementService.deleteAdjustment("202412", SettlementType.CUSTOMER, "C003", "tester");
        int deleted = settlementService.getAdjustmentStatusByCustomer("202412", SettlementType.CUSTOMER, "C003");
        assertEquals(0, deleted);
    }

    @Test
    void closeSettlement_throws_whenAlreadyClosed() throws Exception {
        SettlementSearchRequest request = new SettlementSearchRequest();
        request.setYymm("202411");
        request.setType(SettlementType.CUSTOMER);
        request.setFromDate("2024-11-01");
        request.setToDate("2024-11-30");

        assertThrows(IllegalStateException.class, () -> settlementService.closeSettlement(request, "tester"));
    }

    @Test
    void cancelSettlement_throws_whenNotClosed() throws Exception {
        assertThrows(IllegalStateException.class,
                () -> settlementService.cancelSettlement("202412", SettlementType.CUSTOMER, "tester"));
    }

    @Test
    void closeOrCancel_togglesStatus() throws Exception {
        SettlementSearchRequest request = new SettlementSearchRequest();
        request.setYymm("202412");
        request.setType(SettlementType.CUSTOMER);
        request.setFromDate("2024-12-01");
        request.setToDate("2024-12-31");

        boolean first = settlementService.closeOrCancelSettlement(request, "tester");
        assertTrue(first);
        assertEquals(1, settlementService.getSettlementStatus("202412", SettlementType.CUSTOMER));

        boolean second = settlementService.closeOrCancelSettlement(request, "tester");
        assertEquals(false, second);
        assertEquals(0, settlementService.getSettlementStatus("202412", SettlementType.CUSTOMER));
    }

    private int count(String sql) throws Exception {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void executeSql(String resourceName) throws Exception {
        String sql = readResource(resourceName);
        try (Statement st = connection.createStatement()) {
            for (String statement : sql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    st.execute(trimmed);
                }
            }
        }
    }

    private String readResource(String name) throws IOException {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(name)) {
            if (is == null) {
                throw new IOException("Resource not found: " + name);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static class H2SettlementDao implements SettlementDao {
        private final Connection connection;

        H2SettlementDao(Connection connection) {
            this.connection = connection;
        }

        @Override
        public void beginTransaction() throws Exception {
            connection.setAutoCommit(false);
        }

        @Override
        public void commit() throws Exception {
            connection.commit();
            connection.setAutoCommit(true);
        }

        @Override
        public void rollback() throws Exception {
            connection.rollback();
            connection.setAutoCommit(true);
        }

        @Override
        public void endTransaction() {
            // no-op for direct JDBC test DAO
        }

        @Override
        public int getSettlementStatus(Map<String, Object> params) throws Exception {
            String sql = "SELECT COUNT(1) FROM settlement_cutoff_history WHERE yymm=? AND type=?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, (String) params.get("yymm"));
                ps.setString(2, (String) params.get("type"));
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return rs.getInt(1);
                }
            }
        }

        @Override
        public int getAdjustmentStatusByCustomer(Map<String, Object> params) throws Exception {
            String sql = "SELECT COUNT(1) FROM settlement_adjustment WHERE yymm=? AND type=? AND customer_id=?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, (String) params.get("yymm"));
                ps.setString(2, (String) params.get("type"));
                ps.setString(3, (String) params.get("customer_id"));
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return rs.getInt(1);
                }
            }
        }

        @Override
        public List<Map<String, Object>> getClosedSettlementStats(Map<String, Object> params) throws Exception {
            String sql = "SELECT yymm, type, standard_amt FROM settlement_monthly_snapshot WHERE yymm=? AND type=?";
            return querySimpleRows(sql, (String) params.get("yymm"), (String) params.get("type"));
        }

        @Override
        public List<Map<String, Object>> getRealtimeSettlementStats(Map<String, Object> params) throws Exception {
            String sql = "SELECT yymm, type, customer_id, qty, amount FROM settlement_realtime_view "
                    + "WHERE type=? AND billing_date BETWEEN ? AND ?";
            return querySimpleRows(sql,
                    (String) params.get("type"),
                    (String) params.get("paramfromDate"),
                    (String) params.get("paramtoDate"));
        }

        @Override
        public void insertSettlementRecord(Map<String, Object> params) throws Exception {
            String sql = "INSERT INTO settlement_monthly_snapshot ("
                    + "yymm, type, standard_amt, standard_delivery_amt, reference_table, readtypecd_mng, readtypecd_nor, code1, code2, created_by"
                    + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, (String) params.get("yymm"));
                ps.setString(2, (String) params.get("type"));
                ps.setInt(3, (Integer) params.get("standard_amt"));
                ps.setInt(4, (Integer) params.get("standard_delivery_amt"));
                ps.setString(5, (String) params.get("referenceTable"));
                ps.setString(6, (String) params.get("readtypecd_mng"));
                ps.setString(7, (String) params.get("readtypecd_nor"));
                ps.setString(8, (String) params.get("code1"));
                ps.setString(9, (String) params.get("code2"));
                ps.setString(10, (String) params.get("insertId"));
                ps.executeUpdate();
            }
        }

        @Override
        public void insertSettlementCutoffRecord(Map<String, Object> params) throws Exception {
            String sql = "INSERT INTO settlement_cutoff_history (yymm, type, from_date, to_date, created_by) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, (String) params.get("yymm"));
                ps.setString(2, (String) params.get("type"));
                ps.setString(3, (String) params.get("paramfromDate"));
                ps.setString(4, (String) params.get("paramtoDate"));
                ps.setString(5, (String) params.get("insertId"));
                ps.executeUpdate();
            }
        }

        @Override
        public void deleteSettlementRecord(Map<String, Object> params) throws Exception {
            String sql = "DELETE FROM settlement_monthly_snapshot WHERE yymm=? AND type=?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, (String) params.get("yymm"));
                ps.setString(2, (String) params.get("type"));
                ps.executeUpdate();
            }
        }

        @Override
        public void deleteSettlementCutoffRecord(Map<String, Object> params) throws Exception {
            String sql = "DELETE FROM settlement_cutoff_history WHERE yymm=? AND type=?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, (String) params.get("yymm"));
                ps.setString(2, (String) params.get("type"));
                ps.executeUpdate();
            }
        }

        @Override
        public void insertAdjustmentRecord(Map<String, Object> params) throws Exception {
            String sql = "INSERT INTO settlement_adjustment "
                    + "(yymm, type, customer_id, adjust_qty, adjust_amt, adjust_delivery, description, created_by) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, (String) params.get("yymm"));
                ps.setString(2, (String) params.get("type"));
                ps.setString(3, (String) params.get("customer_id"));
                ps.setInt(4, ((Number) params.get("adQty")).intValue());
                ps.setInt(5, ((Number) params.get("adAmt")).intValue());
                ps.setInt(6, ((Number) params.get("adjustDeliv")).intValue());
                ps.setString(7, (String) params.get("description"));
                ps.setString(8, (String) params.get("loginId"));
                ps.executeUpdate();
            }
        }

        @Override
        public void deleteAdjustmentRecord(Map<String, Object> params) throws Exception {
            String sql = "DELETE FROM settlement_adjustment WHERE yymm=? AND type=? AND customer_id=?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, (String) params.get("yymm"));
                ps.setString(2, (String) params.get("type"));
                ps.setString(3, (String) params.get("customer_id"));
                ps.executeUpdate();
            }
        }

        private List<Map<String, Object>> querySimpleRows(String sql, String... args) throws Exception {
            List<Map<String, Object>> rows = new ArrayList<>();
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                for (int i = 0; i < args.length; i++) {
                    ps.setString(i + 1, args[i]);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    int colCount = rs.getMetaData().getColumnCount();
                    while (rs.next()) {
                        Map<String, Object> row = new java.util.HashMap<>();
                        for (int i = 1; i <= colCount; i++) {
                            row.put(rs.getMetaData().getColumnLabel(i), rs.getObject(i));
                        }
                        rows.add(row);
                    }
                }
            }
            return rows;
        }
    }
}
