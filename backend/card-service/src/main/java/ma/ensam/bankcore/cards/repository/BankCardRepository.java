package ma.ensam.bankcore.cards.repository;

import ma.ensam.bankcore.cards.domain.BankCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BankCardRepository extends JpaRepository<BankCard, Long> {
    List<BankCard> findByClientIdOrderByIdDesc(Long clientId);
}
