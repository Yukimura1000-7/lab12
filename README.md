# ЛЗ12. Многопоточность (Java)

Потоки через `Thread` и `Runnable`, синхронизация, `ReentrantLock`,
банковский счёт и самостоятельная часть с двумя реализациями счётчика.

## Состав

| Файл | Назначение |
|------|------------|
| `MyThread.java` | Поток через наследование `Thread`, 10 сообщений с паузой 100 мс. |
| `MyRunnable.java` | Та же задача через `Runnable`. |
| `Counter.java` | Счётчик с `synchronized` методами. |
| `LockCounter.java` | Счётчик на `ReentrantLock` (`unlock` в `finally`). |
| `AtomicCounter.java` | Счётчик на `AtomicInteger`. |
| `BankAccount.java` | Счёт: `deposit`, `withdraw`, `getBalance`, закрытие счёта. |
| `DepositThread.java`, `WithdrawThread.java` | Потоки пополнения и снятия. |
| `Main.java` | Основная часть: потоки, счётчики, банк. |
| `CounterExperiment.java` | Самостоятельная часть: 10×1000 и 3×7 по три повтора, новый счётчик на опыт. |

## Сборка и запуск

Требуется JDK 17 и Maven 3.9+.

```bash
mvn -q compile exec:java
mvn -q compile exec:java -Dexec.mainClass=ru.guu.lab12.CounterExperiment
```

## Ожидаемые результаты

- 3 потока `Thread` и 3 потока `Runnable` печатают по 10 сообщений;
- `Counter` и `LockCounter`: 10 потоков × 1000 → 10000;
- банк: 1000 + 200 − 100 = 1100, снятие 5000 отклоняется, отрицательная сумма
  и операция по закрытому счёту дают понятную ошибку;
- самостоятельная часть: у `synchronized` и `AtomicInteger` совпадает
  ожидаемое и фактическое значение (10000 и 21) во всех трёх повторах;
- время выводится отдельным блоком как наблюдение, а не как доказательство.
