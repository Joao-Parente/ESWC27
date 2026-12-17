package org.eclipse.edc.sample.extension.api.utils;

public enum DSDatatype {
    HTTP("HTTP"),
    R_HTTP("R_HTTP"),
    S3("S3"),
    UNKNOWN("UNKNOW");

    private String name;

    DSDatatype(String name){this.name = name;}

    @Override
    public String toString() {
        return name;
    }

}
