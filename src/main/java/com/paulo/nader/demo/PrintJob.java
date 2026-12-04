package com.paulo.nader.demo;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Represents a print job submitted to the 3D printer.
 */
public class PrintJob {
    private long printId;
    private String filePath;
    private String userId;
    private PrintSettings printSettings;
    private long estimatedPrintTime;
    private PrintStatus status;

    /**
     * Creates a print job with its identifier, file path, and submitting user.
     *
     * @param printId the identifier of this print job
     * @param filePath the path to the file to print
     * @param userId the identifier of the user who submitted the job
     */
    public PrintJob(long printId, String filePath, String userId, PrintSettings printSettings) {
        this.printId = printId;
        this.filePath = filePath;
        this.userId = userId;
        this.printSettings = printSettings;
        this.status = PrintStatus.WAITING;
    }

    public PrintJob(long printId, String filePath, PrintStatus status, String userId, PrintSettings printSettings) {
        this.printId = printId;
        this.filePath = filePath;
        this.status = status;
        this.printSettings = printSettings;
        this.userId = userId;
    }

    //constructor without User parameter or printId for use in API calls since backend will handle that
    /**
     * Creates a print job from an API request containing only a file path.
     *
     * @param filePath the path to the file to print
     */
    @JsonCreator
    public PrintJob(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Returns this print job's identifier.
     *
     * @return the print job identifier
     */
    public long getPrintId() {
        return printId;
    }

    /**
     * Sets this print job's identifier.
     *
     * @param printId the print job identifier
     */
    public void setPrintId(long printId) {
        this.printId = printId;
    }

    /**
     * Returns the path to the file to print.
     *
     * @return the file path
     */
    public String getFilePath() {
        return filePath;
    }

    /**
     * Sets the path to the file to print.
     *
     * @param filePath the file path
     */
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Returns the identifier of the user who submitted this job.
     *
     * @return the user identifier
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Sets the identifier of the user who submitted this job.
     *
     * @param userId the user identifier
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /**
     * Returns the estimated duration of this print job.
     *
     * @return the estimated print duration
     */
    public long getEstimatedPrintTime() {
        return estimatedPrintTime;
    }

    /**
     * Sets the estimated duration of this print job.
     *
     * @param estimatedPrintTime the estimated print duration
     */
    public void setEstimatedPrintTime(long estimatedPrintTime) {
        if (estimatedPrintTime < 0) {
            throw new IllegalArgumentException("Estimated print time cannot be negative.");
        }
        this.estimatedPrintTime = estimatedPrintTime;
    }

    public PrintStatus getStatus() {
        return status;
    }

    public void setStatus(PrintStatus status) {
        this.status = status;
    }

    public PrintSettings getPrintSettings() {
        return printSettings;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        PrintJob other = (PrintJob) obj;
        if (printId != other.printId)
            return false;
        if (filePath == null) {
            if (other.filePath != null)
                return false;
        } else if (!filePath.equals(other.filePath))
            return false;
        if (userId == null) {
            if (other.userId != null)
                return false;
        } else if (!userId.equals(other.userId))
            return false;
        return true;
    }
    
    @Override
    public String toString() {
        return "PrintJob [printId=" + printId + ", filePath=" + filePath + ", userId=" + userId + ", printSettings="
                + printSettings + ", estimatedPrintTime=" + estimatedPrintTime + ", status=" + status + "]";
    }
    
}
