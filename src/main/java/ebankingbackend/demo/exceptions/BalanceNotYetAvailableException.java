package ebankingbackend.demo.exceptions;

public class BalanceNotYetAvailableException extends Exception {
    public BalanceNotYetAvailableException(String message) { super(message); };
}
