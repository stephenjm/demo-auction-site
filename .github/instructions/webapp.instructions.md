---
description: 'Copilot instructions for the demo auction site: webapp security, authentication, payment handling, and robust testing.'
applyTo: '**/*'
---

# Demo Auction Site — Copilot Instructions

## Purpose
Steer Copilot to prioritize secure web development practices, correct authentication/authorization, input validation, and safe handling of payments and user data.

## Do
- Validate and sanitize all user inputs on server side; use parameterized queries for DB access.
- Use secure authentication flows (OAuth2/OIDC or well-tested libraries) with proper session management.
- Protect against CSRF, XSS, and typical OWASP Top 10 vulnerabilities.
- Implement rate limiting and abuse detection on bidding/payment endpoints.
- Use HTTPS everywhere and HSTS headers.

## Don't
- Don't suggest storing payment card details directly; use tokenization or payment provider SDKs.
- Don't skip authorization checks on privileged endpoints.
- Don't expose sensitive user data in logs or error messages.

## Testing & Validation
- Unit tests for business logic (bidding, payment flows).
- Integration tests for end-to-end user flows (place bid, outbid, pay, refund), using test payment providers or mocks.
- Security tests (automated scans) and regression tests for auth and permission flows.

## CI / Tooling Recommendations
- Run automated SAST and dependency scans on PRs (e.g., OWASP dependency-check, Snyk).
- Run end-to-end tests in CI against a staging environment or using headless browsers and mocked services.
- Fail builds if critical security checks fail or if test coverage for core flows regresses.

## Operational Guidance
- Provide clear rollback and dispute procedures for payment issues.
- Keep an audit trail for critical events (bids placed, payments executed, refunds) with correlation ids.

## PR checklist
- [ ] Tests or integration scenarios for changed behavior
- [ ] No sensitive data or payment keys in diffs
- [ ] Security scan attached or passing
- [ ] At least one reviewer verified auth/payment logic

## Notes for developers
- Example payment integration snippets must use sandbox/test credentials and placeholders.
- Document known attack surfaces and required monitoring for production.
