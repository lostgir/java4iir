package ma.dental_ops.service.shared.transaction;

/**
 * Service de transaction : regroupe des opérations qui doivent réussir ou
 * échouer ensemble (ex. créer un patient ET son dossier médical).
 */
public interface TransactionManager {

    /**
     * Exécute le traitement dans une transaction : commit s'il réussit,
     * rollback s'il lève une exception (aucune écriture partielle).
     *
     * @return la valeur renvoyée par le traitement
     */
    <T> T executeInTransaction(TransactionCallback<T> callback);
}
