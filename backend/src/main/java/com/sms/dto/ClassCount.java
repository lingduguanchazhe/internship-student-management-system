package com.sms.dto;

public class ClassCount {

    private String className;
    private long count;

    public ClassCount() {
    }

    public ClassCount(String className, long count) {
        this.className = className;
        this.count = count;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}
