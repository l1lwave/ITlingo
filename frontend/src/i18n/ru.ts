import type { MessageKey } from './en';

// Russian dictionary. The Record type makes a missing or misspelled key a compile error.
// Keep the same {placeholders} as in en.ts.
const ru: Record<MessageKey, string> = {
  'language.switchLabel': 'Язык интерфейса',

  'login.continueApple': 'Продолжить с Apple',
  'login.continueGoogle': 'Продолжить с Google',
  'login.continueEmail': 'Продолжить с почтой',
  'login.lastUsed': 'Последний вход',
  'login.comingSoonApple': 'Вход через Apple скоро будет доступен',
  'login.comingSoonGoogle': 'Вход через Google скоро будет доступен',
  'login.back': 'Назад',
  'login.nameLabel': 'Имя',
  'login.emailLabel': 'Почта',
  'login.passwordLabel': 'Пароль',
  'login.signIn': 'Войти',
  'login.createAccount': 'Создать аккаунт',
  'login.toRegister': 'Нет аккаунта? Создать',
  'login.toLogin': 'Уже есть аккаунт? Войти',
  'login.privacyPolicy': 'Политика конфиденциальности',
  'login.termsOfUse': 'Условия использования',
  'login.errors.nameLength': 'Имя — от {min} до {max} символов',
  'login.errors.invalidEmail': 'Введите корректную почту',
  'login.errors.passwordTooShort': 'Пароль — минимум {min} символов',
  'login.errors.wrongCredentials': 'Неверная почта или пароль',
  'login.errors.emailTaken': 'Эта почта уже зарегистрирована',
  'login.errors.badInput': 'Проверьте введённые данные',
  'login.errors.network': 'Не удалось подключиться. Попробуйте ещё раз',

  'app.logout': 'Выйти',

  'topics.heading': 'Выберите тему',
  'topics.streakLabel': 'Серия: {days} дн.',
  'topics.xpLabel': 'Опыт: {xp} XP',

  'quiz.loading': 'Загрузка…',
  'quiz.closeLesson': 'Закрыть урок',
  'quiz.progressLabel': 'Вопрос {current} из {total}',
  'quiz.check': 'Проверить',
  'quiz.continue': 'Продолжить',
  'quiz.correct': 'Верно!',
  'quiz.wrong': 'Не совсем.',
  'quiz.xpGained': '+{xp} XP',
  'quiz.lessonComplete': 'Урок пройден',
  'quiz.backToTopics': 'К темам',
  'quiz.submitError': 'Не удалось отправить ответ',
};

export default ru;
