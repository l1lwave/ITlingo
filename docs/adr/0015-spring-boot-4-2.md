# ADR 0015: upgrade to Spring Boot 4.2.1

Status: accepted (2026-12-26)

## Context

The backend runs Spring Boot 3.2.5. An OSV scan of its libraries lists about 97 advisories. Free support of
the last 3.x line (3.5) ended on 2026-06-30, and some advisories have no free fix there.

## Decision

- Spring Boot 4.2.1 (free support until 2027-12-31), jjwt 0.13.0. Java 17 stays the target.
- Go through 3.5.16 as an intermediate commit to remove deprecated APIs, then to 4.2.1.
- Drop the Byte Buddy override. Our own JSON code moves to Jackson 3; jjwt keeps Jackson 2 internally.
- The database schema Hibernate 7 produces must match an existing one: verified on a schema created by the
  old version, not only on a new database.

## Consequences

- CVE-2026-142242 (jjwt, compressed JWE) has no fixed release. The app only parses signed tokens
  (`verifyWith(...).parseSignedClaims()`), which reject JWE. Scanners will keep reporting it.
