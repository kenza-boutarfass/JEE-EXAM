package ma.ensam.bankcore.fraud.service;

public interface CardBlockingClient {

    boolean blockCardPreventively(Long cardId, String reason);
}
