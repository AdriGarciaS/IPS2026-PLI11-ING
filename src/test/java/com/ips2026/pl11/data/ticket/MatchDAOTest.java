package com.ips2026.pl11.data.ticket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ips2026.pl11.data.ConexionBD;
import com.ips2026.pl11.model.matches.MatchCSV;

public class MatchDAOTest {

    private MatchDAO matchDAO;

    @BeforeEach
    public void setUp() throws SQLException {
        matchDAO = new MatchDAO();

        try (Connection conn = ConexionBD.obtenerConexion();
             Statement stmt = conn.createStatement()) {

            stmt.execute("DROP TABLE IF EXISTS interviews;");
            stmt.execute("DROP TABLE IF EXISTS interview_slots;");
            stmt.execute("DROP TABLE IF EXISTS gardening_session;");
            stmt.execute("DROP TABLE IF EXISTS FACILITY_RESERVATION;");
            stmt.execute("DROP TABLE IF EXISTS trainings;");
            stmt.execute("DROP TABLE IF EXISTS matches;");
            stmt.execute("DROP TABLE IF EXISTS employees;");
            stmt.execute("DROP TABLE IF EXISTS TEAM;");
            stmt.execute("DROP TABLE IF EXISTS FACILITY;");

            stmt.execute("CREATE TABLE IF NOT EXISTS FACILITY (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE);");
            stmt.execute("CREATE TABLE IF NOT EXISTS TEAM (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE);");
            stmt.execute("CREATE TABLE IF NOT EXISTS employees (id INTEGER PRIMARY KEY AUTOINCREMENT, first_name TEXT, last_name TEXT);");
            stmt.execute("CREATE TABLE IF NOT EXISTS matches (id INTEGER PRIMARY KEY AUTOINCREMENT, team_id INTEGER, match_date TEXT, start_time TEXT, end_time TEXT, rival TEXT, is_home INTEGER, is_special_match INTEGER DEFAULT 0, facility_id INTEGER);");
            stmt.execute("CREATE TABLE IF NOT EXISTS trainings (id INTEGER PRIMARY KEY AUTOINCREMENT, facility_id INTEGER NOT NULL, training_date TEXT NOT NULL, start_time TEXT NOT NULL, end_time TEXT NOT NULL, coach_id INTEGER NOT NULL);");
            stmt.execute("CREATE TABLE IF NOT EXISTS FACILITY_RESERVATION (id INTEGER PRIMARY KEY AUTOINCREMENT, facility_id INTEGER, holder_name TEXT, reservation_date TEXT, start_time TEXT, end_time TEXT);");
            stmt.execute("CREATE TABLE IF NOT EXISTS gardening_session (id INTEGER PRIMARY KEY AUTOINCREMENT, facility_id INTEGER, date TEXT, start_time TEXT, end_time TEXT, type TEXT);");
            stmt.execute("CREATE TABLE IF NOT EXISTS interview_slots (id INTEGER PRIMARY KEY AUTOINCREMENT, player_id INTEGER, coach_id INTEGER, slot_date TEXT, start_time TEXT, end_time TEXT, status TEXT DEFAULT 'AVAILABLE', media_name TEXT);");
            stmt.execute("CREATE TABLE IF NOT EXISTS interviews (id INTEGER PRIMARY KEY AUTOINCREMENT, slot_id INTEGER UNIQUE, player_id INTEGER, interviewer_name TEXT, media_outlet TEXT);");

            stmt.execute("INSERT OR IGNORE INTO FACILITY (id, name) VALUES (1, 'Main Pitch');");
            stmt.execute("INSERT OR IGNORE INTO TEAM (id, name) VALUES (1, 'First Team');");
            stmt.execute("INSERT OR IGNORE INTO employees (id, first_name, last_name) VALUES (1, 'Pedri', 'González');");
            stmt.execute("INSERT OR IGNORE INTO employees (id, first_name, last_name) VALUES (2, 'Hansi', 'Flick');");
        }
    }

    @AfterEach
    public void tearDown() throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM matches;");
            stmt.execute("DELETE FROM trainings;");
            stmt.execute("DELETE FROM FACILITY_RESERVATION;");
            stmt.execute("DELETE FROM gardening_session;");
            stmt.execute("DELETE FROM interviews;");
            stmt.execute("DELETE FROM interview_slots;");
        }
    }

    @Test
    @DisplayName("US 35775: Schedule home match creates row in matches table")
    void testCreateHomeMatch_Success() throws SQLException {
        int matchId = matchDAO.createHomeMatchWithConflictsCleared(1, "Sevilla FC", "2026-11-25", "18:00", "20:00", false, 1);
        assertTrue(matchId > 0);
    }

    @Test
    @DisplayName("US 35775: Cannot schedule home match if official team training overlaps")
    void testCreateHomeMatch_TrainingConflict_ThrowsException() throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO trainings (facility_id, training_date, start_time, end_time, coach_id) VALUES (1, '2026-11-25', '17:30', '19:30', 2)")) {
            stmt.executeUpdate();
        }

        assertThrows(IllegalStateException.class, () -> {
            matchDAO.createHomeMatchWithConflictsCleared(1, "Sevilla FC", "2026-11-25", "18:00", "20:00", false, 1);
        });
    }

    @Test
    @DisplayName("US 35775: Cannot schedule home match if another match overlaps in same facility")
    void testCreateHomeMatch_MatchConflict_ThrowsException() throws SQLException {
        matchDAO.createHomeMatchWithConflictsCleared(1, "Sevilla FC", "2026-11-25", "18:00", "20:00", false, 1);

        assertThrows(IllegalStateException.class, () -> {
            matchDAO.createHomeMatchWithConflictsCleared(1, "Real Betis", "2026-11-25", "19:00", "21:00", false, 1);
        });
    }

    @Test
    @DisplayName("US 35775: getActivitiesForDay returns daily schedule including trainings and interviews")
    void testGetActivitiesForDay_LoadsInterviewsAndTrainings() throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO trainings (facility_id, training_date, start_time, end_time, coach_id) VALUES (1, '2026-11-25', '10:00', '11:30', 2)")) {
                stmt.executeUpdate();
            }
            try (PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO interview_slots (id, player_id, coach_id, slot_date, start_time, end_time, status) VALUES (5, 1, 2, '2026-11-25', '12:00', '12:30', 'ASSIGNED')")) {
                stmt.executeUpdate();
            }
            try (PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO interviews (slot_id, player_id, interviewer_name, media_outlet) VALUES (5, 1, 'Reporter', 'Marca')")) {
                stmt.executeUpdate();
            }
        }

        List<Object[]> activities = matchDAO.getActivitiesForDay(1, "2026-11-25");

        assertNotNull(activities);
        assertFalse(activities.isEmpty(), "Activities list should contain the inserted training and interview");
        assertTrue(activities.size() >= 1);
    }
    
    @Test
    @DisplayName("Bulk Import: Inserts valid matches and automatically clears concurrent activities")
    void testInsertBatchMatches_SuccessAndAutomaticActivityDeletion() throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion()) {           
            try (PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO FACILITY_RESERVATION (facility_id, holder_name, reservation_date, start_time, end_time) VALUES (1, 'Test User', '2026-11-28', '18:00', '20:00')")) {
                stmt.executeUpdate();
            }
            
            try (PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO gardening_session (facility_id, date, start_time, end_time, type) VALUES (1, '2026-11-28', '18:00', '20:00', 'Mowing')")) {
                stmt.executeUpdate();
            }
            
            try (PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO interview_slots (id, player_id, coach_id, slot_date, start_time, end_time, status) VALUES (10, 1, 2, '2026-11-28', '18:00', '20:00', 'ASSIGNED')")) {
                stmt.executeUpdate();
            }
            try (PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO interviews (slot_id, player_id, interviewer_name, media_outlet) VALUES (10, 1, 'Journalist', 'AS')")) {
                stmt.executeUpdate();
            }
        }

        MatchCSV matchCSV = new MatchCSV(1, "2026-11-28", LocalTime.of(18, 0), LocalTime.of(20, 0), "Rayo Vallecano", true, false, 1);

        // Act
        int inserted = matchDAO.insertBatchMatches(Arrays.asList(matchCSV));

        // Assert
        assertEquals(1, inserted, "Match should be successfully imported");

        try (Connection conn = ConexionBD.obtenerConexion()) {
            try (Statement stmt = conn.createStatement()) {
                ResultSet rsRes = stmt.executeQuery("SELECT COUNT(*) FROM FACILITY_RESERVATION");
                rsRes.next();
                assertEquals(0, rsRes.getInt(1), "Facility reservation should be cleared");

                ResultSet rsGard = stmt.executeQuery("SELECT COUNT(*) FROM gardening_session");
                rsGard.next();
                assertEquals(0, rsGard.getInt(1), "Gardening session should be cleared");

                ResultSet rsInt = stmt.executeQuery("SELECT COUNT(*) FROM interviews");
                rsInt.next();
                assertEquals(0, rsInt.getInt(1), "Interviews should be cleared");
            }
        }
    }

    @Test
    @DisplayName("Bulk Import: Blocks batch import when scheduling conflict exists with training")
    void testInsertBatchMatches_BlocksOnTrainingConflict() throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO trainings (facility_id, training_date, start_time, end_time, coach_id) VALUES (1, '2026-11-30', '10:00', '12:00', 2)")) {
            stmt.executeUpdate();
        }

        MatchCSV conflictingMatch = new MatchCSV(1, "2026-11-30", LocalTime.of(10, 0), LocalTime.of(12, 0), "Valencia CF", true, false, 1);

        // Act
        int inserted = matchDAO.insertBatchMatches(Arrays.asList(conflictingMatch));

        // Assert
        assertEquals(0, inserted, "Conflicting match must be blocked and 0 matches imported");
    }
    
    @Test
    @DisplayName("getHomeMatches returns home matches ordered by date and start time")
    void testGetHomeMatches_OrderedAndFilteredByHome() throws SQLException {
        matchDAO.createHomeMatchWithConflictsCleared(1, "Late Rival", "2026-11-26", "16:00", "18:00", true, 1);
        matchDAO.createHomeMatchWithConflictsCleared(1, "Early Rival", "2026-11-25", "12:00", "14:00", false, 1);

        // Away match (is_home = 0) should not appear in getHomeMatches()
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO matches (team_id, match_date, start_time, end_time, rival, is_home, is_special_match, facility_id) VALUES (1, '2026-11-24', '18:00', '20:00', 'Away Rival', 0, 0, NULL)")) {
            stmt.executeUpdate();
        }

        List<com.ips2026.pl11.model.ticket.HomeMatch> homeMatches = matchDAO.getHomeMatches();

        assertEquals(2, homeMatches.size());
        assertEquals("Early Rival", homeMatches.get(0).getRival());
        assertEquals("First Team", homeMatches.get(0).getTeamName());
        assertFalse(homeMatches.get(0).isSpecialMatch());

        assertEquals("Late Rival", homeMatches.get(1).getRival());
        assertTrue(homeMatches.get(1).isSpecialMatch());
    }

    @Test
    @DisplayName("getMatchById returns HomeMatch when found and null when missing")
    void testGetMatchById() throws SQLException {
        int createdId = matchDAO.createHomeMatchWithConflictsCleared(1, "Getafe CF", "2026-11-27", "19:00", "21:00", true, 1);

        com.ips2026.pl11.model.ticket.HomeMatch found = matchDAO.getMatchById(createdId);
        assertNotNull(found);
        assertEquals(createdId, found.getId());
        assertEquals("Getafe CF", found.getRival());
        assertEquals("First Team", found.getTeamName());
        assertTrue(found.isSpecialMatch());

        org.junit.jupiter.api.Assertions.assertNull(matchDAO.getMatchById(999999));
    }

    @Test
    @DisplayName("findMatchById returns Optional with Match when present and empty when absent")
    void testFindMatchById() throws SQLException {
        int createdId = matchDAO.createHomeMatchWithConflictsCleared(1, "Osasuna", "2026-11-29", "14:00", "16:00", false, 1);

        java.util.Optional<com.ips2026.pl11.model.matches.Match> found = matchDAO.findMatchById(createdId);
        assertTrue(found.isPresent());
        assertEquals("Osasuna", found.get().getRival());
        assertEquals(LocalTime.of(14, 0), found.get().getStartTime());
        assertEquals(LocalTime.of(16, 0), found.get().getEndTime());

        assertTrue(matchDAO.findMatchById(999999).isEmpty());
    }

    @Test
    @DisplayName("findMatchesByPlayer returns matches for player role and ignores non-players")
    void testFindMatchesByPlayer() throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS team_member (team_id INTEGER, employee_id INTEGER, role TEXT);");
            stmt.execute("INSERT INTO team_member (team_id, employee_id, role) VALUES (1, 1, 'PLAYER');");
            stmt.execute("INSERT INTO team_member (team_id, employee_id, role) VALUES (1, 2, 'STAFF');");
        }

        matchDAO.createHomeMatchWithConflictsCleared(1, "Celta Vigo", "2026-12-01", "17:00", "19:00", false, 1);

        assertEquals(1, matchDAO.findMatchesByPlayer(1).size());
        assertEquals("Celta Vigo", matchDAO.findMatchesByPlayer(1).get(0).getRival());
        assertTrue(matchDAO.findMatchesByPlayer(2).isEmpty());
    }

    @Test
    @DisplayName("hasConflict detects overlaps with matches and trainings and handles null times")
    void testHasConflict() throws SQLException {
        assertFalse(matchDAO.hasConflict(1, "2026-12-05", null, LocalTime.of(18, 0)));
        assertFalse(matchDAO.hasConflict(1, "2026-12-05", LocalTime.of(16, 0), null));
        assertFalse(matchDAO.hasConflict(1, "2026-12-05", LocalTime.of(16, 0), LocalTime.of(18, 0)));

        matchDAO.createHomeMatchWithConflictsCleared(1, "Mallorca", "2026-12-05", "16:00", "18:00", false, 1);
        assertTrue(matchDAO.hasConflict(1, "2026-12-05", LocalTime.of(17, 0), LocalTime.of(19, 0)));
        assertFalse(matchDAO.hasConflict(1, "2026-12-05", LocalTime.of(18, 0), LocalTime.of(20, 0)));
    }

    @Test
    @DisplayName("insertBatchMatchesWithReport logs [OK], [WARN] for lower-priority overlaps and [BLOCKED]")
    void testInsertBatchMatchesWithReport() throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO FACILITY_RESERVATION (facility_id, holder_name, reservation_date, start_time, end_time) VALUES (1, 'Padel Club', '2026-12-10', '18:00', '20:00');");
            stmt.execute("INSERT INTO trainings (facility_id, training_date, start_time, end_time, coach_id) VALUES (1, '2026-12-11', '18:00', '20:00', 2);");
        }

        MatchCSV cleanMatch = new MatchCSV(1, "2026-12-09", LocalTime.of(18, 0), LocalTime.of(20, 0), "Alaves", true, false, 1);
        MatchCSV warnMatch = new MatchCSV(1, "2026-12-10", LocalTime.of(18, 0), LocalTime.of(20, 0), "Las Palmas", true, false, 1);
        MatchCSV blockedMatch = new MatchCSV(1, "2026-12-11", LocalTime.of(18, 0), LocalTime.of(20, 0), "Girona FC", true, false, 1);

        MatchDAO.BatchImportResult report = matchDAO.insertBatchMatchesWithReport(
                Arrays.asList(cleanMatch, warnMatch, blockedMatch));

        assertEquals(2, report.insertedCount());
        assertEquals(3, report.logLines().size());
        assertTrue(report.logLines().get(0).startsWith("[OK]"));
        assertTrue(report.logLines().get(1).startsWith("[WARN]"));
        assertTrue(report.logLines().get(2).startsWith("[BLOCKED]"));
    }
}