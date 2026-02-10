package levi.calcolatrice.model;

public class ExpressionException extends Exception {
    private String messageDetails;

    public ExpressionException(String message) {
        super(message);
        this.messageDetails = messageDetails;
    }

    public String getMessageDetails() {
        return messageDetails;
    }
}
