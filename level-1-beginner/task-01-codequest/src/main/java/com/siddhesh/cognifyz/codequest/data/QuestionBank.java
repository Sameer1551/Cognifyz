package com.siddhesh.cognifyz.codequest.data;

import com.siddhesh.cognifyz.codequest.model.Difficulty;
import com.siddhesh.cognifyz.codequest.model.Question;

import java.util.ArrayList;
import java.util.List;

/** Static question set per difficulty. Swap for a JSON/DB-backed source later without touching the engine. */
public final class QuestionBank {

    private QuestionBank() {}

    public static List<Question> forDifficulty(Difficulty difficulty) {
        return switch (difficulty) {
            case BEGINNER -> beginner();
            case INTERMEDIATE -> intermediate();
            case ADVANCED -> advanced();
        };
    }

    private static List<Question> beginner() {
        List<Question> qs = new ArrayList<>();
        qs.add(new Question("Which keyword declares a constant in Java?",
                List.of("var", "const", "final", "static"), 2));
        qs.add(new Question("Which collection allows duplicate elements?",
                List.of("Set", "List", "Map", "HashSet"), 1));
        qs.add(new Question("What is the default value of a boolean field in Java?",
                List.of("true", "false", "null", "0"), 1));
        qs.add(new Question("Which operator checks equality of primitive values?",
                List.of("=", "==", "equals()", "==="), 1));
        qs.add(new Question("Which loop guarantees at least one execution?",
                List.of("for", "while", "do-while", "foreach"), 2));
        return qs;
    }

    private static List<Question> intermediate() {
        List<Question> qs = new ArrayList<>();
        qs.add(new Question("Which interface must a class implement to be used in a for-each loop?",
                List.of("Comparable", "Iterable", "Serializable", "Cloneable"), 1));
        qs.add(new Question("What does the 'final' keyword on a method prevent?",
                List.of("Overloading", "Overriding", "Instantiation", "Serialization"), 1));
        qs.add(new Question("Which of these is NOT a checked exception?",
                List.of("IOException", "SQLException", "NullPointerException", "ParseException"), 2));
        qs.add(new Question("What does ArrayList's add() have as amortized time complexity?",
                List.of("O(n)", "O(log n)", "O(1)", "O(n^2)"), 2));
        qs.add(new Question("Which keyword is used to handle multiple exception types in one catch block?",
                List.of("throws", "|", "&", "catchAll"), 1));
        return qs;
    }

    private static List<Question> advanced() {
        List<Question> qs = new ArrayList<>();
        qs.add(new Question("What does the JVM use to manage automatic memory reclamation?",
                List.of("Reference counting only", "Garbage Collector", "Manual free()", "Stack unwinding"), 1));
        qs.add(new Question("Which design principle does coding to an interface rather than an implementation support?",
                List.of("Single Responsibility", "Dependency Inversion", "Open/Closed only", "Law of Demeter"), 1));
        qs.add(new Question("In Java's memory model, where do local primitive variables live?",
                List.of("Heap", "Stack", "Metaspace", "Method Area"), 1));
        qs.add(new Question("What is the effect of marking a class 'sealed' (Java 17+)?",
                List.of("It becomes abstract", "It restricts which classes may extend it", "It becomes a record", "It disables inheritance entirely"), 1));
        qs.add(new Question("Which concurrency utility introduced in modern Java is designed for high-throughput blocking tasks?",
                List.of("Thread", "ExecutorService", "Virtual Threads", "synchronized"), 2));
        return qs;
    }
}
