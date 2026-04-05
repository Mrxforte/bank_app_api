# OWASP Security Updates (20 Controls)

This project security baseline has been updated with the following 20 controls.

## Implemented Controls

1. Stateless JWT authentication with server-side signature verification.
2. JWT issuer validation.
3. JWT audience validation.
4. JWT clock skew tolerance handling.
5. JWT minimum key length enforcement.
6. Password hashing with BCrypt cost factor 12.
7. Login brute-force protection (IP+email throttling).
8. Global API rate limiting filter.
9. Strict CORS policy with explicit origins/methods/headers.
10. Security headers: CSP.
11. Security headers: HSTS.
12. Security headers: frame deny.
13. Security headers: referrer policy.
14. Security headers: permissions policy.
15. Strict HTTP firewall for encoded/double-slash/backslash/semicolon attacks.
16. SQL-like wildcard escaping for user-provided search filters.
17. Input sanitization for free-text fields to reduce stored XSS risk.
18. Strong validation constraints on sensitive inputs (password/card/transfer).
19. Card number encryption at rest using AES-GCM.
20. Card uniqueness via HMAC-SHA256 hash (without storing plaintext PAN).

## Dependency and Supply-Chain Hardening

- OWASP dependency-check plugin is enabled in Maven build.

## Operational Notes

- Always set strong production secrets: `JWT_SECRET`, `CARD_ENCRYPTION_KEY`, `CARD_HASH_SECRET`.
- Put API behind HTTPS reverse proxy (Nginx/Caddy) in production.
- Use least-privilege DB credentials and regular patch cycles.
