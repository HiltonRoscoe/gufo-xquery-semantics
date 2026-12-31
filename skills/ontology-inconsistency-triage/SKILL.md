---
name: ontology-inconsistency-triage
description: Triage validation failures that surface while engineering a gUFO 1.0.0 ontology grounded in a de jure written specification (W3C, IETF RFC, ISO/IEC, Unicode, OASIS, etc.). Use this skill whenever the OWL 2 DL profile check, HermiT reasoner, SHACL gUFO shapes, gUFO use-rules audit, reference audit, or a competency question fails, or axioms contradict the source specification. Classifies failures into mechanical self-fixable modeling errors (Class 1) versus specification ambiguity (Class 2) or authorial/expressivity limits (Class 3), investigates Class 2 via errata and standards archives, self-fixes only confirmed Class 1 errors, and stops with a structured summary and options for everything else. Do not use for general ontology authoring when no failure has been detected.
---

# Ontology Inconsistency Triage

A skill for deciding what to do when a specification ontology fails validation.

## Why triage matters

A validation failure has different possible root causes, and the right response depends on the cause. A *mechanical modeling error* is yours to fix cleanly. A *specification ambiguity* or *foundational modeling commitment* belongs to the human author, not to you. Silently guessing an interpretation — or silently flipping a foundational gUFO category (`Role` vs. `SubKind`, `Object` vs. `AbstractIndividual`) just to make the gate green — bakes an unverified assumption into the ontology and hides the mistake behind a passing reasoner. Stopping and presenting options keeps interpretive authority where it belongs and leaves an auditable trail.

## What counts as a validation failure

Any of these triggers this skill:

- **OWL 2 DL profile**: a profile violation (e.g., cardinality or irreflexivity restriction on a non-simple transitive property such as `gufo:isProperPartOf` or `gufo:historicallyDependsOn`, or illegal punning).
- **Reasoner (HermiT)**: the ontology is inconsistent, incoherent (one or more named classes unsatisfiable), or entails an unexpected subsumption/equivalence.
- **SHACL**: a validation report with violations from the bundled gUFO shapes (`RigidOrSemiRigidShape`, `NonSortalShape`, `BaseSortalShape`, `KindShape`, `UniquePrincipleOfIdentityShape`, `EndurantTypeShape`, `CategorizationShape`, `PartitionPairwiseDisjointnessShape`) or specification SHACL shapes.
- **gUFO use-rules audit**: a violation reported by `UseRulesAudit` (`[particular]`, `[stereotype]`, `[quality]`, `[process]`, `[object-kind]`, `[powertype]`) — see `gufo-harness/docs/gufo-use-rules.md`.
- **Reference audit**: a violation reported by `ReferenceAudit` (`[owner]`, `[alignsWith]`, `[edition]`).
- **Competency question (CQ)**: returns an unexpected answer, fails an `inconsistency` probe (probe stayed consistent), or fails a `disjoint` check.
- **Cross-check**: an axiom or A-box fact contradicts the pinned specification's stated semantics.

## The three classes

Classify every failure into exactly one class.

**Class 1 — Mechanical modeling error (self-fixable).** The specification's intent and foundational category are clear; the Turtle encoding is wrong. Examples:
- an axiom typo, IRI typo, or unresolved import
- a missing asserted gUFO particular (`rdfs:subClassOf`) or missing `rdf:type` stereotype when the category is unambiguous from the spec
- a missing punned facet (`T a <Powertype>` without `T rdfs:subClassOf <BaseKind>`, or a powertype missing `rdfs:subClassOf gufo:EndurantType`)
- an unintended `owl:disjointWith` or wrong domain/range that makes a class unsatisfiable
- a `gufo:inheresIn` functional clash where the spec clearly describes a multi-bearer `gufo:Relator` (using `gufo:mediates`) or a one-sided `gufo:ExtrinsicMode` (`inheresIn` + `externallyDependsOn`)
- an Open-World Assumption (OWA) probe omission: an `inconsistency` CQ probe stayed consistent only because `owl:AllDifferent` or `owl:disjointWith` was omitted on clearly distinct individuals/classes
- a `gufo:Quality` class missing its `gufo:hasQualityValue` / `gufo:hasReifiedQualityValue` / `gufo:hasAssociatedQualityValueType` / `gufo:QualityValueAttributionSituation` link

You fix confirmed Class 1 errors unaided, re-run the full gate, and continue.

**Class 2 — Specification ambiguity (investigate, then stop).** The specification is unclear, underspecified, or systematically polysemous — including genuine ambiguity over whether a spec construct is a concrete syntactic token (`gufo:Object`) vs. an abstract mathematical structure (`gufo:AbstractIndividual`), an event vs. a state, or a rigid `SubKind` vs. a contingent `Role`/`Phase`. Investigate (see below) to gather normative evidence, then stop and present options. Never auto-apply an interpretation or silently flip a foundational category to silence the gate.

**Class 3 — Expressivity limit or authorial tradeoff (stop).** Blocking issues that require a human modeling decision rather than a bug fix. Examples:
- OWL 2 DL expressiveness limits (ordered sequences, regex grammars, cardinality/irreflexivity over transitive `gufo:isProperPartOf` requiring a non-transitive subproperty or SHACL)
- tractability/decidability conflicts or harness/tooling bugs
- choosing the specification's rigidity policy (immutable token `SubKind` vs. mutable artifact `Role`/`Phase`) or whether a multi-state temporal history stays in Event-B vs. `gufo:Temporary*Situation` in OWL

The governing rule: **every case that is not confirmed Class 1 stops.** Only Class 1 continues unaided.

## OWA & OWL 2 punning diagnostic checklist (for CQ & SHACL failures)

Before assuming a domain contradiction on a failing CQ or SHACL shape, check these four OWL 2 DL mechanics:

1. **Vacuous inconsistency probe (`cq:form "inconsistency"` passed as consistent):** Under OWL's Open-World Assumption and lack of Unique Name Assumption, two distinct IRIs may denote the same individual and two classes may overlap unless `owl:AllDifferent` or `owl:disjointWith` / `owl:AllDisjointClasses` is asserted.
2. **Missing entailment across punning boundary:** HermiT treats a class `C` and its punned `gufo:Type` individual `C` as disconnected in OWL 2 DL Direct Semantics. Asserting `e ex:hasType T` does **not** entail `e rdf:type T`, and asserting `T a ex:ElementType` does **not** entail `T rdfs:subClassOf ex:Element`.
3. **Multi-hop SHACL failures:** gUFO shapes check `rdfs:subClassOf+`. A `SubKind` inheriting from two `Kind`s via intermediate classes violates `UniquePrincipleOfIdentityShape`; a rigid class specializing an anti-rigid class two hops up violates `RigidOrSemiRigidShape`.
4. **Non-simple transitive property profile error:** Applying cardinality (`owl:minCardinality`, `owl:qualifiedCardinality`) or `owl:IrreflexiveProperty` to `gufo:isProperPartOf` (or a transitive subproperty) violates the OWL 2 DL profile.

## Procedure

1. **Detect and localize.** Capture the exact failure verbatim: OWL 2 DL profile violations, HermiT unsatisfiable classes, SHACL report entries, `UseRulesAudit` tags, `ReferenceAudit` messages, or CQ expected vs. actual counts, plus the offending axioms.

2. **First-pass self-check for Class 1.** Re-read the offending axioms and run the OWA / punning checklist above. Ask: *Is the specification completely unambiguous about both the domain rule AND its gUFO category, so this is purely a mechanical encoding mistake?*
   - If **yes**, go to step 5 (fix).
   - If fixing it requires deciding a foundational category (token vs. abstract vs. event), rigidity (`SubKind` vs. `Role`/`Phase`), or spec meaning, do **not** treat it as Class 1 — proceed to step 3.

3. **Investigate for Class 2 if it is not clearly Class 1.** Investigate in this order and keep citations:
   - **Pinned source specification**: re-read the exact clauses, definitions, productions, and cross-references in `references/` (and `ontology/provisions.tsv`).
   - **Official errata, corrigenda, and updates**: check any locally pinned errata/corrigenda in `references/` first, then official standards-body errata pages (e.g., W3C Recommendation Errata, IETF RFC Errata / updating RFCs, ISO/IEC Technical Corrigenda, Unicode Corrigenda / PRI / UTC resolutions, OASIS errata).
   - **Authoritative standards-body discussions (RAG)**: consult working-group mailing-list archives, issue trackers, and proceedings relevant to the spec's standards body (e.g., W3C public lists / GitHub issues, IETF WG archives, Unicode UTC documents, ISO/IEC committee drafts, Balisage / Cover Pages for markup specs).
   The goal is to confirm whether the spec is genuinely ambiguous and surface known resolutions — never to pick a resolution yourself.

4. **Classify.** Re-decide after investigation:
   - If the spec and its gUFO category are unambiguous and you simply missed a clause or made a mechanical mistake, reclassify as **Class 1** and fix it.
   - If the spec is genuinely ambiguous or polysemous, classify as **Class 2**.
   - If the blocker is an OWL 2 DL expressivity limit, rigidity-policy choice, or tooling issue, classify as **Class 3**.
   When unsure between Class 1 and Class 2/3, default to stopping.

5. **Act.**
   - **Class 1:** apply the minimal fix, re-run the full gate (`sh ./mvnw -B -ntp test`), and record briefly what failed and what you changed.
   - **Class 2 or Class 3:** stop. Do not mark the phase/gate passing. Emit the stop summary below and ask the user to choose. A documented erratum or WG resolution becomes *one of the options*, not an automatic edit.

## Stop summary (use this exact template)

Fill every section. Omit nothing; if a section is empty, say why.

```
# Inconsistency report

## What failed
<which check (Profile / HermiT / SHACL / UseRules / Reference / CQ), which phase/module, which axioms/classes>

## Evidence
<verbatim failure output; offending axioms; minimal repro>

## Classification
<Class 1 | Class 2 | Class 3> — and one-line justification

## Investigation
- Spec text: <clause/section references and what they say>
- Errata/corrigenda: <what was found, with citation, or "none found">
- Standards-body discussions (RAG): <sources consulted, what they say, with links>

## Options
1. <option> — <tradeoff>
2. <option> — <tradeoff>
3. <option> — <tradeoff>

## Recommendation
<one option, with why>
```

## Guardrails

- Never silently apply a specification interpretation or flip a foundational gUFO category/rigidity choice to silence a failing gate.
- Never mark a phase or gate as passing while a non-Class-1 failure is open.
- Always cite sources for any ambiguity determination (spec clauses, errata, discussion links).
- A found erratum or documented resolution does not auto-apply; offer it as an option.
- Stopping is not failure — it is the correct outcome when the next step requires human authorial authority.

## Worked examples (illustrative)

**Class 1 (mechanical gUFO/OWL fix).** `UseRulesAudit` reports `[powertype]` on `ex:ElementType` (missing `rdfs:subClassOf gufo:EndurantType`), or SHACL `CategorizationShape` fails because `ex:ParagraphElement` asserted `a ex:ElementType` without `rdfs:subClassOf ex:Element`. The spec is unambiguous; add the missing facet, re-run the full gate, continue.

**Class 2 (polysemy / spec ambiguity).** A protocol RFC uses "Header" both for an abstract field-name/value pair and for a concrete wire-encoded line in a message, causing a `gufo:Object` vs. `gufo:AbstractIndividual` disjointness clash. Investigate the RFC, errata, and WG archives; confirm the ambiguity; stop and present options (e.g., split into `HeaderField` abstract pair + `HeaderLine` syntactic token, or pick one reading and scope the other out).

**Class 3 (OWL 2 DL expressivity limit).** A spec requires an ordered sequence of child components or a minimum cardinality over a transitive part-whole relation (`gufo:isProperPartOf`), triggering an OWL 2 DL profile violation. Stop and present representation options (non-transitive direct-part subproperty, SHACL shape, or Event-B) with their fidelity/decidability tradeoffs.
