package com.offerdesk.offer_desk.auth.repository;

import com.offerdesk.offer_desk.auth.domain.RefreshToken;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Query(
            "select token from RefreshToken token "
                    + "left join fetch token.adminUser "
                    + "left join fetch token.studentUser "
                    + "where token.token = :token")
    Optional<RefreshToken> findByToken(@Param("token") String token);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            "select token from RefreshToken token "
                    + "left join fetch token.adminUser "
                    + "left join fetch token.studentUser "
                    + "where token.token = :token")
    Optional<RefreshToken> findByTokenForUpdate(@Param("token") String token);

    long deleteByToken(String token);
}
