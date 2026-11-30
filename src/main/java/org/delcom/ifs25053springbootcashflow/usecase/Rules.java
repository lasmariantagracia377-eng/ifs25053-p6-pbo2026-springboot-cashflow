package org.delcom.ifs25053springbootcashflow.usecase;

import org.delcom.ifs25053springbootcashflow.domain.exception.ValidationException;

final class Rules {
    private Rules() {}

    static String clean(String s) { return s == null ? "" : s.trim(); }

    static void password(String p) throws ValidationException {
        if (p == null || p.length() < 4) throw new ValidationException("Password minimal 4 karakter");
    }
}