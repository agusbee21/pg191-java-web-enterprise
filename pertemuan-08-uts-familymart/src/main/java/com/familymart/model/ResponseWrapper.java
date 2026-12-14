package com.familymart.model;

public class ResponseWrapper<T> {

    private Status status;
    private T data;

    public ResponseWrapper() {
    }

    public ResponseWrapper(Status status, T data) {
        this.status = status;
        this.data = data;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
