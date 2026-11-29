package com.ips2026.pl11.data.financialreports;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ips2026.pl11.data.ConexionBD;
import com.ips2026.pl11.data.financialreports.FinancialReportDAO.BucketComparison;
import com.ips2026.pl11.data.financialreports.FinancialReportDAO.IncomeReportData;
import com.ips2026.pl11.data.financialreports.FinancialReportDAO.IncomesVsOutcomesData;

class FinancialReportDAOTest {

    private FinancialReportDAO dao;

    @BeforeEach
    void setUp() throws Exception {
        dao = new FinancialReportDAO();
        ensureTablesAndColumnsExist();
        cleanTestData();
        insertTestData();
    }

    @AfterEach
    void tearDown() throws Exception {
        cleanTestData();
    }

    // Ensure required tables and columns exist on the database
    private void ensureTablesAndColumnsExist() throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion();
             Statement st = conn.createStatement()) {

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS employees (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    first_name TEXT NOT NULL DEFAULT '',
                    last_name TEXT NOT NULL DEFAULT '',
                    national_id TEXT NOT NULL DEFAULT '',
                    birth_date TEXT NOT NULL DEFAULT '1990-01-01',
                    phone_number TEXT NOT NULL DEFAULT '',
                    category TEXT NOT NULL DEFAULT 'NON_SPORTS',
                    position TEXT NOT NULL DEFAULT 'Staff',
                    gross_annual_salary REAL NOT NULL DEFAULT 0.0,
                    gender TEXT NOT NULL DEFAULT 'MALE'
                )
            """);
            ensureColumnExists(conn, "employees", "gross_annual_salary",
                    "REAL NOT NULL DEFAULT 0.0");

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS MERCHANDISING (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL,
                    available_units INTEGER NOT NULL CHECK (available_units >= 0),
                    price REAL NOT NULL CHECK (price >= 0)
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS MERCHANDISING_SALE (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    sale_number INTEGER NOT NULL,
                    merch_id INTEGER NOT NULL REFERENCES MERCHANDISING (id),
                    units_sold INTEGER NOT NULL CHECK (units_sold > 0),
                    total_price REAL NOT NULL CHECK (total_price >= 0),
                    sale_date TEXT NOT NULL
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS FACILITY (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS FACILITY_RESERVATION (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    facility_id INTEGER NOT NULL REFERENCES FACILITY (id),
                    holder_name TEXT NOT NULL,
                    total_price REAL NOT NULL CHECK (total_price >= 0),
                    created_at TEXT NOT NULL
                )
            """);
            ensureColumnExists(conn, "FACILITY_RESERVATION", "holder_name",
                    "TEXT NOT NULL DEFAULT 'Test Holder'");
            ensureColumnExists(conn, "FACILITY_RESERVATION", "total_price",
                    "REAL NOT NULL DEFAULT 0.0");
            ensureColumnExists(conn, "FACILITY_RESERVATION", "created_at",
                    "TEXT NOT NULL DEFAULT '2026-01-01 00:00:00'");

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS matches (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    team_id INTEGER,
                    match_date TEXT NOT NULL,
                    start_time TEXT NOT NULL,
                    end_time TEXT NOT NULL,
                    rival TEXT,
                    is_home INTEGER NOT NULL CHECK (is_home IN (0, 1)),
                    is_special_match INTEGER DEFAULT 0 CHECK (is_special_match IN (0, 1)),
                    facility_id INTEGER
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS MATCH_TICKET (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    purchase_number INTEGER NOT NULL,
                    match_id INTEGER NOT NULL REFERENCES matches(id),
                    grandstand TEXT NOT NULL CHECK (grandstand IN ('A', 'B', 'C', 'D')),
                    section TEXT NOT NULL CHECK (section IN ('A', 'B', 'C', 'D', 'E', 'F')),
                    row_num INTEGER NOT NULL CHECK (row_num BETWEEN 1 AND 10),
                    seat_num INTEGER NOT NULL CHECK (seat_num BETWEEN 1 AND 15),
                    price REAL NOT NULL DEFAULT 30.0,
                    created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                    UNIQUE (match_id, grandstand, section, row_num, seat_num)
                )
            """);
            ensureColumnExists(conn, "MATCH_TICKET", "created_at",
                    "TEXT NOT NULL DEFAULT '2026-01-01 00:00:00'");

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS SEASON_TICKET (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    season TEXT NOT NULL,
                    holder_name TEXT NOT NULL,
                    price REAL NOT NULL CHECK (price > 0),
                    created_at TEXT NOT NULL
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS SEASON_PASS (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    fan_id INTEGER NOT NULL,
                    team_id INTEGER NOT NULL,
                    grandstand TEXT NOT NULL CHECK (grandstand IN ('A', 'B', 'C', 'D')),
                    section TEXT NOT NULL CHECK (section IN ('A', 'B', 'C', 'D', 'E', 'F')),
                    row_num INTEGER NOT NULL CHECK (row_num BETWEEN 1 AND 10),
                    seat_num INTEGER NOT NULL CHECK (seat_num BETWEEN 1 AND 15),
                    age_category TEXT NOT NULL CHECK (age_category IN ('Adults', 'Seniors', 'Children', 'Under 26')),
                    price REAL NOT NULL,
                    start_date TEXT NOT NULL,
                    end_date TEXT NOT NULL,
                    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
            """);
            ensureColumnExists(conn, "SEASON_PASS", "created_at",
                    "TEXT NOT NULL DEFAULT '2026-01-01 00:00:00'");

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS SHARE_CAMPAIGN (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE COLLATE NOCASE,
                    nominal_price REAL NOT NULL CHECK (nominal_price > 0),
                    total_shares INTEGER NOT NULL CHECK (total_shares > 0),
                    status TEXT NOT NULL DEFAULT 'INACTIVE'
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS SHARE_HOLDING (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    shareholder_id INTEGER,
                    campaign_id INTEGER NOT NULL REFERENCES SHARE_CAMPAIGN (id),
                    purchase_date TEXT NOT NULL,
                    purchase_price REAL NOT NULL CHECK (purchase_price > 0)
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS SHARE (
                    id INTEGER PRIMARY KEY,
                    holding_id INTEGER NOT NULL REFERENCES SHARE_HOLDING (id)
                )
            """);
        }
    }

    // Add missing column if an older DB file already had the table without it
    private void ensureColumnExists(Connection conn, String table, String column, String definition) throws SQLException {
        if (!getTableColumns(conn, table).contains(column.toLowerCase())) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            }
        }
    }

    // Inspect actual column names of a table in SQLite
    private Set<String> getTableColumns(Connection conn, String table) throws SQLException {
        Set<String> cols = new HashSet<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rs.next()) {
                cols.add(rs.getString("name").toLowerCase());
            }
        }
        return cols;
    }

    // Insert into FACILITY_RESERVATION adapting to whichever columns exist in the table
    private void insertFacilityReservationTestRow(Connection conn) throws SQLException {
        Set<String> cols = getTableColumns(conn, "FACILITY_RESERVATION");
        List<String> insertCols = new ArrayList<>();
        List<String> insertVals = new ArrayList<>();

        insertCols.add("id");
        insertVals.add("99991");

        insertCols.add("facility_id");
        insertVals.add("99991");

        if (cols.contains("holder_name")) {
            insertCols.add("holder_name");
            insertVals.add("'Club Padel Test'");
        }
        if (cols.contains("card_number")) {
            insertCols.add("card_number");
            insertVals.add("'**** **** **** 1111'");
        }
        if (cols.contains("reservation_date")) {
            insertCols.add("reservation_date");
            insertVals.add("'2026-05-22'");
        }
        if (cols.contains("start_time")) {
            insertCols.add("start_time");
            insertVals.add("'09:00'");
        }
        if (cols.contains("end_time")) {
            insertCols.add("end_time");
            insertVals.add("'11:00'");
        }
        if (cols.contains("hours")) {
            insertCols.add("hours");
            insertVals.add("2");
        }
        if (cols.contains("total_price")) {
            insertCols.add("total_price");
            insertVals.add("80.00");
        }
        if (cols.contains("created_at")) {
            insertCols.add("created_at");
            insertVals.add("'2026-05-22 09:15:00'");
        }

        String sql = "INSERT INTO FACILITY_RESERVATION (" + String.join(", ", insertCols)
                + ") VALUES (" + String.join(", ", insertVals) + ")";
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    private void cleanTestData() throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion();
             Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM SHARE WHERE id IN (99991, 99992, 99993)");
            st.executeUpdate("DELETE FROM SHARE_HOLDING WHERE id = 99991");
            st.executeUpdate("DELETE FROM SHARE_CAMPAIGN WHERE id = 99991");
            st.executeUpdate("DELETE FROM FACILITY_RESERVATION WHERE id = 99991");
            st.executeUpdate("DELETE FROM FACILITY WHERE id = 99991");
            st.executeUpdate("DELETE FROM SEASON_PASS WHERE id = 99991");
            st.executeUpdate("DELETE FROM SEASON_TICKET WHERE id = 99991");
            st.executeUpdate("DELETE FROM MATCH_TICKET WHERE id = 99991");
            st.executeUpdate("DELETE FROM matches WHERE id = 99991");
            st.executeUpdate("DELETE FROM MERCHANDISING_SALE WHERE id IN (99991, 99992)");
            st.executeUpdate("DELETE FROM MERCHANDISING WHERE id = 99991");
        }
    }

    private void insertTestData() throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion();
             Statement st = conn.createStatement()) {

            // 1. Merchandising product & sales (May inside range: 50.00; April outside range: 500.00)
            st.executeUpdate("""
                INSERT INTO MERCHANDISING (id, name, type, available_units, price)
                VALUES (99991, 'Test Scarf', 'APPAREL', 50, 25.00)
            """);
            st.executeUpdate("""
                INSERT INTO MERCHANDISING_SALE (id, sale_number, merch_id, units_sold, total_price, sale_date)
                VALUES (99991, 99991, 99991, 2, 50.00, '2026-05-10 12:00:00')
            """);
            st.executeUpdate("""
                INSERT INTO MERCHANDISING_SALE (id, sale_number, merch_id, units_sold, total_price, sale_date)
                VALUES (99992, 99992, 99991, 20, 500.00, '2026-04-01 12:00:00')
            """);

            // 2. Match & match ticket (May 12: 30.00)
            st.executeUpdate("""
                INSERT INTO matches (id, team_id, match_date, start_time, end_time, rival, is_home, is_special_match, facility_id)
                VALUES (99991, 1, '2026-05-12', '18:00', '20:00', 'Test Rival FC', 1, 0, NULL)
            """);
            st.executeUpdate("""
                INSERT INTO MATCH_TICKET (id, purchase_number, match_id, grandstand, section, row_num, seat_num, price, created_at)
                VALUES (99991, 99991, 99991, 'A', 'A', 1, 1, 30.00, '2026-05-12 18:30:00')
            """);

            // 3. Season ticket (May 15: 200.00)
            st.executeUpdate("""
                INSERT INTO SEASON_TICKET (id, season, holder_name, price, created_at)
                VALUES (99991, '2025/26', 'Test Holder', 200.00, '2026-05-15 10:00:00')
            """);

            // 4. Season pass (May 20: 120.00)
            st.executeUpdate("""
                INSERT INTO SEASON_PASS (id, fan_id, team_id, grandstand, section, row_num, seat_num, age_category, price, start_date, end_date, created_at)
                VALUES (99991, 1, 1, 'A', 'B', 4, 12, 'Adults', 120.00, '2026-05-20', '2027-05-20', '2026-05-20 10:00:00')
            """);

            // 5. Facility & facility reservation (May 22: 80.00)
            st.executeUpdate("""
                INSERT INTO FACILITY (id, name)
                VALUES (99991, 'Test Court 99991')
            """);
            insertFacilityReservationTestRow(conn);

            // 6. Share campaign purchase (May 25: 3 shares * 25.00 = 75.00)
            st.executeUpdate("""
                INSERT INTO SHARE_CAMPAIGN (id, name, nominal_price, total_shares, status)
                VALUES (99991, 'Test Campaign', 25.00, 100, 'PHASE_1')
            """);
            st.executeUpdate("""
                INSERT INTO SHARE_HOLDING (id, shareholder_id, campaign_id, purchase_date, purchase_price)
                VALUES (99991, NULL, 99991, '2026-05-25 16:00:00', 25.00)
            """);
            st.executeUpdate("""
                INSERT INTO SHARE (id, holding_id)
                VALUES (99991, 99991), (99992, 99991), (99993, 99991)
            """);
        }
    }

    @Test
    void getIncomesReport_shouldAggregateAllSixSourcesWithinDateRange() {
        LocalDate from = LocalDate.of(2026, 5, 1);
        LocalDate to = LocalDate.of(2026, 5, 31);

        IncomeReportData report = dao.getIncomesReport(from, to);

        // 50 + 30 + 200 + 120 + 80 + 75 = 555.00
        assertEquals(0, new BigDecimal("555.00").compareTo(report.totalIncome()));
        assertEquals(6, report.transactions().size());

        assertEquals(0, new BigDecimal("50.00").compareTo(report.breakdownByCategory().get("MERCHANDISING")));
        assertEquals(0, new BigDecimal("30.00").compareTo(report.breakdownByCategory().get("MATCH TICKETS")));
        assertEquals(0, new BigDecimal("200.00").compareTo(report.breakdownByCategory().get("SEASON TICKETS")));
        assertEquals(0, new BigDecimal("120.00").compareTo(report.breakdownByCategory().get("SEASON PASSES")));
        assertEquals(0, new BigDecimal("80.00").compareTo(report.breakdownByCategory().get("FACILITY RESERVATIONS")));
        assertEquals(0, new BigDecimal("75.00").compareTo(report.breakdownByCategory().get("SHARE CAMPAIGN")));

        // Ordered by tx_date DESC: share purchase on 2026-05-25 should appear first
        assertEquals("2026-05-25", report.transactions().get(0).date());
        assertEquals("SHARE CAMPAIGN", report.transactions().get(0).category());
        assertTrue(report.transactions().get(0).description().contains("Test Campaign"));
        assertTrue(report.transactions().get(0).description().contains("3 shares"));
    }

    @Test
    void getIncomesReport_shouldReturnEmptyReportWhenNoRecordsInRange() {
        IncomeReportData report = dao.getIncomesReport(
                LocalDate.of(2020, 1, 1),
                LocalDate.of(2020, 1, 31)
        );

        assertEquals(0, BigDecimal.ZERO.compareTo(report.totalIncome()));
        assertTrue(report.transactions().isEmpty());
        assertTrue(report.breakdownByCategory().isEmpty());
    }

    @Test
    void getIncomesVsOutcomesReport_monthlyShouldComputeBucketsAndNetBalance() {
        LocalDate from = LocalDate.of(2026, 5, 1);
        LocalDate to = LocalDate.of(2026, 5, 10);

        IncomesVsOutcomesData data = dao.getIncomesVsOutcomesReport(from, to, "MONTHLY");

        // In May 1..10 only the merchandising sale on day 10 (50.00) is included
        assertEquals(0, new BigDecimal("50.00").compareTo(data.totalIncome()));
        assertEquals(0, data.totalIncome().subtract(data.totalOutcome()).compareTo(data.netBalance()));

        // 4 week buckets for May 1..10
        assertEquals(4, data.buckets().size());
        assertEquals("Week 1", data.buckets().get(0).label());
        assertEquals(0, BigDecimal.ZERO.compareTo(data.buckets().get(0).income()));

        // Day 10 falls into Week 2 ((10 - 1) / 7 + 1 = 2)
        BucketComparison week2 = data.buckets().get(1);
        assertEquals("Week 2", week2.label());
        assertEquals(0, new BigDecimal("50.00").compareTo(week2.income()));
    }

    @Test
    void getIncomesVsOutcomesReport_yearlyShouldBuildMonthBucketsInOrder() {
        LocalDate from = LocalDate.of(2026, 4, 1);
        LocalDate to = LocalDate.of(2026, 6, 30);

        IncomesVsOutcomesData data = dao.getIncomesVsOutcomesReport(from, to, "YEARLY");

        List<String> labels = data.buckets().stream().map(BucketComparison::label).toList();
        assertEquals(List.of("Apr", "May", "Jun"), labels);

        // April (500.00) + May (555.00) + June (0.00) = 1055.00
        assertEquals(0, new BigDecimal("1055.00").compareTo(data.totalIncome()));
    }

    @Test
    void getIncomesVsOutcomesReport_weeklyShouldBuildMonToSunBuckets() {
        // 2026-05-12 is Tuesday -> week runs from Monday 2026-05-11 to Sunday 2026-05-17
        LocalDate from = LocalDate.of(2026, 5, 11);
        LocalDate to = LocalDate.of(2026, 5, 17);

        IncomesVsOutcomesData data = dao.getIncomesVsOutcomesReport(from, to, "WEEKLY");

        List<String> labels = data.buckets().stream().map(BucketComparison::label).toList();
        assertEquals(List.of("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), labels);

        // Tuesday 2026-05-12 contains the 30.00 match ticket
        assertEquals(0, new BigDecimal("30.00").compareTo(data.buckets().get(1).income()));
    }
}