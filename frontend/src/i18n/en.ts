// Source dictionary. Every UI string lives here first; ru.ts must provide the same keys.
// Keys are flat and namespaced by screen: '<screen>.<name>' or '<screen>.<group>.<name>'.
// Placeholders use {name} and are filled by t(key, { name: value }).
// Plural messages are objects { one, other } here and { one, few, many } in ru.ts; the form is
// chosen by the {n} param (see plural.ts): t('streak.title', { n: 5 }).
import type { EnPlural, PluralForms, RuPlural } from './plural';

const en = {
  'language.switchLabel': 'Interface language',

  'legal.back': 'Back to sign in',
  'legal.backToApp': 'Back to the app',
  'legal.privacyTitle': 'Privacy Policy',
  'legal.termsTitle': 'Terms of Use',
  'login.continueGoogle': 'Continue with Google',
  'login.continueEmail': 'Continue with email',
  'login.lastUsed': 'Last used',
  'login.googleFailed': "Couldn't sign in with Google. Try again or use email.",
  'login.back': 'Back',
  'login.nameLabel': 'Name',
  'login.emailLabel': 'Email',
  'login.passwordLabel': 'Password',
  'login.signIn': 'Sign in',
  'login.createAccount': 'Create account',
  'login.toRegister': 'No account? Create one',
  'login.toLogin': 'Already have an account? Sign in',
  'login.registerTitle': "Hi, I'm Byte!",
  'login.registerLine': 'Create an account and start your first lesson.',
  'login.heroLanding': 'Sign in to keep learning',
  'login.heroSignIn': 'Welcome back!',
  'login.passwordHint': 'At least {min} characters',
  'login.privacyPolicy': 'Privacy Policy',
  'login.termsOfUse': 'Terms of Use',
  'login.errors.nameLength': 'Name must be {min}–{max} characters',
  'login.errors.invalidEmail': 'Enter a valid email',
  'login.errors.emailTooLong': 'Email must be at most {max} characters',
  'login.errors.passwordTooShort': 'Password must be at least {min} characters',
  'login.errors.passwordTooLong': 'Password is too long: use at most 72 Latin letters or digits (fewer in other alphabets)',
  'login.errors.passwordEmpty': 'Enter your password',
  'login.errors.wrongCredentials': 'Wrong email or password',
  'login.errors.emailTaken': 'This email is already registered',
  'login.errors.badInput': 'Please check the details you entered',
  'login.errors.tooMany': 'Too many attempts. Wait a few minutes and try again',
  'login.errors.network': "Couldn't connect. Please try again",
  'login.sessionExpired': 'Your session has expired, sign in again',
  'login.signOutFailed': 'You are signed out on this screen, but the server did not confirm it. On a shared computer, try again.',
  'login.signOutRetry': 'Finish signing out',

  'errors.network': "Couldn't connect. Check your connection and try again",
  'errors.notFound': 'This content was not found',
  'errors.generic': 'Something went wrong. Please try again',

  'app.logout': 'Log out',

  'topics.heading': 'Choose a topic',
  'topics.streakLabel': 'Streak: {days} days',
  'topics.xpLabel': 'Experience: {xp} XP',

  'course.switcherLabel': 'Course: {course}',
  'course.sheetTitle': 'Choose a course',
  'course.groupProgramming': 'Programming languages',
  'course.groupLanguage': 'English for IT',
  'course.close': 'Close',

  'quiz.loading': 'Loading…',
  'quiz.closeLesson': 'Close lesson',
  'quiz.progressLabel': 'Question {current} of {total}',
  'quiz.check': 'Check answer',
  'quiz.continue': 'Continue',
  'quiz.correct': 'Correct!',
  'quiz.wrong': 'Not quite.',
  'quiz.xpGained': '+{xp} XP',
  'quiz.lessonComplete': 'Lesson complete',
  'quiz.backToTopics': 'Back to topics',
  'quiz.submitError': 'Could not submit answer',
  'quiz.tooManyAnswers': 'Too many answers in a short time. Wait a minute and try again',
  'quiz.question': 'Question',
  'quiz.combo': 'Correct in a row: {n}',
  'quiz.correctAnswer': 'Correct answer: {answer}',
  'quiz.gotIt': 'Got it',

  'nav.label': 'Navigation',
  'nav.path': 'Path',
  'nav.practice': 'Practice',
  'nav.theory': 'Theory',
  'nav.profile': 'Profile',

  'mascot.label': 'Byte, the ITlingo mascot',

  'theory.title': 'Theory',
  'theory.chooseCourse': 'Choose a course',
  'theory.chapters': 'Chapters',
  'theory.back': 'Back',
  'theory.loading': 'Loading…',
  'theory.questions': { one: '{n} question', other: '{n} questions' },
  'theory.loadError': "Couldn't load the material.",
  'theory.notFound': 'This material was not found.',
  'theory.retry': 'Try again',
  'theory.openLink': 'Open link',
  'theory.reader': 'Chapter text',

  'path.kicker': 'Topic {n} · {correct} of {total}',
  'path.start': 'Start',
  'path.allDone': 'All topics done!',
  'path.allDoneHint': 'Review topics to keep your streak.',
  'path.nodeDone': '{title}: done',
  'path.nodeStarted': '{title}: {correct} of {total}',
  'path.nodeNew': '{title}: not started',
  'path.pickerTitle': 'Choose a topic',
  'path.pickerClose': 'Close',
  'path.theme.memory': 'PC memory',
  'path.theme.hardware': 'Hardware',
  'path.theme.software': 'Software',
  'path.theme.network': 'Networks and the internet',
  'path.theme.dev': 'Development workflow',
  'path.theme.cloud': 'Servers and cloud',
  'path.theme.security': 'Security basics',
  'path.theme.database': 'Databases',
  'path.theme.mobile': 'Phones and everyday tech',
  'path.theme.support': 'IT support and communication',
  'topicSnake.questions': 'Questions: {count}',
  'topicSnake.back': 'Back',
  'topicSnake.loading': 'Loading…',
  'topicSnake.empty': 'This topic has no questions yet',
  'topicSnake.notFound': 'Topic not found',
  'topicSnake.node': 'Question {n}',

  'profile.title': 'Profile',
  'profile.streak': 'Streak',
  'profile.xp': 'Experience',
  'profile.language': 'Language',

  'complete.title': 'Lesson complete!',
  'complete.subtitle': 'You finished the “{topic}” lesson.',
  'complete.xp': 'Total XP',
  'complete.accuracy': 'Accuracy',
  'complete.time': 'Time',
  'complete.continue': 'Continue',

  'streak.title': { one: '{n} day streak!', other: '{n} day streak!' },
  'streak.hint': 'Come back tomorrow to keep your streak.',
  'streak.continue': 'Continue',

  'mistakes.emptyTitle': 'No mistakes!',
  'mistakes.emptyHint': 'Answer questions on the path — your mistakes will show up here.',
  'mistakes.backToPractice': 'Back to practice',
  'mistakes.completeTitle': 'Mistakes reviewed!',
  'mistakes.completeSubtitle': 'Fixed: {fixed} of {total}',

  'practice.title': 'Practice',
  'practice.mistakesTitle': 'Review mistakes',
  'practice.mistakesCount': { one: '{n} question', other: '{n} questions' },
  'practice.cardsTitle': 'IT English cards',
  'practice.cardsKnown': '{known} of {total} known',

  'cards.close': 'Close',
  'cards.flipHint': 'Tap to flip',
  'cards.again': 'Again',
  'cards.know': 'Know it',
  'cards.doneTitle': 'All cards learned!',
  'cards.restart': 'Practise again',
  'cards.back': 'Back to practice',

  'exercise.play': 'Play',
  'exercise.replay': 'Replay',
  'exercise.listenHint': 'Listen and answer the question',
  'exercise.transcript': 'Transcript',
  'exercise.translateToEnglish': 'Translate into English',
  'exercise.translateToRussian': 'Translate into Russian',
  'exercise.yourAnswerPlaceholder': 'Type your translation',
  'exercise.yourAnswer': 'Your answer',
  'exercise.expected': 'Correct answer',
  'exercise.score': 'Match: {score}%',
  'exercise.articleHint': 'Check your articles: a / an / the',
  'exercise.wordBankHint': 'Tap the words to build your answer',
  'exercise.typeWhatYouHear': 'Type what you hear',
  'exercise.playSlow': 'Slowly',
  'exercise.noSpeech': 'Audio is not available in this browser',
  'exercise.matchHint': 'Tap an item on the left, then its pair on the right',
  'exercise.matchPercent': 'Pairs right: {score}%',
  'exercise.pairNumber': 'pair {n}',
  'exercise.clearAll': 'Clear',
} as const satisfies Record<string, string | EnPlural>;

export type MessageKey = keyof typeof en;
export type EnglishMessages = typeof en;

// Shape every other dictionary must have: the same keys, strings where English has strings,
// Russian plural forms where English has plural forms.
export type RussianMessages = {
  [K in MessageKey]: EnglishMessages[K] extends string ? string : RuPlural;
};

// Any dictionary entry, as seen by translate().
export type DictionaryEntry = string | PluralForms;

export default en;
