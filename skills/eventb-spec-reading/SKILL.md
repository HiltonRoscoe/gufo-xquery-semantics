---
name: eventb-spec-reading
description: >
  Formalize a behavioral sentence of a pinned de jure specification as Event-B:
  Camille text plus an eventb-coverage row. Read the pinned edition, not only
  the OWL definition. Preserve strict UFO-B / gUFO 1.0.0 alignment between
  Event-B machines and the OWL ontology closure: never attach a behavioral
  transition to an atemporal gufo:AbstractIndividualType. Use when the user
  asks to formalize specification behavior in Event-B, to continue an Event-B
  development, or whether a modeled concept can be refined. Do not use it to
  edit ontology/ directly, to choose imports, or to triage a reasoner failure.
metadata:
  short-description: "Read a spec clause into Event-B with UFO-B alignment"
---

# Read a specification into Event-B

`skills/ontologize-spec/SKILL.md` classifies the specification's static domain ontology in OWL 2 DL + gUFO 1.0.0. This skill formalizes operational state transitions and event guards in Event-B (Camille text + Rodin proof obligations). The pinned edition under `references/` is the normative text. The closure document is the vocabulary the machine may name.

Two readings of the same clause, against the same Turtle, produce the same closure document, the same sentence split, the same table class, and the same `ebcov:status`.

## UFO-B ↔ Event-B semantic bridge

gUFO 1.0.0 provides structural endurants, types, events, and situations, while Event-B discharges inductive state-transition invariants and guard-strengthening refinements. Keep the two formalisms ontologically coherent via this correspondence:

| Event-B construct | UFO-B / gUFO 1.0.0 counterpart |
|---|---|
| **Event** (abstract / concrete) | `gufo:EventType` (refinement corresponds to `gufo:EventType` specialization or `gufo:isEventProperPartOf` decomposition) |
| **Carrier set** (`ebcov:subject`) | The class of the modeled entities. Event participants linked via `gufo:participatedIn` must be `gufo:Object`s; other endurant carriers, such as qualities or relators, are not participants via that property |
| **Guard** (enabling condition) | `gufo:SituationType` (`gufo:contributedToTrigger`) |
| **Action** (after-state) | `gufo:SituationType` (`gufo:broughtAbout`), `gufo:wasCreatedIn` / `gufo:wasTerminatedIn`, or a transition across a `gufo:Phase` partition |

**Critical ontological invariant (no transitions on `gufo:AbstractIndividualType`):** By gUFO 1.0.0 (`gufo:AbstractIndividual owl:disjointWith gufo:ConcreteIndividual`), abstract individuals have no spatiotemporal existence and cannot occur or undergo state transitions. Never use a `gufo:AbstractIndividualType` (e.g., an abstract syntactic expression or formal rule) as the `Event` of a behavioral transition. When a behavioral passage attaches to a syntactic construct whose only class in the closure is an `AbstractIndividualType` (or no `gufo:EventType` exists yet):
- **Either** escalate back to `skills/ontologize-spec/SKILL.md` (with user approval) to add the genuine domain `gufo:EventType` (e.g., `TryCatchEvaluation`, `Handshake`) or `gufo:Phase` partition to the ontology, **or**
- Keep `ontology/` unchanged and record `event: none` (a machine-local transition event), using the abstract construct only as an immutable context parameter — never conflate the expression with its execution event.

**OWL-snapshot / Event-B-evolution convention:** Unless a specification explicitly requires coexisting historical snapshots in an OWL A-box (which uses `gufo:TemporaryInstantiationSituation`, `gufo:TemporaryRelationshipSituation`, or `gufo:QualityValueAttributionSituation`), unindexed OWL functional properties describe either immutable properties of a `gufo:Event` or a single-snapshot endurant state, while Event-B models how mutable endurant states evolve across transitions.

## When to use it

Use this skill when someone asks to formalize a specification's behavior in Event-B, to continue an Event-B development, or whether a modeled concept can be refined.

Leave these to the other skills:

- Adding an OWL class (including an escalated domain `gufo:EventType` or `gufo:Phase` partition), choosing an import, or writing a coverage rationale for a state-independent sentence: `skills/ontologize-spec/SKILL.md`.
- A reasoner, SHACL, use-rules, or competency-question failure: `skills/ontology-inconsistency-triage/SKILL.md`.

## What this skill does not change directly

- Do not silently edit `ontology/`, `cq/`, or `cov:status` inside an Event-B pass. Not every before/after sentence warrants a new class; if a genuine domain `gufo:EventType` or `gufo:Phase` partition is missing from the closure, stop and escalate to `ontologize-spec` rather than mis-typing the transition onto an `AbstractIndividualType`.
- Do not add an `owl:imports` merely so a machine can name a class. A class outside the closure document's import closure makes the sentence `recorded` (`Not imported`).
- Do not import `https://hiltonroscoe.com/ns/gufo/eventb-coverage#` from a reasoned module. The registry stays under `eventb/`, beside `ontology/` and `cq/`.
- Do not add a custom translator, shared Event-B theory, or ontology-to-Rodin generator. The translator is `com.hiltonroscoe.gufo.harness.eventb.CamilleToRodin` in `com.hiltonroscoe.gufo:gufo-harness-eventb`. A formula that translator rejects is `recorded` with that rejection as rationale.
- Do not make the Rodin job a required check, and do not edit `gufo-ci` from a specification repository.
- Do not commit verbatim specification text. A rationale is an original sentence naming the clause.
- Do not commit Rodin saves: `.buc`, `.bum`, `.bpr`, `.bps`, `.bpo`, `.bcm`, `.bcc`.

## Closure document

The closure document is one `owl:Ontology`. Choose it before accepting any carrier. Do not choose a different document merely to make a desired class reachable.

1. Find the coverage leaf in `ontology/coverage.ttl` whose `cov:clauseNumber` is this clause. When that leaf has `cov:addressedBy`, the addressed term decides the document.
2. The document is the `owl:Ontology` under `ontology/` that declares that term (`owl:Class`, `owl:ObjectProperty`, `owl:DatatypeProperty`, or `owl:NamedIndividual`). Skip `*-abox.ttl`, `alignment*.ttl`, `references.ttl`, `clauses.ttl`, `coverage.ttl`, `glossary.ttl`, `smoke-test.ttl`, `cq/`, and `eventb/`.
3. When the addressed term is declared only in an ontology this repository imports, the document is the file in this repository that reaches that ontology by `owl:imports` and that no other such file imports. When none reaches it, or more than one reaches it and none imports the others, the sentence is `recorded` listing those document IRIs.
4. When the leaf has no `cov:addressedBy`, collect classes in step-2 documents whose `cov:clauseNumber` equals this clause. One declaring document → that document. Several documents and exactly one class is a `gufo:EventType` → that class's document. Otherwise `recorded`, listing every document IRI. A missing leaf uses this same fallback.
5. Two files declaring the same term → `recorded`, naming both files.

The closure is that document plus every document named by its `owl:imports`, followed transitively. Follow **only** `owl:imports`. Neither `markup:alignsWith`, nor `cit:*` citations, nor the gate's unioned file list widens the closure.

A class whose declaring document lies outside that closure is not a carrier. A sentence whose after-state requires that class is **Not imported** (`recorded`, naming the unimported ontology IRI).

*(Illustrative closure rule: if a specification splits its spine `ontology/foundational.ttl` from a downstream module like `ontology/documents.ttl` or `ontology/protocol.ttl`, a term declared on the spine has only the spine's `owl:imports` closure, whereas a term declared in the downstream module inherits the spine via that module's `owl:imports` chain.)*

A machine uses a carrier by its IRI (`ebcov:subject`). Do not redeclare imported classes or restate imported subclass, disjointness, cardinality, or inherence axioms in the machine.

### Constants, enumerations, and `gufo:Phase` partitions

- **OWL individual enumerations**: A set of constants corresponds to an OWL enumeration when those constants are the exact members of an `owl:oneOf` or closed `owl:AllDifferent` class already in the closure. Copy every member and no other; `ebcov:subject` is that class.
- **OWL `gufo:Phase` partitions**: In UFO-A / gUFO 1.0.0, a phase partition is a set of pairwise disjoint **`gufo:Phase` classes** specializing a `gufo:Kind` (not an `owl:oneOf` enumeration of first-order individuals). When the closure already declares a disjoint `gufo:Phase` partition over a carrier `Kind`, the machine's phase constants correspond 1-to-1 to those `gufo:Phase` class IRIs and `ebcov:subject` is the carrier `Kind` (or phase union).
- **Machine-local state**: When neither an OWL enumeration nor a `gufo:Phase` partition exists in the closure for those constants, they are machine-local state: the row has no subject and the rationale records `carrier: none`.

## Same sentence

Two passages are the same sentence when all five of these match:

- **Event.** The `gufo:EventType` IRI in the closure that types the occurrence, or `none` for a machine-local event (never a `gufo:AbstractIndividualType`). The Rodin label is not the event. Two event classes are two sentences.
- **Carrier.** The endurant/carrier class IRI the changing value belongs to (`ebcov:subject`), or `none`.
- **Enabling condition.** The guard state required before the event may occur. Both empty is a match.
- **After-state.** The value or phase holding after the event. For a formalized row, the after-values are the members named by `ebcov:action` (`:∈ {a, b}` names `a` and `b`; `≔ a` names `a`).
- **Claim.** For a Transition: enabling condition + after-state. For a Classification: relationship (`subclass`, `disjoint`, `cardinality`, `inherence`, `enumeration`, `functional`) + target IRI. For a Shape: `order` or `cycle` + part classes in order. For Undetermined: `unresolved`. For Not imported: `not-imported` + ontology IRI. For a Conflict: `conflict` + bullet number.

The clause number is not one of the five. One clause may contain multiple sentences; multiple clauses may restate one sentence.

An existing `ebcov:EventBCoverage` row under `eventb/` matches when its prefix names the same event, carrier, class, and claim. A legacy formalized row without a prefix matches by subject and whitespace-normalized guards/actions. A legacy refused row without a prefix matches only when its clause number and subject match, its status is the one this passage would receive, and exactly one such row exists. Point at that row and repeat `ebcov:clauseNumber` if absent rather than creating a duplicate row or machine. If multiple rows match, record `recorded` listing the matching row IRIs.

Every new rationale starts with:
`event: <EventType IRI or none>; carrier: <IRI or none>; class: <table class>; claim: <claim>.`

## Procedure

1. **Pin the clause.** Read the clause in `references/`. Use `cov:clauseNumber` as entry point; `skos:definition` alone is not the normative sentence.
2. **Choose the closure document** by the rules above. Split the clause into passages at every change of event, carrier, or table class.
3. **Fold each error code, then classify what remains.** An error code is not its own development:
   - Disables/enables an event → add to the event passage's enabling condition (error class is not `ebcov:subject`).
   - Names only a computed value → classify as its own passage below.
   - Both → disablement wins.

   Ask in order and stop at the first match:

   | Order | Class | When it applies | Status |
   |---|---|---|---|
   | 1 | Already discharged | Five-part identity matches one existing row | No new row; point at it |
   | 1 | Already discharged | Matches more than one row | `recorded`, listing row IRIs |
   | 2 | Undetermined | No single after-state (multiple unchosen outcomes, or implementation-defined / implementation-dependent) | `recorded` (`unresolved`) |
   | 3 | Not imported | After-state or produced value is a class outside the closure | `recorded` (`not-imported` + IRI) |
   | 4 | Shape | Orders or links co-existing individuals with no value produced, consumed, or replaced (part order, cycles, import graphs, clause lists) | `left-in-owl` |
   | 5 | Classification | Timeless structural fact: subclass, disjointness, cardinality, inherence, enumeration, or immutable functional link | `left-in-owl` |
   | 6 | Transition | Distinguishes before-state from after-state, or enables an event only in some states | `machine` or `refinement` below (unless Conflict check matches) |
   | 7 | Undetermined | None of the above | `recorded` (`unresolved`) |

   For a Transition (after Already discharged failed):
   - No `machine` row has this event → status `machine` (new directory).
   - A `machine` row has this event and this after-state is among its after-values → status `refinement` (same directory, `ebcov:refines` = abstract event label).
   - A `machine` row has this event and this after-state is **not** among its after-values → status `machine` (new directory; do not distort the old machine).

4. **Name participants from the closure.** Every carrier IRI comes from the closure (`ebcov:subject`); machine-local state has no subject.
5. **Run the conflict check** on a Transition before writing Camille. On any match → status `recorded`, prefix class `Conflict`, claim `conflict` + bullet number. Do not edit the ontology and do not write Camille for that passage.
6. **Write one development** under `eventb/<name>/` (one context, one abstract machine, optional concrete refinement machine). File stem equals component name. Context does not `EXTENDS` another context. Because `CamilleToRodin` rejects `variant`, a distinct transition is its own abstract event.
7. **Register the passage** in `eventb/*-eventb-coverage.ttl` importing `https://hiltonroscoe.com/ns/gufo/eventb-coverage#` (never imported by reasoned ontology modules). Include `ebcov:clauseNumber`, `ebcov:status`, `ebcov:subject` (if any), `ebcov:rodinComponent`, `ebcov:rodinElement`, exact `ebcov:guard` / `ebcov:action` spellings, and prefixed rationale.
8. **Check locally** with `com.hiltonroscoe.gufo.harness.eventb.CamilleToRodin`. Verify reasoned Turtle never references `eventb-coverage#`. The Rodin CI job discharges the proofs.

`ebcov:status` values: `context`, `machine`, `refinement`, `recorded`, `left-in-owl`.

## Conflict check

A Transition contradicts the ontology when any of these holds (each is a stop → `recorded`, `Conflict`, `conflict <N>`):

1. **Disjointness / split violation:** A carrier set merges two classes the closure keeps disjoint, or splits one class into two carriers without ontological basis.
2. **Identity / token-vs-run conflation:** The machine identifies a syntactic construct with the artifact it produces, a declaration with the context component it initializes, or a query/program text with its execution run. Phases may change; individuals stay distinct.
3. **Namespace redeclaration:** The machine redeclares an imported class in the specification namespace.
4. **Functional property distortion:** The machine turns an immutable OWL `owl:FunctionalProperty` (on an event or single-snapshot endurant) into a conflicting before/after axiom inside OWL. Keep immutable functional links in OWL; represent mutable before/after state transitions as Event-B machine variables (or escalate for `gufo:Temporary*Situation` only if coexisting historical snapshots are needed in OWL).
5. **Enumeration / phase drift:** A context constant copies an OWL enumeration or `gufo:Phase` partition and adds, drops, or renames a member.
6. **Abstract-individual event conflation:** The row sets `event:` to a `gufo:AbstractIndividualType` (or any non-`gufo:EventType` class). Either escalate to `ontologize-spec` to model the domain `gufo:EventType`, or use `event: none` with the abstract construct as a non-mutating parameter.

## Examples (illustrative)

- **Analysis before execution:** Two distinct `gufo:EventType`s (`Analysis` and `Execution`) → two sentences. Their disjointness is `Classification` (`left-in-owl`). Ordering `Execution` after `Analysis` is a `Transition`. An immutable functional result link on `Execution` stays in OWL.
- **Exception / error handling (e.g., try/catch):** The syntactic expression `TryCatchExpression` is a `gufo:AbstractIndividualType` and **cannot** be the `event:` of a transition. Clause ordering among catch branches is `Shape` (`left-in-owl`). Enabling the catch handler after a dynamic error is a `Transition` typed by a domain `gufo:EventType` (e.g., `TryCatchEvaluation`, escalated to `ontologize-spec` if absent) or a machine-local `event: none` taking the expression as an immutable parameter.
- **State-machine phase transitions (e.g., protocol connection lifecycle):** When the closure declares a `gufo:Phase` partition (`Connecting`, `Open`, `Closed` specializing `Connection`), those phases are the carrier phase constants and `ebcov:subject` is `Connection`. Opening/closing events are `Transition`s updating the connection's phase variable.
- **Ordered pipelines & structural cycles:** A list of clauses or content particles co-existing as parts of one structure is `Shape` (`left-in-owl`). Each operational step that consumes one value/stream and produces a new one is a `Transition`.
- **Line-break normalization / entity substitution:** Normalizing character sequences or substituting replacement text changes a carrier's state → `Transition` on the corresponding `gufo:EventType` (e.g., `LineBreakNormalization`). Co-existing reference cycles are `Shape` (`left-in-owl`).
