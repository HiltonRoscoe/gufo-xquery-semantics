# Clause-to-phase map

XQuery Formal Semantics. Replace this heading with the edition, and name every corrigendum, erratum, and recommendation that is in force.

Pinned copies belong in `references/`. Write the clause map before adding a class. Generation declares no domain class.


Decide one row of the reference table for each construct before the first axiom of that construct. Write the choice in the module comment.

| Construct | Relation | Where it is written |
|---|---|---|
| gUFO | Import | Every core module |
| markup | Import | The spine. Publication, formal language, constraint, violation, amends, and alignsWith |

How a class uses gUFO is recorded in `gufo-harness/docs/gufo-use-rules.md`. Do not add a `gufo:Kind` of `gufo:Object` so the spine has a class.


| Phase | Module | Leaves |
|---|---|---|
| P1 | `ontology/foundational.ttl` | None yet. Add a row per leaf before its class. |

The leaf enumeration is `ontology/clauses.ttl`. Coverage is `ontology/coverage.ttl`. One entry per leaf. Predicates are the `cov` vocabulary at `https://hiltonroscoe.com/ns/gufo/coverage#`. Individuals stay in this namespace, and coverage local names use `Coverage-`.


- A numbered section with no child section is a leaf.
- The opening of a section that has children is its own leaf when that opening states a normative definition.
- Status is `encoded`, `shacl-encoded`, `term-encoded`, `regex-encoded`, `recorded`, or `not-applicable`.
- `recorded` needs `nonAxiomatizationRationale`. A normative production is not closed by a boilerplate rationale.
- `not-applicable` is only a numeric limit, and the manifest leaf sets `numericLimit true`.
- Pin the edition in `references/` before adding a leaf. The gate re-extracts each HTML, XHTML, XML, and text file there. `ontology/extracted-manifest.txt` is that extraction, including section ids and production ids. `ontology/provisions.tsv` is the requirement rows. A `MUST`, `MUST NOT`, `REQUIRED`, `SHALL`, or `SHALL NOT` sentence cannot be closed by "not an axiomatizable concept", "not axiomatized as an ontology element", "motivational/informative", or "recorded elsewhere".
- Competency questions live in `cq/foundational-cq.ttl` and use `https://hiltonroscoe.com/ns/gufo/cq#`. A negative is `cq:form` `inconsistency` or `disjoint`. An expected count of 0 does not pass.


Settle type and token before axioms. Use a powertype where a schema declares types and instances hold tokens. Closed keyword sets are enumerations.
