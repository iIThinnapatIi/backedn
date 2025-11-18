// src/main/java/com/example/backend1/analysis/dto/SaveLabelRequest.java
package com.example.backend1.Analysis.dto;

public class SaveLabelRequest {

    private String sourceId;
    private String sourceTable;
    private String text;
    private String origLabel;
    private String newLabel;
    private String user;

    public String getSourceId() { return sourceId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }

    public String getSourceTable() { return sourceTable; }
    public void setSourceTable(String sourceTable) { this.sourceTable = sourceTable; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getOrigLabel() { return origLabel; }
    public void setOrigLabel(String origLabel) { this.origLabel = origLabel; }

    public String getNewLabel() { return newLabel; }
    public void setNewLabel(String newLabel) { this.newLabel = newLabel; }

    public String getUser() { return user; }
    public void setUser(String user) { this.user = user; }
}