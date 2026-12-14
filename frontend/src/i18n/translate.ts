import en, { type DictionaryEntry, type EnglishMessages, type MessageKey } from './en';
import { isPluralForms, selectPluralForm } from './plural';
import ru from './ru';

export type Lang = 'ru' | 'en';
export type { MessageKey };

export const LANGS: readonly Lang[] = ['ru', 'en'];
export const LANG_STORAGE_KEY = 'itlingo.lang';

// Names of the {placeholders} in a message, e.g. 'Hi {name}' -> 'name'.
type PlaceholderNames<S> = S extends `${string}{${infer Name}}${infer Rest}`
  ? Name | PlaceholderNames<Rest>
  : never;

// All texts of a key: the string itself, or every form of a plural message.
type MessageTexts<K extends MessageKey> = EnglishMessages[K] extends string
  ? EnglishMessages[K]
  : EnglishMessages[K][keyof EnglishMessages[K]];

// Plural messages always take a numeric n: it selects the form, even if a form does not print it.
type PluralParam<K extends MessageKey> = EnglishMessages[K] extends string ? never : 'n';
type ParamNames<K extends MessageKey> = PlaceholderNames<MessageTexts<K>> | PluralParam<K>;

// Values for the placeholders of a key; keys without placeholders accept no params (never).
export type MessageParams<K extends MessageKey> = [ParamNames<K>] extends [never]
  ? never
  : Record<ParamNames<K>, string | number> & ([PluralParam<K>] extends [never] ? unknown : { n: number });

// A message stored in state as data (key + params), so it re-renders in the current language.
export type Message = { [K in MessageKey]: { key: K; params?: MessageParams<K> } }[MessageKey];

export type Translate = <K extends MessageKey>(key: K, params?: MessageParams<K>) => string;

// Translates a stored Message with the current t(); keep messages in state, not strings.
export function messageText(t: Translate, message: Message): string {
  // The union of keys cannot be matched to its params by tsc; Message guarantees they belong together.
  return (t as (key: MessageKey, params?: Record<string, string | number>) => string)(
    message.key,
    message.params,
  );
}

const DICTIONARIES: Record<Lang, Record<MessageKey, DictionaryEntry>> = { en, ru };

export function isLang(value: unknown): value is Lang {
  return LANGS.some((lang) => lang === value);
}

// Looks up a key, picks the plural form by params.n, and fills {placeholders}.
// Unknown placeholders are left as they are.
export function translate<K extends MessageKey>(lang: Lang, key: K, params?: MessageParams<K>): string {
  const entry: DictionaryEntry = DICTIONARIES[lang][key] ?? en[key];
  const values = params as Record<string, string | number> | undefined;
  const text = isPluralForms(entry) ? selectPluralForm(lang, entry, Number(values?.n)) : entry;
  if (!values) return text;
  return text.replace(/\{(\w+)\}/g, (match, name: string) =>
    Object.hasOwn(values, name) ? String(values[name]) : match,
  );
}

// Stored choice first, then the browser language (Russian for ru-*, English otherwise).
// Storage can throw (private mode, disabled storage); then only the browser language counts.
export function detectInitialLang(): Lang {
  try {
    const stored = localStorage.getItem(LANG_STORAGE_KEY);
    if (isLang(stored)) return stored;
  } catch {
    // Fall through to the browser language.
  }
  const browser = typeof navigator !== 'undefined' ? navigator.language : '';
  return browser.toLowerCase().startsWith('ru') ? 'ru' : 'en';
}

export function storeLang(lang: Lang): void {
  try {
    localStorage.setItem(LANG_STORAGE_KEY, lang);
  } catch {
    // Storage unavailable: the choice lasts until reload, which is acceptable.
  }
}
