---
name: ontologize-spec
description: >
  Build a spec-as-domain OWL ontology of a de jure written specification (W3C
  Recommendation, IETF RFC, ISO/IEC standard, Unicode annex, OASIS, or other
  formal language / protocol spec) by the gUFO 1.0.0 method: clause map,
  phased modules, reasoner + SHACL + use-rules gate, and clause coverage.
  Choose how the new ontology refers to an existing one by the reference
  procedure below. A cited edition that is not the edition already axiomatized
  is a citation, not an import. The only alignment property is
  https://hiltonroscoe.com/ns/gufo/markup#alignsWith. Use when the user asks to
  ontologize a spec, start a specification ontology, align two specification
  ontologies, or resolve a cross-standard normative reference. Use
  /ontologize-spec.
metadata:
  short-description: "Ontologize a de jure spec with gUFO 1.0.0"
---

# Ontologize a specification

The specification is the domain. Language constructs, artifacts, norms, and occurrences are modeled as gUFO 1.0.0 classes and individuals grounded in Giancarlo Guizzardi's Unified Foundational Ontology (UFO). A concrete document, message, schema, or execution is an individual of those classes. The ontology is an alignment target and a ground-truth formal model of the specification — not a parser or validator that accepts or rejects arbitrary inputs.

Follow the full `gufo-harness` gate. Do not invent a lighter gate for a "simpler" spec. Repository IRIs use `https://hiltonroscoe.com/ns/gufo/...`. Do not mint `w3id.org` IRIs.

When a gate fails, read `skills/ontology-inconsistency-triage/SKILL.md` and follow it. Only a confirmed mechanical modeling error is fixed without asking. Any reading of the spec that the text does not force — including ambiguous ontological category or rigidity choices — is a stop.

## What gufo-markup owns

`https://hiltonroscoe.com/ns/gufo/markup#` is the shared middle ontology for normative publications and formal languages. Read `gufo-markup/ontology/foundational.ttl` (and `gufo-markup/ontology/requirement-levels.ttl` for BCP 14 / RFC 2119 / RFC 8174 requirements) before adding a class. It owns only:

- publication: `markup:NormativePublication` (`gufo:Kind`, specializing `gufo:Object`) and its disjoint subkinds (`markup:InternationalStandard`, `markup:Recommendation`, `markup:TechnicalCorrigendum`, `markup:Erratum`, and in `requirement-levels.ttl`: `markup:IetfRfc`)
- roles of that one kind: `markup:ReferencedPublication`, `markup:HostSpecification`
- `markup:amends`, from an amending `markup:NormativePublication` (corrigendum, erratum, or updating RFC/standard) to the publication it corrects or updates
- the formal language: `markup:FormalLanguage` (`gufo:AbstractIndividualType`), related by `markup:defines`
- the constraint and the violation: `markup:Constraint`, `markup:Violation` (`gufo:SituationType`), `markup:violates`, and `markup:violationSubject` (range `gufo:ConcreteIndividual`, so both endurant and event violations are legal)
- BCP 14 requirement levels (`markup#requirement-levels`): `markup:RequirementLevel` (`mustLevel`, `mustNotLevel`, `shouldLevel`, `shouldNotLevel`, `mayLevel`), `markup:hasRequirementLevel`, and `markup:Bcp14CaseRule`
- the one alignment property, `markup:alignsWith`

Domain constructs (element, attribute, document, packet, message, parse, code point, content model, entity, declaration, conformance) stay in the specification ontology. Do not add a second publication kind — if a standards body (e.g., Unicode Consortium, OASIS, IEEE, ECMA) needs a distinct publication subkind, subclass `markup:NormativePublication` as a `gufo:SubKind`. A specification error is a subclass of `markup:Violation`. A specification language is a subclass of `markup:FormalLanguage`. The publication that states the language is a `gufo:Object`; the language is a `gufo:AbstractIndividual`.

Every specification spine imports `http://purl.org/nemo/gufo#` and `https://hiltonroscoe.com/ns/gufo/markup#` (plus `https://hiltonroscoe.com/ns/gufo/markup#requirement-levels` when classifying constraints by BCP 14 strength). Those foundational imports are not reference-table rows.

## The one alignment property

Related, different identity uses one property and no other:

`https://hiltonroscoe.com/ns/gufo/markup#alignsWith`

It is declared once in `gufo-markup/ontology/foundational.ttl` and must never be redeclared in a specification ontology:

```turtle
markup:alignsWith a owl:ObjectProperty ;
    rdfs:label "aligns with"@en ;
    skos:definition "Relates a class (punned as a gufo:Type individual) to a class in another ontology that names the same idea under different constraints. The property does not imply rdfs:subClassOf."@en ;
    rdfs:domain gufo:Type ;
    rdfs:range gufo:Type .
```

Because `markup:alignsWith` is an `owl:ObjectProperty` over `gufo:Type` individuals, it operates via **OWL 2 punning**: both subject and object are classes acting as `gufo:Type` individuals, never concrete first-order individuals (`gufo:Individual owl:disjointWith gufo:Type`). Do not declare a second `alignsWith` property in any specification namespace. An alignment triple does not copy axioms and is never `rdfs:subClassOf`.

## gUFO 1.0.0 modeling rules for de jure specifications

Stereotype and classify every domain class strictly according to gUFO 1.0.0 (`http://purl.org/nemo/gufo#`), Guizzardi's UFO-A/B/C principles, and `gufo-harness/docs/gufo-use-rules.md`.

### 1. Four-way artifact disambiguation (before choosing a particular)

Specifications routinely overload one noun across four ontologically distinct categories. Settle which one each class models before writing axioms:

| Category | gUFO particular & stereotype | Use for | Do NOT put here |
|---|---|---|---|
| **Abstract mathematical structure** | `gufo:AbstractIndividual` / `gufo:AbstractIndividualType` | Formal languages, grammars, code points, abstract characters, tuples/expanded names, quality values (`gufo:QualityValue`), closed keyword/level enumerations | States/situations, removals/events, mutable bindings, concrete documents or messages |
| **Concrete syntactic / information token** | `gufo:FunctionalComplex`, `gufo:FixedCollection`, or `gufo:VariableCollection` + endurant stereotype | Concrete documents, elements, messages, packets, trees, fixed/variable collections of tokens | Abstract formal languages, processing executions |
| **Social / normative work or software agent** | `gufo:Object` + endurant stereotype (with `rdfs:comment` containing `"no finer gUFO class"` explaining why `FunctionalComplex`/`Collection`/`Quantity` do not apply, e.g., UFO-C social object or agent) | Normative publications, standards, processors, parsers, user agents, engines | Concrete document tokens (use `FunctionalComplex`), processing runs (use `Event`) |
| **Occurrence vs. State of affairs** | `gufo:Event` / `gufo:EventType` (occurrences, processes, transitions, removals, normalizations) vs. `gufo:Situation` / `gufo:SituationType` (violations, states, absences, trigger/result snapshots) | Parsing runs, normalization steps, handshakes, undeclarations (`Event`); constraint violations, absence states, conformance snapshots (`Situation`) | Processors/engines (they are `Object`s participating in events via `gufo:participatedIn`) |

### 2. Choosing the right `gufo:EndurantType` stereotype (UFO-A / OntoUML)

Every endurant class must declare its asserted particular (`rdfs:subClassOf`) AND an asserted `rdf:type` stereotype matching its rigidity and sortality:

- **Sortals** (carry a uniform principle of identity; **every sortal must specialize one and only one `gufo:Kind`** — never two distinct `gufo:Kind`s):
  - **`gufo:Kind`** (rigid, supplies identity): top-level identity-bearing class. Cannot specialize another sortal.
  - **`gufo:SubKind`** (rigid, carries identity): essential specialization of a `Kind` (or another `SubKind`). An instance cannot gain or lose this type without ceasing to exist.
  - **`gufo:Phase`** (anti-rigid, intrinsic, relationally independent): contingent intrinsic state of a `Kind`. Always model phases in a **disjoint partition** of ≥2 sibling `gufo:Phase` classes (e.g., `OpenConnection` / `ClosedConnection`).
  - **`gufo:Role`** (anti-rigid, relationally dependent): contingent specialization held only while participating in an external relationship (e.g., `ReferencedPublication`, `HostSpecification`).
- **Non-Sortals** (disperse across multiple `gufo:Kind`s; cannot supply identity and **cannot specialize any Sortal**):
  - **`gufo:Category`** (rigid): essential properties shared by multiple `Kind`s.
  - **`gufo:Mixin`** (semi-rigid): essential to some instances, contingent to others across multiple `Kind`s.
  - **`gufo:PhaseMixin`** (anti-rigid, intrinsic): contingent intrinsic properties across multiple `Kind`s.
  - **`gufo:RoleMixin`** (anti-rigid, relational): contingent relational properties across multiple `Kind`s.
- **Forbidden specializations (enforced by SHACL)**: Rigid/semi-rigid types (`Kind`, `SubKind`, `Category`, `Mixin`) cannot specialize anti-rigid types (`Role`, `Phase`, `RoleMixin`, `PhaseMixin`). Non-sortals cannot specialize sortals. `Kind`s cannot specialize other sortals.
- **Conformance-class rigidity policy**: State explicitly in the module comment whether modeled artifacts are treated as **immutable syntactic tokens** (where conformance classes like `WellFormedDocument` are rigid `gufo:SubKind`s) or **mutable / schema-relative artifacts** (where validity/conformance classes are anti-rigid `gufo:Role`s or `gufo:Phase`s). Be consistent across the specification.

### 3. Aspects, Relators, Qualities, Meronymy, and Powertypes

- **Intrinsic vs. Extrinsic Modes**:
  - **`gufo:IntrinsicMode`** (`gufo:inheresIn` one bearer): structured non-measurable intrinsic aspects (e.g., an attribute, a declaration, a disposition).
  - **`gufo:ExtrinsicMode`** (`gufo:inheresIn` one bearer AND `gufo:externallyDependsOn` another endurant): reified one-sided externally dependent aspects (e.g., a hyperlink anchor, an IDREF, a unilateral normative obligation).
- **Relators & Material Relations**:
  - **`gufo:Relator`** (`gufo:mediates` ≥2 endurants): truthmaker of a material relation (e.g., a namespace binding, a session, a subscription, a bilateral commitment). When also asserting a direct shortcut `owl:ObjectProperty` between mediated endurants, type that property as `gufo:MaterialRelationshipType` and link it to the relator class via `gufo:isDerivedFrom`.
- **Qualities vs. Quality Values**:
  - A **`gufo:Quality`** is an individualized trope (`gufo:Endurant` inhering in any `gufo:ConcreteIndividual`, typically an object or event). Its value is a **`gufo:QualityValue`** (`gufo:AbstractIndividual`, or an `rdfs:Literal`). Never stereotype a value/quale as `gufo:Quality`!
  - Every `gufo:Quality` class must specify its value using a gUFO 1.0.0 pattern: (a) `gufo:hasQualityValue` (or datatype subproperty), (b) `gufo:hasReifiedQualityValue` (or object subproperty to `gufo:QualityValue`), (c) `gufo:hasAssociatedQualityValueType` (pointing to a `gufo:QualityValue` subclass), or (d) `gufo:QualityValueAttributionSituation` (`gufo:concernsQualityType` — canonical for mutable qualities).
- **Meronymy & Constitution**:
  - Use `gufo:isComponentOf` for heterogeneous functional parts (`FunctionalComplex`), `gufo:isCollectionMemberOf` / `gufo:isSubCollectionOf` for collections (`FixedCollection` vs. `VariableCollection`), `gufo:isSubQuantityOf` for quantities, and `gufo:constitutes` when a lower-level substrate realizes an artifact (e.g., character sequence constituting a token).
  - **OWL 2 DL caveat**: Because `gufo:isProperPartOf` (and `gufo:historicallyDependsOn`) are transitive, OWL 2 DL forbids cardinality or irreflexivity restrictions on them or their transitive subproperties (`gufo.ttl`). Use a non-transitive subproperty when cardinality is required.
- **Complete MLT* Powertype Pattern**:
  - When a specification defines schema/type declarations that classify first-order tokens (e.g., `ElementType` categorizing `Element`), assert **all four facets** on the higher-order powertype:
    1. `rdf:type owl:Class , owl:NamedIndividual , gufo:Type`
    2. `rdfs:subClassOf gufo:EndurantType` (or `gufo:Type`) so its instances are inferred to be `gufo:Type`s (and disjoint from `gufo:Individual`)
    3. `gufo:partitions <BaseKind>` when every base instance instantiates **exactly one** specific type (enforcing pairwise disjointness via SHACL), or `gufo:categorizes <BaseKind>` when types may overlap
    4. On each specific type `T`, assert **both** facets explicitly: `T a <Powertype> ; rdfs:subClassOf <BaseKind>` (HermiT does not infer one facet from the other under OWL 2 punning). If you also declare a syntactic link like `hasElementType`, document that OWL 2 DL punning does not link `x hasElementType T` to `x rdf:type T`.

## Pin the source, then the links

1. Name the edition and every document it incorporates by reference, including each alternative the text leaves implementation-defined. Write that list in `docs/clause-map.md` before any class. Extract the text with the repo extractor (`gufo-harness-html` or `gufo-harness-pdf`). Build a leaf-clause manifest (`ontology/clauses.ttl`). Write a clause-to-phase map before any class.
2. For every incorporated document, and for every construct that also exists in an ontology already in the family, run the reference procedure below and write the chosen row in the clause map and module comment before the first axiom.
3. Definitions in committed Turtle are original wording. Record clause numbers and token names. Do not commit verbatim specification text.

`rdfs:subClassOf` means every instance of the child is an instance of the parent and satisfies the parent's class constraints. For sortal-to-sortal narrowing, both must also share the same principle of identity; a non-sortal parent need not provide one. Use subclassing only when these conditions hold. Pointing at another spec is not a reason to subclass. One spec usually needs several rows. Neither spec ontology depends on the other unless the row is an import.

## Reference procedure

Run the tests in order. The first test that matches is the row. Do not pick a later row because it sounds closer. Write the row in the clause map, then copy it into the module comment before any axiom of the dependent spec.

Compare editions as follows. The cited edition is the bibliographic entry in the subject. If that entry names one dated edition, the cited edition is that title and date. If the entry says the edition is implementation-defined, or names an alternative the ontology does not model (e.g., XML 1.0 or XML 1.1), the cited edition is that alternative — it does not equal any single modeled edition. The modeled edition is the edition string in the target ontology's spine comment. The strings match only when they name the same document, the same edition, and the same date, and the entry is not an implementation-defined alternative. "Use the latest version" does not make the strings match.

### Tests

**T1. Named shared model.** The document is a shared data-model / core-library owner in the family (check `HiltonRoscoe/gufo-ci/deps.yaml` and existing `HiltonRoscoe/gufo-*` repositories; canonical examples include `grove#` in `gufo-grove`, `xdm#` in `gufo-xdm31`, `serialization#` in `gufo-serialization31`, `xpath-functions#` if absent, `uri#` in `gufo-rfc3986-uri`, `utf8#` in `gufo-rfc3629-utf8`, `abnf#` in `gufo-rfc5234-abnf`). The clause map names the owner IRI before any class of the dependent spec.

- **The owner repository exists (and its modeled edition matches or satisfies T3):** The row is **shared model**. The dependent `owl:imports` the owner IRI and uses its classes directly without redeclaring them in the specification namespace.
- **No owner repository exists yet:** The owner is still this row, and the module does **not** `owl:imports` the IRI. Leaves that would use those classes are `recorded`, with a rationale naming the missing owner IRI. Do not declare those classes in the specification namespace and do not assert individuals of them.

**T2. Cited edition is not the modeled edition.** An ontology exists, and the edition test above fails (including an ontology of edition A when the subject incorporates edition B of the same standard). The row is **citation**, not an import and not a subclass. The spine does not `owl:imports` that ontology. If the subject also has a construct of the same idea, state `markup:alignsWith` in a separate alignment module without importing the other ontology. Write both edition strings in `ontology/references.ttl` using `https://hiltonroscoe.com/ns/gufo/citation#` (`cit:citedEdition`, `cit:modeledBy`, `cit:modeledEdition`). `ontology/references.ttl` imports `https://hiltonroscoe.com/ns/gufo/citation#`; the reasoned spine does **not**. Never declare those citation properties in the specification namespace or add `markup:modeledBy`.

**T3. The subject says the modeled axioms hold.** The bibliographic string is not identical, and the subject text explicitly states that the axioms of the modeled edition hold for every edition it allows (e.g., Namespaces in XML 1.0 Appendix D aligns with every XML 1.0 edition, so `gufo-xmlns` imports `https://hiltonroscoe.com/ns/gufo/xml#`). A recommendation to "use the latest version" is not T3. When T3 matches, continue at T5 with that ontology.

**T4. Citation.** Either no ontology exists and T1 did not match, or the subject names the document and has no construct that is the same idea as a class of that document. The row is **citation**: an individual of `markup:ReferencedPublication`. Declare no classes for that document in the specification namespace. Do not use `markup:amends` for a citation of a different standard.

**T5. Matching edition (or T3 matched) and shared construct.** Choose one of the three construct rows. Before the axiom, write one sentence: either `"no owner axiom is false of this class"` or `"this owner axiom is false: <the axiom>"`.

| Row | The sentence | Write | Gate check |
|---|---|---|---|
| **Same construct** | No owner axiom is false, and the dependent does not need a new class | `owl:imports` the owner and use its IRI. Add axioms only when they do not contradict the import | Import closure stays coherent |
| **Narrowing, same kind** | No owner axiom is false, every instance of the new class is an instance of the owner class, and both share the same identity principle | `rdfs:subClassOf` or `owl:equivalentClass`, plus the extra axioms | A catalog negative (`cq:form` `disjoint` or `inconsistency`) proving the parent feature the child forbids cannot hold |
| **Related, different identity** | Names an owner axiom false of the new class (or a different identity principle) | New IRI in the specification namespace + `markup:alignsWith` in a separate alignment module. Never `rdfs:subClassOf` | A catalog negative (`cq:form` `disjoint` or `inconsistency`) for the forbidden subclass. An ASK false only by OWA does not pass |

If you cannot name a false owner axiom (or distinct identity principle), the row is **Same construct** or **Narrowing**. Do not mint a duplicate class merely to avoid an import. An alignment module is the only module that states `markup:alignsWith`, and it never turns a T2 citation into an `owl:imports`.

### Illustrative reference precedents

- **Different identity (XML vs. SGML, syntax token vs. language construct):** XML rejects SGML constraints (`CONCUR`, omitted tags, SGML declaration), so `xml1:Element` is not a subclass of `sgml:Element`; they relate via `markup:alignsWith`. Likewise, a language construct (e.g., an XSLT template, XQuery function declaration, or JSON value) is never a subclass of the syntax token (`xml1:Element`, character sequence) that serializes it.
- **Edition mismatch (T2):** When spec A cites edition X of spec B while the family ontology models edition Y (or allows implementation-defined alternatives like XML 1.0 or 1.1), record both edition strings in `ontology/references.ttl` via `cit:*`, do not import spec B's ontology in the spine, and use `markup:alignsWith` in the alignment module if constructs correspond.
- **Narrowing, same kind (T3/T5):** When editions match (or T3 holds) and all parent axioms remain true (e.g., `xmlns11:NamespaceWellFormedDocument` specializing `xml11:Document`), import the parent ontology and subclass it with an explicit rigidity policy (`SubKind` vs. `Role`).
- **Corrigendum / updating RFC of the subject spec:** Same ontology, new coverage leaves, and an amending publication individual (`markup:TechnicalCorrigendum`, `markup:Erratum`, or updating `markup:IetfRfc`) that `markup:amends` the base publication. A new edition that falsifies existing axioms is a new ontology version.

## Build

Reuse the `gufo-harness` gate: OWL 2 DL profile, HermiT consistency and coherence (no unsatisfiable named class), gUFO SHACL shapes (including Unique Principle of Identity and transitive hierarchy checks), the gUFO use-rules audit, the reference audit, the competency catalog, and clause coverage for every leaf.

Each competency question is `https://hiltonroscoe.com/ns/gufo/cq#Question` with `cq:form` `entailment`, `inconsistency`, or `disjoint`. Open-world negative entailments (including `expectedCount 0`) fail. Add SHACL when a structural constraint (order, tree shape, cardinality over transitive parts) exceeds OWL 2 DL. If neither OWL nor SHACL can state a constraint, record it with a rationale naming the expressivity limit — never a boilerplate rationale. For behavioral / state-transition sentences, read `skills/eventb-spec-reading/SKILL.md`.

Coverage status is one of `encoded` (a `cov:clauseNumber` annotation on the term), `term-encoded`, `shacl-encoded`, `regex-encoded`, `recorded` plus a non-boilerplate rationale, or `not-applicable` for a numeric limit.

Phases, in order:

1. **Smoke.** The gate is green on an ontology importing gUFO, `gufo-markup`, and the prerequisites chosen above.
2. **Spine.** One gUFO category per top concept. Settle the 4-way artifact disambiguation and rigidity policy before axioms. Apply the complete MLT* powertype pattern where schemas declare types over tokens (`rdf:type gufo:Type`, `rdfs:subClassOf gufo:EndurantType`, `gufo:partitions`/`gufo:categorizes`, both facets asserted on each specific type). Use a closed class enumeration (`owl:oneOf` + `owl:AllDifferent`) for fixed keyword sets.
3. **Clause modules.** One module per phase in the clause map. Each module imports what it uses and has a small example A-box making its CQs non-vacuous, including at least one negative (`inconsistency` or `disjoint`). Re-extract the pinned edition when the clause map gains a leaf and commit the matching `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`.
4. **Integration.** Reason over the full import closure, prerequisites included. Run the gate check for every reference decision. Publication check: zero verbatim spec quotes (`specQuote` count is 0).

Give the spec its own namespace and prefix. Modules of that spec import one another. Never add a specification's classes to another specification's namespace.

Stereotype every class per `gufo-harness/docs/gufo-use-rules.md`.

## Lock each reference with two questions

For every reference row you chose:

- **Positive:** the individual is inferred to have the intended type or relation.
- **Negative:** a constraint the later spec rejects is excluded via `inconsistency` or `disjoint`.

If the negative question fails, the relation is wrong — change the row. Never weaken an axiom in a prerequisite ontology to force a subclass through.

## Stop and ask

Stop before axiomatizing when:

- A parent axiom may be false in the new spec and the chosen row is import, subclass, or alignment.
- A named shared model is about to be re-axiomatized in the specification namespace.
- The spec is ambiguous about a construct's ontological category (token vs. abstract structure vs. event) or rigidity (`SubKind` vs. `Role`/`Phase`).
- The only way to finish a clause is to paste verbatim specification text.
- A normative production would be closed by a boilerplate `"recorded"` rationale.

## Rationalizations

| Excuse | What to do |
|---|---|
| "Spec B evolved from Spec A, so subclass Spec A's classes" | Check T2/T5. If Spec B drops or alters any axiom of Spec A, do not subclass — use `markup:alignsWith` in an alignment module |
| "Importing the whole cited standard is the reference" | Import only when editions match (or T3 holds) and axioms hold. Otherwise use `cit:*` citation or an alignment module |
| "The cited edition is close enough to import" | T2. Record both edition strings in `ontology/references.ttl` via `cit:*`, no spine import, no subclass |
| "A state, removal, or binding doesn't fit Object, so put it under AbstractIndividual" | States/absences are `gufo:Situation`; removals/transitions are `gufo:Event`; associations/bindings are `gufo:Relator` or `gufo:ExtrinsicMode`. Reserve `AbstractIndividual` for timeless mathematical structures |
| "I'll declare alignsWith locally until markup has it" | One IRI (`markup:alignsWith`), declared in `gufo-markup` only |
| "The clause is recorded, so the phase is done" | Every normative requirement or production needs an encoded term or a rationale naming the exact expressivity limit or missing shared owner |
| "The language construct is the syntax token that serializes it" | Separate the syntactic token (`FunctionalComplex`) from the semantic construct (`markup:alignsWith`, never `rdfs:subClassOf`) |
| "A powertype only needs `rdf:type gufo:Type`" | Also assert `rdfs:subClassOf gufo:EndurantType` (or `gufo:Type`), use `gufo:partitions` when types are mutually exclusive, and assert both punned facets on every specific type |
