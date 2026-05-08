package com.studentmgmt.dto;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class ImportResult {
    
    private int totalCount;
    private int successCount;
    private int failCount;
    private List<ImportError> errors = new ArrayList<>();
    
    @Data
    public static class ImportError {
        private int rowNum;
        private String field;
        private String message;
        
        public ImportError(int rowNum, String field, String message) {
            this.rowNum = rowNum;
            this.field = field;
            this.message = message;
        }
    }
    
    public void addError(int rowNum, String field, String message) {
        this.errors.add(new ImportError(rowNum, field, message));
        this.failCount++;
    }
}
