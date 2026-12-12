// Protobuf decoding for the content API and the glossary (ADR 0011). The schema is proto/itlingo.proto,
// converted to itlingo.json by scripts/build-proto-json.mjs; protobufjs/light needs no .proto parser.
// This module is loaded with a dynamic import (see loadProto in api.ts and the glossary), so protobufjs
// stays out of the main bundle.
import { Root, type Type } from 'protobufjs/light';
import descriptor from './itlingo.json';
import type { Course, Flashcard, Question, QuestionType, Topic, TranslationDirection } from '../api';

const root = Root.fromJSON(descriptor);
const type = (name: string): Type => root.lookupType(`itlingo.${name}`);
const CourseList = type('CourseList');
const TopicList = type('TopicList');
const QuestionList = type('QuestionList');
const FlashcardList = type('FlashcardList');
const Glossary = type('Glossary');

// longs: Number turns int64 ids into numbers (ids stay far below 2^53); defaults fills unset plain
// fields with '' and repeated fields with []. Unset optional fields stay undefined.
const OBJECT_OPTIONS = { longs: Number, defaults: true, arrays: true } as const;

type Wire = Record<string, unknown>;

function items(list: Type, bytes: Uint8Array): Wire[] {
  const object = list.toObject(list.decode(bytes), OBJECT_OPTIONS) as { items?: Wire[] };
  return object.items ?? [];
}

const str = (value: unknown): string => (typeof value === 'string' ? value : '');
const strings = (value: unknown): string[] => (Array.isArray(value) ? value.map(str) : []);
// Unset optional field -> null, like the JSON response.
const optional = (value: unknown): string | null => (typeof value === 'string' ? value : null);

export function decodeCourses(bytes: Uint8Array): Course[] {
  return items(CourseList, bytes).map((c) => ({
    slug: str(c.slug),
    title: str(c.title),
    kind: str(c.kind) as Course['kind'],
  }));
}

export function decodeTopics(bytes: Uint8Array): Topic[] {
  return items(TopicList, bytes).map((t) => ({
    slug: str(t.slug),
    title: str(t.title),
    description: str(t.description),
  }));
}

export function decodeQuestions(bytes: Uint8Array): Question[] {
  return items(QuestionList, bytes).map((q) => ({
    id: Number(q.id),
    prompt: str(q.prompt),
    options: strings(q.options),
    type: optional(q.type) as QuestionType | null,
    direction: optional(q.direction) as TranslationDirection | null,
    audioText: optional(q.audioText),
    bank: strings(q.bank),
    left: strings(q.left),
    right: strings(q.right),
  }));
}

export function decodeFlashcards(bytes: Uint8Array): Flashcard[] {
  return items(FlashcardList, bytes).map((f) => ({
    slug: str(f.slug),
    term: str(f.term),
    meaning: str(f.meaning),
    example: str(f.example),
  }));
}

// A Map, not a plain object: words such as "constructor" or "__proto__" must not hit inherited keys.
export function decodeGlossary(bytes: Uint8Array): Map<string, string> {
  const object = Glossary.toObject(Glossary.decode(bytes), { defaults: true }) as {
    entries?: Record<string, unknown>;
  };
  const glossary = new Map<string, string>();
  for (const [word, translation] of Object.entries(object.entries ?? {})) {
    if (typeof translation === 'string') glossary.set(word, translation);
  }
  return glossary;
}
