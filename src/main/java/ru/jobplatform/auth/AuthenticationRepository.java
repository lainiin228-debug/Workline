package ru.jobplatform.auth;

import ru.jobplatform.domain.UserSession;

public interface AuthenticationRepository {
    UserSession login(String email, String password) throws Exception;
    void registerCandidate(String fullName, String email, String password) throws Exception;
}
