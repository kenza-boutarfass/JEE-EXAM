package ma.ensam.bankcore.compliance.domain;

public enum ScoringStatus {
    APPROUVE,
    REFUSE_LISTE_NOIRE,
    REFUSE_SCORE_INSUFFISANT,
    REFUSE_PLAFOND_ENCOURS,
    EN_ATTENTE_BANQUE_CENTRALE
}
