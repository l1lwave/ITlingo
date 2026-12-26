import type { Lang } from '../i18n';

// Legal text lives here, not in the dictionaries: long paragraphs, one object per language.
// Both languages must describe the same facts. Draft text: the owner reviews it before launch.
export type LegalSection = { heading: string; paragraphs: string[] };
export type LegalDocument = { draft: string; sections: LegalSection[] };

const CONTACT = {
  ru: '[контактный e-mail / contact e-mail]',
  en: '[контактный e-mail / contact e-mail]',
};

export const PRIVACY: Record<Lang, LegalDocument> = {
  ru: {
    draft:
      'ЧЕРНОВИК. Это черновой текст, который владелец сервиса должен проверить. Это не юридическая консультация.',
    sections: [
      {
        heading: 'Какие данные мы храним',
        paragraphs: [
          'При регистрации мы сохраняем имя, e-mail и пароль. Пароль хранится только в виде хэша (BCrypt), сам пароль мы не храним.',
          'Мы также храним ваш прогресс: какие вопросы вы решали, были ли ответы верными, опыт (XP) и серию дней подряд (streak).',
        ],
      },
      {
        heading: 'Что хранится в вашем браузере',
        paragraphs: [
          'Для входа используется файл cookie itlingo_session. Он строго необходим для входа: без него сервер не узнает, что вы вошли в аккаунт. Он отправляется только на наш сервер, недоступен скриптам на странице и действует не дольше 24 часов. При входе через Google на время самого входа нужен ещё один такой cookie, JSESSIONID. Для рекламы и аналитики cookie не используются.',
          'Некоторые данные хранятся в localStorage вашего браузера. Они остаются на вашем устройстве и не передаются третьим лицам:',
          'itlingo.session: кто вошёл в аккаунт (имя, e-mail и идентификатор пользователя). Пароля и токена входа здесь нет.',
          'itlingo.signOutPending: отметка о том, что сервер ещё не подтвердил выход из аккаунта; удаляется после подтверждения или нового входа.',
          'itlingo.lastLoginMethod: последний способ входа, чтобы отметить его на экране входа.',
          'itlingo.lang: выбранный язык интерфейса.',
          'itlingo.course: выбранный курс.',
          'itlingo.cards.known: карточки, которые вы отметили как известные.',
          'Выход из аккаунта удаляет из этого браузера cookie входа и запись itlingo.session.',
        ],
      },
      {
        heading: 'Озвучивание',
        paragraphs: [
          'В упражнениях на слух и на запись используется встроенная в браузер функция синтеза речи (speechSynthesis). Речь создаёт браузер или устройство, а мы не получаем и не сохраняем звук. Приложение не использует микрофон.',
        ],
      },
      {
        heading: 'Чего мы не делаем',
        paragraphs: [
          'Мы не принимаем платежи, не показываем рекламу и не используем сторонние сервисы аналитики.',
        ],
      },
      {
        heading: 'Как мы используем данные',
        paragraphs: [
          'Данные нужны, чтобы работал вход, сохранялся ваш прогресс и вы могли повторять свои ошибки и карточки.',
        ],
      },
      {
        heading: 'Удаление данных',
        paragraphs: [
          'Кнопки удаления аккаунта в приложении пока нет. Чтобы удалить аккаунт и связанные с ним данные, напишите нам на e-mail: ' +
            CONTACT.ru +
            '.',
        ],
      },
      {
        heading: 'Безопасность',
        paragraphs: [
          'Вход сохраняется в cookie этого браузера до 24 часов, поэтому на чужом или общем компьютере выходите из аккаунта.',
        ],
      },
      {
        heading: 'Изменения и контакты',
        paragraphs: [
          'Мы можем обновлять эту политику. Новая версия будет опубликована на этой странице. Контакт: ' + CONTACT.ru + '.',
        ],
      },
    ],
  },
  en: {
    draft: 'DRAFT. This is draft text for the owner to review. It is not legal advice.',
    sections: [
      {
        heading: 'What data we store',
        paragraphs: [
          'When you register, we store your name, email and password. The password is stored only as a hash (BCrypt); we do not store the password itself.',
          'We also store your progress: which questions you answered, whether the answers were correct, your XP and your daily streak.',
        ],
      },
      {
        heading: 'What is stored in your browser',
        paragraphs: [
          'Sign-in uses the cookie itlingo_session. It is strictly necessary for sign-in: without it, the server cannot tell that you are signed in. It is sent only to our server, scripts on the page cannot read it, and it lasts for at most 24 hours. While you sign in with Google, one more such cookie, JSESSIONID, is needed. We do not use cookies for advertising or analytics.',
          'Some data is kept in your browser’s localStorage. It stays on your device and is not passed to third parties:',
          'itlingo.session: who is signed in (your name, email and user ID). It does not contain your password or a sign-in token.',
          'itlingo.signOutPending: a mark that the server has not confirmed your sign-out yet; removed when it does, or when you sign in again.',
          'itlingo.lastLoginMethod: the last sign-in method, so the sign-in screen can mark it.',
          'itlingo.lang: the interface language you chose.',
          'itlingo.course: the course you chose.',
          'itlingo.cards.known: the flashcards you marked as known.',
          'Signing out removes the sign-in cookie and the itlingo.session entry from this browser.',
        ],
      },
      {
        heading: 'Listening exercises',
        paragraphs: [
          'Listening and transcription exercises use the speech feature built into the browser (speechSynthesis). The speech is produced and may be handled by the browser or the device; we do not receive or store the audio. The app does not use the microphone.',
        ],
      },
      {
        heading: 'What we do not do',
        paragraphs: [
          'We do not take payments, show advertising or use third-party analytics services.',
        ],
      },
      {
        heading: 'How we use data',
        paragraphs: [
          'The data is needed for sign-in to work, to keep your progress, and so you can review your mistakes and flashcards.',
        ],
      },
      {
        heading: 'Deleting data',
        paragraphs: [
          'The app does not have an account-deletion button yet. To delete your account and the data linked to it, write to us at: ' +
            CONTACT.en +
            '.',
        ],
      },
      {
        heading: 'Security',
        paragraphs: [
          'Your sign-in is kept in a cookie in this browser for up to 24 hours, so on a shared or someone else’s computer, sign out when you finish.',
        ],
      },
      {
        heading: 'Changes and contact',
        paragraphs: [
          'We may update this policy. A new version will be published on this page. Contact: ' + CONTACT.en + '.',
        ],
      },
    ],
  },
};
