package com.makc.bankrest.transfer.service;

import com.makc.bankrest.transfer.dto.TransferRequest;
import com.makc.bankrest.transfer.dto.TransferResponse;

/**
 * Service interface for transfer operations.
 */
public interface TransferService {

    /**
     * Transfers money between current user's own cards.
     *
     * @param request transfer request
     * @param currentUserId authenticated user id
     * @return transfer response
     */
    TransferResponse transferBetweenOwnCards(TransferRequest request, Long currentUserId);
}