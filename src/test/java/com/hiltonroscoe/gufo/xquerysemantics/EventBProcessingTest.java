package com.hiltonroscoe.gufo.xquerysemantics;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The processing model is the one Event-B development. Every coverage leaf
 * is named by that development or by the obligations registry.
 */
class EventBProcessingTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final Pattern CLAUSE = Pattern.compile("(?:cov|ebcov):clauseNumber \"([^\"]+)\"");
    private static final String COVERAGE_IRI = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final List<String> PHASES = List.of(
            "idle", "prologReady", "exprNormalized", "bodyNormalized", "exprTyped", "bodyTyped",
            "staticFailed", "done", "dynamicFailed");
    private static final List<String> COMPAT = List.of("rulesOff", "rulesOn");
    private static final List<String> SUPPORT = List.of("supported", "unsupported");

    private static Path development;

    @BeforeAll
    static void translate() throws Exception {
        development = CamilleProject.generate(ROOT.resolve("eventb/processing-model"));
    }

    @Test
    void everyLeafIsInAnEventBRegistry() throws Exception {
        Set<String> leaves = clauses(Files.readString(ROOT.resolve("ontology/coverage.ttl"), StandardCharsets.UTF_8));
        String obligations = Files.readString(ROOT.resolve("eventb/obligations-coverage.ttl"), StandardCharsets.UTF_8);
        String processing = Files.readString(ROOT.resolve("eventb/processing-model-coverage.ttl"), StandardCharsets.UTF_8);
        assertFalse(obligations.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xqsem#"));
        assertFalse(processing.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xqsem#"));
        assertTrue(obligations.contains(COVERAGE_IRI));
        assertTrue(processing.contains(COVERAGE_IRI));
        assertFalse(obligations.contains("ebcov:status \"machine\""));
        assertFalse(obligations.contains("ebcov:status \"refinement\""));
        assertFalse(obligations.contains("ebcov:status \"context\""));
        Set<String> covered = new LinkedHashSet<>();
        covered.addAll(clauses(obligations));
        covered.addAll(clauses(processing));
        Set<String> missing = new LinkedHashSet<>(leaves);
        missing.removeAll(covered);
        assertEquals(Set.of(), missing);
        for (String file : List.of(
                "ontology/foundational.ttl",
                "ontology/foundational-abox.ttl",
                "ontology/language.ttl",
                "ontology/language-abox.ttl",
                "ontology/alignment.ttl")) {
            String text = Files.readString(ROOT.resolve(file), StandardCharsets.UTF_8);
            assertFalse(text.contains(COVERAGE_IRI), file);
        }
    }

    @Test
    void flagsRefineTheProcessingModel() throws Exception {
        String registry = Files.readString(
                ROOT.resolve("eventb/processing-model-coverage.ttl"), StandardCharsets.UTF_8);
        Set<String> ids = EventBText.check(development, registry, "xqsem:EventB-");
        for (String id : List.of(
                "xqsem:EventB-normalize",
                "xqsem:EventB-analyze",
                "xqsem:EventB-evaluate",
                "xqsem:EventB-evaluateModule",
                "xqsem:EventB-prepare",
                "xqsem:EventB-glue-static",
                "xqsem:EventB-glue-dynamic")) {
            assertTrue(ids.contains(id), id);
        }
        Map<String, EventSpec> concrete = events(development.resolve("ProcessingModel_flags.bum"));
        assertEquals("phase=staticFailed\u21d4staticTypeError=TRUE", concrete.get("glue_static").predicate);
        assertEquals("phase=dynamicFailed\u21d4dynamicError=TRUE", concrete.get("glue_dynamic").predicate);
        assertEquals("normalize", concrete.get("normalize_expr").refines);
        assertEquals("normalize", concrete.get("normalize_body").refines);
        assertEquals("analyze", concrete.get("analyze_expr_fail").refines);
        assertEquals("evaluate", concrete.get("evaluate_expr_typed_ok").refines);
        assertEquals("evaluateModule", concrete.get("evaluate_module_typed_fail").refines);
        assertEquals("prepare", concrete.get("prepare_rules").refines);

        assertEquals(Set.of("prepare_rules", "normalize_expr"), enabled(concrete, "idle", "rulesOff", "supported"));
        assertEquals(Set.of("prepare_rules", "normalize_expr"), enabled(concrete, "idle", "rulesOff", "unsupported"));
        assertEquals(Set.of("normalize_body"), enabled(concrete, "prologReady", "rulesOff", "supported"));
        assertEquals(Set.of("analyze_expr_ok", "analyze_expr_fail"),
                enabled(concrete, "exprNormalized", "rulesOff", "supported"));
        assertEquals(Set.of("evaluate_expr_skip_ok", "evaluate_expr_skip_fail"),
                enabled(concrete, "exprNormalized", "rulesOff", "unsupported"));
        assertEquals(Set.of("evaluate_expr_typed_ok", "evaluate_expr_typed_fail"),
                enabled(concrete, "exprTyped", "rulesOff", "supported"));
        assertEquals(Set.of(), enabled(concrete, "exprTyped", "rulesOff", "unsupported"));
        assertEquals(Set.of("analyze_body_ok", "analyze_body_fail"),
                enabled(concrete, "bodyNormalized", "rulesOff", "supported"));
        assertEquals(Set.of("evaluate_module_skip_ok", "evaluate_module_skip_fail"),
                enabled(concrete, "bodyNormalized", "rulesOff", "unsupported"));
        assertEquals(Set.of("evaluate_module_typed_ok", "evaluate_module_typed_fail"),
                enabled(concrete, "bodyTyped", "rulesOff", "supported"));
        assertEquals(Set.of(), enabled(concrete, "bodyTyped", "rulesOff", "unsupported"));
        for (String phase : List.of("staticFailed", "done", "dynamicFailed")) {
            assertEquals(Set.of(), enabled(concrete, phase, "rulesOff", "supported"), phase);
            assertEquals(Set.of(), enabled(concrete, phase, "rulesOff", "unsupported"), phase);
        }
        for (String phase : PHASES) {
            for (String support : SUPPORT) {
                assertEquals(Set.of(), enabled(concrete, phase, "rulesOn", support), phase + " " + support);
            }
        }

        for (String phase : PHASES) {
            for (boolean staticError : List.of(false, true)) {
                for (boolean dynamicError : List.of(false, true)) {
                    if ((phase.equals("staticFailed") != staticError) || (phase.equals("dynamicFailed") != dynamicError)) {
                        continue;
                    }
                    State state = new State(phase, staticError, dynamicError);
                    for (String compat : COMPAT) {
                        for (String support : SUPPORT) {
                            for (EventSpec event : concrete.values()) {
                                if (event.guards.isEmpty() || !guardsHold(event, state.phase, compat, support)) {
                                    continue;
                                }
                                for (State next : apply(state, event.actions)) {
                                    assertTrue(next.phase.equals("staticFailed") == next.staticError, next.toString());
                                    assertTrue(next.phase.equals("dynamicFailed") == next.dynamicError, next.toString());
                                }
                            }
                        }
                    }
                }
            }
        }

        State start = apply(new State("", false, false), concrete.get("INITIALISATION").actions).get(0);
        assertEquals(new State("idle", false, false), start);
        Set<State> seen = new LinkedHashSet<>();
        ArrayDeque<State> pending = new ArrayDeque<>();
        pending.add(start);
        while (!pending.isEmpty()) {
            State state = pending.remove();
            if (!seen.add(state)) {
                continue;
            }
            for (String compat : COMPAT) {
                for (String support : SUPPORT) {
                    for (EventSpec event : concrete.values()) {
                        if (event.guards.isEmpty() || !guardsHold(event, state.phase, compat, support)) {
                            continue;
                        }
                        pending.addAll(apply(state, event.actions));
                    }
                }
            }
        }
        assertEquals(Set.of(
                new State("idle", false, false),
                new State("prologReady", false, false),
                new State("exprNormalized", false, false),
                new State("bodyNormalized", false, false),
                new State("exprTyped", false, false),
                new State("bodyTyped", false, false),
                new State("staticFailed", true, false),
                new State("done", false, false),
                new State("dynamicFailed", false, true)), seen);
    }

    private static Set<String> clauses(String turtle) {
        Set<String> found = new LinkedHashSet<>();
        Matcher matcher = CLAUSE.matcher(turtle);
        while (matcher.find()) {
            found.add(matcher.group(1));
        }
        return found;
    }

    private static Set<String> enabled(Map<String, EventSpec> concrete, String phase, String compat, String support) {
        Set<String> names = new LinkedHashSet<>();
        for (var entry : concrete.entrySet()) {
            if (entry.getValue().guards.isEmpty()) {
                continue;
            }
            if (guardsHold(entry.getValue(), phase, compat, support)) {
                names.add(entry.getKey());
            }
        }
        return names;
    }

    private static boolean guardsHold(EventSpec event, String phase, String compat, String support) {
        for (String guard : event.guards) {
            if (guard.startsWith("phase=")) {
                if (!phase.equals(guard.substring("phase=".length()))) {
                    return false;
                }
            } else if (guard.startsWith("phase\u2208{") && guard.endsWith("}")) {
                String inner = guard.substring("phase\u2208{".length(), guard.length() - 1);
                if (!List.of(inner.split(",")).contains(phase)) {
                    return false;
                }
            } else if (guard.startsWith("compat=")) {
                if (!compat.equals(guard.substring("compat=".length()))) {
                    return false;
                }
            } else if (guard.startsWith("support=")) {
                if (!support.equals(guard.substring("support=".length()))) {
                    return false;
                }
            } else if (guard.contains("\u2208")) {
                continue;
            } else {
                throw new AssertionError("unparsed guard " + guard);
            }
        }
        return true;
    }

    private static List<State> apply(State state, List<String> actions) {
        List<State> states = List.of(state);
        for (String action : actions) {
            List<State> next = new ArrayList<>();
            for (State current : states) {
                next.addAll(assign(current, action));
            }
            states = next;
        }
        return states;
    }

    private static List<State> assign(State state, String action) {
        if (action.startsWith("phase \u2254 ")) {
            return List.of(new State(action.substring("phase \u2254 ".length()), state.staticError, state.dynamicError));
        }
        if (action.startsWith("phase:\u2208{") && action.endsWith("}")) {
            String inner = action.substring("phase:\u2208{".length(), action.length() - 1);
            List<State> next = new ArrayList<>();
            for (String phase : inner.split(",")) {
                next.add(new State(phase, state.staticError, state.dynamicError));
            }
            return next;
        }
        if (action.startsWith("staticTypeError \u2254 ")) {
            return List.of(new State(state.phase, action.endsWith("TRUE"), state.dynamicError));
        }
        if (action.startsWith("dynamicError \u2254 ")) {
            return List.of(new State(state.phase, state.staticError, action.endsWith("TRUE")));
        }
        throw new AssertionError("unparsed action " + action);
    }

    private static Map<String, EventSpec> events(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, EventSpec> specs = new LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, EventSpec> specs) {
        String label = element.getAttribute("org.eventb.core.label");
        if (!label.isBlank() && element.hasAttribute("org.eventb.core.predicate")) {
            specs.put(label, new EventSpec(element.getAttribute("org.eventb.core.predicate"), List.of(), List.of(), ""));
        } else if (!label.isBlank() && element.getTagName().endsWith(".event")) {
            specs.put(label, eventSpec(element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static EventSpec eventSpec(Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new EventSpec("", guards, actions, refines);
    }

    private record State(String phase, boolean staticError, boolean dynamicError) {
    }

    private record EventSpec(String predicate, List<String> guards, List<String> actions, String refines) {
    }
}
