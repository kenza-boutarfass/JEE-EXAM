package ma.ensam.bankcore.cards.repository;

import ma.ensam.bankcore.cards.domain.CardTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {
    List<CardTransaction> findByCardIdOrderByOccurredAtDescIdDesc(Long cardId);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM CardTransaction t "
            + "WHERE t.cardId = :cardId AND t.approved = true AND t.occurredAt >= :since")
    BigDecimal sumApprovedSince(@Param("cardId") Long cardId, @Param("since") Instant since);
}
