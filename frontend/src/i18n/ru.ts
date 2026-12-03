import type { RussianMessages } from './en';

// Russian dictionary. The RussianMessages type makes a missing or misspelled key a compile error
// and requires { one, few, many } where en.ts has a plural message.
// Keep the same {placeholders} as in en.ts.
const ru: RussianMessages = {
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

  'course.switcherLabel': 'Курс: {course}',
  'course.sheetTitle': 'Выберите курс',
  'course.groupProgramming': 'Языки программирования',
  'course.groupLanguage': 'Английский для IT',
  'course.close': 'Закрыть',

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
  'quiz.question': 'Вопрос',
  'quiz.combo': 'Правильно подряд: {n}',
  'quiz.correctAnswer': 'Правильный ответ: {answer}',
  'quiz.gotIt': 'Понятно',

  'nav.label': 'Навигация',
  'nav.path': 'Путь',
  'nav.practice': 'Практика',
  'nav.profile': 'Профиль',

  'mascot.label': 'Байт, маскот ITlingo',

  'path.kicker': 'Тема {n} · {correct} из {total}',
  'path.start': 'Начать',
  'path.allDone': 'Все темы пройдены!',
  'path.allDoneHint': 'Повторяйте темы, чтобы держать серию.',
  'path.nodeDone': '{title}: пройдена',
  'path.nodeStarted': '{title}: {correct} из {total}',
  'path.nodeNew': '{title}: не начата',

  'profile.title': 'Профиль',
  'profile.streak': 'Серия',
  'profile.xp': 'Опыт',
  'profile.language': 'Язык',

  'complete.title': 'Урок пройден!',
  'complete.subtitle': 'Вы закончили урок «{topic}».',
  'complete.xp': 'Всего XP',
  'complete.accuracy': 'Точность',
  'complete.time': 'Время',
  'complete.continue': 'Продолжить',

  'streak.title': { one: '{n} день подряд!', few: '{n} дня подряд!', many: '{n} дней подряд!' },
  'streak.hint': 'Заходите завтра, чтобы не потерять серию.',
  'streak.continue': 'Продолжить',

  'mistakes.emptyTitle': 'Ошибок нет!',
  'mistakes.emptyHint': 'Отвечайте на вопросы на пути — ошибки появятся здесь.',
  'mistakes.backToPractice': 'К практике',
  'mistakes.completeTitle': 'Ошибки разобраны!',
  'mistakes.completeSubtitle': 'Исправлено: {fixed} из {total}',

  'practice.title': 'Практика',
  'practice.mistakesTitle': 'Работа над ошибками',
  'practice.mistakesCount': { one: '{n} вопрос', few: '{n} вопроса', many: '{n} вопросов' },
  'practice.cardsTitle': 'Карточки: английский для IT',
  'practice.cardsKnown': '{known} из {total} знаете',

  'cards.close': 'Закрыть',
  'cards.flipHint': 'Нажмите, чтобы перевернуть',
  'cards.again': 'Ещё раз',
  'cards.know': 'Знаю',
  'cards.doneTitle': 'Все карточки изучены!',
  'cards.restart': 'Пройти заново',
  'cards.back': 'К практике',

  'exercise.play': 'Прослушать',
  'exercise.replay': 'Ещё раз',
  'exercise.listenHint': 'Прослушайте запись и ответьте на вопрос',
  'exercise.transcript': 'Текст записи',
  'exercise.translateToEnglish': 'Переведите на английский',
  'exercise.translateToRussian': 'Переведите на русский',
  'exercise.yourAnswerPlaceholder': 'Введите перевод',
  'exercise.yourAnswer': 'Ваш ответ',
  'exercise.expected': 'Правильный ответ',
  'exercise.score': 'Совпадение: {score}%',
};

export default ru;
