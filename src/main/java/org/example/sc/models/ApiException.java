package org.example.sc.models;


public class ApiException extends  RuntimeException {
	private static final long serialVersionUID = 1L;
	private int statusCode;
	private String errorCode;

	public ApiException(int statusCode, String errorCode, String message) {
		super(message);
		this.statusCode = statusCode;
		this.errorCode = errorCode;
	}

	public int getStatusCode() {
		return statusCode;
	}

	public String getErrorCode() {
		return errorCode;
	}

	@Override
	public String toString() {
		return String.format("ApiException{statusCode=%d, errorCode='%s', message=%s}",
				statusCode, errorCode, getMessage());
	}
}
