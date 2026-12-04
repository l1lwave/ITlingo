import type { Lang } from '../i18n';
import type { LegalDocument } from './privacy';

// Terms of Use text (/terms). Same structure as privacy.ts; draft text for the owner to review.
export const TERMS: Record<Lang, LegalDocument> = {
  ru: {
    draft:
      'ЧЕРНОВИК. Это черновой текст, который владелец сервиса должен проверить. Это не юридическая консультация.',
    sections: [
      {
        heading: 'О сервисе',
        paragraphs: [
          'ITlingo помогает готовиться к IT-собеседованиям: вы выбираете тему, отвечаете на вопросы, зарабатываете XP и поддерживаете серию дней подряд. Сервис создан для обучения.',
        ],
      },
      {
        heading: 'Учётная запись',
        paragraphs: [
          'Вы сами отвечаете за сохранность своего логина и пароля и за действия, которые совершаются из вашего аккаунта. Если вы заметили, что аккаунтом пользуются без вашего ведома, сообщите нам.',
        ],
      },
      {
        heading: 'Содержание',
        paragraphs: [
          'Вопросы, карточки и тексты предназначены для практики и самопроверки. Они могут содержать неточности и не заменяют профессиональные знания или официальную документацию.',
        ],
      },
      {
        heading: 'Без гарантий',
        paragraphs: [
          'Мы не гарантируем приглашение на работу, прохождение собеседования или какой-либо другой результат от использования сервиса.',
        ],
      },
      {
        heading: 'Правила использования',
        paragraphs: [
          'Не пытайтесь вмешиваться в работу сервиса, получать чужие данные или перегружать его автоматическими запросами.',
        ],
      },
      {
        heading: 'Изменения',
        paragraphs: [
          'Мы можем менять сервис и эти условия. Новая версия будет опубликована на этой странице.',
        ],
      },
      {
        heading: 'Контакты',
        paragraphs: ['Вопросы по условиям: [контактный e-mail / contact e-mail].'],
      },
    ],
  },
  en: {
    draft: 'DRAFT. This is draft text for the owner to review. It is not legal advice.',
    sections: [
      {
        heading: 'About the service',
        paragraphs: [
          'ITlingo helps you prepare for IT interviews: you pick a topic, answer questions, earn XP and keep a daily streak. The service is for learning.',
        ],
      },
      {
        heading: 'Your account',
        paragraphs: [
          'You are responsible for keeping your login and password safe and for activity under your account. If you notice that someone else is using your account, tell us.',
        ],
      },
      {
        heading: 'Content',
        paragraphs: [
          'Questions, flashcards and texts are for practice and self-checking. They may contain mistakes and do not replace professional knowledge or official documentation.',
        ],
      },
      {
        heading: 'No guarantees',
        paragraphs: [
          'We do not guarantee a job offer, a successful interview or any other result from using the service.',
        ],
      },
      {
        heading: 'Acceptable use',
        paragraphs: [
          'Do not try to interfere with the service, access other people’s data or overload it with automated requests.',
        ],
      },
      {
        heading: 'Changes',
        paragraphs: [
          'We may change the service and these terms. A new version will be published on this page.',
        ],
      },
      {
        heading: 'Contact',
        paragraphs: ['Questions about these terms: [контактный e-mail / contact e-mail].'],
      },
    ],
  },
};
