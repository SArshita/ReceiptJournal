# Indian tax rules and estimates

## Safe status

The current tax-rule status is **UNVERIFIED**, and `estimatesEnabled` is `false`. The application does not compute or display an Indian income-tax estimate. It does not infer a rate, slab, deduction limit, HRA treatment, rebate, cess, surcharge, relief, regime eligibility or statutory due date.

This is intentional: an attractive but incorrect tax number could affect a real filing. No estimate becomes available until the applicable official Finance Act and rules for the chosen financial year have been verified and represented as a versioned rule set, reviewed against boundary tests and clearly sourced.

## Scope today

- The interface displays the Indian financial-year cycle (1 April–31 March) and its following assessment year.
- A versioned status record exists in `backend/src/main/resources/tax-rules/IN_RULESET_STATUS.json`.
- `GET /api/tax/rule-set` states `UNVERIFIED`, exposes an official department source and explicitly disables estimates.
- There is no tax calculation engine or persisted tax-profile/deduction/TDS ledger in this build. Tax filing and government-portal integrations are not provided.

## Sources to verify before enabling a future engine

Use the primary official material and cite the exact year, section, notification/Finance Act and publication/version in any later rule record:

- [Income Tax Department e-Filing portal](https://www.incometax.gov.in/iec/foportal/)
- [Income Tax Department — Acts and Rules](https://incometaxindia.gov.in/Pages/acts/income-tax-act.aspx)

The links identify official sources; they are **not** a claim that the latest slabs, deductions or assessment-year amendments have been verified for this repository. Verification date remains null. Consult a qualified tax professional before relying on filing advice.

## Rules for future implementation

1. Require an explicit financial year and supported taxpayer scenario.
2. Version each rule set by jurisdiction, financial year, assessment year, official source and verification date.
3. Keep slabs, deductions, exemptions, standard deduction, rebate, surcharge, cess and marginal relief in structured configuration, not scattered conditionals.
4. Implement deterministic `BigDecimal` calculations with consistent rounding.
5. Test values immediately below, at and above each boundary, plus deductions, rebates, surcharge/cess and regime comparisons against official worked examples.
6. Disable final estimates for missing/unverified rules, unsupported income types or ambiguous eligibility. State assumptions alongside every estimate.
7. Keep a plain-language estimate-not-advice disclaimer; never submit an income-tax/GST return or claim government endorsement.
