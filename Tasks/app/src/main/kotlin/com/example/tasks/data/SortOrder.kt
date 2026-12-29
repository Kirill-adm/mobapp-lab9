package com.example.tasks.data

/**
 * Варианты сортировки списка задач. В DataStore хранится name(), поэтому
 * при чтении используем valueOf строки.
 */
enum class SortOrder {
    /** Сначала ранние: по дате, затем по времени. */
    DATE_ASC,

    /** Сначала поздние: по дате, затем по времени в обратном порядке. */
    DATE_DESC,

    /** По алфавиту, без учёта регистра. */
    TITLE_ASC
}

/** Подпись для меню сортировки. */
val SortOrder.label: String
    get() = when (this) {
        SortOrder.DATE_ASC -> "Сначала ранние"
        SortOrder.DATE_DESC -> "Сначала поздние"
        SortOrder.TITLE_ASC -> "По алфавиту"
    }

/**
 * Сортировка в памяти, а не в SQL: порядок приходит из DataStore и меняется
 * без пересоздания запроса. Для одного дня ключ date одинаков, поэтому
 * в режимах DATE_* фактически работает время задачи.
 */
fun List<Task>.sortedWithOrder(order: SortOrder): List<Task> = when (order) {
    SortOrder.DATE_ASC -> sortedWith(compareBy({ it.date }, { it.timeMinutes }))
    SortOrder.DATE_DESC -> sortedWith(
        compareByDescending<Task> { it.date }.thenByDescending { it.timeMinutes }
    )

    SortOrder.TITLE_ASC -> sortedWith(
        compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
    )
}
