package io.student.rangiffler.data;

import io.student.rangiffler.data.fixture.Relation;
import io.student.rangiffler.data.fixture.SingleUserFixture;
import io.student.rangiffler.data.fixture.UserFixture;
import io.student.rangiffler.data.fixture.UserWithAuthoritiesFixture;
import io.student.rangiffler.data.fixture.UserWithRelationsFixture;
import io.student.rangiffler.domain.Authority;
import io.student.rangiffler.jupiter.annotation.User;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

public record UserRequest(int friends,
                          int incomeInvitations,
                          int outcomeInvitations,
                          Authority[] authorities
) {
    private static final Set<Authority> DEFAULT_AUTHORITIES = EnumSet.of(Authority.READ, Authority.WRITE);

    public UserRequest {
        if (friends < 0) {
            throw new IllegalArgumentException("Friends count must be non-negative, got " + friends);
        }
        if (incomeInvitations < 0) {
            throw new IllegalArgumentException("Income invitations count must be non-negative, got " + incomeInvitations);
        }
        if (outcomeInvitations < 0) {
            throw new IllegalArgumentException("Outcome invitations count must be non-negative, got " + outcomeInvitations);
        }
        authorities = authorities == null ? new Authority[0] : authorities.clone();
        Set<Authority> unique = EnumSet.noneOf(Authority.class);
        unique.addAll(Arrays.asList(authorities));
        if (unique.size() != authorities.length) {
            throw new IllegalArgumentException("Authorities must be unique, got " + Arrays.toString(authorities));
        }
    }

    public UserRequest(User user) {
        this(
                user.friends(),
                user.incomeInvitations(),
                user.outcomeInvitations(),
                user.authorities()
        );
    }

    public UserFixture fixture() {
        UserFixture fixture = new SingleUserFixture(TestUser.unique());
        Set<Authority> requested = authorities.length == 0
                ? EnumSet.noneOf(Authority.class)
                : EnumSet.copyOf(Arrays.asList(authorities));
        if (!requested.equals(DEFAULT_AUTHORITIES)) {
            fixture = new UserWithAuthoritiesFixture(fixture, requested);
        }
        fixture = with(fixture, Relation.FRIEND, friends);
        fixture = with(fixture, Relation.INCOME_INVITATION, incomeInvitations);
        fixture = with(fixture, Relation.OUTCOME_INVITATION, outcomeInvitations);
        return fixture;
    }

    private UserFixture with(UserFixture fixture, Relation relation, int count) {
        return count > 0 ? new UserWithRelationsFixture(fixture, relation, count) : fixture;
    }
}
