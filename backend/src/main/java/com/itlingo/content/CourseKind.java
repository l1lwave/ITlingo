package com.itlingo.content;

/** Kind of a course (ADR 0005). Stored as a string, so the constant names must not be renamed. */
public enum CourseKind {
    /** A programming language; its path also shows the shared topics (topics without a course). */
    PROGRAMMING,
    /** A natural-language course such as English for IT; shows only its own topics. */
    LANGUAGE
}
