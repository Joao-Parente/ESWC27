package org.eclipse.edc.sample.extension.api.utils;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class TemporaryFile
{
    private String filePath;
    private String contentType;

    public TemporaryFile(String filePath, String contentType){
        this.filePath = filePath;
        this.contentType = (contentType==null) ? "application/json" : contentType;
    }
}
