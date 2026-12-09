package com.itlingo.content;

import com.itlingo.content.StarterContent.StarterOption;
import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.Arrays;
import java.util.List;

/**
 * Expansion starter topics for the {@code javascript} course (PROGRAMMING). Topics are added by the content branches listed in
 * {@code docs/plan/2026-12-09-content-expansion.md}, ordered from basic to hard; the course argument of
 * each topic is {@code "javascript"}.
 *
 * <p>{@link StarterContent#TOPICS} appends this list after the original topics. Read the list only through
 * {@link StarterContent#TOPICS}, never directly: StarterContent must be initialized first, otherwise the
 * class-initialization cycle between the two classes leaves this list null while TOPICS is built.
 */
final class ContentJavaScript {

    static final List<StarterTopic> TOPICS = List.of(
            new StarterTopic("javascript", "javascript-basics",
                    "JavaScript basics: values, let/const, types", "Основы JavaScript: значения, let/const, типы",
                    "Constants, primitive types, truthy and falsy values, conversions and template literals.",
                    "Константы, примитивные типы, истинные и ложные значения, преобразования и шаблонные строки.",
                    List.of(
                            new StarterQuestion(
                                    "After `const limit = 5;`, what happens when the next line `limit = 6;` runs?",
                                    "После `const limit = 5;` что произойдёт, когда выполнится следующая строка `limit = 6;`?",
                                    1,
                                    "const forbids reassigning the binding. The assignment throws a TypeError at runtime (Assignment to constant variable). const does not make objects immutable.",
                                    "const запрещает повторное присваивание переменной. Присваивание вызывает TypeError во время выполнения (Assignment to constant variable). const не делает объекты неизменяемыми.",
                                    List.of(
                                            new StarterOption("`limit` becomes 6, because const only stops redeclaration",
                                                    "`limit` становится 6, потому что const запрещает только повторное объявление"),
                                            new StarterOption("A TypeError is thrown at runtime: Assignment to constant variable",
                                                    "Во время выполнения выбрасывается TypeError: Assignment to constant variable"),
                                            new StarterOption("`limit` silently stays 5 and no error is shown",
                                                    "`limit` молча остаётся 5, и ошибка не показывается"),
                                            new StarterOption("The whole script fails to start with a SyntaxError",
                                                    "Весь скрипт не запускается из-за SyntaxError"))),
                            new StarterQuestion(
                                    "What does `typeof 'hello'` return?",
                                    "Что возвращает `typeof 'hello'`?",
                                    1,
                                    "typeof returns one of a fixed set of strings, and for every string value the result is 'string'.",
                                    "typeof возвращает одну из фиксированных строк, а для любого строкового значения результат равен 'string'.",
                                    same("'str'", "'string'", "'text'", "'char'")),
                            StarterQuestion.translate(TranslationDirection.RU_EN,
                                    "Переменная, объявленная через let, может менять своё значение.",
                                    "let creates a binding that can be reassigned, unlike const.",
                                    "let создаёт переменную, которую можно переприсваивать, в отличие от const.",
                                    "A variable declared with let can change its value.",
                                    "A variable declared with let can be reassigned.",
                                    "A let variable can change its value."),
                            new StarterQuestion(
                                    "If `n` is 3, what does the template literal ${n} + ${n} = ${n + n} (written between backticks) produce?",
                                    "Если n равно 3, что выводит шаблонная строка ${n} + ${n} = ${n + n} (записанная в обратных кавычках)?",
                                    2,
                                    "Inside a template literal, each ${...} is replaced by the value of its expression: n + n is 6. Without the backticks the text would stay as written.",
                                    "Внутри шаблонной строки каждое ${...} заменяется значением выражения: n + n равно 6. Без обратных кавычек текст остался бы как есть.",
                                    same("3 + 3 = 33", "${n} + ${n} = 6", "3 + 3 = 6", "Error: template literals need single quotes")),
                            new StarterQuestion(
                                    "Which of these values is falsy in JavaScript?",
                                    "Какое из этих значений является ложным (falsy) в JavaScript?",
                                    3,
                                    "NaN is falsy, like 0, '', null, undefined and false. The non-empty string '0', an empty array [] and an empty object {} are all truthy.",
                                    "NaN, как и 0, '', null, undefined и false, является ложным. Непустая строка '0', пустой массив [] и пустой объект {} являются истинными.",
                                    List.of(
                                            new StarterOption("'0' (a string containing the digit zero)",
                                                    "'0' (строка с цифрой ноль)"),
                                            new StarterOption("[] (an empty array)", "[] (пустой массив)"),
                                            new StarterOption("{} (an empty object)", "{} (пустой объект)"),
                                            new StarterOption("NaN", null))),
                            StarterQuestion.translate(TranslationDirection.EN_RU,
                                    "Template literals are written in backticks.",
                                    "“Template literal” is usually translated as a template string in Russian.",
                                    "«Template literal» на русском обычно называют шаблонной строкой.",
                                    "Шаблонные строки записываются в обратных кавычках.",
                                    "Шаблонные литералы записываются в обратных кавычках.",
                                    "Шаблонные строки пишутся в обратных кавычках."),
                            new StarterQuestion(
                                    "What does `console.log('2' + 3 + 4)` print?",
                                    "Что выводит `console.log('2' + 3 + 4)`?",
                                    1,
                                    "Evaluation goes from left to right: '2' + 3 is string concatenation and gives '23', then '23' + 4 gives '234'.",
                                    "Вычисление идёт слева направо: '2' + 3 — конкатенация строк и даёт '23', затем '23' + 4 даёт '234'.",
                                    same("9", "234", "27", "TypeError")),
                            new StarterQuestion(
                                    "What does `console.log(3 + 4 + '5')` print?",
                                    "Что выводит `console.log(3 + 4 + '5')`?",
                                    1,
                                    "3 + 4 is evaluated first as numbers and gives 7. Then 7 + '5' is a string concatenation and gives '75'.",
                                    "Сначала 3 + 4 выполняется как сложение чисел и даёт 7. Затем 7 + '5' — конкатенация строк и даёт '75'.",
                                    same("345", "75", "12", "NaN")),
                            new StarterQuestion(
                                    "What is the result of `Number('')`?",
                                    "Чему равен результат `Number('')`?",
                                    2,
                                    "Number converts an empty string, or a string of spaces only, to 0. Only non-numeric text such as 'abc' gives NaN.",
                                    "Number превращает пустую строку или строку из одних пробелов в 0. NaN получается только для нечислового текста, например 'abc'.",
                                    same("NaN", "undefined", "0", "'' (an empty string)")),
                            new StarterQuestion(
                                    "A variable declared as `let x;` and never assigned holds which value?",
                                    "Какое значение хранит переменная, объявленная как `let x;` и никогда не присвоенная?",
                                    2,
                                    "A declared but unassigned variable is undefined. null is an empty value that you assign on purpose.",
                                    "Объявленная, но не присвоенная переменная имеет значение undefined. null — пустое значение, которое присваивают намеренно.",
                                    same("null", "0", "undefined", "'' (an empty string)")))),
            new StarterTopic("javascript", "javascript-functions",
                    "Functions, arrows and scope", "Функции, стрелочные функции и область видимости",
                    "Function declarations and expressions, arrow functions, closures, default and rest parameters.",
                    "Объявления и выражения функций, стрелочные функции, замыкания, параметры по умолчанию и rest-параметры.",
                    List.of(
                            new StarterQuestion(
                                    "What does this code print? `console.log(hi()); function hi() { return 'hi'; }`",
                                    "Что выводит этот код? `console.log(hi()); function hi() { return 'hi'; }`",
                                    0,
                                    "Function declarations are hoisted: the whole function exists before the code runs, so it can be called above its line.",
                                    "Объявления функций поднимаются (hoisting): вся функция доступна до выполнения кода, поэтому её можно вызвать выше строки объявления.",
                                    List.of(
                                            new StarterOption("hi", null),
                                            new StarterOption("undefined", null),
                                            new StarterOption("ReferenceError: hi is not defined", null),
                                            new StarterOption("SyntaxError", null))),
                            StarterQuestion.translate(TranslationDirection.RU_EN,
                                    "Стрелочная функция не имеет собственного this.",
                                    "An arrow function takes this from the code where it is defined.",
                                    "Стрелочная функция берёт this из кода, в котором она определена.",
                                    "An arrow function does not have its own this.",
                                    "Arrow functions do not have their own this.",
                                    "An arrow function has no own this."),
                            new StarterQuestion(
                                    "What happens when this code runs? `console.log(sayHi()); var sayHi = function () { return 'hi'; };`",
                                    "Что произойдёт, когда выполнится этот код? `console.log(sayHi()); var sayHi = function () { return 'hi'; };`",
                                    2,
                                    "var hoists the name sayHi with the value undefined, but the function is assigned only on the second line. Calling undefined throws a TypeError.",
                                    "var поднимает имя sayHi со значением undefined, а функция присваивается только на второй строке. Вызов undefined выбрасывает TypeError.",
                                    List.of(
                                            new StarterOption("It prints 'hi'", "Выводит 'hi'"),
                                            new StarterOption("It prints undefined", "Выводит undefined"),
                                            new StarterOption("It throws TypeError: sayHi is not a function",
                                                    "Выбрасывает TypeError: sayHi is not a function"),
                                            new StarterOption("It throws ReferenceError: sayHi is not defined",
                                                    "Выбрасывает ReferenceError: sayHi is not defined"))),
                            new StarterQuestion(
                                    "What does this print? `const make = () => ({ id: 1 }); console.log(make());`",
                                    "Что выводит этот код? `const make = () => ({ id: 1 }); console.log(make());`",
                                    1,
                                    "The parentheses around the object literal make it the returned expression. Without them, { id: 1 } would be read as a block, and the function would return undefined.",
                                    "Скобки вокруг объектного литерала делают его возвращаемым выражением. Без них { id: 1 } читалось бы как блок, и функция вернула бы undefined.",
                                    List.of(
                                            new StarterOption("undefined, because the braces start a block",
                                                    "undefined, потому что фигурные скобки начинают блок"),
                                            new StarterOption("{ id: 1 }", "{ id: 1 }"),
                                            new StarterOption("SyntaxError, because arrow functions cannot return objects",
                                                    "SyntaxError, потому что стрелочные функции не могут возвращать объекты"),
                                            new StarterOption("1", "1"))),
                            new StarterQuestion(
                                    "What does this print? `function makeCounter() { let n = 0; return () => ++n; } const c = makeCounter(); c(); c(); console.log(c());`",
                                    "Что выводит этот код? `function makeCounter() { let n = 0; return () => ++n; } const c = makeCounter(); c(); c(); console.log(c());`",
                                    2,
                                    "Every call to c increments the same n that the closure captured. After two calls n is 2, so the third call returns 3.",
                                    "Каждый вызов c увеличивает одну и ту же переменную n, которую захватило замыкание. После двух вызовов n равно 2, поэтому третий вызов возвращает 3.",
                                    same("1", "2", "3", "0")),
                            new StarterQuestion(
                                    "What does this print? `for (var i = 0; i < 2; i++) {} console.log(i);`",
                                    "Что выводит этот код? `for (var i = 0; i < 2; i++) {} console.log(i);`",
                                    2,
                                    "var is function-scoped, so i stays visible after the loop. The loop stops when i reaches 2, so that is the value printed.",
                                    "var имеет область видимости функции, поэтому i остаётся доступной после цикла. Цикл останавливается, когда i становится 2, это и выводится.",
                                    same("undefined", "0", "2", "ReferenceError: i is not defined")),
                            StarterQuestion.translate(TranslationDirection.EN_RU,
                                    "A closure keeps access to variables of the scope where it was created.",
                                    "“Closure” is the standard term; in Russian it is usually written as «замыкание».",
                                    "«Closure» — стандартный термин, на русском его обычно пишут как «замыкание».",
                                    "Замыкание сохраняет доступ к переменным области видимости, в которой оно было создано.",
                                    "Замыкание сохраняет доступ к переменным области, в которой оно создано.",
                                    "Замыкание сохраняет доступ к переменным той области видимости, где оно создано."),
                            new StarterQuestion(
                                    "What does this print? `function greet(name = 'guest') { return 'Hi, ' + name; } console.log(greet(undefined), greet(null));`",
                                    "Что выводит этот код? `function greet(name = 'guest') { return 'Hi, ' + name; } console.log(greet(undefined), greet(null));`",
                                    1,
                                    "A default value applies only when the argument is undefined. null is a real value, so greet(null) returns 'Hi, null'.",
                                    "Значение по умолчанию применяется только тогда, когда аргумент равен undefined. null — настоящее значение, поэтому greet(null) возвращает 'Hi, null'.",
                                    same("Hi, guest Hi, guest", "Hi, guest Hi, null", "Hi, undefined Hi, null", "Hi, null Hi, null")),
                            new StarterQuestion(
                                    "What does `total(1, 2, 3)` return for `function total(...nums) { return nums.reduce((sum, n) => sum + n, 0); }`?",
                                    "Что возвращает `total(1, 2, 3)` для `function total(...nums) { return nums.reduce((sum, n) => sum + n, 0); }`?",
                                    1,
                                    "...nums collects all arguments into an array. reduce adds them starting from 0: 0 + 1 + 2 + 3 = 6.",
                                    "...nums собирает все аргументы в массив. reduce складывает их, начиная с 0: 0 + 1 + 2 + 3 = 6.",
                                    same("'123'", "6", "3", "[1, 2, 3]")),
                            new StarterQuestion(
                                    "What happens when this runs? `function run() { console.log(x); let x = 1; } run();`",
                                    "Что произойдёт при выполнении? `function run() { console.log(x); let x = 1; } run();`",
                                    2,
                                    "A let variable exists from the start of its block but cannot be used until its declaration runs. This period is the temporal dead zone, and unlike var it never gives undefined.",
                                    "Переменная let существует с начала блока, но её нельзя использовать до выполнения объявления. Этот период называется temporal dead zone; в отличие от var, он никогда не даёт undefined.",
                                    List.of(
                                            new StarterOption("It prints undefined", "Выводит undefined"),
                                            new StarterOption("It prints 1", "Выводит 1"),
                                            new StarterOption("It throws ReferenceError: Cannot access 'x' before initialization",
                                                    "Выбрасывает ReferenceError: Cannot access 'x' before initialization"),
                                            new StarterOption("It prints null", "Выводит null"))))),
            new StarterTopic("javascript", "javascript-async",
                    "Arrays, objects and async code", "Массивы, объекты и асинхронный код",
                    "Array methods, destructuring, spread copies, promise states, async order and timers.",
                    "Методы массивов, деструктуризация, копирование через spread, состояния промисов, порядок async-кода и таймеры.",
                    List.of(
                            new StarterQuestion(
                                    "What does `[1, 2, 3].map(n => n * 10).filter(n => n > 10)` evaluate to?",
                                    "Чему равно `[1, 2, 3].map(n => n * 10).filter(n => n > 10)`?",
                                    1,
                                    "map gives [10, 20, 30]. filter keeps only values greater than 10, so 10 is removed and the result is [20, 30].",
                                    "map даёт [10, 20, 30]. filter оставляет только значения больше 10, поэтому 10 удаляется и результат равен [20, 30].",
                                    same("[10, 20, 30]", "[20, 30]", "[30]", "[10, 20]")),
                            new StarterQuestion(
                                    "What does `[1, 2, 3, 4].reduce((acc, n) => acc + n * n, 0)` return?",
                                    "Что возвращает `[1, 2, 3, 4].reduce((acc, n) => acc + n * n, 0)`?",
                                    1,
                                    "The callback adds the squares 1, 4, 9 and 16 to the accumulator that starts at 0. The sum is 30.",
                                    "Колбэк прибавляет к аккумулятору, начинающемуся с 0, квадраты 1, 4, 9 и 16. Сумма равна 30.",
                                    same("10", "30", "24", "NaN")),
                            new StarterQuestion(
                                    "After `const { name, role = 'guest', ...rest } = { name: 'Ana', age: 31, city: 'Oslo' };`, what are `role` and `rest`?",
                                    "После `const { name, role = 'guest', ...rest } = { name: 'Ana', age: 31, city: 'Oslo' };` чему равны `role` и `rest`?",
                                    1,
                                    "The object has no role property, so the default 'guest' is used. rest collects the properties that the pattern did not name, so name is excluded.",
                                    "В объекте нет свойства role, поэтому используется значение по умолчанию 'guest'. rest собирает свойства, не указанные в шаблоне, поэтому name в него не попадает.",
                                    List.of(
                                            new StarterOption("'Ana' and { age: 31, city: 'Oslo' }",
                                                    "'Ana' и { age: 31, city: 'Oslo' }"),
                                            new StarterOption("'guest' and { age: 31, city: 'Oslo' }",
                                                    "'guest' и { age: 31, city: 'Oslo' }"),
                                            new StarterOption("'guest' and { name: 'Ana', age: 31, city: 'Oslo' }",
                                                    "'guest' и { name: 'Ana', age: 31, city: 'Oslo' }"),
                                            new StarterOption("undefined and { age: 31 }",
                                                    "undefined и { age: 31 }"))),
                            new StarterQuestion(
                                    "What does this print? `const a = { tags: ['x'] }; const b = { ...a, id: 2 }; b.tags.push('y'); console.log(a.tags.length, b.id);`",
                                    "Что выводит этот код? `const a = { tags: ['x'] }; const b = { ...a, id: 2 }; b.tags.push('y'); console.log(a.tags.length, b.id);`",
                                    1,
                                    "Spread copies only the top level. a.tags and b.tags are the same array, so the push is visible through a and a.tags.length is 2. b.id is 2.",
                                    "Spread копирует только верхний уровень. a.tags и b.tags — один и тот же массив, поэтому push виден через a, и a.tags.length равно 2. b.id равно 2.",
                                    same("1 2", "2 2", "1 undefined", "2 1")),
                            new StarterQuestion(
                                    "What does this log? `Promise.reject(new Error('boom')).catch(() => 'recovered').then(v => console.log(v));`",
                                    "Что выведет этот код? `Promise.reject(new Error('boom')).catch(() => 'recovered').then(v => console.log(v));`",
                                    1,
                                    "catch handles the rejection and returns 'recovered', so the next then receives that value as a fulfilled result.",
                                    "catch обрабатывает отклонение и возвращает 'recovered', поэтому следующий then получает это значение как успешный результат.",
                                    same("boom", "recovered", "undefined", "Nothing, the promise stays pending forever")),
                            new StarterQuestion(
                                    "Once a promise has been rejected, which statement is true?",
                                    "Когда промис отклонён, какое утверждение верно?",
                                    2,
                                    "A settled promise never changes state again. A rejected promise stays rejected, and later resolve calls or then callbacks cannot change that.",
                                    "Завершённый промис больше не меняет состояние. Отклонённый промис остаётся отклонённым, и последующие вызовы resolve или колбэки then этого не изменят.",
                                    List.of(
                                            new StarterOption("It can later be fulfilled with a value if resolve is called",
                                                    "Позже его можно выполнить со значением, вызвав resolve"),
                                            new StarterOption("It can be moved back to pending by attaching another then",
                                                    "Его можно вернуть в pending, добавив ещё один then"),
                                            new StarterOption("It stays rejected and its state never changes again",
                                                    "Он остаётся отклонённым, и его состояние больше не меняется"),
                                            new StarterOption("It becomes fulfilled after its first then callback runs",
                                                    "Он становится выполненным после вызова первого колбэка then"))),
                            new StarterQuestion(
                                    "What is printed? `async function task() { console.log(1); await null; console.log(2); } console.log(0); task(); console.log(3);`",
                                    "Что выводится? `async function task() { console.log(1); await null; console.log(2); } console.log(0); task(); console.log(3);`",
                                    1,
                                    "task runs synchronously up to the first await, so 0 and 1 are printed first. The code after await (2) is queued as a microtask, which runs after the synchronous log of 3.",
                                    "task выполняется синхронно до первого await, поэтому сначала выводятся 0 и 1. Код после await (2) ставится в очередь микрозадач и выполняется после синхронного вывода 3.",
                                    same("0 1 2 3", "0 1 3 2", "1 0 2 3", "0 3 1 2")),
                            StarterQuestion.translate(TranslationDirection.RU_EN,
                                    "Метод map возвращает новый массив и не меняет исходный.",
                                    "map builds a new array from the callback results; the original array is left unchanged.",
                                    "map строит новый массив из результатов колбэка; исходный массив не меняется.",
                                    "The map method returns a new array and does not change the original one.",
                                    "map returns a new array and does not change the original array.",
                                    "The map method returns a new array without changing the original."),
                            new StarterQuestion(
                                    "What is printed? `for (var i = 0; i < 3; i++) { setTimeout(() => console.log(i)); }`",
                                    "Что выводится? `for (var i = 0; i < 3; i++) { setTimeout(() => console.log(i)); }`",
                                    1,
                                    "The callbacks run after the loop has finished, when the shared var i is already 3. With let each iteration gets its own i, and the output would be 0 1 2.",
                                    "Колбэки выполняются после окончания цикла, когда общая переменная var i уже равна 3. С let каждая итерация получает свою i, и вывод был бы 0 1 2.",
                                    same("0 1 2", "3 3 3", "1 2 3", "undefined undefined undefined")),
                            StarterQuestion.translate(TranslationDirection.EN_RU,
                                    "A promise can be pending, fulfilled or rejected.",
                                    "The state names pending, fulfilled and rejected stay in English, as they are used in the code.",
                                    "Названия состояний pending, fulfilled и rejected остаются на английском, как в коде.",
                                    "Промис может быть в состоянии pending, fulfilled или rejected.",
                                    "Промис может находиться в состоянии pending, fulfilled или rejected.",
                                    "Промис может быть pending, fulfilled или rejected."))));

    /** Options whose text is the same in both languages (code or technical terms). */
    private static List<StarterOption> same(String... texts) {
        return Arrays.stream(texts).map(text -> new StarterOption(text, null)).toList();
    }

    private ContentJavaScript() {
    }
}
