package com.internshiptracking.interfaces;

import com.internshiptracking.exceptions.AuthenticationException;

/**
 * Defines the authentication behavior shared by user accounts.
 */
public interface Authenticatable {

    void authenticate(String password) throws AuthenticationException;
}

