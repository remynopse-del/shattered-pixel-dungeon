# LAW M27 runtime eligibility adapter — foundation

## Purpose

This milestone ports only the LAW M27 provenance/approval gate into the offline Java game. It is deliberately not a rules interpreter and does not activate any gameplay effect.

## Eligibility contract

A registered rule is eligible only when all conditions hold:

- Evidence class is `LAW_VERIFIED`.
- Status is `VERIFIED`.
- `executable` is true.
- `approvedForRuntime` is true.
- A non-empty source locator is present.

Unknown IDs, duplicate IDs, missing source locators, book observations, community references, inferences, original game-design entries and incomplete approval states fail closed.

## Scope boundaries

- No rule catalogue is bundled.
- No book-derived or provisional rule is promoted.
- No numeric formula, damage effect, attribute modifier, ability resolver, loot rule or progression rule is implemented.
- No networking or external Scofox service is required at runtime.
- The adapter has no callers in the playable game yet; it is a tested gate foundation.
- A future content loader must validate source records against the LAW schema before registration. Schema parity is a separate acceptance item.

## Validation

JUnit tests cover unknown IDs, duplicate IDs, missing source, book canon, inference, proposed status, non-executable and unapproved records, and the fully eligible case.

The next safe stage is a versioned content-loader contract and golden fixtures against the LAW repository's validator. Gameplay integration remains blocked until LAW records exist and are approved.
