package uz.yolchi.app.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import uz.yolchi.app.data.L10n
import uz.yolchi.app.data.Lang

val LocalLang = staticCompositionLocalOf { Lang.UZ }

/** Reads a two-language string in the current app language. */
@Composable
fun L10n.t(): String = get(LocalLang.current)

private fun l(uz: String, ru: String) = L10n(uz, ru)

/** All interface text. Uzbek uses Latin script with the proper ‘ letters. */
object S {
    val appName = l("Yo‘lchi", "Yo‘lchi")

    // Onboarding
    val ob1Title = l("Imtihonga", "К экзамену")
    val ob1Sub = l("xotirjam tayyorlaning.", "готовьтесь спокойно.")
    val ob1Body = l("Kuniga bir necha daqiqa. Qisqa darslar, haqiqiy imtihon formati, hech qanday reklama.", "Несколько минут в день. Короткие уроки, формат настоящего экзамена, никакой рекламы.")
    val ob2Title = l("Tilni tanlang", "Выберите язык")
    val ob3Title = l("Imtihon qachon?", "Когда экзамен?")
    val ob3Body = l("Sanani bilsangiz, kunlarni sanab boramiz. Keyinroq ham qo‘yish mumkin.", "Если знаете дату, будем считать дни. Можно указать позже.")
    val pickDate = l("Sanani tanlash", "Выбрать дату")
    val later = l("Keyinroq", "Позже")
    val next = l("Davom etish", "Далее")
    val start = l("Boshlash", "Начать")

    // Navigation
    val navHome = l("Yo‘l", "Путь")
    val navPractice = l("Mashq", "Практика")
    val navSigns = l("Belgilar", "Знаки")
    val navExam = l("Imtihon", "Экзамен")
    val navStats = l("Natija", "Итоги")

    // Home
    val daysLeft = l("kun qoldi", "дн. до экзамена")
    val examToday = l("Imtihon bugun. Omad!", "Экзамен сегодня. Удачи!")
    val noExamDate = l("Imtihon sanasini qo‘ying", "Укажите дату экзамена")
    val streak = l("Ketma-ket", "Серия")
    val days = l("kun", "дн.")
    val xp = l("XP", "XP")
    val today = l("Bugun", "Сегодня")
    val readiness = l("Tayyorlik", "Готовность")
    val review = l("Takrorlash", "Повторение")
    val reviewDue = l("ta savol takrorlashni kutyapti", "вопр. ждут повторения")
    val reviewNone = l("Hozircha takrorlash yo‘q", "Пока нечего повторять")
    val path = l("Darslar yo‘li", "Путь уроков")
    val lesson = l("Dars", "Урок")
    val locked = l("Yopiq", "Закрыто")
    val greetMorning = l("Xayrli tong", "Доброе утро")
    val greetDay = l("Xayrli kun", "Добрый день")
    val greetEvening = l("Xayrli kech", "Добрый вечер")
    val goalLine = l("Bugungi maqsad", "Цель на сегодня")

    // Quiz
    val check = l("Tekshirish", "Проверить")
    val continueBtn = l("Davom etish", "Продолжить")
    val correct = l("To‘g‘ri!", "Верно!")
    val wrong = l("Noto‘g‘ri", "Неверно")
    val rightAnswer = l("To‘g‘ri javob", "Правильный ответ")
    val whatSign = l("Bu belgi nimani bildiradi?", "Что означает этот знак?")
    val whichSign = l("Qaysi belgi: ", "Какой знак: ")
    val lessonDone = l("Dars tugadi", "Урок пройден")
    val sessionDone = l("Mashq tugadi", "Практика завершена")
    val accuracy = l("Aniqlik", "Точность")
    val earned = l("Olingan XP", "Получено XP")
    val backHome = l("Bosh sahifa", "На главную")
    val again = l("Yana bir bor", "Ещё раз")
    val quit = l("Chiqish", "Выйти")
    val question = l("Savol", "Вопрос")
    val mistakesBack = l("Xatolar takrorlash ro‘yxatiga qo‘shildi.", "Ошибки добавлены в повторение.")
    val comboLine = l("ketma-ket to‘g‘ri", "подряд верно")
    val perfect = l("Bitta ham xatosiz!", "Ни одной ошибки!")

    // Practice
    val practiceTitle = l("Savollar banki", "Банк вопросов")
    val practiceSub = l("Mavzuni tanlang va erkin mashq qiling.", "Выберите тему и тренируйтесь свободно.")
    val questions = l("savol", "вопр.")
    val mixed = l("Aralash mashq", "Смешанная практика")
    val mixedSub = l("Barcha mavzulardan 15 ta savol", "15 вопросов из всех тем")
    val mistakes = l("Xatolar ustida ishlash", "Работа над ошибками")

    // Signs
    val signsTitle = l("Yo‘l belgilari", "Дорожные знаки")
    val signsSub = l("Belgini bosing, ma’nosini o‘qing. Keyin o‘zingizni sinang.", "Нажмите на знак, чтобы прочитать значение. Потом проверьте себя.")
    val signsTrain = l("Belgilar trenajyori", "Тренажёр знаков")
    val signsTrainSub = l("12 ta tezkor savol", "12 быстрых вопросов")

    // Exam
    val examTitle = l("Imtihon sinovi", "Пробный экзамен")
    val examSub = l("Haqiqiy imtihondek: 20 savol, 25 daqiqa, ko‘pi bilan 2 xato.", "Как настоящий: 20 вопросов, 25 минут, не больше 2 ошибок.")
    val examStart = l("Imtihonni boshlash", "Начать экзамен")
    val examRule1 = l("Savollarni istalgan tartibda yechish mumkin.", "Отвечать можно в любом порядке.")
    val examRule2 = l("Javob tanlang va tasdiqlang. Tasdiqlangan javobni o‘zgartirib bo‘lmaydi.", "Выберите ответ и подтвердите. Подтверждённый ответ изменить нельзя.")
    val examRule3 = l("Ko‘pi bilan 2 ta xatoga ruxsat. Vaqt tugasa, imtihon yakunlanadi.", "Допускается не больше 2 ошибок. Когда время выйдет, экзамен завершится.")
    val confirm = l("Tasdiqlash", "Подтвердить")
    val finish = l("Yakunlash", "Завершить")
    val passed = l("Topshirdingiz!", "Сдано!")
    val failed = l("Bu safar o‘tmadi", "В этот раз не сдано")
    val passedSub = l("Shu ruhda davom eting. Haqiqiy imtihonga tayyorsiz.", "Так держать. Вы готовы к настоящему экзамену.")
    val failedSub = l("Hech gap yo‘q. Xatolar takrorlashga qo‘shildi, yana urinib ko‘ring.", "Ничего страшного. Ошибки добавлены в повторение, попробуйте ещё раз.")
    val timeUsed = l("Sarflangan vaqt", "Затрачено времени")
    val correctCount = l("To‘g‘ri javoblar", "Правильных ответов")
    val lastAttempts = l("Oxirgi urinishlar", "Последние попытки")
    val noAttempts = l("Hali urinish yo‘q", "Пока нет попыток")
    val reviewAnswers = l("Javoblarni ko‘rish", "Посмотреть ответы")
    val examLeaveTitle = l("Imtihondan chiqasizmi?", "Выйти из экзамена?")
    val examLeaveBody = l("Natija saqlanmaydi.", "Результат не сохранится.")
    val stay = l("Qolish", "Остаться")

    // Stats
    val statsTitle = l("Sizning natijangiz", "Ваш прогресс")
    val weakTopics = l("Zaif mavzular", "Слабые темы")
    val weakHint = l("Eng past aniqlikdagi mavzulardan boshlang.", "Начните с тем с самой низкой точностью.")
    val notEnough = l("Hali ma’lumot kam. Bir nechta dars o‘ting.", "Пока мало данных. Пройдите несколько уроков.")
    val practiceThis = l("Mashq qilish", "Тренировать")
    val answered = l("Javob berilgan", "Отвечено")
    val learned = l("O‘zlashtirilgan", "Выучено")
    val bestStreak = l("Eng uzun seriya", "Лучшая серия")
    val settings = l("Sozlamalar", "Настройки")
    val language = l("Til", "Язык")
    val examDate = l("Imtihon sanasi", "Дата экзамена")
    val dailyGoal = l("Kunlik maqsad", "Дневная цель")
    val sound = l("Tebranish", "Вибрация")
    val resetProgress = l("Natijani tozalash", "Сбросить прогресс")
    val resetConfirm = l("Hammasi o‘chiriladi: XP, seriya, darslar. Davom etasizmi?", "Будет удалено всё: XP, серия, уроки. Продолжить?")
    val reset = l("Tozalash", "Сбросить")
    val cancel = l("Bekor qilish", "Отмена")
    val about = l("Ilova haqida", "О приложении")
    val aboutBody = l(
        "Savollar O‘zbekiston Respublikasi Yo‘l harakati qoidalari (VM 172-son qarori, 2022) asosida tuzilgan va rasmiy imtihon savollari emas. Har doim amaldagi qoidalarni lex.uz saytida tekshiring.",
        "Вопросы составлены на основе Правил дорожного движения Республики Узбекистан (Пост. КМ № 172, 2022) и не являются официальными экзаменационными вопросами. Сверяйтесь с действующими правилами на lex.uz."
    )

    // Mascot lines
    val mascotHi = listOf(
        l("Bugun bitta dars, ertaga bitta qadam oldinda.", "Один урок сегодня, шаг вперёд завтра."),
        l("Sekin, lekin to‘xtamasdan. Yo‘lda ham shunday.", "Медленно, но без остановок. Как на дороге."),
        l("Belgilarni bilsangiz, yo‘l sizga gapiradi.", "Знаете знаки, и дорога с вами говорит."),
    )
    val mascotCorrect = listOf(l("Zo‘r!", "Отлично!"), l("Aynan shunday!", "Именно так!"), l("Barakalla!", "Молодец!"), l("Yashil chiroq!", "Зелёный свет!"))
    val mascotWrong = listOf(l("Hech gap yo‘q, eslab qolamiz.", "Ничего, запомним."), l("Bu savol yana qaytadi.", "Этот вопрос ещё вернётся."), l("Xatodan o‘rganamiz.", "Учимся на ошибках."))
}
