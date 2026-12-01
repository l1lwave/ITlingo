// Source dictionary. Every UI string lives here first; ru.ts must provide the same keys.
// Keys are flat and namespaced by screen: '<screen>.<name>' or '<screen>.<group>.<name>'.
// Placeholders use {name} and are filled by t(key, { name: value }).
const en = {
  'language.switchLabel': 'Interface language',

  'login.continueApple': 'Continue with Apple',
  'login.continueGoogle': 'Continue with Google',
  'login.continueEmail': 'Continue with email',
  'login.lastUsed': 'Last used',
  'login.comingSoonApple': 'Sign in with Apple is coming soon',
  'login.comingSoonGoogle': 'Sign in with Google is coming soon',
  'login.back': 'Back',
  'login.nameLabel': 'Name',
  'login.emailLabel': 'Email',
  'login.passwordLabel': 'Password',
  'login.signIn': 'Sign in',
  'login.createAccount': 'Create account',
  'login.toRegister': 'No account? Create one',
  'login.toLogin': 'Already have an account? Sign in',
  'login.privacyPolicy': 'Privacy Policy',
  'login.termsOfUse': 'Terms of Use',
  'login.errors.nameLength': 'Name must be {min}–{max} characters',
  'login.errors.invalidEmail': 'Enter a valid email',
  'login.errors.passwordTooShort': 'Password must be at least {min} characters',
  'login.errors.wrongCredentials': 'Wrong email or password',
  'login.errors.emailTaken': 'This email is already registered',
  'login.errors.badInput': 'Please check the details you entered',
  'login.errors.network': "Couldn't connect. Please try again",

  'app.logout': 'Log out',

  'topics.heading': 'Choose a topic',
  'topics.streakLabel': 'Streak: {days} days',
  'topics.xpLabel': 'Experience: {xp} XP',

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
} as const;

export type MessageKey = keyof typeof en;
export type EnglishMessages = typeof en;

export default en;
