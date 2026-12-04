package com.paulo.nader.demo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DatabaseControllerTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @Mock
    private ResultSet results;

    @InjectMocks
    private DatabaseController databaseController;

    @BeforeEach
    void setUp() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
    }

    // --------------------------------------------------
    // getQueuedPrints()
    // --------------------------------------------------

    @Test
    void getQueuedPrints_ReturnsQueuedPrints() throws SQLException {

        when(connection.prepareStatement(
            "SELECT * FROM queued_prints ORDER BY queue_order;"
        )).thenReturn(statement);

        when(statement.executeQuery()).thenReturn(results);

        when(results.next()).thenReturn(true, true, false);

        // First print job
        when(results.getLong("id")).thenReturn(1L, 2L);
        when(results.getString("file_path"))
            .thenReturn("file1.gcode", "file2.gcode");
        when(results.getString("user_id"))
            .thenReturn("user1", "user2");
        when(results.getLong("est_print_time"))
            .thenReturn(120L, 240L);
        when(results.getInt("infill"))
            .thenReturn(20, 50);
        when(results.getBoolean("raft"))
            .thenReturn(true, false);
        when(results.getBoolean("supports"))
            .thenReturn(false, true);

        SLQueue<PrintJob> queue =
            databaseController.getQueuedPrints();

        assertNotNull(queue);
        assertEquals(2, queue.toList().size());

        PrintJob firstJob = queue.toList().get(0);
        PrintJob secondJob = queue.toList().get(1);

        assertEquals(1L, firstJob.getPrintId());
        assertEquals("file1.gcode", firstJob.getFilePath());
        assertEquals("user1", firstJob.getUserId());
        assertEquals(120L, firstJob.getEstimatedPrintTime());

        assertEquals(2L, secondJob.getPrintId());
        assertEquals("file2.gcode", secondJob.getFilePath());
        assertEquals("user2", secondJob.getUserId());
        assertEquals(240L, secondJob.getEstimatedPrintTime());

        verify(results, times(3)).next();
        verify(connection).close();
    }

    @Test
    void getQueuedPrints_ReturnsEmptyQueue() throws SQLException {

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        when(statement.executeQuery()).thenReturn(results);
        when(results.next()).thenReturn(false);

        SLQueue<PrintJob> queue =
            databaseController.getQueuedPrints();

        assertNotNull(queue);
        assertTrue(queue.toList().isEmpty());
    }

    @Test
    void getQueuedPrints_ThrowsSQLException() throws SQLException {

        when(dataSource.getConnection())
            .thenThrow(new SQLException("Database connection failed"));

        assertThrows(SQLException.class,
            () -> databaseController.getQueuedPrints());
    }

    // --------------------------------------------------
    // savePrintJob()
    // --------------------------------------------------

    @Test
    void savePrintJob_SavesSuccessfully() throws SQLException {

        PrintSettings settings = new PrintSettings(20, true, false);

        PrintJob job = new PrintJob(
            1L, "test.gcode", "user1", settings
        );

        job.setEstimatedPrintTime(120L);

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        databaseController.savePrintJob(job);

        verify(statement).setLong(1, 1L);
        verify(statement).setString(2, "test.gcode");
        verify(statement).setString(3, "user1");
        verify(statement).setInt(4, 20);
        verify(statement).setBoolean(5, true);
        verify(statement).setBoolean(6, false);
        verify(statement).setLong(7, 120L);

        verify(statement).executeUpdate();
        verify(connection).close();
    }

    @Test
    void savePrintJob_ThrowsSQLException() throws SQLException {

        PrintJob job = new PrintJob(
            1L, "test.gcode", "user1",
            new PrintSettings(20, true, false)
        );

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        when(statement.executeUpdate())
            .thenThrow(new SQLException("Insert failed"));

        assertThrows(SQLException.class,
            () -> databaseController.savePrintJob(job));
    }

    // --------------------------------------------------
    // removePrintJob()
    // --------------------------------------------------

    @Test
    void removePrintJob_RemovesSuccessfully() throws SQLException {

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        databaseController.removePrintJob(10L);

        verify(connection).prepareStatement(
            "DELETE FROM queued_prints WHERE id=?;"
        );

        verify(statement).setLong(1, 10L);
        verify(statement).executeUpdate();
        verify(connection).close();
    }

    @Test
    void removePrintJob_ThrowsSQLException() throws SQLException {

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        when(statement.executeUpdate())
            .thenThrow(new SQLException("Delete failed"));

        assertThrows(SQLException.class,
            () -> databaseController.removePrintJob(10L));
    }

    // --------------------------------------------------
    // savePrintQueue()
    // --------------------------------------------------

    @Test
    void savePrintQueue_SavesAllJobs() throws SQLException {

        PrintJob job1 = new PrintJob(
            1L, "first.gcode", "user1",
            new PrintSettings(20, true, false)
        );

        PrintJob job2 = new PrintJob(
            2L, "second.gcode", "user2",
            new PrintSettings(50, false, true)
        );

        job1.setEstimatedPrintTime(100L);
        job2.setEstimatedPrintTime(200L);

        PrintQueue queue = mock(PrintQueue.class);
        SLQueue<PrintJob> slQueue = mock(SLQueue.class);

        when(queue.getPrintQueue()).thenReturn(slQueue);
        when(slQueue.toList()).thenReturn(List.of(job1, job2));

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        databaseController.savePrintQueue(queue);

        verify(connection, times(2))
            .prepareStatement(anyString());

        verify(statement, times(2)).executeUpdate();

        verify(statement).setLong(1, 1L);
        verify(statement).setInt(2, 0);
        verify(statement).setString(3, "first.gcode");
        verify(statement).setString(4, "user1");
        verify(statement).setInt(5, 20);
        verify(statement).setBoolean(6, true);
        verify(statement).setBoolean(7, false);
        verify(statement).setLong(8, 100L);

        verify(statement).setLong(1, 2L);
        verify(statement).setInt(2, 1);
        verify(statement).setString(3, "second.gcode");
        verify(statement).setString(4, "user2");
        verify(statement).setInt(5, 50);
        verify(statement).setBoolean(6, false);
        verify(statement).setBoolean(7, true);
        verify(statement).setLong(8, 200L);
    }

    @Test
    void savePrintQueue_HandlesEmptyQueue() throws SQLException {

        PrintQueue queue = mock(PrintQueue.class);
        SLQueue<PrintJob> slQueue = mock(SLQueue.class);

        when(queue.getPrintQueue()).thenReturn(slQueue);
        when(slQueue.toList()).thenReturn(List.of());

        databaseController.savePrintQueue(queue);

        verify(connection, never()).prepareStatement(anyString());
    }

    @Test
    void savePrintQueue_ThrowsSQLException() throws SQLException {

        PrintJob job = new PrintJob(
            1L, "test.gcode", "user1",
            new PrintSettings(20, true, false)
        );

        PrintQueue queue = mock(PrintQueue.class);
        SLQueue<PrintJob> slQueue = mock(SLQueue.class);

        when(queue.getPrintQueue()).thenReturn(slQueue);
        when(slQueue.toList()).thenReturn(List.of(job));

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        when(statement.executeUpdate())
            .thenThrow(new SQLException("Queue save failed"));

        assertThrows(SQLException.class,
            () -> databaseController.savePrintQueue(queue));
    }

    // --------------------------------------------------
    // saveCompletedPrint()
    // --------------------------------------------------

    @Test
    void saveCompletedPrint_SavesSuccessfully() throws SQLException {

        PrintJob job = new PrintJob(
            1L,
            "completed.gcode",
            PrintStatus.COMPLETED,
            "user1",
            null
        );

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        databaseController.saveCompletedPrint(job);

        verify(statement).setLong(1, 1L);
        verify(statement).setString(2, "completed.gcode");
        verify(statement).setString(3, "COMPLETED");
        verify(statement).setString(4, "user1");

        verify(statement).executeUpdate();
        verify(connection).close();
    }

    @Test
    void saveCompletedPrint_ThrowsSQLException() throws SQLException {

        PrintJob job = new PrintJob(
            1L,
            "completed.gcode",
            PrintStatus.COMPLETED,
            "user1",
            null
        );

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        when(statement.executeUpdate())
            .thenThrow(new SQLException("Completed print save failed"));

        assertThrows(SQLException.class,
            () -> databaseController.saveCompletedPrint(job));
    }

    // --------------------------------------------------
    // getCompletedPrints()
    // --------------------------------------------------

    @Test
    void getCompletedPrints_ReturnsCompletedPrints() throws SQLException {

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        when(statement.executeQuery()).thenReturn(results);

        when(results.next()).thenReturn(true, true, false);

        when(results.getLong("id")).thenReturn(1L, 2L);
        when(results.getString("file_path"))
            .thenReturn("first.gcode", "second.gcode");
        when(results.getString("status"))
            .thenReturn("COMPLETED");

        List<PrintJob> completedPrints =
            databaseController.getCompletedPrints("user1");

        assertEquals(2, completedPrints.size());

        assertEquals(1L, completedPrints.get(0).getPrintId());
        assertEquals("first.gcode",
            completedPrints.get(0).getFilePath());
        assertEquals(PrintStatus.COMPLETED,
            completedPrints.get(0).getStatus());

        assertEquals(2L, completedPrints.get(1).getPrintId());
        assertEquals("second.gcode",
            completedPrints.get(1).getFilePath());

        verify(statement).setString(1, "user1");
        verify(results, times(3)).next();
    }

    @Test
    void getCompletedPrints_ReturnsEmptyList() throws SQLException {

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        when(statement.executeQuery()).thenReturn(results);
        when(results.next()).thenReturn(false);

        List<PrintJob> completedPrints =
            databaseController.getCompletedPrints("user1");

        assertNotNull(completedPrints);
        assertTrue(completedPrints.isEmpty());
    }

    @Test
    void getCompletedPrints_ThrowsSQLException() throws SQLException {

        when(dataSource.getConnection())
            .thenThrow(new SQLException("Database unavailable"));

        assertThrows(SQLException.class,
            () -> databaseController.getCompletedPrints("user1"));
    }

    // --------------------------------------------------
    // getCurrentPrint()
    // --------------------------------------------------

    @Test
    void getCurrentPrint_ReturnsCurrentPrint() throws SQLException {

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        when(statement.executeQuery()).thenReturn(results);

        when(results.next()).thenReturn(true);

        when(results.getLong("id")).thenReturn(5L);
        when(results.getString("file_path"))
            .thenReturn("printing.gcode");
        when(results.getString("user_id"))
            .thenReturn("user1");

        PrintJob currentPrint =
            databaseController.getCurrentPrint();

        assertNotNull(currentPrint);

        assertEquals(5L, currentPrint.getPrintId());
        assertEquals("printing.gcode", currentPrint.getFilePath());
        assertEquals("user1", currentPrint.getUserId());
        assertEquals(PrintStatus.PRINTING, currentPrint.getStatus());
    }

    @Test
    void getCurrentPrint_ReturnsNullWhenNoPrintIsPrinting()
        throws SQLException {

        when(connection.prepareStatement(anyString()))
            .thenReturn(statement);

        when(statement.executeQuery()).thenReturn(results);
        when(results.next()).thenReturn(false);

        PrintJob currentPrint =
            databaseController.getCurrentPrint();

        assertNull(currentPrint);
    }

    @Test
    void getCurrentPrint_ThrowsSQLException() throws SQLException {

        when(dataSource.getConnection())
            .thenThrow(new SQLException("Database unavailable"));

        assertThrows(SQLException.class,
            () -> databaseController.getCurrentPrint());
    }
}