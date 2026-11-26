# XQuery 1.0 and XPath 2.0 Formal Semantics clause map

Pin: XQuery 1.0 and XPath 2.0 Formal Semantics (Second Edition), W3C Recommendation 14 December 2010, revised 7 September 2015. The file is `references/REC-xquery-semantics-20101214.html`. Namespace `https://hiltonroscoe.com/ns/gufo/xqsem#`. Prefix `xqsem`.

This recommendation is the denotational semantics of XQuery 1.0 and XPath 2.0. It is the alignment target for later XPath and XQuery ontologies. It is not those languages. A judgment is a situation. An inference rule is not an OWL axiom. OWL 2 DL has no hypothetical judgment, so a rule leaf is `recorded` and the rationale names that limit. No specification sentence is copied.

The spine imports gUFO and markup only. No domain class is declared on the spine. Domain classes are in `ontology/language.ttl`. Alignment is `ontology/alignment.ttl`. Citation records are `ontology/references.ttl`, which imports `https://hiltonroscoe.com/ns/gufo/citation#`. The reasoned modules do not.

## Incorporated documents

These rows are the reference decisions. They are copied into the language-module comment before any axiom.

| Document | Cited edition | Ontology and modeled edition | Test and row |
|---|---|---|---|
| XDM | XQuery 1.0 and XPath 2.0 Data Model (XDM) (Second Edition), 14 December 2010 | `https://hiltonroscoe.com/ns/gufo/xdm#` models XQuery and XPath Data Model 3.1, 21 March 2017 | T1, then a false owner axiom. Do not import. Do not subclass. Do not declare item, node, sequence, or atomic value. The axioms are `xdm:FunctionItem rdfs:subClassOf xdm:Item`, `xdm:Item rdfs:subClassOf` the union of `xdm:Node`, `xdm:FunctionItem`, and `xsddt:AtomicValue`, and the definition "A node, a function item, or an atomic value." A 2010 formal value is a node or an atomic value. A function item is not one. |
| Functions and operators | XQuery 1.0 and XPath 2.0 Functions and Operators (Second Edition), 14 December 2010 | `https://hiltonroscoe.com/ns/gufo/xpath-functions#` models XPath and XQuery Functions and Operators 3.1, 21 March 2017 | T1, then a false owner axiom. Do not import. The axiom is `fo31:FunctionSignature rdfs:subClassOf xdm:FunctionItem`, definition "A signature that implementations make available as a function item." A 2010 function is not a function item. `xqsem:AuxiliaryFunction` aligns with that signature and names the axiom. |
| Serialization | XSLT 2.0 and XQuery 1.0 Serialization (Second Edition), 14 December 2010 | `https://hiltonroscoe.com/ns/gufo/serialization#` models XSLT and XQuery Serialization 3.1, 21 March 2017 | T1, then a false owner axiom. Do not import. Do not declare an output method. The axiom is `ser31:JsonOutputMethod rdfs:subClassOf ser31:OutputMethod`, definition "The named method for writing one XDM sequence as JSON text." The 2010 serialization recommendation has no JSON method. |
| XML 1.0 | XML 1.0 (Fifth Edition), 26 November 2008 | `https://hiltonroscoe.com/ns/gufo/xml#` models that same document, edition, and date | Editions match. T4. The recommendation names XML and has no construct that is an element or a document. Formal values are data-model values, not markup constituents. Citation. Not an import. Not a subclass. |
| Namespaces in XML 1.1 | Namespaces in XML 1.1, undated, latest-version link `http://www.w3.org/TR/xml-names11/` | `https://hiltonroscoe.com/ns/gufo/xmlns11#` models Namespaces in XML 1.1 (Second Edition), 16 August 2006 | T2. The entry is not that dated edition. Not an import. Not a subclass. |
| XML Schema structures | XML Schema Part 1: Structures Second Edition, 28 October 2004 | `https://hiltonroscoe.com/ns/gufo/xsdstr#` models W3C XML Schema Definition Language (XSD) 1.1 Part 1: Structures, 5 April 2012 | T2. Not an import. No schema component is declared here. Appendix D is an inductive mapping and is `recorded`. |
| XML Schema datatypes | XML Schema Part 2: Datatypes Second Edition, 28 October 2004 | `https://hiltonroscoe.com/ns/gufo/xsddt#` models W3C XML Schema Definition Language (XSD) 1.1 Part 2: Datatypes, 5 April 2012 | T2. Not an import. No datatype class is declared here. A formal type expression is not a schema datatype. |
| XQuery 1.0 | XQuery 1.0: An XML Query Language (Second Edition), 14 December 2010 | `https://hiltonroscoe.com/ns/gufo/xquery#` at `c99fe3e18f7c6c388a0f9e24cd2f240938327009` models XQuery 3.1, 21 March 2017 | T2. Not the edition this recommendation judges. Not an import. Not a subclass. Where an owner axiom is false, `markup:alignsWith` names it. |
| XPath 2.0 | XML Path Language (XPath) 2.0 (Second Edition), 14 December 2010 | `https://hiltonroscoe.com/ns/gufo/xpath31#` at `79d121dc5f70b133af6bcdb95d25af9c63d07fcf` models XPath 3.1, 21 March 2017 | T2. Not the edition this recommendation judges. Not an import. Not a subclass. Expression classes stay here. The procedure does not say to use the 3.1 IRI. |
| XPath 1.0 | Mentioned only so that backward-compatibility rules are out of scope. 16 November 1999 | `https://hiltonroscoe.com/ns/gufo/xpath10#` models XPath 1.0, 16 November 1999 | The semantics in this recommendation are for the case in which those rules are not in effect. Not an import. `xqsem:CompatibilityMode` is not a subclass of the 1999 language. |

`gufo-xpath31` and `gufo-xquery31` fail the edition test against this recommendation. Their tests do not match an import.

## False axioms named by the alignment

| 2010 object | Owner axiom that is false of it |
|---|---|
| `xqsem:XPath20Language` | `xpath31:XPath31Language` definition "The formal language defined by the XPath 3.1 recommendation of 21 March 2017." The comment says a different edition is a different language. |
| `xqsem:XQuery10Language` | `xquery31:XQuery31Language` definition "The formal language defined by the XQuery 3.1 recommendation. It embeds XPath 3.1 and supplies the static context and the dynamic context." This language embeds XPath 2.0. |
| `xqsem:CoreExpression` and each core form | `xpath31:Expression` definition "An XPath 3.1 expression. Its value is one sequence." The comment says that sequence may contain function items, maps, and arrays. A 2010 denotation does not. |
| `xqsem:SurfaceFLWOR` | `xquery31:FlworExpression` definition "An expression that builds a stream of tuples from for, let, and window clauses, then filters, counts, groups, and orders that stream." A 2010 FLWOR has no window, count, or group clause. Normalization yields nested core `for` and `let`. |
| `xqsem:CoreFunctionCall` | `xpath31:hasFunction rdfs:range xdm:FunctionItem`. A 2010 call does not denote a function item. |
| `xqsem:StaticEnvironment` | `xquery31:XQueryStaticContext` definition "It has every component of an XPath 3.1 static context." A 2010 static environment does not. |
| `xqsem:DynamicEnvironment` | `xpath31:DynamicContext` definition "including every static-context component." Those components are the 3.1 components. |
| `xqsem:StaticTypeError` | `xpath31:TypeError rdfs:subClassOf xpath31:DynamicError`, and the comment "The error situation is still a dynamic error." Failure of the static typing judgment is not a dynamic error. |
| `xqsem:FormalSequenceType` | `xpath31:SequenceType` comment "item tests, function tests, map tests, and array tests are sequence types." A 2010 formal sequence type has no function test, map test, or array test. |
| `xqsem:AuxiliaryFunction` | `fo31:FunctionSignature rdfs:subClassOf xdm:FunctionItem`. |
| `xqsem:FormalSemanticsProcessor` | `xquery31:XQueryProcessor` definition "It also analyzes and evaluates the XPath 3.1 expressions the query embeds." |
| `xqsem:CompatibilityMode` and `xqsem:StaticTypingFeature` | `owl:qualifiedCardinality 1` on `gufo:inheresIn` restricted to `xpath31:XPathProcessor`, whose definition is a processor of XPath 3.1. |
| `xqsem:StaticAnalysis` | `xpath31:StaticAnalysis` definition "An event in which a processor analyzes one expression." Analysis of a module applies a prolog. |
| `xqsem:ModuleEvaluation` | `xquery31:hasQueryResult rdfs:range xdm:Sequence`, together with the item union that includes `xdm:FunctionItem`. A 2010 result is not a function item. |
| `xqsem:Atomization` | `xpath31:Atomization` comment "A function item has no typed value, and atomizing one raises a type error." A 2010 atomization has no function-item case. |
| `xqsem:Focus` | `xpath31:contextItem rdfs:range xdm:Item`, and `xdm:Item` includes a function item. A 2010 context item is not a function item. |
| `xqsem:FunctionDeclaration` | `xquery31:FunctionDeclaration` definition "The function item is the XDM class." A 2010 function declaration does not denote a function item. |
| `xqsem:CoreValidateExpression` | `xquery31:ValidateExpression` is an XPath 3.1 expression whose value is one sequence that may contain a function item, a map, or an array. A 2010 core validate expression does not. |
| `xqsem:CoreExtensionExpression` | `xquery31:ExtensionExpression` is an XPath 3.1 expression whose value is one sequence that may contain a function item, a map, or an array. A 2010 core extension expression does not. |
| `xqsem:VariableDeclaration` | `xquery31:VariableDeclaration` says the bound value is one sequence, and that sequence may hold a function item. A 2010 variable value is not a function item. |

Each row above is also an `rdfs:comment` on the `markup:alignsWith` axiom in `ontology/alignment.ttl`. This table is not the only record.

`xqsem:QueryModule` aligns with `xquery31:Query`, `xqsem:LibraryModule` with `xquery31:LibraryModule`, and `xqsem:Prolog` with `xquery31:Prolog`. The five 2010 policy classes align with `xquery31:BoundarySpacePolicy`, `xquery31:ConstructionMode`, `xquery31:OrderingMode`, `xquery31:EmptyOrderMode`, and `xquery31:CopyNamespacesMode`. Those ideas are the same. The modeled edition is 21 March 2017, so none is a subclass and none is an import.

`xqsem:Axis` aligns with `xpath31:Axis`. The thirteen axes, including the namespace axis, are the 2010 set, and the 2017 equivalent class of those thirteen is not false. The class is still not imported and not a subclass, because the modeled language is XPath 3.1, 21 March 2017.

## Phases

| Phase | Module | What it holds |
|---|---|---|
| P1 | `ontology/foundational.ttl` | Spine. No domain class. |
| P2 | `ontology/language.ttl` | Languages, judgments, environments, core forms, errors, events. |
| P2 | `ontology/alignment.ttl` | `markup:alignsWith` only. |
| P2 | `ontology/references.ttl` | Citation records. Not reasoned. |

## Leaf rules applied

A heading with no child heading is a leaf. The extractor's section id is the clause number when that id occurs once. A repeated slug, including the empty heading slug `section`, gains `-1`, `-2`, and so on, in document order. Grammar boxes and inference-rule headings are leaves. A grammar box is `recorded`: OWL 2 DL has no production operator. An inference rule is `recorded`: OWL 2 DL has no hypothetical judgment. Value, schema, and function-body leaves name the missing or rejected owner. Encoded leaves name a class in this namespace.
