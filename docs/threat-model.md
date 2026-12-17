# DataGuard v1 threat model

The caller selects a trusted, application-owned policy. Input is a stable flat map of string keys and nullable string values. It may contain attacker-controlled keys and values. The output is a new read-only ordinally sorted map. No raw fields or values appear in library-generated error messages. No telemetry or serialization.

## Contract

- 1–32 policy fields, 1–64 ASCII characters per key, leading ASCII letter; remaining characters limited to letters, digits, dot, underscore and hyphen. Exact ordinal case-sensitive matching.
- Literal rules accept only 1–32 distinct reviewed values of 1–64 ASCII token characters (letters, digits, dot, underscore, hyphen).
- Integer rules accept canonical unsigned ASCII decimal strings in an inclusive nonnegative Int32 range. No signs, leading zeros except zero, whitespace, non-ASCII digits or overflow. Values remain strings.
- Up to 128 input entries. Oversized or null input throws. Duplicate exact approved keys throw when represented by a nonstandard map. Missing, unknown and invalid fields are omitted.
- Immutable policy copies and output; no input mutation. Caller map comparator does not alter exact matching. Hostile collection implementations and concurrent mutation are outside scope.

## Residual risk

Allowed values may themselves reveal sensitive information. No arbitrary free text, nested JSON, DLP, prompt-injection defense or authorization. Upstream parser limits, independent sink review, structured serialization, access control and retention remain essential. Do not log raw inputs after errors.

## Pilot

Start with synthetic data, one event type and one sink. Confirm metadata sufficiency and exclusion of planted sensitive fields, invalid values and control characters. Review alternate logging paths. Obtain team/security approval before production use.
