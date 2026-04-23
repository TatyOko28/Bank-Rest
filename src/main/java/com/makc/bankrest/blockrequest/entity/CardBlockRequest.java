package com.makc.bankrest.blockrequest.entity;

import com.makc.bankrest.card.entity.Card;
import com.makc.bankrest.common.entity.BaseEntity;
import com.makc.bankrest.common.enums.BlockRequestStatus;
import com.makc.bankrest.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "card_block_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardBlockRequest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requested_by", nullable = false)
    private User requestedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BlockRequestStatus status;

    @Column(length = 255)
    private String reason;
}