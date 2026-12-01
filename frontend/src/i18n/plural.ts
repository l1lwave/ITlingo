import type { Lang } from './translate';

// Plural messages. A dictionary value is either a plain string or an object with one text per
// plural form. English needs one/other; Russian needs one/few/many (1 день, 2 дня, 5 дней).
// The form is picked by the {n} param: t('streak.title', { n: 5 }).
export type PluralCategory = 'one' | 'few' | 'many' | 'other';
export type EnPlural = { readonly one: string; readonly other: string };
export type RuPlural = { readonly one: string; readonly few: string; readonly many: string };
export type PluralForms = EnPlural | RuPlural;

export function isPluralForms(value: string | PluralForms): value is PluralForms {
  return typeof value !== 'string';
}

// Plural category of n in a language.
// Russian: 1, 21, 101 -> one; 2-4, 22-24 -> few; 0, 5-20 (incl. 11-14), 25-30 -> many.
// Fractions take the genitive singular ("1,5 дня"), which is the few form.
export function pluralCategory(lang: Lang, n: number): PluralCategory {
  const abs = Math.abs(n);
  if (lang === 'en') return abs === 1 ? 'one' : 'other';
  if (!Number.isInteger(abs)) return 'few';
  const mod10 = abs % 10;
  const mod100 = abs % 100;
  if (mod10 === 1 && mod100 !== 11) return 'one';
  if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) return 'few';
  return 'many';
}

// Picks the text for n. Falls back to the "other"/"many" form if the category is missing
// (e.g. an English fallback entry rendered with Russian rules).
export function selectPluralForm(lang: Lang, forms: PluralForms, n: number): string {
  const byCategory = forms as Partial<Record<PluralCategory, string>>;
  return byCategory[pluralCategory(lang, n)] ?? byCategory.other ?? byCategory.many ?? byCategory.one ?? '';
}
