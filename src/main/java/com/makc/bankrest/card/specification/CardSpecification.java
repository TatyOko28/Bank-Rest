package com.makc.bankrest.card.specification;

import com.makc.bankrest.card.dto.CardFilterRequest;
import com.makc.bankrest.card.entity.Card;
import org.springframework.data.jpa.domain.Specification;

public final class CardSpecification {

    private CardSpecification() {
    }

    public static Specification<Card> withFilters(CardFilterRequest filter, Long userId) {
        Specification<Card> specification = Specification.where(null);

        if (userId != null) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("user").get("id"), userId)
            );
        }

        if (filter == null) {
            return specification;
        }

        if (filter.getOwnerName() != null && !filter.getOwnerName().isBlank()) {
            specification = specification.and((root, query, cb) ->
                    cb.like(
                            cb.lower(root.get("ownerName")),
                            "%" + filter.getOwnerName().toLowerCase() + "%"
                    )
            );
        }

        if (filter.getMaskedNumber() != null && !filter.getMaskedNumber().isBlank()) {
            specification = specification.and((root, query, cb) ->
                    cb.like(
                            cb.lower(root.get("maskedNumber")),
                            "%" + filter.getMaskedNumber().toLowerCase() + "%"
                    )
            );
        }

        if (filter.getStatus() != null) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("status"), filter.getStatus())
            );
        }

        return specification;
    }
}